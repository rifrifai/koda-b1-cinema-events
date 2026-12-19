package com.koda.kodaticket.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String CUSTOMER = "CUSTOMER";
    private static final String CINEMA_ADMIN = "CINEMA_ADMIN";
    private static final String SUPER_ADMIN = "SUPER_ADMIN";

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Aturan dievaluasi berurutan; aturan pertama yang cocok yang dipakai.
     */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Autentikasi
                        .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                        .requestMatchers("/api/auth/me").authenticated()

                        // Administrasi
                        .requestMatchers("/api/admin/users/**").hasRole(SUPER_ADMIN)
                        .requestMatchers("/api/admin/bookings/**", "/api/admin/notifications/**")
                        .hasAnyRole(CINEMA_ADMIN, SUPER_ADMIN)

                        // Booking milik customer
                        .requestMatchers("/api/bookings/**").hasRole(CUSTOMER)

                        // Katalog: semua user login boleh membaca
                        .requestMatchers(HttpMethod.GET,
                                "/api/cinemas/**", "/api/studios/**", "/api/movies/**", "/api/showtimes/**")
                        .authenticated()

                        // Cinema (data induk): hanya SUPER_ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/cinemas").hasRole(SUPER_ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/api/cinemas/*").hasRole(SUPER_ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/cinemas/*").hasRole(SUPER_ADMIN)

                        // Studio, kursi, film, jadwal: CINEMA_ADMIN atau SUPER_ADMIN
                        .requestMatchers("/api/cinemas/**", "/api/studios/**", "/api/movies/**", "/api/showtimes/**")
                        .hasAnyRole(CINEMA_ADMIN, SUPER_ADMIN)

                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    /** Membaca claim "roles" pada token menjadi authority ROLE_CUSTOMER / ROLE_CINEMA_ADMIN / ROLE_SUPER_ADMIN. */
    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("roles");
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }
}
