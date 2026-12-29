# Patient Management System – Microservices Architecture

A distributed Patient Management System built using **Java, Spring Boot, Spring Cloud, PostgreSQL, Apache Kafka, gRPC, Protocol Buffers, and Docker**.

The project demonstrates how independent microservices communicate through synchronous REST/gRPC calls and asynchronous event-driven messaging.

## Architecture Overview

The system consists of five microservices and an API Gateway.

### Architecture Diagram

### Architecture Diagram

![Patient Management Microservices Architecture](./Architecture-diagram.png)

### Microservices

| Service | Port | Responsibility |
|---|---:|---|
| API Gateway | 4004 | Central entry point and request routing |
| Patient Service | 4000 | Patient management and CRUD operations |
| Auth Service | 4005 | Authentication and JWT validation |
| Billing Service | 4001 / 9001 | Billing operations through REST and gRPC |
| Analytics Service | 4002 | Consumes and processes patient events |
| Kafka | 9092 / 9094 | Event streaming and message delivery |
| Kafbat UI | 8080 | Kafka monitoring and topic inspection |

*Ports listed are the project's configured service ports; some services are accessible only within the Docker network.*

## Technology Stack

**Backend**
- Java 21
- Spring Boot
- Spring Cloud
- Spring Web
- Spring Security
- Spring Data JPA

**Communication**
- REST APIs
- gRPC
- Protocol Buffers
- Apache Kafka
- Spring Kafka

**Database**
- PostgreSQL

**Security**
- JWT Authentication
- Spring Security

**Infrastructure and Tools**
- Docker
- Docker Networking
- Kafbat Kafka UI
- Postman
- Maven

## System Architecture and Communication

The project uses different communication patterns depending on the requirement.

### 1. API Gateway

The API Gateway acts as the single entry point for incoming client requests.

Responsibilities:
- Routes requests to the appropriate microservice.
- Centralizes API access.
- Integrates with the authentication flow.

Client requests are sent through:

`http://localhost:4004`

### 2. Authentication Service

The Auth Service handles user authentication and JWT-based security.

Responsibilities:
- User login.
- JWT generation.
- Token validation.
- Authentication support for protected endpoints.

### 3. Patient Service

The Patient Service manages patient information.

Responsibilities:
- Create patients.
- Retrieve patient records.
- Update patient information.
- Delete patient records.
- Publish patient-related events to Kafka.

Patient information is stored in PostgreSQL.

### 4. Billing Service – gRPC Communication

The Billing Service exposes a gRPC service for billing account operations.

The Patient Management system includes a gRPC contract:

**Service:** `BillingService`

**RPC:** `CreateBillingAccount`

Request:
- patientId
- name
- email

Response:
- accountId
- status

The gRPC server is available at:

`localhost:9001`

This demonstrates strongly typed, synchronous communication using Protocol Buffers.

### 5. Kafka – Event-Driven Communication

Apache Kafka handles asynchronous event messaging.

When a patient event is published, it is sent to the Kafka topic:

`patient-events`

The Patient Service acts as the producer.

The Analytics Service acts as the consumer.

The event contains:
- Patient ID
- Patient name
- Patient email
- Event type

Example event:

```text
patientId: "7230237e-bae5-411d-8395-7c583ec4f6e5"
name: "Rajesh"
email: "rajesh@example.com"
event_type: "PATIENT_CREATED"
```

The project uses Protocol Buffers for structured event representation.

### 6. Analytics Service

The Analytics Service subscribes to the `patient-events` Kafka topic.

Consumer group:

`analytics-service`

Responsibilities:
- Consume patient events.
- Parse incoming event messages.
- Extract patient information.
- Log the received event details.

This demonstrates asynchronous communication between independent microservices.

## REST API Documentation

All patient and authentication requests can be routed through the API Gateway.

### Authentication

**Login**

```http
POST /auth/login
```

Full URL:

`http://localhost:4004/auth/login`

Example request:

```json
{
  "email": "testuser@test.com",
  "password": "password123"
}
```

Expected result: Authentication response containing a JWT token.

### Patient APIs

All patient endpoints below use:

`http://localhost:4004`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/patients` | Create a patient |
| GET | `/api/patients` | Retrieve patients |
| PUT | `/api/patients/{id}` | Update a patient |
| DELETE | `/api/patients/{id}` | Delete a patient |

Protected requests require:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

Example patient creation request:

```json
{
  "name": "Rajesh",
  "email": "rajesh@example.com",
  "address": "Chennai",
  "dateOfBirth": "2000-01-15",
  "registeredDate": "2026-12-29"
}
```

*Use the actual request DTO fields and date formats configured in the project.*

## gRPC API

**Server:** `localhost:9001`

**Service:** `BillingService`

**Method:** `CreateBillingAccount`

Proto definition:

```text
billing-service/src/main/proto/billing_service.proto
```

Example request:

```json
{
  "patientId": "7230237e-bae5-411d-8395-7c583ec4f6e5",
  "name": "Rajesh",
  "email": "rajesh@example.com"
}
```

Example response:

```json
{
  "accountId": "12345",
  "status": "ACTIVE"
}
```

## Kafka Monitoring

The project uses Kafbat UI to inspect Kafka topics and messages.

**Kafbat UI:**

`http://localhost:8080`

To inspect patient events:

1. Open Kafbat UI.
2. Select the `local` Kafka cluster.
3. Navigate to Topics.
4. Open `patient-events`.
5. Inspect published messages, partitions, offsets, and timestamps.

### Analytics Consumer Verification

Check Analytics Service logs:

```powershell
docker logs analytics-service --tail 100
```

Expected log information:

```text
Received PatientEvent from Kafka

Patient ID: <patient-id>
Patient Name: Rajesh
Patient Email: rajesh@example.com
Event Type: PATIENT_CREATED
```

## Docker Setup

The project runs its microservices and supporting infrastructure in Docker containers.

### Check Running Containers

```powershell
docker ps
```

### Build Individual Service Images

Run from the project root:

```powershell
docker build -t patient-service:latest .\patient-service

docker build -t analytics-service:latest .\analytics-service
```

Build other service images using their respective Dockerfiles when needed.

### View Service Logs

```powershell
docker logs api-gateway --tail 100

docker logs auth-service --tail 100

docker logs patient-service --tail 100

docker logs billing-service --tail 100

docker logs analytics-service --tail 100

docker logs kafka --tail 100
```

### Docker Network

The services communicate through the existing Docker network:

`internal`

For container-to-container Kafka communication, the bootstrap address is:

```text
kafka:9092
```

## Testing

The following integration paths have been exercised:

| Test | Verification |
|---|---|
| Authentication | JWT generation through Postman |
| Patient CRUD | REST requests through API Gateway |
| Billing | gRPC request and response |
| Kafka Producer | Patient event publication |
| Kafka Consumer | Analytics event consumption |
| Kafka Monitoring | Kafbat UI |

### End-to-End Event Verification

1. Authenticate through the API Gateway.
2. Create a patient using the Patient API.
3. Capture the returned patient ID.
4. Open Kafbat UI and inspect `patient-events`.
5. Verify the event contains the same patient ID.
6. Inspect Analytics Service logs.
7. Verify that Analytics consumed and parsed the same event.

## Key Concepts Demonstrated

- Microservices architecture
- API Gateway pattern
- JWT authentication
- RESTful API development
- Synchronous service communication using gRPC
- Asynchronous communication using Apache Kafka
- Event-driven architecture
- Protocol Buffers
- Kafka producers and consumers
- Consumer groups and message offsets
- PostgreSQL integration
- Docker containerization and networking

## Future Improvements

- Add centralized distributed tracing.
- Introduce service discovery and centralized configuration.
- Add comprehensive integration and unit tests.
- Implement persistent analytics storage and reporting APIs.
- Improve observability using metrics and dashboards.
- Add automated CI/CD pipelines.

## Author

**Shakeel Irfan A R**

Java Backend Developer | Microservices | Distributed Systems

GitHub: [irfanshakeel1094](https://github.com/irfanshakeel1094)

---

*Built to explore practical microservices architecture, distributed communication, and event-driven backend development.*
