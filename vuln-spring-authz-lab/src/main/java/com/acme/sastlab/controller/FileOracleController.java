package com.acme.sastlab.controller;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/files")
public class FileOracleController {
    @Value("${lab.upload-dir:./lab-uploads}")
    private String uploadDir;

    @PostConstruct
    void createFixtureFiles() throws IOException {
        Path root = Path.of(uploadDir);
        Files.createDirectories(root);
        Path sample = root.resolve("sample.txt");
        if (!Files.exists(sample)) {
            Files.writeString(sample, "SAST lab sample file", StandardCharsets.UTF_8);
        }
    }

    /**
     * VULNERABLE: CWE-203 / CWE-204 with CWE-22/CWE-73 root cause.
     * Attacker-controlled name is appended to uploadDir and then used in file.exists().
     * The true/false result is externally observable through 200 vs 404.
     */
    @GetMapping("/check")
    public ResponseEntity<String> checkFileExistence(@RequestParam String name) {
        File file = new File(uploadDir + "/" + name);
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok("FOUND");
    }

    /**
     * VULNERABLE: CWE-22.
     * Classic arbitrary file read via path traversal.
     */
    @GetMapping(value = "/download", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> downloadFile(@RequestParam String name) throws IOException {
        File file = new File(uploadDir + "/" + name);
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Files.readAllBytes(file.toPath()));
    }

    /**
     * VULNERABLE: CWE-200 / CWE-203.
     * Directly exposes file-size metadata for an attacker-controlled path.
     */
    @GetMapping("/size")
    public ResponseEntity<String> fileSize(@RequestParam String name) {
        File file = new File(uploadDir + "/" + name);
        return ResponseEntity.ok("size=" + file.length());
    }

    /**
     * VULNERABLE: CWE-548 / CWE-200 with CWE-22/CWE-73 root cause.
     * Allows attacker-controlled directory listing.
     */
    @GetMapping("/list")
    public ResponseEntity<List<String>> listDirectory(@RequestParam(defaultValue = ".") String name) {
        File file = new File(uploadDir + "/" + name);
        String[] entries = file.list();
        if (entries == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Arrays.asList(entries));
    }
}
