<p align="center">
  <img src="https://img.shields.io/badge/Service-ConfigServer-4A90D9?style=for-the-badge&labelColor=1a5276" alt="Config Server"/>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Spring_Cloud-2023.0.3-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring Cloud"/>
  <img src="https://img.shields.io/badge/Actuator-Enabled-success?style=for-the-badge&logo=statuspage&logoColor=white" alt="Actuator"/>
  <img src="https://img.shields.io/badge/Version-0.0.1--SNAPSHOT-1a5276?style=for-the-badge" alt="Version"/>
  <img src="https://img.shields.io/badge/License-MIT-lightgrey?style=for-the-badge" alt="MIT License"/>
</p>

<h1 align="center">⚙️ Config Server — Centralized Configuration Management</h1>

<p align="center">
  <strong>
    The foundational configuration authority for the PulseCare Hospital Management System.<br/>
    Provides centralized, externalized configuration management across all microservices,
    backed by a secure GitHub repository. Ensures consistent, dynamic, and version-controlled
    property distribution across the entire infrastructure footprint.
  </strong>
</p>

<p align="center">
  <a href="#-overview">Overview</a> •
  <a href="#-architecture">Architecture</a> •
  <a href="#-build-and-run">Getting Started</a>
</p>

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Key Features](#-key-features)
- [Architecture](#-architecture)
- [Project Structure](#-project-structure)
- [Configuration](#-configuration)
- [Build and Run](#-build-and-run)
- [Environment Variables](#-environment-variables)
- [Observability](#-observability)
- [Design Principles](#-design-principles)
- [Developer Notes](#-developer-notes)
- [Future Enhancements](#-future-enhancements)
- [Contributing](#-contributing)
- [License](#-license)
- [Author](#-author)

---

## 🎯 Overview

**Config Server** acts as the central property registry for the PulseCare Hospital Management System. Built on Spring Cloud Config, it serves as an HTTP resource-based API for external configuration (name-value pairs or equivalent YAML content).

By externalizing configuration from individual microservice codebases (like `PharmacyMS`, `ProfileMS`, `UserMS`, and `AppointmentMS`), the Config Server enables the entire ecosystem to be managed, updated, and audited from a single point of truth—a remote Git repository.

### Position in the HMS Ecosystem

```
                    ┌──────────────────────────────────────────────────────────────┐
                    │                      Config Server (:8888)                   │
                    │                                                              │
                    │            [Fetches properties on service startup]           │
                    └──────────────────────────┬───────────────────────────────────┘
                                               │
               ┌───────────────────────────────┼───────────────────────────────┐
               │                               │                               │
               ▼                               ▼                               ▼
    ┌────────────────────┐          ┌────────────────────┐          ┌────────────────────┐
    │     ProfileMS      │          │    PharmacyMS      │          │   AppointmentMS    │
    │      (:8081)       │          │      (:8083)       │          │      (:8082)       │
    └────────────────────┘          └────────────────────┘          └────────────────────┘
```

### Business Responsibilities

| Responsibility | Implementation |
|---|---|
| **Centralized Property Management** | Serves configuration payloads to client microservices based on application name and profile |
| **Version Controlled Config** | Backed by a secure GitHub repository (`shivamkorpade985/HMS-config-server`) |
| **Secure Retrieval** | Uses `GIT_TOKEN` for authenticated access to the configuration repository |
| **Service Discovery Integration** | Registers with Eureka to allow clients to discover it via service registry |

---

## ✨ Key Features

| Feature | Implementation | Status |
|---|---|---|
| Native Spring Cloud Config Server | `@EnableConfigServer` in main application class | ✅ |
| Git Backend Integration | `spring.cloud.config.server.git.uri` configured for GitHub | ✅ |
| Secure Git Authentication | `username` and `password` injection via environment variables | ✅ |
| Clone On Start | `clone-on-start: true` ensures rapid property resolution on initial request | ✅ |
| Eureka Service Registration | `spring-cloud-starter-netflix-eureka-client` included | ✅ |
| Health Monitoring | Spring Boot Actuator endpoints enabled | ✅ |

---

## 🏗 Architecture

### Component Interaction

The Config Server operates using a standard Spring Cloud Config architectural pattern. Client microservices make an HTTP `GET` request to the Config Server upon startup, requesting properties specific to their `spring.application.name` and current active profiles.

```mermaid
sequenceDiagram
    participant MS as Microservice (e.g., PharmacyMS)
    participant CS as Config Server (:8888)
    participant Git as GitHub Config Repo

    Note over MS: Microservice startup sequence begins
    MS->>CS: GET /pharmacyms/default (Fetch properties)
    
    alt If clone-on-start completed
        CS->>CS: Read properties from local cloned repo
    else 
        CS->>Git: Authenticate with GIT_TOKEN
        Git-->>CS: Clone/Pull repository
        CS->>CS: Parse application.properties / YAML
    end
    
    CS-->>MS: JSON payload with resolved properties
    Note over MS: Properties injected into Spring Environment
    Note over MS: Microservice continues startup
```

---

## 📁 Project Structure

The project is intentionally lightweight, containing only the necessary configurations to bootstrap the Spring Cloud Config Server.

```
config-server/
├── pom.xml                                   # Defines Spring Cloud Config Server dependencies
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/hms/config_server/
    │   │       └── ConfigServerApplication.java  # Application entry point with @EnableConfigServer
    │   └── resources/
    │       └── application.yml                   # Git repository configuration and Eureka settings
    └── test/
        └── java/
            └── com/hms/config_server/
                └── ConfigServerApplicationTests.java # Context load test
```

### Responsibility Summary

| Package / File | Responsibility |
|---|---|
| `ConfigServerApplication` | Bootstraps the application and enables Config Server functionality. |
| `application.yml` | Defines the port (`8888`), Git backend connection details, and Eureka service URL. |
| `pom.xml` | Manages dependencies: `spring-cloud-config-server`, `eureka-client`, `actuator`. |

---

## ⚙️ Configuration

The core of the Config Server lies in its `application.yml`.

### `application.yml`

| Property | Value | Description |
|---|---|---|
| `spring.application.name` | `config-server` | Service identity |
| `server.port` | `8888` | Standard port for Spring Cloud Config Servers |
| `spring.cloud.config.server.git.uri` | `https://github.com/shivamkorpade985/HMS-config-server` | Remote repository containing the configuration files |
| `spring.cloud.config.server.git.username` | `shivamkorpade985` | GitHub username |
| `spring.cloud.config.server.git.password` | `${GIT_TOKEN}` | Authenticated Personal Access Token |
| `spring.cloud.config.server.git.default-label` | `main` | Default Git branch to pull from |
| `spring.cloud.config.server.git.clone-on-start`| `true` | Clones the repo immediately upon server startup, improving first-request latency |
| `eureka.client.service-url.defaultZone` | `http://localhost:8761/eureka` | Eureka registry address |

> **Security Note:** Property overrides (e.g., `jwt.secret: ${JWT_SECRET}`) are commented out in the current configuration, indicating that secrets are either managed directly within the config repo (not recommended for production) or supplied directly to the client applications via environment variables.

---

## 🚀 Build and Run

### Prerequisites

| Requirement | Version |
|---|---|
| JDK | 21+ |
| Maven | 3.8+ |
| Git | Latest |
| Eureka Server | Running on `:8761` (Optional, but recommended) |

### Infrastructure Startup Order

The Config Server must be the **first** microservice started in the HMS ecosystem (often immediately after or alongside Eureka), as all other services depend on it for their properties during bootstrap.

```
1. Eureka Server  (:8761)  — service registry
2. Config Server  (:8888)  — this service
3. Microservices  (Profile, Pharmacy, Appointment, etc.)
```

### Commands

```bash
# Clean build
mvn clean install

# Run tests
mvn clean test

# Start service (Ensure GIT_TOKEN is set in your environment)
mvn spring-boot:run

# Build fat JAR
mvn clean package -DskipTests
java -jar target/config-server-0.0.1-SNAPSHOT.jar
```

---

## 🌿 Environment Variables

| Variable | Description | Required |
|---|---|---|
| `GIT_TOKEN` | GitHub Personal Access Token for the `shivamkorpade985/HMS-config-server` repository | Yes |

> The Config Server requires the `GIT_TOKEN` environment variable to authenticate with GitHub. Without this, the server will fail to fetch the remote configurations.

---

## 📊 Observability

### Spring Actuator

`spring-boot-starter-actuator` is included. By default, it exposes the following endpoints:

| Endpoint | URL | Description |
|---|---|---|
| Health | `GET /actuator/health` | Verifies the Config Server is running. Often configured to also verify connectivity to the backing Git repository. |

---

## 📐 Design Principles

| Principle | Implementation |
|---|---|
| **Separation of Concerns** | Configuration data is entirely decoupled from application logic. |
| **Immutability** | Infrastructure configurations are treated as immutable, version-controlled artifacts in Git. |
| **Single Source of Truth** | A single repository holds configuration for all environments and services. |
| **Fail-Fast Bootstrapping** | `clone-on-start: true` ensures the server immediately validates its ability to connect to Git, rather than failing upon the first client request. |

---

## 🛠 Developer Notes

1. **Local Property Override:** The `spring.cloud.config.server.overrides` section is commented out in `application.yml`. If you need to force a specific property across all microservices (regardless of what is in the Git repo), you can uncomment this and provide the key-value pair.
2. **Git Repository Status:** During repository analysis, a `404 Not Found` response was observed when attempting to access the configured Git repository (`https://github.com/shivamkorpade985/HMS-config-server`). Ensure the repository exists and the `GIT_TOKEN` has appropriate read access. If the repository is private, the 404 is expected behavior for unauthenticated requests.
3. **No Database Dependencies:** Unlike the functional microservices, the Config Server does not define any `spring.datasource` or JPA dependencies, maintaining a minimal footprint.

---

## 🔮 Future Enhancements

| Enhancement | Rationale |
|---|---|
| **Spring Cloud Bus Integration** | Integrate Kafka or RabbitMQ with Spring Cloud Bus. This allows the Config Server to broadcast configuration change events (`/actuator/busrefresh`), enabling microservices to hot-reload properties without restarting. |
| **Symmetric/Asymmetric Encryption** | Enable property encryption in the Config Server. This allows sensitive properties (like database passwords) to be stored in the Git repository as encrypted strings (e.g., `{cipher}AQB...`), which the Config Server decrypts before serving. |
| **Native Profile Support for Local Dev** | Configure a `native` profile alongside the `git` profile, allowing the Config Server to serve properties from the local file system during development, removing the dependency on an internet connection or GitHub availability. |
| **Dockerization** | Containerize the service for deployment in cloud environments. |

---

## 🤝 Contributing

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/your-feature-name`
3. Commit with a meaningful message: `git commit -m 'feat: enable symmetric encryption'`
4. Push to your branch: `git push origin feature/your-feature-name`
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
