# AGENTS.md — Project Management Service

> **AI Agent Scaffold Specification**
> Stack: Java · Spring Boot · MySQL
> Service Type: Business Service

---

## 1. Stack

| Technology | Version (minimum) | Role |
|---|---|---|
| Java | 21 (LTS) | Primary language |
| Spring Boot | 3.3.x | Application framework, auto-configuration |
| Spring Web (MVC) | (via Spring Boot) | REST controller layer |
| Spring Data JPA | (via Spring Boot) | ORM and repository abstraction |
| Spring Validation | (via Spring Boot) | Bean Validation (JSR-380) for input validation |
| Hibernate | 6.x (via Spring Boot) | JPA implementation |
| MySQL | 8.0+ | Primary relational database |
| MySQL Connector/J | 8.x | JDBC driver |
| Flyway | 10.x | Database schema migrations |
| MapStruct | 1.5.x | DTO ↔ Entity mapping (compile-time) |
| Lombok | 1.18.x | Boilerplate reduction (getters, builders, etc.) |
| Maven | 3.9.x | Build tool and dependency management |
| JUnit 5 | (via Spring Boot) | Unit and integration test framework |
| Mockito | (via Spring Boot) | Mocking framework for unit tests |
| Testcontainers | 1.19.x | Ephemeral MySQL for integration tests |
| AssertJ | (via Spring Boot) | Fluent assertion library |
| SpringDoc OpenAPI | 2.x | Auto-generated OpenAPI 3 documentation |
| Docker | 24+ | Containerisation |
| GitHub Actions | — | CI pipeline |

---

## 2. Project Structure

Create **exactly** this layout. Do not deviate from naming or nesting.

```
project-management-service/
├── .github/
│   └── workflows/
│       └── ci.yml                        # CI pipeline definition
├── docker/
│   └── mysql/
│       └── init.sql                      # (optional) seed/init SQL for local dev
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/company/projectmanagement/
│   │   │       ├── ProjectManagementApplication.java   # @SpringBootApplication entry point
│   │   │       ├── config/
│   │   │       │   ├── OpenApiConfig.java              # SpringDoc/OpenAPI bean config
│   │   │       │   └── JpaConfig.java                  # JPA auditing, naming strategy overrides
│   │   │       ├── controller/
│   │   │       │   └── ProjectController.java          # REST endpoints for /api/v1/projects
│   │   │       ├── dto/
│   │   │       │   ├── request/
│   │   │       │   │   ├── CreateProjectRequest.java   # Input DTO for project creation
│   │   │       │   │   └── UpdateProjectRequest.java   # Input DTO for project update
│   │   │       │   └── response/
│   │   │       │       └── ProjectResponse.java        # Output DTO returned to callers
│   │   │       ├── entity/
│   │   │       │   └── Project.java                    # JPA @Entity mapped to `projects` table
│   │   │       ├── exception/
│   │   │       │   ├── GlobalExceptionHandler.java     # @RestControllerAdvice for error responses
│   │   │       │   ├── ProjectNotFoundException.java   # Domain-specific 404 exception
│   │   │       │   └── BusinessRuleException.java      # Domain-specific 422 exception
│   │   │       ├── mapper/
│   │   │       │   └── ProjectMapper.java              # MapStruct interface for DTO ↔ Entity
│   │   │       ├── repository/
│   │   │       │   └── ProjectRepository.java          # Spring Data JPA repository interface
│   │   │       ├── service/
│   │   │       │   ├── ProjectService.java             # Service interface (contract)
│   │   │       │   └── impl/
│   │   │       │       └── ProjectServiceImpl.java     # Business logic implementation
│   │   │       └── validator/
│   │   │           └── ProjectValidator.java           # Programmatic business-rule validator
│   │   └── resources/
│   │       ├── application.yml                         # Base application configuration
│   │       ├── application-local.yml                   # Local dev overrides (gitignored secrets)
│   │       ├── application-test.yml                    # Test profile configuration
│   │       └── db/
│   │           └── migration/
│   │               └── V1__create_projects_table.sql   # Flyway baseline migration
│   └── test/
│       └── java/
│           └── com/company/projectmanagement/
│               ├── controller/
│               │   └── ProjectControllerTest.java      # @WebMvcTest slice — controller unit tests
│               ├── service/
│               │   └── ProjectServiceImplTest.java     # Pure unit tests with Mockito
│               ├── repository/
│               │   └── ProjectRepositoryTest.java      # @DataJpaTest slice — repository tests
│               ├── integration/
│               │   └── ProjectIntegrationTest.java     # Full-stack test with Testcontainers
│               └── mapper/
│                   └── ProjectMapperTest.java          # MapStruct mapping correctness tests
├── .gitignore
├── docker-compose.yml                                  # Local dev: MySQL + service
├── Dockerfile                                          # Multi-stage production image
├── pom.xml                                             # Maven build descriptor
└── AGENTS.md                                           # This file
```

---

## 3. Required Workflow

The agent **must** follow these steps in order. Do not skip or reorder steps.

```
STEP 1 — READ SPECIFICATIONS
  - Read all story-level spec files provided in the task context.
  - Identify all entities, fields, validation rules, and business constraints.
  - Note every HTTP endpoint, its method, path, request body, and response shape.

STEP 2 — CREATE tasks.md
  - Create a file named tasks.md in the project root.
  - Break the implementation into discrete, checkable tasks.
  - Format: checkbox list grouped by layer (DB → Entity → Repository →
    Service → Controller → Tests → Docker → CI).
  - Do not begin coding until tasks.md is written.

STEP 3 — SCAFFOLD STRUCTURE
  - Create every directory and placeholder file listed in Section 2.
  - Generate pom.xml with all dependencies from Section 1 before writing
    any source files.
  - Write application.yml, application-test.yml, and the Flyway migration
    first — the database schema drives everything else.

STEP 4 — IMPLEMENT LAYERS (bottom-up order)
  a. Entity      → annotate fields, define constraints, enable JPA auditing
  b. Repository  → define query methods; no business logic here
  c. Mapper      → MapStruct interface; verify null safety
  d. Validator   → programmatic rules not expressible via annotations
  e. Service     → implement interface; call validator; use mapper; throw
                   domain exceptions
  f. Controller  → thin; delegate entirely to service; annotate with
                   @Validated; use response DTOs only
  g. Exception   → complete GlobalExceptionHandler for all custom exceptions

STEP 5 — WRITE TESTS
  - Write tests for each layer as that layer is completed (not after).
  - Follow the test requirements in Section 5.
  - All tests must pass locally before proceeding.

STEP 6 — DOCKER & CI
  - Write Dockerfile (multi-stage).
  - Write docker-compose.yml.
  - Write .github/workflows/ci.yml.
  - Verify `docker compose up` starts the service without errors.

STEP 7 — VALIDATE
  - Run: mvn clean verify
  - Confirm: zero test failures, zero compilation warnings treated as errors.
  - Confirm: coverage report shows ≥ 90% line coverage on src/main/java.
  - Check tasks.md — every checkbox must be ticked.
  - Remove any dead code, TODO comments, or placeholder strings.
```

---

## 4. Coding Conventions

### 4.1 Naming

| Artefact | Convention | Example |
|---|---|---|
| Package root | `com.company.projectmanagement` | — |
| Classes | `PascalCase` | `ProjectServiceImpl` |
| Methods / variables | `camelCase` | `findProjectById` |
| Constants | `UPPER_SNAKE_CASE` | `MAX_PROJECT_NAME_LENGTH` |
| Database tables | `snake_case`, plural | `projects` |
| Database columns | `snake_case` | `created_at` |
| REST paths | `kebab-case`, plural nouns | `/api/v1/projects` |
| DTOs | Suffix `Request` / `Response` | `CreateProjectRequest` |
| Exceptions | Suffix `Exception` | `ProjectNotFoundException` |
| Flyway scripts | `V{n}__{description}.sql` | `V1__create_projects_table.sql` |

### 4.2 Architecture Rules

- **Strict layer separation**: Controller → Service → Repository. No layer may skip another.
- **Controllers are thin**: zero business logic; only call service methods and return `ResponseEntity<T>`.
- **Services own business logic**: validation, transformation, rule enforcement all live in the service or validator layer.
- **Repositories are dumb**: only Spring Data query methods and `@Query` JPQL. No `@Transactional` business logic.
- **DTOs cross layer boundaries**: never expose `@Entity` objects from controllers. Always map to/from DTOs at the controller boundary.
- **Interfaces for services**: define `ProjectService` interface; implement as `ProjectServiceImpl`. Enables mocking without Mockito's `spy`.

### 4.3 Spring Boot Specifics

```yaml
# application.yml — required baseline keys
spring:
  application:
    name: project-management-service
  datasource:
    url: jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:project_mgmt}
    username: ${DB_USER:root}
    password: ${DB_PASSWORD:secret}
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: validate          # Flyway owns schema; Hibernate only validates
    show-sql: false
    properties:
      hibernate:
        format_sql: false
        dialect: org.hibernate.dialect.MySQLDialect
  flyway:
    enabled: true
    locations: classpath:db/migration
server:
  port: 8080
  servlet:
    context-path: /
```

### 4.4 Entity Template

```java
@Entity
@Table(name = "projects")
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private ProjectStatus status;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
```

### 4.5 Validation Annotations on DTOs

```java
public record CreateProjectRequest(
    @NotBlank(message = "Project name must not be blank")
    @Size(max = 255, message = "Project name must not exceed 255 characters")
    String name,

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    String description,

    @NotNull(message = "Status is required")
    ProjectStatus status
) {}
```

### 4.6 Exception Handling

- `ProjectNotFoundException` extends `RuntimeException` — maps to HTTP 404.
- `BusinessRuleException` extends `RuntimeException` — maps to HTTP 422.
- `GlobalExceptionHandler` must produce a consistent error envelope:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Project with id 42 not found",
  "path": "/api/v1/projects/42"
}
```

### 4.7 Code Style

- Enable Lombok's `@Builder` on all entities and request DTOs.
- Use Java records for response DTOs where immutability is guaranteed.
- Prefer constructor injection over field injection (`@Autowired` on fields is forbidden).
- All `@Service` and `@Repository` beans must be package-private where possible.
- No raw types; all generics must be fully parameterised.
- `Optional<T>` must be unwrapped with explicit `.orElseThrow()`; never call `.get()` directly.

---

## 5. Testing

### 5.1 Coverage Requirement

**Minimum 90% line coverage** on all classes under `src/main/java`. Configure the Maven Surefire + JaCoCo plugins to **fail the build** if coverage drops below this threshold.

### 5.2 Test Layers

#### Unit Tests — Service Layer (`ProjectServiceImplTest`)
```java
@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {
    @Mock ProjectRepository projectRepository;
    @Mock ProjectMapper projectMapper;
    @Mock ProjectValidator projectValidator;
    @InjectMocks ProjectServiceImpl projectService;

    // Test every public method:
    // - happy path
    // - entity not found → ProjectNotFoundException
    // - business rule violation → BusinessRuleException
    // - null/edge-case inputs
}
```

#### Controller Slice Tests (`ProjectControllerTest`)
```java
@WebMvcTest(ProjectController.class)
class ProjectControllerTest {
    @Autowired MockMvc mockMvc;
    @MockBean ProjectService projectService;

    // Test every endpoint:
    // - 200/201 happy path with valid request body
    // - 400 for invalid/missing fields (Bean Validation)
    // - 404 when service throws ProjectNotFoundException
    // - 422 when service throws BusinessRuleException
    // Use MockMvcRequestBuilders; assert status, content type, and JSON body.
}
```

#### Repository Slice Tests (`ProjectRepositoryTest`)
```java
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class ProjectRepositoryTest {
    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0");

    // Test all custom query methods.
    // Use @Sql to seed data where needed.
    // Assert correct results for empty, single, and multiple records.
}
```

#### Integration Tests (`ProjectIntegrationTest`)
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class ProjectIntegrationTest {
    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0");

    @Autowired TestRestTemplate restTemplate;

    // Full end-to-end: HTTP request → controller → service → DB → response.
    // Cover create, read, update, delete, and error flows.
}
```

#### Mapper Tests (`ProjectMapperTest`)
```java
// No Spring context — pure unit test.
class ProjectMapperTest {
    ProjectMapper mapper = Mappers.getMapper(ProjectMapper.class);

    // Assert every field maps correctly in both directions.
    // Test null input handling.
}
```

### 5.3 Running Tests

```bash
# All tests + coverage report
mvn clean verify

# Unit tests only (fast feedback)
mvn test -Dgroups="unit"

# Integration