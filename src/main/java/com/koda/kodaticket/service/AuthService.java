package com.koda.kodaticket.service;

import com.koda.kodaticket.dto.AuthResponse;
import com.koda.kodaticket.dto.LoginRequest;
import com.koda.kodaticket.dto.RegisterRequest;
import com.koda.kodaticket.dto.UserResponse;
import com.koda.kodaticket.entity.Role;
import com.koda.kodaticket.entity.RoleName;
import com.koda.kodaticket.entity.User;
import com.koda.kodaticket.exception.DuplicateResourceException;
import com.koda.kodaticket.repository.RoleRepository;
import com.koda.kodaticket.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateResourceException("Username '" + username + "' sudah digunakan");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email '" + email + "' sudah terdaftar");
        }

        // Role default untuk setiap registrasi adalah CUSTOMER
        Role customerRole = roleRepository.findByName(RoleName.CUSTOMER)
                .orElseThrow(() -> new IllegalStateException("Role CUSTOMER belum tersedia, cek migration V6"));

        User user = new User(username, email, passwordEncoder.encode(request.password()), request.fullName().trim());
        user.addRole(customerRole);
        return UserResponse.from(userRepository.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        String identity = request.username().trim();
        User user = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(identity, identity)
                .filter(User::isEnabled)
                .filter(found -> passwordEncoder.matches(request.password(), found.getPassword()))
                .orElseThrow(() -> new BadCredentialsException("Username/email atau password salah"));

        return AuthResponse.bearer(jwtService.generateAccessToken(user), jwtService.expiresInSeconds());
    }

    public UserResponse currentUser(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .filter(User::isEnabled)
                .map(UserResponse::from)
                .orElseThrow(() -> new BadCredentialsException("Token tidak lagi valid untuk pengguna ini"));
    }
}
