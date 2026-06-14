<p align="center">
  <img src="https://img.shields.io/badge/Service-EurekaServer-4A90D9?style=for-the-badge&labelColor=1a5276" alt="Eureka Server"/>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Spring_Cloud-2023.0.3-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring Cloud"/>
  <img src="https://img.shields.io/badge/Version-0.0.1--SNAPSHOT-1a5276?style=for-the-badge" alt="Version"/>
  <img src="https://img.shields.io/badge/License-MIT-lightgrey?style=for-the-badge" alt="MIT License"/>
</p>

<h1 align="center">🌐 Eureka Server — Service Discovery & Registry</h1>

<p align="center">
  <strong>
    The central nerve center of the PulseCare Hospital Management System microservice architecture.<br/>
    Provides dynamic service discovery, registration, and health monitoring. Enables all downstream
    microservices and the API Gateway to locate and communicate with each other seamlessly without
    hardcoded IP addresses.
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
- [Observability](#-observability)
- [Design Principles](#-design-principles)
- [Developer Notes](#-developer-notes)
- [Future Enhancements](#-future-enhancements)
- [Contributing](#-contributing)
- [License](#-license)
- [Author](#-author)

---

## 🎯 Overview

**Eureka Server** is the service registry for the PulseCare Hospital Management System. Built on Netflix Eureka (via Spring Cloud), it acts as a dynamic phonebook for microservices. 

Whenever a service (like `PharmacyMS`, `ProfileMS`, or the `API Gateway`) starts up, it registers its physical location (IP and port) with this Eureka Server. When one service needs to call another (e.g., `AppointmentMS` calling `ProfileMS` via Feign), it asks Eureka for the destination's address.

### Position in the HMS Ecosystem

```
                    ┌──────────────────────────────────────────────────────────────┐
                    │                      Eureka Server (:8761)                   │
                    │                                                              │
                    │            [Maintains registry of all active nodes]          │
                    └─────────┬───────────────────────────────┬────────────────────┘
                              │                               │
               ┌──────────────┴────────────────┐              │
               │                               │              │
      ┌────────▼─────────┐          ┌──────────▼─────────┐    │     ┌────────────────────┐
      │  API Gateway     │          │    PharmacyMS      │    └────▶│   AppointmentMS    │
      │    (:9000)       │          │      (:8083)       │          │      (:8082)       │
      └──────────────────┘          └────────────────────┘          └────────────────────┘
```

### Business Responsibilities

| Responsibility | Implementation |
|---|---|
| **Service Registration** | Accepts heartbeat registrations from all client microservices |
| **Service Discovery** | Provides address resolution for inter-service Feign calls and API Gateway routing |
| **Health Monitoring** | Evicts nodes that fail to send periodic heartbeats |
| **Load Balancing Support** | Provides instance lists to client-side load balancers (Spring Cloud LoadBalancer) |

---

## ✨ Key Features

| Feature | Implementation | Status |
|---|---|---|
| Standalone Eureka Server | `@EnableEurekaServer` in main class | ✅ |
| Self-Registration Disabled | `eureka.client.register-with-eureka=false` | ✅ |
| Registry Fetch Disabled | `eureka.client.fetch-registry=false` | ✅ |
| Web UI Dashboard | Accessible at `http://localhost:8761` | ✅ |
| Spring Boot DevTools | Hot-reloading enabled during development | ✅ |

---

## 🏗 Architecture

### Component Interaction

The Eureka Server follows a standard client-server discovery model. It does not actively ping microservices; instead, microservices actively push their status (heartbeats) to Eureka.

```mermaid
sequenceDiagram
    participant ProfileMS
    participant ApptMS as AppointmentMS
    participant Eureka as Eureka Server (:8761)

    Note over ProfileMS, Eureka: Phase 1: Startup & Registration
    ProfileMS->>Eureka: Register (App: ProfileMS, Port: 8081)
    ApptMS->>Eureka: Register (App: AppointmentMS, Port: 8082)
    
    loop Every 30 seconds
        ProfileMS->>Eureka: Heartbeat (I am alive)
        ApptMS->>Eureka: Heartbeat (I am alive)
    end

    Note over ProfileMS, Eureka: Phase 2: Discovery & Invocation
    ApptMS->>Eureka: Request: Where is ProfileMS?
    Eureka-->>ApptMS: Response: host:port (localhost:8081)
    ApptMS->>ProfileMS: GET /profile/doctor/exists/5
```

---

## 📁 Project Structure

The project is a purpose-built, infrastructure-only Spring Boot application. It contains zero business logic and relies entirely on auto-configuration.

```
Eureka-Server/
├── pom.xml                                     # Defines Spring Cloud Eureka Server dependencies
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/hms/eureka_server/
    │   │       └── EurekaServerApplication.java# Entry point with @EnableEurekaServer
    │   └── resources/
    │       └── application.properties          # Port and standalone mode configuration
    └── test/
        └── java/
            └── com/eureka_server/
                └── EurekaServerApplicationTests.java # Context load test
```

### Responsibility Summary

| Package / File | Responsibility |
|---|---|
| `EurekaServerApplication` | Bootstraps the application and activates the Eureka Server auto-configuration. |
| `application.properties` | Defines the port (`8761`) and explicitly configures standalone mode (disabling peer replication). |
| `pom.xml` | Manages dependencies: `spring-cloud-starter-netflix-eureka-server`, `spring-boot-starter-web`. |

---

## ⚙️ Configuration

The Eureka Server is configured in **standalone mode**, meaning it does not attempt to replicate its state to other Eureka instances.

### `application.properties`

| Property | Value | Description |
|---|---|---|
| `spring.application.name` | `Eureka-Server` | Service identity |
| `server.port` | `8761` | Standard port for Spring Cloud Eureka Servers |
| `eureka.client.register-with-eureka` | `false` | Tells the server NOT to register itself as a client in its own registry |
| `eureka.client.fetch-registry` | `false` | Tells the server NOT to attempt to pull a registry from other peer nodes |

> **Why `false`?** If these values were left to their defaults (`true`), this standalone server would constantly throw errors attempting to find other Eureka servers to sync with. Setting them to `false` is required for a single-node deployment.

---

## 🚀 Build and Run

### Prerequisites

| Requirement | Version |
|---|---|
| JDK | 21+ |
| Maven | 3.8+ |

### Infrastructure Startup Order

The Eureka Server must be started **second** in the infrastructure sequence (immediately after the Config Server) or **first** if the Config Server is not being utilized. All downstream microservices will fail to register if Eureka is down during their startup phase.

```
1. Config Server  (:8888)  — configuration properties
2. Eureka Server  (:8761)  — this service
3. Microservices  (Profile, Pharmacy, Appointment, etc.)
4. API Gateway    (:9000)  — routing rules depend on Eureka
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
java -jar target/Eureka-Server-0.0.1-SNAPSHOT.jar
```

---

## 📊 Observability

### Eureka Dashboard

When running locally, Netflix Eureka provides a built-in UI dashboard.
Access it via your browser at: **`http://localhost:8761`**

The dashboard displays:
- System status and uptime
- List of currently registered application instances (e.g., `PHARMACYMS`, `PROFILEMS`)
- General instance info (memory, CPUs, replication details)

---

## 📐 Design Principles

| Principle | Implementation |
|---|---|
| **High Cohesion, Low Coupling** | Eureka removes the need for microservices to know each other's physical IP addresses, decoupling the network topology from the application code. |
| **Convention over Configuration** | Standard port (`8761`) and standard Spring Cloud annotations are used without custom overrides. |

---

## 🛠 Developer Notes

1. **Self-Preservation Mode:** By default, Eureka enters "Self-Preservation Mode" if it stops receiving heartbeats from a large percentage of its clients (assuming a network partition rather than service crashes). During local development where services are frequently started and stopped, you may see a massive red warning on the dashboard: `RENEWALS ARE LESSER THAN THE THRESHOLD`. This is normal and harmless in a dev environment.
2. **Missing Actuator:** Unlike the Config Server, this service does not include `spring-boot-starter-actuator`. Health checks are inferred entirely through the Eureka UI.

---

## 🔮 Future Enhancements

| Enhancement | Rationale |
|---|---|
| **High Availability (Peer Awareness)** | Deploy multiple Eureka instances and configure them to peer with each other (`defaultZone` pointing to peers). This eliminates the registry as a single point of failure in production. |
| **Disable Self-Preservation in Dev** | Add `eureka.server.enable-self-preservation=false` to clean up the dashboard warnings during local development. |
| **Security / Basic Auth** | Add Spring Security with Basic Authentication to protect the `8761` dashboard and registry endpoints from unauthorized access in higher environments. |
| **Dockerization** | Containerize the service for deployment in cloud environments. |

---

## 🤝 Contributing

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/your-feature-name`
3. Commit with a meaningful message: `git commit -m 'feat: disable self-preservation in dev profile'`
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
