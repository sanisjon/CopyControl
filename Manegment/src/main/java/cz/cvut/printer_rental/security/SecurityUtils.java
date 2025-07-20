package cz.cvut.printer_rental.security;

import cz.cvut.printer_rental.model.User;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    /**
     * Retrieves the currently authenticated user from the security context.
     *
     * @return the currently authenticated {@link User} if available; otherwise, {@code null}.
     */
    public static User getCurrentUser() {
        final UserDetails ud = getCurrentUserDetails();
        return ud != null ? ud.getUser() : null;
    }

    /**
     * Retrieves the details of the currently authenticated user.
     * <p>
     * This method fetches the {@link UserDetails} object from the security context.
     * If no authentication is present or the principal is not an instance of {@code UserDetails},
     * it returns {@code null}.
     *
     * @return the {@link UserDetails} of the currently authenticated user, or {@code null}
     *         if no valid authentication is found in the security context.
     */
    public static UserDetails getCurrentUserDetails() {
        final SecurityContext context = SecurityContextHolder.getContext();
        if (context.getAuthentication() != null && context.getAuthentication().getPrincipal() instanceof UserDetails) {
            return (UserDetails) context.getAuthentication().getPrincipal();
        } else {
            return null;
        }
    }

    /**
     * Determines whether the current user is authenticated anonymously.
     *
     * @return {@code true} if there is no current authenticated user; {@code false} otherwise.
     */
    public static boolean isAuthenticatedAnonymously() {
        return getCurrentUserDetails() == null;
    }
}
