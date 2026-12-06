package com.lostandfound.services;

import com.lostandfound.exception.AuthorizationException;
import com.lostandfound.exception.ValidationException;
import com.lostandfound.model.Claim;
import com.lostandfound.model.Post;
import com.lostandfound.model.User;
import com.lostandfound.model.UserSession;
import com.lostandfound.repo.DbPostsRepository;

import java.util.List;

public class ClaimService {
    private final DbPostsRepository myRepo;

    public ClaimService(DbPostsRepository myRepo) {
        this.myRepo = myRepo;
    }

    public List<Claim> getClaimsForPost(Post post) {
        requireAdminSession();
        if (post == null) {
            throw new ValidationException("Post cannot be null.");
        }
        return myRepo.findClaims(post.getProductID());
    }

    // helper method to move as much claim logic out of controller frame as I find possible
    public boolean submitClaim(User user, Post post){
        // check log
        if(user == null){
            throw new AuthorizationException("You MUST be logged in to perform this action!");
        }

        // check admin status
        if (user.isAdmin()) {
            throw new AuthorizationException("Admins cannot submit claims.");
        }

        if (post == null) {
            throw new ValidationException("Post cannot be null.");
        }

        // check if the post has been claimed
        if ("claimed".equalsIgnoreCase(post.getStatus())) {
            throw new ValidationException("This post has already been claimed!");
        }

        // true = claim submitted, false = user already submitted a claim
        return myRepo.createClaim(post.getProductID(), user.getUserID());
    }

    // get the list of claims
    public List<Claim> getClaims(Post post){
        requireAdminSession();
        if (post == null) {
            throw new ValidationException("Post cannot be null.");
        }
        return myRepo.findClaims(post.getProductID());
    }

    // tell the database
    public void approveClaim(Post post, Claim approvedClaim){
        requireAdminSession();
        if (post == null || approvedClaim == null) {
            throw new ValidationException("Post and claim cannot be null.");
        }
        post.setStatus("claimed");
        post.setClaimerID(approvedClaim.getUserID());
        myRepo.updateListingStatus(post);
        myRepo.updateClaim(approvedClaim.getClaimID(), "claimed");
//        myRepo.deleteClaim(approvedClaim.getClaimID());
    }

    public void rejectClaim(long claimID){
        requireAdminSession();
        myRepo.updateClaim(claimID,"rejected");
//        myRepo.deleteClaim(claimID);
    }

    public void deleteClaim(long claimID){
        requireAdminSession();
        myRepo.deleteClaim(claimID);
    }

    private void requireAdminSession() {
        User current = UserSession.getInstance().getCurrentUser();
        if (current == null) {
            throw new AuthorizationException("Your session has expired. Please log in again.");
        }
        if (!current.isAdmin()) {
            throw new AuthorizationException("Admin privileges are required for this action.");
        }
    }

}
