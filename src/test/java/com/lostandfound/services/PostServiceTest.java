package com.lostandfound.services;

import com.lostandfound.exception.AuthorizationException;
import com.lostandfound.exception.ValidationException;
import com.lostandfound.model.Post;
import com.lostandfound.model.User;
import com.lostandfound.model.UserSession;
import com.lostandfound.repo.PostRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepo;

    @InjectMocks
    private PostService postService;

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

    private void loginAsUserWithId(int userId) {
        User mockUser = mock(User.class);
        when(mockUser.isAdmin()).thenReturn(false);
        when(mockUser.getUserID()).thenReturn(userId);
        UserSession.getInstance().setCurrentUser(mockUser);
    }

    @Test
    void findAll_AsAdmin_CallsAdminRepoMethod() {
        loginAs(true);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.findAll()).thenReturn(expected);

        List<Post> result = postService.findAll();

        assertEquals(expected, result);
        verify(postRepo).findAll();
        verify(postRepo, never()).findAllForUser();
    }

    @Test
    void findAll_AsRegularUser_CallsUserRepoMethod() {
        loginAs(false);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.findAllForUser()).thenReturn(expected);

        List<Post> result = postService.findAll();

        assertEquals(expected, result);
        verify(postRepo).findAllForUser();
        verify(postRepo, never()).findAll();
    }

    @Test
    void findAll_AsGuest_CallsUserRepoMethod() {
        UserSession.getInstance().setCurrentUser(null);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.findAllForUser()).thenReturn(expected);

        List<Post> result = postService.findAll();

        assertEquals(expected, result);
        verify(postRepo).findAllForUser();
        verify(postRepo, never()).findAll();
    }

    @Test
    void searchByKeyword_BlankAsAdmin_FallsBackToFindAll() {
        loginAs(true);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.findAll()).thenReturn(expected);

        List<Post> result = postService.searchByKeyword("   ");

        assertEquals(expected, result);
        verify(postRepo).findAll();
        verify(postRepo, never()).searchByKeyword(anyString());
    }

    @Test
    void searchByKeyword_BlankAsUser_FallsBackTofindAllForUser() {
        loginAs(false);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.findAllForUser()).thenReturn(expected);

        List<Post> result = postService.searchByKeyword("");

        assertEquals(expected, result);
        verify(postRepo).findAllForUser();
        verify(postRepo, never()).searchByKeywordForUser(anyString());
    }

    @Test
    void searchByKeyword_ValidKeywordAsAdmin_CallsAdminSearch() {
        loginAs(true);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.searchByKeyword("AirPods")).thenReturn(expected);

        List<Post> result = postService.searchByKeyword("AirPods");

        assertEquals(expected, result);
        verify(postRepo).searchByKeyword("AirPods");
        verify(postRepo, never()).searchByKeywordForUser(anyString());
    }

    @Test
    void searchByKeyword_ValidKeywordAsUser_CallsUserSearch() {
        loginAs(false);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.searchByKeywordForUser("AirPods")).thenReturn(expected);

        List<Post> result = postService.searchByKeyword("AirPods");

        assertEquals(expected, result);
        verify(postRepo).searchByKeywordForUser("AirPods");
        verify(postRepo, never()).searchByKeyword(anyString());
    }

    @Test
    void searchByLocation_BlankAsAdmin_FallsBackToFindAll() {
        loginAs(true);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.findAll()).thenReturn(expected);

        List<Post> result = postService.searchByLocation(" ");

        assertEquals(expected, result);
        verify(postRepo).findAll();
        verify(postRepo, never()).searchByLocation(anyString());
    }

    @Test
    void searchByLocation_BlankAsUser_FallsBackTofindAllForUser() {
        loginAs(false);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.findAllForUser()).thenReturn(expected);

        List<Post> result = postService.searchByLocation("");

        assertEquals(expected, result);
        verify(postRepo).findAllForUser();
        verify(postRepo, never()).searchByLocationForUser(anyString());
    }

    @Test
    void searchByLocation_ValidLocationAsAdmin_CallsAdminSearch() {
        loginAs(true);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.searchByLocation("Burnell")).thenReturn(expected);

        List<Post> result = postService.searchByLocation("Burnell");

        assertEquals(expected, result);
        verify(postRepo).searchByLocation("Burnell");
        verify(postRepo, never()).searchByLocationForUser(anyString());
    }

    @Test
    void searchByLocation_ValidLocationAsUser_CallsUserSearch() {
        loginAs(false);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.searchByLocationForUser("Burnell")).thenReturn(expected);

        List<Post> result = postService.searchByLocation("Burnell");

        assertEquals(expected, result);
        verify(postRepo).searchByLocationForUser("Burnell");
        verify(postRepo, never()).searchByLocation(anyString());
    }

    @Test
    void updateExpiredStatus_DelegatesToRepo() {
        postService.updateExpiredStatus();

        verify(postRepo, times(1)).updateExpiredStatus();
    }

    @Test
    void updatePost_AsAdmin_DelegatesToRepo() {
        loginAs(true);
        Post post = mock(Post.class);

        postService.updatePost(post);

        verify(postRepo, times(1)).updatePost(post);
    }

    @Test
    void updatePost_AsOwner_DelegatesToRepo() {
        loginAsUserWithId(1);
        Post post = mock(Post.class);
        when(post.getOwnerID()).thenReturn(1);

        postService.updatePost(post);

        verify(postRepo, times(1)).updatePost(post);
    }

    @Test
    void deletePost_AsAdmin_DelegatesToRepo() {
        loginAs(true);
        long postId = 42L;
        when(postRepo.findById(postId)).thenReturn(mock(Post.class));

        postService.deletePost(postId);

        verify(postRepo, times(1)).deletePost(postId);
    }

    @Test
    void deletePost_AsOwner_DelegatesToRepo() {
        loginAsUserWithId(1);
        long postId = 42L;
        Post post = mock(Post.class);
        when(post.getOwnerID()).thenReturn(1);
        when(postRepo.findById(postId)).thenReturn(post);

        postService.deletePost(postId);

        verify(postRepo, times(1)).deletePost(postId);
    }

    @Test
    void searchByKeyword_AsGuest_CallsUserSearch() {
        UserSession.getInstance().setCurrentUser(null);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.searchByKeywordForUser("AirPods")).thenReturn(expected);

        List<Post> result = postService.searchByKeyword("AirPods");

        assertEquals(expected, result);
        verify(postRepo).searchByKeywordForUser("AirPods");
        verify(postRepo, never()).searchByKeyword(anyString());
    }

    @Test
    void searchByLocation_AsGuest_CallsUserSearch() {
        UserSession.getInstance().setCurrentUser(null);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.searchByLocationForUser("Burnell")).thenReturn(expected);

        List<Post> result = postService.searchByLocation("Burnell");

        assertEquals(expected, result);
        verify(postRepo).searchByLocationForUser("Burnell");
        verify(postRepo, never()).searchByLocation(anyString());
    }

    @Test
    void searchByKeyword_NullAsAdmin_FallsBackToFindAll() {
        loginAs(true);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.findAll()).thenReturn(expected);

        List<Post> result = postService.searchByKeyword(null);

        assertEquals(expected, result);
        verify(postRepo).findAll();
        verify(postRepo, never()).searchByKeyword(any());
    }

    @Test
    void searchByKeyword_NullAsUser_FallsBackTofindAllForUser() {
        loginAs(false);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.findAllForUser()).thenReturn(expected);

        List<Post> result = postService.searchByKeyword(null);

        assertEquals(expected, result);
        verify(postRepo).findAllForUser();
        verify(postRepo, never()).searchByKeywordForUser(any());
    }

    @Test
    void searchByLocation_NullAsAdmin_FallsBackToFindAll() {
        loginAs(true);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.findAll()).thenReturn(expected);

        List<Post> result = postService.searchByLocation(null);

        assertEquals(expected, result);
        verify(postRepo).findAll();
        verify(postRepo, never()).searchByLocation(any());
    }

    @Test
    void searchByLocation_NullAsUser_FallsBackTofindAllForUser() {
        loginAs(false);
        List<Post> expected = List.of(mock(Post.class));
        when(postRepo.findAllForUser()).thenReturn(expected);

        List<Post> result = postService.searchByLocation(null);

        assertEquals(expected, result);
        verify(postRepo).findAllForUser();
        verify(postRepo, never()).searchByLocationForUser(any());
    }

    @Test
    void updatePost_WhenNotLoggedIn_ThrowsAuthorizationException() {
        UserSession.getInstance().setCurrentUser(null);
        Post post = mock(Post.class);

        assertThrows(AuthorizationException.class, () -> postService.updatePost(post));

        verifyNoInteractions(postRepo);
    }

    @Test
    void updatePost_WhenNotOwnerAndNotAdmin_ThrowsAuthorizationException() {
        loginAsUserWithId(1);
        Post post = mock(Post.class);
        when(post.getOwnerID()).thenReturn(2);

        assertThrows(AuthorizationException.class, () -> postService.updatePost(post));

        verifyNoInteractions(postRepo);
    }

    @Test
    void updatePost_NullPostAsAdmin_ThrowsValidationException() {
        UserSession.getInstance().setCurrentUser(mock(User.class));

        assertThrows(ValidationException.class, () -> postService.updatePost(null));

        verifyNoInteractions(postRepo);
    }

    @Test
    void deletePost_WhenNotLoggedIn_ThrowsAuthorizationException() {
        UserSession.getInstance().setCurrentUser(null);

        assertThrows(AuthorizationException.class, () -> postService.deletePost(42L));

        verifyNoInteractions(postRepo);
    }

    @Test
    void deletePost_PostNotFound_ThrowsValidationException() {
        UserSession.getInstance().setCurrentUser(mock(User.class));
        when(postRepo.findById(42L)).thenReturn(null);

        assertThrows(ValidationException.class, () -> postService.deletePost(42L));

        verify(postRepo, never()).deletePost(anyLong());
    }

    @Test
    void deletePost_WhenNotOwnerAndNotAdmin_ThrowsAuthorizationException() {
        loginAsUserWithId(1);
        Post post = mock(Post.class);
        when(post.getOwnerID()).thenReturn(2);
        when(postRepo.findById(42L)).thenReturn(post);

        assertThrows(AuthorizationException.class, () -> postService.deletePost(42L));

        verify(postRepo, never()).deletePost(anyLong());
    }
}
