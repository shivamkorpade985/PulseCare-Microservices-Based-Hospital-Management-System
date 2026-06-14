<p align="center">
  <img src="https://img.shields.io/badge/Service-MediaMS-4A90D9?style=for-the-badge&labelColor=1a5276" alt="Media Service"/>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Database-MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL"/>
  <img src="https://img.shields.io/badge/Security-X--Secret--Key-blueviolet?style=for-the-badge&logo=springsecurity&logoColor=white" alt="Security"/>
  <img src="https://img.shields.io/badge/Version-0.0.1--SNAPSHOT-1a5276?style=for-the-badge" alt="Version"/>
  <img src="https://img.shields.io/badge/License-MIT-lightgrey?style=for-the-badge" alt="MIT License"/>
</p>

<h1 align="center">📁 MediaMS — Centralized Asset Storage</h1>

<p align="center">
  <strong>
    The dedicated file storage microservice for the PulseCare Hospital Management System.<br/>
    Responsible for securely storing and serving binary assets (documents, prescriptions, profile images).
    Currently implemented using a Database-backed BLOB storage strategy, with an architecture designed
    to seamlessly support future Cloud Storage adapters (AWS S3, GCP, Azure).
  </strong>
</p>

<p align="center">
  <a href="#-overview">Overview</a> •
  <a href="#-architecture">Architecture</a> •
  <a href="#-domain-model">Domain Model</a> •
  <a href="#-api-reference">API Reference</a> •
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
- [Configuration](#-configuration)
- [Build and Run](#-build-and-run)
- [Environment Variables](#-environment-variables)
- [Design Principles](#-design-principles)
- [Developer Notes](#-developer-notes)
- [Future Enhancements](#-future-enhancements)
- [Contributing](#-contributing)
- [License](#-license)
- [Author](#-author)

---

## 🎯 Overview

**MediaMS** manages the lifecycle of binary files uploaded within the HMS ecosystem. Whether a doctor is uploading a PDF prescription, or a patient is uploading a profile picture, the asset is routed to this service.

Instead of fragmenting file storage logic across `PharmacyMS`, `ProfileMS`, and `AppointmentMS`, all microservices delegate file persistence to `MediaMS`. This ensures uniform security, backup strategies, and prevents bloated databases in the domain services.

### Position in the HMS Ecosystem

```
                    ┌──────────────────────────────────────────────────────────────┐
                    │                      GatewayMS (:9000)                       │
                    │                  (Validates JWT & Routes)                    │
                    └─────────┬────────────────────────────────────────────────────┘
                              │
                    /media/** │ X-Secret-Key: SECRET
                              ▼
                    ┌──────────────────────────────────────────────────────────────┐
                    │                         MediaMS (:8084)                      │
                    │                                                              │
                    │  [ Controller ] ──▶ [ Service ] ──▶ [ Repository (BLOB) ]    │
                    └──────────────────────────────────────────────────────────────┘
```

### Business Responsibilities

| Responsibility | Implementation |
|---|---|
| **Binary File Persistence** | Accepts `MultipartFile` uploads and converts them to byte arrays |
| **Asset Retrieval** | Serves raw byte streams with appropriate `Content-Type` and `Content-Disposition` headers |
| **Storage Abstraction** | Entity structured with a `Storage` Enum to allow future cloud adapter implementations |

---

## ✨ Key Features

| Feature | Implementation | Status |
|---|---|---|
| Multipart File Upload | `POST /media/upload` accepts `multipart/form-data` | ✅ |
| Native File Download | `GET /media/{id}` serves binary data directly to the browser | ✅ |
| Database BLOB Storage | `@Lob byte[] data` mapped to MySQL `LONGBLOB` | ✅ |
| Extensible Storage Model | `Storage.DB` enum in place, ready for `Storage.S3` | ✅ |
| Internal Security | Rejects traffic lacking the Gateway's `X-Secret-Key` header | ✅ |

---

## 🏗 Architecture

### Component Diagram

```mermaid
graph TD
    Client((Client App)) -->|Upload File| Gateway[GatewayMS]
    Gateway -->|Forward with Secret| Controller[MediaController]
    Controller -->|MultipartFile| Service[MediaServiceImpl]
    Service -->|Build Entity| Entity[MediaFile Entity]
    Service -->|Save| Repo[MediaFileRepository]
    Repo -->|JPA/Hibernate| DB[(MySQL: mediadb)]
```

### Separation of Concerns
1. **Controller**: Handles HTTP request mapping, extracts `MultipartFile`, builds `ResponseEntity` with `HttpHeaders.CONTENT_DISPOSITION` for downloads.
2. **Service**: Extracts bytes from the file, captures metadata (name, size, type), builds the entity, and maps the saved entity back to a DTO.
3. **Repository**: Simple interface extending `JpaRepository` for CRUD operations.

---

## 📁 Project Structure

```
media/src/main/java/com/hms/media/
├── config/
│   ├── CorsConfig.java               # Global CORS configuration
│   ├── FeignClientInterceptor.java   # Propagates X-Secret-Key for outgoing Feign calls
│   └── SecurityConfig.java           # Enforces X-Secret-Key requirement
├── controller/
│   └── MediaController.java          # Exposes /media endpoints
├── dto/
│   └── MediaFileDTO.java             # Safe object excluding raw bytes
├── entity/
│   └── MediaFile.java                # JPA entity representing a stored asset
├── enums/
│   └── Storage.java                  # Enum: DB, S3, GC, AC (Google Cloud, Azure Cloud)
├── exception/
│   └── HmsException.java             # Custom business exception
├── repository/
│   └── MediaFileRepository.java      # Spring Data JPA interface
├── service/
│   ├── MediaService.java             # Interface contract
│   └── impl/
│       └── MediaServiceImpl.java     # Core storage logic
├── utility/
│   ├── ErrorInfo.java                # Standardized error payload
│   └── ExceptionControllerAdvice.java# Global exception handler
└── MediaApplication.java             # Spring Boot bootstrap
```

---

## 📦 Domain Model

The domain is focused on a single entity representing the stored file and its metadata.

```mermaid
erDiagram
    MediaFile {
        Long id PK
        String name "Original filename"
        String type "MIME type (e.g., image/jpeg)"
        Long size "File size in bytes"
        byte[] data "LOB payload"
        Storage storage "Enum (DB, S3, etc.)"
        LocalDateTime createdAt "Auto-generated"
    }
```

### Entity Attributes

| Attribute | JPA Annotation | Purpose |
|---|---|---|
| `id` | `@Id @GeneratedValue` | Unique identifier used for file retrieval |
| `data` | `@Lob` | Instructs JPA to use a Large Object data type (e.g., `LONGBLOB` in MySQL) to store the raw bytes |
| `storage` | `@Enumerated(EnumType.STRING)` | Tracks *where* this specific file is stored. Currently defaults to `DB`. |
| `createdAt`| `@CreationTimestamp` | Automatically populated timestamp of upload |

---

## 🔌 API Reference

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/media/upload` | Uploads a file and returns its metadata |
| `GET` | `/media/{id}` | Downloads the file binary |

### 1. Upload File

**Endpoint:** `POST /media/upload`  
**Content-Type:** `multipart/form-data`

#### Request Example

```http
POST /media/upload HTTP/1.1
Host: localhost:8084
Content-Type: multipart/form-data; boundary=----WebKitFormBoundary7MA4YWxkTrZu0gW
X-Secret-Key: SECRET

------WebKitFormBoundary7MA4YWxkTrZu0gW
Content-Disposition: form-data; name="file"; filename="report.pdf"
Content-Type: application/pdf

<binary file data>
------WebKitFormBoundary7MA4YWxkTrZu0gW--
```

#### Response Example (201 Created)

Returns the safe `MediaFileDTO` (excluding the actual binary data).

```json
{
  "id": 15,
  "name": "report.pdf",
  "type": "application/pdf",
  "size": 1048576
}
```

### 2. Download File

**Endpoint:** `GET /media/{id}`

#### Request Example

```http
GET /media/15 HTTP/1.1
X-Secret-Key: SECRET
```

#### Response Example (200 OK)

The response body contains the raw binary stream. The headers instruct the browser on how to handle it.

```http
HTTP/1.1 200 OK
Content-Type: application/pdf
Content-Disposition: attachment; filename="report.pdf"

<binary file data>
```

#### Error Response (404 Not Found)

If the ID does not exist, an empty `404 Not Found` is returned.

---

## 🧠 Business Logic

### `MediaServiceImpl.java`

**Upload Flow:**
1. Accepts a `MultipartFile`.
2. Extracts metadata: `getOriginalFilename()`, `getContentType()`, `getSize()`.
3. Extracts binary data: `getBytes()` (Note: This loads the entire file into RAM, see *Developer Notes*).
4. Defaults the `Storage` enum to `Storage.DB`.
5. Persists via the repository.
6. Maps the saved entity to a `MediaFileDTO` for a lightweight response.

**Download Flow:**
1. Retrieves the entity via `findById()`.
2. Returns an `Optional<MediaFile>` directly to the controller.

---

## 🗄️ Data Access Layer

### `MediaFileRepository.java`

A standard `JpaRepository<MediaFile, Long>`. No custom queries are currently required, as access is exclusively ID-based.

```java
public interface MediaFileRepository extends JpaRepository<MediaFile, Long> {
}
```

---

## 📬 DTO Layer

### `MediaFileDTO.java`

Used exclusively for the upload response to prevent serializing the massive `byte[] data` array back to the client.

| Field | Purpose |
|---|---|
| `id` | Needed by client applications to store the reference (e.g., saving `profilePictureId` in `ProfileMS`) |
| `name` | Original file name |
| `type` | MIME type |
| `size` | Size in bytes |

---

## 🛡️ Exception Handling

The application uses an `@RestControllerAdvice` (`ExceptionControllerAdvice`) to trap runtime exceptions globally.

### Handled Exceptions
1. **`HmsException`**: Custom business exception class. Mapped to `400 Bad Request`.
2. **`Exception`**: Catch-all for unexpected server errors. Mapped to `500 Internal Server Error`.

**Sample Error Response:**
```json
{
  "errorMessage": "Internal Server Error occurred",
  "errorCode": 500,
  "timestamp": "2026-06-14T10:15:30.000"
}
```

---

## 🔒 Security

MediaMS operates in a "Zero Trust" internal network. It relies on the API Gateway to authenticate users (via JWT) before traffic arrives.

### `SecurityConfig.java`

Spring Security is explicitly configured to **deny all traffic** unless the request contains the internal secret header injected by GatewayMS.

```java
http.authorizeHttpRequests(auth -> auth
    .requestMatchers(request -> "SECRET".equals(request.getHeader("X-Secret-Key")))
    .permitAll()
    .anyRequest().denyAll()
);
```

> **Result:** No one can bypass the API Gateway to upload or download files directly from MediaMS on port `8084`.

---

## ⚙️ Configuration

### `application.properties`

| Property | Value | Description |
|---|---|---|
| `spring.application.name` | `media` | Application identity |
| `server.port` | `8084` | Execution port |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/mediadb` | Database URL |
| `spring.jpa.hibernate.ddl-auto` | `update` | Automatically updates the schema on startup |

---

## 🚀 Build and Run

### Prerequisites

| Requirement | Version |
|---|---|
| JDK | 21+ |
| Maven | 3.8+ |
| MySQL | 8.0+ (Running on `:3306`) |
| Config Server | Running on `:8888` (Optional, depending on environment) |
| Eureka Server | Running on `:8761` |

### Database Setup

```sql
CREATE DATABASE mediadb;
```

### Commands

```bash
# Clean build
mvn clean install

# Run service
# Ensure DB credentials are set in the environment
DB_USERNAME=root DB_PASSWORD=your_password mvn spring-boot:run
```

---

## 🌿 Environment Variables

| Variable | Description | Required |
|---|---|---|
| `DB_USERNAME` | MySQL database username | Yes |
| `DB_PASSWORD` | MySQL database password | Yes |

---

## 📐 Design Principles

| Principle | Implementation |
|---|---|
| **Separation of Concerns** | Isolated all binary storage logic away from functional domain microservices. |
| **Open-Closed Principle (OCP)** | The `Storage` enum and `MediaFile` entity structure are designed to allow adding Cloud Storage implementations (S3, GC) without altering the existing Database logic (using the Adapter pattern as noted in the source). |
| **Statelessness** | Files are persisted directly to the database, meaning multiple instances of MediaMS can run simultaneously behind a load balancer without relying on local file system state. |

---

## 🛠 Developer Notes

1. **Memory Considerations (`getBytes()`):** The current implementation uses `file.getBytes()` to load the entire uploaded file into application RAM before saving it to the database. While fine for small PDFs and avatars, uploading a large video (e.g., 500MB) will cause an `OutOfMemoryError`. 
2. **Database Bloat:** Using MySQL `@Lob` to store files is an excellent starting point, but it will rapidly increase the size of `mediadb`, impacting backup times and database performance.
3. **Download Caching:** The `GET /{id}` endpoint currently reads from the database on every request. Consider adding HTTP `Cache-Control` headers or an intermediate Redis cache.

---

## 🔮 Future Enhancements

| Enhancement | Rationale |
|---|---|
| **AWS S3 / Cloud Storage Adapter** | Implement a `StorageService` interface. Create an `S3StorageServiceImpl`. When files are uploaded, stream them directly to S3 and save the S3 URL in the database instead of the `byte[]` payload. This resolves both the RAM and Database Bloat issues mentioned above. |
| **Streaming Uploads/Downloads** | Refactor the controller to use `InputStreamResource` and Spring WebFlux features to stream data to/from the database in chunks, preventing RAM exhaustion on large files. |
| **File Validation** | Add validation logic to reject unsafe MIME types (e.g., `.exe`, `.bat`) or files exceeding a certain size limit (e.g., > 10MB). |
| **Presigned URLs** | Instead of proxying file bytes through MediaMS on download, generate temporary presigned URLs to cloud storage, offloading bandwidth costs to the CDN. |

---

## 🤝 Contributing

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/s3-storage-adapter`
3. Commit with a meaningful message: `git commit -m 'feat: implement AWS S3 storage adapter'`
4. Push to your branch: `git push origin feature/s3-storage-adapter`
5. Open a Pull Request against `main`.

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
