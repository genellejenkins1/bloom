package asuHelloWorldJavaFX;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * <p> DatabaseConnection Class </p>
 * 
 * <p> Description: This class handles the connection to the SQLite database used by the application.
 * It provides methods to establish the database connection and initialize the necessary tables. 
 * These include the Users table, which stores user information and roles, and the Invitations table, 
 * which handles user invitations. </p>
 * 
 * <p> The `connect` method establishes the database connection, and the `createUsersTable` and 
 * `createInvitationsTable` methods ensure the existence of the necessary tables. 
 * The `initializeDatabase` method is used to initialize the database and create these tables 
 * when the application starts. </p>
 * 
 * @authors Neeharika Mandadapu, Genelle Jenkins, Siddharth Sanjay, Krutarth Thakkar, Monil Patel
 * 
 * @version 1.00 2024-10-09 Initial implementation of database connection and table creation.
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    // Database connection string
    private static final String URL = "jdbc:sqlite:appDatabase.db";

    // Method to establish a connection to the database
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Method to create the Users table
    public static void createUsersTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS Users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL, "
                + "password TEXT NOT NULL, "
                + "first_name TEXT, "
                + "middle_name TEXT, "
                + "last_name TEXT, "
                + "preferred_name TEXT, "
                + "email TEXT, "
                + "role TEXT NOT NULL, "
                + "is_admin BOOLEAN NOT NULL, "
                + "is_set_up BOOLEAN NOT NULL);";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to create the Invitations table
    public static void createInvitationsTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS Invitations ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL, "
                + "email TEXT NOT NULL, "
                + "invitation_code TEXT NOT NULL, "
                + "role TEXT NOT NULL, "
                + "is_used BOOLEAN DEFAULT 0);";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to create the HelpArticles table (soft delete via the deleted flag)
    public static void createHelpArticlesTable() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS HelpArticles ("
                + "id INTEGER PRIMARY KEY, "
                + "title TEXT NOT NULL, "
                + "description TEXT, "
                + "keywords TEXT, "
                + "group_name TEXT, "
                + "body TEXT, "
                + "level TEXT, "
                + "links TEXT, "
                + "deleted BOOLEAN NOT NULL DEFAULT 0);";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to initialize all required tables (Users, Invitations, and HelpArticles)
    public static void initializeDatabase() {
        try (Connection conn = connect()) {
            if (conn != null) {
                createUsersTable();
                createInvitationsTable();
                createHelpArticlesTable();
                System.out.println("Database initialization complete.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
