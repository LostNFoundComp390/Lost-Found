package com.lostandfound.db;

import com.password4j.Password;

import java.sql.*;
// This is a temporary change just to demonstrate gitActions
public class DatabaseInitializer {
    public static void initialize(Database database) throws SQLException {
        try (Connection conn = database.getConnection()) {

            createUserTable(conn);
            createListingsTable(conn);
            createClaimsTable(conn);

            addMockUsers(conn);
            addMockPosts(conn);
        }
    }

    private static void testUpdateRow(Connection conn) {
        String sql = """
            
            INSERT INTO Users (role, username, password, email)\s
            VALUES ('User', 'Marc', 'asdfcvbn', 'a@b.c')
            ON CONFLICT(username)
            DO UPDATE SET
                role = excluded.role,
                password = excluded.password,
                email = excluded.email;
            """;

        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void createUserTable(Connection conn) {
        String sql = """
            CREATE TABLE IF NOT EXISTS Users (
            user_id INTEGER PRIMARY KEY AUTOINCREMENT,
            role TEXT NOT NULL,
            username TEXT NOT NULL UNIQUE,
            password TEXT NOT NULL,
            email TEXT NOT NULL
            )
            """;
        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void createListingsTable(Connection conn) {
        String sql = """
            CREATE TABLE IF NOT EXISTS Listings (
                listing_id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_name TEXT NOT NULL,
                photo TEXT,
                description TEXT,
                location TEXT,
                category TEXT,
                status TEXT,
                date_listed TEXT,
                expiration_date TEXT,
                value_status TEXT,
                is_expired INTEGER DEFAULT 0,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                user_id INTEGER NOT NULL,
                claimer_id INTEGER,
                FOREIGN KEY(user_id) REFERENCES Users(user_id),
                FOREIGN KEY(claimer_id) REFERENCES Users(user_id)
                )
            """;
        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        // Credit: Nina — safely add is_deleted if the SQLite database file already existed
        try (Statement st = conn.createStatement()) {
            st.execute("ALTER TABLE Listings ADD COLUMN is_deleted INTEGER NOT NULL DEFAULT 0");
        } catch (SQLException ignored) {
            // Column already exists
        }
    }

    private static void createClaimsTable(Connection conn){
        String sql = """
                CREATE TABLE IF NOT EXISTS Claims (
                claim_id INTEGER PRIMARY KEY AUTOINCREMENT,
                listing_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                status TEXT NOT NULL DEFAULT 'pending',
                
                UNIQUE(listing_id, user_id),
                FOREIGN KEY(listing_id) REFERENCES Listings(listing_id),
                FOREIGN KEY(user_id) REFERENCES Users(user_id)
                )
                """;

        // do not allow multiple users to be accepted
        String sql1 = """
                CREATE UNIQUE INDEX IF NOT EXISTS one_accepted 
                ON Claims(listing_id) WHERE status = 'claimed' 
                """;

        try (Statement st = conn.createStatement()){
            // create the table
            st.execute(sql);
            // create the index which acts as a constraint
            st.execute(sql1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void addMockUsers(Connection conn) {

        String sql = "INSERT OR IGNORE INTO Users (role, username, password, email) VALUES(?, ?, ?, ?)";

        String[][] userRecords = {
            {"Admin", "admin", "password1234", "admin@campus.edu"},
            {"User", "michael", "dontleavemehere", "michael@campus.edu"},
            {"Admin", "DMFAdmin", "DanaMohlerFaria1234", "dmf_admin@campus.edu"},
            {"Admin", "Alex", "BlueSky2026", "alex_admin@campus.edu"},
            {"User", "Jordan", "coffeeandcode", "jordan@campus.edu"},
            {"User", "Taylor", "SunnyDay123", "taylor@campus.edu"},
            {"Admin", "Sam", "CampusAdmin1", "sam_admin@campus.edu"},
            {"User", "Casey", "letmeinplease", "casey@campus.edu"}
        };

        try {
            PreparedStatement pstm = conn.prepareStatement(sql);

            for (String[] record : userRecords) {
                String role = record[0];
                String username = record[1];
                String plainTextPassword = record[2];
                String email = record[3];

                String hashedPassword = Password.hash(plainTextPassword).withBcrypt().getResult();

                pstm.setString(1, role);
                pstm.setString(2, username);
                pstm.setString(3, hashedPassword);
                pstm.setString(4, email);

                pstm.executeUpdate();
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void addMockPosts(Connection conn){

        String sql = """
            INSERT OR IGNORE INTO Listings (
                listing_id, product_name, photo, description, location, category, 
                status, date_listed, expiration_date, value_status, is_expired, user_id
            ) VALUES
            (101, 'Water Bottle', 'hydroflask.jpg', 'Black Hydroflask', 'DMF', 'Accessories', 'Unclaimed', '2026-09-28', '2026-10-28', 'Standard', 0, 3),
            (102, 'Airpods', 'airpods.jpg', 'White AirPods Pro 3rd Generation', 'Burnell Hall', 'Electronics', 'Unclaimed', '2026-10-01', '2026-11-01', 'High', 0, 1),
            (103, 'Laptop', 'macbook.jpg', 'Blue Apple MacBook Air', 'Maxwell Library', 'Electronics', 'Claimed', '2026-10-03', '2026-11-03', 'High', 0, 7),
            (104, 'Wireless headphones', 'headphones.jpg', 'Pink noise canceling overear headphones', 'RSU', 'Electronics', 'Unclaimed', '2026-10-09', '2027-01-01', 'High', 0, 1),
            (105, 'Vintage leather jacket', 'jacket.jpg', 'Genuine brown leather and men''s medium', 'Bear''s Den RSU', 'Clothing', 'Unclaimed', '2026-06-13', '2026-10-15', 'Standard', 0, 3),
            (106, 'Canvas tote bag', 'canvas_tote_bag.jpg', 'Large cream-colored canvas tote bag with navy-blue shoulder straps and a small embroidered university logo near the bottom corner. The bag contains a spiral notebook with handwritten class notes, a reusable stainless-steel coffee cup, several pens, and a black zippered pouch. It was found resting underneath a table near a study area.', 'Maxwell Library', 'Accessories', 'Unclaimed', '2026-10-09', '2026-11-09', 'Standard', 0, 4),
            (108, 'Winter coat', 'winter_coat.jpg', 'Dark green insulated winter coat with a hood trimmed in faux fur, two large front pockets with snap closures, and a silver zipper that runs down the center. A pair of knit gloves was found inside the left pocket. The coat appears lightly worn and has no visible personal identification on the outside.', 'Hunt Hall', 'Clothing', 'Unclaimed', '2026-10-07', '2027-01-07', 'Standard', 0, 3),
            (109, 'Black backpack', 'black_backpack.jpg', 'Medium-sized black backpack with padded shoulder straps, a front organizer pocket, two mesh side pockets, and a reflective strip across the lower front panel. Inside are several empty folders, a charging cable, a calculator, and a notebook with no clearly visible owner name. The bag was left near a seating area.', 'Crimson Hall', 'Bags', 'Unclaimed', '2026-10-01', '2026-11-01', 'Low', 0, 7),
            (110, 'Black sunglasses', 'black_sunglasses.jpg', 'Standard cheap pair of sunglasses.','RSU','Accessories','Unclaimed','2026-12-06','2027-01-06','Low', 0, 3);
           """;

        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
