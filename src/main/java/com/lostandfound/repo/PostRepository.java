package com.lostandfound.repo;

import com.lostandfound.model.Post;

import java.util.List;

public interface PostRepository {
    /**
     * Searches for all posts
     * @return {@link List}
     */
    List<Post> findAll();

    List<Post> findAllForUser();

    /**
     * Save a new post into the database
     * @param post
     * @return the post id
     */
    long save(Post post);

    /**
     * Search the DB for a single post based on the ID
     * @param ID
     * @return {@link Post}
     */
    Post findById(long ID);

    /**
     * Searches the database for the requested category then returns a list of all the rows
     * @param category
     * @return {@link List<Post>} of post
     */
    List<Post> searchCategory(String category);

    List<Post> searchByKeywordForUser(String keyword);
    void updatePost(Post post);

    void deletePost(long listingID);

    // Credit: Nina — restores a soft-deleted post
    void restorePost(long listingID);

    List<Post> searchByKeyword(String keyword);

    List<Post> searchByLocationForUser(String location);
    List<Post> searchByLocation(String location);

    List<Post> search(String keyword, String category, String location, boolean isAdmin);

    // Credit: Nina — admin status-filtered search
    List<Post> search(String keyword, String category, String location, String statusFilter, boolean isAdmin);

    // unclaimed posts expired within the past month
    List<Post> searchRecentlyExpiredForUser(String keyword, String category, String location);

    void updateExpiredStatus();
}
