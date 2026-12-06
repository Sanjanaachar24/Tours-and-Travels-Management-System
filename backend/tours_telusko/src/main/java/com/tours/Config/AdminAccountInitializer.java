
package com.tours.Config;

import com.tours.Entities.Users;
import com.tours.Repo.UserRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountInitializer {

    @Bean
    public CommandLineRunner createAdmin(
            UserRepo userRepo,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String email = System.getenv("ADMIN_EMAIL");
            String password = System.getenv("ADMIN_PASSWORD");

            if (email == null || email.isBlank()
                    || password == null || password.isBlank()) {
                System.out.println(
                    "Admin creation skipped: ADMIN_EMAIL or ADMIN_PASSWORD is not configured."
                );
                return;
            }

            if (!userRepo.existsByEmail(email)) {

                Users admin = Users.builder()
                        .name("Admin")
                        .email(email)
                        .password(passwordEncoder.encode(password))
                        .contactNumber(null)
                        .role("ROLE_ADMIN")
                        .enabled(true)
                        .build();

                userRepo.save(admin);

                System.out.println("Admin account created successfully!");

            } else {
                System.out.println("Admin account already exists!");
            }
        };
    }
}
