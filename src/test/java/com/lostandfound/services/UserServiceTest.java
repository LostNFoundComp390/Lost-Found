package com.lostandfound.services;

import com.lostandfound.exception.AuthenticationException;
import com.lostandfound.exception.AuthorizationException;
import com.lostandfound.exception.DuplicateUserException;
import com.lostandfound.exception.UserNotFoundException;
import com.lostandfound.exception.ValidationException;
import com.lostandfound.model.User;
import com.lostandfound.model.UserSession;
import com.lostandfound.repo.UserRepository;
import com.password4j.Password;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repo;

    @InjectMocks
    private UserService userService;

    @AfterEach
    void tearDown() {
        // Always reset the session so tests don't leak state into each other
        UserSession.getInstance().setCurrentUser(null);
    }

    // Helper to simulate who is logged in
    private void loginAs(boolean isAdmin) {
        User mockUser = mock(User.class);
        when(mockUser.isAdmin()).thenReturn(isAdmin);
        UserSession.getInstance().setCurrentUser(mockUser);
    }

    @Test
    void login_ValidCredentials_ReturnsUserAndSetsSession() {
        String rawPassword = "password1234";
        String hashed = Password.hash(rawPassword).withBcrypt().getResult();
        User storedUser = User.of("Admin", "admin", hashed, "admin@campus.edu");
        when(repo.findByUsername("admin")).thenReturn(storedUser);

        User result = userService.login("admin", rawPassword);

        assertEquals(storedUser, result);
        assertEquals(storedUser, UserSession.getInstance().getCurrentUser());
    }

    @Test
    void login_UserNotFound_ThrowsAuthenticationException() {
        String username = "nonExistent";
        when(repo.findByUsername(username)).thenReturn(null);

        AuthenticationException ex = assertThrows(
            AuthenticationException.class,
            () -> userService.login(username, "anyPassword")
        );

        assertEquals("Username or password is incorrect!", ex.getMessage());
        assertNull(UserSession.getInstance().getCurrentUser());
    }

    @Test
    void login_WrongPassword_ThrowsAuthenticationException() {
        String hashed = Password.hash("correctPassword").withBcrypt().getResult();
        User storedUser = User.of("User", "micheal", hashed, "micheal@campus.edu");
        when(repo.findByUsername("micheal")).thenReturn(storedUser);

        assertThrows(
            AuthenticationException.class,
            () -> userService.login("micheal", "wrongPassword")
        );
        assertNull(UserSession.getInstance().getCurrentUser());
    }

    @Test
    void login_BlankOrNullInputs_ThrowsValidationExceptionAndSkipsRepo() {
        assertThrows(ValidationException.class, () -> userService.login("", "password"));
        assertThrows(ValidationException.class, () -> userService.login("user1", ""));
        assertThrows(ValidationException.class, () -> userService.login(null, "password"));
        assertThrows(ValidationException.class, () -> userService.login("user1", null));

        verifyNoInteractions(repo);
    }

    @Test
    void register_NewUser_HashesPasswordAndSaves() {
        when(repo.exists("newUser")).thenReturn(false);

        userService.register("User", "newUser", "mySecret123", "new@campus.edu");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(repo).save(userCaptor.capture());

        User saved = userCaptor.getValue();
        assertEquals("User", saved.getRole());
        assertEquals("newUser", saved.getUsername());
        assertEquals("new@campus.edu", saved.getEmail());
        assertNotEquals("mySecret123", saved.getPassword());
        assertTrue(Password.check("mySecret123", saved.getPassword()).withBcrypt());
    }

    @Test
    void register_BlankOrNullInputs_ThrowsValidationException() {
        assertThrows(ValidationException.class, () -> userService.register("User", "", "pass", "a@b.com"));
        assertThrows(ValidationException.class, () -> userService.register("User", "u", null, "a@b.com"));

        verifyNoInteractions(repo);
    }

    @Test
    void register_ExistingUser_ThrowsDuplicateUserException() {
        when(repo.exists("admin")).thenReturn(true);

        DuplicateUserException ex = assertThrows(
            DuplicateUserException.class,
            () -> userService.register("Admin", "admin", "pass", "admin@campus.edu")
        );

        assertEquals("User already exists", ex.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void isUsernameAvailable_HandlesBlankAndRepoLookup() {
        assertFalse(userService.isUsernameAvailable(""));
        assertFalse(userService.isUsernameAvailable(null));

        when(repo.exists("taken")).thenReturn(true);
        when(repo.exists("free")).thenReturn(false);

        assertFalse(userService.isUsernameAvailable("taken"));
        assertTrue(userService.isUsernameAvailable("free"));
    }

    @Test
    void delete_Success() {
        loginAs(true);
        String username = "testUser";
        when(repo.exists(username)).thenReturn(true);

        userService.delete(username);

        verify(repo, times(1)).delete(username);
    }

    @Test
    void delete_NotLoggedIn_ThrowsAuthorizationException() {
        UserSession.getInstance().setCurrentUser(null);

        assertThrows(AuthorizationException.class, () -> userService.delete("testUser"));

        verifyNoInteractions(repo);
    }

    @Test
    void delete_NotAdmin_ThrowsAuthorizationException() {
        loginAs(false);

        assertThrows(AuthorizationException.class, () -> userService.delete("testUser"));

        verifyNoInteractions(repo);
    }

    @Test
    void delete_EmptyOrNullUsername_ThrowsValidationException() {
        loginAs(true);

        ValidationException ex = assertThrows(
            ValidationException.class,
            () -> userService.delete("")
        );
        assertEquals("Username is empty", ex.getMessage());

        assertThrows(ValidationException.class, () -> userService.delete(null));
        verify(repo, never()).delete(any());
    }

    @Test
    void delete_UserNotFound_ThrowsUserNotFoundException() {
        loginAs(true);
        String username = "unknownUser";
        when(repo.exists(username)).thenReturn(false);

        UserNotFoundException ex = assertThrows(
            UserNotFoundException.class,
            () -> userService.delete(username)
        );

        assertEquals("User doesn't exist", ex.getMessage());
        verify(repo, never()).delete(any());
    }
}
