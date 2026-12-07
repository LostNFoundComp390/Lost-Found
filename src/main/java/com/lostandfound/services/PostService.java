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

    public List<Post> findAll() {
        boolean isAdmin = requireLoggedInUser().isAdmin();
        return isAdmin
            ? postRepo.findAll()
            : postRepo.findAllForUser();
    }

    public List<Post> searchByKeyword(String keyword) {
        boolean isAdmin = requireLoggedInUser().isAdmin();
        if(keyword == null || keyword.isBlank()) {
            return isAdmin
                ? postRepo.findAll()
                : postRepo.findAllForUser();
        }else{
            return isAdmin
                ? postRepo.searchByKeyword(keyword)
                : postRepo.searchByKeywordForUser(keyword);
        }
    }

    public List<Post> searchByLocation(String location){
        boolean isAdmin = requireLoggedInUser().isAdmin();
        if(location == null || location.isBlank()){
            return isAdmin
                    ? postRepo.findAll()
                    : postRepo.findAllForUser();
        }else{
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
        postRepo.deletePost(postID);
    }

    public void restorePost(long postID) {
        User user = requireLoggedInUser();
        if (!user.isAdmin()) {
            throw new AuthorizationException("Only admins can restore deleted posts.");
        }
        Post post = postRepo.findById(postID);
        if (post == null) {
            throw new ValidationException("Post does not exist.");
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

    private void requireOwnerOrAdmin(User user, Post post) {
        if (!user.isAdmin() && post.getOwnerID() != user.getUserID()) {
            throw new AuthorizationException("You can only modify your own posts.");
        }
    }

    public List<Post> search(String keyword, String category, String location, String statusFilter) {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new AuthorizationException("No logged-in user.");
        }

        boolean isAdmin = currentUser.isAdmin();
        return postRepo.search(keyword, category, location, statusFilter, isAdmin);
    }

    public void createPost(Post post){
        postRepo.save(post);
    }
}
