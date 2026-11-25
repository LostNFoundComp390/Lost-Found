package com.lostandfound.services;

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

    @Test
    void login_UserNotFound_ReturnsNull() {
        String username = "nonExistent";
        when(repo.findByUsername(username)).thenReturn(null);

        User result = userService.login(username, "anyPassword");

        assertNull(result);
    }

    @Test
    void login_BlankInputs_ReturnsNull() {
        // empty username
        assertNull(userService.login("", "password"), "login should return null when username is empty");

        // empty password
        assertNull(userService.login("user1", ""), "login should return null when username is empty");
    }

    @Test
    void login_BlankInputs_ReturnsNullAndSkipsRepo() {
        assertNull(userService.login("", "password"));
        assertNull(userService.login("user1", ""));
        assertNull(userService.login("   ", "   "));

        verifyNoInteractions(repo); // Proves we exited early without hitting the DB
    }

    @Test
    void login_ValidCredentials_ReturnsUserAndSetsSession() {
        String rawPassword = "password1234";
        String hashed = Password.hash(rawPassword).withBcrypt().getResult();
        User storedUser = User.of("Admin", "admin", hashed, "admin@campus.edu");

        when(repo.findByUsername("admin")).thenReturn(storedUser);

        User result = userService.login("admin", rawPassword);

        assertNotNull(result);
        assertEquals("admin", result.getUsername());
        assertEquals(storedUser, UserSession.getInstance().getCurrentUser());
    }

    @Test
    void login_WrongPassword_ReturnsNullAndDoesNotSetSession() {
        String hashed = Password.hash("correctPassword").withBcrypt().getResult();
        User storedUser = User.of("User", "micheal", hashed, "micheal@campus.edu");

        when(repo.findByUsername("micheal")).thenReturn(storedUser);

        User result = userService.login("micheal", "wrongPassword");

        assertNull(result);
        assertNull(UserSession.getInstance().getCurrentUser());
    }

    @Test
    void login_NullInputs_DoesNotCrashWithNpe() {
        assertThrows(ValidationException.class, () -> userService.login(null, "password"));
        assertThrows(ValidationException.class, () -> userService.login("admin", null));

        verifyNoInteractions(repo);
    }

    @Test
    void delete_Success() throws UserNotFoundException {
        String username = "testUser";
        when(repo.exists(username)).thenReturn(true);

        userService.delete(username);

        verify(repo, times(1)).delete(username);
    }

    @Test
    void delete_EmptyUsername_ThrowsIllegalArgumentException() throws UserNotFoundException {
        String username = "";

        try {
            userService.delete(username);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            // Test passes because the correct exception was caught
            assertEquals("Username is empty", e.getMessage());
        }
    }

    @Test
    void delete_UserNotFound_ThrowsUserNotFoundException() {
        String username = "unknownUser";
        when(repo.exists(username)).thenReturn(false);

        try {
            userService.delete(username);
            fail("Expected UserNotFoundException was not thrown");
        } catch (UserNotFoundException e) {
            // Test passes because the correct exception was caught
            assertEquals("User doesn't exist", e.getMessage());
        }
    }

    @Test
    void delete_NullUsername_ThrowsValidationException() {
        assertThrows(ValidationException.class, () -> userService.delete(null));

        verifyNoInteractions(repo);
    }

    @Test
    void register_NewUser_HashesPasswordAndSaves() {
        when(repo.exists("newUser")).thenReturn(false);

        userService.register("User", "newUser", "mySecret123", "new@campus.edu");

        // Capture the User object created inside register()
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(repo).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals("User", savedUser.getRole());
        assertEquals("newUser", savedUser.getUsername());
        assertEquals("new@campus.edu", savedUser.getEmail());

        // Confirm it wasn't saved as plain text and actually matches Bcrypt
        assertNotEquals("mySecret123", savedUser.getPassword());
        assertTrue(Password.check("mySecret123", savedUser.getPassword()).withBcrypt());
    }

    @Test
    void register_ExistingUser_ThrowsExceptionAndDoesNotSave() {
        when(repo.exists("admin")).thenReturn(true);

        RuntimeException ex = assertThrows(
            RuntimeException.class,
            () -> userService.register("Admin", "admin", "pass", "admin@campus.edu")
        );

        assertEquals("User already exists", ex.getMessage());
        verify(repo, never()).save(any(User.class));
    }

}
