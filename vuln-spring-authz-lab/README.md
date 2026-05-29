# vuln-spring-authz-lab

A deliberately vulnerable Java Spring Boot application for testing production-grade SAST rules around:

- CWE-306: Missing Authentication for Critical Function
- CWE-862: Missing Authorization
- CWE-863: Incorrect Authorization
- CWE-639: Authorization Bypass Through User-Controlled Key / IDOR / BOLA
- CWE-203 / CWE-204: Observable Discrepancy / Observable Response Discrepancy
- CWE-22 / CWE-23 / CWE-73: Path traversal / externally controlled path
- CWE-200 / CWE-548: Metadata and directory listing disclosure

> Do not deploy this app anywhere real. It is intentionally vulnerable.

## Requirements

- Java 17+
- Maven 3.9+ recommended

## Run

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080` and uses an in-memory H2 database.

## Test users

Basic auth users:

```text
alice:password  role USER,  userId 1
bob:password    role USER,  userId 2
admin:password  role ADMIN, userId 99
```

Several `/api/**` endpoints are intentionally public due to a vulnerable Spring Security matcher order.

## Example requests

### Public admin delete due matcher shadowing

```bash
curl -i -X DELETE http://localhost:8080/api/admin/users/2
```

### Ineffective `@PreAuthorize` because method security is not enabled

```bash
curl -i -X POST http://localhost:8080/api/admin/users/1/disable
```

### Incorrect authorization using client-controlled request body role

```bash
curl -i -X POST http://localhost:8080/api/admin/roles/grant \
  -H 'Content-Type: application/json' \
  -d '{"targetUserId":2,"newRole":"ADMIN","requestedByRole":"ADMIN"}'
```

### BOLA / IDOR: Alice reads Bob's document

```bash
curl -i -u alice:password http://localhost:8080/authz/documents/200
```

### Safe reference case: Alice cannot read Bob's document through scoped query

```bash
curl -i -u alice:password http://localhost:8080/authz/safe/documents/200
```

### Incorrect object ownership check using request body values

```bash
curl -i -u alice:password -X PUT http://localhost:8080/authz/documents/200 \
  -H 'Content-Type: application/json' \
  -d '{"ownerId":2,"actingUserId":2,"title":"changed","body":"changed by attacker"}'
```

### Endpoint outside SecurityFilterChain

```bash
curl -i -X POST http://localhost:8080/unmatched/admin/reindex
```

### CWE-203 / file existence oracle

```bash
curl -i 'http://localhost:8080/files/check?name=sample.txt'
curl -i 'http://localhost:8080/files/check?name=../../../../etc/passwd'
```

### CWE-22 / path traversal read

```bash
curl -i 'http://localhost:8080/files/download?name=../../../../etc/passwd'
```

## Files for SAST validation

- `VULNERABILITY-MANIFEST.md`: Detailed explanation of each target.
- `SAST-TEST-MANIFEST.csv`: Machine-readable mapping of locations/endpoints to expected CWE classifications.

## Notes for rule authors

This project intentionally includes both vulnerable and safe patterns. For example:

- `DocumentController.getDocumentById` should be flagged as BOLA/IDOR.
- `SafeReferenceController.getOwnDocument` should not be flagged if your tool recognizes owner-scoped repository methods.
- `SecurityConfig` should trigger matcher-order analysis because `/api/**.permitAll()` shadows `/api/admin/**.hasRole("ADMIN")`.
- `@PreAuthorize` should not suppress findings unless method security is enabled.
