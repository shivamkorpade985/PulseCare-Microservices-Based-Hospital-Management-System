<p align="center">
  <img src="https://img.shields.io/badge/Service-PharmacyMS-FF8B94?style=for-the-badge&labelColor=c0392b" alt="PharmacyMS"/>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Spring_Cloud-2023.0.3-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring Cloud"/>
  <img src="https://img.shields.io/badge/Scheduler-@Scheduled-orange?style=for-the-badge&logo=clockify&logoColor=white" alt="Scheduler"/>
  <img src="https://img.shields.io/badge/Version-0.0.1--SNAPSHOT-c0392b?style=for-the-badge" alt="Version"/>
  <img src="https://img.shields.io/badge/License-MIT-lightgrey?style=for-the-badge" alt="MIT License"/>
</p>

<h1 align="center">💊 PharmacyMS — Pharmacy, Inventory & Sales Service</h1>

<p align="center">
  <strong>
    The pharmaceutical operations backbone of the PulseCare Hospital Management System.<br/>
    Manages the complete drug lifecycle — from catalog registration and batch-level inventory tracking
    through FEFO-ordered stock depletion and prescription-linked sales processing — including an
    automated expiry detection job that runs on a cron schedule.
  </strong>
</p>

<p align="center">
  <a href="#-overview">Overview</a> •
  <a href="#-key-features">Features</a> •
  <a href="#-architecture">Architecture</a> •
  <a href="#-domain-model">Domain Model</a> •
  <a href="#-api-reference">API Reference</a> •
  <a href="#-business-logic">Business Logic</a> •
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
- [Scheduled Tasks](#-scheduled-tasks)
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

**PharmacyMS** is the pharmaceutical domain service in the PulseCare Hospital Management System. It owns the entire drug supply chain within the hospital boundary — from the moment a medicine is registered in the catalog to the moment it is sold to a patient against a prescription.

This service addresses three distinct but tightly coupled pharmaceutical concerns:

1. **Drug Catalog Management** — maintain a definitive registry of all medicines with their clinical classification (category, type, dosage) and commercial details (manufacturer, unit price).
2. **Batch-Level Inventory Control** — track individual stock batches with expiry dates, initial quantities, consumed quantities, and stock statuses. Automatically detect and mark expired batches via a scheduled job.
3. **Sales & Prescription Fulfilment** — process sales linked to prescriptions, deplete stock using a **First-Expired-First-Out (FEFO)** strategy across batches, record which batch each sale unit came from, and compute totals.

### Position in the HMS Ecosystem

```
                ┌─────────────────────────────────────────────────────────┐
                │                  PulseCare HMS                          │
                │                                                         │
  Appointment ──▶ (prescriptionId) ──▶  PharmacyMS                       │
    Service         (cross-service          (this service)                │
                     ID reference)                                        │
                │                                                         │
                │  PharmacyMS is a self-contained domain service.         │
                │  It has no outbound Feign calls.                        │
                │  prescriptionId is stored as a bare Long —              │
                │  no cross-service lookup is performed.                  │
                └─────────────────────────────────────────────────────────┘
```

### Business Responsibilities

| Responsibility | Implementation |
|---|---|
| **Medicine catalog** | CRUD for drug entries — name, dosage, category, type, manufacturer, unit price |
| **Stock aggregation** | `Medicine.stock` field maintains a real-time aggregate of current total stock across all active batches |
| **Batch inventory** | `MedicineInventory` tracks individual purchase batches — batch number, quantity, expiry date, stock status |
| **FEFO stock depletion** | `sellStock()` queries batches ordered by `expiryDate ASC` — oldest-expiring batches are consumed first |
| **Sale processing** | `createSale()` — validates prescription uniqueness, depletes stock, persists sale header and line items atomically |
| **Expired batch detection** | `@Scheduled` job at `17:30` daily — finds all expired batches, removes their quantities from `Medicine.stock`, marks them `EXPIRED` |
| **Prescription-linked lookups** | `getSaleByPrescriptionId()` — enables cross-service retrieval of sale records by the prescription that triggered them |

---

## ✨ Key Features

| Feature | Implementation | Status |
|---|---|---|
| Medicine catalog registration with uniqueness check (name + dosage) | `MedicineServiceImpl.addMedicine()` — case-insensitive compound check | ✅ |
| Stock initialized to zero on creation | `medicineDTO.setStock(0)` before save — no phantom stock | ✅ |
| Smart update — skip uniqueness check when name/dosage unchanged | `updateMedicine()` conditional check | ✅ |
| Batch-level inventory add with stock sync | `addMedicine()` calls `medicineService.addStock()` to update aggregate | ✅ |
| Batch inventory update with delta stock sync | `updateMedicine()` computes quantity delta, calls `addStock` or `removeStock` | ✅ |
| FEFO stock depletion across multiple batches | `sellStock()` — batches sorted by `expiryDate ASC`, consumed in order | ✅ |
| Multi-batch sale tracking | `sellStock()` returns batch detail string set as `SaleItem.batchNo` | ✅ |
| INSUFFICIENT_STOCK guard after partial depletion | Post-loop `remainingQuantity > 0` check | ✅ |
| Prescription-idempotent sale creation | `existsSaleByPrescriptionId()` prevents duplicate sales | ✅ |
| `@PrePersist` defaults on sale | `saleDate = now()`, `totalAmount = 0.0` if null | ✅ |
| Batch sale item persistence | `SaleItemServiceImpl.createSaleItems()` — iterates and saves each line item | ✅ |
| Prescription-linked sale lookup | `SaleRepository.findByPrescriptionId()` | ✅ |
| Sale items by sale ID | `SaleItemRepository.findBySaleId()` | ✅ |
| Automated expired batch marking | `@Scheduled(cron = "0 30 17 * * ?")` — runs daily at 17:30 | ✅ |
| Expired stock removal from aggregate | Scheduled job calls `removeStock()` per expired batch before marking | ✅ |
| Audit-safe expiry handling | Expired batches are marked `EXPIRED`, **not deleted** — preserves history | ✅ |
| Unique constraint on (medicine_id, batch_no) | `@UniqueConstraint(name = "uk_medicine_batch")` on `medicine_inventory` | ✅ |
| Lazy fetch on all associations | `FetchType.LAZY` on all `@ManyToOne` — avoids JOIN on every load | ✅ |
| Internal gateway security | `SecurityConfig` — `X-Secret-Key` header filter chain | ✅ |
| Global structured exception handling | `ExceptionControllerAdvice` + `ErrorInfo` | ✅ |
| CORS configuration | Whitelisted origins: `3000`, `8080`, `8081` | ✅ |
| Eureka service registration | Registered as `PharmacyMS` — consumed by any future Feign client | ✅ |
| Config Server integration | Database credentials and port fetched from `config-server` | ✅ |

---

## 🏗 Architecture

### Layered Architecture

PharmacyMS follows strict horizontal layering with the addition of a **scheduled task layer** — the `MedicineInventoryServiceImpl` doubles as both the inventory service and the cron-driven expiry handler.

```mermaid
graph TB
    subgraph HTTP["HTTP Boundary"]
        MC["MedicineController<br/>/pharmacy/medicines/**"]
        MIC["MedicineInventoryController<br/>/pharmacy/inventory/**"]
        SC["SaleController<br/>/pharmacy/sales/**"]
    end

    subgraph Scheduler["Scheduler Layer"]
        SCHED["@Scheduled<br/>deleteExpiredMedicines()<br/>cron: 0 30 17 * * ?"]
    end

    subgraph Business["Business Layer"]
        MS["MedicineService (I)"]
        MIS["MedicineInventoryService (I)"]
        SS["SaleService (I)"]
        SIS["SaleItemService (I)"]
        MSI["MedicineServiceImpl"]
        MISI["MedicineInventoryServiceImpl<br/>@Transactional (class-level)"]
        SSI["SaleServiceImpl<br/>@Transactional (method)"]
        SISI["SaleItemServiceImpl"]
    end

    subgraph Data["Data Layer"]
        MR["MedicineRepository"]
        MIR["MedicineInventoryRepository"]
        SR["SaleRepository"]
        SIR["SaleItemRepository"]
    end

    subgraph DB["Persistence"]
        DB1[("pharmacydb\nMySQL")]
    end

    MC --> MS --> MSI --> MR
    MIC --> MIS --> MISI --> MIR
    SC --> SS & SIS
    SS --> SSI --> SR & SIR
    SIS --> SISI --> SIR

    MISI --> MS
    SSI --> MIS

    SCHED -.->|"Spring @Scheduled"| MISI
    MR & MIR & SR & SIR --> DB1

    ECA["ExceptionControllerAdvice<br/>(@RestControllerAdvice)"] -.->|"global"| MC & MIC & SC
    SECC["SecurityConfig"] -.->|"X-Secret-Key Filter"| MC & MIC & SC

    style MC fill:#c0392b,stroke:#333,color:#fff
    style MIC fill:#c0392b,stroke:#333,color:#fff
    style SC fill:#c0392b,stroke:#333,color:#fff
    style MISI fill:#e67e22,stroke:#333,color:#fff
    style SCHED fill:#8e44ad,stroke:#333,color:#fff
    style DB1 fill:#4479A1,stroke:#333,color:#fff
```

### Sale Creation — Full Request Flow

```mermaid
sequenceDiagram
    participant Client
    participant SC as SaleController
    participant SSI as SaleServiceImpl
    participant MISI as MedicineInventoryServiceImpl
    participant MSI as MedicineServiceImpl
    participant SR as SaleRepository
    participant MIR as MedicineInventoryRepository
    participant MR as MedicineRepository
    participant SISI as SaleItemServiceImpl
    participant SIR as SaleItemRepository

    Client->>SC: POST /pharmacy/sales/create<br/>{prescriptionId, totalAmount, saleItems[...]}
    SC->>SSI: createSale(SaleRequest) @Transactional
    SSI->>SR: existsSaleByPrescriptionId(prescriptionId)
    SR-->>SSI: false ✓

    loop For each SaleItemDTO in request
        SSI->>MISI: sellStock(medicineId, quantity) @Transactional
        MISI->>MIR: findByMedicineId AND expiryDate >= today<br/>AND quantity > 0 AND status=ACTIVE<br/>ORDER BY expiryDate ASC
        MIR-->>MISI: List<MedicineInventory> (FEFO ordered)

        loop Process batches until quantity filled
            MISI->>MISI: consume batch (partial or full)
            MISI->>MISI: append batchDetails string
        end

        alt remainingQuantity > 0
            MISI-->>SSI: throw INSUFFICIENT_STOCK
        end

        MISI->>MSI: removeStock(medicineId, quantity)
        MSI->>MR: UPDATE medicine SET stock = stock - quantity
        MISI->>MIR: saveAll(updatedInventories)
        MISI-->>SSI: batchDetails string (returned as batchNo)
        SSI->>SSI: saleItemDTO.setBatchNo(batchDetails)
    end

    SSI->>SR: save(new Sale(prescriptionId, now(), totalAmount))
    SR-->>SSI: Sale with generated ID
    SSI->>SISI: createSaleItems(saleId, saleItems)
    loop For each SaleItemDTO
        SISI->>SISI: dto.setSaleId(saleId)
        SISI->>SIR: save(dto.toEntity())
    end
    SSI-->>SC: saleId (Long)
    SC-->>Client: 201 Created + saleId
```

### Component Interaction Diagram

```mermaid
graph LR
    subgraph PharmacyMS["PharmacyMS (:8083)"]
        MC["MedicineController"]
        MIC["MedicineInventoryController"]
        SC2["SaleController"]
        MSI["MedicineServiceImpl"]
        MISI["MedicineInventoryServiceImpl"]
        SSI["SaleServiceImpl"]
        SISI["SaleItemServiceImpl"]
        MR2["MedicineRepository"]
        MIR2["MedicineInventoryRepository"]
        SR2["SaleRepository"]
        SIR2["SaleItemRepository"]

        MC --> MSI --> MR2
        MIC --> MISI --> MIR2
        SC2 --> SSI --> SR2 & SIR2
        MISI -->|"addStock / removeStock"| MSI
        SSI -->|"sellStock"| MISI
    end

    DB[("pharmacydb")] --- MR2 & MIR2 & SR2 & SIR2
    EUR["Eureka :8761"] -.-|register| PharmacyMS
    CS["Config Server :8888"] -.-|config| PharmacyMS

    style PharmacyMS fill:#fff5f5,stroke:#c0392b,stroke-width:2px
    style DB fill:#4479A1,stroke:#333,color:#fff
    style EUR fill:#4ECDC4,stroke:#333,color:#fff
```

---

## 📁 Project Structure

```
PharmacyMS/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/hms/pharmacy/
        │       │
        │       ├── PharmacyMsApplication.java           # Spring Boot entry point
        │       │                                        # @EnableScheduling must be present
        │       │
        │       ├── clients/                             # Package present — no Feign clients implemented
        │       │                                        # PharmacyMS is a pure provider
        │       │
        │       ├── config/
        │       │   ├── CorsConfig.java                  # WebMvcConfigurer — whitelisted origins
        │       │   ├── FeignClientInterceptor.java      # RequestInterceptor — X-Secret-Key header
        │       │   │                                    # (configured but no Feign clients active)
        │       │   ├── SecurityConfig.java              # FilterChain, BCryptPasswordEncoder, AuthMgr
        │       │   └── WebClientConfig.java             # WebClient.Builder bean (unused currently)
        │       │
        │       ├── controller/
        │       │   ├── MedicineController.java          # /pharmacy/medicines/**
        │       │   │                                    # add, get/{id}, update, getAll
        │       │   ├── MedicineInventoryController.java # /pharmacy/inventory/**
        │       │   │                                    # add, update, get/{id}, getAll
        │       │   └── SaleController.java              # /pharmacy/sales/**
        │       │                                        # create, update, get/{id},
        │       │                                        # getByPresciptionId/{id},
        │       │                                        # getSaleItems/{saleId}
        │       │
        │       ├── dto/
        │       │   ├── MedicineDTO.java                 # Full medicine contract (in + out)
        │       │   ├── MedicineInventoryDTO.java        # Full inventory batch contract (in + out)
        │       │   ├── SaleDTO.java                     # Sale header contract — has toEntity()
        │       │   ├── SaleItemDTO.java                 # Line item contract — has toEntity()
        │       │   │                                    # Uses new Sale(id), new Medicine(id) for FK
        │       │   ├── SaleRequest.java                 # Sale creation payload
        │       │   │                                    # {prescriptionId, totalAmount, saleItems[]}
        │       │   └── ResponseDTO.java                 # Generic {message} success wrapper
        │       │
        │       ├── entity/
        │       │   ├── Medicine.java                    # Drug catalog entity
        │       │   │                                    # Medicine(Long id) constructor for FK use
        │       │   ├── MedicineInventory.java           # Batch-level inventory entity
        │       │   │                                    # @ManyToOne(LAZY) → Medicine
        │       │   │                                    # @UniqueConstraint(medicine_id, batch_no)
        │       │   ├── Sale.java                        # Sale header entity
        │       │   │                                    # @PrePersist → saleDate, totalAmount defaults
        │       │   │                                    # Sale(Long id) constructor for FK use
        │       │   ├── SaleItem.java                    # Sale line item entity
        │       │   │                                    # @ManyToOne(LAZY) → Sale, Medicine
        │       │   ├── Presciption.java                 # Fully commented-out entity (planned feature)
        │       │   └── PrescriptionItem.java            # Empty class (placeholder)
        │       │
        │       ├── enums/
        │       │   ├── MedicineCategory.java            # 10 values: ANTIBIOTIC, ANALGESIC, ...
        │       │   ├── MedicineType.java                # 15 values: TABLET, CAPSULE, SYRUP, ...
        │       │   ├── StockStatus.java                 # ACTIVE, EXPIRED, SOLD_OUT
        │       │   └── Status.java                      # PENDING, FULFILLED, PARTIALLY_FILLED,
        │       │                                        # CANCELLED — used by commented Presciption
        │       │
        │       ├── exception/
        │       │   └── HmsException.java                # Custom checked exception — carries error key
        │       │
        │       ├── repository/
        │       │   ├── MedicineRepository.java          # findByNameIgnoreCaseAndDosageIgnoreCase
        │       │   │                                    # findStockById
        │       │   ├── MedicineInventoryRepository.java # findByExpiryDateLessThanEqual (scheduler)
        │       │   │                                    # FEFO query (very long method name)
        │       │   ├── SaleRepository.java              # existsSaleByPrescriptionId
        │       │   │                                    # findByPrescriptionId
        │       │   └── SaleItemRepository.java          # findBySaleId
        │       │                                        # findByMedicineId
        │       │
        │       ├── service/
        │       │   ├── impl/
        │       │   │   ├── MedicineServiceImpl.java     # @Service, no class-level @Transactional
        │       │   │   ├── MedicineInventoryServiceImpl # @Service @Transactional (class-level)
        │       │   │   ├── SaleServiceImpl.java         # @Service, @Transactional per method
        │       │   │   └── SaleItemServiceImpl.java     # @Service, no @Transactional
        │       │   ├── MedicineService.java             # Interface
        │       │   ├── MedicineInventoryService.java    # Interface
        │       │   ├── SaleService.java                 # Interface
        │       │   └── SaleItemService.java             # Interface
        │       │
        │       └── utility/
        │           ├── ErrorInfo.java                   # {errorMessage, errorCode, timestamp}
        │           ├── ExceptionControllerAdvice.java   # @RestControllerAdvice — 4 handlers
        │           └── StringListConverter.java         # convertListToString / convertStringToList
        │                                                # comma-delimited utility (not used in entities)
        │
        └── resources/
            └── application.properties
```

### Package Responsibility Summary

| Package | Responsibility |
|---|---|
| `controller` | HTTP boundary — parse requests, delegate to service, return responses. Zero business logic. |
| `service` | Interface + implementation for 4 domains: Medicine, Inventory, Sale, SaleItem. Enforces all business rules. |
| `repository` | Spring Data JPA — complex derived queries for FEFO lookup, expiry detection, and prescription deduplication. |
| `entity` | JPA entities — own `toDTO()` conversion. Minimal constructors for FK-only references (`Medicine(Long id)`, `Sale(Long id)`). |
| `dto` | API surface — bidirectional contracts with `toEntity()` methods. `SaleRequest` is a dedicated create-only payload. |
| `enums` | Type-safe taxonomy — 10 medicine categories, 15 medicine types, 3 stock statuses, 4 prescription statuses. |
| `exception` | Domain errors — `HmsException` with externalized message keys. |
| `config` | Security, CORS, Feign interceptor, WebClient configuration. |
| `utility` | Global exception handler, error model, and string/list serialization utility. |

---

## 🗂 Domain Model

PharmacyMS manages **four active JPA entities** across two primary domains: drug management (Medicine + Inventory) and sales (Sale + SaleItem).

### Entity Relationship Diagram

```mermaid
erDiagram
    MEDICINE {
        Long id PK "AUTO_INCREMENT"
        String name "NOT NULL"
        String dosage "NOT NULL"
        Enum category "MedicineCategory — stored as STRING"
        Enum type "MedicineType — stored as STRING"
        String manufacturer "nullable"
        Integer unitPrice "nullable"
        Integer stock "current aggregate stock — updated by service layer"
        LocalDateTime createdAt "set on addMedicine()"
    }

    MEDICINE_INVENTORY {
        Long id PK "AUTO_INCREMENT"
        Long medicine_id FK "NOT NULL — @ManyToOne LAZY"
        String batchNo "NOT NULL"
        Integer quantity "NOT NULL — current remaining"
        LocalDate expiryDate "NOT NULL"
        LocalDate addedDate "NOT NULL — set to LocalDate.now() on add"
        Integer initialQuantity "NOT NULL — tracks original batch size"
        Enum status "NOT NULL — ACTIVE | EXPIRED | SOLD_OUT"
    }

    SALE {
        Long id PK "AUTO_INCREMENT"
        Long prescriptionId "nullable — cross-service ID reference"
        LocalDateTime saleDate "NOT NULL — set by @PrePersist"
        LocalDateTime updatedDate "nullable"
        Double totalAmount "NOT NULL — set by @PrePersist if null"
    }

    SALE_ITEM {
        Long id PK "AUTO_INCREMENT"
        Long sale_id FK "NOT NULL — @ManyToOne LAZY"
        Long medicine_id FK "NOT NULL — @ManyToOne LAZY"
        String batchNo "batch detail string from FEFO depletion"
        Integer quantity "NOT NULL"
        Double unitPrice "nullable"
    }

    MEDICINE ||--|{ MEDICINE_INVENTORY : "has batches (uk: medicine_id + batch_no)"
    SALE ||--|{ SALE_ITEM : "contains line items"
    MEDICINE ||--|{ SALE_ITEM : "sold in"
```

### Cross-Service Reference Pattern

`Sale.prescriptionId` stores the ID of the prescription from `AppointmentMS`. There is no cross-service Feign call from PharmacyMS to AppointmentMS — this is a **bare Long reference** maintained at the application layer. Prescription lookup is done in the reverse direction: `AppointmentMS` calls `GET /pharmacy/sales/getByPresciptionId/{id}` to find sales for a given prescription.

### Enumerations

```mermaid
graph TB
    subgraph MedicineCategory["MedicineCategory (10 values)"]
        C1["ANTIBIOTIC"] & C2["ANALGESIC"] & C3["ANTIHISTAMINE"]
        C4["ANTISEPTIC"] & C5["VITAMIN"] & C6["MINERAL"]
        C7["HERBAL"] & C8["HOMEOPATHIC"] & C9["ALLOPATHIC"] & C10["OTHER"]
    end

    subgraph MedicineType["MedicineType (15 values)"]
        T1["TABLET"] & T2["CAPSULE"] & T3["SYRUP"] & T4["INJECTION"]
        T5["OINTMENT"] & T6["CREAM"] & T7["GEL"] & T8["DROPS"]
        T9["INHALER"] & T10["POWDER"] & T11["SUSPENSION"] & T12["LOTION"]
        T13["SPRAY"] & T14["PATCH"] & T15["OTHER"]
    end

    subgraph StockStatus["StockStatus (3 values)"]
        S1["ACTIVE"] & S2["EXPIRED"] & S3["SOLD_OUT"]
    end

    subgraph Status["Status enum (4 values — planned Prescription use)"]
        P1["PENDING"] & P2["FULFILLED"] & P3["PARTIALLY_FILLED"] & P4["CANCELLED"]
    end

    style MedicineCategory fill:#fff3cd,stroke:#856404
    style MedicineType fill:#d1ecf1,stroke:#0c5460
    style StockStatus fill:#d4edda,stroke:#155724
    style Status fill:#f8d7da,stroke:#721c24
```

### Inactive Entities

| Entity | State | Notes |
|---|---|---|
| `Presciption.java` | Fully commented out | Planned entity: `id`, `patientId`, `doctorId`, `prescribedAt`, `Status`. Superseded by `Appointment.Prescription`. |
| `PrescriptionItem.java` | Empty placeholder class | No fields, no annotations — development placeholder only. |

---

## 📡 API Reference

**Base URL (via API Gateway):** `http://localhost:9000`  
**Service Base Path:** `/pharmacy`

> All endpoints require `X-Secret-Key: SECRET` header, injected by the API Gateway after JWT validation.

### Medicine Endpoints

| Method | Endpoint | Description | Response |
|---|---|---|---|
| `POST` | `/pharmacy/medicines/add` | Register a medicine in the catalog | `Long` (medicineId) |
| `GET` | `/pharmacy/medicines/get/{id}` | Get medicine by ID | `MedicineDTO` |
| `PUT` | `/pharmacy/medicines/update` | Update medicine details | `ResponseDTO` |
| `GET` | `/pharmacy/medicines/getAll` | List all medicines | `List<MedicineDTO>` |

### Inventory Endpoints

| Method | Endpoint | Description | Response |
|---|---|---|---|
| `POST` | `/pharmacy/inventory/add` | Add a stock batch for a medicine | `MedicineInventoryDTO` |
| `PUT` | `/pharmacy/inventory/update` | Update an inventory batch | `MedicineInventoryDTO` |
| `GET` | `/pharmacy/inventory/get/{id}` | Get inventory batch by ID | `MedicineInventoryDTO` |
| `GET` | `/pharmacy/inventory/getAll` | List all inventory batches | `List<MedicineInventoryDTO>` |

### Sales Endpoints

| Method | Endpoint | Description | Response |
|---|---|---|---|
| `POST` | `/pharmacy/sales/create` | Create a new sale | `Long` (saleId) |
| `PUT` | `/pharmacy/sales/update` | Update sale total amount | `ResponseDTO` |
| `GET` | `/pharmacy/sales/get/{id}` | Get sale header by ID | `SaleDTO` |
| `GET` | `/pharmacy/sales/getByPresciptionId/{id}` | Get sale by prescription ID | `SaleDTO` |
| `GET` | `/pharmacy/sales/getSaleItems/{saleId}` | Get all line items for a sale | `List<SaleItemDTO>` |

---

### `POST /pharmacy/medicines/add`

Registers a new medicine in the drug catalog. The uniqueness check is case-insensitive on both `name` and `dosage` — `"Amoxicillin 500mg"` and `"amoxicillin 500MG"` are treated as the same medicine. Initial `stock` is always set to `0` regardless of what the caller provides — stock is added only through the inventory add endpoint.

#### Request Body

```json
{
  "name": "Amoxicillin",
  "dosage": "500mg",
  "category": "ANTIBIOTIC",
  "type": "CAPSULE",
  "manufacturer": "Cipla Ltd",
  "unitPrice": 12
}
```

#### Response — `201 Created`

```json
1
```

#### Response — Duplicate `500`

```json
{
  "errorMessage": "Medicine with same name and dosage already exists.",
  "errorCode": 500,
  "timestamp": "2025-06-14T09:15:00.123"
}
```

#### Status Codes

| Code | Reason |
|---|---|
| `201` | Medicine registered — stock initialized to 0 |
| `500` | Name + dosage combination already exists — `MEDICINE_ALREADY_EXISTS` |

---

### `PUT /pharmacy/medicines/update`

Updates medicine details. Smart uniqueness check: if `name` and `dosage` are **unchanged**, the duplicate check is **skipped** — avoiding a false positive when editing other fields like price or manufacturer.

#### Request Body

```json
{
  "id": 1,
  "name": "Amoxicillin",
  "dosage": "500mg",
  "category": "ANTIBIOTIC",
  "type": "CAPSULE",
  "manufacturer": "Sun Pharma",
  "unitPrice": 15
}
```

#### Response — `200 OK`

```json
{
  "message": "Medicine Updated."
}
```

---

### `POST /pharmacy/inventory/add`

Adds a purchase batch to the inventory for an existing medicine. Atomically:
1. Sets `addedDate` to today
2. Sets `initialQuantity` to the provided `quantity`
3. Sets `status` to `ACTIVE`
4. Calls `medicineService.addStock()` to increment `Medicine.stock` by the batch quantity

#### Request Body

```json
{
  "medicineId": 1,
  "batchNo": "BATCH-2025-A01",
  "quantity": 300,
  "expiryDate": "2026-12-31"
}
```

#### Response — `201 Created`

```json
{
  "id": 1,
  "medicineId": 1,
  "batchNo": "BATCH-2025-A01",
  "quantity": 300,
  "expiryDate": "2026-12-31",
  "addedDate": "2025-06-14",
  "initialQuantity": 300,
  "status": "ACTIVE"
}
```

#### Status Codes

| Code | Reason |
|---|---|
| `201` | Batch added; `Medicine.stock` incremented |
| `500` | `MEDICINE_NOT_FOUND` if `medicineId` doesn't exist |
| `500` | Database-level `UNIQUE` violation if `(medicineId, batchNo)` already exists |

---

### `PUT /pharmacy/inventory/update`

Updates an inventory batch and **synchronizes the aggregate stock** on `Medicine` by computing the quantity delta:

| Condition | Action |
|---|---|
| `newQty > oldQty` | `medicineService.addStock(delta)` |
| `newQty < oldQty` | `medicineService.removeStock(delta)` |
| `newQty == oldQty` | No stock operation |

---

### `POST /pharmacy/sales/create`

The most complex operation in the service. Creates a complete sale transaction including stock depletion across batches using FEFO ordering.

#### Request Body

```json
{
  "prescriptionId": 42,
  "totalAmount": 360.0,
  "saleItems": [
    {
      "medicineId": 1,
      "quantity": 20
    },
    {
      "medicineId": 3,
      "quantity": 5
    }
  ]
}
```

> **Note:** `batchNo`, `unitPrice`, and `saleId` in the `SaleItemDTO` list need not be provided by the caller — `batchNo` is populated by the `sellStock()` return value, and `saleId` is set from the persisted `Sale.id`.

#### Response — `201 Created`

```json
7
```

#### Response — Duplicate Prescription `500`

```json
{
  "errorMessage": "Sale Already Exists.",
  "errorCode": 500,
  "timestamp": "2025-06-14T09:20:00.456"
}
```

#### Response — Out of Stock `500`

```json
{
  "errorMessage": "Medicine Out of Stock.",
  "errorCode": 500,
  "timestamp": "2025-06-14T09:20:01.789"
}
```

#### Response — Insufficient Stock `500`

```json
{
  "errorMessage": "Insufficient Stock for the requested quantity.",
  "errorCode": 500,
  "timestamp": "2025-06-14T09:20:02.000"
}
```

#### Status Codes

| Code | Reason |
|---|---|
| `201` | Sale created — stock depleted, line items persisted |
| `500` | Prescription already has a sale — `SALE_ALREADY_EXISTS` |
| `500` | No active non-expired batches — `OUT_OF_STOCK` |
| `500` | Active batches exist but total available < requested — `INSUFFICIENT_STOCK` |

---

### `GET /pharmacy/sales/getSaleItems/{saleId}`

#### Response — `200 OK`

```json
[
  {
    "id": 12,
    "saleId": 7,
    "medicineId": 1,
    "batchNo": "Batch BATCH-2025-A01: 20 units \n",
    "quantity": 20,
    "unitPrice": 12.0
  },
  {
    "id": 13,
    "saleId": 7,
    "medicineId": 3,
    "batchNo": "Batch BATCH-2025-B01: 3 units \nBatch BATCH-2025-B02: 2 units \n",
    "quantity": 5,
    "unitPrice": 25.0
  }
]
```

> **Note:** `batchNo` stores a formatted string when the order spans multiple batches — e.g., `"Batch X: 3 units \nBatch Y: 2 units \n"`. This is the `StringBuilder` output from `sellStock()`.

---

## 🧠 Business Logic

### The FEFO Stock Depletion Algorithm

The most critical algorithm in PharmacyMS is `MedicineInventoryServiceImpl.sellStock()`. It implements **First-Expired-First-Out** — a pharmaceutical industry standard that ensures older stock is consumed before newer stock, minimizing waste from expiration.

```
sellStock(medicineId, quantity):
  1. Query: SELECT batches WHERE medicine_id = ? 
             AND expiry_date >= today 
             AND quantity > 0 
             AND status = ACTIVE 
             ORDER BY expiry_date ASC

  2. if result is empty → throw OUT_OF_STOCK

  3. remainingQuantity = quantity
     batchDetails = StringBuilder()

  4. FOR each batch in FEFO order:
       IF remainingQuantity <= 0 → break

       availableQuantity = batch.quantity

       IF availableQuantity <= remainingQuantity:
           // Consume entire batch
           batchDetails.append("Batch {batchNo}: {availableQuantity} units")
           remainingQuantity -= availableQuantity
           batch.quantity = 0
           batch.status = EXPIRED   ← NOTE: see Developer Notes
       ELSE:
           // Partially consume batch
           batchDetails.append("Batch {batchNo}: {remainingQuantity} units")
           batch.quantity -= remainingQuantity
           remainingQuantity = 0

  5. IF remainingQuantity > 0 → throw INSUFFICIENT_STOCK
     (Partial depletion occurred but order cannot be fully filled)

  6. medicineService.removeStock(medicineId, quantity)  ← update aggregate
  7. medicineInventoryRepository.saveAll(inventories)   ← batch save
  8. return batchDetails.toString()
```

### `MedicineServiceImpl.updateMedicine()` — Conditional Uniqueness Check

A nuanced optimization: when updating a medicine, the service first checks whether the `name` and `dosage` have actually changed. If they are **identical to the stored values** (case-insensitive), the uniqueness check against the database is skipped entirely. This prevents the following false positive:

```
Existing: { name: "Aspirin", dosage: "100mg" }
Update:   { name: "Aspirin", dosage: "100mg", manufacturer: "New Brand" }
→ Without this check: duplicate query returns the same record → throws MEDICINE_ALREADY_EXISTS
→ With this check: name+dosage unchanged → skip DB check → update succeeds
```

### `SaleServiceImpl.createSale()` — Transactional Boundary

`createSale()` is annotated with `@Transactional`. The full transaction covers:
1. `existsSaleByPrescriptionId()` — read
2. `sellStock()` → `saveAll()` on inventory batches
3. `removeStock()` → `save()` on medicine aggregate
4. `saleRepository.save()` — sale header
5. `saleItemService.createSaleItems()` → `save()` per item

If any step fails, the entire operation rolls back, including inventory deductions and stock removals. This is the correct design for a financial operation.

### Aggregate Stock Synchronization

`Medicine.stock` is not computed from inventory at query time — it is **eagerly maintained** by the service layer:

| Operation | Stock Effect |
|---|---|
| `addMedicine()` (inventory) | `medicineService.addStock(medicineId, quantity)` |
| `updateMedicine()` (inventory, qty increases) | `medicineService.addStock(delta)` |
| `updateMedicine()` (inventory, qty decreases) | `medicineService.removeStock(delta)` |
| `sellStock()` | `medicineService.removeStock(medicineId, soldQty)` |
| Scheduled expiry job | `medicineService.removeStock(medicine.id, batch.quantity)` per expired batch |

This design makes `Medicine.stock` a **denormalized fast-read field**. A direct query for available stock does not require aggregating inventory — it reads a single column from the `medicine` table.

### Business Rules Summary

| Rule | Enforcement |
|---|---|
| Medicine uniqueness is case-insensitive on (name, dosage) | `findByNameIgnoreCaseAndDosageIgnoreCase()` |
| New medicine starts with zero stock | `medicineDTO.setStock(0)` before save |
| Stock initialized on inventory add | `medicineService.addStock()` called in `addMedicine()` |
| One sale per prescription | `existsSaleByPrescriptionId()` guard |
| Stock depleted in FEFO order | Batches ordered by `expiryDate ASC` |
| Partial depletion raises error if unfilled | Post-loop `remainingQuantity > 0` check |
| Expired batches never deleted — only marked | `markExpired()` sets `status = EXPIRED`; no `delete` call |

---

## 🗄 Data Access Layer

### `MedicineRepository`

```java
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    Optional<Medicine> findByNameIgnoreCaseAndDosageIgnoreCase(String name, String dosage);
    Optional<Integer> findStockById(Long id);
}
```

| Method | Strategy | Generated SQL |
|---|---|---|
| `findByNameIgnoreCaseAndDosageIgnoreCase` | Method-name derivation | `SELECT * FROM medicine WHERE LOWER(name)=LOWER(?) AND LOWER(dosage)=LOWER(?)` |
| `findStockById` | Method-name derivation — partial field projection | `SELECT stock FROM medicine WHERE id = ?` |

`findStockById` returns `Optional<Integer>` — only the `stock` column is fetched, not the full entity. This is Spring Data's **scalar projection** via return type inference.

### `MedicineInventoryRepository`

```java
public interface MedicineInventoryRepository extends JpaRepository<MedicineInventory, Long> {
    List<MedicineInventory> findByExpiryDateLessThanEqual(LocalDate date);
    List<MedicineInventory> findByMedicineIdAndExpiryDateGreaterThanEqualAndQuantityGreaterThanAndStatusOrderByExpiryDateAsc(
        Long medicineId, LocalDate date, Integer quantity, StockStatus status);
}
```

| Method | Purpose | Key Clauses |
|---|---|---|
| `findByExpiryDateLessThanEqual(today)` | Scheduled expiry detection | `WHERE expiry_date <= ?` |
| `findByMedicineId...OrderByExpiryDateAsc` | FEFO batch selection for `sellStock()` | `WHERE medicine_id=? AND expiry_date>=? AND quantity>? AND status=? ORDER BY expiry_date ASC` |

The FEFO query method name is the longest in the codebase. The commented repository code shows the original intent was `findFirstBy...` (single batch), later changed to `List<>` to support multi-batch depletion. The design trade-off is discussed in Developer Notes.

### `SaleRepository`

```java
public interface SaleRepository extends JpaRepository<Sale, Long> {
    Boolean existsSaleByPrescriptionId(Long prescriptionId);
    Optional<Sale> findByPrescriptionId(Long prescriptionId);
}
```

`existsSaleByPrescriptionId` generates a `COUNT`-based existence check — more efficient than fetching the full entity. This is the guard used in `createSale()` to enforce one-sale-per-prescription.

### `SaleItemRepository`

```java
public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {
    List<SaleItem> findBySaleId(Long saleId);
    List<SaleItem> findByMedicineId(Long medicineId);
}
```

`findBySaleId` is the primary method used by `SaleController.getSaleItems()`. `findByMedicineId` is available but not currently called from any controller — reserved for future medicine sales history.

---

## 📦 DTO Layer

| DTO | Direction | Key Design Points |
|---|---|---|
| `MedicineDTO` | In + Out | `createdAt` is set by service before save — caller need not provide it |
| `MedicineInventoryDTO` | In + Out | `medicineId` as Long rather than nested `Medicine` — avoids object graph in request |
| `SaleRequest` | Inbound only | Dedicated create payload — `{prescriptionId, totalAmount, saleItems[]}` |
| `SaleDTO` | In + Out | Used for update (inbound) and get responses (outbound). Commented `OneToMany` items list mirrors the commented-out cascade in the entity |
| `SaleItemDTO` | In + Out | `toEntity()` uses minimal constructors: `new Sale(saleId)`, `new Medicine(medicineId)` |
| `ResponseDTO` | Outbound only | `{message}` wrapper for success responses on update operations |

### Minimal FK Constructor Pattern

`SaleItemDTO.toEntity()` demonstrates an important JPA pattern:

```java
public SaleItem toEntity() {
    return new SaleItem(
        this.id,
        new Sale(this.saleId),         // JPA proxy — only sets FK column
        new Medicine(this.medicineId), // JPA proxy — only sets FK column
        this.batchNo,
        this.quantity,
        this.unitPrice
    );
}
```

`new Sale(saleId)` and `new Medicine(medicineId)` use ID-only constructors on the entities. When JPA persists the `SaleItem`, it reads the `id` field from the associated object and writes it as the foreign key column — no additional SELECT is issued. This avoids loading the full `Sale` and `Medicine` graphs just to create a relationship.

---

## ⚠️ Exception Handling

### Exception Handler Catalog

PharmacyMS has 4 registered `@ExceptionHandler` methods in `ExceptionControllerAdvice`:

| Handler | Exception | HTTP Status |
|---|---|---|
| `HmsExceptionHandler` | `HmsException` | `500` — business rule violations |
| `handleMethodArgumentNotValid` | `MethodArgumentNotValidException` | `400` — `@Valid @RequestBody` failures |
| `handleConstraintViolation` | `ConstraintViolationException` | `400` — `@PathVariable`/`@RequestParam` failures |
| `exceptionHandler` (catch-all) | `Exception` | `500` — unexpected errors |

> **Implementation Note:** There is a **commented-out combined handler** in the advice class that handled both `MethodArgumentNotValidException` and `ConstraintViolationException` in a single method. It was replaced with two separate, clearly-labelled handlers (commented `1️⃣` and `2️⃣` in the source). Both approaches are functionally equivalent; the separate handlers are more readable and maintainable.

### Error Key Catalog

| Key | Resolved Message | Trigger |
|---|---|---|
| `MEDICINE_ALREADY_EXISTS` | (commented in properties) | Duplicate name+dosage on add or update |
| `MEDICINE_NOT_FOUND` | (commented in properties) | `getMedicineById` or `updateMedicine` on unknown ID |
| `MEDICINE_INVENTORY_NOT_FOUND` | (commented in properties) | `getMedicineById` (inventory) on unknown ID |
| `SALE_ALREADY_EXISTS` | `Sale Already Exists.` | Duplicate `prescriptionId` on `createSale` |
| `SALE_NOT_FOUND` | `Sale Not Found.` | `getSaleById`, `updateSale`, `getSaleByPrescriptionId` |
| `OUT_OF_STOCK` | `Medicine Out of Stock.` | No active batches in FEFO query |
| `INSUFFICIENT_STOCK` | `Insufficient Stock for the requested quantity.` | Batches exist but total < requested |

> **Note:** The medicine-related error keys (`MEDICINE_ALREADY_EXISTS`, `MEDICINE_NOT_FOUND`, `MEDICINE_INVENTORY_NOT_FOUND`) are commented out in `application.properties`. The `HmsException` is still thrown with these keys, but `environment.getProperty()` will return `null` for commented-out properties — resulting in `errorMessage: null` in the response. This should be fixed.

---

## 🔐 Security

PharmacyMS uses the identical internal security pattern as all other HMS business services:

```java
http.csrf(csrf -> csrf.disable())
    .authorizeHttpRequests(auth ->
        auth.requestMatchers(
                request -> "SECRET".equals(request.getHeader("X-Secret-Key")))
            .permitAll()
            .anyRequest().denyAll());
```

Notably, `SecurityConfig` also declares `BCryptPasswordEncoder` and `AuthenticationManager` beans — **neither is used** within PharmacyMS (no login or password operations exist here). These are artifacts from copying the security config template from `UserMS`. They are harmless but represent unnecessary beans in the application context.

`@EnableMethodSecurity` is active, enabling `@PreAuthorize` for future endpoint-level RBAC if role-based access to pharmacy operations is needed.

---

## ⏰ Scheduled Tasks

PharmacyMS is the **only service in the HMS ecosystem** that uses Spring's `@Scheduled` task scheduling.

### `deleteExpiredMedicines()` — Daily Expiry Job

```java
@Scheduled(cron = "0 30 17 * * ?")
public void deleteExpiredMedicines() throws HmsException {
    List<MedicineInventory> expiredMedicines = 
        medicineInventoryRepository.findByExpiryDateLessThanEqual(LocalDate.now());

    for (MedicineInventory medicine : expiredMedicines) {
        medicineService.removeStock(medicine.getMedicine().getId(), medicine.getQuantity());
    }

    markExpired(expiredMedicines);
}
```

| Property | Value |
|---|---|
| **Cron expression** | `0 30 17 * * ?` — fires daily at 17:30:00 |
| **Query** | `findByExpiryDateLessThanEqual(LocalDate.now())` — returns all batches where expiry ≤ today |
| **Stock action** | `removeStock()` called per expired batch — deducts remaining quantity from `Medicine.stock` |
| **Inventory action** | `markExpired()` sets `status = EXPIRED` for all affected batches |
| **Records preserved** | Expired batches are **not deleted** — retained for audit history |

> **Critical Design Decision:** The comment in the source explicitly states the rationale for not deleting expired records: *"if we delete the records from inventory then we will lose the record of expired medicines and also we will not be able to track the history of expired medicines."* This is correct pharmaceutical audit practice.

### Scheduler Activation

`@EnableScheduling` must be present on the `PharmacyMsApplication` class or a `@Configuration` class for `@Scheduled` to fire. Verify this annotation is present if the expiry job is not running.

---

## ⚙️ Configuration

### `application.properties`

```properties
spring.application.name=PharmacyMS
spring.config.import=configserver:http://localhost:8888

# These are commented out — fetched from Config Server at runtime:
# server.port=8083
# spring.datasource.url=jdbc:mysql://localhost:3306/pharmacydb
# spring.datasource.username=${DB_USERNAME}
# spring.datasource.password=${DB_PASSWORD}
# spring.jpa.hibernate.ddl-auto=update
# spring.jpa.show-sql=true
# spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
# spring.jpa.properties.hibernate.format_sql=true

# Active error messages:
SALE_ALREADY_EXISTS = "Sale Already Exists."
SALE_NOT_FOUND = "Sale Not Found."
OUT_OF_STOCK = "Medicine Out of Stock."
INSUFFICIENT_STOCK = "Insufficient Stock for the requested quantity."

# Commented-out (will resolve to null if thrown):
# MEDICINE_ALREADY_EXISTS=Medicine with same name and dosage already exists.
# MEDICINE_NOT_FOUND=Medicine Not Found.
# MEDICINE_INVENTORY_NOT_FOUND = Medicine is not found in the Inventory.
```

### Configuration Reference

| Property | Source | Value |
|---|---|---|
| `server.port` | Config Server | `8083` |
| `spring.datasource.url` | Config Server | `jdbc:mysql://localhost:3306/pharmacydb` |
| `spring.datasource.username` | Environment → `${DB_USERNAME}` | MySQL username |
| `spring.datasource.password` | Environment → `${DB_PASSWORD}` | MySQL password |
| `spring.jpa.hibernate.ddl-auto` | Config Server | `update` |
| `spring.jpa.show-sql` | Config Server | `true` |

---

## ⚡ Performance Considerations

### Lazy Fetch on All Associations

All `@ManyToOne` associations in PharmacyMS use `FetchType.LAZY`:
- `MedicineInventory.medicine` — `@ManyToOne(fetch = FetchType.LAZY)`
- `SaleItem.sale` — `@ManyToOne(fetch = FetchType.LAZY)`
- `SaleItem.medicine` — `@ManyToOne(fetch = FetchType.LAZY)`

This means JPA does not automatically JOIN when loading a `SaleItem` — `sale` and `medicine` are loaded only if accessed. Since `toDTO()` on `SaleItem` reads `sale.getId()` and `medicine.getId()`, these will trigger lazy loads unless the session is managed carefully. In the current implementation, `@Transactional` on `MedicineInventoryServiceImpl` (class-level) keeps the session open during the transaction, preventing `LazyInitializationException`.

### Batch Save in `sellStock()`

After processing all batches in the FEFO loop, `medicineInventoryRepository.saveAll(inventories)` is called once with the complete list — not `save()` per iteration. This sends fewer round-trips to the database.

### `@Transactional` at Class Level (`MedicineInventoryServiceImpl`)

Every method in `MedicineInventoryServiceImpl` participates in a transaction, including `deleteExpiredMedicines()`. This means the expiry job's reads, updates, and the `markExpired()` call are all atomic — if any step fails, no partial state is committed.

---

## 🧩 Design Principles

### SOLID

| Principle | Implementation |
|---|---|
| **S** | `MedicineController` handles HTTP only. `SaleServiceImpl` coordinates the sale — it delegates stock logic to `MedicineInventoryService` and item persistence to `SaleItemService`. Each class has one reason to change. |
| **O** | The `MedicineInventoryService` interface can be extended with new methods (e.g., `transferStock()`) without modifying existing callers. |
| **L** | All service interfaces allow mock implementations in tests. |
| **I** | Four focused service interfaces: `MedicineService`, `MedicineInventoryService`, `SaleService`, `SaleItemService`. Each caller depends only on the interface it uses. |
| **D** | Controllers depend on service interfaces, not `*Impl` classes. `@RequiredArgsConstructor` provides constructor injection. |

### Scheduled Task as a Service Method

`deleteExpiredMedicines()` is declared in `MedicineInventoryService` interface and implemented in `MedicineInventoryServiceImpl` — not in a separate `@Component` scheduler class. This is a practical choice that keeps expiry logic co-located with inventory logic, though it violates single responsibility slightly (the service handles both HTTP-request-driven and cron-driven workflows).

### Minimal FK Constructor Pattern

The `Medicine(Long id)` and `Sale(Long id)` minimal constructors enable efficient JPA association without N+1 lookups when creating `MedicineInventory` or `SaleItem` records. This is a mature JPA pattern used by experienced Spring developers.

---

## 🔧 Developer Notes

1. **`MEDICINE_ALREADY_EXISTS`, `MEDICINE_NOT_FOUND`, `MEDICINE_INVENTORY_NOT_FOUND` message keys are commented out** in `application.properties`. `HmsException` is thrown with these keys, but `environment.getProperty()` returns `null` — so the error response will have `"errorMessage": null`. Uncomment these lines immediately.

2. **SOLD_OUT stock status is never set** — the `StockStatus` enum has `ACTIVE`, `EXPIRED`, and `SOLD_OUT`. The code only transitions batches from `ACTIVE` to `EXPIRED`. `SOLD_OUT` appears defined but is never set by any service method. This may have been intended to be set when a batch's `quantity` reaches 0 via selling (distinct from expiry). Currently a fully-depleted-by-sale batch is incorrectly marked `EXPIRED` rather than `SOLD_OUT`.

3. **`BCryptPasswordEncoder` and `AuthenticationManager` beans in `SecurityConfig` are unused** — copied from `UserMS` template but not needed in PharmacyMS. Remove them to keep the application context clean.

4. **`FeignClientInterceptor` and `WebClientConfig` are configured but unused** — the `clients/` package is empty. These classes are scaffolding for future outbound Feign calls and can be kept as-is or removed for cleanliness.

5. **`StringListConverter` utility exists but is not used by any entity or service** — it was likely planned for persisting `String` lists as comma-separated values (as Appointment's `ApRecord` does). Currently dead utility code.

6. **`sellStock()` marks fully-consumed batches as `EXPIRED` instead of `SOLD_OUT`** — line 69: `inventory.setStatus(StockStatus.EXPIRED)` when `availableQuantity <= remainingQuantity`. This conflates two different reasons a batch is depleted. A sold-out batch should be `SOLD_OUT`; an expired batch should be `EXPIRED`.

7. **`Status` enum (PENDING, FULFILLED, PARTIALLY_FILLED, CANCELLED) is orphaned** — it was designed for the `Presciption` entity which is fully commented out. The enum has no active usage in the codebase.

8. **`SaleItemServiceImpl.createMultipleSaleItems()` calls `saleItemRepository::save` per item inside `forEach`** — this is N individual saves. The method is not called from any controller path currently but should be rewritten to use `saveAll()` when activated.

9. **`Presciption.java` filename has a typo** — `Presciption` (missing 'r') vs `Prescription`. This should be corrected if the entity is ever activated.

10. **`@EnableScheduling` must be verified** on `PharmacyMsApplication` — without it, `@Scheduled(cron = ...)` on `deleteExpiredMedicines()` will never fire.

---

## 🔮 Future Enhancements

| Enhancement | Priority | Rationale |
|---|---|---|
| **Fix `MEDICINE_*` error keys in `application.properties`** | 🔴 High | Currently returning `null` error messages for medicine errors |
| **Correct `SOLD_OUT` vs `EXPIRED` status transitions** | 🔴 High | Sold-out batches wrongly marked `EXPIRED` — breaks audit semantics |
| **Activate `Presciption` entity and integrate with AppointmentMS** | 🟡 Medium | Pharmacist-managed prescription lifecycle with `PENDING → FULFILLED` workflow |
| **`@Transactional` rollback on `sellStock()` failure** | 🟡 Medium | If `saveAll()` fails mid-loop, partial inventory deductions are persisted — needs explicit `@Transactional(rollbackFor)` |
| **Redis caching for medicine catalog** | 🟡 Medium | `getAllMedicines()` and `getMedicineById()` are read-heavy; cache with TTL-based invalidation |
| **Kafka event on sale creation** | 🟡 Medium | Publish `SaleCreatedEvent` — enables billing service, notification service, and analytics consumers |
| **Pagination on `getAll` endpoints** | 🟡 Medium | `getAllMedicines()` and `getAll()` (inventory) load the entire table — add `Pageable` |
| **Resilience4j circuit breaker (future Feign calls)** | 🟠 Low | When PharmacyMS calls other services, wrap with circuit breaker |
| **Swagger / OpenAPI 3** | 🟠 Low | `springdoc-openapi-starter-webmvc-ui` — document all 13 endpoints interactively |
| **Prometheus + Grafana** | 🟠 Low | Track sale creation rate, stock depletion frequency, expired batch counts |
| **Docker support** | 🟠 Low | Containerize with multi-stage Maven build |
| **Remove unused beans** | 🔵 Quick win | `BCryptPasswordEncoder`, `AuthenticationManager`, `WebClientConfig` — clean up `SecurityConfig` |
| **Fix `SaleItemServiceImpl.createMultipleSaleItems()`** | 🔵 Quick win | Replace `forEach(save)` with `saveAll()` |
| **Add `@EnableScheduling` verification** | 🔵 Quick win | Confirm annotation present on main class; add integration test for scheduler |

---

## 🤝 Contributing

### Workflow

```bash
# 1. Fork and clone
git clone https://github.com/<your-username>/PulseCare-Microservices-Based-Hospital-Management-System.git
cd PulseCare-Microservices-Based-Hospital-Management-System/PharmacyMS

# 2. Create a feature branch
git checkout -b fix/sold-out-status-transition

# 3. Implement and verify
mvn clean install
mvn test

# 4. Commit (Conventional Commits)
git commit -m "fix(PharmacyMS): set SOLD_OUT status when batch fully depleted by sale"

# 5. Push and open PR
git push origin fix/sold-out-status-transition
```

### Standards

| Standard | Expectation |
|---|---|
| **Architecture** | Maintain controller → service interface → impl → repository layering |
| **Transactions** | Any operation that modifies both `Medicine.stock` and `MedicineInventory` must be wrapped in `@Transactional` |
| **DTO pattern** | Never expose JPA entities over HTTP |
| **Error keys** | Add new `HmsException` message keys to `application.properties` |
| **Scheduled jobs** | Test `@Scheduled` methods independently from the cron trigger |
| **Logging** | Replace `System.out.println()` with `@Slf4j` / `log.info()` |
| **Commits** | Follow [Conventional Commits](https://conventionalcommits.org) |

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

### 1. Create Database

```sql
CREATE DATABASE pharmacydb;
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

### 3. Start Infrastructure

```bash
cd Eureka-Server && mvn spring-boot:run   # Terminal 1
cd config-server  && mvn spring-boot:run  # Terminal 2
```

### 4. Build and Run PharmacyMS

```bash
cd PharmacyMS

mvn clean install    # Compile, test, package

mvn test             # Tests only

mvn spring-boot:run  # Start service on :8083
```

Verify registration at `http://localhost:8761` — `PharmacyMS` should appear in the Eureka dashboard.

---

## 🔑 Environment Variables

| Variable | Description | Required | Notes |
|---|---|---|---|
| `DB_USERNAME` | MySQL database username | ✅ | Used in datasource config via Config Server |
| `DB_PASSWORD` | MySQL database password | ✅ | Used in datasource config via Config Server |

> `JWT_SECRET` is **not required** by PharmacyMS — it does not parse JWT tokens. Only `UserMS` and `GatewayMS` require the JWT secret.

---

## 📝 Sample Requests and Responses

### Full Pharmacy Workflow

```bash
# 1. Register a medicine
curl -X POST http://localhost:9000/pharmacy/medicines/add \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt>" \
  -d '{"name":"Paracetamol","dosage":"500mg","category":"ANALGESIC","type":"TABLET","manufacturer":"GSK","unitPrice":5}'

# Response: 1

# 2. Add inventory batch
curl -X POST http://localhost:9000/pharmacy/inventory/add \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt>" \
  -d '{"medicineId":1,"batchNo":"GSK-2025-001","quantity":500,"expiryDate":"2027-01-31"}'

# Response: {"id":1,"medicineId":1,"batchNo":"GSK-2025-001","quantity":500,"expiryDate":"2027-01-31","addedDate":"2025-06-14","initialQuantity":500,"status":"ACTIVE"}

# 3. Add a second batch (older expiry — will be consumed first by FEFO)
curl -X POST http://localhost:9000/pharmacy/inventory/add \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt>" \
  -d '{"medicineId":1,"batchNo":"GSK-2024-010","quantity":50,"expiryDate":"2026-03-31"}'

# 4. Create a sale (50 units — FEFO will consume the 2026-expiry batch first)
curl -X POST http://localhost:9000/pharmacy/sales/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt>" \
  -d '{"prescriptionId":42,"totalAmount":250.0,"saleItems":[{"medicineId":1,"quantity":50}]}'

# Response: 1

# 5. Get sale items (shows which batches were used)
curl http://localhost:9000/pharmacy/sales/getSaleItems/1 \
  -H "Authorization: Bearer <jwt>"
```

```json
[
  {
    "id": 1,
    "saleId": 1,
    "medicineId": 1,
    "batchNo": "Batch GSK-2024-010: 50 units \n",
    "quantity": 50,
    "unitPrice": null
  }
]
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
