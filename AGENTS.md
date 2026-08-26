# AGENTS.md — Project Management Service

## 1. Stack

| Technology | Role |
|---|---|
| Java 21 (LTS) | Primary language |
| Spring Boot 3.x | Application framework (web, security, data) |
| Spring Security | Authentication and role-based access control (RBAC) |
| Spring Data JPA | ORM and repository abstraction |
| Hibernate | JPA implementation |
| PostgreSQL 16 | Primary relational database |
| Flyway | Database schema migrations |
| MapStruct | DTO ↔ entity mapping (compile-time, no reflection) |
| Lombok | Boilerplate reduction (getters, builders, constructors) |
| Bean Validation (Jakarta) | Declarative input validation (`@Valid`, `@NotBlank`, etc.) |
| JUnit 5 | Unit and integration test framework |
| Mockito | Mocking in unit tests |
| Testcontainers | PostgreSQL container for integration tests |
| Spring Boot Test | Integration test slices (`@WebMvcTest`, `@DataJpaTest`) |
| JaCoCo | Code coverage measurement and enforcement |
| Docker / Docker Compose | Containerisation and local dev orchestration |
| Maven (Wrapper) | Build tool (`./mvnw`) |
| GitHub Actions | CI pipeline |

---

## 2. Project Structure

```
project-management-service/
├── .github/
│   └── workflows/
│       └── ci.yml                        # GitHub Actions CI pipeline
├── docker/
│   └── postgres/
│       └── init.sql                      # DB init script (roles, extensions)
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/company/projectmgmt/
│   │   │       ├── ProjectManagementApplication.java   # @SpringBootApplication entry point
│   │   │       ├── config/
│   │   │       │   ├── SecurityConfig.java             # Spring Security filter chain, RBAC rules
│   │   │       │   ├── JpaConfig.java                  # JPA auditing, entity scan overrides
│   │   │       │   └── MapStructConfig.java            # MapStruct shared mapper config
│   │   │       ├── controller/
│   │   │       │   └── ProjectController.java          # REST endpoints for project CRUD
│   │   │       ├── dto/
│   │   │       │   ├── request/
│   │   │       │   │   ├── CreateProjectRequest.java   # Validated request body for creation
│   │   │       │   │   └── UpdateProjectRequest.java   # Validated request body for updates
│   │   │       │   └── response/
│   │   │       │       └── ProjectResponse.java        # Outbound project representation
│   │   │       ├── entity/
│   │   │       │   └── Project.java                    # JPA entity mapped to `projects` table
│   │   │       ├── exception/
│   │   │       │   ├── GlobalExceptionHandler.java     # @RestControllerAdvice, error envelope
│   │   │       │   ├── ProjectNotFoundException.java   # 404 business exception
│   │   │       │   └── AccessDeniedException.java      # 403 business exception
│   │   │       ├── mapper/
│   │   │       │   └── ProjectMapper.java              # MapStruct interface for Project ↔ DTO
│   │   │       ├── repository/
│   │   │       │   └── ProjectRepository.java          # Spring Data JPA repository
│   │   │       ├── security/
│   │   │       │   ├── CustomUserDetails.java          # UserDetails implementation
│   │   │       │   ├── CustomUserDetailsService.java   # UserDetailsService implementation
│   │   │       │   └── RoleConstants.java              # Static role name constants
│   │   │       ├── service/
│   │   │       │   ├── ProjectService.java             # Interface defining business operations
│   │   │       │   └── impl/
│   │   │       │       └── ProjectServiceImpl.java     # Business logic, validation, RBAC checks
│   │   │       └── validation/
│   │   │           └── ProjectInputValidator.java      # Custom cross-field validator if needed
│   │   └── resources/
│   │       ├── application.yml                         # Base configuration
│   │       ├── application-local.yml                   # Local dev overrides
│   │       ├── application-test.yml                    # Test profile configuration
│   │       └── db/migration/
│   │           ├── V1__create_projects_table.sql       # Initial schema
│   │           └── V2__add_project_indexes.sql         # Performance indexes
│   └── test/
│       ├── java/
│       │   └── com/company/projectmgmt/
│       │       ├── controller/
│       │       │   └── ProjectControllerTest.java      # @WebMvcTest slice tests
│       │       ├── service/
│       │       │   └── ProjectServiceImplTest.java     # Pure unit tests with Mockito
│       │       ├── repository/
│       │       │   └── ProjectRepositoryTest.java      # @DataJpaTest slice tests
│       │       └── integration/
│       │           └── ProjectIntegrationTest.java     # Full-stack with Testcontainers
│       └── resources/
│           └── application-test.yml                    # Test datasource (Testcontainers)
├── .gitignore
├── docker-compose.yml                                  # Local dev: app + postgres
├── Dockerfile                                          # Multi-stage production image
├── mvnw / mvnw.cmd                                     # Maven wrapper scripts
├── pom.xml                                             # Maven build descriptor
├── tasks.md                                            # Agent-generated task checklist (see §3)
└── AGENTS.md                                           # This file
```

---

## 3. Required Workflow

The agent **must** follow these steps in order. Do not skip or reorder steps.

### Step 1 — Read Specifications
- Read all story-level spec documents provided in the task context.
- Identify all functional requirements, validation rules, and RBAC roles.
- Note every API endpoint, HTTP method, request/response shape, and error case.

### Step 2 — Create `tasks.md`
- Create `tasks.md` at the project root before writing any source code.
- Break the work into atomic, checkable tasks grouped by layer (migration → entity → repository → service → controller → security → tests).
- Format each task as `- [ ] <verb> <artifact>` (e.g., `- [ ] Create V1 Flyway migration for projects table`).
- Do not mark tasks complete until the corresponding code is written and tests pass.

### Step 3 — Implement Database Layer
- Write Flyway migration SQL files in `src/main/resources/db/migration/` using strict versioning (`V{n}__description.sql`).
- Define the `Project` JPA entity with `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, and `@EntityListeners(AuditingEntityListener.class)`.
- Include `createdAt`, `updatedAt` audit fields annotated with `@CreatedDate` / `@LastModifiedDate`.
- Write `ProjectRepository` extending `JpaRepository<Project, UUID>`.

### Step 4 — Implement Service Layer
- Define `ProjectService` interface first; implement in `ProjectServiceImpl`.
- Annotate `ProjectServiceImpl` with `@Service` and `@Transactional`.
- Apply `@PreAuthorize` annotations for RBAC at the service method level (e.g., `@PreAuthorize("hasRole('ADMIN')")`).
- Throw typed business exceptions (`ProjectNotFoundException`, `AccessDeniedException`) — never raw `RuntimeException`.
- Delegate all validation to Bean Validation annotations on DTOs; do not duplicate validation logic in service code.

### Step 5 — Implement Controller Layer
- Annotate with `@RestController`, `@RequestMapping("/api/v1/projects")`.
- Accept and return DTOs only — never expose JPA entities directly.
- Annotate request bodies with `@Valid` to trigger Bean Validation.
- Use `ResponseEntity<T>` with explicit HTTP status codes (`201 CREATED`, `200 OK`, `204 NO_CONTENT`).
- Map exceptions to HTTP responses exclusively in `GlobalExceptionHandler`.

### Step 6 — Implement Security
- Configure `SecurityConfig` as a `@Configuration @EnableWebSecurity @EnableMethodSecurity` class.
- Define a `SecurityFilterChain` bean; use `httpSecurity.authorizeHttpRequests(...)` with role-based rules.
- Disable CSRF for stateless REST (`csrf().disable()`).
- Set session management to `STATELESS`.

### Step 7 — Write Tests (see §5 for full rules)
- Write unit tests for `ProjectServiceImpl` before moving to controller tests.
- Write `@WebMvcTest` tests for `ProjectController`.
- Write `@DataJpaTest` tests for `ProjectRepository`.
- Write at least one full-stack integration test using Testcontainers.

### Step 8 — Validate
- Run `./mvnw verify` — all tests must pass.
- Run `./mvnw jacoco:report` — confirm line coverage ≥ 90% for `service/` and `controller/` packages.
- Run `./mvnw spotbugs:check` if SpotBugs is configured.
- Resolve every compiler warning before marking the task complete.
- Update `tasks.md` to mark all items complete.

---

## 4. Coding Conventions

### Naming
| Artifact | Convention | Example |
|---|---|---|
| Classes | `PascalCase` | `ProjectServiceImpl` |
| Methods / variables | `camelCase` | `findProjectById` |
| Constants | `UPPER_SNAKE_CASE` | `ROLE_ADMIN` |
| Database tables | `snake_case`, plural | `projects` |
| Database columns | `snake_case` | `created_at` |
| REST endpoints | `kebab-case`, plural nouns | `/api/v1/projects` |
| Packages | lowercase, dot-separated | `com.company.projectmgmt.service` |
| Test classes | Suffix `Test` | `ProjectServiceImplTest` |
| Integration tests | Suffix `IntegrationTest` | `ProjectIntegrationTest` |

### Architecture Patterns
- **Layered architecture**: Controller → Service → Repository. No layer may skip another.
- **DTO boundary**: DTOs live in `dto/request` and `dto/response`. Entities never cross the controller boundary.
- **Interface-first services**: Always define a `ProjectService` interface; inject by interface, not implementation.
- **Immutable DTOs**: Use Lombok `@Value` or Java `record` for response DTOs. Use `@Data` + `@Builder` for request DTOs only when mutation is needed during mapping.
- **MapStruct for mapping**: No manual `new ProjectResponse(entity.getField(), ...)` chains. All mapping goes through `ProjectMapper`.
- **No business logic in controllers**: Controllers orchestrate only — call service, return response.
- **Checked exceptions**: Prefer typed unchecked exceptions that extend `RuntimeException` and are caught in `GlobalExceptionHandler`.

### Style
- Use `final` on all fields injected via constructor injection.
- Prefer constructor injection over `@Autowired` field injection everywhere.
- Annotate all public service methods with `@Transactional(readOnly = true)` by default; override with `@Transactional` for write operations.
- Use `Optional<T>` return types from repository methods; unwrap with `.orElseThrow(ProjectNotFoundException::new)`.
- Maximum method length: 30 lines. Extract private helpers if exceeded.
- No `System.out.println` — use SLF4J `@Slf4j` (Lombok) with structured log messages.

---

## 5. Testing

### Unit Tests (`src/test/.../service/`, `src/test/.../controller/`)
- Use JUnit 5 (`@ExtendWith(MockitoExtension.class)`) for service tests.
- Mock all dependencies with `@Mock`; inject with `@InjectMocks`.
- Use `@WebMvcTest(ProjectController.class)` for controller slice tests; mock the service with `@MockBean`.
- Every public method on `ProjectServiceImpl` must have tests for:
  - Happy path (valid input, expected output).
  - Input validation failure (invalid DTO fields).
  - RBAC denial (wrong role → `AccessDeniedException`).
  - Not-found case (missing entity → `ProjectNotFoundException`).

### Repository Tests (`src/test/.../repository/`)
- Use `@DataJpaTest` with an in-memory H2 database or Testcontainers PostgreSQL.
- Test all custom query methods defined in `ProjectRepository`.
- Verify cascade behaviour and constraint violations.

### Integration Tests (`src/test/.../integration/`)
- Extend `@SpringBootTest(webEnvironment = RANDOM_PORT)`.
- Use `@Testcontainers` + `@Container` to spin up a real PostgreSQL instance.
- Apply `@ActiveProfiles("test")` to load `application-test.yml`.
- Test the full HTTP request → database round trip for each endpoint.
- Use `TestRestTemplate` or `MockMvc` (with `SpringBootTest`).

### Coverage
- **Minimum 90% line coverage** for `service/` and `controller/` packages — enforced by JaCoCo.
- Add the following to `pom.xml` under the JaCoCo plugin:

```xml
<configuration>
  <rules>
    <rule>
      <element>PACKAGE</element>
      <includes>
        <include>com/company/projectmgmt/service/*</include>
        <include>com/company/projectmgmt/controller/*</include>
      </includes>
      <limits>
        <limit>
          <counter>LINE</counter>
          <value>COVEREDRATIO</value>
          <minimum>0.90</minimum>
        </limit>
      </limits>
    </rule>
  </rules>
</configuration>
```

- Run coverage report: `./mvnw verify` (JaCoCo binds to `verify` phase).
- Coverage report output: `target/site/jacoco/index.html`.

---

## 6. Docker & CI

### Dockerfile (Multi-Stage)

```dockerfile
# Stage 1 — Build
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw dependency:go-offline -q
COPY src ./src
RUN ./mvnw package -DskipTests -q

# Stage 2 — Runtime
FROM eclipse-temurin:21-jre-alpine AS runtime
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
```

### docker-compose.yml (Local Dev)

```yaml
version: '3.9'
services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: projectmgmt
      POSTGRES_USER: appuser
      POSTGRES_PASSWORD: secret
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data
      - ./docker/postgres/init.sql:/docker-entrypoint-initdb.d/init.sql
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U appuser -d projectmgmt"]
      interval: 10s
      timeout: 5s
      retries: 5

  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/projectmgmt
      SPRING_DATASOURCE_USERNAME: appuser
      SPRING_DATASOURCE_PASSWORD: secret
      SPRING_PROFILES_ACTIVE: local
    depends_on:
      postgres:
        condition: