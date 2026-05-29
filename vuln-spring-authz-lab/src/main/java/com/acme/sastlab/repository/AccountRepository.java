package com.acme.sastlab.repository;

import com.acme.sastlab.model.Account;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByIdAndOwnerId(Long id, Long ownerId);
}
