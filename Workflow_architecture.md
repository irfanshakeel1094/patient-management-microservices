
# Patient Management System – Workflow Architecture

## 1. Project Overview

The Patient Management System is a distributed backend application built using a microservices architecture. It separates business responsibilities into independent services and demonstrates communication through REST APIs, gRPC, and asynchronous event-driven messaging with Apache Kafka.

The project demonstrates the following technologies and concepts:

- **Java & Spring Boot** – Backend microservice development.
- **Spring Cloud Gateway** – Centralized API gateway.
- **Spring Security & JWT** – Authentication and authorization.
- **PostgreSQL** – Relational database management.
- **Apache Kafka** – Asynchronous event-driven communication.
- **Protocol Buffers (Protobuf)** – Structured event representation.
- **gRPC** – High-performance synchronous service communication.
- **Docker** – Containerization and service networking.
- **Kafbat UI** – Kafka topic and message monitoring.
- **Postman** – REST API and gRPC testing.

The primary objective is to demonstrate how multiple independent services communicate and work together to provide a complete backend system.

---

## 2. High-Level Architecture

The following diagram illustrates the overall architecture of the Patient Management System, including its services, communication channels, databases, and messaging infrastructure.

![Patient Management System - Microservices Architecture](./Architecture-diagram.png)

*Figure 1: High-level microservices architecture of the Patient Management System.*

### 2.1 Architecture Components

| Component | Responsibility |
|---|---|
| API Gateway | Central entry point for client requests and routing |
| Auth Service | User authentication and JWT generation |
| Patient Service | Patient management and event publishing |
| Billing Service | Billing account operations through gRPC |
| Analytics Service | Consuming and processing patient events |
| PostgreSQL | Persistent storage for application data |
| Apache Kafka | Asynchronous event communication |
| Kafbat UI | Kafka monitoring and message inspection |
| Docker | Running services in isolated containers |

### 2.2 Communication Patterns

The project uses different communication patterns depending on the operation.

| Communication | Technology | Purpose |
|---|---|---|
| Client to Gateway | REST | Accept client requests |
| Gateway to Services | HTTP | Route requests to backend services |
| Patient to Billing | gRPC | Synchronous billing operations, where integrated |
| Patient to Analytics | Apache Kafka | Asynchronous event delivery |
| Services to Database | PostgreSQL | Persistent data storage |

---

## 3. Project Services and Responsibilities

### 3.1 API Gateway

The API Gateway acts as the entry point for client requests.

Instead of exposing every microservice directly to the client, requests can be routed through a centralized gateway.

Responsibilities:

- Accept incoming HTTP requests.
- Route requests to the appropriate backend service.
- Apply configured authentication and security filters.
- Provide a centralized entry point for the application.

Gateway endpoint:

```text
http://localhost:4004
```

### 3.2 Auth Service

The Auth Service handles user authentication.

Responsibilities:

- Accept user login credentials.
- Verify credentials against stored user information.
- Generate JWT tokens after successful authentication.
- Support the application's configured security and token-validation workflow.

Service port:

```text
4005
```

Database:

```text
Auth PostgreSQL
```

### 3.3 Patient Service

The Patient Service manages patient-related operations.

Responsibilities:

- Create patient records.
- Retrieve patient information.
- Update existing patient records.
- Delete patient records.
- Store patient information in PostgreSQL.
- Generate and publish patient-related events to Kafka.

Service port:

```text
4000
```

Database:

```text
Patient PostgreSQL
```

### 3.4 Billing Service

The Billing Service provides billing account functionality.

It exposes a gRPC service that accepts patient information and returns a billing account response.

Responsibilities:

- Receive billing account creation requests.
- Process patient-related billing information.
- Return billing account details.

Ports:

```text
REST: 4001
gRPC: 9001
```

### 3.5 Analytics Service

The Analytics Service consumes patient events published by Patient Service.

Responsibilities:

- Subscribe to the Kafka topic.
- Receive patient events.
- Deserialize and parse event data.
- Process the received patient information.
- Log the consumed event details.

Service port:

```text
4002
```

### 3.6 Apache Kafka

Apache Kafka acts as the distributed event streaming platform.

It enables Patient Service to publish events without requiring Analytics Service to be available at the exact time of publication.

Topic:

```text
patient-events
```

### 3.7 Kafbat UI

Kafbat UI provides a graphical interface to inspect the Kafka cluster.

It allows us to monitor:

- Kafka brokers.
- Topics.
- Partitions.
- Message offsets.
- Message timestamps.
- Message keys and values.
- Consumer groups.

URL:

```text
http://localhost:8080
```

---

## 4. Infrastructure and Docker Networking

All backend services and infrastructure components run as Docker containers.

The project uses a Docker bridge network named:

```text
internal
```

This allows containers to communicate using Docker service/container names.

### 4.1 Container Communication

For example, Analytics Service communicates with Kafka using:

```text
kafka:9092
```

This is different from the address used by applications running directly on the host machine.

| Environment | Kafka Address |
|---|---|
| Windows host | localhost:9092 |
| Docker containers | kafka:9092 |

Inside a Docker container, `localhost` refers to that same container, not another container.

### 4.2 Port Mapping

| Component | Host Port | Container Port |
|---|---:|---:|
| API Gateway | 4004 | 4004 |
| Patient Service | 4000 | 4000 |
| Billing Service | 4001 | 4001 |
| Billing gRPC | 9001 | 9001 |
| Analytics Service | 4002 | 4002 |
| Auth Service | Not published | 4005 |
| Patient PostgreSQL | 5000 | 5432 |
| Auth PostgreSQL | 5005 | 5432 |
| Kafka | 9092, 9094 | Configured Kafka listeners |
| Kafbat UI | 8080 | 8080 |

The exact exposed ports depend on the Docker container configuration.

### 4.3 Verify Running Containers

Run:

```powershell
docker ps
```

Verify that the following containers are running:

```text
api-gateway
auth-service
patient-service
billing-service
analytics-service
kafka
kafbat-ui
auth-service-db
patient-service-db
```

---

## 5. Workflow 1 – User Authentication

### Objective

Authenticate a user and obtain a JWT token for accessing protected API endpoints.

### Request

```http
POST http://localhost:4004/auth/login
Content-Type: application/json
```

Request body:

```json
{
  "email": "testuser@test.com",
  "password": "password123"
}
```

Use credentials that exist in the local Auth database.

### Workflow

```mermaid
sequenceDiagram
    autonumber
    participant Client as Postman
    participant Gateway as API Gateway
    participant Auth as Auth Service
    participant DB as Auth PostgreSQL

    Client->>Gateway: POST /auth/login
    Gateway->>Auth: Forward authentication request
    Auth->>DB: Retrieve user information
    DB-->>Auth: User details
    Auth->>Auth: Verify credentials
    Auth->>Auth: Generate JWT
    Auth-->>Gateway: Authentication response
    Gateway-->>Client: Return JWT token
```

### Expected Result

A successful login returns an authentication response containing a JWT token.

The client uses this token in subsequent protected API requests.

Example authorization header:

```http
Authorization: Bearer <JWT_TOKEN>
```

---

## 6. Workflow 2 – Create a Patient

### Objective

Create a new patient through the API Gateway and publish a corresponding patient-created event to Kafka.

### Request

```http
POST http://localhost:4004/api/patients
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

Example request body:

```json
{
  "name": "Rajesh",
  "email": "rajesh@example.com",
  "address": "Chennai",
  "dateOfBirth": "2000-01-15",
  "registeredDate": "2026-12-29"
}
```

The request fields should match the actual Patient Service DTO.

### Workflow

```mermaid
sequenceDiagram
    autonumber
    participant Client as Postman
    participant Gateway as API Gateway
    participant Patient as Patient Service
    participant DB as Patient PostgreSQL
    participant Kafka as Apache Kafka

    Client->>Gateway: POST /api/patients
    Gateway->>Gateway: Apply configured security filters
    Gateway->>Patient: Forward patient request
    Patient->>Patient: Validate patient information
    Patient->>DB: Save patient record
    DB-->>Patient: Return saved patient
    Patient->>Patient: Build PatientEvent
    Patient->>Kafka: Publish patient-created event
    Patient-->>Gateway: Return patient response
    Gateway-->>Client: Return HTTP response
```

### Internal Processing

When a patient is created:

1. The client sends a POST request.
2. API Gateway routes the request to Patient Service.
3. Patient Service processes the request.
4. The patient record is persisted in PostgreSQL.
5. Patient Service creates a `PatientEvent`.
6. The event is published to Kafka.
7. The client receives the patient creation response.

### Expected Result

The API returns the newly created patient information, including its generated patient ID.

That patient ID can be used to verify the corresponding Kafka event.

**Note:** Database persistence and Kafka publication are separate operations unless a transactional outbox or another atomic delivery mechanism is implemented.

---

## 7. Workflow 3 – Retrieve Patients

### Objective

Retrieve patient records stored in the Patient PostgreSQL database.

### Request

```http
GET http://localhost:4004/api/patients
Authorization: Bearer <JWT_TOKEN>
```

No request body is required.

### Workflow

```mermaid
sequenceDiagram
    autonumber
    participant Client as Postman
    participant Gateway as API Gateway
    participant Patient as Patient Service
    participant DB as Patient PostgreSQL

    Client->>Gateway: GET /api/patients
    Gateway->>Patient: Forward request
    Patient->>DB: Fetch patient records
    DB-->>Patient: Return patient records
    Patient-->>Gateway: Return patient list
    Gateway-->>Client: HTTP response
```

### Expected Result

The API returns the available patient records.

Verify that the patient created in Workflow 2 appears in the response.

---

## 8. Workflow 4 – Update a Patient

### Objective

Modify an existing patient record.

### Request

```http
PUT http://localhost:4004/api/patients/{patientId}
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

Example request body:

```json
{
  "name": "Rajesh Kumar",
  "email": "rajesh.kumar@example.com",
  "address": "Coimbatore",
  "dateOfBirth": "2000-01-15",
  "registeredDate": "2026-12-29"
}
```

Replace `{patientId}` with an existing patient ID.

The example body must be adjusted to the actual update DTO.

### Workflow

```mermaid
sequenceDiagram
    autonumber
    participant Client as Postman
    participant Gateway as API Gateway
    participant Patient as Patient Service
    participant DB as Patient PostgreSQL

    Client->>Gateway: PUT /api/patients/{id}
    Gateway->>Patient: Forward update request
    Patient->>DB: Find patient by ID
    DB-->>Patient: Existing patient
    Patient->>Patient: Apply updates
    Patient->>DB: Save updated record
    DB-->>Patient: Updated patient
    Patient-->>Gateway: Return update response
    Gateway-->>Client: HTTP response
```

### Expected Result

The API should return the configured update response.

Perform another GET request to verify the updated information.

---

## 9. Workflow 5 – Delete a Patient

### Objective

Remove an existing patient record.

### Request

```http
DELETE http://localhost:4004/api/patients/{patientId}
Authorization: Bearer <JWT_TOKEN>
```

No request body is normally required.

### Workflow

```mermaid
sequenceDiagram
    autonumber
    participant Client as Postman
    participant Gateway as API Gateway
    participant Patient as Patient Service
    participant DB as Patient PostgreSQL

    Client->>Gateway: DELETE /api/patients/{id}
    Gateway->>Patient: Forward delete request
    Patient->>DB: Delete patient record
    DB-->>Patient: Delete result
    Patient-->>Gateway: Return response
    Gateway-->>Client: HTTP response
```

### Expected Result

The patient is deleted according to the service implementation.

Perform a GET request to confirm that the deleted patient is no longer returned.

Use a disposable test patient when demonstrating this workflow.

---

## 10. Workflow 6 – Billing Service Using gRPC

### Objective

Demonstrate synchronous communication with Billing Service using gRPC.

Unlike REST, gRPC uses a service definition written in Protocol Buffers to define the available methods and message structures.

### 10.1 Protobuf Service Definition

File location:

```text
billing-service/src/main/proto/billing_service.proto
```

Service definition:

```protobuf
service BillingService {
    rpc CreateBillingAccount (BillingRequest)
        returns (BillingResponse);
}
```

Request and response message fields:

```protobuf
message BillingRequest {
    string patientId = 1;
    string name = 2;
    string email = 3;
}

message BillingResponse {
    string accountId = 1;
    string status = 2;
}
```

### 10.2 gRPC Request

Postman configuration:

```text
Server: localhost:9001

Service: BillingService

Method: CreateBillingAccount
```

Example request:

```json
{
  "patientId": "7230237e-bae5-411d-8395-7c583ec4f6e5",
  "name": "Rajesh",
  "email": "rajesh@example.com"
}
```

### 10.3 gRPC Response

Example response:

```json
{
  "accountId": "12345",
  "status": "ACTIVE"
}
```

The account ID and status are determined by the actual service implementation.

### 10.4 Workflow

```mermaid
sequenceDiagram
    autonumber
    participant Client as Postman gRPC Client
    participant Billing as Billing Service

    Client->>Billing: CreateBillingAccount(BillingRequest)
    Billing->>Billing: Process billing request
    Billing-->>Client: BillingResponse
```

### 10.5 What This Demonstrates

- gRPC server availability.
- Protobuf service contracts.
- Remote procedure invocation.
- Structured request and response messages.
- Synchronous service communication.

**Integration distinction:** Calling Billing Service directly through Postman verifies its gRPC endpoint. It does not establish that Patient Service automatically invokes Billing Service during patient creation. That requires a corresponding implementation and separate integration test.

---

## 11. Workflow 7 – Kafka Event Publishing

### Objective

Publish patient-related events from Patient Service to Apache Kafka.

Kafka allows services to communicate asynchronously without requiring the producer and consumer to execute in the same request.

### 11.1 Event Producer

Patient Service acts as the Kafka producer.

When a patient is created, the service builds a `PatientEvent` containing patient details.

Example:

```text
Patient ID: 7230237e-bae5-411d-8395-7c583ec4f6e5
Name: Rajesh
Email: rajesh@example.com
Event Type: PATIENT_CREATED
```

### 11.2 Kafka Topic

The event is published to:

```text
patient-events
```

### 11.3 Event Flow

```mermaid
flowchart LR
    A[Patient Service] --> B[Create PatientEvent]
    B --> C[Kafka Producer]
    C --> D[Apache Kafka]
    D --> E[(patient-events)]
```

### 11.4 Event Publishing Process

1. Patient Service completes the patient creation operation.
2. The producer builds a `PatientEvent`.
3. The event is serialized into the configured Kafka value format.
4. Kafka producer sends the record.
5. Kafka stores the record in the `patient-events` topic.
6. Analytics Service can consume the published event.

### 11.5 Protobuf Serialization

The producer and consumer must use compatible serialization formats.

There are two possible approaches.

**Approach A: Protobuf text representation**

Producer:

```java
kafkaTemplate.send("patient-events", event.toString());
```

Consumer receives a String and parses it using the matching Protobuf text-format parser.

**Approach B: Binary Protobuf representation**

Producer:

```java
kafkaTemplate.send("patient-events", event.toByteArray());
```

Consumer:

```java
PatientEvent patientEvent = PatientEvent.parseFrom(event);
```

Here, the consumer receives `byte[]`.

The Kafka value serializer and deserializer must match the selected approach.

For example:

| Producer | Consumer |
|---|---|
| StringSerializer | StringDeserializer |
| ByteArraySerializer | ByteArrayDeserializer |

Do not send Protobuf text using `toString()` and attempt to parse it using the binary `parseFrom(byte[])` method.

---

## 12. Workflow 8 – Analytics Service Consuming Kafka Events

### Objective

Consume patient events from Kafka and process the received information inside Analytics Service.

### 12.1 Kafka Consumer

Analytics Service subscribes to:

```text
Topic: patient-events

Consumer Group: analytics-service
```

### 12.2 Event Consumption Workflow

```mermaid
sequenceDiagram
    autonumber
    participant Patient as Patient Service
    participant Kafka as Apache Kafka
    participant Topic as patient-events
    participant Analytics as Analytics Service

    Patient->>Kafka: Publish PatientEvent
    Kafka->>Topic: Store event
    Analytics->>Kafka: Subscribe to topic
    Kafka-->>Analytics: Deliver patient event
    Analytics->>Analytics: Deserialize event
    Analytics->>Analytics: Parse PatientEvent
    Analytics->>Analytics: Process patient information
    Analytics->>Analytics: Log event details
```

### 12.3 Consumer Processing

When a new event is received:

1. Kafka delivers the message to Analytics Service.
2. The consumer receives the event.
3. The message is deserialized.
4. The Protobuf event is parsed.
5. Patient information is extracted.
6. The event details are logged.

Example Analytics Service log:

```text
Received PatientEvent from Kafka

Patient ID: 7230237e-bae5-411d-8395-7c583ec4f6e5

Patient Name: Rajesh

Patient Email: rajesh@example.com

Event Type: PATIENT_CREATED
```

### 12.4 Verify Analytics Consumption

Execute:

```powershell
docker logs analytics-service --tail 100
```

Look for:

```text
Received PatientEvent from Kafka
Patient ID:
Patient Name:
Patient Email:
Event Type: PATIENT_CREATED
```

Compare the patient ID in the Analytics logs with the ID returned by the Patient Service API.

Matching IDs confirm that the event published by Patient Service was consumed and parsed by Analytics Service.

---

## 13. Workflow 9 – Kafka Monitoring Using Kafbat UI

### Objective

Visually monitor Kafka topics and inspect published messages.

Kafbat UI provides a graphical interface for inspecting the Kafka cluster.

### 13.1 Access Kafbat UI

Open:

```text
http://localhost:8080
```

### 13.2 Navigate to the Topic

```text
Kafka Cluster: local

Topics
  |
  └── patient-events
        |
        └── Messages
```

### 13.3 Information Available

Kafbat UI allows inspection of:

- Topic names.
- Number of partitions.
- Message offsets.
- Message timestamps.
- Message keys.
- Message values.
- Consumer groups.
- Consumer offsets and lag, where available.

### 13.4 Verify the Published Event

After creating a patient:

1. Open Kafbat UI.
2. Navigate to `patient-events`.
3. Open the Messages section.
4. Locate the newly published record.
5. Inspect the message value.
6. Compare the patient ID with the API response.

### 13.5 Verify Both Producer and Consumer

The Kafka topic and Analytics logs provide complementary evidence.

| Verification | What It Proves |
|---|---|
| Message visible in Kafbat | Kafka contains the published record |
| Analytics consumer log | Analytics received and processed the event |
| Matching patient ID | The consumed event corresponds to the created patient |

A message appearing in Kafka alone does not prove successful consumption by Analytics Service.

---

## 14. Complete End-to-End System Workflow

The following diagram summarizes the main application workflows.

```mermaid
flowchart TD
    A[Client / Postman] --> B[API Gateway]

    B --> C[Auth Service]
    C --> D[(Auth PostgreSQL)]
    C --> E[JWT Token]

    E --> F[Authenticated Patient Request]
    F --> B
    B --> G[Patient Service]

    G --> H[(Patient PostgreSQL)]
    G --> I[Patient Event Producer]

    I --> J[Apache Kafka]
    J --> K[patient-events Topic]
    K --> L[Analytics Service]

    L --> M[Process and Log Event]

    N[Postman gRPC Client] --> O[Billing Service]
    O --> P[Billing Response]

    Q[Kafbat UI] -.-> J
```

### End-to-End Execution Sequence

1. Start the Docker containers.
2. Verify that all required services are running.
3. Authenticate using the Auth Service.
4. Obtain a JWT token.
5. Create a patient using the API Gateway.
6. Patient Service stores the patient information in PostgreSQL.
7. Patient Service publishes a patient-created event to Kafka.
8. Analytics Service consumes the event.
9. Verify the Kafka record in Kafbat UI.
10. Verify the consumed event in Analytics Service logs.
11. Retrieve the patient using GET.
12. Update the patient using PUT.
13. Delete a disposable patient using DELETE.
14. Test Billing Service independently through Postman gRPC.

---

## 15. Testing and Verification Reference

### 15.1 REST API Testing

| Operation | Method | Endpoint |
|---|---|---|
| Login | POST | `http://localhost:4004/auth/login` |
| Create Patient | POST | `http://localhost:4004/api/patients` |
| Get Patients | GET | `http://localhost:4004/api/patients` |
| Update Patient | PUT | `http://localhost:4004/api/patients/{id}` |
| Delete Patient | DELETE | `http://localhost:4004/api/patients/{id}` |

Use a valid JWT for protected patient endpoints.

### 15.2 gRPC Testing

| Property | Value |
|---|---|
| Server | `localhost:9001` |
| Service | `BillingService` |
| Method | `CreateBillingAccount` |
| Request | `BillingRequest` |
| Response | `BillingResponse` |

### 15.3 Kafka and Analytics Testing

| Component | Verification |
|---|---|
| Kafka Producer | Patient Service publishes event |
| Kafka Topic | `patient-events` |
| Kafka UI | `http://localhost:8080` |
| Kafka Consumer | Analytics Service |
| Consumer Group | `analytics-service` |
| Analytics Logs | `docker logs analytics-service --tail 100` |

---

## 16. Troubleshooting

### 16.1 Kafka Connection Failure

If a container cannot connect to Kafka, verify:

- Kafka container is running.
- The application is attached to the `internal` network.
- The application uses the correct Docker hostname.
- The configured listener is reachable.

For container-to-container communication:

```text
kafka:9092
```

### 16.2 Protobuf Parsing Error

A serialization mismatch can cause errors such as:

```text
Protocol message end-group tag did not match expected tag.
```

Verify:

- Whether the producer sends String or byte array.
- Whether the consumer receives String or byte array.
- Whether the correct Protobuf parser is used.
- Whether Kafka serializer and deserializer configurations match.

### 16.3 Analytics Service Not Receiving Events

Check:

```powershell
docker logs analytics-service --tail 150
```

Verify that:

- Analytics Service started successfully.
- It connected to Kafka.
- It subscribed to `patient-events`.
- Its consumer group received a partition assignment.
- There are no serialization or deserialization errors.

### 16.4 gRPC Connection Failure

Verify:

- Billing Service is running.
- Port `9001` is published.
- Postman uses `localhost:9001`.
- The correct `.proto` definition is loaded.
- The selected service and RPC method are correct.

### 16.5 JWT Authentication Failure

Verify:

- Login was successful.
- The token is complete and valid.
- The Authorization header uses the Bearer format.
- The gateway and service security configuration are correct.

---

## 17. Architecture Design Considerations

### 17.1 Synchronous Communication

REST and gRPC are synchronous communication mechanisms.

The caller sends a request and waits for the response.

Examples:

- Client requests routed through API Gateway.
- Billing account creation through gRPC.

### 17.2 Asynchronous Communication

Kafka provides asynchronous event-driven communication.

The producer publishes an event without waiting for the consumer to finish processing it.

Example:

- Patient Service publishes `PATIENT_CREATED`.
- Analytics Service consumes the event independently.

### 17.3 Loose Coupling

Kafka reduces direct runtime dependency between Patient Service and Analytics Service.

Patient Service does not need to invoke Analytics Service directly to publish an event.

### 17.4 Independent Services

Each service has a separate responsibility and can be built and deployed independently.

### 17.5 Data Ownership

The Auth and Patient services use separate PostgreSQL databases, supporting separation of service responsibilities.

---

## 18. Potential Future Improvements

The following are possible improvements and should not be considered implemented unless they are added and tested.

- Implement a transactional outbox for reliable event publication.
- Add retry handling and dead-letter topics.
- Implement idempotent event consumption.
- Introduce distributed tracing.
- Add centralized metrics and monitoring.
- Implement Protobuf schema evolution and compatibility management.
- Add automated integration and end-to-end tests.
- Introduce persistent analytics storage.
- Implement and test explicit Patient-to-Billing service orchestration.
- Add CI/CD pipelines for automated builds and deployments.

---

## 19. Conclusion

The Patient Management System demonstrates how a backend application can be divided into independent microservices with clearly defined responsibilities.

It combines:

- REST APIs for client communication.
- JWT-based authentication.
- PostgreSQL for persistent storage.
- gRPC for synchronous remote procedure calls.
- Apache Kafka for asynchronous event-driven communication.
- Protocol Buffers for structured event representation.
- Docker for containerized deployment.
- Kafbat UI for Kafka monitoring.

The project provides practical experience with microservice communication patterns, distributed application architecture, event-driven systems, and containerized backend development.
