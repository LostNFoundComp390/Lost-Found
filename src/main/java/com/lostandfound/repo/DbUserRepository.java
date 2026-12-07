package com.lostandfound.repo;

import com.lostandfound.db.Database;
import com.lostandfound.exception.DataAccessException;
import com.lostandfound.model.User;
import com.lostandfound.model.UserPublic;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * This class exists to allow CRUD operations on User
 */
public class DbUserRepository implements UserRepository {

    private final Database db;

    public DbUserRepository(Database db) {
        this.db = db;
    }

    @Override
    public boolean exists(String username) {
        String sql = "SELECT 1 FROM Users WHERE Username = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public User findByUsername(String username) {
        if (!exists(username)) return null;

        String sql = "SELECT user_id, role, username, password, email FROM Users WHERE username = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()){
                return User.of(
                    rs.getInt("user_id"),
                    rs.getString("role"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("email")
                );}else{
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public void save(User user) {
        String sql = """
            INSERT INTO Users (role, username, password, email) VALUES(?, ?, ?, ?)
            ON CONFLICT(username)
            DO UPDATE SET
                role = excluded.role,
                password = excluded.password,
                email = excluded.email
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getRole());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getEmail());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public List<UserPublic> findAll() {
        List<UserPublic> users = new ArrayList<>();

        String sql = "SELECT * FROM users";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery(sql);
            while(rs.next()) {
                users.add(
                    UserPublic.of(
                        rs.getString("role"),
                        rs.getString("username"),
                        rs.getString("email")
                )
            );
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
        return users;
    }

    @Override
    public void delete(String username) {
        String deletePosts = "DELETE FROM Posts WHERE owner_id = (SELECT user_id FROM Users WHERE username = ?)";
        String deleteClaims = "DELETE FROM Claims WHERE user_id = (SELECT user_id FROM Users WHERE username = ?)";
        String deleteUser = "DELETE FROM Users WHERE username = ?";

        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psPosts = conn.prepareStatement(deletePosts);
                 PreparedStatement psClaims = conn.prepareStatement(deleteClaims);
                 PreparedStatement psUser = conn.prepareStatement(deleteUser)) {

                psPosts.setString(1, username);
                psPosts.executeUpdate();

                psClaims.setString(1, username);
                psClaims.executeUpdate();

                psUser.setString(1, username);
                psUser.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public void updateUsername(int userId, String newUsername) {
        String sql = "UPDATE Users SET username = ? WHERE user_id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newUsername);
            ps.setInt(2, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updatePassword(int userId, String hashedPassword) {
        String sql = "UPDATE Users SET password = ? WHERE user_id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, hashedPassword);
            ps.setInt(2, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public void updateEmail(int userId, String newEmail) {
        String sql = "UPDATE Users SET email = ? WHERE user_id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newEmail);
            ps.setInt(2, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
