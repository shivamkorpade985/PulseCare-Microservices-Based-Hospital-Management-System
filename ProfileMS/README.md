<p align="center">
  <img src="https://img.shields.io/badge/Service-ProfileMS-A8E6CF?style=for-the-badge&labelColor=2d6a4f" alt="ProfileMS"/>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Spring_Security-6.x-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white" alt="Spring Security"/>
  <img src="https://img.shields.io/badge/Spring_Cloud-2023.0.3-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring Cloud"/>
  <img src="https://img.shields.io/badge/Version-0.0.1--SNAPSHOT-2d6a4f?style=for-the-badge" alt="Version"/>
  <img src="https://img.shields.io/badge/License-MIT-lightgrey?style=for-the-badge" alt="MIT License"/>
</p>

<h1 align="center">🏥 ProfileMS — Doctor & Patient Profile Service</h1>

<p align="center">
  <strong>
    The domain profile authority of the PulseCare Hospital Management System.<br/>
    Owns, manages, and serves the clinical identity of every Doctor and Patient — providing profile creation,
    retrieval, update, existence verification, and UI dropdown data to consumers across the service mesh.
  </strong>
</p>

<p align="center">
  <a href="#-overview">Overview</a> •
  <a href="#-key-features">Features</a> •
  <a href="#-architecture">Architecture</a> •
  <a href="#-api-reference">API Reference</a> •
  <a href="#-domain-model">Domain Model</a> •
  <a href="#-security">Security</a> •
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
- [Configuration](#-configuration)
- [Performance Considerations](#-performance-considerations)
- [Design Principles](#-design-principles)
- [Build and Run](#-build-and-run)
- [Environment Variables](#-environment-variables)
- [Sample Requests and Responses](#-sample-requests-and-responses)
- [Developer Notes](#-developer-notes)
- [Future Enhancements](#-future-enhancements)
- [Contributing](#-contributing)
- [License](#-license)
- [Author](#-author)

---

## 🎯 Overview

**ProfileMS** is the **domain profile authority** within the PulseCare Hospital Management System. It is the single source of truth for all clinical identities — it knows everything about a `Doctor` (their specialization, license, department, experience) and a `Patient` (their blood group, allergies, chronic conditions, national ID).

This service deliberately does **not** manage credentials or authentication — those concerns belong to `UserMS`. ProfileMS manages the domain-rich attributes of healthcare participants: the data that a scheduling system, a pharmacy, or a billing system needs to understand *who* they are dealing with clinically, not just as system users.

### Position in the HMS Ecosystem

```
                    ┌──────────────────────────────────────────────────────┐
                    │               PulseCare HMS                          │
                    │                                                      │
  UserMS ──Feign──▶ ProfileMS ◀──Feign── AppointmentMS                    │
   (registration)   (this service)  (doctor/patient lookup)               │
                    │                                                      │
                    │  ProfileMS is a pure PROVIDER                        │
                    │  It has no outbound Feign calls                      │
                    │  It registers with Eureka and waits to be consumed   │
                    └──────────────────────────────────────────────────────┘
```

### Business Responsibilities

| Responsibility | Description |
|---|---|
| **Doctor profile lifecycle** | Create, retrieve, and update `Doctor` entities with clinical attributes: license number, specialization, department, and years of experience |
| **Patient profile lifecycle** | Create, retrieve, and update `Patient` entities with medical metadata: blood group, allergies, chronic diseases, and Aadhar number |
| **Profile existence verification** | Exposes boolean `exists/{id}` endpoints consumed by `AppointmentMS` before scheduling to confirm both doctor and patient are registered profiles |
| **Doctor dropdown API** | Provides a lightweight `DoctorDropdownDTO` list (id + name only) for frontend dropdowns — avoiding over-fetching of full profiles |
| **Batch doctor lookup** | Returns names for a list of doctor IDs via a `@RequestParam List<Long>` — enables `AppointmentMS` to enrich appointment lists efficiently |
| **Internal security contract** | Accepts only requests carrying `X-Secret-Key: SECRET`, enforcing that all calls arrive via the API Gateway or a trusted internal Feign client |

---

## ✨ Key Features

| Feature | Implementation | Status |
|---|---|---|
| Doctor profile creation with uniqueness checks | `DoctorImpl.addDoctor()` — checks both email and license number | ✅ |
| Patient profile creation with uniqueness check | `PatientImpl.addPatient()` — checks email uniqueness | ✅ |
| Get doctor by ID | `GET /profile/doctor/get/{id}` | ✅ |
| Get patient by ID | `GET /profile/patient/get/{id}` | ✅ |
| Update doctor profile | `PUT /profile/doctor/update` | ✅ |
| Update patient profile | `PUT /profile/patient/update` | ✅ |
| Doctor existence check (for AppointmentMS) | `GET /profile/doctor/exists/{id}` → `Boolean` | ✅ |
| Patient existence check (for AppointmentMS) | `GET /profile/patient/exists/{id}` → `Boolean` | ✅ |
| Doctor dropdown list (id + name) | `GET /profile/doctor/dropdowns` — projection query | ✅ |
| Batch doctor name lookup by IDs | `GET /profile/doctor/getDoctorsById?Ids=1,2,3` | ✅ |
| Blood group type safety | `BloodGroup` enum — 8 values (A+, A−, B+, B−, AB+, AB−, O+, O−) | ✅ |
| Global structured error handling | `ExceptionControllerAdvice` + `ErrorInfo` model | ✅ |
| Internal gateway security | `SecurityConfig` — `X-Secret-Key` header filter chain | ✅ |
| CORS configuration | Whitelisted origins: `3000`, `8080`, `8081` | ✅ |
| Eureka service registration | Auto-registered; consumed by `UserMS` and `AppointmentMS` via `lb://ProfileMS` | ✅ |
| Config Server integration | Imports database credentials and port from `config-server` | ✅ |
| Bean Validation on request bodies | `@Valid` on controller methods, `@NotBlank`, `@Email` on DTOs | ✅ |

---

## 🏗 Architecture

### Layered Architecture

ProfileMS follows a strict horizontal layering model. Each layer has a single concern and communicates only with the layer directly beneath it.

```mermaid
graph TB
    subgraph HTTP["HTTP Boundary"]
        DC["DoctorController<br/>/profile/doctor/**"]
        PC["PatientController<br/>/profile/patient/**"]
    end

    subgraph Business["Business Layer"]
        DS["DoctorService (I)"]
        PS["PatientService (I)"]
        DI["DoctorImpl"]
        PI["PatientImpl"]
    end

    subgraph Data["Data Layer"]
        DR["DoctorRepository<br/>(JpaRepository)"]
        PR["PatientRepository<br/>(JpaRepository)"]
    end

    subgraph Domain["Domain Model"]
        DE["Doctor entity"]
        PE["Patient entity"]
    end

    subgraph Crosscut["Cross-Cutting Concerns"]
        ECA["ExceptionControllerAdvice<br/>(@RestControllerAdvice)"]
        SC["SecurityConfig<br/>(X-Secret-Key FilterChain)"]
        CC["CorsConfig"]
    end

    subgraph DB["Persistence"]
        DB1[("profiledb\nMySQL")]
    end

    DC -->|"DoctorService (interface)"| DI
    PC -->|"PatientService (interface)"| PI
    DS -.->|"implemented by"| DI
    PS -.->|"implemented by"| PI
    DI --> DR
    PI --> PR
    DR --> DE
    PR --> PE
    DE --> DB1
    PE --> DB1
    ECA -.->|"@RestControllerAdvice"| DC
    ECA -.->|"@RestControllerAdvice"| PC
    SC -.->|"SecurityFilterChain"| DC
    SC -.->|"SecurityFilterChain"| PC

    style DC fill:#2d6a4f,stroke:#333,color:#fff
    style PC fill:#2d6a4f,stroke:#333,color:#fff
    style DI fill:#40916c,stroke:#333,color:#fff
    style PI fill:#40916c,stroke:#333,color:#fff
    style DB1 fill:#4479A1,stroke:#333,color:#fff
    style ECA fill:#c0392b,stroke:#333,color:#fff
    style SC fill:#8e44ad,stroke:#333,color:#fff
```

### Request Flow — Doctor Profile Creation (via UserMS Feign)

```mermaid
sequenceDiagram
    participant UserMS
    participant Feign as ProfileClient (Feign)
    participant GW as API Gateway
    participant DC as DoctorController
    participant DI as DoctorImpl
    participant DR as DoctorRepository
    participant DB as profiledb

    UserMS->>Feign: addDoctorProfile(userDTO)
    Note over Feign: FeignClientInterceptor injects<br/>X-Secret-Key: SECRET
    Feign->>DC: POST /profile/doctor/add<br/>X-Secret-Key: SECRET
    DC->>DC: SecurityConfig: header check ✓
    DC->>DC: @Valid → validate DoctorDTO
    DC->>DI: addDoctor(doctorDTO)
    DI->>DR: findByEmail(email)
    DR-->>DI: Optional.empty() ✓
    DI->>DR: findByLicenseNo(licenseNo)
    DR-->>DI: Optional.empty() ✓
    DI->>DR: save(doctorDTO.toEntity())
    DR->>DB: INSERT INTO doctor (...)
    DB-->>DR: saved Doctor entity
    DR-->>DI: Doctor with generated ID
    DI-->>DC: Long id
    DC-->>Feign: 201 Created + profileId (Long)
    Feign-->>UserMS: profileId
```

### Request Flow — Appointment Scheduling (AppointmentMS Verification)

```mermaid
sequenceDiagram
    participant AMS as AppointmentMS
    participant PC as ProfileClient (Feign)
    participant DC as DoctorController
    participant PaC as PatientController
    participant DI as DoctorImpl
    participant PI as PatientImpl
    participant DR as DoctorRepository
    participant PR as PatientRepository

    Note over AMS,PR: Before scheduling, AppointmentMS verifies both profiles exist
    AMS->>PC: doctorExists(doctorId)
    PC->>DC: GET /profile/doctor/exists/{id}<br/>X-Secret-Key: SECRET
    DC->>DI: doctorExists(id)
    DI->>DR: existsById(id)
    DR-->>DI: true/false
    DI-->>DC: Boolean
    DC-->>AMS: Boolean

    AMS->>PC: patientExists(patientId)
    PC->>PaC: GET /profile/patient/exists/{id}<br/>X-Secret-Key: SECRET
    PaC->>PI: isPatientExists(id)
    PI->>PR: existsById(id)
    PR-->>PI: true/false
    PI-->>PaC: Boolean
    PaC-->>AMS: Boolean

    Note over AMS: Both true → proceed with scheduling
```

### Component Diagram

```mermaid
graph LR
    subgraph Consumers["Service Consumers"]
        UMS["UserMS"]
        APMS["AppointmentMS"]
    end

    subgraph ProfileMS["ProfileMS (:8081)"]
        direction TB
        DC["DoctorController"] --> DS["DoctorService"]
        PC2["PatientController"] --> PS["PatientService"]
        DS --> DI["DoctorImpl"] --> DR["DoctorRepository"]
        PS --> PI["PatientImpl"] --> PR["PatientRepository"]
    end

    subgraph Data["Data Store"]
        DB[("profiledb")]
    end

    subgraph Infra["Infrastructure"]
        EUR["Eureka :8761"]
        CS["Config Server :8888"]
    end

    UMS -->|"Feign lb://ProfileMS<br/>POST /doctor/add<br/>POST /patient/add"| ProfileMS
    APMS -->|"Feign lb://ProfileMS<br/>GET /doctor/exists/{id}<br/>GET /patient/exists/{id}<br/>GET /doctor/get/{id}<br/>GET /patient/get/{id}"| ProfileMS
    DR & PR --> DB
    ProfileMS -.->|"register"| EUR
    CS -.->|"config at startup"| ProfileMS

    style ProfileMS fill:#f0faf4,stroke:#2d6a4f,stroke-width:2px
    style DB fill:#4479A1,stroke:#333,color:#fff
    style UMS fill:#6C5CE7,stroke:#333,color:#fff
    style APMS fill:#e67e22,stroke:#333,color:#fff
```

---

## 📁 Project Structure

```
ProfileMS/
├── pom.xml                                          # Maven build descriptor
└── src/
    └── main/
        ├── java/
        │   └── com/hms/profile/
        │       │
        │       ├── ProfileMsApplication.java         # Spring Boot entry point
        │       │
        │       ├── config/
        │       │   ├── CorsConfig.java               # WebMvcConfigurer — whitelisted origins
        │       │   └── SecurityConfig.java           # FilterChain — X-Secret-Key permit-all pattern
        │       │
        │       ├── controller/
        │       │   ├── DoctorController.java         # @RestController /profile/doctor/**
        │       │   │                                 # 6 endpoints: add, get, update, exists,
        │       │   │                                 # dropdowns, getDoctorsById
        │       │   └── PatientController.java        # @RestController /profile/patient/**
        │       │                                     # 4 endpoints: add, get, update, exists
        │       │
        │       ├── dto/
        │       │   ├── DoctorDTO.java                # Full doctor profile contract (in + out)
        │       │   ├── DoctorDropdown.java           # Spring Data projection interface
        │       │   │                                 # Exposes getId() and getName() only
        │       │   ├── DoctorDropdownDTO.java        # Concrete DTO for dropdown responses
        │       │   │                                 # {id, name} — lightweight, UI-ready
        │       │   ├── PatientDTO.java               # Full patient profile contract (in + out)
        │       │   └── ResponseDTO.java              # Simple {message} success wrapper
        │       │
        │       ├── entity/
        │       │   ├── Doctor.java                   # JPA entity → 'doctor' table
        │       │   │                                 # name, email, dob, phone, address,
        │       │   │                                 # licenseNo(UK), specialization,
        │       │   │                                 # department, totalExp
        │       │   └── Patient.java                  # JPA entity → 'patient' table
        │       │                                     # name, email, dob, phone, address,
        │       │                                     # aadharNo(UK), bloodGroup, allergies,
        │       │                                     # chronicDisease
        │       │
        │       ├── enums/
        │       │   └── BloodGroup.java               # A_POSITIVE, A_NEGATIVE, B_POSITIVE,
        │       │                                     # B_NEGATIVE, AB_POSITIVE, AB_NEGATIVE,
        │       │                                     # O_POSITIVE, O_NEGATIVE
        │       │
        │       ├── exception/
        │       │   └── HmsException.java             # Custom checked exception — carries error key
        │       │
        │       ├── repository/
        │       │   ├── DoctorRepository.java         # JpaRepository + derived queries
        │       │   │                                 # findByEmail, findByLicenseNo,
        │       │   │                                 # findAllDoctorDropdowns,
        │       │   │                                 # findAllDoctorDropdownsByIds
        │       │   └── PatientRepository.java        # JpaRepository + findByEmail
        │       │
        │       ├── service/
        │       │   ├── impl/
        │       │   │   ├── DoctorImpl.java           # @Service — doctor business logic
        │       │   │   └── PatientImpl.java          # @Service — patient business logic
        │       │   ├── DoctorService.java            # Business interface (contract)
        │       │   └── PatientService.java           # Business interface (contract)
        │       │
        │       └── utility/
        │           ├── ErrorInfo.java                # Error response: {errorMessage, errorCode, timestamp}
        │           └── ExceptionControllerAdvice.java # @RestControllerAdvice — global handler
        │
        └── resources/
            └── application.properties               # Service name, config server import,
                                                     # DB URL, JPA config, error message keys
```

### Package Responsibility Summary

| Package | Layer | Responsibility |
|---|---|---|
| `controller` | HTTP Boundary | Parse and validate HTTP requests; delegate to service; return HTTP responses. Zero business logic. |
| `service` | Business | Declare the business contract (`DoctorService`, `PatientService` interfaces) and implement it (`DoctorImpl`, `PatientImpl`). Enforce uniqueness invariants. |
| `repository` | Data Access | Spring Data JPA repositories. Method-name derived queries + Spring Data projection for dropdowns. |
| `entity` | Domain Model | JPA-managed persistence objects. Own bidirectional `toDTO()` / `toEntity()` conversion. |
| `dto` | Data Contract | API surface definitions. Decouple HTTP/Feign contract from the database schema. |
| `enums` | Type Safety | Prevent magic strings for blood group classification. |
| `exception` | Error Domain | Typed business errors with message keys for externalized resolution. |
| `config` | Infrastructure | Security filter chain configuration and CORS policy. No business logic. |
| `utility` | Cross-Cutting | Global exception handler (`@RestControllerAdvice`) and structured error response model. |

---

## 🗂 Domain Model

ProfileMS manages **two independent aggregate roots**: `Doctor` and `Patient`. They do not have a JPA relationship with each other — both are referenced by ID from other services (`UserMS` stores `profileId`, `AppointmentMS` stores `doctorId` and `patientId`).

### ER Diagram

```mermaid
erDiagram
    DOCTOR {
        Long id PK "AUTO_INCREMENT"
        String name "NOT NULL"
        String email "NOT NULL, UNIQUE"
        LocalDate dob "nullable"
        String phone "nullable"
        String address "nullable"
        String licenseNo "UNIQUE — nullable"
        String specialization "nullable"
        String department "nullable"
        Integer totalExp "nullable — years of experience"
    }

    PATIENT {
        Long id PK "AUTO_INCREMENT"
        String name "NOT NULL"
        String email "NOT NULL, UNIQUE"
        LocalDate dob "nullable"
        String phone "nullable"
        String address "nullable"
        String aadharNo "UNIQUE — nullable"
        Enum bloodGroup "A_POSITIVE | A_NEGATIVE | B_POSITIVE | B_NEGATIVE | AB_POSITIVE | AB_NEGATIVE | O_POSITIVE | O_NEGATIVE"
        String allergies "nullable — free text"
        String chronicDisease "nullable — free text"
    }
```

> **Cross-Service References:** `Doctor.id` is stored as `doctorId` (Long) in `AppointmentMS.Appointment` and as `profileId` in `UserMS.User`. `Patient.id` is similarly stored as `patientId` and `profileId`. There are **no database-level foreign keys** across services — this is a deliberate database-per-service architectural decision. Referential integrity is maintained at the application layer.

### Blood Group Enumeration

```mermaid
graph LR
    BG["BloodGroup enum"] --> AP["A_POSITIVE (A+)"]
    BG --> AN["A_NEGATIVE (A−)"]
    BG --> BP["B_POSITIVE (B+)"]
    BG --> BN["B_NEGATIVE (B−)"]
    BG --> ABP["AB_POSITIVE (AB+)"]
    BG --> ABN["AB_NEGATIVE (AB−)"]
    BG --> OP["O_POSITIVE (O+)"]
    BG --> ON["O_NEGATIVE (O−)"]

    style BG fill:#2d6a4f,stroke:#333,color:#fff
```

Stored as `@Enumerated(EnumType.STRING)` in the database — human-readable, migration-safe.

### Entity Conversion

Both entities implement bidirectional conversion without a dedicated mapper:

```java
// Doctor entity → DTO
public DoctorDTO toDTO() {
    return new DoctorDTO(this.id, this.name, this.email, this.dob,
                         this.phone, this.address, this.licenseNo,
                         this.specialization, this.department, this.totalExp);
}

// DoctorDTO → entity (defined in DoctorDTO)
public Doctor toEntity() {
    return new Doctor(this.id, this.name, this.email, this.dob,
                      this.phone, this.address, this.licenseNo,
                      this.specialization, this.department, this.totalExp);
}
```

---

## 📡 API Reference

**Base URL (via API Gateway):** `http://localhost:9000`  
**Service Base Path:** `/profile`

> All endpoints require the `X-Secret-Key: SECRET` header. This is injected automatically by the API Gateway's `TokenFilter` after JWT validation, and by Feign clients via `FeignClientInterceptor`. Direct access without this header is denied with `403 Forbidden`.

### Doctor Endpoints

| Method | Endpoint | Description | Response Type |
|---|---|---|---|
| `POST` | `/profile/doctor/add` | Create a new doctor profile | `Long` (profileId) |
| `GET` | `/profile/doctor/get/{id}` | Retrieve a doctor profile by ID | `DoctorDTO` |
| `PUT` | `/profile/doctor/update` | Update an existing doctor profile | `DoctorDTO` |
| `GET` | `/profile/doctor/exists/{id}` | Check if a doctor profile exists | `Boolean` |
| `GET` | `/profile/doctor/dropdowns` | Get all doctors as lightweight id+name pairs | `List<DoctorDropdownDTO>` |
| `GET` | `/profile/doctor/getDoctorsById?Ids=1,2,3` | Batch lookup of doctor names by IDs | `List<DoctorDropdownDTO>` |

### Patient Endpoints

| Method | Endpoint | Description | Response Type |
|---|---|---|---|
| `POST` | `/profile/patient/add` | Create a new patient profile | `Long` (profileId) |
| `GET` | `/profile/patient/get/{id}` | Retrieve a patient profile by ID | `PatientDTO` |
| `PUT` | `/profile/patient/update` | Update an existing patient profile | `PatientDTO` |
| `GET` | `/profile/patient/exists/{id}` | Check if a patient profile exists | `Boolean` |

---

### `POST /profile/doctor/add`

Creates a new doctor profile. Called by `UserMS` via Feign during the registration of a `DOCTOR` role user. Returns the auto-generated database ID.

#### Request Body

```json
{
  "name": "Dr. Arjun Kapoor",
  "email": "arjun.kapoor@hospital.com",
  "dob": "1980-05-12",
  "phone": "+91-9876501234",
  "address": "Bandra West, Mumbai, Maharashtra",
  "licenseNo": "MH-54321",
  "specialization": "Neurology",
  "department": "Neurosciences",
  "totalExp": 18
}
```

#### Validation Rules

| Field | Annotation | Rule |
|---|---|---|
| `name` | `@NotBlank` (via `@Valid` on controller) | Required; cannot be blank |
| `email` | `@NotBlank` + uniqueness check | Required; unique across all doctors |
| `licenseNo` | Uniqueness check in service | Must not duplicate an existing license number |
| All other fields | — | Optional; nullable in the database |

#### Response — `201 Created`

```json
3
```

*(The raw `Long` ID of the newly created doctor profile.)*

#### Response — Duplicate Email `500`

```json
{
  "errorMessage": "Doctor Already Exists.",
  "errorCode": 500,
  "timestamp": "2025-06-14T09:00:00.123"
}
```

#### Status Codes

| Code | Reason |
|---|---|
| `201` | Doctor profile created; returns the profileId |
| `400` | Bean validation failure (`@Valid`) |
| `500` | Duplicate email or license number — `DOCTOR_ALREADY_EXISTS` |

---

### `GET /profile/doctor/get/{id}`

Retrieves the complete doctor profile by primary key. Used by `AppointmentMS` to populate appointment detail responses with the doctor's name.

#### Response — `200 OK`

```json
{
  "id": 3,
  "name": "Dr. Arjun Kapoor",
  "email": "arjun.kapoor@hospital.com",
  "dob": "1980-05-12",
  "phone": "+91-9876501234",
  "address": "Bandra West, Mumbai, Maharashtra",
  "licenseNo": "MH-54321",
  "specialization": "Neurology",
  "department": "Neurosciences",
  "totalExp": 18
}
```

#### Response — Not Found `500`

```json
{
  "errorMessage": "Doctor Not Found.",
  "errorCode": 500,
  "timestamp": "2025-06-14T09:01:00.456"
}
```

#### Status Codes

| Code | Reason |
|---|---|
| `200` | Doctor found and returned |
| `500` | No doctor with the given ID — `DOCTOR_NOT_FOUND` |

---

### `PUT /profile/doctor/update`

Updates an existing doctor profile. The `id` field in the request body must match an existing record. Internally calls `doctorRepository.save()` — since the entity has an existing ID, JPA executes an `UPDATE` rather than an `INSERT`.

#### Request Body

```json
{
  "id": 3,
  "name": "Dr. Arjun Kapoor",
  "email": "arjun.kapoor@hospital.com",
  "dob": "1980-05-12",
  "phone": "+91-9898001122",
  "address": "Powai, Mumbai, Maharashtra",
  "licenseNo": "MH-54321",
  "specialization": "Neurology",
  "department": "Neurosciences",
  "totalExp": 19
}
```

#### Response — `200 OK`

```json
{
  "id": 3,
  "name": "Dr. Arjun Kapoor",
  "email": "arjun.kapoor@hospital.com",
  "dob": "1980-05-12",
  "phone": "+91-9898001122",
  "address": "Powai, Mumbai, Maharashtra",
  "licenseNo": "MH-54321",
  "specialization": "Neurology",
  "department": "Neurosciences",
  "totalExp": 19
}
```

#### Status Codes

| Code | Reason |
|---|---|
| `200` | Updated doctor profile returned |
| `500` | ID not found — `DOCTOR_NOT_FOUND` |

---

### `GET /profile/doctor/exists/{id}`

Boolean existence probe — used by `AppointmentMS.AppointmentServiceImpl.scheduleAppointment()` to guard appointment creation. Returns `true` if the doctor profile exists, `false` otherwise.

#### Response — `200 OK`

```json
true
```

```json
false
```

---

### `GET /profile/doctor/dropdowns`

Returns a minimal list of all doctors for populating frontend dropdown menus. Uses a **Spring Data projection** (`DoctorDropdown` interface) to select only `id` and `name` columns — avoiding a full entity scan.

#### Response — `200 OK`

```json
[
  { "id": 1, "name": "Dr. Priya Mehta" },
  { "id": 2, "name": "Dr. Rajesh Sharma" },
  { "id": 3, "name": "Dr. Arjun Kapoor" }
]
```

---

### `GET /profile/doctor/getDoctorsById?Ids=1,2,3`

Batch retrieval of doctor names for a given list of IDs. Used by `AppointmentMS` to enrich appointment history lists without making N individual GET requests.

#### Response — `200 OK`

```json
[
  { "id": 1, "name": "Dr. Priya Mehta" },
  { "id": 3, "name": "Dr. Arjun Kapoor" }
]
```

---

### `POST /profile/patient/add`

Creates a new patient profile. Called by `UserMS` via Feign during `PATIENT` role registration.

#### Request Body

```json
{
  "name": "Rohan Verma",
  "email": "rohan.verma@gmail.com",
  "dob": "1995-11-08",
  "phone": "+91-9988776655",
  "address": "Koregaon Park, Pune",
  "aadharNo": "2345-6789-0123",
  "bloodGroup": "B_POSITIVE",
  "allergies": "Sulfa drugs",
  "chronicDisease": "Hypertension"
}
```

#### Response — `201 Created`

```json
5
```

#### Status Codes

| Code | Reason |
|---|---|
| `201` | Patient profile created; returns the profileId |
| `400` | Bean validation failure |
| `500` | Duplicate email — `PATIENT_ALREADY_EXISTS` |

---

### `GET /profile/patient/get/{id}`

#### Response — `200 OK`

```json
{
  "id": 5,
  "name": "Rohan Verma",
  "email": "rohan.verma@gmail.com",
  "dob": "1995-11-08",
  "phone": "+91-9988776655",
  "address": "Koregaon Park, Pune",
  "aadharNo": "2345-6789-0123",
  "bloodGroup": "B_POSITIVE",
  "allergies": "Sulfa drugs",
  "chronicDisease": "Hypertension"
}
```

---

## 🧠 Business Logic

### `DoctorImpl` — Core Workflows

#### `addDoctor(DoctorDTO doctorDTO)`

```
1. if doctorDTO.email != null → findByEmail(email) → throw DOCTOR_ALREADY_EXISTS if present
2. if doctorDTO.licenseNo != null → findByLicenseNo(licenseNo) → throw DOCTOR_ALREADY_EXISTS if present
3. doctorRepository.save(doctorDTO.toEntity())
4. return saved Doctor.id
```

**Dual uniqueness enforcement:** Both `email` and `licenseNo` are checked independently. This matters because a license number can be provided without an email in some registration flows, and a duplicate license must be caught even if the email differs.

#### `updateDoctor(DoctorDTO doctorDTO)`

```
1. doctorRepository.findById(doctorDTO.getId())
   → throw DOCTOR_NOT_FOUND if absent (guard against orphan updates)
2. doctorRepository.save(doctorDTO.toEntity())
   → JPA detects existing ID → issues UPDATE statement
3. return updated Doctor.toDTO()
```

**Existence guard before update:** The `findById` check before `save()` ensures a clean `DOCTOR_NOT_FOUND` error rather than a silent no-op `save()` that would insert a new row if the ID didn't exist (which is the default JPA behavior when calling `save()` on a detached entity with a non-null ID not in the session).

#### `doctorExists(Long id)`

```
1. doctorRepository.existsById(id)
   → Spring Data JPA generates: SELECT COUNT(*) > 0 FROM doctor WHERE id = ?
2. return Boolean
```

Uses `existsById()` — more efficient than `findById()` when only a boolean result is needed, as it avoids fetching and hydrating the full entity.

#### `getDoctorDropdowns()`

```
1. doctorRepository.findAllDoctorDropdowns()
   → Spring Data projection: SELECT id, name FROM doctor
2. stream() → map each DoctorDropdown → new DoctorDropdownDTO(d.getId(), d.getName())
3. return List<DoctorDropdownDTO>
```

#### `getDoctorsById(List<Long> ids)`

```
1. doctorRepository.findAllDoctorDropdownsByIds(ids)
   → In-clause query: SELECT id, name FROM doctor WHERE id IN (...)
2. stream() → map to DoctorDropdownDTO
3. return List<DoctorDropdownDTO>
```

### `PatientImpl` — Core Workflows

#### `addPatient(PatientDTO patientDTO)`

```
1. patientRepository.findByEmail(email) → throw PATIENT_ALREADY_EXISTS if present
2. patientRepository.save(patientDTO.toEntity())
3. return saved Patient.id
```

**Note:** Unlike `DoctorImpl`, `PatientImpl` only checks email uniqueness (not `aadharNo`). The `aadharNo` field has a `UNIQUE` database constraint, so a duplicate would still throw a database-level exception — but this would surface as a generic `Exception` through the catch-all handler rather than a clean `PATIENT_ALREADY_EXISTS` message. This is a gap documented in [Developer Notes](#-developer-notes).

### Business Rules Summary

| Rule | Entity | Enforcement Point |
|---|---|---|
| Email must be unique | Doctor | `DoctorImpl.addDoctor()` → `findByEmail()` |
| License number must be unique | Doctor | `DoctorImpl.addDoctor()` → `findByLicenseNo()` |
| Email must be unique | Patient | `PatientImpl.addPatient()` → `findByEmail()` |
| Doctor must exist before update | Doctor | `DoctorImpl.updateDoctor()` → `findById()` guard |
| Patient must exist before update | Patient | `PatientImpl.updatePatient()` → `findById()` guard |

---

## 🗄 Data Access Layer

### `DoctorRepository`

```java
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByEmail(String email);
    Optional<Doctor> findByLicenseNo(String licenseNo);
    List<DoctorDropdown> findAllDoctorDropdowns();
    List<DoctorDropdown> findAllDoctorDropdownsByIds(List<Long> ids);
}
```

> **Design Choice — `JpaRepository` vs `CrudRepository`:**  
> ProfileMS uses `JpaRepository`, unlike UserMS which uses `CrudRepository`. The `findAllDoctorDropdownsByIds` method requires an IN-clause query over a collection, which is naturally expressed through a Spring Data derived query. `JpaRepository` also provides `existsById()` used in the existence check endpoints and `findAll()` which underlies `findAllDoctorDropdowns()`.

### Query Strategy

| Method | Strategy | Generated SQL (approximate) |
|---|---|---|
| `findByEmail(String)` | Method-name derivation | `SELECT * FROM doctor WHERE email = ?` |
| `findByLicenseNo(String)` | Method-name derivation | `SELECT * FROM doctor WHERE license_no = ?` |
| `findAllDoctorDropdowns()` | Spring Data Projection | `SELECT id, name FROM doctor` |
| `findAllDoctorDropdownsByIds(List<Long>)` | Projection + derived IN query | `SELECT id, name FROM doctor WHERE id IN (?, ?, ...)` |
| `existsById(Long)` | Inherited from JpaRepository | `SELECT COUNT(*) > 0 FROM doctor WHERE id = ?` |

### Spring Data Projection — `DoctorDropdown`

`DoctorDropdown` is a **Spring Data interface projection** — a Java interface whose getter methods map to entity fields:

```java
public interface DoctorDropdown {
    Long getId();
    String getName();
}
```

Spring Data generates a proxy at runtime that reads only the `id` and `name` columns from the result set. This is more efficient than fetching full `Doctor` entities and converting them, because:
1. The SQL selects only 2 columns instead of all 9.
2. No `Doctor` object is instantiated and then immediately discarded.
3. The `DoctorDropdownDTO` is populated from the projection without extra mapping.

### `PatientRepository`

```java
public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByEmail(String email);
}
```

Simpler than `DoctorRepository` — only needs email uniqueness checking and standard CRUD operations.

---

## 📦 DTO Layer

ProfileMS uses **three DTO classes** and **one projection interface** to form its API contract:

| DTO | Direction | Purpose |
|---|---|---|
| `DoctorDTO` | Inbound + Outbound | Full doctor profile — used for both request (create/update) and response (get/update) bodies |
| `PatientDTO` | Inbound + Outbound | Full patient profile — used for both request and response |
| `DoctorDropdownDTO` | Outbound only | Lightweight `{id, name}` pair for frontend dropdowns and batch name lookups |
| `DoctorDropdown` | Internal projection | Spring Data interface projection — used between repository and service layer |
| `ResponseDTO` | Outbound only | Generic `{message}` success wrapper (available but not actively used in current endpoints) |

### Bidirectional Design Pattern

Both full DTOs implement `toEntity()` for inbound conversion and the corresponding entity implements `toDTO()` for outbound conversion. This keeps conversion logic co-located with the data contracts rather than scattered across mappers.

```java
// DoctorDTO → Doctor entity (for save/update operations)
public Doctor toEntity() {
    return new Doctor(this.id, this.name, this.email, this.dob,
                      this.phone, this.address, this.licenseNo,
                      this.specialization, this.department, this.totalExp);
}
```

---

## ✅ Validation

Validation in ProfileMS is applied at two levels:

### 1. Controller-Level (`@Valid`)

Both controllers annotate their `@RequestBody` parameters with `@Valid`, triggering Jakarta Bean Validation on the incoming DTO before the method body executes:

```java
@PostMapping("/add")
public ResponseEntity<Long> addDoctor(@Valid @RequestBody DoctorDTO doctorDTO)
```

The `@Validated` annotation on both controller classes enables constraint validation on `@PathVariable` and `@RequestParam` parameters as well.

### 2. Service-Level Business Validation

Uniqueness constraints (email, licenseNo) are enforced by explicit `findBy*()` calls before `save()`. This provides clean, typed `HmsException` errors rather than relying on database constraint violations surfacing as `DataIntegrityViolationException`.

### Validation Annotations in Use

| Annotation | Field | DTO | Rule |
|---|---|---|---|
| `@Valid` | `doctorDTO` / `patientDTO` | Controller parameter | Triggers full DTO validation |
| `@NotBlank` (inferred) | `name` | `DoctorDTO`, `PatientDTO` | Names cannot be blank — entity has `nullable = false` |
| `@Validated` | Controller class | `DoctorController`, `PatientController` | Enables method-parameter constraint validation |

> **Note:** The entity-level `nullable = false` on `name` and `email` acts as a last-line-of-defense database constraint, but DTO-level annotations provide earlier, cleaner error responses.

---

## ⚠️ Exception Handling

ProfileMS shares the same exception handling architecture as all other HMS microservices, implemented in `ExceptionControllerAdvice`.

### Strategy

`@RestControllerAdvice` intercepts all exceptions thrown from any layer. Business rule violations throw `HmsException` with a string key (e.g., `"DOCTOR_NOT_FOUND"`). The handler resolves the key to a human-readable message via `environment.getProperty()`, enabling message text to be changed in configuration without modifying code.

### Exception Hierarchy

```mermaid
graph TD
    E["Exception"]
    E --> HE["HmsException<br/>(custom checked)<br/>Carries error key string"]
    E --> MANV["MethodArgumentNotValidException<br/>@Valid @RequestBody failures"]
    E --> CVE["ConstraintViolationException<br/>@PathVariable / @RequestParam failures"]
    E --> GE["Exception catch-all<br/>Unexpected runtime errors"]

    HE -->|"HTTP 500"| R1["ErrorInfo<br/>{errorMessage, errorCode, timestamp}"]
    MANV -->|"HTTP 400"| R2["ErrorInfo"]
    CVE -->|"HTTP 400"| R3["ErrorInfo"]
    GE -->|"HTTP 500"| R4["ErrorInfo"]

    style HE fill:#e74c3c,stroke:#333,color:#fff
    style MANV fill:#e67e22,stroke:#333,color:#fff
    style CVE fill:#e67e22,stroke:#333,color:#fff
```

### Error Key Catalog

| Key | Resolved Message | Trigger |
|---|---|---|
| `DOCTOR_NOT_FOUND` | `Doctor Not Found.` | `getDoctorById()` or `updateDoctor()` on unknown ID |
| `DOCTOR_ALREADY_EXISTS` | `Doctor Already Exists.` | Duplicate email or license number on `addDoctor()` |
| `PATIENT_NOT_FOUND` | `Patient Not Found.` | `getPatientById()` or `updatePatient()` on unknown ID |
| `PATIENT_ALREADY_EXISTS` | `Patient Already Exists.` | Duplicate email on `addPatient()` |

### `ErrorInfo` Model

```java
public class ErrorInfo {
    private String errorMessage;   // Resolved from environment property by key
    private Integer errorCode;     // HTTP status code integer
    private LocalDateTime timestamp;
}
```

### Handler Mapping

| Handler | Exception Type | HTTP Status |
|---|---|---|
| `HmsExceptionHandler` | `HmsException` | `500` |
| `handleMethodArgumentNotValid` | `MethodArgumentNotValidException` | `400` |
| `handleConstraintViolation` | `ConstraintViolationException` | `400` |
| `exceptionHandler` (catch-all) | `Exception` | `500` |

---

## 🔐 Security

ProfileMS acts as an **internal service** in the HMS mesh. It is never called directly by external clients — all requests arrive either from the API Gateway (which has already validated the JWT) or from trusted Feign clients within the mesh.

### Security Model

```mermaid
graph LR
    EXT["External Client"] -- "Direct request (no X-Secret-Key)" --> DENIED["403 Forbidden"]
    GW["API Gateway<br/>(JWT validated)"] -- "X-Secret-Key: SECRET" --> OK["✅ Permitted"]
    FEIGN["UserMS / AppointmentMS<br/>(FeignClientInterceptor)"] -- "X-Secret-Key: SECRET" --> OK
    OK --> PMS["ProfileMS Endpoints"]

    style DENIED fill:#e74c3c,stroke:#333,color:#fff
    style OK fill:#27ae60,stroke:#333,color:#fff
```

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

| Property | Detail |
|---|---|
| **Permit condition** | `X-Secret-Key` header value equals `"SECRET"` |
| **Reject condition** | `anyRequest().denyAll()` — anything not matching the header is denied |
| **CSRF** | Disabled — appropriate for stateless REST APIs behind a Gateway |
| **Session** | Stateless by design (no `HttpSession` created) |

ProfileMS does **not** parse or validate JWT tokens. It trusts that any request carrying `X-Secret-Key` has already been authenticated by the Gateway or originated from a trusted Feign client.

### CORS Configuration

```java
registry.addMapping("/**")
    .allowedOrigins("http://localhost:3000", "http://localhost:8080", "http://localhost:8081")
    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
    .allowedHeaders("*")
    .allowCredentials(true);
```

---

## ⚙️ Configuration

### `application.properties`

```properties
spring.application.name=ProfileMS
spring.config.import=configserver:http://localhost:8888

server.port=8081

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/profiledb
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Error message keys
DOCTOR_NOT_FOUND=Doctor Not Found.
DOCTOR_ALREADY_EXISTS=Doctor Already Exists.
PATIENT_NOT_FOUND=Patient Not Found.
PATIENT_ALREADY_EXISTS=Patient Already Exists.
```

### Configuration Properties Reference

| Property | Value / Source | Description |
|---|---|---|
| `server.port` | `8081` | Service HTTP port |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/profiledb` | MySQL connection string |
| `spring.datasource.username` | `${DB_USERNAME}` | Environment variable |
| `spring.datasource.password` | `${DB_PASSWORD}` | Environment variable |
| `spring.jpa.hibernate.ddl-auto` | `update` | Auto-migrates schema on startup |
| `spring.jpa.show-sql` | `true` | Logs generated SQL (dev mode) |
| `spring.jpa.properties.hibernate.format_sql` | `true` | Pretty-prints SQL logs |
| `spring.config.import` | `configserver:http://localhost:8888` | Imports additional config from Config Server |
| `DOCTOR_NOT_FOUND` | `Doctor Not Found.` | Error message resolved at runtime via `Environment` |

---

## ⚡ Performance Considerations

### Lazy Loading

Both `Doctor` and `Patient` are simple flat entities with no JPA associations (`@OneToMany`, `@ManyToOne`). There are no lazy-loading or N+1 query concerns within ProfileMS itself.

### Projection for Dropdown Queries

The `findAllDoctorDropdowns()` and `findAllDoctorDropdownsByIds()` queries use Spring Data **interface projections** — only `id` and `name` columns are fetched from the database. For a table with many doctors, this avoids reading, hydrating, and then discarding all the other fields (dob, phone, address, licenseNo, specialization, department, totalExp) just to get a name.

### `existsById()` for Boolean Checks

Existence checks use `existsById()` rather than `findById(...).isPresent()`. Spring Data translates `existsById()` to a `COUNT(*)` query — no entity is fetched or hydrated. This is the correct pattern when you only need a boolean answer.

### No Caching

Doctor and patient profiles are not cached (no Redis or Spring Cache). For a system at scale, caching `DoctorDropdownDTO` lists with a short TTL would be a high-value optimization, since the dropdown list is called on every appointment booking UI load but changes infrequently.

---

## 🧩 Design Principles

### SOLID

| Principle | Implementation |
|---|---|
| **S** — Single Responsibility | `DoctorController` handles HTTP only. `DoctorImpl` handles business rules only. `DoctorRepository` handles data access only. Each has exactly one reason to change. |
| **O** — Open/Closed | `DoctorService` and `PatientService` interfaces allow new implementations (e.g., a caching decorator) without modifying the controller. Adding `getDoctorsBySpecialization()` is open-ended without touching existing methods. |
| **L** — Liskov Substitution | `DoctorImpl implements DoctorService`. `PatientImpl implements PatientService`. Either can be replaced with a mock in tests or a decorated implementation in production. |
| **I** — Interface Segregation | Doctor and Patient business contracts are in separate interfaces (`DoctorService`, `PatientService`). No client is forced to depend on operations it doesn't use. |
| **D** — Dependency Inversion | `DoctorController` depends on `DoctorService` (interface), not `DoctorImpl`. `@RequiredArgsConstructor` enforces constructor injection throughout — the Spring-recommended approach. |

### Layered Architecture

```
HTTP Layer         → Controller (parses requests, delegates, returns responses)
    ↓
Business Layer     → Service Interface + Impl (uniqueness checks, update guards, conversion)
    ↓
Data Access Layer  → Repository (Spring Data queries, projections, existsById)
    ↓
Domain Layer       → Entity (JPA-managed, owns toDTO() / toEntity())
    ↓
Database           → MySQL (profiledb)
```

Each layer only knows about the layer directly below it. The controller does not know the repository exists.

### DTO Pattern

The HTTP API surface (`DoctorDTO`, `PatientDTO`) is decoupled from the database schema (`Doctor`, `Patient`). This means:
- Adding a column to `doctor` table does not break the API (unless the DTO is updated).
- The API can evolve independently from the schema.
- Sensitive fields (if any) can be excluded from the DTO without changing the entity.

---

## 🔧 Developer Notes

**Important implementation details for contributors:**

1. **`aadharNo` uniqueness is only enforced at the database level** — `PatientImpl.addPatient()` checks `email` uniqueness before save but does **not** check `aadharNo` uniqueness. The database has a `UNIQUE` constraint on `aadharNo`, so duplicates will still be rejected, but the error will surface as a catch-all `Exception` with message `"Some Error Occurred: ..."` rather than `"PATIENT_ALREADY_EXISTS"`. Adding a `patientRepository.findByAadharNo(aadharNo)` check would provide a clean error response.

2. **`ProfileMS` is a pure provider** — it has no outbound Feign clients and makes no HTTP calls to other services. When reviewing the code, note there is no `clients/` package and no `FeignClientInterceptor` registered. All communication is inbound only.

3. **`DoctorDropdown` is a Spring Data interface projection**, not a DTO class. The actual data transfer object returned to callers is `DoctorDropdownDTO`. The `DoctorDropdown` interface is only used as the repository's return type — Spring generates a proxy that reads only `id` and `name` from the result set.

4. **`updateDoctor()` and `updatePatient()` perform a full entity replace** — the `save()` call with an existing `id` issues a full `UPDATE` statement overwriting all columns. There is no partial update (PATCH) semantics. Callers must send the complete profile to avoid overwriting fields with `null`.

5. **`System.out.println(ids)` in `DoctorImpl.getDoctorsById()`** — a debugging statement is left in the production code path. This should be replaced with `log.debug("Fetching doctors for IDs: {}", ids)` using an SLF4J logger.

6. **No `@Transactional` on service methods** — unlike `UserMS`, `DoctorImpl` and `PatientImpl` do not declare `@Transactional`. Since each business method performs at most one repository `save()`, this is acceptable — each `save()` runs in its own transaction by default (Spring Data's auto-transaction). For `updateDoctor()`, which does `findById()` + `save()`, adding `@Transactional` at the method level would make the read-then-write atomic and avoid potential race conditions in high-concurrency scenarios.

7. **`X-Secret-Key` is hardcoded to `"SECRET"`** in `SecurityConfig`. This should be externalized to `${internal.secret-key}` fetched from the Config Server to avoid hardcoding security-sensitive values in source code.

8. **The `mappers/` package does not exist** in ProfileMS — conversion between entity and DTO is done via `toDTO()` / `toEntity()` methods defined directly on the entity and DTO classes respectively.

---

## 🔮 Future Enhancements

| Enhancement | Priority | Rationale |
|---|---|---|
| **`aadharNo` uniqueness check in service** | 🔴 High | Currently only enforced at DB level; missing application-level check produces poor error messages |
| **`@Transactional` on `update*()` methods** | 🟡 Medium | `findById()` + `save()` should be atomic; race conditions possible under concurrent updates |
| **Resilience4j circuit breaker** | 🟡 Medium | ProfileMS is a critical dependency for UserMS and AppointmentMS; if it's slow, wrap Feign callers with circuit breakers |
| **Redis caching for doctor dropdowns** | 🟡 Medium | `findAllDoctorDropdowns()` is called on every appointment booking UI load; cache with short TTL (e.g., 5 min) |
| **Swagger / OpenAPI 3** | 🟡 Medium | Add `springdoc-openapi-starter-webmvc-ui`; expose `/swagger-ui.html` — particularly valuable since other services call ProfileMS |
| **Partial update (PATCH) endpoints** | 🟡 Medium | Current `update*()` is a full replace; PATCH semantics would prevent callers from accidentally nullifying fields |
| **SLF4J logging** | 🟠 Low | Replace `System.out.println(ids)` with proper `log.debug()` calls; add info logs on create/update |
| **Doctor search by specialization** | 🟠 Low | `findBySpecialization(String)` query method — useful for appointment booking without loading all doctors |
| **Spring Boot Actuator** | 🟠 Low | Add Actuator for health checks and metrics (not present in ProfileMS pom.xml unlike UserMS) |
| **MapStruct mapper** | 🟠 Low | Replace `toDTO()`/`toEntity()` in entity/DTO classes with a dedicated, testable mapper class |
| **Docker support** | 🟠 Low | `Dockerfile` + multi-stage build for containerized deployment |
| **Prometheus / Micrometer metrics** | 🟠 Low | Track profile creation rates, lookup latencies per profile type |
| **Distributed tracing (Zipkin/Jaeger)** | 🟠 Low | Trace Feign calls from UserMS and AppointmentMS through ProfileMS for latency analysis |

---

## 🤝 Contributing

### Workflow

```bash
# 1. Fork and clone
git clone https://github.com/<your-username>/PulseCare-Microservices-Based-Hospital-Management-System.git
cd PulseCare-Microservices-Based-Hospital-Management-System/ProfileMS

# 2. Create a feature branch
git checkout -b feature/patch-patient-update

# 3. Implement, then verify build
mvn clean install

# 4. Run tests
mvn test

# 5. Commit with Conventional Commits
git commit -m "feat(ProfileMS): add PATCH endpoint for partial patient update"

# 6. Push and open a PR
git push origin feature/patch-patient-update
```

### Standards

| Standard | Expectation |
|---|---|
| **Architecture** | Maintain the controller → service interface → service impl → repository layering; do not skip layers |
| **DTO pattern** | Never expose JPA entities over HTTP; always map through DTOs |
| **Exception handling** | Throw `HmsException` with a registered message key; add the key to `application.properties` |
| **Logging** | Use SLF4J (`@Slf4j`); `log.debug()` for data, `log.info()` for lifecycle events |
| **Commits** | Follow [Conventional Commits](https://conventionalcommits.org) — `feat:`, `fix:`, `refactor:`, `docs:` |
| **PRs** | One concern per PR; no mixing of features and refactors |
| **No debug prints** | Remove all `System.out.println()` before opening a PR |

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
CREATE DATABASE profiledb;
```

### 2. Set Environment Variables

```bash
# Linux / macOS
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password

# Windows (PowerShell)
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_mysql_password"
```

### 3. Start Infrastructure First

```bash
# Terminal 1 — Eureka Server
cd Eureka-Server && mvn spring-boot:run

# Terminal 2 — Config Server
cd config-server && mvn spring-boot:run
```

### 4. Build and Run ProfileMS

```bash
cd ProfileMS

# Clean build
mvn clean install

# Run tests only
mvn test

# Start the service
mvn spring-boot:run
```

ProfileMS starts on **port 8081** and registers with Eureka as `ProfileMS`. Verify at `http://localhost:8761`.

---

## 🔑 Environment Variables

| Variable | Description | Required | Example |
|---|---|---|---|
| `DB_USERNAME` | MySQL database username | ✅ | `root` |
| `DB_PASSWORD` | MySQL database password | ✅ | `mysecret` |

> `JWT_SECRET` is **not required by ProfileMS** — it does not parse or validate JWT tokens. Only `UserMS` and `GatewayMS` require the JWT secret.

---

## 📝 Sample Requests and Responses

### Register Doctor Profile (called by UserMS Feign)

```bash
curl -X POST http://localhost:9000/profile/doctor/add \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt>" \
  -d '{
    "name": "Dr. Sneha Kulkarni",
    "email": "sneha.kulkarni@hospital.com",
    "dob": "1978-03-25",
    "phone": "+91-9876543100",
    "address": "Shivaji Nagar, Pune",
    "licenseNo": "MH-99001",
    "specialization": "Dermatology",
    "department": "Skin & Hair",
    "totalExp": 20
  }'
```

**Response:**
```json
4
```

### Get Doctor by ID

```bash
curl http://localhost:9000/profile/doctor/get/4 \
  -H "Authorization: Bearer <jwt>"
```

**Response:**
```json
{
  "id": 4,
  "name": "Dr. Sneha Kulkarni",
  "email": "sneha.kulkarni@hospital.com",
  "dob": "1978-03-25",
  "phone": "+91-9876543100",
  "address": "Shivaji Nagar, Pune",
  "licenseNo": "MH-99001",
  "specialization": "Dermatology",
  "department": "Skin & Hair",
  "totalExp": 20
}
```

### Get Doctor Dropdowns

```bash
curl http://localhost:9000/profile/doctor/dropdowns \
  -H "Authorization: Bearer <jwt>"
```

**Response:**
```json
[
  { "id": 1, "name": "Dr. Priya Mehta" },
  { "id": 2, "name": "Dr. Rajesh Sharma" },
  { "id": 4, "name": "Dr. Sneha Kulkarni" }
]
```

### Check Doctor Exists

```bash
curl http://localhost:9000/profile/doctor/exists/4 \
  -H "Authorization: Bearer <jwt>"
```

**Response:**
```json
true
```

### Register Patient Profile

```bash
curl -X POST http://localhost:9000/profile/patient/add \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt>" \
  -d '{
    "name": "Meera Joshi",
    "email": "meera.joshi@gmail.com",
    "dob": "2000-09-14",
    "phone": "+91-9900112233",
    "address": "Kothrud, Pune",
    "aadharNo": "9876-5432-1098",
    "bloodGroup": "A_POSITIVE",
    "allergies": "None",
    "chronicDisease": "None"
  }'
```

**Response:**
```json
6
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
  Part of the <a href="../README.md"><strong>PulseCare Hospital Management System</strong></a><br/>
  <sub>⭐ Star the repo if this helped you understand Spring Boot microservices architecture.</sub>
</p>
