package asuHelloWorldJavaFX;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** First-run setup must create every table and column the pages query. */
class DatabaseSchemaTest {

    @BeforeAll
    static void createTables() {
        DatabaseConnection.initializeDatabase();
    }

    private static Set<String> columns(String table) throws Exception {
        Set<String> names = new HashSet<>();
        try (Connection conn = DatabaseConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        }
        return names;
    }

    @Test
    void usersTableHasRoleAndSetupColumns() throws Exception {
        assertTrue(columns("Users").containsAll(
                Set.of("username", "password", "email", "role", "is_admin", "is_set_up")));
    }

    @Test
    void invitationsTableTracksUse() throws Exception {
        assertTrue(columns("Invitations").containsAll(
                Set.of("username", "email", "invitation_code", "role", "is_used")));
    }

    @Test
    void helpArticlesTableSupportsSoftDelete() throws Exception {
        assertTrue(columns("HelpArticles").containsAll(
                Set.of("id", "title", "description", "keywords", "group_name",
                        "body", "level", "links", "deleted")));
    }
}
