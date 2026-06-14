<p align="center">
  <img src="https://img.shields.io/badge/Service-UserMS-6C5CE7?style=for-the-badge" alt="UserMS"/>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Spring_Security-6.x-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white" alt="Spring Security"/>
  <img src="https://img.shields.io/badge/JWT-HS512-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white" alt="JWT"/>
  <img src="https://img.shields.io/badge/Version-0.0.1--SNAPSHOT-blue?style=for-the-badge" alt="Version"/>
  <img src="https://img.shields.io/badge/License-MIT-lightgrey?style=for-the-badge" alt="MIT License"/>
</p>

<h1 align="center">🔐 UserMS — Authentication & Identity Service</h1>

<p align="center">
  <strong>
    The centralized authentication and identity management microservice of the PulseCare Hospital Management System.<br/>
    Handles user registration, stateless JWT-based login, role-based access control, and cross-service profile orchestration.
  </strong>
</p>

<p align="center">
  <a href="#-overview">Overview</a> •
  <a href="#-key-features">Features</a> •
  <a href="#-architecture">Architecture</a> •
  <a href="#-api-reference">API Reference</a> •
  <a href="#-security">Security</a> •
  <a href="#-inter-service-communication">IPC</a> •
  <a href="#-build-and-run">Getting Started</a>
</p>

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Key Features](#-key-features)
- [Architecture](#-architecture)
- [Project Structure](#-project-structure)
- [Domain Model](#-domain-model)
- [API Reference](#-api-reference)
- [Business Logic](#-business-logic)
- [Data Access Layer](#-data-access-layer)
- [DTO Layer](#-dto-layer)
- [Validation](#-validation)
- [Exception Handling](#-exception-handling)
- [Security](#-security)
- [Inter-Service Communication](#-inter-service-communication)
- [Configuration](#-configuration)
- [Observability](#-observability)
- [Design Principles](#-design-principles)
- [Build and Run](#-build-and-run)
- [Environment Variables](#-environment-variables)
- [Developer Notes](#-developer-notes)
- [Future Enhancements](#-future-enhancements)
- [Contributing](#-contributing)
- [License](#-license)
- [Author](#-author)

---

## 🎯 Overview

**UserMS** is the identity boundary of the PulseCare Hospital Management System. It is the only service in the system that knows the ground truth of **who a user is** and **what they are allowed to do**. No other service stores credentials or issues tokens — all authentication passes through this service.

### Business Responsibilities

| Responsibility | Description |
|---|---|
| **User Registration** | Accepts a registration payload, validates input, enforces duplicate email prevention, assigns a default role, encrypts the password, and atomically creates a user record while triggering downstream profile creation via Feign |
| **Authentication** | Validates credentials against stored BCrypt hashes using Spring Security's `AuthenticationManager`, then issues a signed HS512 JWT token containing the user's `id`, `email`, `role`, and `name` as claims |
| **Identity Resolution** | Provides internal APIs (`getUser(email)`, `getUserById(id)`) consumed by the `MyUserDetailsService` for token validation and by other services via the security pipeline |
| **Role Assignment** | Enforces the `ADMIN / DOCTOR / PATIENT` role taxonomy; defaults to `PATIENT` when no role is specified at registration |
| **Profile Orchestration** | On successful registration of a `DOCTOR` or `PATIENT`, synchronously calls `ProfileMS` via OpenFeign to create the corresponding domain profile and stores the returned `profileId` in the user record |
| **Cross-Service Secret Propagation** | Uses `FeignClientInterceptor` to inject an `X-Secret-Key` header on all outbound Feign calls, satisfying the internal security contract of downstream services |

### Role in the HMS Ecosystem

```
                        ┌─────────────────────────────────────────────────────────────┐
                        │                     PulseCare HMS                           │
                        │                                                             │
  All Clients ──────▶  API Gateway  ──────▶  UserMS  ◀── Only service with credentials
                        │  (TokenFilter)     (This)        and JWT issuance rights    │
                        │                      │                                     │
                        │            Feign ────▶  ProfileMS                          │
                        │                                                             │
                        │  Other services receive JWT claims from the Gateway         │
                        │  and trust them — but never issue tokens themselves         │
                        └─────────────────────────────────────────────────────────────┘
```

---

## ✨ Key Features

| Feature | Implementation | Status |
|---|---|---|
| User registration with role assignment | `POST /user/register` → `UserServiceImpl.registerUser()` | ✅ |
| Duplicate email prevention | `UserRepository.findByEmail()` pre-check | ✅ |
| Default role fallback | `null` role → `Roles.PATIENT` | ✅ |
| BCrypt password hashing | `BCryptPasswordEncoder` (Spring default strength-10) | ✅ |
| JWT generation with custom claims | `JwtUtil.generateToken()` — HS512, 10-day expiry | ✅ |
| Stateless login | `AuthenticationManager` + `UserDetailsService` | ✅ |
| Custom `UserDetails` with extended claims | `CustomUserDetails` carries `id`, `role`, `name` | ✅ |
| Role-based access control | `Roles` enum — `ADMIN`, `DOCTOR`, `PATIENT` | ✅ |
| Profile auto-creation on registration | `ProfileClient` Feign calls on DOCTOR/PATIENT sign-up | ✅ |
| `profileId` linkage in user record | `User.profileId` stores the FK from ProfileMS | ✅ |
| Internal service authentication | `FeignClientInterceptor` injects `X-Secret-Key` | ✅ |
| Gateway-aware security filter chain | Permits only requests with `X-Secret-Key: SECRET` header | ✅ |
| Method-level security enabled | `@EnableMethodSecurity` on `SecurityConfig` | ✅ |
| Structured validation error responses | `ExceptionControllerAdvice` with `ErrorInfo` model | ✅ |
| CORS configuration | Whitelisted origins — `3000`, `8080`, `8081` | ✅ |
| Spring Boot Actuator | Health, environment, and metrics endpoints | ✅ |
| WebClient reactive IPC fallback | `ApiService` (WebFlux `WebClient.Builder`) | ✅ |
| Password policy enforcement | Regex `@Pattern` — 8-15 chars, upper/lower/digit/special | ✅ |
| Write-only password in DTO | `@JsonProperty(access = WRITE_ONLY)` prevents leakage | ✅ |

---

## 🏗 Architecture

### Layered Architecture

UserMS is structured in strict horizontal layers. Each layer has a single concern and communicates only with its immediate neighbor.

```mermaid
graph TB
    subgraph HTTP["HTTP Layer"]
        C["UserController<br/>/user/**"]
    end

    subgraph Business["Business Layer"]
        SI["UserServiceImpl"]
        AS["ApiService<br/>(WebClient fallback)"]
    end

    subgraph Security["Security Layer"]
        SC["SecurityConfig<br/>(FilterChain)"]
        UDS["MyUserDetailsService"]
        JU["JwtUtil<br/>(HS512 token)"]
        CUD["CustomUserDetails"]
    end

    subgraph Integration["Integration Layer"]
        PC["ProfileClient<br/>(Feign → ProfileMS)"]
        FI["FeignClientInterceptor<br/>(X-Secret-Key header)"]
    end

    subgraph Data["Data Layer"]
        UR["UserRepository<br/>(CrudRepository)"]
    end

    subgraph Crosscut["Cross-Cutting"]
        ECA["ExceptionControllerAdvice<br/>(@RestControllerAdvice)"]
        CC["CorsConfig"]
        WCC["WebClientConfig"]
    end

    C -->|"UserService (interface)"| SI
    SI --> UR
    SI --> PC
    PC --> FI
    C --> JU
    C --> UDS
    C --> AuthMgr["AuthenticationManager"]
    AuthMgr --> UDS
    UDS -->|"UserService.getUser(email)"| SI

    style C fill:#6C5CE7,stroke:#333,color:#fff
    style SI fill:#6C5CE7,stroke:#333,color:#fff
    style SC fill:#2d6a4f,stroke:#333,color:#fff
    style JU fill:#2d6a4f,stroke:#333,color:#fff
    style PC fill:#e67e22,stroke:#333,color:#fff
    style ECA fill:#c0392b,stroke:#333,color:#fff
```

### Request Flow — Registration

```mermaid
sequenceDiagram
    participant Client
    participant Controller as UserController
    participant Service as UserServiceImpl
    participant Encoder as BCryptPasswordEncoder
    participant Repo as UserRepository
    participant Feign as ProfileClient
    participant ProfileMS

    Client->>Controller: POST /user/register<br/>{name, email, password, role}
    Controller->>Controller: @Valid → validate UserDTO
    Controller->>Service: registerUser(userDTO)
    Service->>Repo: findByEmail(email)
    Repo-->>Service: Optional.empty() ✓
    Service->>Service: role == null → set PATIENT
    alt role == ADMIN
        Service->>Encoder: encode(password)
        Service->>Repo: save(user)
    else role == DOCTOR
        Service->>Encoder: encode(password)
        Service->>Feign: addDoctorProfile(userDTO)
        Feign->>ProfileMS: POST /profile/doctor/add<br/>X-Secret-Key: SECRET
        ProfileMS-->>Feign: profileId (Long)
        Service->>Service: userDTO.setProfileId(profileId)
        Service->>Repo: save(user)
    else role == PATIENT
        Service->>Encoder: encode(password)
        Service->>Feign: addPatientProfile(userDTO)
        Feign->>ProfileMS: POST /profile/patient/add<br/>X-Secret-Key: SECRET
        ProfileMS-->>Feign: profileId (Long)
        Service->>Service: userDTO.setProfileId(profileId)
        Service->>Repo: save(user)
    end
    Controller-->>Client: 201 Created<br/>{"message": "Account Created"}
```

### Request Flow — Login

```mermaid
sequenceDiagram
    participant Client
    participant Controller as UserController
    participant AuthMgr as AuthenticationManager
    participant UDS as MyUserDetailsService
    participant Service as UserServiceImpl
    participant Repo as UserRepository
    participant JWT as JwtUtil

    Client->>Controller: POST /user/login<br/>{email, password}
    Controller->>AuthMgr: authenticate(UsernamePasswordAuthToken)
    AuthMgr->>UDS: loadUserByUsername(email)
    UDS->>Service: getUser(email)
    Service->>Repo: findByEmail(email)
    Repo-->>Service: User entity
    Service-->>UDS: UserDTO
    UDS-->>AuthMgr: CustomUserDetails<br/>(id, email, password, role, name)
    AuthMgr->>AuthMgr: BCrypt.matches(raw, hash)
    AuthMgr-->>Controller: Authentication ✓
    Controller->>UDS: loadUserByUsername(email)
    UDS-->>Controller: CustomUserDetails
    Controller->>JWT: generateToken(userDetails)
    JWT->>JWT: build claims:<br/>{id, email, role, name}<br/>sign with HS512
    JWT-->>Controller: JWT string
    Controller-->>Client: 200 OK + JWT string
```

### Component Interaction Diagram

```mermaid
graph LR
    subgraph UserMS
        UC["UserController"] --> US["UserService (I)"]
        US --> USI["UserServiceImpl"]
        USI --> UR["UserRepository"]
        USI --> PC["ProfileClient (Feign)"]
        UC --> JU["JwtUtil"]
        UC --> AM["AuthenticationManager"]
        AM --> UDS["MyUserDetailsService"]
        UDS --> US
        JU -.-> CUD["CustomUserDetails"]
        UDS -.-> CUD
        FI["FeignClientInterceptor"] -.->|"header: X-Secret-Key"| PC
        ECA["ExceptionControllerAdvice"] -.->|"@RestControllerAdvice"| UC
        SC["SecurityConfig"] -.->|"FilterChain"| UC
    end

    PC -->|"lb://ProfileMS"| ProfileMS["ProfileMS<br/>:8081"]
    UR --> DB[("userdb\nMySQL")]

    style UserMS fill:#f8f9fa,stroke:#6C5CE7,stroke-width:2px
    style DB fill:#4479A1,stroke:#333,color:#fff
    style ProfileMS fill:#A8E6CF,stroke:#333,color:#000
```

---

## 📁 Project Structure

```
UserMS/
├── pom.xml                                        # Maven build descriptor
└── src/
    └── main/
        ├── java/
        │   └── com/hms/user/
        │       │
        │       ├── UserMsApplication.java          # Spring Boot entry point, @EnableFeignClients
        │       │
        │       ├── clients/
        │       │   └── ProfileClient.java          # Feign client → ProfileMS
        │       │                                   # addDoctorProfile(), addPatientProfile()
        │       │
        │       ├── config/
        │       │   ├── CorsConfig.java             # WebMvcConfigurer — whitelisted origins + methods
        │       │   ├── FeignClientInterceptor.java # RequestInterceptor — injects X-Secret-Key header
        │       │   ├── SecurityConfig.java         # FilterChain, BCryptPasswordEncoder, AuthMgr bean
        │       │   └── WebClientConfig.java        # WebClient.Builder bean for ApiService
        │       │
        │       ├── controller/
        │       │   └── UserController.java         # @RestController, @RequestMapping("/user")
        │       │                                   # POST /register, POST /login, GET /test
        │       │
        │       ├── dto/
        │       │   ├── LoginDTO.java               # {email, password} — login payload
        │       │   ├── ResponseDTO.java            # {message} — success wrapper
        │       │   └── UserDTO.java                # Full registration DTO with Bean Validation
        │       │                                   # @NotBlank, @Email, @Pattern, @JsonProperty(WRITE_ONLY)
        │       │
        │       ├── entity/
        │       │   └── User.java                   # JPA entity → 'user' table in userdb
        │       │                                   # id, name, email, password, role, profileId
        │       │
        │       ├── enums/
        │       │   └── Roles.java                  # ADMIN, DOCTOR, PATIENT
        │       │
        │       ├── exception/
        │       │   └── HmsException.java           # Custom checked exception (extends Exception)
        │       │
        │       ├── jwt/
        │       │   ├── CustomUserDetails.java      # Extends UserDetails — adds id, role, name fields
        │       │   ├── JwtUtil.java                # HS512 token builder; reads jwt.secret from env
        │       │   └── MyUserDetailsService.java   # UserDetailsService impl — bridges UserService ↔ Spring Security
        │       │
        │       ├── mappers/                        # Package reserved; no mappers currently implemented
        │       │
        │       ├── repository/
        │       │   └── UserRepository.java         # CrudRepository<User, Long> + findByEmail()
        │       │
        │       ├── service/
        │       │   ├── ApiService.java             # WebClient-based fallback IPC for profile creation
        │       │   ├── UserService.java            # Business interface
        │       │   └── UserServiceImpl.java        # @Service @Transactional — all business logic
        │       │
        │       └── utility/
        │           ├── ErrorInfo.java              # Error response model: {errorMessage, errorCode, timestamp}
        │           └── ExceptionControllerAdvice.java  # @RestControllerAdvice — global exception mapping
        │
        └── resources/
            └── application.properties             # Service name + config server import
```

### Package Responsibilities

| Package | Responsibility | Key Principle |
|---|---|---|
| `controller` | HTTP boundary — validates input, delegates to service, returns HTTP responses | Thin controllers; zero business logic |
| `service` | Business rules — orchestrates registration, login, profile sync | Interface (`UserService`) decouples implementation |
| `repository` | Data persistence — Spring Data CRUD operations | No SQL written by hand; Spring Data method-name resolution |
| `dto` | Data contracts — input validation, output shaping | Never expose entities over the wire |
| `entity` | Domain model — JPA-managed persistence | Owns `toDTO()` and `toEntity()` conversion methods |
| `jwt` | Token infrastructure — generation and `UserDetails` integration | Isolated from business logic |
| `config` | Infrastructure wiring — security, CORS, Feign, WebClient | `@Configuration` only; no business logic |
| `exception` | Domain errors — typed exception for business rule violations | Checked exception forces callers to handle failures |
| `utility` | Cross-cutting concerns — global error handling, error model | `@RestControllerAdvice` catches all layers |
| `enums` | Type-safe constants — role taxonomy | Prevents magic strings; JPA stores as `STRING` |
| `clients` | External service contracts — Feign interface declaration | Declarative; implementation generated by Spring Cloud |

---

## 🗂 Domain Model

### Entity: `User`

```mermaid
erDiagram
    USER {
        Long id PK "AUTO_INCREMENT"
        String name "NOT NULL"
        String email "NOT NULL, UNIQUE"
        String password "NOT NULL — BCrypt hash"
        Enum role "ADMIN | DOCTOR | PATIENT — stored as STRING"
        Long profileId "FK reference to ProfileMS (no DB constraint — cross-service boundary)"
    }
```

> **Cross-Service FK Design:** `profileId` stores the ID of the corresponding `Doctor` or `Patient` record in `ProfileMS`. There is deliberately **no database-level foreign key constraint** — this is a cross-service reference maintained at the application layer, consistent with the database-per-service pattern.

### Role Enumeration

```mermaid
graph LR
    R["Roles enum"] --> ADMIN["ADMIN<br/>No profile created<br/>Full system access"]
    R --> DOCTOR["DOCTOR<br/>Profile in ProfileMS<br/>DoctorController"]
    R --> PATIENT["PATIENT<br/>Profile in ProfileMS<br/>PatientController<br/>(default role)"]

    style ADMIN fill:#e74c3c,stroke:#333,color:#fff
    style DOCTOR fill:#2980b9,stroke:#333,color:#fff
    style PATIENT fill:#27ae60,stroke:#333,color:#fff
```

### Entity-to-DTO Mapping

The `User` entity owns bidirectional conversion methods — no separate mapper class is used:

```java
// Entity → DTO
public UserDTO toDTO() {
    return new UserDTO(this.id, this.name, this.email,
                       this.password, this.role, this.profileId);
}

// DTO → Entity (defined in UserDTO)
public User toEntity() {
    return new User(this.id, this.name, this.email,
                    this.password, this.role, this.profileId);
}
```

---

## 📡 API Reference

**Base URL (via API Gateway):** `http://localhost:9000`  
**Service Base Path:** `/user`

| Method | Endpoint | Auth Required | Description |
|---|---|---|---|
| `POST` | `/user/register` | ❌ | Register a new user account |
| `POST` | `/user/login` | ❌ | Authenticate and receive a JWT |
| `GET` | `/user/test` | ✅ | Health/smoke-test endpoint |

---

### `POST /user/register`

Register a new user. For `DOCTOR` and `PATIENT` roles, automatically creates the corresponding profile in `ProfileMS` via Feign and links the returned `profileId`.

#### Request Body

```json
{
  "name": "Dr. Priya Mehta",
  "email": "priya.mehta@hospital.com",
  "password": "Secure@456",
  "role": "DOCTOR"
}
```

#### Validation Rules

| Field | Annotation | Rule |
|---|---|---|
| `name` | `@NotBlank` | Must not be blank or null |
| `email` | `@NotBlank` + `@Email` | Required and RFC-compliant email format |
| `password` | `@NotBlank` + `@Pattern` | 8–15 chars; must contain ≥1 uppercase, ≥1 lowercase, ≥1 digit, ≥1 special char (`@$!%*?&`) |
| `role` | — | Optional; defaults to `PATIENT` if absent |
| `password` | `@JsonProperty(WRITE_ONLY)` | Never serialized in responses — prevents credential leakage |

#### Response — Success `201 Created`

```json
{
  "message": "Account Created"
}
```

#### Response — Duplicate Email `500`

```json
{
  "errorMessage": "User Already Exists.",
  "errorCode": 500,
  "timestamp": "2025-06-14T08:30:00.123"
}
```

#### Response — Validation Failure `400 Bad Request`

```json
{
  "errorMessage": "Password must be 8-15 characters long and include at least one uppercase letter, one lowercase letter, one digit, and one special character",
  "errorCode": 400,
  "timestamp": "2025-06-14T08:31:05.456"
}
```

#### Status Codes

| Code | Reason |
|---|---|
| `201` | User created successfully |
| `400` | Bean validation failure (invalid email, weak password, blank name) |
| `500` | Duplicate email — `USER_ALREADY_EXISTS` |
| `500` | Downstream Feign failure when ProfileMS is unavailable |

---

### `POST /user/login`

Authenticates a user against the stored BCrypt hash, then issues a signed HS512 JWT valid for **10 days**.

#### Request Body

```json
{
  "email": "priya.mehta@hospital.com",
  "password": "Secure@456"
}
```

#### Response — Success `200 OK`

The response body is a **raw JWT string** (not a JSON object):

```
eyJhbGciOiJIUzUxMiJ9.eyJpZCI6MSwiZW1haWwiOiJwcml5YS5tZWh0YUBob3NwaXRhbC5jb20iLCJyb2xlIjoiRE9DVE9SIiwibmFtZSI6IkRyLiBQcml5YSBNZWh0YSIsInN1YiI6InByaXlhLm1laHRhQGhvc3BpdGFsLmNvbSIsImlhdCI6MTcwNTMxMjYwMCwiZXhwIjoxNzA2MTc2NjAwfQ.signature
```

**Decoded JWT Claims:**

```json
{
  "id": 1,
  "email": "priya.mehta@hospital.com",
  "role": "DOCTOR",
  "name": "Dr. Priya Mehta",
  "sub": "priya.mehta@hospital.com",
  "iat": 1705312600,
  "exp": 1706176600
}
```

#### Response — Invalid Credentials `500`

```json
{
  "errorMessage": "Invalid Credentials.",
  "errorCode": 500,
  "timestamp": "2025-06-14T08:35:00.789"
}
```

#### Status Codes

| Code | Reason |
|---|---|
| `200` | Authentication successful — JWT returned |
| `500` | Invalid credentials — `INVALID_CREDENTIALS` |
| `400` | Malformed request body |

---

### `GET /user/test`

Smoke-test endpoint to verify the service is alive and reachable through the Gateway.

#### Response `200 OK`

```
Test
```

---

## 🧠 Business Logic

### `UserServiceImpl` — Core Workflows

#### Registration Logic

```
registerUser(userDTO):
  1. findByEmail(email) → throw USER_ALREADY_EXISTS if found
  2. if role == null → set role = PATIENT
  3. BCryptPasswordEncoder.encode(password)
  4. if role == ADMIN:
       → userRepository.save(user)        // No profile created for admins
  5. if role == DOCTOR:
       → profileClient.addDoctorProfile(userDTO)  // Feign → POST /profile/doctor/add
       → set profileId on userDTO
       → userRepository.save(user)
  6. if role == PATIENT:
       → profileClient.addPatientProfile(userDTO) // Feign → POST /profile/patient/add
       → set profileId on userDTO
       → userRepository.save(user)
```

**Transaction Boundary:** The entire method is wrapped in `@Transactional`. However, the Feign call to `ProfileMS` is a network operation that cannot be rolled back within the JPA transaction. A profile may be created in `ProfileMS` even if the subsequent `userRepository.save()` fails — this is a **known distributed transaction limitation** that would be addressed in production with a saga pattern or compensating transaction.

#### Authentication Logic (Delegated to Spring Security)

Authentication is handled by Spring Security's `AuthenticationManager`, not by service code. `UserServiceImpl` only provides `getUser(email)` for `MyUserDetailsService` to load the `UserDTO`. The controller orchestrates the flow:

```
POST /login:
  1. authenticationManager.authenticate(UsernamePasswordAuthToken(email, password))
     → internally calls MyUserDetailsService.loadUserByUsername(email)
     → loads CustomUserDetails from DB
     → BCrypt.matches(raw, storedHash) → pass or throw AuthenticationException
  2. On success: userDetailsService.loadUserByUsername(email) → CustomUserDetails
  3. jwtUtil.generateToken(userDetails)
     → extract id, email, role, name from CustomUserDetails
     → Jwts.builder().setClaims(claims).signWith(HS512, secret).compact()
  4. Return JWT string with 200 OK
```

### Transaction Annotations

| Method | `@Transactional` | Reason |
|---|---|---|
| `registerUser` | ✅ (class-level) | Wraps DB save; ensures atomicity for the persistence step |
| `loginUser` | ✅ (class-level) | Read-only-safe; part of the transactional class |
| `getUserById` | ✅ (class-level) | Consistent read |
| `getUser(email)` | ✅ (class-level) | Consistent read |

### Business Rules

| Rule | Enforcement Point |
|---|---|
| Email must be unique | `UserRepository.findByEmail()` pre-save check |
| Password stored only as BCrypt hash | `passwordEncoder.encode()` before save; never stored as plaintext |
| Admins get no profile | Conditional branch in `registerUser` |
| Doctors and patients get linked profiles | `profileId` field populated from Feign response |
| Default role is `PATIENT` | `null` check before profile branching |

---

## 🗄 Data Access Layer

### `UserRepository`

```java
public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
```

**Design Decision — `CrudRepository` vs `JpaRepository`:**  
`CrudRepository` is used rather than `JpaRepository`. This is appropriate because `UserMS` only needs basic CRUD operations — there is no need for `JpaRepository`'s bulk delete, flush, or `findAll(Pageable)` capabilities. Using the minimal interface reduces the surface area and makes dependencies explicit.

**`findByEmail`** leverages Spring Data's method-name query derivation — no JPQL is written. Spring generates `SELECT u FROM User u WHERE u.email = :email` at startup and caches the prepared statement.

| Method | Type | Query Strategy |
|---|---|---|
| `save(User)` | Inherited | JPA `persist` or `merge` |
| `findById(Long)` | Inherited | JPA `findById` |
| `findByEmail(String)` | Derived | Spring Data method-name resolution |

---

## 📦 DTO Layer

### Overview

DTOs form the anti-corruption layer between the HTTP boundary and the domain model. Entities are never serialized directly over the wire.

| DTO | Direction | Purpose |
|---|---|---|
| `UserDTO` | Inbound (request) + Internal | Registration payload with validation; also used internally as transfer object between service and `MyUserDetailsService` |
| `LoginDTO` | Inbound (request) | Login payload — `{email, password}` |
| `ResponseDTO` | Outbound (response) | Simple message wrapper for success responses |

### `UserDTO` — Key Design Decisions

```java
@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
@NotBlank(message = "Password is mandatory")
@Pattern(
    regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,15}$",
    message = "Password must be 8-15 characters long and include at least one uppercase..."
)
private String password;
```

- **`WRITE_ONLY`** — the password field is accepted in deserialization but **never included in serialized responses**. This single annotation prevents an entire class of accidental credential exposure.
- The DTO implements `toEntity()` for converting to the JPA entity, keeping conversion logic co-located with the data contract.

### `CustomUserDetails`

Not a DTO in the traditional sense, but acts as an enriched `UserDetails` carrier:

```java
public class CustomUserDetails implements UserDetails {
    private Long id;
    private String username;   // = email
    private String email;
    private String password;   // BCrypt hash
    private Roles role;
    private String name;
    private Collection<? extends GrantedAuthority> authorities;
}
```

This design allows `JwtUtil.generateToken()` to cast `UserDetails` to `CustomUserDetails` and read domain-specific fields (`id`, `role`, `name`) without querying the database a second time.

---

## ✅ Validation

All input validation is performed via **Jakarta Bean Validation (JSR-380)** annotations declared on `UserDTO`. The `@Validated` annotation on `UserController` enables constraint validation on `@PathVariable` and `@RequestParam` in addition to `@RequestBody`.

| Annotation | Field | Constraint | Reason |
|---|---|---|---|
| `@NotBlank` | `name` | Non-null, non-empty after trimming | Names with only whitespace are meaningless |
| `@NotBlank` | `email` | Non-null, non-empty | Email is the primary identifier |
| `@Email` | `email` | RFC-compliant email format | Prevents malformed identifiers from reaching the DB |
| `@NotBlank` | `password` | Non-null, non-empty | Blank passwords would trivially pass BCrypt |
| `@Pattern` | `password` | Regex strength check | Enforces a minimum security policy at the input boundary |
| `@JsonProperty(WRITE_ONLY)` | `password` | Serialization control | Defense in depth against accidental API exposure |

### Password Policy Regex

```
^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,15}$
```

| Rule | Lookahead |
|---|---|
| At least one lowercase letter | `(?=.*[a-z])` |
| At least one uppercase letter | `(?=.*[A-Z])` |
| At least one digit | `(?=.*\d)` |
| At least one special character | `(?=.*[@$!%*?&])` |
| Length 8–15 characters | `[...]{8,15}` |

---

## ⚠️ Exception Handling

### Strategy

UserMS uses a **global exception handler** via `@RestControllerAdvice`. All exceptions thrown from any layer bubble up to `ExceptionControllerAdvice`, which maps them to structured HTTP responses using the `ErrorInfo` model.

Error message text is **externalized** — `HmsException` carries a message key (e.g., `"USER_NOT_FOUND"`), which is resolved via `environment.getProperty(e.getMessage())` at the handler level. This means error messages can be changed without modifying Java code.

### Exception Taxonomy

```mermaid
graph TD
    E["Exception (Java)"]
    E --> HE["HmsException (custom checked)<br/>Business rule violations<br/>Carries an error key string"]
    E --> MANV["MethodArgumentNotValidException<br/>@Valid @RequestBody failures"]
    E --> CVE["ConstraintViolationException<br/>@PathVariable / @RequestParam failures"]
    E --> GE["Exception (catch-all)<br/>Unexpected runtime errors"]

    HE -->|"HTTP 500"| R1["ErrorInfo"]
    MANV -->|"HTTP 400"| R2["ErrorInfo"]
    CVE -->|"HTTP 400"| R3["ErrorInfo"]
    GE -->|"HTTP 500"| R4["ErrorInfo"]

    style HE fill:#e74c3c,stroke:#333,color:#fff
    style MANV fill:#e67e22,stroke:#333,color:#fff
    style CVE fill:#e67e22,stroke:#333,color:#fff
    style GE fill:#c0392b,stroke:#333,color:#fff
```

### Error Keys in `application.properties`

| Key | Resolved Message |
|---|---|
| `USER_NOT_FOUND` | `User Not Found.` |
| `USER_ALREADY_EXISTS` | `User Already Exists.` |
| `INVALID_CREDENTIALS` | `Invalid Credentials.` |
| `TOKEN_EXPIRED` | `Token Expired.` |
| `TOKEN_INVALID` | `Token Invalid.` |

### `ErrorInfo` Model

```java
public class ErrorInfo {
    private String errorMessage;  // Human-readable, resolved from environment
    private Integer errorCode;    // HTTP status code
    private LocalDateTime timestamp;
}
```

### Handler Mapping

| Handler Method | Exception Type | HTTP Status | Trigger |
|---|---|---|---|
| `HmsExceptionHandler` | `HmsException` | `500` | Business logic violations (duplicate email, user not found, bad credentials) |
| `handleMethodArgumentNotValid` | `MethodArgumentNotValidException` | `400` | `@Valid @RequestBody` constraint failures — collects all errors via `getBindingResult()` |
| `handleConstraintViolation` | `ConstraintViolationException` | `400` | `@Validated` constraint failures on path/query params |
| `exceptionHandler` | `Exception` | `500` | Any unexpected exception not caught by specific handlers |

---

## 🔐 Security

### Security Architecture

UserMS implements a **dual-layer security model**:

1. **Service-Level Shield:** The `SecurityConfig` filter chain only permits requests that carry `X-Secret-Key: SECRET` in their headers. This header is injected by the API Gateway's `TokenFilter` after validating the client's JWT. Direct access to `UserMS` without this header is denied.

2. **Credential Management:** UserMS is the **only service** in the system that handles raw credentials. All other services receive JWT claims and trust them transitively via the Gateway's validation.

### `SecurityConfig`

```java
http.csrf(csrf -> csrf.disable())
    .authorizeHttpRequests(auth ->
        auth.requestMatchers(
                request -> "SECRET".equals(request.getHeader("X-Secret-Key")))
            .permitAll()
            .anyRequest().denyAll()
    );
```

**Design Note:** This is an internal service security boundary, not end-user authorization. Any request reaching UserMS has already passed JWT validation at the Gateway. The `X-Secret-Key` prevents direct port access and ensures the Gateway is always in the request path.

`@EnableMethodSecurity` is also present, enabling `@PreAuthorize`, `@PostAuthorize`, and `@Secured` for future endpoint-level RBAC.

### JWT Implementation

**`JwtUtil`** — Token Generation Only (no parsing; parsing is done by the Gateway's `TokenFilter`):

```java
private static final Long JWT_TOKEN_VALIDITY = 10 * 24 * 60 * 60L; // 10 days in seconds

public String generateToken(UserDetails userDetails) {
    CustomUserDetails user = (CustomUserDetails) userDetails;
    Map<String, Object> claims = new HashMap<>();
    claims.put("id",    user.getId());
    claims.put("email", user.getEmail());
    claims.put("role",  user.getRole());
    claims.put("name",  user.getName());
    return doGenerateToken(claims, user.getUsername()); // username = email
}

private String doGenerateToken(Map<String, Object> claims, String subject) {
    return Jwts.builder()
        .setClaims(claims)
        .setSubject(subject)
        .setIssuedAt(new Date(System.currentTimeMillis()))
        .setExpiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY * 1000))
        .signWith(SignatureAlgorithm.HS512, SECRET)
        .compact();
}
```

| Property | Value |
|---|---|
| **Algorithm** | `HS512` — HMAC-SHA512 (512-bit, more secure than HS256) |
| **Validity** | 10 days (noted in code as testing duration — should be reduced for production) |
| **Claims** | `id`, `email`, `role`, `name`, `sub` (email), `iat`, `exp` |
| **Secret Source** | `@Value("${jwt.secret}")` — from Config Server |

### `MyUserDetailsService` — Spring Security Bridge

```java
@Override
public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    UserDTO dto = userService.getUser(email);
    return new CustomUserDetails(
        dto.getId(),
        dto.getEmail(),   // username field = email
        dto.getEmail(),   // email field = email (redundant but explicit)
        dto.getPassword(),
        dto.getRole(),
        dto.getName(),
        null              // authorities not populated — role used from JWT claims
    );
}
```

**Why `null` authorities?** Spring Security's `AuthenticationManager` only needs the stored password hash to perform BCrypt comparison. Role-based authorization is enforced at the Gateway (JWT claim inspection) and via `@PreAuthorize` where needed — not through `GrantedAuthority` in this service.

### Password Security

| Concern | Implementation |
|---|---|
| Algorithm | BCrypt — adaptive cost function, salted by design |
| Storage | Hash is the only thing stored; plaintext is never persisted |
| Comparison | `passwordEncoder.matches(rawPassword, storedHash)` — timing-safe |
| Strength | Spring Security default (strength 10 — ~0.1s per hash) |

### Security Sequence

```mermaid
sequenceDiagram
    participant Client
    participant Gateway as API Gateway<br/>(TokenFilter)
    participant UserMS as UserMS<br/>(SecurityConfig)

    Note over Client,UserMS: Login — No prior JWT
    Client->>Gateway: POST /user/login<br/>Authorization: (none)
    Gateway->>Gateway: path == /user/login<br/>→ skip JWT check
    Gateway->>UserMS: POST /user/login<br/>+ X-Secret-Key: SECRET
    UserMS->>UserMS: FilterChain: header("X-Secret-Key") == "SECRET"<br/>→ permitAll()
    UserMS-->>Client: 200 + JWT

    Note over Client,UserMS: Protected Request — JWT required
    Client->>Gateway: GET /user/test<br/>Authorization: Bearer {jwt}
    Gateway->>Gateway: parse JWT, validate HS512 signature
    Gateway->>UserMS: GET /user/test<br/>+ X-Secret-Key: SECRET
    UserMS->>UserMS: FilterChain: header("X-Secret-Key") == "SECRET"<br/>→ permitAll()
    UserMS-->>Client: 200 OK

    Note over Client,UserMS: No Header — Blocked
    Client->>UserMS: GET /user/test<br/>(direct, no X-Secret-Key)
    UserMS->>UserMS: anyRequest().denyAll()
    UserMS-->>Client: 403 Forbidden
```

---

## 🔗 Inter-Service Communication

### Overview

UserMS communicates outbound with **ProfileMS** to create domain profiles during registration. Two IPC mechanisms are implemented:

| Mechanism | Class | Status | Usage |
|---|---|---|---|
| **OpenFeign (primary)** | `ProfileClient` | ✅ Active | Used in `UserServiceImpl.registerUser()` |
| **WebClient (secondary)** | `ApiService` | 🔶 Implemented but unused in current flow | Legacy/fallback alternative |

### OpenFeign — `ProfileClient`

```java
@FeignClient(name = "ProfileMS", configuration = FeignClientInterceptor.class)
public interface ProfileClient {

    @PostMapping("/profile/doctor/add")
    Long addDoctorProfile(@RequestBody UserDTO userDTO);

    @PostMapping("/profile/patient/add")
    Long addPatientProfile(@RequestBody UserDTO userDTO);
}
```

| Property | Value |
|---|---|
| **Target Service** | `ProfileMS` — resolved via Eureka registry |
| **Load Balancing** | Automatic via `lb://ProfileMS` URI resolution |
| **Configuration** | `FeignClientInterceptor.class` — injects `X-Secret-Key` header |
| **Return type** | `Long` — the newly created profile's ID |
| **Error handling** | Falls through to `ExceptionControllerAdvice` if ProfileMS returns an error |

### `FeignClientInterceptor`

```java
@Configuration
public class FeignClientInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.header("X-Secret-Key", "SECRET");
    }
}
```

Every Feign request from UserMS automatically includes `X-Secret-Key: SECRET`, satisfying ProfileMS's `SecurityConfig` filter chain without requiring manual header management in business code.

### Feign Call Sequence

```mermaid
sequenceDiagram
    participant USI as UserServiceImpl
    participant FC as ProfileClient (Feign)
    participant EUR as Eureka Server
    participant PMS as ProfileMS (:8081)

    USI->>FC: addDoctorProfile(userDTO)
    FC->>EUR: resolve "ProfileMS"
    EUR-->>FC: http://192.168.x.x:8081
    FC->>PMS: POST /profile/doctor/add<br/>X-Secret-Key: SECRET<br/>Body: {name, email, role, ...}
    PMS->>PMS: Save Doctor entity
    PMS-->>FC: 201 + profileId (Long)
    FC-->>USI: profileId
    USI->>USI: userDTO.setProfileId(profileId)
```

### `ApiService` — WebClient Alternative

```java
@Service
public class ApiService {
    private final WebClient.Builder webClient;

    public Mono<Long> addProfile(UserDTO userDTO) {
        if (userDTO.getRole().equals(Roles.DOCTOR)) {
            return webClient.build()
                .post()
                .uri("http://localhost:8081/profile/doctor/add")
                .bodyValue(userDTO)
                .retrieve().bodyToMono(Long.class);
        } else if (userDTO.getRole().equals(Roles.PATIENT)) {
            return webClient.build()
                .post()
                .uri("http://localhost:8081/profile/patient/add")
                .bodyValue(userDTO)
                .retrieve().bodyToMono(Long.class);
        }
        return null;
    }
}
```

> **Developer Note:** `ApiService` uses hardcoded `localhost:8081` and does not go through Eureka. It is **not used** in the current registration flow (which uses `ProfileClient`). This class appears to be a prototype that was superseded by the Feign implementation. It is a candidate for removal in a refactoring pass.

---

## ⚙️ Configuration

### `application.properties`

```properties
spring.application.name=UserMS
spring.config.import=configserver:http://localhost:8888
```

At startup, UserMS contacts the Config Server at `localhost:8888` and fetches `UserMS.properties` from the Git-backed configuration repository (`HMS-config-server`). All sensitive and environment-specific configuration is centralized there.

### Configuration Properties (from Config Server)

| Property | Source | Description |
|---|---|---|
| `server.port` | Config Server | Service HTTP port (default region: `8080`) |
| `spring.datasource.url` | Config Server | `jdbc:mysql://localhost:3306/userdb` |
| `spring.datasource.username` | `${DB_USERNAME}` | MySQL user — injected from environment |
| `spring.datasource.password` | `${DB_PASSWORD}` | MySQL password — injected from environment |
| `jwt.secret` | `${JWT_SECRET}` | HS512 signing key — minimum 64 characters |
| `spring.jpa.hibernate.ddl-auto` | Config Server | `update` — auto-migrates schema |
| `spring.jpa.show-sql` | Config Server | `true` in dev — logs generated SQL |
| `spring.jpa.properties.hibernate.format_sql` | Config Server | `true` — pretty-prints SQL |
| `spring.datasource.driver-class-name` | Config Server | `com.mysql.cj.jdbc.Driver` |

### Error Message Externalization

Error messages are also stored in `application.properties` (accessible via `Environment.getProperty()`):

| Key | Value |
|---|---|
| `USER_NOT_FOUND` | `User Not Found.` |
| `USER_ALREADY_EXISTS` | `User Already Exists.` |
| `INVALID_CREDENTIALS` | `Invalid Credentials.` |
| `TOKEN_EXPIRED` | `Token Expired.` |
| `TOKEN_INVALID` | `Token Invalid.` |

### CORS Configuration

```java
registry.addMapping("/**")
    .allowedOrigins("http://localhost:3000", "http://localhost:8080", "http://localhost:8081")
    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
    .allowedHeaders("*")
    .allowCredentials(true);
```

| Allowed Origin | Purpose |
|---|---|
| `http://localhost:3000` | React/Next.js frontend |
| `http://localhost:8080` | Same-service or internal tool |
| `http://localhost:8081` | ProfileMS (cross-origin in browser context) |

---

## 📊 Observability

### Spring Boot Actuator

UserMS includes `spring-boot-starter-actuator`. The following endpoints are available:

| Endpoint | URL | Description |
|---|---|---|
| Health | `http://localhost:{port}/actuator/health` | Service health status |
| Info | `http://localhost:{port}/actuator/info` | Build and application metadata |
| Environment | `http://localhost:{port}/actuator/env` | Resolved configuration properties |
| Beans | `http://localhost:{port}/actuator/beans` | Spring application context beans |

### Logging

UserMS relies on **Spring Boot's default Logback** configuration. There is no custom logging configuration file in the source tree. Debug-level SQL logging is enabled in the Config Server via `spring.jpa.show-sql=true` and `hibernate.format_sql=true`.

> **Note:** `System.out.println()` is used in `UserServiceImpl` for debugging (`System.out.println(profileId)`). This is a development artifact and should be replaced with `log.debug()` before production deployment.

---

## 🧩 Design Principles

### SOLID

| Principle | Implementation |
|---|---|
| **S** — Single Responsibility | `UserController` handles HTTP only. `UserServiceImpl` handles business logic only. `JwtUtil` handles token operations only. `MyUserDetailsService` bridges Spring Security to the domain model. |
| **O** — Open/Closed | `UserService` interface allows alternative implementations without modifying the controller. `FeignClientInterceptor` as a separate `RequestInterceptor` allows interceptor behavior to change without touching `ProfileClient`. |
| **L** — Liskov Substitution | `MyUserDetailsService` implements `UserDetailsService`. `CustomUserDetails` implements `UserDetails`. Either can be swapped transparently. |
| **I** — Interface Segregation | `UserService` declares only 5 methods — exactly what the service needs. `CrudRepository` is preferred over the broader `JpaRepository`. |
| **D** — Dependency Inversion | `UserController` depends on `UserService` (interface), not `UserServiceImpl`. `@RequiredArgsConstructor` enables constructor injection throughout. |

### Constructor Injection via `@RequiredArgsConstructor`

Lombok's `@RequiredArgsConstructor` generates a constructor for all `final` fields, enforcing constructor injection — the Spring-recommended approach. This makes dependencies explicit, enables immutability, and simplifies unit testing by not requiring `@Autowired` on fields.

### DTO Pattern

Entities (`User`) are never exposed over HTTP. `UserDTO`, `LoginDTO`, and `ResponseDTO` form the API contract. This decouples the database schema from the API surface — changing the `User` table does not break the API as long as the DTO is updated correctly.

### External Error Messages

Error message strings are stored in `application.properties` and resolved at runtime via `Environment.getProperty()`. This is an example of the **Externalized Configuration** pattern — changing error text requires only a config change, not a code deployment.

---

## 🔧 Developer Notes

**For contributors and engineers working on this service:**

1. **JWT validity is set to 10 days** (`JWT_TOKEN_VALIDITY = 10 * 24 * 60 * 60L`). The source comment explicitly notes this is for testing only. Reduce to 15–60 minutes with a refresh token mechanism before production.

2. **`ApiService` is dead code** — it uses hardcoded `localhost:8081` and returns a `Mono<Long>` that is never subscribed to in the current flow. The Feign client (`ProfileClient`) is used instead. `ApiService` should be removed or converted to a proper reactive client through Eureka.

3. **Distributed transaction gap** — `UserServiceImpl.registerUser()` is `@Transactional`, but the Feign call to `ProfileMS` is outside the JPA transaction boundary. If `userRepository.save()` fails after a successful `addDoctorProfile()`, the profile will exist in `ProfileMS` without a corresponding user in UserMS. A **compensating transaction** or **saga pattern** is required to fix this.

4. **`mappers` package is empty** — it exists in the package structure but contains no classes. `UserDTO.toEntity()` and `User.toDTO()` are used for conversion instead of a dedicated mapper (e.g., MapStruct).

5. **`LoginDTO` has no validation annotations** — `email` and `password` in `LoginDTO` are not annotated with `@NotBlank`. Invalid inputs (null or blank) will reach `AuthenticationManager` and result in a `500` from the Spring Security layer rather than a clean `400`. Adding `@NotBlank` to both fields is recommended.

6. **`X-Secret-Key` is hardcoded to `"SECRET"`** — both in `FeignClientInterceptor` and `SecurityConfig`. This should be externalized to a config property (`${internal.secret-key}`) before production deployment.

7. **`profileId` is nullable** — `User.profileId` has no `@Column(nullable = false)` constraint. This is intentional for `ADMIN` users (who have no profile), but it means the schema does not enforce the invariant that DOCTOR/PATIENT users always have a `profileId`.

---

## 🔮 Future Enhancements

| Enhancement | Priority | Rationale |
|---|---|---|
| **Refresh Token mechanism** | 🔴 High | Current 10-day JWT is unsuitable for production; refresh tokens allow short-lived access tokens |
| **Saga pattern for registration** | 🔴 High | Eliminates the distributed transaction gap between userdb and profiledb |
| **Redis token blacklist** | 🟡 Medium | Enables JWT revocation (logout, account suspension) without storing state in the token |
| **Rate limiting on `/login`** | 🟡 Medium | Prevents brute-force attacks; can be done at Gateway (Redis rate limiter) |
| **Resilience4j circuit breaker** | 🟡 Medium | Wrap `ProfileClient` Feign calls; fail fast if ProfileMS is unavailable |
| **Swagger / OpenAPI 3** | 🟡 Medium | Add `springdoc-openapi-starter-webmvc-ui` for interactive API docs at `/swagger-ui.html` |
| **Email verification flow** | 🟡 Medium | `User.verified` field exists in commented-out code — indicates this was planned |
| **`lastLoginAt` tracking** | 🟠 Low | Field present in commented entity code — can be uncommented and populated on login |
| **Prometheus metrics** | 🟠 Low | Custom `Counter`/`Timer` metrics for registration and login rates via Micrometer |
| **MapStruct mapper** | 🟠 Low | Replace `toDTO()`/`toEntity()` with a generated, testable mapper |
| **Docker support** | 🟠 Low | `Dockerfile` + multi-stage build for containerized deployment |
| **`LoginDTO` validation** | 🔵 Quick win | Add `@NotBlank` to `LoginDTO.email` and `LoginDTO.password` |
| **Remove `ApiService`** | 🔵 Quick win | Dead code; remove or replace with Eureka-aware `WebClient` |

---

## 🤝 Contributing

Contributions are welcome. Please follow the guidelines below to maintain code quality.

### Workflow

```bash
# 1. Fork the repository
# 2. Clone your fork
git clone https://github.com/<your-username>/PulseCare-Microservices-Based-Hospital-Management-System.git
cd PulseCare-Microservices-Based-Hospital-Management-System/UserMS

# 3. Create a feature branch
git checkout -b feature/add-refresh-token

# 4. Make changes, then verify the build
mvn clean install

# 5. Commit using Conventional Commits format
git commit -m "feat(UserMS): add refresh token endpoint with Redis store"

# 6. Push and open a PR against main
git push origin feature/add-refresh-token
```

### Contribution Standards

| Standard | Expectation |
|---|---|
| **Code style** | Follow existing patterns — constructor injection, interface-based services, thin controllers |
| **DTO pattern** | Never expose JPA entities directly in controllers |
| **Exception handling** | Throw `HmsException` with the appropriate message key; add the key to `application.properties` |
| **Commit format** | `feat:`, `fix:`, `refactor:`, `docs:`, `test:` prefixes ([Conventional Commits](https://conventionalcommits.org)) |
| **One PR per concern** | Keep pull requests focused; avoid mixing features and refactors |
| **No `System.out.println`** | Use `log.debug()` / `log.info()` via SLF4J |

---

## 🏃 Build and Run

### Prerequisites

| Tool | Version |
|---|---|
| Java JDK | 21+ |
| Maven | 3.9+ |
| MySQL | 8.0+ |
| Eureka Server | Running on `:8761` |
| Config Server | Running on `:8888` |

### 1. Create the Database

```sql
CREATE DATABASE userdb;
```

### 2. Set Environment Variables

```bash
# Linux / macOS
export DB_USERNAME=root
export DB_PASSWORD=your_password
export JWT_SECRET=your_512_bit_secret_minimum_64_characters_long

# Windows (PowerShell)
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_password"
$env:JWT_SECRET  = "your_512_bit_secret_minimum_64_characters_long"
```

### 3. Start Infrastructure First

```bash
# Start Eureka (in Eureka-Server directory)
mvn spring-boot:run

# Start Config Server (in config-server directory)
mvn spring-boot:run
```

### 4. Build and Run UserMS

```bash
cd UserMS

# Compile and package
mvn clean install

# Run tests only
mvn test

# Start the service
mvn spring-boot:run
```

The service will start on the port defined in the Config Server (default `8080`).

---

## 🔑 Environment Variables

| Variable | Description | Required | Example |
|---|---|---|---|
| `DB_USERNAME` | MySQL database username | ✅ | `root` |
| `DB_PASSWORD` | MySQL database password | ✅ | `mysecret` |
| `JWT_SECRET` | HS512 signing key — **minimum 64 characters** | ✅ | `VeryLongSecretKeyThatIsAtLeast64CharactersLongForHS512Signing!` |
| `GIT_TOKEN` | GitHub PAT for Config Server to access the config repo | ✅ (Config Server) | `ghp_...` |

---

## 📝 Sample Requests & Responses

### Register a Patient (default role)

```bash
curl -X POST http://localhost:9000/user/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Rohan Verma",
    "email": "rohan.verma@gmail.com",
    "password": "Hello@2025"
  }'
```

```json
{
  "message": "Account Created"
}
```

### Register a Doctor

```bash
curl -X POST http://localhost:9000/user/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Dr. Ananya Roy",
    "email": "ananya.roy@hospital.com",
    "password": "DocPass@7",
    "role": "DOCTOR"
  }'
```

```json
{
  "message": "Account Created"
}
```

### Login

```bash
curl -X POST http://localhost:9000/user/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "rohan.verma@gmail.com",
    "password": "Hello@2025"
  }'
```

```
eyJhbGciOiJIUzUxMiJ9.eyJpZCI6MiwiZW1haWwiOiJyb2hhbi52ZXJtYUBnbWFpbC5jb20iLCJyb2xlIjoiUEFUSUVOVCIsIm5hbWUiOiJSb2hhbiBWZXJtYSIsInN1YiI6InJvaGFuLnZlcm1hQGdtYWlsLmNvbSIsImlhdCI6MTc0OTg4MDAwMCwiZXhwIjoxNzUwNzQ0MDAwfQ.signature
```

### Validation Error — Weak Password

```bash
curl -X POST http://localhost:9000/user/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Test","email":"test@email.com","password":"weak"}'
```

```json
{
  "errorMessage": "Password must be 8-15 characters long and include at least one uppercase letter, one lowercase letter, one digit, and one special character",
  "errorCode": 400,
  "timestamp": "2025-06-14T08:30:00.123456"
}
```

### Validation Error — Invalid Email

```bash
curl -X POST http://localhost:9000/user/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Test","email":"not-an-email","password":"Secure@1"}'
```

```json
{
  "errorMessage": "Email should be valid",
  "errorCode": 400,
  "timestamp": "2025-06-14T08:31:00.654321"
}
```

---

## 📄 License

```
MIT License

Copyright (c) 2025 Shivam Korpade

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 👨‍💻 Author

<table>
  <tr>
    <td>
      <strong>Shivam Korpade</strong><br/>
      <sub>B.Tech — Computer Science and Engineering (Data Science)</sub><br/><br/>
      <a href="https://github.com/shivamkorpade985">
        <img src="https://img.shields.io/badge/GitHub-shivamkorpade985-181717?style=flat-square&logo=github" alt="GitHub"/>
      </a>
      &nbsp;
      <a href="https://www.linkedin.com/in/shivam-korpade-49a06b2bb/">
        <img src="https://img.shields.io/badge/LinkedIn-shivamkorpade-0A66C2?style=flat-square&logo=linkedin" alt="LinkedIn"/>
      </a><br/><br/>
      <code>Backend Developer</code> &nbsp;·&nbsp; <code>Java</code> &nbsp;·&nbsp; <code>Spring Boot</code> &nbsp;·&nbsp; <code>Microservices</code> &nbsp;·&nbsp; <code>REST APIs</code>
    </td>
  </tr>
</table>

---

<p align="center">
  Part of the <a href="../README.md"><strong>PulseCare Hospital Management System</strong></a> — a microservices portfolio project.<br/>
  <sub>⭐ Star the repo if this helped you understand Spring Boot microservices architecture.</sub>
</p>
