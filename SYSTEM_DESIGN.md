<p align="center">
  <img src="https://img.shields.io/badge/Architecture-Microservices-blue?style=for-the-badge" alt="Architecture"/>
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=for-the-badge&logo=springboot" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Spring%20Cloud-2024-6DB33F?style=for-the-badge&logo=spring" alt="Spring Cloud"/>
  <img src="https://img.shields.io/badge/Database-MySQL-4479A1?style=for-the-badge&logo=mysql" alt="MySQL"/>
  <img src="https://img.shields.io/badge/Security-JWT-red?style=for-the-badge" alt="JWT"/>
</p>

<h1 align="center">🏥 PulseCare – Hospital Management System</h1>
<h3 align="center">Software Architecture & UML Documentation</h3>

<p align="center"><em>Enterprise-Grade Microservices-Based Healthcare Platform</em></p>

---

## 📑 Table of Contents

| #  | Section                                                         |
|----|-----------------------------------------------------------------|
| 1  | [System Overview](#1-system-overview)                           |
| 2  | [Architecture Overview](#2-architecture-overview)               |
| 3  | [Technology Stack](#3-technology-stack)                          |
| 4  | [Microservice Decomposition](#4-microservice-decomposition)     |
| 5  | [High-Level Class Diagram](#5-high-level-class-diagram)         |
| 6  | [Object Diagram](#6-object-diagram)                             |
| 7  | [Use Case Diagram](#7-use-case-diagram)                         |
| 8  | [Data Flow Diagrams (DFD)](#8-data-flow-diagrams-dfd)           |
| 9  | [Entity Relationship Diagram (ER)](#9-entity-relationship-diagram-er) |
| 10 | [Database Design Justification](#10-database-design-justification) |
| 11 | [Inter-Service Communication](#11-inter-service-communication)  |
| 12 | [Security Architecture](#12-security-architecture)              |
| 13 | [Interview Preparation Guide](#13-interview-preparation-guide)  |

---

## 1. System Overview

**PulseCare** is a production-grade Hospital Management System built using a **Microservices Architecture**. The system manages the complete hospital workflow — from patient registration and doctor onboarding, through appointment scheduling and prescription management, to pharmacy sales and medical document storage.

### 1.1 Key Business Goals

| Goal                        | Description                                                             |
|-----------------------------|-------------------------------------------------------------------------|
| **Modular Healthcare**      | Decompose hospital operations into independently deployable services    |
| **Scalability**             | Scale individual services (e.g., Appointments during peak hours)        |
| **Security**                | HIPAA-aligned JWT authentication and role-based access control          |
| **Data Isolation**          | Database-per-service pattern to ensure bounded context integrity        |
| **Interoperability**        | Feign-based synchronous inter-service communication                    |

### 1.2 System Actors

| Actor         | Role Description                                                                 |
|---------------|----------------------------------------------------------------------------------|
| **Admin**     | System administrator — manages users, monitors analytics, oversees all services  |
| **Doctor**    | Healthcare provider — manages appointments, creates prescriptions & records      |
| **Patient**   | Healthcare consumer — books appointments, views prescriptions & medical records  |
| **Pharmacist**| Pharmacy operator — manages medicine catalog, inventory, and processes sales     |

---

## 2. Architecture Overview

### 2.1 High-Level Architecture Diagram

```mermaid
graph TB
    subgraph "Client Layer"
        WEB["🌐 Web Application"]
        MOB["📱 Mobile App"]
        EXT["🔗 External Systems"]
    end

    subgraph "API Gateway Layer"
        GW["🚪 API Gateway<br/>Spring Cloud Gateway<br/>Port: 8080"]
    end

    subgraph "Infrastructure Services"
        EUR["📡 Eureka Server<br/>Service Discovery<br/>Port: 8761"]
        CFG["⚙️ Config Server<br/>Centralized Config<br/>Port: 8888"]
    end

    subgraph "Business Microservices"
        UMS["👤 UserMS<br/>Authentication & Authorization<br/>Port: 8081"]
        PMS["📋 ProfileMS<br/>Doctor & Patient Profiles<br/>Port: 8082"]
        AMS["📅 AppointmentMS<br/>Scheduling & Prescriptions<br/>Port: 8083"]
        PHMS["💊 PharmacyMS<br/>Medicines & Sales<br/>Port: 8084"]
        MMS["📁 MediaMS<br/>File Storage<br/>Port: 8085"]
    end

    subgraph "Data Layer"
        DB1[("userdb<br/>MySQL")]
        DB2[("profiledb<br/>MySQL")]
        DB3[("appointmentdb<br/>MySQL")]
        DB4[("pharmacydb<br/>MySQL")]
        DB5[("mediadb<br/>MySQL")]
    end

    WEB --> GW
    MOB --> GW
    EXT --> GW

    GW -- "JWT Validation<br/>Route & Forward" --> UMS
    GW -- "JWT Validation<br/>Route & Forward" --> PMS
    GW -- "JWT Validation<br/>Route & Forward" --> AMS
    GW -- "JWT Validation<br/>Route & Forward" --> PHMS
    GW -- "JWT Validation<br/>Route & Forward" --> MMS

    UMS -. "OpenFeign" .-> PMS
    AMS -. "OpenFeign" .-> PMS

    UMS --> DB1
    PMS --> DB2
    AMS --> DB3
    PHMS --> DB4
    MMS --> DB5

    UMS -. "Register" .-> EUR
    PMS -. "Register" .-> EUR
    AMS -. "Register" .-> EUR
    PHMS -. "Register" .-> EUR
    MMS -. "Register" .-> EUR
    GW -. "Discover" .-> EUR

    CFG -. "Provide Config" .-> UMS
    CFG -. "Provide Config" .-> PMS
    CFG -. "Provide Config" .-> AMS
    CFG -. "Provide Config" .-> PHMS
    CFG -. "Provide Config" .-> MMS

    style GW fill:#FF6B6B,stroke:#333,color:#fff
    style EUR fill:#4ECDC4,stroke:#333,color:#fff
    style CFG fill:#45B7D1,stroke:#333,color:#fff
    style UMS fill:#96CEB4,stroke:#333,color:#fff
    style PMS fill:#FFEAA7,stroke:#333,color:#000
    style AMS fill:#DDA0DD,stroke:#333,color:#000
    style PHMS fill:#98D8C8,stroke:#333,color:#000
    style MMS fill:#F7DC6F,stroke:#333,color:#000
```

### 2.2 Architecture Patterns Used

| Pattern                        | Implementation                                       |
|--------------------------------|------------------------------------------------------|
| **API Gateway Pattern**        | Spring Cloud Gateway with JWT filter                 |
| **Service Discovery**          | Netflix Eureka (client-side discovery)               |
| **Externalized Configuration** | Spring Cloud Config Server (Git-backed)              |
| **Database per Service**       | Each microservice owns its MySQL schema              |
| **Synchronous Communication**  | OpenFeign declarative HTTP clients                   |
| **DTO Pattern**                | Entity → DTO conversion at service boundaries        |
| **Repository Pattern**         | Spring Data JPA repositories for data access         |
| **Builder Pattern**            | Lombok `@Builder` for entity construction            |

---

## 3. Technology Stack

| Layer                | Technology                                  | Version  |
|----------------------|---------------------------------------------|----------|
| **Language**         | Java                                        | 21 (LTS) |
| **Framework**        | Spring Boot                                 | 3.x      |
| **Cloud**            | Spring Cloud                                | 2024.x   |
| **API Gateway**      | Spring Cloud Gateway                        | 4.x      |
| **Service Discovery**| Netflix Eureka                              | —        |
| **Config Management**| Spring Cloud Config                         | —        |
| **Inter-service**    | Spring Cloud OpenFeign                      | —        |
| **Security**         | Spring Security + JWT (jjwt)                | —        |
| **ORM**              | Spring Data JPA / Hibernate                 | —        |
| **Database**         | MySQL                                       | 8.x      |
| **Build Tool**       | Maven                                       | 3.9+     |
| **Code Generation**  | Lombok                                      | —        |

---

## 4. Microservice Decomposition

### 4.1 Infrastructure Services

#### 4.1.1 Eureka Server (Service Discovery)
- **Package:** `com.hms.eureka_server`
- **Responsibility:** Maintains a live registry of all microservice instances
- **Endpoint:** `http://localhost:8761`
- **Design Pattern:** Service Registry Pattern

#### 4.1.2 Config Server (Centralized Configuration)
- **Package:** `com.hms.config_server`
- **Responsibility:** Externalized, Git-backed configuration for all services
- **Endpoint:** `http://localhost:8888`
- **Design Pattern:** Externalized Configuration Pattern

#### 4.1.3 API Gateway
- **Package:** `com.hms.gateway`
- **Responsibility:** Single entry point for all client requests
- **Key Component:** `TokenFilter` — validates JWT on every request, injects `X-Secret-Key` header
- **Bypass Routes:** `/user/login`, `/user/register` (no JWT required)

### 4.2 Business Services

| Service           | Package                  | Database        | Entities                                             |
|-------------------|--------------------------|-----------------|------------------------------------------------------|
| **UserMS**        | `com.hms.user`           | `userdb`        | User                                                 |
| **ProfileMS**     | `com.hms.profile`        | `profiledb`     | Doctor, Patient                                      |
| **AppointmentMS** | `com.hms.appointment`    | `appointmentdb` | Appointment, ApRecord, Prescription, Medicine        |
| **PharmacyMS**    | `com.hms.pharmacy`       | `pharmacydb`    | Medicine, MedicineInventory, Sale, SaleItem           |
| **MediaMS**       | `com.hms.media`          | `mediadb`       | MediaFile                                            |

---

## 5. High-Level Class Diagram

### 5.1 Complete Class Diagram — Mermaid

```mermaid
classDiagram
    direction TB

    %% ════════════════════════════════════════════
    %% NAMESPACE: UserMS (userdb)
    %% ════════════════════════════════════════════
    namespace UserMS {
        class User {
            -Long id
            -String name
            -String email
            -String password
            -Roles role
            -Long profileId
            +toDTO() UserDTO
        }

        class Roles {
            <<enumeration>>
            ADMIN
            PATIENT
            DOCTOR
        }

        class UserController {
            +register(UserDTO) ResponseDTO
            +login(LoginDTO) ResponseDTO
        }

        class UserServiceImpl {
            +registerUser(UserDTO) UserDTO
            +loginUser(LoginDTO) String
        }

        class UserRepository {
            <<interface>>
            +findByEmail(String) Optional~User~
        }

        class JwtUtil {
            -String SECRET
            +generateToken(String, String) String
            +validateToken(String) Claims
        }

        class ProfileClient_User {
            <<interface>>
            +addDoctorProfile(UserDTO) Long
            +addPatientProfile(UserDTO) Long
        }
    }

    User --> Roles : role
    UserController --> UserServiceImpl : delegates
    UserServiceImpl --> UserRepository : persists
    UserServiceImpl --> JwtUtil : generates JWT
    UserServiceImpl --> ProfileClient_User : creates profile

    %% ════════════════════════════════════════════
    %% NAMESPACE: ProfileMS (profiledb)
    %% ════════════════════════════════════════════
    namespace ProfileMS {
        class Doctor {
            -Long id
            -String name
            -String email
            -LocalDate dob
            -String phone
            -String address
            -String licenseNo
            -String specialization
            -String department
            -Integer totalExp
            +toDTO() DoctorDTO
        }

        class Patient {
            -Long id
            -String name
            -String email
            -LocalDate dob
            -String phone
            -String address
            -String aadharNo
            -BloodGroup bloodGroup
            -String allergies
            -String chronicDisease
            +toDTO() PatientDTO
        }

        class BloodGroup {
            <<enumeration>>
            A_POSITIVE
            A_NEGATIVE
            B_POSITIVE
            B_NEGATIVE
            AB_POSITIVE
            AB_NEGATIVE
            O_POSITIVE
            O_NEGATIVE
        }

        class DoctorController {
            +addDoctor(DoctorDTO) ResponseDTO
            +getDoctorById(Long) DoctorDTO
            +doctorExists(Long) Boolean
        }

        class PatientController {
            +addPatient(PatientDTO) ResponseDTO
            +getPatientById(Long) PatientDTO
            +patientExists(Long) Boolean
        }

        class DoctorRepository {
            <<interface>>
        }

        class PatientRepository {
            <<interface>>
        }
    }

    Patient --> BloodGroup : bloodGroup
    DoctorController --> DoctorRepository : uses
    PatientController --> PatientRepository : uses

    %% ════════════════════════════════════════════
    %% NAMESPACE: AppointmentMS (appointmentdb)
    %% ════════════════════════════════════════════
    namespace AppointmentMS {
        class Appointment {
            -Long id
            -Long patientId
            -Long doctorId
            -LocalDateTime appointmentTime
            -Status status
            -String reason
            -String notes
            +toDTO() AppointmentDTO
        }

        class ApRecord {
            -Long id
            -Long patientId
            -Long doctorId
            -Appointment appointment
            -String symptoms
            -String diagnosis
            -String tests
            -String notes
            -String referral
            -LocalDate followUpDate
            -LocalDateTime createdAt
            +toDTO() ApRecordDTO
            +toRecordDetails() RecordDetails
        }

        class Prescription {
            -Long id
            -Long patientId
            -Long doctorId
            -Appointment appointment
            -LocalDate prescriptionDate
            -String notes
            +toDTO() PrescriptionDTO
            +toDetails() PrescriptionDetails
        }

        class PrescriptionMedicine {
            -Long id
            -String name
            -Long medicineId
            -String dosage
            -String frequency
            -Integer duration
            -String route
            -String type
            -String instructions
            -Prescription prescription
            +toDto() MedicineDTO
        }

        class AppointmentStatus {
            <<enumeration>>
            SCHEDULED
            CANCELLED
            COMPLETED
        }

        class AppointmentController {
            +bookAppointment(AppointmentDTO) ResponseDTO
            +cancelAppointment(Long) ResponseDTO
            +getAppointments() List
        }

        class ApRecordController {
            +createRecord(ApRecordDTO) ResponseDTO
            +getRecordsByPatient(Long) List
        }

        class ProfileClient_Appt {
            <<interface>>
            +doctorExists(Long) Boolean
            +patientExists(Long) Boolean
            +getPatientById(Long) PatientDTO
            +getDoctorById(Long) DoctorDTO
            +getDoctorsByIds(List) List
        }
    }

    Appointment --> AppointmentStatus : status
    ApRecord --> Appointment : "1:1 appointment"
    Prescription --> Appointment : "1:1 appointment"
    PrescriptionMedicine --> Prescription : "M:1 prescription"
    AppointmentController --> ProfileClient_Appt : validates

    %% ════════════════════════════════════════════
    %% NAMESPACE: PharmacyMS (pharmacydb)
    %% ════════════════════════════════════════════
    namespace PharmacyMS {
        class PharmMedicine {
            -Long id
            -String name
            -String dosage
            -MedicineCategory category
            -MedicineType type
            -String manufacturer
            -Integer unitPrice
            -Integer stock
            -LocalDateTime createdAt
            +toDTO() MedicineDTO
        }

        class MedicineInventory {
            -Long id
            -PharmMedicine medicine
            -String batchNo
            -Integer quantity
            -LocalDate expiryDate
            -LocalDate addedDate
            -Integer initialQuantity
            -StockStatus status
            +toDTO() MedicineInventoryDTO
        }

        class Sale {
            -Long id
            -Long prescriptionId
            -LocalDateTime saleDate
            -LocalDateTime updatedDate
            -Double totalAmount
            +toDTO() SaleDTO
        }

        class SaleItem {
            -Long id
            -Sale sale
            -PharmMedicine medicine
            -String batchNo
            -Integer quantity
            -Double unitPrice
            +toDTO() SaleItemDTO
        }

        class MedicineCategory {
            <<enumeration>>
            ANTIBIOTIC
            ANALGESIC
            ANTIHISTAMINE
            ANTISEPTIC
            VITAMIN
            MINERAL
            HERBAL
            OTHER
        }

        class MedicineType {
            <<enumeration>>
            TABLET
            CAPSULE
            SYRUP
            INJECTION
            OINTMENT
            CREAM
            OTHER
        }

        class StockStatus {
            <<enumeration>>
            ACTIVE
            EXPIRED
            SOLD_OUT
        }

        class MedicineController {
            +addMedicine(MedicineDTO) ResponseDTO
            +getAllMedicines() List
        }

        class SaleController {
            +createSale(SaleRequest) ResponseDTO
            +getSaleById(Long) SaleDTO
        }

        class MedicineInventoryController {
            +addInventory(MedicineInventoryDTO) ResponseDTO
            +getInventory(Long) List
        }
    }

    PharmMedicine --> MedicineCategory : category
    PharmMedicine --> MedicineType : type
    MedicineInventory --> PharmMedicine : "M:1 medicine"
    MedicineInventory --> StockStatus : status
    SaleItem --> Sale : "M:1 sale"
    SaleItem --> PharmMedicine : "M:1 medicine"

    %% ════════════════════════════════════════════
    %% NAMESPACE: MediaMS (mediadb)
    %% ════════════════════════════════════════════
    namespace MediaMS {
        class MediaFile {
            -Long id
            -String name
            -String type
            -Long size
            -byte[] data
            -Storage storage
            -LocalDateTime createdAt
            +toDTO() MediaFileDTO
        }

        class StorageType {
            <<enumeration>>
            DB
            S3
            GC
            AC
        }

        class MediaController {
            +uploadFile(MultipartFile) MediaFileDTO
            +downloadFile(Long) Resource
        }
    }

    MediaFile --> StorageType : storage

    %% ════════════════════════════════════════════
    %% NAMESPACE: API Gateway
    %% ════════════════════════════════════════════
    namespace GatewayMS {
        class TokenFilter {
            -String SECRET
            +apply(Config) GatewayFilter
        }
    }

    %% ════════════════════════════════════════════
    %% CROSS-SERVICE DEPENDENCIES (OpenFeign)
    %% ════════════════════════════════════════════
    ProfileClient_User ..> Doctor : "creates"
    ProfileClient_User ..> Patient : "creates"
    ProfileClient_Appt ..> Doctor : "lookups"
    ProfileClient_Appt ..> Patient : "lookups"
    TokenFilter ..> UserController : "routes to"
```

### 5.2 Class Diagram — PlantUML

```plantuml
@startuml PulseCare_Class_Diagram
skinparam packageStyle rectangle
skinparam shadowing false
skinparam defaultFontSize 11
skinparam linetype ortho

' ══════════════════════════
' USER MICROSERVICE
' ══════════════════════════
package "UserMS [userdb]" #E8F5E9 {
    enum Roles {
        ADMIN
        PATIENT
        DOCTOR
    }

    class User {
        - id : Long <<PK>>
        - name : String
        - email : String <<Unique>>
        - password : String
        - role : Roles
        - profileId : Long
        + toDTO() : UserDTO
    }
    User --> Roles

    class UserController {
        + register(UserDTO) : ResponseDTO
        + login(LoginDTO) : ResponseDTO
    }

    class UserServiceImpl {
        + registerUser(UserDTO) : UserDTO
        + loginUser(LoginDTO) : String
    }

    interface UserRepository {
        + findByEmail(String) : Optional<User>
    }

    class JwtUtil {
        - SECRET : String
        + generateToken(email, role) : String
        + validateToken(token) : Claims
    }

    interface "ProfileClient" as PC_User <<FeignClient>> {
        + addDoctorProfile(UserDTO) : Long
        + addPatientProfile(UserDTO) : Long
    }

    UserController --> UserServiceImpl
    UserServiceImpl --> UserRepository
    UserServiceImpl --> JwtUtil
    UserServiceImpl --> PC_User
}

' ══════════════════════════
' PROFILE MICROSERVICE
' ══════════════════════════
package "ProfileMS [profiledb]" #FFF3E0 {
    enum BloodGroup {
        A_POSITIVE
        A_NEGATIVE
        B_POSITIVE
        B_NEGATIVE
        AB_POSITIVE
        AB_NEGATIVE
        O_POSITIVE
        O_NEGATIVE
    }

    class Doctor {
        - id : Long <<PK>>
        - name : String
        - email : String <<Unique>>
        - dob : LocalDate
        - phone : String
        - address : String
        - licenseNo : String <<Unique>>
        - specialization : String
        - department : String
        - totalExp : Integer
        + toDTO() : DoctorDTO
    }

    class Patient {
        - id : Long <<PK>>
        - name : String
        - email : String <<Unique>>
        - dob : LocalDate
        - phone : String
        - address : String
        - aadharNo : String <<Unique>>
        - bloodGroup : BloodGroup
        - allergies : String
        - chronicDisease : String
        + toDTO() : PatientDTO
    }
    Patient --> BloodGroup

    class DoctorController
    class PatientController
    interface DoctorRepository
    interface PatientRepository
}

' ══════════════════════════
' APPOINTMENT MICROSERVICE
' ══════════════════════════
package "AppointmentMS [appointmentdb]" #F3E5F5 {
    enum Status {
        SCHEDULED
        CANCELLED
        COMPLETED
    }

    class Appointment {
        - id : Long <<PK>>
        - patientId : Long
        - doctorId : Long
        - appointmentTime : LocalDateTime
        - status : Status
        - reason : String
        - notes : String
        + toDTO() : AppointmentDTO
    }
    Appointment --> Status

    class ApRecord {
        - id : Long <<PK>>
        - patientId : Long
        - doctorId : Long
        - symptoms : String
        - diagnosis : String
        - tests : String
        - notes : String
        - referral : String
        - followUpDate : LocalDate
        - createdAt : LocalDateTime
    }

    class Prescription {
        - id : Long <<PK>>
        - patientId : Long
        - doctorId : Long
        - prescriptionDate : LocalDate
        - notes : String
    }

    class "Medicine\n(PrescriptionMedicine)" as PMed {
        - id : Long <<PK>>
        - name : String
        - medicineId : Long
        - dosage : String
        - frequency : String
        - duration : Integer
        - route : String
        - type : String
        - instructions : String
    }

    ApRecord "1" -- "1" Appointment : appointment_id
    Prescription "1" -- "1" Appointment : appointment_id
    PMed "*" -- "1" Prescription : prescription_id

    interface "ProfileClient" as PC_Appt <<FeignClient>> {
        + doctorExists(Long) : Boolean
        + patientExists(Long) : Boolean
        + getPatientById(Long) : PatientDTO
        + getDoctorById(Long) : DoctorDTO
    }
}

' ══════════════════════════
' PHARMACY MICROSERVICE
' ══════════════════════════
package "PharmacyMS [pharmacydb]" #E0F7FA {
    enum MedicineCategory {
        ANTIBIOTIC
        ANALGESIC
        ANTIHISTAMINE
        ANTISEPTIC
        VITAMIN
        OTHER
    }

    enum MedicineType {
        TABLET
        CAPSULE
        SYRUP
        INJECTION
        OTHER
    }

    enum StockStatus {
        ACTIVE
        EXPIRED
        SOLD_OUT
    }

    class "Medicine" as PhMed {
        - id : Long <<PK>>
        - name : String
        - dosage : String
        - category : MedicineCategory
        - type : MedicineType
        - manufacturer : String
        - unitPrice : Integer
        - stock : Integer
        - createdAt : LocalDateTime
    }
    PhMed --> MedicineCategory
    PhMed --> MedicineType

    class MedicineInventory {
        - id : Long <<PK>>
        - batchNo : String
        - quantity : Integer
        - expiryDate : LocalDate
        - addedDate : LocalDate
        - initialQuantity : Integer
        - status : StockStatus
    }
    MedicineInventory --> StockStatus
    MedicineInventory "*" -- "1" PhMed : medicine_id

    class Sale {
        - id : Long <<PK>>
        - prescriptionId : Long
        - saleDate : LocalDateTime
        - updatedDate : LocalDateTime
        - totalAmount : Double
    }

    class SaleItem {
        - id : Long <<PK>>
        - batchNo : String
        - quantity : Integer
        - unitPrice : Double
    }
    SaleItem "*" -- "1" Sale : sale_id
    SaleItem "*" -- "1" PhMed : medicine_id
}

' ══════════════════════════
' MEDIA MICROSERVICE
' ══════════════════════════
package "MediaMS [mediadb]" #FFFDE7 {
    enum Storage {
        DB
        S3
        GC
        AC
    }

    class MediaFile {
        - id : Long <<PK>>
        - name : String
        - type : String
        - size : Long
        - data : byte[]
        - storage : Storage
        - createdAt : LocalDateTime
    }
    MediaFile --> Storage
}

' ══════════════════════════
' API GATEWAY
' ══════════════════════════
package "GatewayMS" #FFEBEE {
    class TokenFilter {
        - SECRET : String
        + apply(Config) : GatewayFilter
    }
}

' ══════════════════════════
' CROSS-SERVICE RELATIONS
' ══════════════════════════
PC_User ..> Doctor : "creates"
PC_User ..> Patient : "creates"
PC_Appt ..> Doctor : "lookups"
PC_Appt ..> Patient : "lookups"

@enduml
```

### 5.3 Interview Explanation — Class Diagram

> **"The PulseCare class diagram illustrates the domain model across five bounded contexts, each aligned with a dedicated microservice. The `User` entity in UserMS handles authentication and delegates profile creation to ProfileMS via OpenFeign. The Appointment service demonstrates three key JPA relationships — `Appointment` has a 1:1 with `ApRecord` and `Prescription`, while `Prescription` holds a 1:M with `Medicine` (PrescriptionMedicine). PharmacyMS mirrors the medicine concept but for inventory and sales — showing how the same real-world concept (`Medicine`) can have different representations in different bounded contexts. Every entity uses the Builder pattern via Lombok and provides a `toDTO()` method to enforce clean boundary separation."**

### 5.4 Key Talking Points

- ✅ **Bounded Context separation** — Each microservice has its own entity namespace
- ✅ **DTO Pattern** — `toDTO()` methods on every entity prevent JPA lazy-loading leaks across service boundaries
- ✅ **Enum-driven domain modeling** — `Roles`, `Status`, `BloodGroup`, `MedicineCategory`, `MedicineType`, `StockStatus`, `Storage`
- ✅ **OpenFeign clients** modeled as interfaces with `@FeignClient` annotation — decouples inter-service calls
- ✅ **Dual Medicine entity** — `PrescriptionMedicine` (Appointment context) vs `Medicine` (Pharmacy context) — demonstrates domain-driven design

---

## 6. Object Diagram

### 6.1 Real Hospital Scenario — Mermaid

> **Scenario:** Dr. Priya Sharma (Cardiologist) sees patient Rahul Verma for chest pain. She creates an appointment record, prescribes two medicines, and the pharmacist processes the sale. Rahul also uploads an ECG report.

```mermaid
classDiagram
    direction LR

    class user1 {
        <<User>>
        id = 1
        name = "Dr. Priya Sharma"
        email = "priya.sharma@hospital.com"
        password = "$2a$10$xK..."
        role = DOCTOR
        profileId = 1
    }

    class user2 {
        <<User>>
        id = 2
        name = "Rahul Verma"
        email = "rahul.verma@gmail.com"
        password = "$2a$10$mN..."
        role = PATIENT
        profileId = 1
    }

    class doctor1 {
        <<Doctor>>
        id = 1
        name = "Dr. Priya Sharma"
        email = "priya.sharma@hospital.com"
        dob = 1985-03-15
        phone = "9876543210"
        licenseNo = "MCI-2010-KA-4521"
        specialization = "Cardiology"
        department = "Cardiology"
        totalExp = 14
    }

    class patient1 {
        <<Patient>>
        id = 1
        name = "Rahul Verma"
        email = "rahul.verma@gmail.com"
        dob = 1992-07-22
        phone = "9123456789"
        aadharNo = "1234-5678-9012"
        bloodGroup = B_POSITIVE
        allergies = "Penicillin"
        chronicDisease = "Hypertension"
    }

    class appt1 {
        <<Appointment>>
        id = 101
        patientId = 1
        doctorId = 1
        appointmentTime = "2026-07-06T10:30"
        status = COMPLETED
        reason = "Chest pain and breathlessness"
        notes = "Advised lifestyle changes"
    }

    class record1 {
        <<ApRecord>>
        id = 201
        patientId = 1
        doctorId = 1
        appointmentId = 101
        symptoms = "Chest pain, shortness of breath"
        diagnosis = "Mild angina pectoris"
        tests = "ECG, Lipid Profile, 2D Echo"
        referral = null
        followUpDate = "2026-07-20"
    }

    class rx1 {
        <<Prescription>>
        id = 301
        patientId = 1
        doctorId = 1
        appointmentId = 101
        prescriptionDate = "2026-07-06"
        notes = "Take after meals, avoid fatty food"
    }

    class med1 {
        <<PrescriptionMedicine>>
        id = 401
        name = "Atorvastatin"
        dosage = "10mg"
        frequency = "0-0-1"
        duration = 30
        route = "Oral"
        type = "Tablet"
        instructions = "Take at bedtime"
    }

    class med2 {
        <<PrescriptionMedicine>>
        id = 402
        name = "Aspirin"
        dosage = "75mg"
        frequency = "1-0-0"
        duration = 30
        route = "Oral"
        type = "Tablet"
        instructions = "Take after breakfast"
    }

    class pharmMed1 {
        <<PharmacyMedicine>>
        id = 501
        name = "Atorvastatin 10mg"
        dosage = "10mg"
        category = ALLOPATHIC
        type = TABLET
        manufacturer = "Sun Pharma"
        unitPrice = 45
        stock = 500
    }

    class pharmMed2 {
        <<PharmacyMedicine>>
        id = 502
        name = "Aspirin 75mg"
        dosage = "75mg"
        category = ANALGESIC
        type = TABLET
        manufacturer = "Cipla"
        unitPrice = 12
        stock = 1200
    }

    class inv1 {
        <<MedicineInventory>>
        id = 601
        medicineId = 501
        batchNo = "SUN-ATV-2026-07"
        quantity = 500
        expiryDate = "2028-06-30"
        status = ACTIVE
    }

    class sale1 {
        <<Sale>>
        id = 701
        prescriptionId = 301
        saleDate = "2026-07-06T11:15"
        totalAmount = 1710.0
    }

    class saleItem1 {
        <<SaleItem>>
        id = 801
        saleId = 701
        medicineId = 501
        batchNo = "SUN-ATV-2026-07"
        quantity = 30
        unitPrice = 45.0
    }

    class saleItem2 {
        <<SaleItem>>
        id = 802
        saleId = 701
        medicineId = 502
        batchNo = "CIP-ASP-2026-05"
        quantity = 30
        unitPrice = 12.0
    }

    class media1 {
        <<MediaFile>>
        id = 901
        name = "ECG_Report_Rahul.pdf"
        type = "application/pdf"
        size = 245760
        storage = DB
        createdAt = "2026-07-06T11:30"
    }

    user1 --> doctor1 : "profileId = 1"
    user2 --> patient1 : "profileId = 1"
    appt1 --> record1 : "1:1"
    appt1 --> rx1 : "1:1"
    rx1 --> med1 : "1:M"
    rx1 --> med2 : "1:M"
    pharmMed1 --> inv1 : "1:M"
    sale1 --> saleItem1 : "1:M"
    sale1 --> saleItem2 : "1:M"
    saleItem1 --> pharmMed1 : "references"
    saleItem2 --> pharmMed2 : "references"
```

### 6.2 Object Diagram — PlantUML

```plantuml
@startuml PulseCare_Object_Diagram
skinparam objectBorderColor #333
skinparam objectBackgroundColor #FAFAFA

' ── Users ──
object "user1 : User" as u1 #E8F5E9 {
    id = 1
    name = "Dr. Priya Sharma"
    email = "priya.sharma@hospital.com"
    password = "$2a$10$xK..."
    role = DOCTOR
    profileId = 1
}

object "user2 : User" as u2 #E8F5E9 {
    id = 2
    name = "Rahul Verma"
    email = "rahul.verma@gmail.com"
    password = "$2a$10$mN..."
    role = PATIENT
    profileId = 1
}

' ── Profiles ──
object "doctor1 : Doctor" as d1 #FFF3E0 {
    id = 1
    name = "Dr. Priya Sharma"
    specialization = "Cardiology"
    licenseNo = "MCI-2010-KA-4521"
    totalExp = 14
}

object "patient1 : Patient" as p1 #FFF3E0 {
    id = 1
    name = "Rahul Verma"
    bloodGroup = B_POSITIVE
    allergies = "Penicillin"
    chronicDisease = "Hypertension"
}

' ── Appointment ──
object "appt1 : Appointment" as a1 #F3E5F5 {
    id = 101
    patientId = 1
    doctorId = 1
    appointmentTime = "2026-07-06T10:30"
    status = COMPLETED
    reason = "Chest pain and breathlessness"
}

object "record1 : ApRecord" as r1 #F3E5F5 {
    id = 201
    symptoms = "Chest pain, SOB"
    diagnosis = "Mild angina pectoris"
    tests = "ECG, Lipid Profile"
    followUpDate = "2026-07-20"
}

object "rx1 : Prescription" as rx1 #F3E5F5 {
    id = 301
    prescriptionDate = "2026-07-06"
    notes = "Take after meals"
}

object "med1 : PrescriptionMedicine" as m1 #F3E5F5 {
    id = 401
    name = "Atorvastatin"
    dosage = "10mg"
    frequency = "0-0-1"
    duration = 30
}

object "med2 : PrescriptionMedicine" as m2 #F3E5F5 {
    id = 402
    name = "Aspirin"
    dosage = "75mg"
    frequency = "1-0-0"
    duration = 30
}

' ── Pharmacy ──
object "sale1 : Sale" as s1 #E0F7FA {
    id = 701
    prescriptionId = 301
    saleDate = "2026-07-06T11:15"
    totalAmount = 1710.0
}

object "saleItem1 : SaleItem" as si1 #E0F7FA {
    id = 801
    batchNo = "SUN-ATV-2026-07"
    quantity = 30
    unitPrice = 45.0
}

object "saleItem2 : SaleItem" as si2 #E0F7FA {
    id = 802
    batchNo = "CIP-ASP-2026-05"
    quantity = 30
    unitPrice = 12.0
}

' ── Media ──
object "media1 : MediaFile" as mf1 #FFFDE7 {
    id = 901
    name = "ECG_Report_Rahul.pdf"
    type = "application/pdf"
    size = 245760
    storage = DB
}

' ── Links ──
u1 --> d1 : profileId
u2 --> p1 : profileId
a1 --> r1 : "1:1"
a1 --> rx1 : "1:1"
rx1 --> m1 : "1:M"
rx1 --> m2 : "1:M"
s1 --> si1 : "1:M"
s1 --> si2 : "1:M"

@enduml
```

### 6.3 Interview Explanation — Object Diagram

> **"This object diagram captures a real clinical scenario: Dr. Priya Sharma (Cardiologist, 14 years experience) treats patient Rahul Verma for chest pain. The `User` objects in UserMS link to `Doctor` and `Patient` profiles in ProfileMS via `profileId`. The completed appointment (id=101) has a 1:1 `ApRecord` documenting angina diagnosis, and a 1:1 `Prescription` with two medicines — Atorvastatin and Aspirin — demonstrating the 1:M relationship with `PrescriptionMedicine`. The `Sale` object in PharmacyMS references the prescription and contains two `SaleItem` instances, each linked to the pharmacy's `Medicine` catalog. Finally, the `MediaFile` stores Rahul's ECG report as a binary blob. This demonstrates how data flows across five independent databases while maintaining referential integrity through ID-based soft references."**

### 6.4 Key Talking Points

- ✅ **Soft foreign keys** — `profileId` in User references Doctor/Patient ID across service boundaries (no DB-level FK)
- ✅ **Password hashing** — BCrypt encoded (`$2a$10$...`)
- ✅ **Enum values in action** — `DOCTOR`, `COMPLETED`, `B_POSITIVE`, `ACTIVE`, `DB`
- ✅ **Medicine frequency notation** — `"1-0-1"` means morning-afternoon-night dosing
- ✅ **Cross-service prescription reference** — Sale.prescriptionId links to AppointmentMS's Prescription

---

## 7. Use Case Diagram

### 7.1 Complete Use Case Diagram — Mermaid

```mermaid
graph TB
    subgraph "PulseCare Hospital Management System"

        subgraph "Authentication & User Management"
            UC1["🔐 Register"]
            UC2["🔑 Login"]
            UC3["👥 Manage Users"]
            UC4["🎫 Generate JWT"]
        end

        subgraph "Profile Management"
            UC5["👨‍⚕️ Manage Doctor Profile"]
            UC6["🤒 Manage Patient Profile"]
            UC7["🔍 Search Doctors"]
            UC8["🔍 Search Patients"]
        end

        subgraph "Appointment Management"
            UC9["📅 Book Appointment"]
            UC10["❌ Cancel Appointment"]
            UC11["👁️ View Appointments"]
            UC12["✅ Complete Appointment"]
            UC13["📊 View Analytics"]
        end

        subgraph "Medical Records"
            UC14["📝 Create Medical Record"]
            UC15["📋 View Medical Records"]
            UC16["💊 Create Prescription"]
            UC17["📄 View Prescriptions"]
        end

        subgraph "Pharmacy Operations"
            UC18["💊 Manage Medicine Catalog"]
            UC19["📦 Manage Inventory"]
            UC20["🛒 Process Sale"]
            UC21["📈 View Sales Reports"]
        end

        subgraph "Media Management"
            UC22["📤 Upload Medical Report"]
            UC23["📥 Download Report"]
        end
    end

    ADMIN["🛡️ Admin"]
    DOCTOR["👨‍⚕️ Doctor"]
    PATIENT["🤒 Patient"]
    PHARMACIST["💊 Pharmacist"]

    %% Admin Use Cases
    ADMIN --> UC1
    ADMIN --> UC2
    ADMIN --> UC3
    ADMIN --> UC13
    ADMIN --> UC5
    ADMIN --> UC6

    %% Doctor Use Cases
    DOCTOR --> UC2
    DOCTOR --> UC5
    DOCTOR --> UC11
    DOCTOR --> UC12
    DOCTOR --> UC14
    DOCTOR --> UC16
    DOCTOR --> UC15
    DOCTOR --> UC17
    DOCTOR --> UC22
    DOCTOR --> UC23
    DOCTOR --> UC7

    %% Patient Use Cases
    PATIENT --> UC1
    PATIENT --> UC2
    PATIENT --> UC6
    PATIENT --> UC9
    PATIENT --> UC10
    PATIENT --> UC11
    PATIENT --> UC15
    PATIENT --> UC17
    PATIENT --> UC22
    PATIENT --> UC23
    PATIENT --> UC7

    %% Pharmacist Use Cases
    PHARMACIST --> UC2
    PHARMACIST --> UC18
    PHARMACIST --> UC19
    PHARMACIST --> UC20
    PHARMACIST --> UC21

    %% Include/Extend relationships
    UC1 -.-> UC4
    UC2 -.-> UC4
    UC9 -.-> UC8
    UC9 -.-> UC7
    UC16 -.-> UC14
    UC20 -.-> UC19

    style ADMIN fill:#E53E3E,stroke:#333,color:#fff
    style DOCTOR fill:#3182CE,stroke:#333,color:#fff
    style PATIENT fill:#38A169,stroke:#333,color:#fff
    style PHARMACIST fill:#D69E2E,stroke:#333,color:#000
```

### 7.2 Use Case Diagram — PlantUML

```plantuml
@startuml PulseCare_UseCase_Diagram
skinparam packageStyle rectangle
skinparam actorStyle awesome
left to right direction

actor "Admin" as ADMIN #FF6B6B
actor "Doctor" as DOCTOR #4FC3F7
actor "Patient" as PATIENT #81C784
actor "Pharmacist" as PHARMACIST #FFD54F

rectangle "PulseCare Hospital Management System" {

    package "Authentication & User Management" {
        usecase "Register" as UC1
        usecase "Login" as UC2
        usecase "Manage Users" as UC3
        usecase "Generate JWT" as UC4
    }

    package "Profile Management" {
        usecase "Manage Doctor Profile" as UC5
        usecase "Manage Patient Profile" as UC6
        usecase "Search Doctors" as UC7
        usecase "Search Patients" as UC8
    }

    package "Appointment Management" {
        usecase "Book Appointment" as UC9
        usecase "Cancel Appointment" as UC10
        usecase "View Appointments" as UC11
        usecase "Complete Appointment" as UC12
        usecase "View Analytics" as UC13
    }

    package "Medical Records" {
        usecase "Create Medical Record" as UC14
        usecase "View Medical Records" as UC15
        usecase "Create Prescription" as UC16
        usecase "View Prescriptions" as UC17
    }

    package "Pharmacy Operations" {
        usecase "Manage Medicine Catalog" as UC18
        usecase "Manage Inventory" as UC19
        usecase "Process Sale" as UC20
        usecase "View Sales Reports" as UC21
    }

    package "Media Management" {
        usecase "Upload Medical Report" as UC22
        usecase "Download Report" as UC23
    }
}

' ── Admin ──
ADMIN --> UC1
ADMIN --> UC2
ADMIN --> UC3
ADMIN --> UC5
ADMIN --> UC6
ADMIN --> UC13

' ── Doctor ──
DOCTOR --> UC2
DOCTOR --> UC5
DOCTOR --> UC7
DOCTOR --> UC11
DOCTOR --> UC12
DOCTOR --> UC14
DOCTOR --> UC15
DOCTOR --> UC16
DOCTOR --> UC17
DOCTOR --> UC22
DOCTOR --> UC23

' ── Patient ──
PATIENT --> UC1
PATIENT --> UC2
PATIENT --> UC6
PATIENT --> UC7
PATIENT --> UC9
PATIENT --> UC10
PATIENT --> UC11
PATIENT --> UC15
PATIENT --> UC17
PATIENT --> UC22
PATIENT --> UC23

' ── Pharmacist ──
PHARMACIST --> UC2
PHARMACIST --> UC18
PHARMACIST --> UC19
PHARMACIST --> UC20
PHARMACIST --> UC21

' ── Relationships ──
UC1 ..> UC4 : <<include>>
UC2 ..> UC4 : <<include>>
UC9 ..> UC7 : <<include>>
UC9 ..> UC8 : <<include>>
UC12 ..> UC14 : <<extend>>
UC16 ..> UC14 : <<extend>>
UC20 ..> UC19 : <<include>>

@enduml
```

### 7.3 Interview Explanation — Use Case Diagram

> **"The use case diagram identifies four primary actors with distinct responsibilities. The **Patient** can self-register, book/cancel appointments, and view their medical history. The **Doctor** manages their profile, completes appointments by creating medical records and prescriptions — notice the `<<extend>>` relationship where completing an appointment optionally triggers record creation. The **Pharmacist** operates independently with the medicine catalog, inventory, and sales. The **Admin** has system-wide oversight including user management and analytics. JWT generation is an `<<include>>` dependency for both Login and Register, ensuring every authenticated action carries a token. Booking an appointment `<<include>>`s doctor search and patient verification — demonstrating inter-service calls via OpenFeign."**

### 7.4 Key Talking Points

- ✅ **Separation of concerns** — Each actor has a clearly defined boundary of operations
- ✅ **`<<include>>` relationships** — Mandatory dependencies (JWT generation, doctor/patient lookup)
- ✅ **`<<extend>>` relationships** — Optional extensions (prescription extends medical record creation)
- ✅ **Pharmacist independence** — No dependency on appointment flow; sales can be standalone
- ✅ **Admin's cross-cutting access** — Monitors analytics across all microservices

---

## 8. Data Flow Diagrams (DFD)

### 8.1 DFD Level 0 — Context Diagram

```mermaid
graph LR
    P["🤒 Patient"]
    D["👨‍⚕️ Doctor"]
    A["🛡️ Admin"]
    PH["💊 Pharmacist"]

    SYSTEM["🏥 PulseCare<br/>Hospital Management<br/>System"]

    P -- "Registration Data<br/>Appointment Request<br/>File Upload" --> SYSTEM
    SYSTEM -- "JWT Token<br/>Appointment Confirmation<br/>Prescriptions<br/>Medical Reports" --> P

    D -- "Login Credentials<br/>Medical Records<br/>Prescriptions" --> SYSTEM
    SYSTEM -- "JWT Token<br/>Patient Data<br/>Appointment List<br/>Analytics" --> D

    A -- "Login Credentials<br/>Management Commands" --> SYSTEM
    SYSTEM -- "JWT Token<br/>User List<br/>System Analytics" --> A

    PH -- "Login Credentials<br/>Medicine Data<br/>Inventory Updates<br/>Sale Data" --> SYSTEM
    SYSTEM -- "JWT Token<br/>Medicine Catalog<br/>Sales Reports" --> PH

    style SYSTEM fill:#667EEA,stroke:#333,color:#fff,stroke-width:3px
    style P fill:#38A169,stroke:#333,color:#fff
    style D fill:#3182CE,stroke:#333,color:#fff
    style A fill:#E53E3E,stroke:#333,color:#fff
    style PH fill:#D69E2E,stroke:#333,color:#000
```

### 8.2 DFD Level 1 — Detailed System Breakdown

```mermaid
graph TB
    %% ── External Entities ──
    P["🤒 Patient"]
    D["👨‍⚕️ Doctor"]
    A["🛡️ Admin"]
    PH["💊 Pharmacist"]

    %% ── Processes ──
    P1(("1.0<br/>API<br/>Gateway"))
    P2(("2.0<br/>User<br/>Authentication"))
    P3(("3.0<br/>Profile<br/>Management"))
    P4(("4.0<br/>Appointment<br/>Management"))
    P5(("5.0<br/>Prescription<br/>Management"))
    P6(("6.0<br/>Pharmacy<br/>Operations"))
    P7(("7.0<br/>Media<br/>Management"))

    %% ── Data Stores ──
    DS1[("D1: userdb")]
    DS2[("D2: profiledb")]
    DS3[("D3: appointmentdb")]
    DS4[("D4: pharmacydb")]
    DS5[("D5: mediadb")]

    %% ── External → Gateway ──
    P -- "Registration / Login / Requests" --> P1
    D -- "Login / Medical Data" --> P1
    A -- "Login / Admin Commands" --> P1
    PH -- "Login / Pharmacy Data" --> P1

    %% ── Gateway → Services ──
    P1 -- "Auth Requests" --> P2
    P1 -- "Profile Requests" --> P3
    P1 -- "Appointment Requests" --> P4
    P1 -- "Prescription Requests" --> P5
    P1 -- "Pharmacy Requests" --> P6
    P1 -- "File Upload/Download" --> P7

    %% ── Responses back through Gateway ──
    P2 -- "JWT Token" --> P1
    P3 -- "Profile Data" --> P1
    P4 -- "Appointment Data" --> P1
    P5 -- "Prescription Data" --> P1
    P6 -- "Medicine/Sale Data" --> P1
    P7 -- "File Data" --> P1

    P1 -- "Responses" --> P
    P1 -- "Responses" --> D
    P1 -- "Responses" --> A
    P1 -- "Responses" --> PH

    %% ── Service ↔ Database ──
    P2 <--> DS1
    P3 <--> DS2
    P4 <--> DS3
    P5 <--> DS3
    P6 <--> DS4
    P7 <--> DS5

    %% ── Inter-Service Flows ──
    P2 -. "Create Profile<br/>(OpenFeign)" .-> P3
    P4 -. "Validate Doctor/Patient<br/>(OpenFeign)" .-> P3
    P5 -. "Validate Doctor/Patient<br/>(OpenFeign)" .-> P3

    style P1 fill:#FF6B6B,stroke:#333,color:#fff
    style P2 fill:#96CEB4,stroke:#333,color:#000
    style P3 fill:#FFEAA7,stroke:#333,color:#000
    style P4 fill:#DDA0DD,stroke:#333,color:#000
    style P5 fill:#DDA0DD,stroke:#333,color:#000
    style P6 fill:#98D8C8,stroke:#333,color:#000
    style P7 fill:#F7DC6F,stroke:#333,color:#000
```

### 8.3 DFD Level 1 — PlantUML

```plantuml
@startuml PulseCare_DFD_Level1

' ── External Entities ──
actor "Patient" as P
actor "Doctor" as D
actor "Admin" as A
actor "Pharmacist" as PH

' ── Processes ──
usecase "1.0\nAPI Gateway\n(JWT Validation)" as P1
usecase "2.0\nUser\nAuthentication" as P2
usecase "3.0\nProfile\nManagement" as P3
usecase "4.0\nAppointment\nManagement" as P4
usecase "5.0\nPrescription\nManagement" as P5
usecase "6.0\nPharmacy\nOperations" as P6
usecase "7.0\nMedia\nManagement" as P7

' ── Data Stores ──
database "D1: userdb" as DS1
database "D2: profiledb" as DS2
database "D3: appointmentdb" as DS3
database "D4: pharmacydb" as DS4
database "D5: mediadb" as DS5

' ── Flows ──
P --> P1 : Registration / Login
D --> P1 : Login / Records
A --> P1 : Admin Commands
PH --> P1 : Pharmacy Data

P1 --> P2 : Auth Request
P1 --> P3 : Profile CRUD
P1 --> P4 : Appointment CRUD
P1 --> P5 : Prescription CRUD
P1 --> P6 : Medicine / Sale
P1 --> P7 : Upload / Download

P2 <--> DS1
P3 <--> DS2
P4 <--> DS3
P5 <--> DS3
P6 <--> DS4
P7 <--> DS5

P2 ..> P3 : Create Profile (Feign)
P4 ..> P3 : Validate Doctor/Patient (Feign)

P1 --> P : JWT + Response
P1 --> D : JWT + Response
P1 --> A : JWT + Response
P1 --> PH : JWT + Response

@enduml
```

### 8.4 Detailed Process Flows

#### 8.4.1 Registration Flow

```mermaid
sequenceDiagram
    autonumber
    actor Patient
    participant GW as API Gateway
    participant UMS as UserMS
    participant PMS as ProfileMS
    participant DB1 as userdb
    participant DB2 as profiledb

    Patient->>GW: POST /user/register {name, email, password, role}
    Note over GW: Bypass JWT (public route)
    GW->>UMS: Forward with X-Secret-Key
    UMS->>UMS: Validate input & hash password (BCrypt)
    UMS->>DB1: Save User entity
    DB1-->>UMS: User saved (id=2)

    alt role == DOCTOR
        UMS->>PMS: OpenFeign: POST /profile/doctor/add
        PMS->>DB2: Save Doctor entity
        DB2-->>PMS: Doctor saved (id=1)
        PMS-->>UMS: Return profileId=1
    else role == PATIENT
        UMS->>PMS: OpenFeign: POST /profile/patient/add
        PMS->>DB2: Save Patient entity
        DB2-->>PMS: Patient saved (id=1)
        PMS-->>UMS: Return profileId=1
    end

    UMS->>DB1: Update User.profileId
    UMS->>UMS: Generate JWT
    UMS-->>GW: {token, userDTO}
    GW-->>Patient: 200 OK + JWT Token
```

#### 8.4.2 Appointment & Prescription Flow

```mermaid
sequenceDiagram
    autonumber
    actor Patient
    actor Doctor
    participant GW as API Gateway
    participant AMS as AppointmentMS
    participant PMS as ProfileMS
    participant DB as appointmentdb

    Patient->>GW: POST /appointment/book {doctorId, reason, time}
    GW->>GW: Validate JWT
    GW->>AMS: Forward with X-Secret-Key
    AMS->>PMS: OpenFeign: doctorExists(doctorId)?
    PMS-->>AMS: true
    AMS->>PMS: OpenFeign: patientExists(patientId)?
    PMS-->>AMS: true
    AMS->>DB: Save Appointment (status=SCHEDULED)
    DB-->>AMS: Appointment saved
    AMS-->>Patient: 201 Created

    Note over Doctor: During Consultation
    Doctor->>GW: POST /appointment/record/add {symptoms, diagnosis, tests}
    GW->>AMS: Forward
    AMS->>DB: Save ApRecord (1:1 with Appointment)
    AMS-->>Doctor: Record created

    Doctor->>GW: POST /prescription/add {medicines[], notes}
    GW->>AMS: Forward
    AMS->>DB: Save Prescription (1:1 with Appointment)
    AMS->>DB: Save Medicine[] (M:1 with Prescription)
    AMS-->>Doctor: Prescription created

    Doctor->>GW: PUT /appointment/complete/{id}
    GW->>AMS: Forward
    AMS->>DB: Update status → COMPLETED
    AMS-->>Doctor: Appointment completed
```

#### 8.4.3 Pharmacy Sale Flow

```mermaid
sequenceDiagram
    autonumber
    actor Pharmacist
    participant GW as API Gateway
    participant PHMS as PharmacyMS
    participant DB as pharmacydb

    Pharmacist->>GW: POST /sale/create {prescriptionId, items[]}
    GW->>GW: Validate JWT
    GW->>PHMS: Forward with X-Secret-Key

    loop For each SaleItem
        PHMS->>DB: Validate Medicine exists
        PHMS->>DB: Check Inventory (batch, quantity, expiry)
        PHMS->>DB: Deduct inventory quantity
        PHMS->>DB: Update Medicine.stock
    end

    PHMS->>DB: Save Sale {totalAmount, saleDate}
    PHMS->>DB: Save SaleItem[] (M:1 with Sale)
    PHMS-->>GW: Sale processed
    GW-->>Pharmacist: 201 Created + Sale details
```

### 8.5 Interview Explanation — DFD

> **"The Level 0 DFD positions PulseCare as a black box receiving inputs from four actors and producing outputs — tokens, confirmations, and data. In the Level 1 decomposition, Process 1.0 (API Gateway) acts as the single entry point performing JWT validation before routing to downstream services. The key inter-process flows use OpenFeign: Process 2.0 (UserMS) creates profiles in Process 3.0 (ProfileMS) during registration, and Process 4.0 (AppointmentMS) validates doctor/patient existence against Process 3.0 before booking. Each process has its own dedicated data store, implementing the Database-per-Service pattern. The sequence diagrams show the exact HTTP call chain — for example, registration involves a synchronous Feign call from UserMS to ProfileMS to create the profile, then UserMS updates its own `profileId` field — this is eventual consistency without distributed transactions."**

### 8.6 Key Talking Points

- ✅ **Single entry point** — All external traffic enters through Process 1.0 (API Gateway)
- ✅ **JWT bypass** — `/user/login` and `/user/register` skip token validation
- ✅ **OpenFeign inter-process communication** — Synchronous REST calls between bounded contexts
- ✅ **Database-per-service** — 5 independent MySQL databases, no shared schema
- ✅ **Appointment lifecycle** — `SCHEDULED → COMPLETED/CANCELLED` state machine
- ✅ **Inventory management** — Stock deduction happens atomically within PharmacyMS during sale processing

---

## 9. Entity Relationship Diagram (ER)

### 9.1 Complete ER Diagram — Mermaid (Crow's Foot Notation)

```mermaid
erDiagram
    %% ══════════════════════════════════════════
    %% DOMAIN A: USER MANAGEMENT (userdb)
    %% ══════════════════════════════════════════

    USER {
        Long id PK
        String name "NOT NULL"
        String email "UNIQUE, NOT NULL"
        String password "NOT NULL (BCrypt)"
        Enum role "ADMIN | DOCTOR | PATIENT"
        Long profileId "Soft FK to Doctor/Patient"
    }

    %% ══════════════════════════════════════════
    %% DOMAIN B: PROFILE MANAGEMENT (profiledb)
    %% ══════════════════════════════════════════

    DOCTOR {
        Long id PK
        String name "NOT NULL"
        String email "UNIQUE, NOT NULL"
        LocalDate dob
        String phone
        String address
        String licenseNo "UNIQUE"
        String specialization
        String department
        Integer totalExp "Years"
    }

    PATIENT {
        Long id PK
        String name "NOT NULL"
        String email "UNIQUE, NOT NULL"
        LocalDate dob
        String phone
        String address
        String aadharNo "UNIQUE"
        Enum bloodGroup "A+ A- B+ B- AB+ AB- O+ O-"
        String allergies
        String chronicDisease
    }

    %% ══════════════════════════════════════════
    %% DOMAIN C: APPOINTMENT (appointmentdb)
    %% ══════════════════════════════════════════

    APPOINTMENT {
        Long id PK
        Long patientId "Soft FK to Patient"
        Long doctorId "Soft FK to Doctor"
        LocalDateTime appointmentTime
        Enum status "SCHEDULED | CANCELLED | COMPLETED"
        String reason "Patient's reason"
        String notes "Doctor's notes"
    }

    AP_RECORD {
        Long id PK
        Long patientId "Soft FK to Patient"
        Long doctorId "Soft FK to Doctor"
        Long appointment_id FK "UNIQUE (1:1)"
        String symptoms "CSV list"
        String diagnosis
        String tests "CSV list"
        String notes
        String referral
        LocalDate followUpDate
        LocalDateTime createdAt
    }

    PRESCRIPTION {
        Long id PK
        Long patientId "Soft FK to Patient"
        Long doctorId "Soft FK to Doctor"
        Long appointment_id FK "UNIQUE (1:1)"
        LocalDate prescriptionDate
        String notes
    }

    PRESCRIPTION_MEDICINE {
        Long id PK
        Long prescription_id FK
        String name
        Long medicineId "Soft FK to Pharmacy Medicine"
        String dosage
        String frequency "e.g. 1-0-1"
        Integer duration "Days"
        String route "Oral | IV | Topical"
        String type "Tablet | Syrup | Injection"
        String instructions
    }

    %% ══════════════════════════════════════════
    %% DOMAIN D: PHARMACY (pharmacydb)
    %% ══════════════════════════════════════════

    PHARMACY_MEDICINE {
        Long id PK
        String name
        String dosage
        Enum category "ANTIBIOTIC | ANALGESIC | etc."
        Enum type "TABLET | CAPSULE | SYRUP | etc."
        String manufacturer
        Integer unitPrice
        Integer stock "Current quantity"
        LocalDateTime createdAt
    }

    MEDICINE_INVENTORY {
        Long id PK
        Long medicine_id FK "NOT NULL"
        String batchNo "NOT NULL (Unique with medicine_id)"
        Integer quantity "NOT NULL"
        LocalDate expiryDate "NOT NULL"
        LocalDate addedDate "NOT NULL"
        Integer initialQuantity "NOT NULL"
        Enum status "ACTIVE | EXPIRED | SOLD_OUT"
    }

    SALE {
        Long id PK
        Long prescriptionId "Soft FK to Prescription"
        LocalDateTime saleDate "NOT NULL"
        LocalDateTime updatedDate
        Double totalAmount
    }

    SALE_ITEM {
        Long id PK
        Long sale_id FK "NOT NULL"
        Long medicine_id FK "NOT NULL"
        String batchNo
        Integer quantity "NOT NULL"
        Double unitPrice
    }

    %% ══════════════════════════════════════════
    %% DOMAIN E: MEDIA (mediadb)
    %% ══════════════════════════════════════════

    MEDIA_FILE {
        Long id PK
        String name
        String type "MIME type"
        Long size "Bytes"
        Blob data "Binary content"
        Enum storage "DB | S3 | GC | AC"
        LocalDateTime createdAt
    }

    %% ══════════════════════════════════════════
    %% RELATIONSHIPS
    %% ══════════════════════════════════════════

    %% User → Profile (Cross-service soft FK)
    USER ||--o| DOCTOR : "profileId (when role=DOCTOR)"
    USER ||--o| PATIENT : "profileId (when role=PATIENT)"

    %% Appointment Domain
    APPOINTMENT ||--o| AP_RECORD : "1:1 appointment_id"
    APPOINTMENT ||--o| PRESCRIPTION : "1:1 appointment_id"
    PRESCRIPTION ||--|{ PRESCRIPTION_MEDICINE : "1:M prescription_id"

    %% Pharmacy Domain
    PHARMACY_MEDICINE ||--|{ MEDICINE_INVENTORY : "1:M medicine_id"
    SALE ||--|{ SALE_ITEM : "1:M sale_id"
    PHARMACY_MEDICINE ||--|{ SALE_ITEM : "1:M medicine_id"

    %% Cross-service soft references (no DB-level FK)
    DOCTOR ||--o{ APPOINTMENT : "doctorId (soft)"
    PATIENT ||--o{ APPOINTMENT : "patientId (soft)"
    PRESCRIPTION ||--o| SALE : "prescriptionId (soft)"
```

### 9.2 ER Diagram — PlantUML

```plantuml
@startuml PulseCare_ER_Diagram
skinparam linetype ortho
skinparam packageStyle rectangle

' ══════════════════════════════════════════
' DOMAIN A: userdb
' ══════════════════════════════════════════
package "userdb" #E8F5E9 {
    entity "USER" as USER {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        * name : VARCHAR(255) <<NOT NULL>>
        * email : VARCHAR(255) <<UNIQUE, NOT NULL>>
        * password : VARCHAR(255) <<NOT NULL>>
        * role : ENUM('ADMIN','DOCTOR','PATIENT')
        profileId : BIGINT
    }
}

' ══════════════════════════════════════════
' DOMAIN B: profiledb
' ══════════════════════════════════════════
package "profiledb" #FFF3E0 {
    entity "DOCTOR" as DOCTOR {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        * name : VARCHAR(255) <<NOT NULL>>
        * email : VARCHAR(255) <<UNIQUE, NOT NULL>>
        dob : DATE
        phone : VARCHAR(15)
        address : VARCHAR(500)
        licenseNo : VARCHAR(50) <<UNIQUE>>
        specialization : VARCHAR(100)
        department : VARCHAR(100)
        totalExp : INT
    }

    entity "PATIENT" as PATIENT {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        * name : VARCHAR(255) <<NOT NULL>>
        * email : VARCHAR(255) <<UNIQUE, NOT NULL>>
        dob : DATE
        phone : VARCHAR(15)
        address : VARCHAR(500)
        aadharNo : VARCHAR(20) <<UNIQUE>>
        bloodGroup : ENUM('A_POSITIVE','A_NEGATIVE',...)
        allergies : VARCHAR(500)
        chronicDisease : VARCHAR(500)
    }
}

' ══════════════════════════════════════════
' DOMAIN C: appointmentdb
' ══════════════════════════════════════════
package "appointmentdb" #F3E5F5 {
    entity "APPOINTMENT" as APPT {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        patientId : BIGINT
        doctorId : BIGINT
        appointmentTime : DATETIME
        * status : ENUM('SCHEDULED','CANCELLED','COMPLETED')
        reason : VARCHAR(500)
        notes : VARCHAR(1000)
    }

    entity "AP_RECORD" as AREC {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        patientId : BIGINT
        doctorId : BIGINT
        * appointment_id : BIGINT <<FK, UNIQUE>>
        symptoms : TEXT
        diagnosis : VARCHAR(500)
        tests : TEXT
        notes : TEXT
        referral : VARCHAR(255)
        followUpDate : DATE
        createdAt : DATETIME
    }

    entity "PRESCRIPTION" as RX {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        patientId : BIGINT
        doctorId : BIGINT
        * appointment_id : BIGINT <<FK, UNIQUE>>
        prescriptionDate : DATE
        notes : VARCHAR(1000)
    }

    entity "MEDICINE\n(PrescriptionMedicine)" as PMED {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        * prescription_id : BIGINT <<FK>>
        name : VARCHAR(255)
        medicineId : BIGINT
        dosage : VARCHAR(50)
        frequency : VARCHAR(20)
        duration : INT
        route : VARCHAR(50)
        type : VARCHAR(50)
        instructions : VARCHAR(500)
    }

    APPT ||--o| AREC : "appointment_id"
    APPT ||--o| RX : "appointment_id"
    RX ||--|{ PMED : "prescription_id"
}

' ══════════════════════════════════════════
' DOMAIN D: pharmacydb
' ══════════════════════════════════════════
package "pharmacydb" #E0F7FA {
    entity "MEDICINE" as PHMED {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        name : VARCHAR(255)
        dosage : VARCHAR(50)
        category : ENUM('ANTIBIOTIC','ANALGESIC',...)
        type : ENUM('TABLET','CAPSULE','SYRUP',...)
        manufacturer : VARCHAR(255)
        unitPrice : INT
        stock : INT
        createdAt : DATETIME
    }

    entity "MEDICINE_INVENTORY" as INV {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        * medicine_id : BIGINT <<FK, NOT NULL>>
        * batchNo : VARCHAR(50) <<NOT NULL>>
        * quantity : INT <<NOT NULL>>
        * expiryDate : DATE <<NOT NULL>>
        * addedDate : DATE <<NOT NULL>>
        * initialQuantity : INT <<NOT NULL>>
        * status : ENUM('ACTIVE','EXPIRED','SOLD_OUT')
    }

    entity "SALE" as SALE {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        prescriptionId : BIGINT
        * saleDate : DATETIME <<NOT NULL>>
        updatedDate : DATETIME
        totalAmount : DOUBLE
    }

    entity "SALE_ITEM" as SI {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        * sale_id : BIGINT <<FK, NOT NULL>>
        * medicine_id : BIGINT <<FK, NOT NULL>>
        batchNo : VARCHAR(50)
        * quantity : INT <<NOT NULL>>
        unitPrice : DOUBLE
    }

    PHMED ||--|{ INV : "medicine_id"
    SALE ||--|{ SI : "sale_id"
    PHMED ||--|{ SI : "medicine_id"
}

' ══════════════════════════════════════════
' DOMAIN E: mediadb
' ══════════════════════════════════════════
package "mediadb" #FFFDE7 {
    entity "MEDIA_FILE" as MF {
        * id : BIGINT <<PK, AUTO_INCREMENT>>
        --
        name : VARCHAR(255)
        type : VARCHAR(100)
        size : BIGINT
        data : LONGBLOB
        storage : ENUM('DB','S3','GC','AC')
        createdAt : DATETIME
    }
}

' ══════════════════════════════════════════
' CROSS-SERVICE SOFT REFERENCES
' ══════════════════════════════════════════
USER ||..o| DOCTOR : "profileId (soft)"
USER ||..o| PATIENT : "profileId (soft)"
DOCTOR ||..o{ APPT : "doctorId (soft)"
PATIENT ||..o{ APPT : "patientId (soft)"
RX ||..o| SALE : "prescriptionId (soft)"

@enduml
```

### 9.3 ER Diagram — Detailed per Microservice

#### A. User Management Domain (userdb)

```mermaid
erDiagram
    USER {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR name "NOT NULL"
        VARCHAR email "UNIQUE, NOT NULL"
        VARCHAR password "NOT NULL, BCrypt hashed"
        ENUM role "ADMIN | DOCTOR | PATIENT"
        BIGINT profileId "References Doctor.id or Patient.id"
    }
```

| Column    | Type         | Constraint         | Notes                              |
|-----------|--------------|--------------------|------------------------------------|
| id        | BIGINT       | PK, AUTO_INCREMENT | Surrogate primary key              |
| name      | VARCHAR(255) | NOT NULL           | User's full name                   |
| email     | VARCHAR(255) | UNIQUE, NOT NULL   | Login credential, enforced unique  |
| password  | VARCHAR(255) | NOT NULL           | BCrypt-encoded ($2a$10$...)        |
| role      | ENUM         | —                  | Discriminator for profile type     |
| profileId | BIGINT       | —                  | Soft FK → Doctor.id or Patient.id  |

#### B. Profile Domain (profiledb)

```mermaid
erDiagram
    DOCTOR {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR name "NOT NULL"
        VARCHAR email "UNIQUE, NOT NULL"
        DATE dob
        VARCHAR phone
        VARCHAR address
        VARCHAR licenseNo "UNIQUE"
        VARCHAR specialization
        VARCHAR department
        INT totalExp "Years of experience"
    }

    PATIENT {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR name "NOT NULL"
        VARCHAR email "UNIQUE, NOT NULL"
        DATE dob
        VARCHAR phone
        VARCHAR address
        VARCHAR aadharNo "UNIQUE"
        ENUM bloodGroup "8 blood types"
        VARCHAR allergies
        VARCHAR chronicDisease
    }
```

#### C. Appointment Domain (appointmentdb)

```mermaid
erDiagram
    APPOINTMENT ||--o| AP_RECORD : "1:1"
    APPOINTMENT ||--o| PRESCRIPTION : "1:1"
    PRESCRIPTION ||--|{ MEDICINE : "1:M"

    APPOINTMENT {
        BIGINT id PK
        BIGINT patientId "Soft FK"
        BIGINT doctorId "Soft FK"
        DATETIME appointmentTime
        ENUM status "SCHEDULED | CANCELLED | COMPLETED"
        VARCHAR reason
        VARCHAR notes
    }

    AP_RECORD {
        BIGINT id PK
        BIGINT patientId "Soft FK"
        BIGINT doctorId "Soft FK"
        BIGINT appointment_id FK "UNIQUE"
        TEXT symptoms "CSV → List conversion"
        VARCHAR diagnosis
        TEXT tests "CSV → List conversion"
        TEXT notes
        VARCHAR referral
        DATE followUpDate
        DATETIME createdAt
    }

    PRESCRIPTION {
        BIGINT id PK
        BIGINT patientId "Soft FK"
        BIGINT doctorId "Soft FK"
        BIGINT appointment_id FK "UNIQUE"
        DATE prescriptionDate
        VARCHAR notes
    }

    MEDICINE {
        BIGINT id PK
        BIGINT prescription_id FK
        VARCHAR name
        BIGINT medicineId "Soft FK to Pharmacy"
        VARCHAR dosage
        VARCHAR frequency
        INT duration
        VARCHAR route
        VARCHAR type
        VARCHAR instructions
    }
```

#### D. Pharmacy Domain (pharmacydb)

```mermaid
erDiagram
    MEDICINE ||--|{ MEDICINE_INVENTORY : "1:M"
    SALE ||--|{ SALE_ITEM : "1:M"
    MEDICINE ||--|{ SALE_ITEM : "1:M"

    MEDICINE {
        BIGINT id PK
        VARCHAR name
        VARCHAR dosage
        ENUM category "MedicineCategory"
        ENUM type "MedicineType"
        VARCHAR manufacturer
        INT unitPrice
        INT stock "Current quantity"
        DATETIME createdAt
    }

    MEDICINE_INVENTORY {
        BIGINT id PK
        BIGINT medicine_id FK "NOT NULL"
        VARCHAR batchNo "NOT NULL, UK with medicine_id"
        INT quantity "NOT NULL"
        DATE expiryDate "NOT NULL"
        DATE addedDate "NOT NULL"
        INT initialQuantity "NOT NULL"
        ENUM status "ACTIVE | EXPIRED | SOLD_OUT"
    }

    SALE {
        BIGINT id PK
        BIGINT prescriptionId "Soft FK"
        DATETIME saleDate "NOT NULL, default NOW"
        DATETIME updatedDate
        DOUBLE totalAmount "Default 0.0"
    }

    SALE_ITEM {
        BIGINT id PK
        BIGINT sale_id FK "NOT NULL"
        BIGINT medicine_id FK "NOT NULL"
        VARCHAR batchNo
        INT quantity "NOT NULL"
        DOUBLE unitPrice
    }
```

#### E. Media Domain (mediadb)

```mermaid
erDiagram
    MEDIA_FILE {
        BIGINT id PK
        VARCHAR name
        VARCHAR type "MIME type"
        BIGINT size "Bytes"
        LONGBLOB data "Binary content"
        ENUM storage "DB | S3 | GC | AC"
        DATETIME createdAt "Auto-generated"
    }
```

### 9.4 Relationship Summary Table

| Relationship                           | Type  | Cardinality | FK Location           | Constraint             |
|----------------------------------------|-------|-------------|----------------------|------------------------|
| User → Doctor                          | Soft  | 1:0..1      | User.profileId       | No DB FK (cross-service) |
| User → Patient                         | Soft  | 1:0..1      | User.profileId       | No DB FK (cross-service) |
| Appointment → ApRecord                 | Hard  | 1:0..1      | ApRecord.appointment_id | UNIQUE constraint     |
| Appointment → Prescription             | Hard  | 1:0..1      | Prescription.appointment_id | UNIQUE constraint |
| Prescription → PrescriptionMedicine    | Hard  | 1:M         | Medicine.prescription_id | FK NOT NULL           |
| Medicine → MedicineInventory           | Hard  | 1:M         | Inventory.medicine_id | FK NOT NULL            |
| Sale → SaleItem                        | Hard  | 1:M         | SaleItem.sale_id      | FK NOT NULL            |
| Medicine → SaleItem                    | Hard  | 1:M         | SaleItem.medicine_id  | FK NOT NULL            |
| Prescription → Sale                    | Soft  | 1:0..1      | Sale.prescriptionId   | No DB FK (cross-service) |
| Doctor → Appointment                   | Soft  | 1:M         | Appointment.doctorId  | No DB FK (cross-service) |
| Patient → Appointment                  | Soft  | 1:M         | Appointment.patientId | No DB FK (cross-service) |

### 9.5 Interview Explanation — ER Diagram

> **"The ER design follows the Database-per-Service pattern with five isolated schemas. Within each schema, we use JPA's `@OneToOne` and `@ManyToOne` annotations for hard foreign keys — for example, `ApRecord` references `Appointment` via `appointment_id` with a UNIQUE constraint enforcing 1:1 cardinality. Across service boundaries, we use soft references (plain BIGINT columns without DB-level FK constraints) — `User.profileId` references either `Doctor.id` or `Patient.id` depending on the role discriminator. This is a deliberate trade-off: we sacrifice referential integrity at the database level to gain service independence and autonomous deployability. The `MedicineInventory` table has a composite unique constraint on `(medicine_id, batchNo)` to prevent duplicate batch entries for the same medicine. The `@Lob` annotation on `MediaFile.data` maps to `LONGBLOB`, storing binary files directly in MySQL (with future extensibility to S3/GC/AC via the `Storage` enum — this is an Adapter pattern preparation)."**

### 9.6 Key Talking Points

- ✅ **Hard FK vs Soft FK** — Intra-service: JPA-managed FK constraints. Inter-service: ID-based soft references
- ✅ **1:1 via UNIQUE FK** — `appointment_id` in ApRecord and Prescription has a UNIQUE constraint
- ✅ **1:M via @ManyToOne** — Medicine → Prescription (owning side carries the FK)
- ✅ **Composite Unique Key** — `(medicine_id, batchNo)` in MedicineInventory
- ✅ **Enum-based columns** — `role`, `status`, `bloodGroup`, `category`, `type`, `storage` — stored as `VARCHAR` via `EnumType.STRING`
- ✅ **BCrypt password** — Never stored in plain text, uses Spring Security's `BCryptPasswordEncoder`
- ✅ **CSV to List conversion** — `symptoms` and `tests` stored as CSV strings, converted via `StringListConverter` utility
- ✅ **@PrePersist defaults** — `Appointment.status` defaults to `SCHEDULED`, `Sale.saleDate` defaults to `NOW()`
- ✅ **@CreationTimestamp** — `MediaFile.createdAt` auto-populated by Hibernate

---

## 10. Database Design Justification

### 10.1 Why Database-per-Service?

| Factor                  | Shared DB                    | Database-per-Service ✅       |
|-------------------------|------------------------------|-------------------------------|
| **Coupling**            | Tight (schema changes ripple)| Loose (independent schemas)   |
| **Scalability**         | Vertical only                | Horizontal per service        |
| **Technology Freedom**  | Locked to one RDBMS          | Can mix MySQL, MongoDB, etc.  |
| **Deployment**          | Coordinated releases         | Independent deployment        |
| **Data Isolation**      | Risk of cross-read           | Full isolation (HIPAA)        |

### 10.2 Why Soft Foreign Keys?

```
┌─────────────────────────────────────────────────────────────┐
│                    TRADITIONAL MONOLITH                      │
│  User ──FK──> Doctor      (Hard FK, same database)          │
│  Appointment ──FK──> Doctor (Hard FK, same database)        │
│                                                             │
│  Problem: Cannot deploy services independently              │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                PulseCare MICROSERVICES                       │
│  User.profileId = 1   (Soft reference to Doctor.id=1)       │
│  Appointment.doctorId = 1 (Validated via OpenFeign call)    │
│                                                             │
│  Benefit: Services own their data, deploy independently     │
│  Trade-off: Referential integrity enforced at application   │
│             layer via Feign validation calls                 │
└─────────────────────────────────────────────────────────────┘
```

### 10.3 Why Separate Medicine Entities?

| Aspect         | PrescriptionMedicine (AppointmentMS)     | Medicine (PharmacyMS)                |
|----------------|------------------------------------------|--------------------------------------|
| **Purpose**    | What doctor prescribed                   | What pharmacy stocks                 |
| **Attributes** | dosage, frequency, duration, route       | unitPrice, stock, manufacturer       |
| **Lifecycle**  | Immutable after prescription creation    | Mutable (stock changes with sales)   |
| **Context**    | Clinical / Medical                       | Commercial / Inventory               |

> This is a textbook example of **Domain-Driven Design** — the same real-world concept has different representations in different bounded contexts.

---

## 11. Inter-Service Communication

### 11.1 Communication Map

```mermaid
graph LR
    subgraph "Synchronous Communication (OpenFeign)"
        UMS["UserMS"] -->|"addDoctorProfile()"| PMS["ProfileMS"]
        UMS -->|"addPatientProfile()"| PMS
        AMS["AppointmentMS"] -->|"doctorExists()"| PMS
        AMS -->|"patientExists()"| PMS
        AMS -->|"getPatientById()"| PMS
        AMS -->|"getDoctorById()"| PMS
        AMS -->|"getDoctorsByIds()"| PMS
    end

    subgraph "Gateway Routing"
        GW["API Gateway"] -->|"Route"| UMS
        GW -->|"Route"| PMS
        GW -->|"Route"| AMS
        GW -->|"Route"| PHMS["PharmacyMS"]
        GW -->|"Route"| MMS["MediaMS"]
    end

    subgraph "Service Discovery"
        UMS -.->|"Register"| EUR["Eureka"]
        PMS -.->|"Register"| EUR
        AMS -.->|"Register"| EUR
        PHMS -.->|"Register"| EUR
        MMS -.->|"Register"| EUR
        GW -.->|"Discover"| EUR
    end

    style GW fill:#FF6B6B,stroke:#333,color:#fff
    style EUR fill:#4ECDC4,stroke:#333,color:#fff
```

### 11.2 Feign Client Contract Summary

| Source Service    | Target Service | Method                          | Purpose                        |
|-------------------|----------------|--------------------------------|--------------------------------|
| UserMS            | ProfileMS      | `addDoctorProfile(UserDTO)`    | Create doctor profile on registration |
| UserMS            | ProfileMS      | `addPatientProfile(UserDTO)`   | Create patient profile on registration |
| AppointmentMS     | ProfileMS      | `doctorExists(Long)`           | Validate doctor before booking |
| AppointmentMS     | ProfileMS      | `patientExists(Long)`          | Validate patient before booking |
| AppointmentMS     | ProfileMS      | `getPatientById(Long)`         | Fetch patient details for records |
| AppointmentMS     | ProfileMS      | `getDoctorById(Long)`          | Fetch doctor details for display |
| AppointmentMS     | ProfileMS      | `getDoctorsByIds(List<Long>)`  | Batch doctor name lookup        |

---

## 12. Security Architecture

### 12.1 JWT Authentication Flow

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant GW as API Gateway
    participant TF as TokenFilter
    participant UMS as UserMS
    participant JWT as JwtUtil
    participant SVC as Target Service

    %% Login Flow
    rect rgb(232, 245, 233)
        Note over Client,JWT: Login Flow (No JWT Required)
        Client->>GW: POST /user/login {email, password}
        GW->>TF: Check path
        TF->>TF: Path matches /user/login → BYPASS
        TF->>GW: Add X-Secret-Key header
        GW->>UMS: Forward request
        UMS->>UMS: Validate credentials (BCrypt)
        UMS->>JWT: generateToken(email, role)
        JWT-->>UMS: JWT string
        UMS-->>Client: {token: "eyJhbG..."}
    end

    %% Authenticated Request
    rect rgb(243, 229, 245)
        Note over Client,SVC: Authenticated Request
        Client->>GW: GET /appointment/list<br/>Authorization: Bearer eyJhbG...
        GW->>TF: Check Authorization header
        TF->>TF: Extract token (substring after "Bearer ")
        TF->>TF: Jwts.parser().setSigningKey(SECRET)
        alt Token Valid
            TF->>GW: Add X-Secret-Key header
            GW->>SVC: Forward request
            SVC->>SVC: Validate X-Secret-Key
            SVC-->>Client: 200 OK + Data
        else Token Invalid/Expired
            TF-->>Client: 401 Unauthorized
        end
    end
```

### 12.2 Security Layers

| Layer           | Implementation                                     | Purpose                          |
|-----------------|-----------------------------------------------------|----------------------------------|
| **Gateway**     | `TokenFilter` (JWT validation)                      | Perimeter security               |
| **Service**     | `SecurityConfig` (X-Secret-Key validation)          | Service-level trust verification |
| **Password**    | `BCryptPasswordEncoder`                             | Credential hashing               |
| **Token**       | `JwtUtil` (HMAC-SHA256)                             | Stateless authentication         |
| **CORS**        | `CorsConfig` per service                            | Cross-origin request control     |

### 12.3 Route Security Matrix

| Route               | JWT Required | Role Access         |
|----------------------|:------------:|---------------------|
| `/user/register`     | ❌           | Public              |
| `/user/login`        | ❌           | Public              |
| `/profile/**`        | ✅           | DOCTOR, PATIENT     |
| `/appointment/**`    | ✅           | DOCTOR, PATIENT     |
| `/pharmacy/**`       | ✅           | PHARMACIST, ADMIN   |
| `/media/**`          | ✅           | All authenticated   |

---

## 13. Interview Preparation Guide

### 13.1 Common Interview Questions & Answers

<details>
<summary><strong>Q1: Why did you choose Microservices over Monolith?</strong></summary>

> "A Hospital Management System has naturally distinct domains — user management, clinical operations, pharmacy, and document storage. These domains have different:
> - **Scaling needs** (Appointments spike during OPD hours; Pharmacy is steady)
> - **Development velocity** (Pharmacy team can deploy independently of clinical team)
> - **Data sensitivity** (User credentials vs. medical records vs. inventory)
>
> A monolith would create tight coupling between these domains, making it impossible to scale or deploy independently. The microservices architecture allows each domain to evolve at its own pace."

</details>

<details>
<summary><strong>Q2: How do you handle inter-service communication?</strong></summary>

> "We use **synchronous communication via OpenFeign** for real-time data validation. For example, when booking an appointment, AppointmentMS calls ProfileMS to verify the doctor and patient exist. Feign was chosen over RestTemplate because:
> 1. **Declarative** — Define an interface with `@FeignClient`, Spring generates the implementation
> 2. **Eureka Integration** — Feign resolves service URLs via service name, not hardcoded URLs
> 3. **Interceptors** — `FeignClientInterceptor` propagates the `X-Secret-Key` header automatically
>
> For a production system, I would add **Circuit Breakers** (Resilience4j) to handle cascading failures."

</details>

<details>
<summary><strong>Q3: Why Database-per-Service? How do you maintain data consistency?</strong></summary>

> "Each service owns its data to ensure **bounded context integrity**. User credentials should never share a schema with pharmacy inventory. Consistency is maintained through:
> 1. **Soft foreign keys** — IDs are stored as plain BIGINT columns, validated at the application layer via Feign calls
> 2. **Synchronous Feign calls** — When UserMS creates a profile in ProfileMS, the `profileId` is returned and saved within the same request
> 3. **Idempotent operations** — Registration is idempotent (duplicate emails throw a unique constraint error)
>
> For eventual consistency scenarios, I would introduce **Saga pattern** or **event-driven architecture** with Kafka."

</details>

<details>
<summary><strong>Q4: Explain your API Gateway security design.</strong></summary>

> "The gateway implements a **two-layer security model**:
> 1. **Gateway Layer**: `TokenFilter` validates JWT on every request except `/user/login` and `/user/register`. It parses the token using HMAC-SHA256, and injects an `X-Secret-Key` header into the downstream request.
> 2. **Service Layer**: Each microservice has a `SecurityConfig` that validates the `X-Secret-Key` header — this ensures requests can only come through the gateway, preventing direct service access.
>
> This is the **Zero Trust** principle — even internal services don't trust incoming requests without the secret key."

</details>

<details>
<summary><strong>Q5: How would you improve this system for production?</strong></summary>

> "Several enhancements:
> 1. **Resilience**: Add Circuit Breakers (Resilience4j), Retry mechanisms, and Fallback methods
> 2. **Async Communication**: Replace some Feign calls with Kafka for event-driven flows (e.g., appointment notifications)
> 3. **Distributed Tracing**: Integrate Zipkin/Jaeger for request tracing across services
> 4. **Caching**: Add Redis for frequently accessed data (doctor lists, medicine catalogs)
> 5. **Containerization**: Dockerize all services, deploy on Kubernetes
> 6. **API Versioning**: Implement URL-based versioning (e.g., `/api/v1/appointment`)
> 7. **Rate Limiting**: Add rate limiting at the gateway level
> 8. **Monitoring**: Integrate Prometheus + Grafana for metrics"

</details>

### 13.2 Diagram Quick-Reference for Interviews

| Diagram Type    | What It Shows                              | When to Use in Interview                         |
|-----------------|--------------------------------------------|--------------------------------------------------|
| **Class Diagram** | Entity structure, relationships, methods | "Let me explain the domain model..."             |
| **Object Diagram** | Runtime state with real data            | "Here's a concrete example of the system..."     |
| **Use Case Diagram** | Actor interactions                    | "These are the system's functional requirements..." |
| **DFD Level 0**  | System boundary and external entities     | "At a high level, the system works like this..."  |
| **DFD Level 1**  | Internal process decomposition            | "Inside the system, data flows through these..."  |
| **ER Diagram**   | Database schema and relationships         | "The database is designed as follows..."          |
| **Sequence Diagram** | Request flow across services          | "When a user registers, this is what happens..."  |

### 13.3 Architecture Decision Records (ADRs)

| Decision                           | Rationale                                                           |
|------------------------------------|---------------------------------------------------------------------|
| Java 21                            | Latest LTS, virtual threads support, pattern matching, records     |
| Spring Boot 3                      | Jakarta EE migration, native compilation support, GraalVM ready    |
| Eureka over Consul                 | Tight Spring Cloud integration, simpler setup                      |
| Feign over RestTemplate            | Declarative, cleaner code, built-in Eureka discovery               |
| MySQL over PostgreSQL              | Team familiarity, sufficient for current scale                     |
| JWT over Session                   | Stateless, horizontally scalable, microservice-friendly            |
| BCrypt over Argon2                 | Proven security, Spring Security native support                    |
| Lombok                             | Reduces boilerplate (getters, setters, builders, constructors)     |
| Database-per-service over shared   | Bounded context integrity, independent scaling                     |
| `@Lob` for file storage            | Simple for MVP; extensible to S3 via `Storage` enum                |

---

<p align="center">
  <strong>📌 Document Version: 1.0</strong><br/>
  <em>Generated for PulseCare – Hospital Management System</em><br/>
  <em>Architecture: Microservices | Java 21 | Spring Boot 3 | Spring Cloud</em><br/>
  <br/>
  <img src="https://img.shields.io/badge/Status-Production%20Ready-brightgreen?style=flat-square" alt="Status"/>
  <img src="https://img.shields.io/badge/UML-Compliant-blue?style=flat-square" alt="UML"/>
  <img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square" alt="License"/>
</p>
