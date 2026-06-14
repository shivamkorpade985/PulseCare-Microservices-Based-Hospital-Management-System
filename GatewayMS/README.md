<p align="center">
  <img src="https://img.shields.io/badge/Service-GatewayMS-4A90D9?style=for-the-badge&labelColor=1a5276" alt="API Gateway"/>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Spring_Cloud-2023.0.3-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring Cloud"/>
  <img src="https://img.shields.io/badge/Security-JWT-blueviolet?style=for-the-badge&logo=jsonwebtokens&logoColor=white" alt="JWT"/>
  <img src="https://img.shields.io/badge/Version-0.0.1--SNAPSHOT-1a5276?style=for-the-badge" alt="Version"/>
  <img src="https://img.shields.io/badge/License-MIT-lightgrey?style=for-the-badge" alt="MIT License"/>
</p>

<h1 align="center">🚪 GatewayMS — API Gateway & Security Terminus</h1>

<p align="center">
  <strong>
    The unified entry point for the PulseCare Hospital Management System.<br/>
    Built on Spring Cloud Gateway (Reactive), it handles dynamic routing, cross-origin resource sharing (CORS),
    and centralized JWT authentication. It shields the internal microservices from the public internet, 
    propagating trust via internal secret headers.
  </strong>
</p>

<p align="center">
  <a href="#-overview">Overview</a> •
  <a href="#-architecture">Architecture</a> •
  <a href="#-security">Security</a> •
  <a href="#-build-and-run">Getting Started</a>
</p>

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Key Features](#-key-features)
- [Architecture](#-architecture)
- [Project Structure](#-project-structure)
- [Security & Authentication](#-security)
- [Routing Rules](#-routing-rules)
- [Configuration](#-configuration)
- [Exception Handling](#-exception-handling)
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

**GatewayMS** is the front door to the PulseCare microservice ecosystem. Instead of client applications (web, mobile) communicating directly with individual microservices (which creates tight coupling and security risks), all traffic routes through the API Gateway.

The Gateway is strictly an **infrastructure and security component**. It contains no business logic. Its primary jobs are resolving Eureka logical names to physical addresses and parsing JWTs to enforce authentication before requests ever reach the domain services.

### Position in the HMS Ecosystem

```
                               ┌──────────────────────┐
                               │     Client App       │
                               │  (React / Angular)   │
                               └──────────┬───────────┘
                                          │
                                    HTTP / REST
                               (Authorization: Bearer)
                                          │
                    ┌─────────────────────▼────────────────────────┐
                    │                GatewayMS                     │
                    │        (JWT Validation & Routing)            │
                    └─────────────────────┬────────────────────────┘
                                          │
                 ┌────────────────────────┼────────────────────────┐
                 │                        │                        │
       X-Secret-Key: SECRET     X-Secret-Key: SECRET     X-Secret-Key: SECRET
                 │                        │                        │
                 ▼                        ▼                        ▼
      ┌────────────────────┐   ┌────────────────────┐   ┌────────────────────┐
      │      UserMS        │   │    PharmacyMS      │   │   AppointmentMS    │
      │     (:8080)        │   │      (:8083)       │   │      (:8082)       │
      └────────────────────┘   └────────────────────┘   └────────────────────┘
```

### Business Responsibilities

| Responsibility | Implementation |
|---|---|
| **Centralized Authentication** | Intercepts requests, parses JWTs via `TokenFilter`, blocks invalid tokens |
| **Internal Trust Propagation** | Strips external JWTs, injects `X-Secret-Key: SECRET` for downstream trust |
| **Dynamic Routing** | Uses Eureka (`lb://`) to route requests to appropriate microservices |
| **Public Endpoint Bypass** | Explicitly bypasses JWT checks for `/user/login` and `/user/register` |

---

## ✨ Key Features

| Feature | Implementation | Status |
|---|---|---|
| Reactive API Gateway | `spring-cloud-starter-gateway` (Netty-based, non-blocking) | ✅ |
| Centralized JWT Validation | Custom `TokenFilter` parses `jjwt` tokens using `${jwt.secret}` | ✅ |
| Eureka Integration | Discovers downstream services dynamically (`lb://ServiceName`) | ✅ |
| Config Server Integration | Fetches configuration properties dynamically | ✅ |
| Internal Network Security | Injects `X-Secret-Key` header into downstream requests | ✅ |
| Bypass for Auth Routes | Excludes `/user/login` and `/user/register` from token checks | ✅ |

---

## 🏗 Architecture

### Request Flow and Security Handshake

The Gateway acts as the boundary between the untrusted public internet and the trusted internal network.

```mermaid
sequenceDiagram
    participant Client
    participant GW as GatewayMS (TokenFilter)
    participant Downstream as Microservice (e.g., PharmacyMS)

    alt Request to Public Route
        Client->>GW: POST /user/login
        Note over GW: Bypass JWT check
        GW->>GW: Inject X-Secret-Key: SECRET
        GW->>Downstream: POST /user/login (with Secret)
        Downstream-->>GW: JWT Token
        GW-->>Client: JWT Token
    else Request to Protected Route
        Client->>GW: GET /pharmacy/inventory<br/>Authorization: Bearer <token>
        Note over GW: Parse JWT with signature secret
        
        alt JWT Invalid or Missing
            GW-->>Client: 500 RuntimeException (Token is Invalid)
        else JWT Valid
            GW->>GW: Inject X-Secret-Key: SECRET
            GW->>Downstream: GET /pharmacy/inventory (with Secret)
            Downstream-->>GW: JSON Response
            GW-->>Client: JSON Response
        end
    end
```

---

## 📁 Project Structure

Because GatewayMS is purely an infrastructure routing layer, the project structure is incredibly minimal.

```
GatewayMS/
├── pom.xml                                       # Spring Cloud Gateway & JJWT dependencies
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/hms/gateway/
    │   │       ├── GatewayMsApplication.java     # Entry point
    │   │       └── filter/
    │   │           └── TokenFilter.java          # Custom JWT validation filter
    │   └── resources/
    │       └── application.properties            # Local config (routes fetched from Config Server)
    └── test/
        └── java/
            └── com/gateway/
                └── GatewayMsApplicationTests.java
```

### Responsibility Summary

| Package / File | Responsibility |
|---|---|
| `GatewayMsApplication` | Standard Spring Boot bootstrap. |
| `TokenFilter` | Custom `AbstractGatewayFilterFactory`. Intercepts HTTP requests, validates JWT Bearer tokens, and injects internal security headers. |
| `application.properties` | Bootstraps the connection to the Config Server. Most routing logic is expected to be delivered dynamically from the Config Server. |

---

## 🔐 Security & Authentication

### The `TokenFilter`

The core logic of the Gateway resides in the `TokenFilter.java` class. It implements `AbstractGatewayFilterFactory` to hook into the reactive Spring Cloud Gateway filter chain.

**Validation Steps:**
1. **Public Route Bypass:** Checks if the path is `/user/login` or `/user/register`. If so, it immediately injects the `X-Secret-Key` header and forwards the request without checking for a token.
2. **Header Check:** Ensures the `Authorization` header exists and starts with `Bearer `. Throws a `RuntimeException` if missing or malformed.
3. **Signature Validation:** Uses `io.jsonwebtoken.Jwts` to parse the token against the `SECRET` configured in the environment (`${jwt.secret}`). 
4. **Header Injection:** If validation succeeds, it mutates the request to include `X-Secret-Key: SECRET` and forwards it to the downstream microservice.

> **Why inject a Secret Key?**
> The microservices (like `AppointmentMS` and `PharmacyMS`) do not parse JWTs. They use Spring Security to simply check for the presence of `X-Secret-Key: SECRET`. This shifts the CPU-intensive cryptographic validation entirely to the Gateway, allowing the microservices to remain fast and stateless.

---

## 🛤 Routing Rules

While the local `application.properties` contains mostly commented-out routing rules (indicating they are managed by the remote Config Server), the structural pattern is standardized across the ecosystem:

| Target Service | Gateway Predicate Path | Eureka Logical ID |
|---|---|---|
| **UserMS** | `/user/**` | `lb://UserMS` |
| **ProfileMS** | `/profile/**` | `lb://ProfileMS` |
| **AppointmentMS** | `/appointment/**` | `lb://Appointment` |
| **PharmacyMS** | `/pharmacy/**` | `lb://PharmacyMS` |
| **MediaMS** | `/media/**` | `lb://media` |

All these routes automatically apply the `TokenFilter`.

---

## ⚙️ Configuration

### `application.properties`

| Property | Value | Description |
|---|---|---|
| `spring.application.name` | `GatewayMS` | Service identity |
| `spring.config.import` | `configserver:http://localhost:8888` | Fetches dynamic properties from Config Server |

*Note: The actual port (`9000`), CORS configurations, JWT secret, and full routing tables are managed via the centralized Config Server repository to allow dynamic updates without rebuilding the Gateway.*

---

## 🚨 Exception Handling

Currently, `TokenFilter` throws raw `RuntimeException`s for authentication failures:
- `new RuntimeException("Missing Authorization Header")`
- `new RuntimeException("Invalid Authorization Header")`
- `new RuntimeException("Token is Invalid")`

Because this is a reactive application (WebFlux), these exceptions result in a generic `500 Internal Server Error` response to the client. *See Developer Notes for recommendations on improving this.*

---

## 🚀 Build and Run

### Prerequisites

| Requirement | Version |
|---|---|
| JDK | 21+ |
| Maven | 3.8+ |

### Infrastructure Startup Order

The Gateway must start **last**, after the Config Server, Eureka, and at least some of the microservices have initialized.

```
1. Config Server  (:8888)  
2. Eureka Server  (:8761)  
3. Microservices  (UserMS, PharmacyMS, etc.)
4. GatewayMS      (:9000)  — this service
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
java -jar target/GatewayMS-0.0.1-SNAPSHOT.jar
```

---

## 🌿 Environment Variables

| Variable | Description | Required |
|---|---|---|
| `JWT_SECRET` | The cryptographic secret used to sign and verify JWT tokens. Must match the secret used by `UserMS`. | Yes (via Config Server) |

---

## 📊 Observability

While the Gateway does not actively define business metrics, as the ingress point for all traffic, it is the most critical service for observability in a production environment. 

> *Note: Actuator is not currently included in the `pom.xml`. See Future Enhancements.*

---

## 📐 Design Principles

| Principle | Implementation |
|---|---|
| **Separation of Concerns** | Authentication logic is isolated to the Gateway. Downstream services do not need to implement JWT libraries or validate signatures. |
| **Non-Blocking I/O** | Utilizes Spring Cloud Gateway's reactive Netty server, allowing it to handle thousands of concurrent connections efficiently without thread exhaustion. |
| **Zero Trust Internal Network** | Even though the Gateway protects the perimeter, internal services still demand an `X-Secret-Key` header, ensuring they cannot be accessed directly bypassing the Gateway. |

---

## 🛠 Developer Notes

1. **Reactive Pipeline Caveat:** GatewayMS is built on Spring WebFlux. You **cannot** introduce blocking operations (like traditional JDBC database calls or blocking HTTP clients) inside the `TokenFilter` or anywhere else in this project. Doing so will block the Netty event loop and crash the gateway under load.
2. **Error Responses:** Throwing `RuntimeException` in a reactive filter chain results in unformatted 500 error pages. This should be refactored to catch exceptions and mutate the `ServerHttpResponse` directly to return a `401 Unauthorized` status code with a proper JSON payload.
3. **Hardcoded Bypass Routes:** The public paths (`/user/login`, `/user/register`) are hardcoded inside `TokenFilter.java`. If the `UserMS` team changes their endpoint structure, the Gateway must be recompiled. These should be moved to application properties.

---

## 🔮 Future Enhancements

| Enhancement | Rationale |
|---|---|
| **Rate Limiting** | Uncomment and configure `RequestRateLimiter` using Redis. This is a critical production requirement to prevent DDoS and brute-force attacks against the authentication endpoints. |
| **Proper 401 Responses** | Refactor `TokenFilter` to return standard `401 Unauthorized` HTTP status codes instead of `500 Internal Server Error` when tokens are invalid. |
| **Distributed Tracing** | Integrate Micrometer/Zipkin. The Gateway should generate a Trace ID and inject it into the headers so requests can be tracked across the entire microservice ecosystem. |
| **Actuator & Metrics** | Add `spring-boot-starter-actuator` to expose `/actuator/gateway/routes` and expose Prometheus metrics for routing performance. |
| **Externalized Public Routes** | Move the hardcoded `/user/login` paths into `application.yml` as a list of `jwt.ignored-paths`. |

---

## 🤝 Contributing

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/rate-limiting`
3. Commit with a meaningful message: `git commit -m 'feat: implement redis rate limiting'`
4. Push to your branch: `git push origin feature/rate-limiting`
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
