package hr.algebra.recipemealplanning.web.security;

import hr.algebra.recipemealplanning.domain.entity.AppUser;
import hr.algebra.recipemealplanning.domain.enums.UserRole;
import hr.algebra.recipemealplanning.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DemoUserSeeder implements ApplicationRunner {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (appUserRepository.count() > 0) {
            return;
        }
        appUserRepository.saveAll(List.of(
                new AppUser("admin", passwordEncoder.encode("Admin123!"), UserRole.ADMIN),
                new AppUser("planner", passwordEncoder.encode("Planner123!"), UserRole.PLANNER),
                new AppUser("viewer", passwordEncoder.encode("Viewer123!"), UserRole.VIEWER)));
    }
}
