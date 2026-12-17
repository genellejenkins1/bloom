package asuHelloWorldJavaFX;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * <p> RoleAccess Class </p>
 *
 * <p> Pure (UI-free) role logic so it can be unit-tested. Roles are stored on a user
 * as a comma-separated string assigned by the admin at invitation time, for example
 * {@code "STUDENT,INSTRUCTOR,"}. A user may only enter a role they actually hold. </p>
 *
 * @author Genelle Jenkins
 */
public final class RoleAccess {

    public static final String ADMIN = "ADMIN";
    public static final String INSTRUCTOR = "INSTRUCTOR";
    public static final String STUDENT = "STUDENT";

    private RoleAccess() { }

    /** Parse a stored role string into a normalized, ordered set of known roles. */
    public static Set<String> parse(String stored) {
        Set<String> roles = new LinkedHashSet<>();
        if (stored == null) {
            return roles;
        }
        for (String raw : stored.split(",")) {
            String r = raw.trim().toUpperCase(Locale.ROOT);
            if (r.equals(ADMIN) || r.equals(INSTRUCTOR) || r.equals(STUDENT)) {
                roles.add(r);
            }
        }
        return Collections.unmodifiableSet(roles);
    }

    /** True only if {@code requested} is one of the roles in {@code stored}. */
    public static boolean canEnter(String stored, String requested) {
        if (requested == null) {
            return false;
        }
        return parse(stored).contains(requested.trim().toUpperCase(Locale.ROOT));
    }
}
