package asuHelloWorldJavaFX;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

/**
 * Unit tests for {@link RoleAccess}: a user can enter only the roles an admin granted.
 *
 * @author Genelle Jenkins
 */
class RoleAccessTest {

    @Test
    @DisplayName("Stored role string parses with trailing comma and mixed case")
    void parsesStoredRoles() {
        Set<String> roles = RoleAccess.parse("student, Instructor,");
        assertEquals(2, roles.size());
        assertTrue(roles.contains("STUDENT"));
        assertTrue(roles.contains("INSTRUCTOR"));
    }

    @Test
    @DisplayName("A student cannot enter the Admin role")
    void studentCannotBecomeAdmin() {
        assertFalse(RoleAccess.canEnter("STUDENT,", "Admin"));
        assertFalse(RoleAccess.canEnter("STUDENT,INSTRUCTOR,", "ADMIN"));
    }

    @Test
    @DisplayName("Users can enter roles they hold")
    void heldRolesAllowed() {
        assertTrue(RoleAccess.canEnter("STUDENT,INSTRUCTOR,", "Instructor"));
        assertTrue(RoleAccess.canEnter("ADMIN,STUDENT,", "admin"));
    }

    @Test
    @DisplayName("Unknown, empty, or null roles grant nothing")
    void unknownRolesIgnored() {
        assertTrue(RoleAccess.parse(null).isEmpty());
        assertTrue(RoleAccess.parse("SUPERUSER,").isEmpty());
        assertFalse(RoleAccess.canEnter("", "STUDENT"));
        assertFalse(RoleAccess.canEnter("STUDENT,", null));
    }
}
