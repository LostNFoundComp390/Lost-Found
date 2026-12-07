package com.lostandfound.services;

import com.lostandfound.exception.AuthorizationException;
import com.lostandfound.exception.ValidationException;
import com.lostandfound.model.Post;
import com.lostandfound.model.User;
import com.lostandfound.model.UserSession;
import com.lostandfound.repo.PostRepository;

import java.util.List;

public class PostService {
    private final PostRepository postRepo;

    public PostService(PostRepository postRepo){
        this.postRepo = postRepo;
    }

    /**
     * Allows guests to use search methods while being redirected to
     * login page for other stuff such as claiming posts.
     */
    private boolean isAdmin() {
        User user = UserSession.getInstance().getCurrentUser();
        return user != null && user.isAdmin();
    }

    public List<Post> findAll() {
        boolean isAdmin = isAdmin();
        return isAdmin
            ? postRepo.findAll()
            : postRepo.findAllForUser();
    }

    public List<Post> searchByKeyword(String keyword) {
        boolean isAdmin = isAdmin();
        if (keyword == null || keyword.isBlank()) {
            return isAdmin
                ? postRepo.findAll()
                : postRepo.findAllForUser();
        } else {
            return isAdmin
                ? postRepo.searchByKeyword(keyword)
                : postRepo.searchByKeywordForUser(keyword);
        }
    }

    public List<Post> searchByLocation(String location){
        boolean isAdmin = isAdmin();
        if (location == null || location.isBlank()) {
            return isAdmin
                    ? postRepo.findAll()
                    : postRepo.findAllForUser();
        } else {
            return isAdmin
                    ? postRepo.searchByLocation(location)
                    : postRepo.searchByLocationForUser(location);
        }
    }

    public void updateExpiredStatus(){
        postRepo.updateExpiredStatus();
    }

    public void updatePost(Post post){
        User user = requireLoggedInUser();
        if (post == null) {
            throw new ValidationException("Post cannot be null.");
        }
        requireOwnerOrAdmin(user, post);
        postRepo.updatePost(post);
    }

    public void deletePost(long postID){
        User user = requireLoggedInUser();
        Post post = postRepo.findById(postID);
        if (post == null) {
            throw new ValidationException("Post does not exist.");
        }
        requireOwnerOrAdmin(user, post);
        if (post.isDeleted()) {
            throw new ValidationException("Post is already deleted.");
        }
        postRepo.deletePost(postID);
    }

    // Credit: Nina — admin-only restore for soft-deleted posts
    public void restorePost(long postID) {
        requireAdmin();
        Post post = postRepo.findById(postID);
        if (post == null) {
            throw new ValidationException("Post does not exist.");
        }
        if (!post.isDeleted()) {
            throw new ValidationException("Post is not deleted.");
        }
        postRepo.restorePost(postID);
    }

    private User requireLoggedInUser() {
        User user = UserSession.getInstance().getCurrentUser();
        if (user == null) {
            throw new AuthorizationException("Your session has expired. Please log in again.");
        }
        return user;
    }

    private void requireAdmin() {
        if (!requireLoggedInUser().isAdmin()) {
            throw new AuthorizationException("Admin privileges are required for this action.");
        }
    }

    private void requireOwnerOrAdmin(User user, Post post) {
        if (!user.isAdmin() && post.getOwnerID() != user.getUserID()) {
            throw new AuthorizationException("You can only modify your own posts.");
        }
    }

    public List<Post> search(String keyword, String category, String location) {
        return postRepo.search(keyword, category, location, isAdmin());
    }

    public List<Post> search(String keyword, String category, String location, String statusFilter) {
        return postRepo.search(keyword, category, location, statusFilter, isAdmin());
    }

    // active, unclaimed, non-deleted posts (same tab 1 view for users, guests, and admins)
    public List<Post> searchActive(String keyword, String category, String location) {
        return postRepo.search(keyword, category, location, false);
    }

    // Credit: Nina — all posts including claimed, expired, and deleted with status filtering (admin "All" tab)
    public List<Post> searchAllForAdmin(String keyword, String category, String location, String statusFilter) {
        requireAdmin();
        return postRepo.search(keyword, category, location, statusFilter, true);
    }

    // unclaimed posts expired within the last month for the police custody tab
    public List<Post> searchRecentlyExpiredForUser(String keyword, String category, String location) {
        return postRepo.searchRecentlyExpiredForUser(keyword, category, location);
    }

    public void createPost(Post post){
        postRepo.save(post);
    }
}
