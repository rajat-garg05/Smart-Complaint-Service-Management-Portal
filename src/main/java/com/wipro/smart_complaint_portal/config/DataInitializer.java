package com.wipro.smart_complaint_portal.config;

import com.wipro.smart_complaint_portal.entity.Role;
import com.wipro.smart_complaint_portal.entity.User;
import com.wipro.smart_complaint_portal.repository.RoleRepository;
import com.wipro.smart_complaint_portal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        createRoleIfNotFound("CUSTOMER");
        createRoleIfNotFound("ENGINEER");
        createRoleIfNotFound("ADMIN");

        createUserIfNotFound("customer.demo@example.com", "Customer", "Demo", "demo123", "CUSTOMER");
        createUserIfNotFound("engineer.demo@example.com", "Engineer", "Demo", "demo123", "ENGINEER");
        createUserIfNotFound("admin.demo@example.com", "Admin", "Demo", "demo123", "ADMIN");
    }

    private void createRoleIfNotFound(String roleName) {
        Optional<Role> roleOpt = roleRepository.findByName(roleName);
        if (roleOpt.isEmpty()) {
            Role role = new Role();
            role.setName(roleName);
            roleRepository.save(role);
        }
    }

    private void createUserIfNotFound(String email, String firstName, String lastName, String plainPassword, String roleName) {
        if (userRepository.findByEmail(email).isEmpty()) {
            Role role = roleRepository.findByName(roleName).orElseThrow(() -> new RuntimeException("Role not found"));
            User user = new User();
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setPassword(passwordEncoder.encode(plainPassword));
            user.setRole(role);
            user.setIsActive(true);
            userRepository.save(user);
        }
    }
}
