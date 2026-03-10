# Agent Instructions (AGENTS.md)

This file contains instructions and guidelines for AI coding agents operating in this repository.

## 1. Repository Overview
- **Type:** Java Spring Boot Project
- **Java Version:** 17
- **Build Tool:** Maven
- **Core Frameworks:** Spring Boot 3.5.x, MyBatis-Plus 3.5.x, ShardingSphere-JDBC 5.5.x
- **Key Functionality:** Custom data encryption using ShardingSphere SPI (e.g., `JsonFieldEncryptAlgorithm`), database routing, and MyBatis-Plus ORM integration.

## 2. Build, Run, and Lint Commands

### Build & Package
- **Compile only:** `mvn clean compile`
- **Build and package (skipping tests):** `mvn clean package -DskipTests`
- **Install to local maven repo:** `mvn clean install -DskipTests`

### Run
- **Run the Spring Boot application:** `mvn spring-boot:run`
- **Run via compiled jar:** `java -jar target/shardingsphere-encrypt-0.0.1-SNAPSHOT.jar`

### Linting & Formatting
- The project relies on standard Java IDE formatting. 
- Ensure unused imports are removed.
- Avoid wildcard imports (e.g., `import java.util.*;`) unless absolutely necessary.

## 3. Test Commands

We use JUnit 5 (Jupiter) provided by `spring-boot-starter-test`.

### Run all tests
```bash
mvn test
```

### Run a single test class
```bash
mvn test -Dtest=ClassNameTest
# Example: mvn test -Dtest=UserInfoServiceTest
```

### Run a specific test method within a class
```bash
mvn test -Dtest=ClassNameTest#methodName
# Example: mvn test -Dtest=UserInfoServiceTest#testJsonEncrypt
```

## 4. Architecture & Framework Guidelines

### Spring Boot & MyBatis-Plus
- Follow the standard layered architecture: `Controller` -> `Service` -> `Mapper`.
- Use MyBatis-Plus `ServiceImpl<M, T>` and `BaseMapper<T>` for standard CRUD operations to reduce XML boilerplate.
- Map database tables to entities using `@TableName`, `@TableId`, and `@TableField` annotations.

### ShardingSphere Integration
- Custom algorithms (like `EncryptAlgorithm`) must be stateless and thread-safe.
- Remember to register custom ShardingSphere SPI implementations in `src/main/resources/META-INF/services/org.apache.shardingsphere.encrypt.spi.EncryptAlgorithm`.
- YAML configurations (`sharding.yaml`, `application.yaml`) must be kept structurally valid. Do not nest properties under incorrectly scoped keys (e.g., `druid` properties go directly under the datasource, not nested).

### Dependencies
- Use **Lombok** (`@Data`, `@Slf4j`, `@Getter`, `@Setter`, `@NoArgsConstructor`) to minimize boilerplate code. Do not manually write getters, setters, or toString methods unless custom logic is required.
- Use **FastJSON** (`com.alibaba.fastjson.JSON`, `JSONObject`, `JSONArray`) for JSON parsing and serialization as per the existing codebase standard.

## 5. Coding Style & Naming Conventions

### Naming
- **Classes/Interfaces:** PascalCase (e.g., `JsonFieldEncryptAlgorithm`).
- **Methods/Variables:** camelCase (e.g., `encryptRecursive`, `aesKey`).
- **Constants:** UPPER_SNAKE_CASE (e.g., `AES_ALGORITHM`).
- **Test Classes:** Suffix with `Test` (e.g., `UserInfoServiceTest`).
- **Packages:** lowercase, dot-separated (e.g., `com.example.shardingsphere.encrypt`).

### Formatting & Types
- Use 4 spaces for indentation. No tabs.
- Always use `@Override` when implementing interface methods.
- Prefer explicit typing over `var` in public APIs, but `var` is acceptable in local variable declarations if the type is obvious (Java 10+).
- Group imports logically: standard Java, third-party libraries, and internal project classes.

## 6. Error Handling & Logging

### Exceptions
- Do not swallow exceptions. If catching an exception, either wrap and rethrow it (e.g., `throw new RuntimeException("message", e);`) or properly log it.
- Prefer custom business exceptions for domain-specific errors.
- Let Spring `@RestControllerAdvice` handle web-layer exceptions rather than using `try/catch` in every controller method.

### Logging
- Use SLF4J (`@Slf4j` via Lombok) for logging.
- Use placeholders instead of string concatenation: `log.error("Failed to encrypt field: {}", fieldName, e);`.
- Ensure sensitive data (like plaintext passwords, raw ID cards) is masked or omitted from logs.

## 7. AI Agent Operational Rules

1. **Understand Before Modifying:** Always use file read or grep tools to understand existing implementations before adding new files or changing logic.
2. **Path Construction:** Always use absolute paths for file operations.
3. **Verify Changes:** When modifying code, always run `mvn clean compile` or the relevant single test to verify syntax and compilation before concluding the task.
4. **Follow Project Patterns:** If introducing a new ShardingSphere rule or algorithm, look at `JsonFieldEncryptAlgorithm` as a template for how properties are initialized and SPI is exposed.