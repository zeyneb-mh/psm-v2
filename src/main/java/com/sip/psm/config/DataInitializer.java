package com.sip.psm.config;

import com.sip.psm.entity.ERole;
import com.sip.psm.entity.Role;
import com.sip.psm.entity.User;
import com.sip.psm.repository.RoleRepository;
import com.sip.psm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Au demarrage : cree les 2 roles et un compte ADMIN s'ils n'existent pas. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    public DataInitializer(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder encoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        for (ERole r : ERole.values()) {
            if (roleRepository.findByLibelle(r).isEmpty()) {
                roleRepository.save(new Role(r));
            }
        }

        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setPassword(encoder.encode(adminPassword));
            admin.setNom("Admin");
            admin.setPrenom("PSM");
            admin.setRoles(Set.of(roleRepository.findByLibelle(ERole.ADMIN).orElseThrow()));
            userRepository.save(admin);
            System.out.println(">>> Compte admin cree : " + adminEmail);
        }
    }
}
