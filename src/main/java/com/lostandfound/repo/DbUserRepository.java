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
    public void delete(String username){

        String sql = "DELETE FROM Users WHERE username = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e);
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
}
