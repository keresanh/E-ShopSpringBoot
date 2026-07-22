package ear.semestralni_projekt.ear_semestralka.security;

import ear.semestralni_projekt.ear_semestralka.model.User;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    public static User getCurrentUser() {
        final UserDetailsImpl ud = getCurrentUserDetails();
        return ud != null ? ud.getUser() : null;
    }

    public static UserDetailsImpl getCurrentUserDetails() {
        final SecurityContext context = SecurityContextHolder.getContext();
        if (context.getAuthentication() != null && context.getAuthentication().getPrincipal() instanceof UserDetailsImpl) {
            return (UserDetailsImpl) context.getAuthentication().getPrincipal();
        }
        return null;
    }

    public static boolean isAuthenticatedAnonymously() {
        return getCurrentUserDetails() == null;
    }
}