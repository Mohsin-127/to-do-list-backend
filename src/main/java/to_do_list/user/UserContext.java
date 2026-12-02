package to_do_list.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Resolves the user that owns the current request's todos.
 *
 * <p>Temporary implementation for the CRUD phase: everything belongs to the
 * seeded {@code demo} user. When JWT authentication is added, replace this with
 * the authenticated principal from the {@code SecurityContext}.</p>
 */
@Component
@RequiredArgsConstructor
public class UserContext {

    public static final String DEMO_USERNAME = "demo";

    private final UserRepository users;

    public User currentUser() {
        return users.findByUsername(DEMO_USERNAME)
                .orElseThrow(() -> new IllegalStateException(
                        "Demo user is missing. Restart the application to seed it."));
    }

    public Long currentUserId() {
        return currentUser().getId();
    }
}
