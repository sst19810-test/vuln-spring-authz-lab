package com.acme.sastlab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * DELIBERATELY VULNERABLE SECURITY CONFIGURATION.
 *
 * This class intentionally contains framework-level authorization mistakes for SAST validation:
 *
 * 1. CWE-863: Incorrect Authorization via matcher shadowing.
 *    The broad /api/** permitAll() rule appears before the restrictive /api/admin/** rule.
 *    Therefore, /api/admin/** is effectively public.
 *
 * 2. CWE-306 / CWE-862: Missing protection for endpoints outside securityMatcher().
 *    The only SecurityFilterChain applies to /api/**, /authz/**, /files/**, and /public/**.
 *    Any controller outside those patterns, such as /unmatched/admin/reindex, is not protected
 *    by this Spring Security chain.
 *
 * 3. CWE-862 / CWE-863: @PreAuthorize annotations exist in services, but this project does NOT
 *    enable method security with @EnableMethodSecurity. Those annotations are intentionally inert.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain vulnerableSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**", "/authz/**", "/files/**", "/public/**")
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // VULNERABLE: CWE-863. This broad allow rule shadows the admin-only rule below.
                .requestMatchers("/api/**").permitAll()

                // VULNERABLE: This rule is effectively unreachable because /api/** matched first.
                .requestMatchers(HttpMethod.DELETE, "/api/admin/**").hasRole("ADMIN")

                // VULNERABLE: Authenticated-only is insufficient for object-level authorization.
                .requestMatchers("/authz/**").authenticated()

                // Intentionally public file endpoints used for CWE-203/CWE-22 test cases.
                .requestMatchers("/files/**").permitAll()
                .requestMatchers("/public/**").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    UserDetailsService users() {
        UserDetails alice = User.withUsername("alice")
            .password("{noop}password")
            .roles("USER")
            .build();

        UserDetails bob = User.withUsername("bob")
            .password("{noop}password")
            .roles("USER")
            .build();

        UserDetails admin = User.withUsername("admin")
            .password("{noop}password")
            .roles("ADMIN")
            .build();

        return new InMemoryUserDetailsManager(alice, bob, admin);
    }
}
