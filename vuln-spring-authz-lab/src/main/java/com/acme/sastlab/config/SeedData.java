package com.acme.sastlab.config;

import com.acme.sastlab.model.Account;
import com.acme.sastlab.model.AppUser;
import com.acme.sastlab.model.Document;
import com.acme.sastlab.repository.AccountRepository;
import com.acme.sastlab.repository.AppUserRepository;
import com.acme.sastlab.repository.DocumentRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedData {

    @Bean
    CommandLineRunner seedDatabase(
        AppUserRepository users,
        DocumentRepository documents,
        AccountRepository accounts
    ) {
        return args -> {
            users.save(new AppUser(1L, "alice", "USER", true));
            users.save(new AppUser(2L, "bob", "USER", true));
            users.save(new AppUser(99L, "admin", "ADMIN", true));

            documents.save(new Document(100L, 1L, "tenant-a", "Alice private plan", "Top secret Alice content"));
            documents.save(new Document(200L, 2L, "tenant-b", "Bob private plan", "Top secret Bob content"));
            documents.save(new Document(300L, 99L, "tenant-admin", "Admin report", "Sensitive admin report"));

            accounts.save(new Account(10L, 1L, new BigDecimal("1000.00")));
            accounts.save(new Account(20L, 2L, new BigDecimal("750.00")));
        };
    }
}
