package com.lostandfound.services;

import com.lostandfound.exception.*;
import com.lostandfound.model.User;
import com.lostandfound.model.UserSession;
import com.lostandfound.repo.UserRepository;
import com.password4j.Password;

/**
 * This class coordinates between the UI and the Repos.
 *
 * <p>Ui --> Services --> Repositories</p>
 *
 */
public class UserService {

    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    /**
     * Verifies the user logic credential is valid by checking
     * that the username exists, and that the plain text password
     * will match the hashed password stored when hashed.
     *
     * @param username
     * @param password
     * @return A {@link User} if credentials match
     * @throws ValidationException if username or password is blank or null
     * @throws AuthenticationException if credentials do not match
     */
    public User login(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            throw new ValidationException("Username and password cannot be empty.");
        }

        User user = repo.findByUsername(username);
        if (user == null || !Password.check(password, user.getPassword()).withBcrypt()) {
            throw new AuthenticationException("Username or password is incorrect!");
        }

        UserSession.getInstance().setCurrentUser(user);
        return user;
    }

    /**
     * Checks whether a username is not blank and not yet taken.
     */
    public boolean isUsernameAvailable(String username) {
        return !isBlank(username) && !repo.exists(username);
    }

    /**
     * Registers a new user in the system
     *
     * @param role
     * @param username
     * @param password
     * @param email
     * @throws ValidationException if any required field is blank or null
     * @throws DuplicateUserException if the user already exists
     */
    public void register(String role, String username, String password, String email) {
        if (isBlank(role) || isBlank(username) || isBlank(password) || isBlank(email)) {
            throw new ValidationException("All fields are required.");
        }

        if (!repo.exists(username)) {
            String hashedPassword = hashPassword(password);
            User newUser = User.of(
                    role,
                    username,
                    hashedPassword,
                    email
            );
            repo.save(newUser);
        } else {
            throw new DuplicateUserException("User already exists");
        }

    }

    /**
     * Deletes user from system if it exists
     *
     * @param username
     * @throws AuthorizationException if current user is not a logged-in admin
     * @throws ValidationException if username is empty or null
     * @throws UserNotFoundException if user doesn't exist
     */
    public void delete(String username) {
        requireAdminSession();

        if (isBlank(username)) {
            throw new ValidationException("Username is empty");
        }
        if (!repo.exists(username)) {
            throw new UserNotFoundException("User doesn't exist");
        }
        repo.delete(username);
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

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String hashPassword(String plaintext) {
        return Password.hash(plaintext).withBcrypt().getResult();
    }

    public boolean changeUsername(User user, String newUsername) {
        if (isBlank(newUsername)) {
            return false;
        }

        if (repo.exists(newUsername)) {
            return false;
        }

        repo.updateUsername(user.getUserID(), newUsername);
        return true;
    }

    public boolean changePassword(User user, String newPassword) {
        if (isBlank(newPassword)) {
            return false;
        }
        String hashed = hashPassword(newPassword);
        repo.updatePassword(user.getUserID(), hashed);
        return true;
    }
    public boolean changeEmail(User user, String newEmail) {
        if (isBlank(newEmail)) {
            return false;
        }
        repo.updateEmail(user.getUserID(), newEmail);
        return true;
    }
}


