package com.koda.kodaticket.config;

import com.koda.kodaticket.entity.Role;
import com.koda.kodaticket.entity.RoleName;
import com.koda.kodaticket.entity.User;
import com.koda.kodaticket.repository.RoleRepository;
import com.koda.kodaticket.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Membuat SUPER_ADMIN awal agar role lain bisa diberikan lewat API. */
@Component
public class SuperAdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SuperAdminInitializer.class);

    private final SuperAdminProperties properties;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public SuperAdminInitializer(SuperAdminProperties properties, UserRepository userRepository,
                                 RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.properties = properties;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (properties.password() == null || properties.password().isBlank()) {
            log.info("Bootstrap SUPER_ADMIN dilewati karena password tidak diset");
            return;
        }
        if (userRepository.existsByUsernameIgnoreCase(properties.username())) {
            return;
        }
        Role role = roleRepository.findByName(RoleName.SUPER_ADMIN)
                .orElseThrow(() -> new IllegalStateException("Role SUPER_ADMIN belum tersedia, cek migration V7"));
        User admin = new User(properties.username(), properties.email().toLowerCase(),
                passwordEncoder.encode(properties.password()), properties.fullName());
        admin.addRole(role);
        userRepository.save(admin);
        log.warn("SUPER_ADMIN '{}' dibuat. Pastikan password diganti di environment non-lokal.",
                properties.username());
    }
}
