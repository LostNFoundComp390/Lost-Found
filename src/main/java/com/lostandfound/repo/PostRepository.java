package com.lostandfound.repo;

import com.lostandfound.model.Post;

import java.util.List;

public interface PostRepository {
    /**
     * Searches for all posts
     * @return {@link List}
     */
    List<Post> findAll ();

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

    void updatePost(Post post);

    void deletePost(long listingID);

    List<Post> searchByKeywordForUser(String keyword);

    List<Post> searchByKeyword(String keyword);

    /**
     * Searches the database for the requested category then returns a list of all the rows
     * @param category
     * @return {@link List<Post>} of post
     */
    List<Post> searchCategory(String category);

    List<Post> searchByLocationForUser(String location);

    List<Post> searchByLocation(String location);

    List<Post> findAllForUser();

    void updateExpiredStatus();

    List<Post> search(String keyword, String category, String location, boolean isAdmin);

    // unclaimed posts expired within the past month
    List<Post> searchRecentlyExpiredForUser(String keyword, String category, String location);
}
