<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Spring_Cloud-2023.0.3-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring Cloud"/>
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL"/>
  <img src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge" alt="License"/>
</p>
<p align="center">
  <img src="https://img.shields.io/badge/Architecture-Microservices-ff69b4?style=flat-square" alt="Microservices"/>
  <img src="https://img.shields.io/badge/Auth-JWT_+_Spring_Security-green?style=flat-square" alt="JWT"/>
  <img src="https://img.shields.io/badge/Gateway-Spring_Cloud_Gateway-orange?style=flat-square" alt="Gateway"/>
  <img src="https://img.shields.io/badge/Discovery-Netflix_Eureka-red?style=flat-square" alt="Eureka"/>
  <img src="https://img.shields.io/badge/IPC-OpenFeign-blueviolet?style=flat-square" alt="OpenFeign"/>
  <img src="https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square&logo=apachemaven" alt="Maven"/>
  <img src="https://img.shields.io/badge/Config-Spring_Cloud_Config-6DB33F?style=flat-square" alt="Config Server"/>
</p>

<h1 align="center">🏥 PulseCare — Hospital Management System</h1>

<p align="center">
  <strong>An enterprise-grade, microservices-based Hospital Management System engineered with Spring Boot 3, Spring Cloud, and production-level backend practices. Built to demonstrate how large-scale healthcare platforms are architected — from JWT-secured API Gateways to event-driven inter-service communication and database-per-service isolation.</strong>
</p>

<p align="center">
  <a href="#-architecture-overview">Architecture</a> •
  <a href="#-features">Features</a> •
  <a href="#-service-catalog">Services</a> •
  <a href="#-api-documentation">API Docs</a> •
  <a href="#-authentication--authorization">Security</a> •
  <a href="#-database-design">Database</a> •
  <a href="#-getting-started">Getting Started</a> •
  <a href="#-future-enhancements">Roadmap</a>
</p>

---

## 📋 Table of Contents

- [Architecture Overview](#-architecture-overview)
- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Service Catalog](#-service-catalog)
  - [Eureka Server](#1-eureka-server--service-discovery)
  - [Config Server](#2-config-server--centralized-configuration)
  - [API Gateway](#3-gatewayms--api-gateway)
  - [UserMS](#4-userms--authentication--authorization)
  - [ProfileMS](#5-profilems--doctor--patient-profiles)
  - [Appointment](#6-appointment--scheduling--analytics)
  - [PharmacyMS](#7-pharmacyms--pharmacy--inventory)
  - [Media](#8-media--file-management)
- [Authentication & Authorization](#-authentication--authorization)
- [API Documentation](#-api-documentation)
- [Database Design](#-database-design)
- [Inter-Service Communication](#-inter-service-communication)
- [Exception Handling](#-exception-handling)
- [Validation Strategy](#-validation-strategy)
- [Configuration Management](#-configuration-management)
- [Scalability & Fault Isolation](#-scalability--fault-isolation)
- [Getting Started](#-getting-started)
- [Environment Variables](#-environment-variables)
- [API Testing](#-api-testing)
- [Screenshots](#-screenshots)
- [Design Principles](#-design-principles)
- [Learning Outcomes](#-learning-outcomes)
- [Future Enhancements](#-future-enhancements)
- [Contributing](#-contributing)
- [License](#-license)
- [Author](#-author)

---

## 🏗 Architecture Overview

### Why Microservices?

Healthcare systems are inherently complex — they span patient management, appointment scheduling, pharmacy operations, billing, diagnostics, and more. A monolithic architecture would create a single point of failure, tight coupling between unrelated domains, and deployment bottlenecks that are unacceptable in a clinical environment.

This project adopts a **microservices architecture** for the following reasons:

| Concern | Monolith | Microservices (This Project) |
|---|---|---|
| **Deployment** | Full redeployment for any change | Independent service deployment |
| **Scaling** | Scale everything or nothing | Scale only the bottleneck (e.g., Appointment during peak hours) |
| **Fault Isolation** | One bug crashes everything | Pharmacy outage doesn't affect login |
| **Team Ownership** | Shared codebase conflicts | Each team owns a bounded context |
| **Technology Lock-in** | Single stack | Polyglot-ready (future services can use different stacks) |
| **Database Isolation** | Shared schema contention | Database-per-service guarantees data sovereignty |

### High-Level Architecture

```mermaid
graph TB
    subgraph Client Layer
        WEB["🌐 Web App<br/>(React / Next.js)"]
        MOB["📱 Mobile App"]
        PM["🔧 Postman"]
    end

    subgraph Infrastructure Layer
        CS["⚙️ Config Server<br/>:8888"]
        EUR["📡 Eureka Server<br/>:8761"]
    end

    subgraph Gateway Layer
        GW["🚪 API Gateway<br/>:9000<br/>JWT Validation · Routing · CORS"]
    end

    subgraph Business Services
        UMS["👤 UserMS<br/>:8080<br/>Auth · JWT · RBAC"]
        PMS["📋 ProfileMS<br/>:8081<br/>Doctor · Patient Profiles"]
        AMS["📅 Appointment<br/>:8082<br/>Scheduling · Analytics"]
        PHMS["💊 PharmacyMS<br/>:8083<br/>Medicines · Inventory · Sales"]
        MMS["📁 Media<br/>:8084<br/>File Upload · Storage"]
    end

    subgraph Data Layer
        DB1[("🗄 userdb")]
        DB2[("🗄 profiledb")]
        DB3[("🗄 appointmentdb")]
        DB4[("🗄 pharmacydb")]
        DB5[("🗄 mediadb")]
    end

    WEB & MOB & PM -->|HTTPS| GW
    GW -->|Route + X-Secret-Key| UMS & PMS & AMS & PHMS & MMS
    CS -.->|Config Push| UMS & PMS & AMS & PHMS & GW
    UMS & PMS & AMS & PHMS & MMS -.->|Register| EUR
    GW -.->|Discover| EUR
    CS -.->|Register| EUR

    UMS -->|OpenFeign| PMS
    AMS -->|OpenFeign| PMS

    UMS --> DB1
    PMS --> DB2
    AMS --> DB3
    PHMS --> DB4
    MMS --> DB5

    style GW fill:#FF6B35,stroke:#333,color:#fff
    style EUR fill:#4ECDC4,stroke:#333,color:#fff
    style CS fill:#45B7D1,stroke:#333,color:#fff
    style UMS fill:#6C5CE7,stroke:#333,color:#fff
    style PMS fill:#A8E6CF,stroke:#333,color:#000
    style AMS fill:#FFD93D,stroke:#333,color:#000
    style PHMS fill:#FF8B94,stroke:#333,color:#000
    style MMS fill:#B8E6CF,stroke:#333,color:#000
```

### Request Flow

Every client request follows this path:

```
Client → API Gateway (JWT validation) → Target Microservice → Database
                ↓
         Eureka (service discovery via load-balanced URIs)
                ↓
         Config Server (externalized configuration at startup)
```

The Gateway validates the JWT token, injects an `X-Secret-Key` header, and forwards the request to the appropriate downstream service. Each downstream service's `SecurityConfig` only permits requests containing this secret header — ensuring **zero direct access** to business services.

---

## ✨ Features

| Category | Feature | Status |
|---|---|---|
| 🔐 **Authentication** | User Registration with role assignment (Admin, Doctor, Patient) | ✅ Implemented |
| 🔐 **Authentication** | JWT-based stateless login with HS512 signing | ✅ Implemented |
| 🔐 **Authentication** | Gateway-level token validation and header injection | ✅ Implemented |
| 🔐 **Authentication** | BCrypt password encryption | ✅ Implemented |
| 👤 **User Management** | Role-Based Access Control (ADMIN, DOCTOR, PATIENT) | ✅ Implemented |
| 👤 **User Management** | Automatic profile creation on registration via Feign | ✅ Implemented |
| 📋 **Profile Management** | Doctor profiles (specialization, license, department, experience) | ✅ Implemented |
| 📋 **Profile Management** | Patient profiles (blood group, allergies, chronic diseases, Aadhar) | ✅ Implemented |
| 📋 **Profile Management** | Doctor dropdown API for appointment booking UI | ✅ Implemented |
| 📅 **Appointments** | Schedule, cancel, and retrieve appointments | ✅ Implemented |
| 📅 **Appointments** | Rich appointment details with doctor/patient names via Feign | ✅ Implemented |
| 📅 **Appointments** | Today's appointments listing | ✅ Implemented |
| 📊 **Dashboard Analytics** | Monthly visit counts by patient, doctor, or system-wide | ✅ Implemented |
| 📊 **Dashboard Analytics** | Appointment reason distribution analytics | ✅ Implemented |
| 💊 **Pharmacy** | Medicine catalog management (name, dosage, category, type, manufacturer) | ✅ Implemented |
| 💊 **Pharmacy** | Batch-level inventory tracking with expiry and stock status | ✅ Implemented |
| 💊 **Pharmacy** | Sales processing with line items and auto-totaling | ✅ Implemented |
| 💊 **Pharmacy** | Prescription-linked sales | ✅ Implemented |
| 📝 **Prescriptions** | Prescription management tied to appointments | ✅ Implemented |
| 📝 **Prescriptions** | Medicine details per prescription (dosage, frequency, route, instructions) | ✅ Implemented |
| 🏥 **Medical Records** | Appointment records with symptoms, diagnosis, tests, referrals, follow-ups | ✅ Implemented |
| 📁 **Media** | File upload with BLOB storage in database | ✅ Implemented |
| 📁 **Media** | File download with proper content-type headers | ✅ Implemented |
| 📁 **Media** | Storage enum for future S3/GCS/Azure migration | ✅ Implemented |
| 🚪 **API Gateway** | Centralized routing with Spring Cloud Gateway (Reactive) | ✅ Implemented |
| 🚪 **API Gateway** | Path-based routing with load balancing (`lb://`) | ✅ Implemented |
| 📡 **Service Discovery** | Netflix Eureka-based service registry | ✅ Implemented |
| ⚙️ **Config Management** | Spring Cloud Config Server backed by Git repository | ✅ Implemented |
| 🔄 **IPC** | OpenFeign for declarative inter-service communication | ✅ Implemented |
| ⚠️ **Error Handling** | Global `@RestControllerAdvice` with structured `ErrorInfo` responses | ✅ Implemented |
| ✅ **Validation** | Jakarta Bean Validation (`@NotBlank`, `@Email`, `@Pattern`) | ✅ Implemented |
| 📊 **Monitoring** | Spring Boot Actuator endpoints | ✅ Implemented |

---

## 🛠 Tech Stack

> Every technology listed below is **verified from the actual `pom.xml` files and source code** in this repository.

| Layer | Technology | Version | Purpose |
|---|---|---|---|
| **Language** | Java | 21 | LTS release with virtual threads, pattern matching, records |
| **Framework** | Spring Boot | 3.3.4 | Convention-over-configuration for rapid microservice development |
| **Cloud** | Spring Cloud | 2023.0.3 | Microservices infrastructure (Gateway, Eureka, Config, Feign) |
| **Security** | Spring Security | 6.x | Authentication, authorization, CSRF protection |
| **Auth Tokens** | JJWT (io.jsonwebtoken) | 0.11.5 | JWT generation, parsing, and HS512 signing |
| **Data Access** | Spring Data JPA | 3.x | Repository abstraction over JPA/Hibernate |
| **ORM** | Hibernate | 6.x | JPA implementation, DDL auto-generation |
| **Database** | MySQL | 8.x | Relational database (database-per-service) |
| **Gateway** | Spring Cloud Gateway | 4.x | Reactive API Gateway with custom filters |
| **Discovery** | Netflix Eureka | 4.x | Service registry and discovery |
| **Config** | Spring Cloud Config Server | 4.x | Git-backed centralized configuration |
| **IPC** | Spring Cloud OpenFeign | 4.x | Declarative REST client for inter-service calls |
| **Reactive** | Spring WebFlux / WebClient | 6.x | Non-blocking HTTP client (used in UserMS ApiService) |
| **Validation** | Jakarta Bean Validation | 3.x | Request payload validation with annotations |
| **Boilerplate** | Lombok | Latest | Compile-time code generation (@Data, @Builder, @RequiredArgsConstructor) |
| **Monitoring** | Spring Boot Actuator | 3.3.4 | Health checks, metrics, environment info |
| **Build** | Apache Maven | 3.9+ | Dependency management and build lifecycle |
| **Dev Tools** | Spring Boot DevTools | 3.3.4 | Live reload during development |
| **VCS** | Git + GitHub | — | Version control and remote repository |

---

## 📁 Project Structure

```
PulseCare-HMS/
│
├── config-server/                          # ⚙️ Spring Cloud Config Server
│   ├── src/main/java/com/hms/config_server/
│   │   └── ConfigServerApplication.java
│   └── src/main/resources/
│       └── application.yml                 # Git repo URI, Eureka registration
│
├── Eureka-Server/                          # 📡 Service Discovery Server
│   ├── src/main/java/com/hms/eureka_server/
│   │   └── EurekaServerApplication.java
│   └── src/main/resources/
│       └── application.properties          # Port 8761, standalone mode
│
├── GatewayMS/                              # 🚪 API Gateway (Reactive)
│   ├── src/main/java/com/hms/gateway/
│   │   ├── filter/
│   │   │   └── TokenFilter.java            # JWT validation gateway filter
│   │   └── GatewayMsApplication.java
│   └── src/main/resources/
│       └── application.properties          # Route definitions, CORS, JWT config
│
├── UserMS/                                 # 👤 Authentication & User Management
│   ├── src/main/java/com/hms/user/
│   │   ├── clients/
│   │   │   └── ProfileClient.java          # Feign → ProfileMS
│   │   ├── config/
│   │   │   ├── CorsConfig.java
│   │   │   ├── FeignClientInterceptor.java # Injects X-Secret-Key header
│   │   │   ├── SecurityConfig.java         # Spring Security filter chain
│   │   │   └── WebClientConfig.java
│   │   ├── controller/
│   │   │   └── UserController.java         # /user/register, /user/login
│   │   ├── dto/
│   │   │   ├── LoginDTO.java
│   │   │   ├── ResponseDTO.java
│   │   │   └── UserDTO.java                # Validated with @NotBlank, @Email, @Pattern
│   │   ├── entity/
│   │   │   └── User.java                   # JPA entity → userdb
│   │   ├── enums/
│   │   │   └── Roles.java                  # ADMIN, DOCTOR, PATIENT
│   │   ├── exception/
│   │   │   └── HmsException.java
│   │   ├── jwt/
│   │   │   ├── CustomUserDetails.java      # Extends UserDetails with role, id, name
│   │   │   ├── JwtUtil.java                # HS512 token generation
│   │   │   └── MyUserDetailsService.java   # Loads user from DB for authentication
│   │   ├── mappers/
│   │   ├── repository/
│   │   │   └── UserRepository.java         # CrudRepository with findByEmail
│   │   ├── service/
│   │   │   ├── ApiService.java             # WebClient-based fallback IPC
│   │   │   ├── UserService.java            # Interface
│   │   │   └── UserServiceImpl.java        # Registration, login, profile sync
│   │   └── utility/
│   │       ├── ErrorInfo.java              # Structured error response DTO
│   │       └── ExceptionControllerAdvice.java # Global @RestControllerAdvice
│   └── src/main/resources/
│       └── application.properties
│
├── ProfileMS/                              # 📋 Doctor & Patient Profile Management
│   ├── src/main/java/com/hms/profile/
│   │   ├── config/
│   │   │   ├── CorsConfig.java
│   │   │   └── SecurityConfig.java
│   │   ├── controller/
│   │   │   ├── DoctorController.java       # CRUD + existence check + dropdown
│   │   │   └── PatientController.java      # CRUD + existence check
│   │   ├── dto/
│   │   │   ├── DoctorDTO.java
│   │   │   ├── DoctorDropdown.java
│   │   │   ├── DoctorDropdownDTO.java
│   │   │   ├── PatientDTO.java
│   │   │   └── ResponseDTO.java
│   │   ├── entity/
│   │   │   ├── Doctor.java                 # License, specialization, department, experience
│   │   │   └── Patient.java                # Blood group, allergies, chronic diseases, Aadhar
│   │   ├── enums/
│   │   │   └── BloodGroup.java             # A+, A-, B+, B-, AB+, AB-, O+, O-
│   │   ├── exception/
│   │   │   └── HmsException.java
│   │   ├── repository/
│   │   │   ├── DoctorRepository.java
│   │   │   └── PatientRepository.java
│   │   ├── service/
│   │   │   ├── impl/
│   │   │   │   ├── DoctorImpl.java
│   │   │   │   └── PatientImpl.java
│   │   │   ├── DoctorService.java
│   │   │   └── PatientService.java
│   │   └── utility/
│   │       ├── ErrorInfo.java
│   │       └── ExceptionControllerAdvice.java
│   └── src/main/resources/
│       └── application.properties
│
├── Appointment/                            # 📅 Appointment Scheduling & Analytics
│   ├── src/main/java/com/hms/appointment/
│   │   ├── clients/
│   │   │   └── ProfileClient.java          # Feign → ProfileMS (doctor/patient lookup)
│   │   ├── config/
│   │   │   ├── FeignClientInterceptor.java
│   │   │   └── SecurityConfig.java
│   │   ├── controller/
│   │   │   └── AppointmentController.java  # 12 endpoints (scheduling + analytics)
│   │   ├── dto/
│   │   │   ├── AppointmentDTO.java
│   │   │   ├── AppointmentDetails.java     # Enriched with doctor/patient names
│   │   │   ├── MonthlyVisitDTO.java        # Dashboard chart data
│   │   │   ├── ReasonCountDTO.java         # Reason distribution analytics
│   │   │   ├── PrescriptionDTO.java
│   │   │   ├── PrescriptionDetails.java
│   │   │   ├── MedicineDTO.java
│   │   │   └── ...
│   │   ├── entity/
│   │   │   ├── Appointment.java            # Core scheduling entity
│   │   │   ├── ApRecord.java               # Medical record per appointment
│   │   │   ├── Prescription.java           # OneToOne with Appointment
│   │   │   └── Medicine.java               # ManyToOne with Prescription
│   │   ├── enums/
│   │   │   └── Status.java                 # SCHEDULED, CANCELLED, COMPLETED
│   │   ├── repository/
│   │   │   └── AppointmentRepository.java  # Complex JPQL analytics queries
│   │   ├── service/
│   │   │   ├── impl/
│   │   │   │   └── AppointmentServiceImpl.java
│   │   │   ├── AppointmentService.java
│   │   │   └── PrescriptionService.java
│   │   └── utility/
│   │       ├── ErrorInfo.java
│   │       ├── ExceptionControllerAdvice.java
│   │       └── StringListConverter.java
│   └── src/main/resources/
│       └── application.properties
│
├── PharmacyMS/                             # 💊 Pharmacy, Inventory & Sales
│   ├── src/main/java/com/hms/pharmacy/
│   │   ├── clients/                        # Feign clients (future use)
│   │   ├── config/
│   │   │   ├── CorsConfig.java
│   │   │   ├── FeignClientInterceptor.java
│   │   │   ├── SecurityConfig.java
│   │   │   └── WebClientConfig.java
│   │   ├── controller/
│   │   │   ├── MedicineController.java     # Medicine CRUD
│   │   │   ├── MedicineInventoryController.java # Batch inventory management
│   │   │   └── SaleController.java         # Sales processing
│   │   ├── dto/
│   │   │   ├── MedicineDTO.java
│   │   │   ├── MedicineInventoryDTO.java
│   │   │   ├── SaleDTO.java
│   │   │   ├── SaleItemDTO.java
│   │   │   ├── SaleRequest.java
│   │   │   └── ResponseDTO.java
│   │   ├── entity/
│   │   │   ├── Medicine.java               # Catalog entity
│   │   │   ├── MedicineInventory.java      # Batch tracking (ManyToOne → Medicine)
│   │   │   ├── Presciption.java            # Prescription reference
│   │   │   ├── PrescriptionItem.java
│   │   │   ├── Sale.java                   # Sales header
│   │   │   └── SaleItem.java              # Line items (ManyToOne → Sale, Medicine)
│   │   ├── enums/
│   │   │   ├── MedicineCategory.java       # ANTIBIOTIC, ANALGESIC, VITAMIN, etc.
│   │   │   ├── MedicineType.java           # TABLET, CAPSULE, SYRUP, INJECTION, etc.
│   │   │   ├── Status.java
│   │   │   └── StockStatus.java            # ACTIVE, EXPIRED, SOLD_OUT
│   │   ├── repository/
│   │   │   ├── MedicineRepository.java
│   │   │   ├── MedicineInventoryRepository.java
│   │   │   ├── SaleRepository.java
│   │   │   └── SaleItemRepository.java
│   │   ├── service/
│   │   │   ├── impl/
│   │   │   │   ├── MedicineServiceImpl.java
│   │   │   │   ├── MedicineInventoryServiceImpl.java
│   │   │   │   ├── SaleServiceImpl.java
│   │   │   │   └── SaleItemServiceImpl.java
│   │   │   └── ... (interfaces)
│   │   └── utility/
│   │       ├── ErrorInfo.java
│   │       ├── ExceptionControllerAdvice.java
│   │       └── StringListConverter.java
│   └── src/main/resources/
│       └── application.properties
│
├── media/                                  # 📁 File Upload & Storage
│   ├── src/main/java/com/hms/media/
│   │   ├── client/
│   │   ├── config/
│   │   ├── controller/
│   │   │   └── MediaController.java        # Upload + download by ID
│   │   ├── dto/
│   │   │   └── MediaFileDTO.java
│   │   ├── entity/
│   │   │   └── MediaFile.java              # BLOB storage with @Lob
│   │   ├── enums/
│   │   │   └── Storage.java                # DB, S3, GC, AC
│   │   ├── repository/
│   │   │   └── MediaFileRepository.java
│   │   ├── service/
│   │   │   ├── impl/
│   │   │   │   └── MediaServiceImpl.java
│   │   │   └── MediaService.java
│   │   └── utility/
│   │       ├── ErrorInfo.java
│   │       └── ExceptionControllerAdvice.java
│   └── src/main/resources/
│       └── application.properties
│
└── README.md
```

---

## 📦 Service Catalog

### 1. Eureka Server — Service Discovery

| Property | Value |
|---|---|
| **Port** | `8761` |
| **Spring Name** | `Eureka-Server` |
| **Role** | Service registry for all microservices |
| **Self-Registration** | Disabled (`register-with-eureka=false`) |
| **Registry Fetch** | Disabled (`fetch-registry=false`) |

The Eureka Server operates in **standalone mode**. All business services and the API Gateway register themselves as Eureka clients on startup. The Gateway uses `lb://ServiceName` URIs to perform **client-side load balancing** when routing requests.

---

### 2. Config Server — Centralized Configuration

| Property | Value |
|---|---|
| **Port** | `8888` |
| **Spring Name** | `config-server` |
| **Backend** | Git repository ([HMS-config-server](https://github.com/shivamkorpade985/HMS-config-server)) |
| **Branch** | `main` |
| **Clone Strategy** | `clone-on-start: true` |

All microservices declare `spring.config.import=configserver:http://localhost:8888` in their `application.properties`. At boot time, each service fetches its configuration (database URLs, JWT secrets, ports, error messages) from the Config Server, which pulls from the Git repository. This enables:

- **Environment-specific configs** without rebuilding JARs
- **Secret rotation** by updating the Git repo and restarting services
- **Audit trail** via Git commit history

---

### 3. GatewayMS — API Gateway

| Property | Value |
|---|---|
| **Port** | `9000` |
| **Spring Name** | `GatewayMS` |
| **Technology** | Spring Cloud Gateway (Reactive / Netty) |
| **Key Filter** | `TokenFilter` — custom `AbstractGatewayFilterFactory` |

**Routing Configuration:**

| Route ID | Target Service | Path Predicate | Filter |
|---|---|---|---|
| `UserMS` | `lb://UserMS` | `/user/**` | `TokenFilter` |
| `ProfileMS` | `lb://ProfileMS` | `/profile/**` | `TokenFilter` |
| `Appointment` | `lb://Appointment` | `/appointment/**` | `TokenFilter` |
| `PharmacyMS` | `lb://PharmacyMS` | `/pharmacy/**` | `TokenFilter` |
| `media` | `lb://media` | `/media/**` | `TokenFilter` |

**TokenFilter Logic:**

```
1. If path is /user/login or /user/register → skip JWT validation, inject X-Secret-Key
2. Otherwise → extract Bearer token from Authorization header
3. Parse and validate JWT using HS512 + shared secret
4. On success → inject X-Secret-Key header and forward
5. On failure → throw RuntimeException (401)
```

---

### 4. UserMS — Authentication & Authorization

| Property | Value |
|---|---|
| **Port** | `8080` (default) |
| **Spring Name** | `UserMS` |
| **Database** | `userdb` |
| **Security** | Spring Security + JWT + BCrypt |

**Responsibilities:**

| Responsibility | Implementation |
|---|---|
| User Registration | Validates input → checks duplicate email → assigns default role (PATIENT) → encrypts password → creates profile via Feign → persists user |
| Login | `AuthenticationManager.authenticate()` → `UserDetailsService.loadByUsername()` → JWT generation with claims (id, email, role, name) |
| Password Security | BCryptPasswordEncoder (Spring Security default with strength 10) |
| Cross-Service Profile Sync | On registration, calls `ProfileClient.addDoctorProfile()` or `ProfileClient.addPatientProfile()` via OpenFeign |
| JWT Generation | HS512 algorithm, 10-day expiry, claims include user id, email, role, and name |

**Entity: `User`**

| Column | Type | Constraints |
|---|---|---|
| `id` | `Long` | Primary Key, Auto-increment |
| `name` | `String` | NOT NULL |
| `email` | `String` | NOT NULL, UNIQUE |
| `password` | `String` | NOT NULL (BCrypt hashed) |
| `role` | `Enum(Roles)` | ADMIN, DOCTOR, PATIENT |
| `profileId` | `Long` | FK reference to ProfileMS entity |

---

### 5. ProfileMS — Doctor & Patient Profiles

| Property | Value |
|---|---|
| **Port** | `8081` |
| **Spring Name** | `ProfileMS` |
| **Database** | `profiledb` |

**Doctor Entity:**

| Column | Type | Constraints |
|---|---|---|
| `id` | `Long` | PK, Auto-increment |
| `name` | `String` | NOT NULL |
| `email` | `String` | NOT NULL, UNIQUE |
| `dob` | `LocalDate` | — |
| `phone` | `String` | — |
| `address` | `String` | — |
| `licenseNo` | `String` | UNIQUE |
| `specialization` | `String` | — |
| `department` | `String` | — |
| `totalExp` | `Integer` | Years of experience |

**Patient Entity:**

| Column | Type | Constraints |
|---|---|---|
| `id` | `Long` | PK, Auto-increment |
| `name` | `String` | NOT NULL |
| `email` | `String` | NOT NULL, UNIQUE |
| `dob` | `LocalDate` | — |
| `phone` | `String` | — |
| `address` | `String` | — |
| `aadharNo` | `String` | UNIQUE |
| `bloodGroup` | `Enum(BloodGroup)` | A+, A-, B+, B-, AB+, AB-, O+, O- |
| `allergies` | `String` | — |
| `chronicDisease` | `String` | — |

---

### 6. Appointment — Scheduling & Analytics

| Property | Value |
|---|---|
| **Port** | `8082` |
| **Spring Name** | `Appointment` |
| **Database** | `appointmentdb` |

This is the most feature-rich service with **12 REST endpoints**, including scheduling, cancellation, enriched detail retrieval (cross-service joins via Feign), and a full analytics suite for dashboard visualizations.

**Entity Relationships:**

| Entity | Relationship | Target |
|---|---|---|
| `Appointment` | — | Core entity (patientId, doctorId, status, reason) |
| `ApRecord` | `@OneToOne` → `Appointment` | Medical record (symptoms, diagnosis, tests, referral) |
| `Prescription` | `@OneToOne` → `Appointment` | Prescription (prescriptionDate, notes) |
| `Medicine` | `@ManyToOne` → `Prescription` | Medicines prescribed (name, dosage, frequency, route, type) |

**Analytics Queries (Custom JPQL):**

| Query | Purpose |
|---|---|
| `countCurrentYearMonthlyVisitsByPatientId` | Monthly visit chart data for a patient |
| `countCurrentYearMonthlyVisitsByDoctorId` | Monthly visit chart data for a doctor |
| `countCurrentYearVisits` | System-wide monthly visit counts (Admin dashboard) |
| `countReasonsByPatientId` | Reason distribution for a patient |
| `countReasonsByDoctorId` | Reason distribution for a doctor |
| `countReasons` | System-wide reason distribution |

---

### 7. PharmacyMS — Pharmacy & Inventory

| Property | Value |
|---|---|
| **Port** | `8083` |
| **Spring Name** | `PharmacyMS` |
| **Database** | `pharmacydb` |

**Entity Relationships:**

| Entity | Relationship | Description |
|---|---|---|
| `Medicine` | Root | Drug catalog (name, dosage, category, type, manufacturer, unitPrice, stock) |
| `MedicineInventory` | `@ManyToOne` → `Medicine` | Batch tracking (batchNo, quantity, expiryDate, stockStatus). Unique constraint on `(medicine_id, batch_no)` |
| `Sale` | Root | Sales header (prescriptionId, saleDate, totalAmount) |
| `SaleItem` | `@ManyToOne` → `Sale`, `@ManyToOne` → `Medicine` | Line items (quantity, unitPrice, batchNo) |

**Supported Medicine Categories:** `ANTIBIOTIC`, `ANALGESIC`, `ANTIHISTAMINE`, `ANTISEPTIC`, `VITAMIN`, `MINERAL`, `HERBAL`, `HOMEOPATHIC`, `ALLOPATHIC`, `OTHER`

**Supported Medicine Types:** `TABLET`, `CAPSULE`, `SYRUP`, `INJECTION`, `OINTMENT`, `CREAM`, `GEL`, `DROPS`, `INHALER`, `POWDER`, `SUSPENSION`, `LOTION`, `SPRAY`, `PATCH`, `OTHER`

**Stock Statuses:** `ACTIVE`, `EXPIRED`, `SOLD_OUT`

---

### 8. Media — File Management

| Property | Value |
|---|---|
| **Port** | `8084` |
| **Spring Name** | `media` |
| **Database** | `mediadb` |

**Entity: `MediaFile`**

| Column | Type | Description |
|---|---|---|
| `id` | `Long` | PK |
| `name` | `String` | Original filename |
| `type` | `String` | MIME type (e.g., `image/png`) |
| `size` | `Long` | File size in bytes |
| `data` | `byte[]` (`@Lob`) | Binary file content stored in DB |
| `storage` | `Enum(Storage)` | `DB`, `S3`, `GC`, `AC` — designed for future cloud migration |
| `createdAt` | `LocalDateTime` | Auto-generated via `@CreationTimestamp` |

---

## 🔐 Authentication & Authorization

### Authentication Flow

```mermaid
sequenceDiagram
    participant Client
    participant Gateway as API Gateway<br/>(:9000)
    participant UserMS as UserMS<br/>(:8080)
    participant ProfileMS as ProfileMS<br/>(:8081)
    participant DB as userdb

    Note over Client,DB: === REGISTRATION FLOW ===
    Client->>Gateway: POST /user/register<br/>{name, email, password, role}
    Gateway->>Gateway: Path = /user/register<br/>→ Skip JWT validation
    Gateway->>UserMS: Forward + X-Secret-Key header
    UserMS->>DB: Check email uniqueness
    DB-->>UserMS: No duplicate found
    UserMS->>UserMS: BCrypt.encode(password)
    UserMS->>ProfileMS: Feign: POST /profile/doctor/add<br/>or /profile/patient/add
    ProfileMS-->>UserMS: profileId
    UserMS->>DB: INSERT User (name, email, hash, role, profileId)
    UserMS-->>Gateway: 201 Created
    Gateway-->>Client: {"message": "Account Created"}

    Note over Client,DB: === LOGIN FLOW ===
    Client->>Gateway: POST /user/login<br/>{email, password}
    Gateway->>Gateway: Path = /user/login<br/>→ Skip JWT validation
    Gateway->>UserMS: Forward + X-Secret-Key header
    UserMS->>DB: Load user by email
    DB-->>UserMS: User entity (BCrypt hash)
    UserMS->>UserMS: AuthenticationManager.authenticate()<br/>→ BCrypt.matches(raw, hash)
    UserMS->>UserMS: JwtUtil.generateToken()<br/>Claims: {id, email, role, name}<br/>Algorithm: HS512<br/>Expiry: 10 days
    UserMS-->>Gateway: 200 OK + JWT string
    Gateway-->>Client: JWT Token

    Note over Client,DB: === AUTHENTICATED REQUEST ===
    Client->>Gateway: GET /appointment/today<br/>Authorization: Bearer {jwt}
    Gateway->>Gateway: TokenFilter.apply()<br/>1. Extract Bearer token<br/>2. Jwts.parser().setSigningKey(secret)<br/>3. parseClaimsJws(token)
    Gateway->>Gateway: Inject X-Secret-Key header
    Gateway->>UserMS: Forward to target service
```

### Security Architecture

| Layer | Mechanism | Implementation |
|---|---|---|
| **Password Storage** | BCrypt hashing | `BCryptPasswordEncoder` (strength 10, adaptive cost function) |
| **Token Format** | JWT (JSON Web Token) | Claims: `id`, `email`, `role`, `name`, `sub`, `iat`, `exp` |
| **Signing Algorithm** | HMAC-SHA512 | `SignatureAlgorithm.HS512` — 512-bit key for maximum security |
| **Token Validity** | 10 days (configurable) | `JWT_TOKEN_VALIDITY = 10 * 24 * 60 * 60L` seconds |
| **Gateway Filter** | Custom `TokenFilter` | Extends `AbstractGatewayFilterFactory`, validates before routing |
| **Service-Level Security** | `X-Secret-Key` header check | `SecurityConfig` permits only requests with matching secret header |
| **CORS** | Whitelisted origins | `http://localhost:3000`, `http://localhost:8080`, `http://localhost:8081` |
| **CSRF** | Disabled | Appropriate for stateless JWT-based REST APIs |

### Role-Based Access Control (RBAC)

```java
public enum Roles {
    ADMIN,      // Full system access, dashboard analytics
    DOCTOR,     // Manage appointments, prescriptions, medical records
    PATIENT     // Book appointments, view history, view prescriptions
}
```

Roles are embedded as JWT claims and can be used for endpoint-level authorization via `@PreAuthorize` annotations (enabled via `@EnableMethodSecurity` in `SecurityConfig`).

---

## 📡 API Documentation

### UserMS Endpoints

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `POST` | `/user/register` | Register a new user | ❌ No |
| `POST` | `/user/login` | Authenticate and receive JWT | ❌ No |
| `GET` | `/user/test` | Health check endpoint | ✅ Yes |

<details>
<summary><strong>📋 POST /user/register — Request & Response</strong></summary>

**Request:**
```json
{
  "name": "Dr. Rajesh Sharma",
  "email": "rajesh.sharma@hospital.com",
  "password": "Secure@123",
  "role": "DOCTOR"
}
```

**Validation Rules:**
| Field | Rule |
|---|---|
| `name` | `@NotBlank` — mandatory |
| `email` | `@NotBlank` + `@Email` — must be valid email format |
| `password` | `@Pattern` — 8-15 chars, 1 uppercase, 1 lowercase, 1 digit, 1 special char |
| `role` | Optional — defaults to `PATIENT` if not provided |

**Response (201 Created):**
```json
{
  "message": "Account Created"
}
```

**Error Response (500 — duplicate email):**
```json
{
  "errorMessage": "User Already Exists.",
  "errorCode": 500,
  "timestamp": "2025-01-15T10:30:00"
}
```
</details>

<details>
<summary><strong>📋 POST /user/login — Request & Response</strong></summary>

**Request:**
```json
{
  "email": "rajesh.sharma@hospital.com",
  "password": "Secure@123"
}
```

**Response (200 OK):**
```
eyJhbGciOiJIUzUxMiJ9.eyJpZCI6MSwiZW1haWwiOiJyYWplc2guc2hhcm1hQGhvc3BpdGFsLmNvbSIsInJvbGUiOiJET0NUT1IiLCJuYW1lIjoiRHIuIFJhamVzaCBTaGFybWEiLCJzdWIiOiJyYWplc2guc2hhcm1hQGhvc3BpdGFsLmNvbSIsImlhdCI6MTcwNTMxMjYwMCwiZXhwIjoxNzA2MTc2NjAwfQ.signature
```

**Decoded JWT Payload:**
```json
{
  "id": 1,
  "email": "rajesh.sharma@hospital.com",
  "role": "DOCTOR",
  "name": "Dr. Rajesh Sharma",
  "sub": "rajesh.sharma@hospital.com",
  "iat": 1705312600,
  "exp": 1706176600
}
```
</details>

---

### ProfileMS Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/profile/doctor/add` | Create doctor profile |
| `GET` | `/profile/doctor/get/{id}` | Get doctor by ID |
| `PUT` | `/profile/doctor/update` | Update doctor profile |
| `GET` | `/profile/doctor/exists/{id}` | Check if doctor exists |
| `GET` | `/profile/doctor/dropdowns` | Get all doctors for dropdown (id + name) |
| `GET` | `/profile/doctor/getDoctorsById?Ids=1,2,3` | Get multiple doctors by IDs |
| `POST` | `/profile/patient/add` | Create patient profile |
| `GET` | `/profile/patient/get/{id}` | Get patient by ID |
| `PUT` | `/profile/patient/update` | Update patient profile |
| `GET` | `/profile/patient/exists/{id}` | Check if patient exists |

<details>
<summary><strong>📋 POST /profile/doctor/add — Request & Response</strong></summary>

**Request:**
```json
{
  "name": "Dr. Rajesh Sharma",
  "email": "rajesh.sharma@hospital.com",
  "dob": "1985-03-15",
  "phone": "+91-9876543210",
  "address": "Mumbai, Maharashtra",
  "licenseNo": "MH-12345",
  "specialization": "Cardiology",
  "department": "Cardiology",
  "totalExp": 15
}
```

**Response (201 Created):**
```json
1
```
</details>

<details>
<summary><strong>📋 GET /profile/patient/get/{id} — Response</strong></summary>

```json
{
  "id": 1,
  "name": "Amit Patel",
  "email": "amit.patel@gmail.com",
  "dob": "1992-07-20",
  "phone": "+91-9876543211",
  "address": "Pune, Maharashtra",
  "aadharNo": "1234-5678-9012",
  "bloodGroup": "O_POSITIVE",
  "allergies": "Penicillin",
  "chronicDisease": "Diabetes Type 2"
}
```
</details>

---

### Appointment Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/appointment/schedule` | Schedule a new appointment |
| `GET` | `/appointment/get/{id}` | Get appointment by ID |
| `POST` | `/appointment/cancel/{id}` | Cancel an appointment |
| `GET` | `/appointment/get/details/{id}` | Get appointment with doctor/patient names |
| `GET` | `/appointment/getAllByPatient/{patientId}` | All appointments for a patient |
| `GET` | `/appointment/getAllByDoctor/{doctorId}` | All appointments for a doctor |
| `GET` | `/appointment/today` | Today's appointments (all) |
| `GET` | `/appointment/countByPatient/{patientId}` | Monthly visit counts for patient |
| `GET` | `/appointment/countByDoctor/{doctorId}` | Monthly visit counts for doctor |
| `GET` | `/appointment/visitsCount` | System-wide monthly visit counts |
| `GET` | `/appointment/reasonsCountByPatient/{patientId}` | Reason distribution for patient |
| `GET` | `/appointment/reasonsCountByDoctor/{doctorId}` | Reason distribution for doctor |
| `GET` | `/appointment/reasonsCount` | System-wide reason distribution |
| `GET` | `/appointment/getMedicinesByPatient/{patientId}` | Medicines prescribed to patient |

<details>
<summary><strong>📋 POST /appointment/schedule — Request & Response</strong></summary>

**Request:**
```json
{
  "patientId": 1,
  "doctorId": 1,
  "appointmentTime": "2025-01-20T10:30:00",
  "reason": "Routine Checkup"
}
```

**Response (201 Created):**
```json
{
  "message": "Appointment scheduled successfully with ID: 1"
}
```
</details>

<details>
<summary><strong>📋 GET /appointment/get/details/{id} — Response (Enriched via Feign)</strong></summary>

```json
{
  "id": 1,
  "patientId": 1,
  "patientName": "Amit Patel",
  "patientEmail": "amit.patel@gmail.com",
  "patientPhone": "+91-9876543211",
  "doctorId": 1,
  "doctorName": "Dr. Rajesh Sharma",
  "appointmentTime": "2025-01-20T10:30:00",
  "status": "SCHEDULED",
  "reason": "Routine Checkup",
  "notes": null
}
```
</details>

<details>
<summary><strong>📋 GET /appointment/visitsCount — Dashboard Analytics Response</strong></summary>

```json
[
  { "month": "January", "count": 45 },
  { "month": "February", "count": 62 },
  { "month": "March", "count": 38 },
  { "month": "April", "count": 71 }
]
```
</details>

---

### PharmacyMS Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/pharmacy/medicines/add` | Add medicine to catalog |
| `GET` | `/pharmacy/medicines/get/{id}` | Get medicine by ID |
| `PUT` | `/pharmacy/medicines/update` | Update medicine details |
| `GET` | `/pharmacy/medicines/getAll` | List all medicines |
| `POST` | `/pharmacy/inventory/add` | Add inventory batch |
| `GET` | `/pharmacy/inventory/get/{id}` | Get inventory by ID |
| `PUT` | `/pharmacy/inventory/update` | Update inventory batch |
| `GET` | `/pharmacy/inventory/getAll` | List all inventory |
| `POST` | `/pharmacy/sales/create` | Create a sale |
| `PUT` | `/pharmacy/sales/update` | Update a sale |
| `GET` | `/pharmacy/sales/get/{id}` | Get sale by ID |
| `GET` | `/pharmacy/sales/getByPresciptionId/{id}` | Get sale by prescription ID |
| `GET` | `/pharmacy/sales/getSaleItems/{saleId}` | Get line items for a sale |

<details>
<summary><strong>📋 POST /pharmacy/medicines/add — Request</strong></summary>

```json
{
  "name": "Amoxicillin",
  "dosage": "500mg",
  "category": "ANTIBIOTIC",
  "type": "CAPSULE",
  "manufacturer": "Cipla Ltd",
  "unitPrice": 12,
  "stock": 500
}
```
</details>

<details>
<summary><strong>📋 POST /pharmacy/inventory/add — Request</strong></summary>

```json
{
  "medicineId": 1,
  "batchNo": "BATCH-2025-001",
  "quantity": 200,
  "expiryDate": "2026-06-30",
  "addedDate": "2025-01-15",
  "initialQuantity": 200,
  "status": "ACTIVE"
}
```
</details>

---

### Media Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/media/upload` | Upload file (multipart) |
| `GET` | `/media/{id}` | Download file by ID |

---

## 🗄 Database Design

### Database-Per-Service Pattern

Each microservice owns its database schema exclusively. No service directly queries another service's database — all cross-domain data access happens through **OpenFeign REST calls**.

| Service | Database | Engine | DDL Strategy |
|---|---|---|---|
| UserMS | `userdb` | MySQL | `hibernate.ddl-auto=update` |
| ProfileMS | `profiledb` | MySQL | `hibernate.ddl-auto=update` |
| Appointment | `appointmentdb` | MySQL | `hibernate.ddl-auto=update` |
| PharmacyMS | `pharmacydb` | MySQL | `hibernate.ddl-auto=update` |
| Media | `mediadb` | MySQL | `hibernate.ddl-auto=update` |

### ER Diagram — UserMS + ProfileMS

```mermaid
erDiagram
    USER {
        Long id PK
        String name
        String email UK
        String password
        Enum role "ADMIN | DOCTOR | PATIENT"
        Long profileId FK
    }

    DOCTOR {
        Long id PK
        String name
        String email UK
        LocalDate dob
        String phone
        String address
        String licenseNo UK
        String specialization
        String department
        Integer totalExp
    }

    PATIENT {
        Long id PK
        String name
        String email UK
        LocalDate dob
        String phone
        String address
        String aadharNo UK
        Enum bloodGroup "A+ | A- | B+ | B- | AB+ | AB- | O+ | O-"
        String allergies
        String chronicDisease
    }

    USER ||--o| DOCTOR : "profileId (role=DOCTOR)"
    USER ||--o| PATIENT : "profileId (role=PATIENT)"
```

### ER Diagram — Appointment Service

```mermaid
erDiagram
    APPOINTMENT {
        Long id PK
        Long patientId FK
        Long doctorId FK
        LocalDateTime appointmentTime
        Enum status "SCHEDULED | CANCELLED | COMPLETED"
        String reason
        String notes
    }

    AP_RECORD {
        Long id PK
        Long patientId
        Long doctorId
        Long appointment_id FK
        String symptoms
        String diagnosis
        String tests
        String notes
        String referral
        LocalDate followUpDate
        LocalDateTime createdAt
    }

    PRESCRIPTION {
        Long id PK
        Long patientId
        Long doctorId
        Long appointment_id FK
        LocalDate prescriptionDate
        String notes
    }

    MEDICINE_RX {
        Long id PK
        String name
        Long medicineId
        String dosage
        String frequency
        Integer duration
        String route
        String type
        String instructions
        Long prescription_id FK
    }

    APPOINTMENT ||--o| AP_RECORD : "has record"
    APPOINTMENT ||--o| PRESCRIPTION : "has prescription"
    PRESCRIPTION ||--|{ MEDICINE_RX : "contains medicines"
```

### ER Diagram — PharmacyMS

```mermaid
erDiagram
    MEDICINE {
        Long id PK
        String name
        String dosage
        Enum category "ANTIBIOTIC | ANALGESIC | ..."
        Enum type "TABLET | CAPSULE | SYRUP | ..."
        String manufacturer
        Integer unitPrice
        Integer stock
        LocalDateTime createdAt
    }

    MEDICINE_INVENTORY {
        Long id PK
        Long medicine_id FK
        String batchNo
        Integer quantity
        LocalDate expiryDate
        LocalDate addedDate
        Integer initialQuantity
        Enum status "ACTIVE | EXPIRED | SOLD_OUT"
    }

    SALE {
        Long id PK
        Long prescriptionId
        LocalDateTime saleDate
        LocalDateTime updatedDate
        Double totalAmount
    }

    SALE_ITEM {
        Long id PK
        Long sale_id FK
        Long medicine_id FK
        String batchNo
        Integer quantity
        Double unitPrice
    }

    MEDICINE ||--|{ MEDICINE_INVENTORY : "has batches"
    SALE ||--|{ SALE_ITEM : "contains items"
    MEDICINE ||--|{ SALE_ITEM : "sold as"
```

### ER Diagram — Media Service

```mermaid
erDiagram
    MEDIA_FILE {
        Long id PK
        String name
        String type
        Long size
        blob data "BLOB storage"
        Enum storage "DB | S3 | GC | AC"
        LocalDateTime createdAt
    }
```

---

## 🔄 Inter-Service Communication

### Communication Pattern

This system uses **synchronous REST-based IPC** via **Spring Cloud OpenFeign** — a declarative HTTP client that integrates with Eureka for service discovery and load balancing.

### Feign Client Architecture

```mermaid
sequenceDiagram
    participant UserMS
    participant Eureka as Eureka Server
    participant ProfileMS

    Note over UserMS,ProfileMS: Registration Flow — UserMS → ProfileMS via Feign
    UserMS->>UserMS: registerUser(UserDTO)<br/>Role = DOCTOR

    UserMS->>Eureka: Resolve "ProfileMS"
    Eureka-->>UserMS: http://192.168.1.10:8081

    UserMS->>ProfileMS: POST /profile/doctor/add<br/>Header: X-Secret-Key = SECRET<br/>Body: UserDTO
    ProfileMS->>ProfileMS: Save Doctor entity
    ProfileMS-->>UserMS: 201 Created → profileId (Long)

    UserMS->>UserMS: user.setProfileId(profileId)<br/>Save to userdb
```

### Feign Client Declarations

**UserMS → ProfileMS:**

```java
@FeignClient(name = "ProfileMS", configuration = FeignClientInterceptor.class)
public interface ProfileClient {
    @PostMapping("/profile/doctor/add")
    Long addDoctorProfile(@RequestBody UserDTO userDTO);

    @PostMapping("/profile/patient/add")
    Long addPatientProfile(@RequestBody UserDTO userDTO);
}
```

**Appointment → ProfileMS:**

```java
@FeignClient(name = "ProfileMS")
public interface ProfileClient {
    @GetMapping("profile/doctor/exists/{id}")
    Boolean doctorExists(@PathVariable Long id);

    @GetMapping("profile/patient/get/{id}")
    PatientDTO getPatientById(@PathVariable Long id);

    @GetMapping("profile/doctor/get/{id}")
    DoctorDTO getDoctorById(@PathVariable Long id);

    @GetMapping("profile/doctor/getDoctorsById")
    List<DoctorName> getDoctorsByIds(@RequestParam List<Long> Ids);
}
```

### Feign Interceptor (X-Secret-Key Propagation)

Every Feign call automatically includes the `X-Secret-Key` header via a custom `RequestInterceptor`:

```java
@Configuration
public class FeignClientInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        requestTemplate.header("X-Secret-Key", "SECRET");
    }
}
```

This ensures downstream services accept Feign-originated requests even though they block all unauthenticated external traffic.

### Communication Matrix

```mermaid
graph LR
    UMS["UserMS"] -->|"Feign: addDoctorProfile()<br/>addPatientProfile()"| PMS["ProfileMS"]
    AMS["Appointment"] -->|"Feign: doctorExists()<br/>patientExists()<br/>getDoctorById()<br/>getPatientById()"| PMS
    
    style UMS fill:#6C5CE7,stroke:#333,color:#fff
    style PMS fill:#A8E6CF,stroke:#333,color:#000
    style AMS fill:#FFD93D,stroke:#333,color:#000
```

---

## ⚠️ Exception Handling

Every microservice implements a **layered exception handling strategy** using Spring's `@RestControllerAdvice`:

### Exception Hierarchy

```
Exception
├── HmsException (custom business exception)
├── MethodArgumentNotValidException (DTO @Valid failures)
├── ConstraintViolationException (@PathVariable/@RequestParam failures)
└── Exception (catch-all for unexpected errors)
```

### Structured Error Response

```java
public class ErrorInfo {
    private String errorMessage;
    private Integer errorCode;
    private LocalDateTime timestamp;
}
```

### Handler Implementation

| Exception Type | HTTP Status | Trigger |
|---|---|---|
| `HmsException` | 500 | Business rule violations (e.g., `USER_ALREADY_EXISTS`, `APPOINTMENT_NOT_FOUND`) |
| `MethodArgumentNotValidException` | 400 | `@Valid @RequestBody` validation failures |
| `ConstraintViolationException` | 400 | `@PathVariable` / `@RequestParam` validation failures |
| `Exception` (catch-all) | 500 | Unexpected runtime errors |

**Key Design Decision:** Error message keys (e.g., `USER_NOT_FOUND`) are resolved via `environment.getProperty(e.getMessage())` — this means error messages are externalized in `application.properties` and can be localized or changed without code modification.

---

## ✅ Validation Strategy

### Jakarta Bean Validation Annotations Used

| Annotation | Location | Purpose |
|---|---|---|
| `@NotBlank` | `UserDTO.name`, `UserDTO.email`, `UserDTO.password` | Ensures non-null, non-empty after trimming |
| `@Email` | `UserDTO.email` | RFC-compliant email format validation |
| `@Pattern` | `UserDTO.password` | Regex: 8-15 chars, 1 uppercase, 1 lowercase, 1 digit, 1 special char |
| `@Valid` | Controller method parameters | Triggers validation chain on request body |
| `@Validated` | Controller class-level | Enables validation on `@PathVariable` and `@RequestParam` |

### Password Policy

```
^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,15}$
```

| Requirement | Description |
|---|---|
| Length | 8–15 characters |
| Uppercase | At least one uppercase letter |
| Lowercase | At least one lowercase letter |
| Digit | At least one number |
| Special char | At least one of `@$!%*?&` |

---

## ⚙️ Configuration Management

### Architecture

```mermaid
graph LR
    GIT["GitHub Repo<br/>HMS-config-server"] -->|clone-on-start| CS["Config Server<br/>:8888"]
    CS -->|HTTP| UMS["UserMS"]
    CS -->|HTTP| PMS["ProfileMS"]
    CS -->|HTTP| AMS["Appointment"]
    CS -->|HTTP| PHMS["PharmacyMS"]
    CS -->|HTTP| GW["GatewayMS"]

    style GIT fill:#333,stroke:#fff,color:#fff
    style CS fill:#45B7D1,stroke:#333,color:#fff
```

Each service declares the config import in `application.properties`:

```properties
spring.config.import=configserver:http://localhost:8888
```

At boot, each service fetches `{application-name}.properties` from the Config Server's Git backend. This enables:

- **Shared secrets** (`jwt.secret`) distributed from a single source
- **Database URLs** externalized per environment
- **Error messages** maintained centrally
- **Zero-downtime config changes** (with `@RefreshScope` + `/actuator/refresh`)

---

## 📈 Scalability & Fault Isolation

### Independent Deployment

Each service is a standalone Spring Boot application with its own `pom.xml`, database, and deployment lifecycle. Updating the Pharmacy module requires zero downtime for Appointments.

### Fault Isolation

| Scenario | Impact in Monolith | Impact in This Architecture |
|---|---|---|
| PharmacyMS crashes | Entire system down | Only pharmacy features unavailable |
| appointmentdb runs out of connections | All operations blocked | Only appointment booking affected |
| UserMS has a memory leak | Everything degrades | Only login affected; existing JWT tokens still work |

### Horizontal Scaling

```mermaid
graph LR
    GW["API Gateway"] -->|lb://Appointment| A1["Appointment :8082 (Instance 1)"]
    GW -->|lb://Appointment| A2["Appointment :8092 (Instance 2)"]
    GW -->|lb://Appointment| A3["Appointment :8102 (Instance 3)"]
    
    A1 & A2 & A3 -.->|Register| EUR["Eureka"]
    
    style GW fill:#FF6B35,stroke:#333,color:#fff
    style EUR fill:#4ECDC4,stroke:#333,color:#fff
```

Because the Gateway uses `lb://` URIs, Eureka automatically distributes traffic across multiple instances of any service. To scale Appointments during peak hours, simply launch additional instances — Eureka handles registration and the Gateway handles load balancing.

---

## 🚀 Getting Started

### Prerequisites

| Tool | Version | Purpose |
|---|---|---|
| Java JDK | 21+ | Runtime |
| Maven | 3.9+ | Build |
| MySQL | 8.0+ | Database |
| Git | Latest | Version control |

### Step 1 — Clone the Repository

```bash
git clone https://github.com/shivamkorpade985/PulseCare-Microservices-Based-Hospital-Management-System.git
cd PulseCare-Microservices-Based-Hospital-Management-System
```

### Step 2 — Create MySQL Databases

```sql
CREATE DATABASE userdb;
CREATE DATABASE profiledb;
CREATE DATABASE appointmentdb;
CREATE DATABASE pharmacydb;
CREATE DATABASE mediadb;
```

### Step 3 — Set Environment Variables

```bash
# Linux / macOS
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=your_512_bit_secret_key
export GIT_TOKEN=your_github_personal_access_token

# Windows (PowerShell)
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="your_512_bit_secret_key"
$env:GIT_TOKEN="your_github_personal_access_token"
```

### Step 4 — Start Infrastructure Services (Order Matters)

```bash
# 1. Start Eureka Server (must be first — all services register here)
cd Eureka-Server
mvn spring-boot:run
# Wait for http://localhost:8761 to show the Eureka dashboard

# 2. Start Config Server (must be before business services)
cd ../config-server
mvn spring-boot:run
# Wait for http://localhost:8888/actuator/health to return UP

# 3. Start API Gateway
cd ../GatewayMS
mvn spring-boot:run
# Gateway starts on port 9000
```

### Step 5 — Start Business Services (Any Order)

```bash
# Terminal 1 — UserMS
cd UserMS
mvn spring-boot:run

# Terminal 2 — ProfileMS
cd ProfileMS
mvn spring-boot:run

# Terminal 3 — Appointment
cd Appointment
mvn spring-boot:run

# Terminal 4 — PharmacyMS
cd PharmacyMS
mvn spring-boot:run

# Terminal 5 — Media
cd media
mvn spring-boot:run
```

### Step 6 — Verify Service Registration

Open **http://localhost:8761** in your browser. You should see all services registered:

| Application | Status | Port |
|---|---|---|
| `CONFIG-SERVER` | UP | 8888 |
| `GATEWAYMS` | UP | 9000 |
| `USERMS` | UP | 8080 |
| `PROFILEMS` | UP | 8081 |
| `APPOINTMENT` | UP | 8082 |
| `PHARMACYMS` | UP | 8083 |
| `MEDIA` | UP | 8084 |

---

## 🔧 Environment Variables

### Required Variables

| Variable | Used By | Description |
|---|---|---|
| `DB_USERNAME` | UserMS, ProfileMS, Appointment, PharmacyMS, Media | MySQL username |
| `DB_PASSWORD` | UserMS, ProfileMS, Appointment, PharmacyMS, Media | MySQL password |
| `JWT_SECRET` | UserMS, GatewayMS (via Config Server) | HS512 signing key (must be ≥64 chars) |
| `GIT_TOKEN` | Config Server | GitHub PAT for private config repo access |

### Port Allocation

| Service | Port | Configurable Via |
|---|---|---|
| Eureka Server | `8761` | `application.properties` |
| Config Server | `8888` | `application.yml` |
| API Gateway | `9000` | Config Server |
| UserMS | `8080` | Config Server |
| ProfileMS | `8081` | `application.properties` |
| Appointment | `8082` | `application.properties` |
| PharmacyMS | `8083` | Config Server |
| Media | `8084` | `application.properties` |

---

## 🧪 API Testing

### Using Postman

1. **Import the collection** — create requests for each endpoint listed in the [API Documentation](#-api-documentation) section.
2. **Register a user** — `POST http://localhost:9000/user/register`
3. **Login** — `POST http://localhost:9000/user/login` → copy the JWT from the response body.
4. **Set Authorization** — for all subsequent requests, add the header:
   ```
   Authorization: Bearer <your_jwt_token>
   ```
5. **Test endpoints** — all requests go through the Gateway on port `9000`.

### Using cURL

```bash
# Register
curl -X POST http://localhost:9000/user/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Dr. Test","email":"test@hospital.com","password":"Test@123","role":"DOCTOR"}'

# Login
curl -X POST http://localhost:9000/user/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@hospital.com","password":"Test@123"}'

# Schedule Appointment (with JWT)
curl -X POST http://localhost:9000/appointment/schedule \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt_token>" \
  -d '{"patientId":1,"doctorId":1,"appointmentTime":"2025-01-20T10:30:00","reason":"Checkup"}'
```

### Spring Boot Actuator

Each service exposes health and info endpoints:

```bash
curl http://localhost:8080/actuator/health
# {"status":"UP"}
```

---

## 📸 Screenshots

> **Note:** Screenshots can be added after deploying the services locally.

| Screenshot | Description |
|---|---|
| `screenshots/eureka-dashboard.png` | Eureka Server dashboard showing all registered services |
| `screenshots/postman-register.png` | Postman — User registration request and response |
| `screenshots/postman-login.png` | Postman — Login and JWT response |
| `screenshots/postman-appointment.png` | Postman — Schedule appointment and enriched details |
| `screenshots/gateway-routing.png` | API Gateway routing configuration |

---

## 🧱 Design Principles

### SOLID Principles

| Principle | Implementation |
|---|---|
| **Single Responsibility** | Each service owns one bounded context. Each class has one reason to change (e.g., `UserController` only handles HTTP, `UserServiceImpl` handles business logic, `UserRepository` handles persistence). |
| **Open/Closed** | New services can be added without modifying existing ones. The `Storage` enum in MediaMS supports future cloud providers (S3, GCS, Azure) without changing the entity. |
| **Liskov Substitution** | Service interfaces (`UserService`, `DoctorService`) allow implementation swaps. `CrudRepository` can be replaced with `JpaRepository` seamlessly. |
| **Interface Segregation** | `UserService` exposes only user operations. `AppointmentService` doesn't know about pharmacy concerns. Feign clients declare only the methods they need. |
| **Dependency Inversion** | Controllers depend on service interfaces, not implementations. `@RequiredArgsConstructor` enables constructor injection — the gold standard for Spring DI. |

### Architectural Patterns

| Pattern | Where Applied |
|---|---|
| **Database-Per-Service** | Each microservice owns its MySQL database (userdb, profiledb, appointmentdb, pharmacydb, mediadb) |
| **API Gateway** | `GatewayMS` — single entry point with authentication, routing, and CORS |
| **Service Discovery** | Netflix Eureka — runtime resolution of service instances |
| **Externalized Configuration** | Spring Cloud Config Server — Git-backed, environment-specific configs |
| **DTO Pattern** | Every entity has a corresponding DTO; `@JsonProperty(access = WRITE_ONLY)` prevents password leakage |
| **Layered Architecture** | Controller → Service (Interface) → Service (Impl) → Repository → Entity |
| **Global Exception Handling** | `@RestControllerAdvice` with structured `ErrorInfo` responses across all services |
| **Builder Pattern** | Lombok `@Builder` on entities and DTOs for fluent construction |
| **Interceptor Pattern** | `FeignClientInterceptor` injects `X-Secret-Key` header on all inter-service calls |
| **Factory Pattern** | `TokenFilter` extends `AbstractGatewayFilterFactory` for Gateway filter creation |

---

## 🎓 Learning Outcomes

By studying and working with this project, a developer will gain hands-on experience with:

| Area | What You'll Learn |
|---|---|
| **Microservices Architecture** | How to decompose a monolith into bounded contexts, manage inter-service communication, and handle distributed data |
| **Spring Security + JWT** | Complete authentication pipeline — from BCrypt password hashing to JWT generation with custom claims to Gateway-level token validation |
| **Spring Cloud Ecosystem** | Production setup of Eureka (discovery), Config Server (centralized config), Gateway (routing + filtering), and OpenFeign (declarative IPC) |
| **Database-Per-Service** | How to maintain data isolation while enabling cross-service data access through API calls instead of shared databases |
| **API Gateway Pattern** | Implementing a reactive Gateway with custom `GatewayFilterFactory` for authentication, routing, and header injection |
| **OpenFeign** | Declarative REST clients with custom interceptors, Eureka integration, and load balancing |
| **JPA/Hibernate** | Entity relationships (`@OneToOne`, `@ManyToOne`), custom JPQL queries, database constraints, and Hibernate auto-DDL |
| **Validation** | Jakarta Bean Validation with custom password patterns, `@ControllerAdvice` for centralized error handling |
| **Clean Code Practices** | Interface-based service layers, constructor injection, DTO pattern, Lombok boilerplate reduction |
| **Analytics & Reporting** | Complex JPQL aggregate queries for dashboard visualizations (monthly visits, reason distributions) |

---

## 🔮 Future Enhancements

| Enhancement | Category | Description |
|---|---|---|
| 🐳 **Docker & Docker Compose** | DevOps | Containerize all services with a single `docker-compose.yml` for one-command startup |
| ☸️ **Kubernetes** | DevOps | Deploy to K8s with Helm charts, HPA for auto-scaling, ConfigMaps for externalized config |
| 🔄 **CI/CD with GitHub Actions** | DevOps | Automated build, test, Docker image push, and deployment pipelines |
| 📨 **Apache Kafka** | Messaging | Event-driven communication for appointment notifications, audit logs, and analytics pipelines |
| 🐰 **RabbitMQ** | Messaging | Asynchronous task queues for email notifications and report generation |
| 🔴 **Redis** | Caching | Cache doctor profiles, medicine catalogs, and session data for sub-millisecond reads |
| 📊 **Prometheus + Grafana** | Observability | Metrics collection, dashboards, and alerting for all microservices |
| 📝 **ELK Stack** | Observability | Centralized logging with Elasticsearch, Logstash, and Kibana |
| 🔍 **Distributed Tracing** | Observability | Zipkin/Jaeger integration for request tracing across services |
| 🛡️ **Resilience4j** | Resilience | Circuit breaker, retry, rate limiter, and bulkhead patterns for fault tolerance |
| 📄 **Swagger/OpenAPI** | Documentation | Auto-generated API documentation with `springdoc-openapi` |
| 💳 **BillingMS** | Feature | Invoice generation, payment tracking, insurance integration |
| 🧪 **LabMS** | Feature | Lab test ordering, result tracking, report generation |
| 💰 **PaymentMS** | Feature | Payment gateway integration (Razorpay/Stripe), transaction history |
| 📧 **NotificationMS** | Feature | Email/SMS notifications for appointments, prescriptions, lab results |
| 🧾 **PrescriptionMS** | Feature | Standalone prescription management (currently embedded in Appointment service) |

---

## 🤝 Contributing

Contributions are welcome! This project follows standard open-source contribution practices.

### Getting Started

1. **Fork** the repository
2. **Clone** your fork:
   ```bash
   git clone https://github.com/<your-username>/PulseCare-Microservices-Based-Hospital-Management-System.git
   ```
3. **Create** a feature branch:
   ```bash
   git checkout -b feature/add-billing-service
   ```
4. **Commit** your changes:
   ```bash
   git commit -m "feat(BillingMS): add invoice generation endpoint"
   ```
5. **Push** to your fork:
   ```bash
   git push origin feature/add-billing-service
   ```
6. **Open a Pull Request** against the `main` branch

### Contribution Guidelines

| Guideline | Description |
|---|---|
| **Branch Naming** | `feature/`, `bugfix/`, `hotfix/`, `docs/` prefixes |
| **Commit Messages** | Follow [Conventional Commits](https://www.conventionalcommits.org/) — `feat:`, `fix:`, `docs:`, `refactor:` |
| **Code Style** | Follow existing patterns — interface-based services, DTO pattern, constructor injection |
| **Testing** | Add unit tests for new service methods |
| **Documentation** | Update this README for any new endpoints or services |
| **PRs** | Keep PRs focused — one feature or fix per PR |

---

## 📄 License

This project is licensed under the **MIT License**.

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