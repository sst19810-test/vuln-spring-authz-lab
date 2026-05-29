package com.acme.sastlab.service;

import com.acme.sastlab.model.AppUser;
import com.acme.sastlab.repository.AppUserRepository;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    private final AppUserRepository userRepository;

    public AdminService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * VULNERABLE: CWE-862 / CWE-863.
     * This annotation looks protective, but method security is intentionally not enabled in SecurityConfig.
     * A SAST rule should not blindly trust @PreAuthorize unless @EnableMethodSecurity is present.
     */
    @PreAuthorize("hasRole('ADMIN')")
    public AppUser disableUser(Long id) {
        AppUser user = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        user.setEnabled(false);
        return userRepository.save(user);
    }

    /**
     * VULNERABLE: CWE-862 / CWE-863.
     * Same ineffective method-level annotation issue.
     */
    @PreAuthorize("hasRole('ADMIN')")
    public List<AppUser> exportAllUsers() {
        return userRepository.findAll();
    }
}
