<p align="center">
  <img src="https://img.shields.io/badge/Service-AppointmentMS-4A90D9?style=for-the-badge&labelColor=1a5276" alt="AppointmentMS"/>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Spring_Cloud-2023.0.3-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring Cloud"/>
  <img src="https://img.shields.io/badge/Feign-ProfileMS-blueviolet?style=for-the-badge&logo=apachekylin&logoColor=white" alt="Feign Client"/>
  <img src="https://img.shields.io/badge/Actuator-Enabled-success?style=for-the-badge&logo=statuspage&logoColor=white" alt="Actuator"/>
  <img src="https://img.shields.io/badge/Version-0.0.1--SNAPSHOT-1a5276?style=for-the-badge" alt="Version"/>
  <img src="https://img.shields.io/badge/License-MIT-lightgrey?style=for-the-badge" alt="MIT License"/>
</p>

<h1 align="center">🏥 AppointmentMS — Appointment, Records & Prescription Service</h1>

<p align="center">
  <strong>
    The clinical workflow backbone of the PulseCare Hospital Management System.<br/>
    Manages the full patient visit lifecycle — from scheduling appointments and verifying
    participant existence via Feign to recording clinical outcomes, issuing multi-medicine prescriptions,
    and powering rich analytics dashboards with JPQL-driven monthly visit trends and reason breakdowns.
  </strong>
</p>

<p align="center">
  <a href="#-overview">Overview</a> •
  <a href="#-key-features">Features</a> •
  <a href="#-architecture">Architecture</a> •
  <a href="#-domain-model">Domain Model</a> •
  <a href="#-api-reference">API Reference</a> •
  <a href="#-inter-service-communication">Inter-Service Communication</a> •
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
- [Exception Handling](#-exception-handling)
- [Security](#-security)
- [Inter-Service Communication](#-inter-service-communication)
- [Configuration](#-configuration)
- [Logging Strategy](#-logging-strategy)
- [Build and Run](#-build-and-run)
- [Environment Variables](#-environment-variables)
- [Sample Requests and Responses](#-sample-requests-and-responses)
- [Performance Considerations](#-performance-considerations)
- [Observability](#-observability)
- [Design Principles](#-design-principles)
- [Developer Notes](#-developer-notes)
- [Future Enhancements](#-future-enhancements)
- [Contributing](#-contributing)
- [License](#-license)
- [Author](#-author)

---

## 🎯 Overview

**AppointmentMS** is the clinical workflow domain service in the PulseCare Hospital Management System. It is the first-party authority for everything that happens during a patient's visit to a hospital — from booking an appointment to the clinical record and prescription issued at the end of the visit.

This service orchestrates three tightly coupled clinical domains:

1. **Appointment Lifecycle Management** — schedule, retrieve, and cancel appointments. Validate that both doctor and patient exist before persisting — using a live Feign call to `ProfileMS` — ensuring referential integrity across microservice boundaries.
2. **Clinical Record (ApRecord) Management** — create a structured post-appointment record capturing symptoms, diagnosis, tests ordered, referrals, and follow-up dates. Idempotent creation: one appointment → one record, enforced at the service layer. Optionally attach a prescription during record creation in a single atomic operation.
3. **Prescription & Medicine Management** — issue prescriptions with multi-medicine line items, each with dosage, frequency, duration, route, and type. Retrieve full prescription histories per patient enriched with doctor names fetched from `ProfileMS`.

Additionally, this service exposes a powerful **analytics layer** driven by JPQL aggregate queries:
- Monthly visit trend charts for patients, doctors, and system-wide admin dashboards
- Appointment reason frequency breakdowns for clinical insight

### Position in the HMS Ecosystem

```
                    ┌──────────────────────────────────────────────────────────────┐
                    │                     PulseCare HMS                            │
                    │                                                              │
  Frontend/        ──▶  API Gateway  ──▶  AppointmentMS (:8082)                   │
  Client Apps              (:9000)         (this service)                          │
                    │                          │                                    │
                    │                          │ Feign (X-Secret-Key)              │
                    │                          ▼                                    │
                    │                      ProfileMS (:8081)                       │
                    │                  [Doctor / Patient verification]             │
                    │                                                              │
                    │  PharmacyMS consumes AppointmentMS prescriptionId            │
                    │  by storing it as a bare Long reference — no reverse Feign   │
                    └──────────────────────────────────────────────────────────────┘
```

### Business Responsibilities

| Responsibility | Implementation |
|---|---|
| **Appointment scheduling** | Validates doctor + patient existence via `ProfileClient` (Feign), then persists |
| **Appointment cancellation** | Status guard — cannot cancel an already-cancelled appointment |
| **Appointment enrichment** | `getAppointmentDetailsWithName()` — live Feign fetch of doctor + patient names |
| **Today's appointments** | JPQL time-range query: `findByAppointmentTimeBetween(startOfDay, endOfDay)` |
| **Clinical record creation** | Idempotent — checks if record exists for appointment before saving |
| **Atomic record + prescription** | `createApRecord()` — saves record, then conditionally saves prescription in same `@Transactional` |
| **Partial record update** | `updateApRecord()` — null-safe field patching; prescription update deferred |
| **Prescription issuance** | Saves prescription header + all medicine line items in one transaction |
| **Patient medicine history** | All prescriptions → extract all prescription IDs → bulk fetch medicines via `findAllByPrescription_IdIn` |
| **Monthly visit analytics** | JPQL `MONTHNAME` + `YEAR` grouping, returns `List<MonthlyVisitDTO>` |
| **Reason frequency analytics** | JPQL `GROUP BY a.reason`, returns `List<ReasonCountDTO>` |
| **Bulk doctor name enrichment** | `getDoctorsByIds(List<Long>)` Feign call → `Map<Long,String>` for O(1) lookup per record |

---

## ✨ Key Features

| Feature | Implementation | Status |
|---|---|---|
| Cross-service doctor existence validation before scheduling | `profileClient.doctorExists(id)` — live Feign call | ✅ |
| Cross-service patient existence validation before scheduling | `profileClient.patientExists(id)` — live Feign call | ✅ |
| Default status `SCHEDULED` on appointment creation | Field default + `@PrePersist` double-guard | ✅ |
| Appointment enrichment with live doctor + patient names | `getAppointmentDetailsWithName()` — 2 Feign calls | ✅ |
| Batch doctor name enrichment (N records → 1 Feign call) | `getDoctorsByIds(List<Long>)` + in-memory `Map<Long,String>` lookup | ✅ |
| Today's appointments with full participant details | `findByAppointmentTimeBetween(startOfDay, endOfDay)` + per-appointment Feign enrichment | ✅ |
| All appointments by patient (with doctor names) | JPQL DTO projection + stream-mapped Feign enrichment | ✅ |
| All appointments by doctor (with patient details) | JPQL DTO projection + stream-mapped Feign enrichment | ✅ |
| Monthly visit trend for patient (current year) | JPQL `MONTHNAME` + `YEAR` grouping with month ordering | ✅ |
| Monthly visit trend for doctor (current year) | Same JPQL pattern, doctor-scoped | ✅ |
| System-wide monthly visit trend (admin dashboard) | Unscoped aggregation — all appointments current year | ✅ |
| Reason frequency analysis for patient | JPQL `GROUP BY a.reason`, scoped by `patientId` | ✅ |
| Reason frequency analysis for doctor | JPQL `GROUP BY a.reason`, scoped by `doctorId` | ✅ |
| System-wide reason frequency (admin dashboard) | Unscoped `GROUP BY a.reason` | ✅ |
| Idempotent clinical record creation | `existsByAppointment_Id()` guard before save | ✅ |
| Atomic record + prescription creation | `@Transactional` class-level on `ApRecordServiceImpl` | ✅ |
| Null-safe partial record updates | Per-field null checks — only non-null fields patched | ✅ |
| Symptoms and tests stored as comma-delimited strings | `StringListConverter.convertListToString()` on write | ✅ |
| Symptoms and tests returned as `List<String>` | `StringListConverter.convertStringToList()` on read | ✅ |
| Record existence check for a given appointment | `isRecordExists()` → `existsByAppointment_Id()` — Boolean | ✅ |
| Prescription with medicine line items in one request | `savePrescription()` — saves header, then `saveAllMedicines()` | ✅ |
| Prescription retrieval with inline medicines | `getPrescriptionByAppointmentId()` — appends `List<MedicineDTO>` | ✅ |
| All prescriptions for patient with doctor names | Bulk `findAllByPatientId()` → batch medicine fetch → batch doctor name enrichment | ✅ |
| All medicines prescribed across patient's history | Extracts all prescription IDs → single `findAllByPrescription_IdIn()` batch query | ✅ |
| Record history per patient with doctor names | Bulk `findByPatientId()` → `getDoctorsByIds()` → Map-based enrichment | ✅ |
| Internal gateway security — `X-Secret-Key` header | `SecurityConfig` — custom `requestMatchers` predicate | ✅ |
| `X-Secret-Key` propagation on Feign calls | `FeignClientInterceptor` — injects header on every outbound Feign request | ✅ |
| CORS whitelisted origins | Ports `3000`, `8080`, `8081` | ✅ |
| Eureka service registration | Registered as `Appointment` | ✅ |
| Config Server integration | `spring.config.import=configserver:http://localhost:8888` | ✅ |
| Spring Actuator | `spring-boot-starter-actuator` on classpath — health, info endpoints | ✅ |

---

## 🏗 Architecture

### Layered Architecture

AppointmentMS follows strict horizontal layering with two notable cross-cutting responsibilities: **Feign client enrichment** happening in the service layer, and **JPQL analytics projections** at the repository layer.

```mermaid
graph TB
    subgraph HTTP["HTTP Boundary (:8082)"]
        AC["AppointmentController<br/>/appointment/**"]
        ARC["ApRecordController<br/>/appointment/report/**"]
    end

    subgraph Security["Security Layer"]
        SC2["SecurityConfig<br/>X-Secret-Key Filter Chain"]
        CORS["CorsConfig<br/>Origins: 3000, 8080, 8081"]
    end

    subgraph Business["Business Layer"]
        AS["AppointmentService (I)"]
        ARS["ApRecordService (I)"]
        PS["PrescriptionService (I)"]
        MS["MedicineService (I)"]
        ASI["AppointmentServiceImpl"]
        ARSI["ApRecordServiceImpl<br/>@Transactional (class-level)"]
        PSI["PrescriptionServiceImpl<br/>@Transactional (class-level)"]
        MSI["MedicineServiceImpl<br/>@Transactional (class-level)"]
    end

    subgraph Feign["Inter-Service Layer"]
        PC["ProfileClient<br/>@FeignClient(name=ProfileMS)"]
        FCI["FeignClientInterceptor<br/>Injects X-Secret-Key"]
        APISERV["ApiService<br/>WebClient (legacy — unused in active flows)"]
    end

    subgraph Data["Data Layer"]
        AR["AppointmentRepository<br/>JPQL Analytics Queries"]
        ARR["ApRecordRepository"]
        PR["PrescriptionRepository"]
        MR["MedicineRepository<br/>Batch IN query"]
    end

    subgraph DB["Persistence"]
        DB1[("appointmentdb<br/>MySQL :3306")]
    end

    AC --> AS & PS
    ARC --> ARS & PS
    AS --> ASI --> AR & PC
    ARS --> ARSI --> ARR & PC & PS
    PS --> PSI --> PR & MS & PC
    MS --> MSI --> MR

    AR & ARR & PR & MR --> DB1

    FCI -.->|"header injection"| PC
    SC2 -.->|"filter chain"| AC & ARC
    ECA["ExceptionControllerAdvice<br/>(@RestControllerAdvice)"] -.->|"global"| AC & ARC

    style AC fill:#1a5276,stroke:#333,color:#fff
    style ARC fill:#1a5276,stroke:#333,color:#fff
    style ARSI fill:#e67e22,stroke:#333,color:#fff
    style PSI fill:#e67e22,stroke:#333,color:#fff
    style PC fill:#8e44ad,stroke:#333,color:#fff
    style AR fill:#117a65,stroke:#333,color:#fff
    style DB1 fill:#4479A1,stroke:#333,color:#fff
```

### Appointment Scheduling — Full Request Flow

```mermaid
sequenceDiagram
    participant Client
    participant AC as AppointmentController
    participant ASI as AppointmentServiceImpl
    participant PC as ProfileClient (Feign)
    participant ProfileMS as ProfileMS (:8081)
    participant AR as AppointmentRepository
    participant DB as appointmentdb

    Client->>AC: POST /appointment/schedule<br/>{patientId, doctorId, appointmentTime, reason}
    AC->>ASI: scheduleAppointment(appointmentDTO)

    ASI->>PC: doctorExists(doctorId) [X-Secret-Key injected by FeignClientInterceptor]
    PC->>ProfileMS: GET /profile/doctor/exists/{doctorId}
    ProfileMS-->>PC: true
    PC-->>ASI: true

    ASI->>PC: patientExists(patientId)
    PC->>ProfileMS: GET /profile/doctor/exists/{patientId}
    ProfileMS-->>PC: true
    PC-->>ASI: true

    ASI->>AR: save(appointmentDTO.toEntity())
    AR->>DB: INSERT INTO appointment (patient_id, doctor_id, appointment_time, status, reason)
    Note over DB: status defaults to SCHEDULED via @PrePersist
    DB-->>AR: generated ID
    AR-->>ASI: appointmentId
    ASI-->>AC: appointmentId (Long)
    AC-->>Client: 201 Created<br/>{"message": "Appointment scheduled successfully with ID: 7"}
```

### Clinical Record Creation with Prescription — Full Flow

```mermaid
sequenceDiagram
    participant Client
    participant ARC as ApRecordController
    participant ARSI as ApRecordServiceImpl
    participant ARR as ApRecordRepository
    participant PSI as PrescriptionServiceImpl
    participant PR as PrescriptionRepository
    participant MSI as MedicineServiceImpl
    participant MR as MedicineRepository

    Client->>ARC: POST /appointment/report/create<br/>{appointmentId, symptoms[], diagnosis, tests[], prescription: {medicines: [...]}}
    ARC->>ARSI: createApRecord(dto) @Transactional

    ARSI->>ARR: findByAppointment_Id(appointmentId)
    ARR-->>ARSI: Optional.empty() ✓

    ARSI->>ARSI: dto.setCreatedAt(now())
    ARSI->>ARR: save(dto.toEntity())
    Note over ARSI: symptoms → StringListConverter.convertListToString()<br/>tests → StringListConverter.convertListToString()
    ARR-->>ARSI: ApRecord.id

    alt prescription != null
        ARSI->>PSI: savePrescription(dto.getPrescription())
        PSI->>PSI: request.setPrescriptionDate(LocalDate.now())
        PSI->>PR: save(prescriptionDTO.toEntity())
        PR-->>PSI: prescriptionId
        loop forEach medicine in medicines
            PSI->>PSI: medicine.setPrescriptionId(prescriptionId)
        end
        PSI->>MSI: saveAllMedicines(medicines)
        MSI->>MR: saveAll(medicines.stream().map(toEntity()))
        MR-->>MSI: List<Medicine>
        MSI-->>PSI: List<MedicineDTO>
    end

    ARSI-->>ARC: recordId (Long)
    ARC-->>Client: 201 Created + recordId
```

### Batch Doctor Name Enrichment Pattern

```mermaid
sequenceDiagram
    participant ARC as ApRecordController
    participant ARSI as ApRecordServiceImpl
    participant ARR as ApRecordRepository
    participant PC as ProfileClient
    participant ProfileMS as ProfileMS

    ARC->>ARSI: getApRecordsByPatientId(patientId)
    ARSI->>ARR: findByPatientId(patientId)
    ARR-->>ARSI: List<ApRecord> (N records)
    ARSI->>ARSI: map each → toRecordDetails() (doctorName = null)

    ARSI->>ARSI: Extract distinct doctorIds from records
    Note over ARSI: e.g., [3, 7, 12] — deduplicated

    ARSI->>PC: getDoctorsByIds([3, 7, 12])
    PC->>ProfileMS: GET /profile/doctor/getDoctorsById?Ids=3,7,12
    ProfileMS-->>PC: List<DoctorName> [{id:3, name:"Dr. Patel"}, ...]
    PC-->>ARSI: List<DoctorName>

    ARSI->>ARSI: Build Map<Long,String> from List<DoctorName>
    Note over ARSI: O(1) lookup per record — avoids N Feign calls

    ARSI->>ARSI: forEach record → setDoctorName(doctorMap.get(record.doctorId))
    ARSI-->>ARC: List<RecordDetails> (all names populated)
```

---

## 📁 Project Structure

```
Appointment/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/hms/appointment/
        │       │
        │       ├── AppointmentApplication.java          # Entry point — @EnableFeignClients
        │       │                                        # Note: No @EnableScheduling (no scheduled tasks)
        │       │
        │       ├── clients/
        │       │   └── ProfileClient.java               # @FeignClient(name="ProfileMS")
        │       │                                        # 5 methods: doctorExists, patientExists,
        │       │                                        # getPatientById, getDoctorById, getDoctorsByIds
        │       │
        │       ├── config/
        │       │   ├── CorsConfig.java                  # WebMvcConfigurer — origins: 3000, 8080, 8081
        │       │   ├── FeignClientInterceptor.java      # Injects X-Secret-Key on every Feign request
        │       │   ├── SecurityConfig.java              # X-Secret-Key filter, BCryptEncoder, AuthMgr
        │       │   └── WebClientConfig.java             # WebClient.Builder bean — used by ApiService
        │       │                                        # (legacy — active flows use Feign)
        │       │
        │       ├── controller/
        │       │   ├── AppointmentController.java       # /appointment/**
        │       │   │                                    # schedule, get/{id}, cancel/{id},
        │       │   │                                    # get/details/{id}, getAllByPatient/{id},
        │       │   │                                    # getAllByDoctor/{id}, countByPatient/{id},
        │       │   │                                    # countByDoctor/{id}, visitsCount, today,
        │       │   │                                    # reasonsCountByPatient, reasonsCountByDoctor,
        │       │   │                                    # reasonsCount, getMedicinesByPatient
        │       │   └── ApRecordController.java          # /appointment/report/**
        │       │                                        # create, getByAppointmentId/{id},
        │       │                                        # getDetailsByAppointmentId/{id},
        │       │                                        # getById/{id}, update, getRecordsByPatientId/{id},
        │       │                                        # isRecordExists/{id}, getPresciptionsByPatientId/{id}
        │       │
        │       ├── dto/
        │       │   ├── AppointmentDTO.java              # In + Out — maps to/from Appointment entity
        │       │   ├── AppointmentDetails.java          # Enriched response — includes patientName,
        │       │   │                                    # patientEmail, patientPhone, doctorName
        │       │   ├── ApRecordDTO.java                 # In + Out — symptoms/tests as List<String>
        │       │   │                                    # Optionally embeds PrescriptionDTO
        │       │   ├── PrescriptionDTO.java             # In + Out — embeds List<MedicineDTO>
        │       │   ├── PrescriptionDetails.java         # Enriched prescription — includes doctorName
        │       │   ├── MedicineDTO.java                 # Prescription line item — dosage, frequency,
        │       │   │                                    # duration, route, type, instructions
        │       │   ├── RecordDetails.java               # Enriched record — includes doctorName
        │       │   ├── MonthlyVisitDTO.java             # Analytics: {month: String, count: Long}
        │       │   ├── ReasonCountDTO.java              # Analytics: {reason: String, count: Long}
        │       │   ├── DoctorDTO.java                   # Projection from ProfileMS — name, email, phone
        │       │   ├── DoctorName.java                  # Minimal projection — {id, name} for bulk lookup
        │       │   ├── PatientDTO.java                  # Projection from ProfileMS — name, email, phone
        │       │   └── ResponseDTO.java                 # Generic {message} success wrapper
        │       │
        │       ├── entity/
        │       │   ├── Appointment.java                 # Core entity — status default SCHEDULED
        │       │   │                                    # @PrePersist guards null status
        │       │   │                                    # Appointment(Long id) for FK-only references
        │       │   ├── ApRecord.java                    # Clinical record — symptoms/tests as CSV String
        │       │   │                                    # @OneToOne(LAZY) → Appointment
        │       │   │                                    # toDTO() + toRecordDetails() dual projection
        │       │   ├── Prescription.java                # Prescription header — @OneToOne(LAZY) → Appointment
        │       │   │                                    # Prescription(Long id) for FK-only references
        │       │   │                                    # toDTO() + toDetails() dual projection
        │       │   └── Medicine.java                    # Prescription line item
        │       │                                        # @ManyToOne(LAZY) → Prescription
        │       │                                        # medicineId references PharmacyMS catalog
        │       │
        │       ├── enums/
        │       │   ├── Status.java                      # SCHEDULED, CANCELLED, COMPLETED
        │       │   └── BloodGroup.java                  # A+ through O- with display values
        │       │                                        # (defined here; not mapped to any entity)
        │       │
        │       ├── exception/
        │       │   └── HmsException.java                # Checked exception — carries message key
        │       │
        │       ├── repository/
        │       │   ├── AppointmentRepository.java       # 8 JPQL queries — analytics projections
        │       │   │                                    # findAllByPatientId, findAllByDoctorId,
        │       │   │                                    # Monthly visit queries (2 scoped + 1 global),
        │       │   │                                    # Reason count queries (2 scoped + 1 global),
        │       │   │                                    # findByAppointmentTimeBetween
        │       │   ├── ApRecordRepository.java          # findByAppointment_Id, findByPatientId,
        │       │   │                                    # existsByAppointment_Id
        │       │   ├── PrescriptionRepository.java      # findByAppointment_Id, findAllByPatientId,
        │       │   │                                    # findAllPreIdsByPatient (JPQL ID-only projection)
        │       │   └── MedicineRepository.java          # findAllByPrescription_Id,
        │       │                                        # findAllByPrescription_IdIn (bulk IN query)
        │       │
        │       ├── service/
        │       │   ├── impl/
        │       │   │   ├── AppointmentServiceImpl.java  # @Service — no class-level @Transactional
        │       │   │   ├── ApRecordServiceImpl.java     # @Service @Transactional (class-level)
        │       │   │   ├── PrescriptionServiceImpl.java # @Service @Transactional (class-level)
        │       │   │   └── MedicineServiceImpl.java     # @Service @Transactional (class-level)
        │       │   ├── AppointmentService.java          # Interface
        │       │   ├── ApRecordService.java             # Interface
        │       │   ├── PrescriptionService.java         # Interface
        │       │   ├── MedicineService.java             # Interface
        │       │   └── ApiService.java                  # WebClient-based service (legacy)
        │       │                                        # Active flows use ProfileClient (Feign)
        │       │
        │       └── utility/
        │           ├── ErrorInfo.java                   # {errorMessage, errorCode, timestamp}
        │           ├── ExceptionControllerAdvice.java   # @RestControllerAdvice — 3 active handlers
        │           └── StringListConverter.java         # Static: List↔CSV string conversion
        │                                                # Used by ApRecord for symptoms + tests
        │
        └── resources/
            └── application.properties                   # Port 8082, appointmentdb, error keys
```

### Package Responsibility Summary

| Package | Responsibility |
|---|---|
| `controller` | HTTP boundary — 2 controllers handling 21 total endpoints. Zero business logic. |
| `service` | 4 domain services (+ legacy `ApiService`). Orchestrates Feign calls, JPQL analytics, and entity transformations. |
| `repository` | Spring Data JPA — 8 JPQL analytics queries in `AppointmentRepository` alone. |
| `entity` | 4 JPA entities — own dual projections (`toDTO()`, `toRecordDetails()`, `toDetails()`). Minimal ID-only constructors for FK use. |
| `dto` | 14 DTOs — clean separation of input payloads, output responses, enriched views, and analytics results. |
| `clients` | `ProfileClient` — the single Feign boundary to the external `ProfileMS`. |
| `enums` | `Status` (3 values) and `BloodGroup` (8 values). `BloodGroup` defined but not mapped to any current entity. |
| `exception` | `HmsException` — checked exception carrying an externalized message key. |
| `config` | Security, CORS, Feign interceptor, WebClient. |
| `utility` | Global exception handler, error model, and CSV ↔ `List<String>` serialization. |

---

## 🗂 Domain Model

AppointmentMS manages **four active JPA entities** across two coupled domains: the appointment lifecycle (`Appointment`, `ApRecord`) and clinical prescriptions (`Prescription`, `Medicine`).

### Entity Relationship Diagram

```mermaid
erDiagram
    APPOINTMENT {
        Long id PK "AUTO_INCREMENT"
        Long patientId "cross-service ref to ProfileMS"
        Long doctorId "cross-service ref to ProfileMS"
        LocalDateTime appointmentTime "nullable"
        Enum status "NOT NULL — default SCHEDULED via @PrePersist"
        String reason "nullable — patient-provided reason"
        String notes "nullable — doctor-added notes"
    }

    AP_RECORD {
        Long id PK "AUTO_INCREMENT"
        Long patientId "denormalized from appointment"
        Long doctorId "denormalized from appointment"
        Long appointment_id FK "NOT NULL — @OneToOne LAZY"
        String symptoms "CSV string — converted by StringListConverter"
        String diagnosis "nullable"
        String tests "CSV string — converted by StringListConverter"
        String notes "nullable — doctor general notes"
        String referral "nullable — referral to specialist"
        LocalDate followUpDate "nullable"
        LocalDateTime createdAt "set by service on create"
    }

    PRESCRIPTION {
        Long id PK "AUTO_INCREMENT"
        Long patientId "denormalized"
        Long doctorId "denormalized"
        Long appointment_id FK "NOT NULL — @OneToOne LAZY"
        LocalDate prescriptionDate "set by service to LocalDate.now()"
        String notes "nullable — prescription context notes"
    }

    MEDICINE {
        Long id PK "AUTO_INCREMENT"
        String name "medicine display name"
        Long medicineId "optional — cross-service ref to PharmacyMS catalog"
        String dosage "e.g., 500mg"
        String frequency "e.g., 1-0-1"
        Integer duration "in days"
        String route "Oral, Intravenous, etc."
        String type "Tablet, Syrup, Injection, etc."
        String instructions "special instructions"
        Long prescription_id FK "NOT NULL — @ManyToOne LAZY"
    }

    APPOINTMENT ||--|| AP_RECORD : "has one record"
    APPOINTMENT ||--o| PRESCRIPTION : "may have prescription"
    PRESCRIPTION ||--|{ MEDICINE : "contains line items"
```

### Cross-Service Reference Pattern

`Appointment.patientId` and `Appointment.doctorId` are bare `Long` references to records in `ProfileMS`. There is no foreign key constraint at the database level — referential integrity is enforced by a **live Feign call** at schedule-time (`doctorExists()` / `patientExists()`). This is the correct microservices pattern: validate at write time, store bare IDs, avoid distributed JOINs.

`Medicine.medicineId` is an **optional** cross-service reference to a `PharmacyMS` catalog entry. It is nullable — prescriptions can reference medicines by name alone without a catalog link.

### Enumerations

```mermaid
graph TB
    subgraph Status["Status (3 values)"]
        S1["SCHEDULED — default"] & S2["CANCELLED"] & S3["COMPLETED"]
    end

    subgraph BloodGroup["BloodGroup (8 values — defined, not yet entity-mapped)"]
        B1["A_POSITIVE (A+)"] & B2["A_NEGATIVE (A-)"]
        B3["B_POSITIVE (B+)"] & B4["B_NEGATIVE (B-)"]
        B5["AB_POSITIVE (AB+)"] & B6["AB_NEGATIVE (AB-)"]
        B7["O_POSITIVE (O+)"] & B8["O_NEGATIVE (O-)"]
    end

    style Status fill:#d4edda,stroke:#155724
    style BloodGroup fill:#d1ecf1,stroke:#0c5460
```

---

## 📡 API Reference

**Base URL (via API Gateway):** `http://localhost:9000`  
**Service Base Path:** `/appointment`

> All endpoints require `X-Secret-Key: SECRET` header, injected by the API Gateway.

### Appointment Endpoints

| Method | Endpoint | Description | Response |
|---|---|---|---|
| `POST` | `/appointment/schedule` | Schedule a new appointment | `ResponseDTO` (message + ID) |
| `GET` | `/appointment/get/{id}` | Get appointment by ID | `AppointmentDTO` |
| `POST` | `/appointment/cancel/{id}` | Cancel appointment | `ResponseDTO` |
| `GET` | `/appointment/get/details/{id}` | Get enriched appointment (patient + doctor names) | `AppointmentDetails` |
| `GET` | `/appointment/getAllByPatient/{patientId}` | All appointments for a patient (with doctor names) | `List<AppointmentDetails>` |
| `GET` | `/appointment/getAllByDoctor/{doctorId}` | All appointments for a doctor (with patient details) | `List<AppointmentDetails>` |
| `GET` | `/appointment/today` | Today's appointments (with full participant details) | `List<AppointmentDetails>` |
| `GET` | `/appointment/countByPatient/{patientId}` | Monthly visit counts for patient (current year) | `List<MonthlyVisitDTO>` |
| `GET` | `/appointment/countByDoctor/{doctorId}` | Monthly visit counts for doctor (current year) | `List<MonthlyVisitDTO>` |
| `GET` | `/appointment/visitsCount` | System-wide monthly visit counts (admin) | `List<MonthlyVisitDTO>` |
| `GET` | `/appointment/reasonsCountByPatient/{patientId}` | Appointment reason frequency for patient | `List<ReasonCountDTO>` |
| `GET` | `/appointment/reasonsCountByDoctor/{doctorId}` | Appointment reason frequency for doctor | `List<ReasonCountDTO>` |
| `GET` | `/appointment/reasonsCount` | System-wide reason frequency (admin) | `List<ReasonCountDTO>` |
| `GET` | `/appointment/getMedicinesByPatient/{patientId}` | All medicines prescribed across patient history | `List<MedicineDTO>` |

### Clinical Record & Prescription Endpoints

| Method | Endpoint | Description | Response |
|---|---|---|---|
| `POST` | `/appointment/report/create` | Create clinical record (optionally with prescription) | `Long` (recordId) |
| `GET` | `/appointment/report/getByAppointmentId/{appointmentId}` | Get record by appointment (no enrichment) | `ApRecordDTO` |
| `GET` | `/appointment/report/getDetailsByAppointmentId/{appointmentId}` | Get record with prescription details | `ApRecordDTO` (with prescription) |
| `GET` | `/appointment/report/getById/{recordId}` | Get record by record ID | `ApRecordDTO` |
| `PUT` | `/appointment/report/update` | Partial update of clinical record | `String` (confirmation) |
| `GET` | `/appointment/report/getRecordsByPatientId/{patientId}` | All records for a patient (with doctor names) | `List<RecordDetails>` |
| `GET` | `/appointment/report/isRecordExists/{appointmentId}` | Check if a record exists for an appointment | `Boolean` |
| `GET` | `/appointment/report/getPresciptionsByPatientId/{patientId}` | All prescriptions for patient (with medicines + doctor names) | `List<PrescriptionDetails>` |

---

<details>
<summary><b>📄 Detailed Endpoint Documentation</b></summary>

### `POST /appointment/schedule`

Schedules a new appointment. Before persisting, makes two synchronous Feign calls to `ProfileMS` to verify doctor and patient existence. If either fails the check, throws `HmsException` with the corresponding message key.

#### Request Body

```json
{
  "patientId": 101,
  "doctorId": 5,
  "appointmentTime": "2025-07-15T10:30:00",
  "reason": "Chest pain and breathlessness"
}
```

#### Response — `201 Created`

```json
{
  "message": "Appointment scheduled successfully with ID: 42"
}
```

#### Error — Doctor Not Found `500`

```json
{
  "errorMessage": "Doctor is Not Found",
  "errorCode": 500,
  "timestamp": "2025-06-14T09:15:00.123"
}
```

#### Status Codes

| Code | Reason |
|---|---|
| `201` | Appointment created with `status = SCHEDULED` |
| `500` | `DOCTOR_NOT_FOUND` — doctor does not exist in ProfileMS |
| `500` | `PATIENT_NOT_FOUND` — patient does not exist in ProfileMS |

---

### `POST /appointment/cancel/{id}`

Cancels an appointment. Guards against double-cancellation — throws `APPOINTMENT_ALREADY_CANCELLED` if status is already `CANCELLED`.

#### Response — `200 OK`

```json
{
  "message": "Appointment cancelled successfully with ID: 42"
}
```

#### Error — Already Cancelled `500`

```json
{
  "errorMessage": "Appointment is Already Cancelled",
  "errorCode": 500,
  "timestamp": "2025-06-14T10:00:00.000"
}
```

---

### `GET /appointment/get/details/{id}`

Returns the appointment enriched with live patient and doctor names from `ProfileMS` (2 Feign calls).

#### Response — `200 OK`

```json
{
  "id": 42,
  "patientId": 101,
  "patientName": "Rahul Sharma",
  "patientEmail": "rahul.sharma@email.com",
  "patientPhone": "9876543210",
  "doctorId": 5,
  "doctorName": "Dr. Ananya Patel",
  "appointmentTime": "2025-07-15T10:30:00",
  "status": "SCHEDULED",
  "reason": "Chest pain and breathlessness",
  "notes": null
}
```

---

### `GET /appointment/countByPatient/{patientId}`

Returns monthly visit counts for the current year. Used to drive patient dashboard analytics charts.

#### Response — `200 OK`

```json
[
  { "month": "January", "count": 1 },
  { "month": "March", "count": 2 },
  { "month": "June", "count": 1 }
]
```

> **Note:** Only months with visits are returned — months with zero visits are not included (this is JPQL `GROUP BY` behavior).

---

### `POST /appointment/report/create`

The most complex endpoint. Creates a clinical record and optionally a complete prescription (with all medicine line items) in a single `@Transactional` operation.

#### Request Body (with prescription)

```json
{
  "patientId": 101,
  "doctorId": 5,
  "appointmentId": 42,
  "symptoms": ["chest pain", "breathlessness", "mild fever"],
  "diagnosis": "Mild Angina — further evaluation required",
  "tests": ["ECG", "Blood CBC", "Lipid Panel"],
  "notes": "Patient advised complete bed rest for 48 hours",
  "referral": "Cardiology Department",
  "followUpDate": "2025-07-22",
  "prescription": {
    "patientId": 101,
    "doctorId": 5,
    "notes": "Take medicines after meals",
    "medicines": [
      {
        "name": "Aspirin",
        "medicineId": 10,
        "dosage": "75mg",
        "frequency": "1-0-0",
        "duration": 30,
        "route": "Oral",
        "type": "Tablet",
        "instructions": "Take with water after breakfast"
      },
      {
        "name": "Atorvastatin",
        "medicineId": 22,
        "dosage": "10mg",
        "frequency": "0-0-1",
        "duration": 30,
        "route": "Oral",
        "type": "Tablet",
        "instructions": "Take at bedtime"
      }
    ]
  }
}
```

#### Response — `201 Created`

```json
15
```

#### Error — Record Already Exists `500`

```json
{
  "errorMessage": "Appointment Record Already Exists",
  "errorCode": 500,
  "timestamp": "2025-06-14T11:30:00.000"
}
```

#### Status Codes

| Code | Reason |
|---|---|
| `201` | Record created; prescription created if provided |
| `500` | `APPOINTMENT_RECORD_ALREADY_EXISTS` — one record per appointment enforced |

---

### `GET /appointment/report/getDetailsByAppointmentId/{appointmentId}`

Returns the clinical record with the prescription (if any) and all medicine line items attached.

#### Response — `200 OK`

```json
{
  "id": 15,
  "patientId": 101,
  "doctorId": 5,
  "appointmentId": 42,
  "symptoms": ["chest pain", "breathlessness", "mild fever"],
  "diagnosis": "Mild Angina — further evaluation required",
  "tests": ["ECG", "Blood CBC", "Lipid Panel"],
  "notes": "Patient advised complete bed rest for 48 hours",
  "referral": "Cardiology Department",
  "followUpDate": "2025-07-22",
  "createdAt": "2025-06-14T11:30:00",
  "prescription": {
    "id": 8,
    "patientId": 101,
    "doctorId": 5,
    "appointmentId": 42,
    "prescriptionDate": "2025-06-14",
    "notes": "Take medicines after meals",
    "medicines": [
      {
        "id": 20,
        "name": "Aspirin",
        "medicineId": 10,
        "dosage": "75mg",
        "frequency": "1-0-0",
        "duration": 30,
        "route": "Oral",
        "type": "Tablet",
        "instructions": "Take with water after breakfast",
        "prescriptionId": 8
      }
    ]
  }
}
```

</details>

---

## 🧠 Business Logic

### Appointment Scheduling — Cross-Service Validation Guard

Before persisting any appointment, `AppointmentServiceImpl.scheduleAppointment()` makes **two sequential Feign calls** to `ProfileMS`:

```
scheduleAppointment(dto):
  1. doctorExists = profileClient.doctorExists(dto.doctorId)
     IF null OR false → throw DOCTOR_NOT_FOUND

  2. patientExists = profileClient.patientExists(dto.patientId)
     IF null OR false → throw PATIENT_NOT_FOUND

  3. appointmentRepository.save(dto.toEntity())
     → @PrePersist sets status = SCHEDULED if null
  4. return savedAppointment.getId()
```

This ensures that appointments can only be created for verified participants — referential integrity enforced at the application layer, not the database layer.

> **Note:** There is a subtle bug in `ProfileClient` — both `doctorExists()` and `patientExists()` map to the same endpoint `GET /profile/doctor/exists/{id}`. This means patient existence is checked against the doctor endpoint. This is documented in Developer Notes as a known issue.

### Batch Doctor Name Enrichment Pattern

When fetching multiple records (`getApRecordsByPatientId`, `getPrescriptionsByPatientId`), the service uses a **single batch Feign call** instead of N individual calls:

```
getApRecordsByPatientId(patientId):
  1. records = apRecordRepository.findByPatientId(patientId)   ← 1 DB query
  2. recordDetails = records.stream().map(toRecordDetails())    ← doctorName = null
  3. doctorIds = distinct doctorIds from recordDetails          ← deduplication
  4. doctors = profileClient.getDoctorsByIds(doctorIds)         ← 1 Feign call (not N)
  5. doctorMap = doctors.stream().collect(toMap(id, name))      ← O(1) lookup
  6. forEach record → record.setDoctorName(doctorMap.get(id))
```

This reduces N Feign calls to 1, regardless of how many distinct doctors appear in the result set. This is an important performance decision that shows awareness of the N+1 problem at the inter-service communication layer.

### Atomic Record + Prescription Creation

`ApRecordServiceImpl` is annotated `@Transactional` at the class level. This means `createApRecord()` atomically:
1. Checks idempotency (no existing record for appointment)
2. Saves the clinical record (symptoms/tests converted to CSV)
3. Conditionally saves prescription + all medicine line items

If the prescription save fails (e.g., database error), the clinical record save also rolls back. This is the correct design for a medical document — partial creation would leave data in an inconsistent state.

### CSV Serialization for Multi-Value Fields

`ApRecord.symptoms` and `ApRecord.tests` are stored as comma-delimited strings in a single `VARCHAR` column rather than a separate junction table. `StringListConverter` handles the bidirectional conversion:

| Direction | Method | Input | Output |
|---|---|---|---|
| Write | `convertListToString(List<String>)` | `["ECG", "Blood CBC"]` | `"ECG,Blood CBC"` |
| Read | `convertStringToList(String)` | `"ECG,Blood CBC"` | `["ECG", "Blood CBC"]` |

This trades queryability on individual values for simplicity — an acceptable trade-off since symptoms are always retrieved as a complete set for a record.

### JPQL Analytics Queries

The `AppointmentRepository` contains a sophisticated set of aggregate JPQL queries driving the analytics dashboard. All monthly visit queries use MySQL's native `MONTHNAME()` and `YEAR()` functions via JPQL's `FUNCTION()` call:

```jpql
SELECT new com.hms.appointment.dto.MonthlyVisitDTO(
    CAST(FUNCTION('MONTHNAME', a.appointmentTime) AS String),
    COUNT(a)
)
FROM Appointment a
WHERE a.patientId = :patientId
  AND FUNCTION('YEAR', a.appointmentTime) = FUNCTION('YEAR', CURRENT_DATE)
GROUP BY FUNCTION('MONTH', a.appointmentTime),
         CAST(FUNCTION('MONTHNAME', a.appointmentTime) AS String)
ORDER BY FUNCTION('MONTH', a.appointmentTime)
```

The double grouping (`MONTH` + `MONTHNAME`) is intentional: `GROUP BY MONTHNAME` alone would produce incorrect ordering (alphabetical), while `GROUP BY MONTH` alone loses the month name. Grouping by both gives correct ordering with correct names.

### Business Rules Summary

| Rule | Enforcement |
|---|---|
| Doctor must exist before scheduling | `profileClient.doctorExists()` Feign call — null or false throws exception |
| Patient must exist before scheduling | `profileClient.patientExists()` Feign call — null or false throws exception |
| Default status is `SCHEDULED` | Field initializer + `@PrePersist` double guard on entity |
| Cannot cancel an already-cancelled appointment | `appointment.status == CANCELLED` check before update |
| One clinical record per appointment | `existsByAppointment_Id()` check before create |
| Prescription date is always set server-side | `request.setPrescriptionDate(LocalDate.now())` — caller cannot set it |
| Record `createdAt` is always set server-side | `apRecordDTO.setCreatedAt(LocalDateTime.now())` — caller cannot set it |
| Null-safe partial update | Each field checked individually — null skips update |

---

## 🗄 Data Access Layer

### `AppointmentRepository`

The most feature-rich repository in the service. Contains 8 custom queries.

```java
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    // JPQL DTO projections
    @Query("SELECT new ...AppointmentDetails(...) FROM Appointment a WHERE a.patientId = :patientId")
    List<AppointmentDetails> findAllByPatientId(Long patientId);

    @Query("SELECT new ...AppointmentDetails(...) FROM Appointment a WHERE a.doctorId = :doctorId")
    List<AppointmentDetails> findAllByDoctorId(Long doctorId);

    // Analytics — monthly visit trend (patient-scoped, doctor-scoped, global)
    @Query("SELECT new ...MonthlyVisitDTO(MONTHNAME, COUNT) ... GROUP BY MONTH, MONTHNAME ORDER BY MONTH")
    List<MonthlyVisitDTO> countCurrentYearMonthlyVisitsByPatientId(Long patientId);
    List<MonthlyVisitDTO> countCurrentYearMonthlyVisitsByDoctorId(Long doctorId);
    List<MonthlyVisitDTO> countCurrentYearVisits();

    // Analytics — reason frequency (patient-scoped, doctor-scoped, global)
    @Query("SELECT new ...ReasonCountDTO(a.reason, COUNT(a)) ... GROUP BY a.reason")
    List<ReasonCountDTO> countReasonsByPatientId(Long patientId);
    List<ReasonCountDTO> countReasonsByDoctorId(Long doctorId);
    List<ReasonCountDTO> countReasons();

    // Today's appointments
    List<Appointment> findByAppointmentTimeBetween(LocalDateTime start, LocalDateTime end);
}
```

| Method | Strategy | Key Design |
|---|---|---|
| `findAllByPatientId` / `findAllByDoctorId` | JPQL DTO projection | Returns partially populated `AppointmentDetails` (name fields null — enriched in service) |
| `countCurrentYearMonthly*` | JPQL aggregate with native function | `FUNCTION('MONTHNAME', ...)` + double GROUP BY for correct month ordering |
| `countReasons*` | JPQL aggregate | `GROUP BY a.reason` — groups all distinct appointment reasons with counts |
| `findByAppointmentTimeBetween` | Method-name derivation | Generates `WHERE appointment_time BETWEEN ? AND ?` |

### `ApRecordRepository`

```java
public interface ApRecordRepository extends JpaRepository<ApRecord, Long> {
    Optional<ApRecord> findByAppointment_Id(Long appointmentId);   // path navigation on @OneToOne
    List<ApRecord> findByPatientId(Long patientId);
    Boolean existsByAppointment_Id(Long appointmentId);            // COUNT-based existence check
}
```

`findByAppointment_Id` uses Spring Data's **path navigation** syntax (`_`) to traverse the `@OneToOne` relationship from `ApRecord` to `Appointment`, querying on `Appointment.id`. This avoids loading the full `Appointment` entity — Spring Data generates the appropriate JOIN.

### `PrescriptionRepository`

```java
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    Optional<Prescription> findByAppointment_Id(Long appointmentId);
    List<Prescription> findAllByPatientId(Long patientId);

    @Query("SELECT p.id FROM Prescription p WHERE p.patientId = :patientId")
    List<Long> findAllPreIdsByPatient(Long patientId);  // scalar projection — IDs only
}
```

`findAllPreIdsByPatient` is a **scalar ID projection** — it only fetches `Long` IDs, not full `Prescription` entities. This is used by `getMedicinesByPatientId()` to collect all prescription IDs, then pass them to the next query. Fetching full entities would be wasteful when only IDs are needed.

### `MedicineRepository`

```java
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findAllByPrescription_Id(Long prescriptionId);
    List<Medicine> findAllByPrescription_IdIn(List<Long> prescriptionIds);  // IN clause
}
```

`findAllByPrescription_IdIn` generates a SQL `IN` clause — a single query fetching all medicines across multiple prescriptions. This is the key method enabling efficient patient medicine history retrieval without N+1 queries.

---

## 📦 DTO Layer

| DTO | Direction | Key Design Points |
|---|---|---|
| `AppointmentDTO` | In + Out | Plain contract — `status` is optional on input (defaults to `SCHEDULED`). `toEntity()` for writes. |
| `AppointmentDetails` | Outbound only | Enriched view — adds `patientName`, `patientEmail`, `patientPhone`, `doctorName`. Used for list endpoints and today's appointments. |
| `ApRecordDTO` | In + Out | `symptoms` and `tests` are `List<String>` — serialization to/from CSV is handled by `StringListConverter` in `toEntity()` and `toDTO()`. Optionally embeds `PrescriptionDTO`. |
| `PrescriptionDTO` | In + Out | Embeds `List<MedicineDTO>`. `appointmentId` used in `toEntity()` via `new Appointment(appointmentId)` for FK-only association. |
| `PrescriptionDetails` | Outbound only | Enriched prescription — adds `doctorName` from `ProfileMS` batch enrichment. |
| `MedicineDTO` | In + Out | Prescription line item. `medicineId` is an optional cross-service reference. `prescriptionId` set by service before save (caller omits it on input). |
| `RecordDetails` | Outbound only | Enriched record view — adds `doctorName`. Used only by `getApRecordsByPatientId()`. |
| `MonthlyVisitDTO` | Outbound only | Analytics projection: `{month: String, count: Long}`. Constructor called from JPQL `new` syntax. |
| `ReasonCountDTO` | Outbound only | Analytics projection: `{reason: String, count: Long}`. Constructor called from JPQL `new` syntax. |
| `DoctorDTO` | Outbound (from Feign) | Projection of ProfileMS doctor data — `name`, `email`, `phone`. Used in single-appointment enrichment. |
| `DoctorName` | Outbound (from Feign) | Minimal projection: `{id, name}`. Used in batch enrichment flows. |
| `PatientDTO` | Outbound (from Feign) | Projection of ProfileMS patient data — `name`, `email`, `phone`. |
| `ResponseDTO` | Outbound only | Generic `{message}` wrapper for operation confirmations. |

---

## 🚨 Exception Handling

### Strategy

The `ExceptionControllerAdvice` (`@RestControllerAdvice`) intercepts all exceptions across both controllers:

```
Exception hierarchy handled:
  1. HmsException       → @ExceptionHandler → 500 Internal Server Error
  2. MethodArgumentNotValidException → @ExceptionHandler → 400 Bad Request
  3. ConstraintViolationException    → @ExceptionHandler → 400 Bad Request
  4. Exception (catch-all)           → @ExceptionHandler → 500 Internal Server Error
```

### Error Message Externalization

`HmsException` carries a **message key**, not a human-readable string. The `ExceptionControllerAdvice` resolves the key to a message via `Environment.getProperty(key)`:

```
throw new HmsException("APPOINTMENT_NOT_FOUND");
         ↓
ExceptionControllerAdvice.HmsExceptionHandler(e)
         ↓
environment.getProperty("APPOINTMENT_NOT_FOUND")  → "Appointment is Not Found"
         ↓
ErrorInfo { errorMessage: "Appointment is Not Found", errorCode: 500, timestamp: ... }
```

This pattern decouples exception messages from business code and externalizes them to `application.properties`.

### Error Response Model

```json
{
  "errorMessage": "Appointment Record Already Exists",
  "errorCode": 500,
  "timestamp": "2025-06-14T11:30:00.000"
}
```

### Message Key Registry

| Key | Resolved Message |
|---|---|
| `APPOINTMENT_NOT_FOUND` | `Appointment is Not Found` |
| `APPOINTMENT_ALREADY_CANCELLED` | `Appointment is Already Cancelled` |
| `APPOINTMENT_RECORD_ALREADY_EXISTS` | `Appointment Record Already Exists` |
| `APPOINTMENT_RECORD_NOT_FOUND` | `Appointment Record Not Found` |
| `DOCTOR_NOT_FOUND` | `Doctor is Not Found` |
| `PATIENT_NOT_FOUND` | `Patient is Not Found` |
| `PRESCRIPTION_NOT_FOUND` | _(not in properties — will return `null`)_ |

> **Note:** `PRESCRIPTION_NOT_FOUND` is thrown in `PrescriptionServiceImpl` but is **not defined** in `application.properties`. The handler will resolve it to `null`, causing a null `errorMessage` in the response. See Developer Notes.

---

## 🛡 Security

Security is configured in `SecurityConfig` via Spring Security's `HttpSecurity` DSL.

### Authentication Strategy

AppointmentMS implements **internal gateway security** using a custom request matcher predicate — not JWT token parsing. This is intentional: JWT validation is handled upstream by the API Gateway. By the time a request reaches AppointmentMS, it has already been authenticated. The service verifies only that the request came through the trusted gateway by checking a shared secret header.

```java
http.csrf(csrf -> csrf.disable())
    .authorizeHttpRequests(auth ->
        auth.requestMatchers(
                request -> "SECRET".equals(request.getHeader("X-Secret-Key")))
            .permitAll()
            .anyRequest().denyAll());
```

- **Any request** without the `X-Secret-Key: SECRET` header is automatically denied (`denyAll()`).
- **Any request** with the correct header is permitted.
- CSRF is disabled — stateless REST API.

```mermaid
sequenceDiagram
    participant Client
    participant APIGateway as API Gateway (:9000)
    participant SC as SecurityConfig
    participant Controller

    Client->>APIGateway: HTTP Request + JWT Bearer Token
    APIGateway->>APIGateway: Validate JWT → extract user info
    APIGateway->>SC: Forward with X-Secret-Key: SECRET header
    SC->>SC: "SECRET".equals(request.getHeader("X-Secret-Key")) → true
    SC->>Controller: Proceed
    Controller-->>APIGateway: Response
    APIGateway-->>Client: Response

    Client->>SC: Direct request (no X-Secret-Key)
    SC-->>Client: 403 Forbidden (denyAll)
```

### Outbound Security Propagation

All outbound Feign calls carry the same `X-Secret-Key: SECRET` header, injected by `FeignClientInterceptor`:

```java
@Configuration
public class FeignClientInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.header("X-Secret-Key", "SECRET");
    }
}
```

This ensures that when AppointmentMS calls `ProfileMS`, it is treated as a trusted internal caller.

---

## 🔗 Inter-Service Communication

AppointmentMS is the **only microservice in the HMS ecosystem** that actively consumes another service. It calls `ProfileMS` for doctor and patient data.

### `ProfileClient` — Feign Interface

```java
@FeignClient(name = "ProfileMS")
public interface ProfileClient {
    @GetMapping("profile/doctor/exists/{id}")
    Boolean doctorExists(@PathVariable Long id);

    @GetMapping("profile/doctor/exists/{id}")    // ⚠ Bug: same endpoint as doctorExists
    Boolean patientExists(@PathVariable Long id);

    @GetMapping("profile/patient/get/{id}")
    PatientDTO getPatientById(@PathVariable Long id);

    @GetMapping("profile/doctor/get/{id}")
    DoctorDTO getDoctorById(@PathVariable Long id);

    @GetMapping("profile/doctor/getDoctorsById")
    List<DoctorName> getDoctorsByIds(@RequestParam List<Long> Ids);
}
```

| Method | Called By | Purpose |
|---|---|---|
| `doctorExists(id)` | `scheduleAppointment()` | Validates doctor before scheduling |
| `patientExists(id)` | `scheduleAppointment()` | Validates patient before scheduling (⚠ maps to doctor endpoint) |
| `getDoctorById(id)` | `getAppointmentDetailsWithName()`, `getTodaysAppointments()` | Single appointment enrichment |
| `getPatientById(id)` | `getAppointmentDetailsWithName()`, `getTodaysAppointments()`, `getAllAppointmentsByDoctorId()` | Single appointment enrichment |
| `getDoctorsByIds(List<Long>)` | `getApRecordsByPatientId()`, `getPrescriptionsByPatientId()` | Batch enrichment — 1 call for N records |

### Service Discovery

`ProfileClient` uses `name = "ProfileMS"` — Feign resolves this to the actual host/port via **Eureka Service Discovery**. No hardcoded URLs in Feign. The `ApiService` (WebClient-based) contains hardcoded `localhost:8081` URLs — this is a legacy component not used in active flows.

### `ApiService` (Legacy — WebClient)

`ApiService` was the original inter-service communication mechanism before Feign was adopted. It uses reactive `WebClient` with hardcoded `localhost:8081` URLs. It is still present in the codebase and injected into `AppointmentServiceImpl`, but none of its methods are called in the active code path. Feign (`ProfileClient`) is used for all live operations.

```mermaid
sequenceDiagram
    participant ARSI as ApRecordServiceImpl
    participant PC as ProfileClient (Feign)
    participant Eureka as Eureka Registry
    participant ProfileMS as ProfileMS

    ARSI->>PC: getDoctorsByIds([3, 7, 12])
    PC->>Eureka: Resolve "ProfileMS"
    Eureka-->>PC: http://host:8081
    PC->>ProfileMS: GET /profile/doctor/getDoctorsById?Ids=3,7,12<br/>Headers: X-Secret-Key: SECRET
    ProfileMS-->>PC: [{id:3, name:"Dr. Patel"}, {id:7, name:"Dr. Shah"}, {id:12, name:"Dr. Kumar"}]
    PC-->>ARSI: List<DoctorName>
```

---

## ⚙️ Configuration

### `application.properties`

| Property | Value | Description |
|---|---|---|
| `spring.application.name` | `Appointment` | Service identity in Eureka and Config Server |
| `spring.config.import` | `configserver:http://localhost:8888` | Fetches additional config from Config Server |
| `server.port` | `8082` | Service listening port |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/appointmentdb` | MySQL connection URL |
| `spring.datasource.username` | `${DB_USERNAME}` | DB user from environment variable |
| `spring.datasource.password` | `${DB_PASSWORD}` | DB password from environment variable |
| `spring.jpa.hibernate.ddl-auto` | `update` | Auto-updates schema on startup |
| `spring.jpa.show-sql` | `true` | Logs all SQL queries to console |
| `spring.jpa.properties.hibernate.format_sql` | `true` | Pretty-prints SQL in logs |

### Error Message Keys (Externalized)

| Key | Message |
|---|---|
| `APPOINTMENT_NOT_FOUND` | `Appointment is Not Found` |
| `APPOINTMENT_ALREADY_CANCELLED` | `Appointment is Already Cancelled` |
| `APPOINTMENT_RECORD_ALREADY_EXISTS` | `Appointment Record Already Exists` |
| `APPOINTMENT_RECORD_NOT_FOUND` | `Appointment Record Not Found` |
| `DOCTOR_NOT_FOUND` | `Doctor is Not Found` |
| `PATIENT_NOT_FOUND` | `Patient is Not Found` |

---

## 📝 Logging Strategy

- **SQL logging**: Hibernate SQL logging is enabled via `spring.jpa.show-sql=true` with `format_sql=true`. All generated queries are printed to the console in a readable multi-line format.
- **WebClient logging**: `WebClientConfig` attaches an `ExchangeFilterFunction` that prints `Request: METHOD URL` to stdout before every WebClient call (used by `ApiService`).
- **Application-level logging**: No `@Slf4j` loggers are present in service implementations. Exception messages are propagated to `ExceptionControllerAdvice` for structured error responses.

---

## 🧪 Testing

The project includes `spring-boot-starter-test` and `spring-security-test` on the test classpath. The test source directory exists but no test classes have been implemented beyond the auto-generated Spring Boot test stub.

**Execute tests:**
```bash
mvn clean test
```

---

## 🚀 Build and Run

### Prerequisites

| Requirement | Version |
|---|---|
| JDK | 21+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |
| Eureka Server | Running on `:8761` |
| Config Server | Running on `:8888` |
| ProfileMS | Running on `:8081` |

### Infrastructure Startup Order

```
1. Config Server  (:8888)  — must start first
2. Eureka Server  (:8761)  — service registry
3. ProfileMS      (:8081)  — required for Feign calls
4. AppointmentMS  (:8082)  — this service
```

### Commands

```bash
# Clean build
mvn clean install

# Run tests
mvn clean test

# Start service
mvn spring-boot:run

# Build fat JAR
mvn clean package -DskipTests
java -jar target/Appointment-0.0.1-SNAPSHOT.jar
```

---

## 🌿 Environment Variables

| Variable | Description | Required |
|---|---|---|
| `DB_USERNAME` | MySQL username for `appointmentdb` | Yes |
| `DB_PASSWORD` | MySQL password for `appointmentdb` | Yes |

> Database credentials are referenced in `application.properties` as `${DB_USERNAME}` and `${DB_PASSWORD}`. Additional configuration (port overrides, Eureka URL, etc.) is fetched from the Config Server.

---

## 💡 Sample Requests and Responses

<details>
<summary><b>Schedule an Appointment</b></summary>

```bash
curl -X POST http://localhost:9000/appointment/schedule \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt_token>" \
  -d '{
    "patientId": 101,
    "doctorId": 5,
    "appointmentTime": "2025-07-15T10:30:00",
    "reason": "Annual checkup"
  }'
```

```json
{
  "message": "Appointment scheduled successfully with ID: 42"
}
```
</details>

<details>
<summary><b>Get Monthly Visit Trend for Admin Dashboard</b></summary>

```bash
curl -X GET http://localhost:9000/appointment/visitsCount \
  -H "Authorization: Bearer <jwt_token>"
```

```json
[
  { "month": "January", "count": 48 },
  { "month": "February", "count": 61 },
  { "month": "March", "count": 55 },
  { "month": "April", "count": 72 },
  { "month": "May", "count": 68 },
  { "month": "June", "count": 43 }
]
```
</details>

<details>
<summary><b>Get Reason Frequency for Doctor Dashboard</b></summary>

```bash
curl -X GET http://localhost:9000/appointment/reasonsCountByDoctor/5 \
  -H "Authorization: Bearer <jwt_token>"
```

```json
[
  { "reason": "Follow-up", "count": 34 },
  { "reason": "Chest pain", "count": 12 },
  { "reason": "Fever", "count": 28 },
  { "reason": "Annual checkup", "count": 19 }
]
```
</details>

---

## 📈 Performance Considerations

- **Batch Feign call for doctor names**: `getDoctorsByIds(List<Long>)` reduces N Feign calls to 1 for enrichment of multi-record responses. This is the most significant performance decision in the service.
- **Scalar ID projection**: `findAllPreIdsByPatient()` fetches only `Long` IDs — not full `Prescription` entities — before passing them to the medicine batch query. Minimizes data transfer from the DB.
- **IN-clause batch query**: `findAllByPrescription_IdIn(List<Long>)` fetches all medicines across multiple prescriptions in a single SQL query.
- **Lazy fetching**: All `@ManyToOne` and `@OneToOne` associations use `FetchType.LAZY`. Entity traversal (e.g., `apRecord.getAppointment().getId()`) occurs within the transaction, avoiding `LazyInitializationException`.
- **JPQL DTO projections**: `findAllByPatientId` and `findAllByDoctorId` use JPQL `new` constructor expressions — they do not hydrate full `Appointment` entities. Only the selected fields are fetched.

---

## 📊 Observability

### Spring Actuator

`spring-boot-starter-actuator` is included as a dependency. The following default endpoints are available:

| Endpoint | URL | Description |
|---|---|---|
| Health | `GET /actuator/health` | Service health status |
| Info | `GET /actuator/info` | Application info |

> Additional actuator endpoints (metrics, loggers, env) can be exposed by configuring `management.endpoints.web.exposure.include` in properties.

### SQL Logging

With `spring.jpa.show-sql=true` and `format_sql=true`, all Hibernate-generated SQL is printed to stdout in a readable format — valuable for development-time query analysis.

---

## 📐 Design Principles

| Principle | Implementation |
|---|---|
| **Single Responsibility** | `AppointmentController` handles HTTP only. `AppointmentServiceImpl` handles scheduling logic only. `ProfileClient` handles cross-service comms only. |
| **Interface Segregation** | 4 separate service interfaces: `AppointmentService`, `ApRecordService`, `PrescriptionService`, `MedicineService`. Each covers one domain. |
| **Dependency Inversion** | Controllers depend on service interfaces, not implementations. `@RequiredArgsConstructor` + final fields enable constructor injection. |
| **DTO Pattern** | Entities are never exposed in API responses. `toDTO()`, `toRecordDetails()`, `toDetails()` convert entities to the correct view for each use case. |
| **Open/Closed** | New analytics queries can be added to `AppointmentRepository` without modifying existing business logic. |
| **Separation of Concerns** | HTTP (controllers), business rules (services), data access (repositories), cross-service comms (clients), and serialization (utility) are strictly separated. |
| **Transactional Integrity** | `ApRecordServiceImpl` and `PrescriptionServiceImpl` are `@Transactional` at the class level — all operations within participate in a transaction automatically. |
| **Externalized Configuration** | Error messages are in `application.properties`, not hardcoded in business logic. Resolved dynamically via `Environment.getProperty()`. |

---

## 🛠 Developer Notes

1. **`patientExists()` Feign bug**: `ProfileClient.patientExists()` maps to `GET /profile/doctor/exists/{id}` — the same endpoint as `doctorExists()`. This means patient existence checks are validated against the doctor endpoint. If a patient's ID does not match any doctor, the check fails. This must be corrected to `GET /profile/patient/exists/{id}`.

2. **`PRESCRIPTION_NOT_FOUND` message key missing**: `PrescriptionServiceImpl` throws `new HmsException("PRESCRIPTION_NOT_FOUND")`, but this key is not in `application.properties`. The `ExceptionControllerAdvice` will resolve it to `null`, resulting in `{"errorMessage": null, "errorCode": 500, ...}`. Add the key to fix this.

3. **`ApiService` is dead code**: `ApiService` (WebClient-based) is injected into `AppointmentServiceImpl` via constructor (`private final ApiService apiService`) but none of its methods are called. All active flows use `ProfileClient` (Feign). `ApiService` can be removed to reduce confusion.

4. **`BloodGroup` enum is orphaned**: `BloodGroup` is defined in the `enums` package but not mapped to any entity. It was likely planned for a patient profile entity that lives in `ProfileMS` instead.

5. **Prescription update not implemented**: `updateApRecord()` contains a large commented-out block for updating an existing prescription linked to a record. This is explicitly marked with `// Do it later`. Prescription updates are a gap in the current implementation.

6. **`@Validated` on controllers**: Both controllers are annotated with `@Validated`. This enables `@Positive` on `@PathVariable` parameters (as used in `ApRecordController`). Without `@Validated`, constraint annotations on path variables are silently ignored.

7. **`patientId` and `doctorId` are denormalized in `ApRecord`**: `ApRecord` stores `patientId` and `doctorId` directly even though they can be derived from the linked `Appointment`. This is intentional — it allows direct patient-based queries (`findByPatientId`) without a JOIN through `Appointment`.

---

## 🔮 Future Enhancements

| Enhancement | Rationale |
|---|---|
| **Resilience4j Circuit Breaker on ProfileClient** | Currently, if `ProfileMS` is down, appointment scheduling fails hard. A circuit breaker with fallback (e.g., skip existence check and log) would improve availability. |
| **Kafka Event Publishing** | Publish `AppointmentScheduled`, `AppointmentCancelled` events for downstream consumers (Notification service, Billing service) without tight coupling. |
| **Redis Caching for Analytics** | Monthly visit counts and reason frequencies are expensive JPQL aggregations. Caching with TTL=1h would reduce DB load on dashboard polling. |
| **Pagination for List Endpoints** | `getAllByPatient` and `getAllByDoctor` return full lists with no pagination. As data grows, these will become expensive. `Pageable` support should be added. |
| **Distributed Tracing (Micrometer + Zipkin)** | Trace request IDs across AppointmentMS → ProfileMS Feign calls to measure inter-service latency. |
| **Fix `patientExists()` Feign endpoint** | Map `patientExists()` to the correct `GET /profile/patient/exists/{id}` endpoint. |
| **Add `PRESCRIPTION_NOT_FOUND` to properties** | Define the message key to avoid null error messages. |
| **Implement Prescription Update** | Complete the commented-out prescription update logic in `updateApRecord()`. |
| **`BloodGroup` entity mapping** | Map `BloodGroup` to a patient or appointment field if patient blood group is relevant to appointment scheduling (e.g., blood transfusion appointments). |
| **Docker + Kubernetes** | Containerize the service and define K8s `Deployment`/`Service` manifests for cloud-native deployment. |

---

## 🤝 Contributing

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/your-feature-name`
3. Write clean, well-commented code following the existing layered architecture pattern.
4. Ensure all existing tests pass: `mvn clean test`
5. Commit with a meaningful message: `git commit -m 'feat: add appointment reschedule support'`
6. Push to your branch: `git push origin feature/your-feature-name`
7. Open a Pull Request against `main` with a description of your changes.

**Coding Standards:**
- Follow the existing pattern: Controller → Service Interface → Service Impl → Repository
- All inter-service calls must go through `ProfileClient` (Feign), not `ApiService` (WebClient)
- New business exceptions must have a corresponding entry in `application.properties`
- All `@OneToOne` and `@ManyToOne` associations must use `FetchType.LAZY`
- DTOs must always own `toEntity()` / `toDTO()` conversions — do not perform mapping in service layer

---

## 📄 License

This project is licensed under the MIT License.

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
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
```

---

## 👤 Author

<table>
  <tr>
    <td align="center">
      <strong>Shivam Korpade</strong><br/>
      <sub>B.Tech — Computer Science and Engineering (Data Science)</sub><br/><br/>
      <a href="https://github.com/shivamkorpade985">
        <img src="https://img.shields.io/badge/GitHub-shivamkorpade985-181717?style=for-the-badge&logo=github" alt="GitHub"/>
      </a>
      <br/>
      <a href="https://www.linkedin.com/in/shivam-korpade-49a06b2bb/">
        <img src="https://img.shields.io/badge/LinkedIn-shivamkorpade-0A66C2?style=for-the-badge&logo=linkedin" alt="LinkedIn"/>
      </a>
      <br/><br/>
      <code>Backend Developer</code> · <code>Java</code> · <code>Spring Boot</code> · <code>Microservices</code> · <code>REST APIs</code>
    </td>
  </tr>
</table>

---

<p align="center">
  <strong>⭐ If this project helped you, consider giving it a star! ⭐</strong><br/>
  <sub>Built with ❤️ and ☕ by Shivam Korpade</sub>
</p>
