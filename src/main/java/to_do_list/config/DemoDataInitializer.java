package to_do_list.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import to_do_list.user.User;
import to_do_list.user.UserContext;
import to_do_list.user.UserRepository;

/**
 * Seeds a demo user so the CRUD endpoints have an owner before authentication
 * is implemented. This can be removed once real registration is in place.
 */
@Component
@RequiredArgsConstructor
public class DemoDataInitializer implements ApplicationRunner {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByUsername(UserContext.DEMO_USERNAME)) {
            return;
        }

        User user = new User();
        user.setUsername(UserContext.DEMO_USERNAME);
        user.setEmail("demo@example.com");
        user.setPassword(passwordEncoder.encode("demo1234"));
        users.save(user);
    }
}
