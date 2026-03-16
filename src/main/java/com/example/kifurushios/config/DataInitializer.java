package com.example.kifurushios.config;

import com.example.kifurushios.entity.Role;
import com.example.kifurushios.entity.User;
import com.example.kifurushios.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception{
        // check if admin exist, if not, create one
        if(!userRepository.existsByUsername("admin")){
            User admin = User.builder()
                    .username("admin")
                    .email("admin@Kifurushi.com")
                    .password(passwordEncoder.encode("password123!"))
                    .role(Role.ADMIN)
                    .phoneNumber("0700000000")
                    .build();
            userRepository.save(admin);
            System.out.println("SUPER ADMIN CREATED");
        }
    }
}
