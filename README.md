# Patient Management System

A microservices-based Patient Management System built using **Java, Spring Boot, Spring Cloud, PostgreSQL, Docker, and JWT Authentication**. The project focuses on designing scalable backend services, implementing secure REST APIs, service-to-service communication, containerization, and cloud-ready deployment.

> **Project Status:** Under Development 🚧

---

## Overview

The Patient Management System is a backend-focused application designed around a microservices architecture. It separates core business functionalities into independent services to improve modularity, maintainability, scalability, and deployment flexibility.

The system uses an API Gateway as the central entry point for client requests, an authentication service for identity and access management, and dedicated services for patient-related operations.

The project also explores distributed system concepts such as service communication, database isolation, container orchestration, integration testing, and cloud deployment.

## Architecture

```text
                     CLIENT
                        |
                        v
              +-------------------+
              |    API Gateway    |
              |    Port: 4004     |
              +-------------------+
                        |
          +-------------+-------------+
          |                           |
          v                           v
  +----------------+         +----------------+
  |  Auth Service  |         | Patient Service|
  |   Port: 4005  |         |   Port: 4000   |
  +----------------+         +----------------+
          |                           |
          v                           v
  +----------------+         +----------------+
  |  Auth Database |         | Patient Database|
  |  PostgreSQL    |         |   PostgreSQL   |
  +----------------+         +----------------+

             Additional Services
                       |
          +------------+------------+
          |                         |
          v                         v
  +----------------+       +----------------+
  | Billing Service|       |Analytics Service|
  +----------------+       +----------------+

          Inter-service communication
          and asynchronous messaging
```

*Architecture is subject to change as additional services and integrations are implemented.*

## Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java |
| Backend Framework | Spring Boot |
| Microservices | Spring Cloud |
| API Gateway | Spring Cloud Gateway |
| Security | Spring Security, JWT |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Containerization | Docker |
| Container Orchestration | Docker Compose |
| Inter-service Communication | REST API, gRPC |
| Messaging | Apache Kafka (integration in progress) |
| Testing | JUnit 5, Mockito, REST Assured |
| Build Tool | Maven |
| Cloud Platform | AWS (deployment learning and preparation) |
| Version Control | Git, GitHub |

## Microservices

### 1. API Gateway

Acts as the single entry point for incoming client requests.

Responsibilities:
- Centralized request routing.
- Forward requests to appropriate microservices.
- Integration with authentication and authorization.
- Centralized API entry point.
- Service-to-service routing.

**Port:** `4004`

### 2. Auth Service

Responsible for authentication and identity-related operations.

Responsibilities:
- User authentication.
- Login and credential validation.
- JWT token generation.
- Token-based authentication.
- Security integration with downstream services.

**Port:** `4005` (internal Docker network)

### 3. Patient Service

Responsible for patient-related business operations.

Responsibilities:
- Patient management.
- Patient data persistence.
- REST API development.
- Database integration using Spring Data JPA.
- Authentication-protected endpoints.
- Communication with other backend services.

**Port:** `4000`

### 4. Billing Service

Dedicated service for billing-related functionality.

The project includes a gRPC-based communication integration between the Patient Service and Billing Service.

### 5. Analytics Service

An additional service for analytics-related functionality within the microservices architecture.

*Billing and Analytics functionality is being developed and integrated.*

## Database Architecture

The application uses PostgreSQL with separate databases for individual services.

| Service | Database |
|---|---|
| Auth Service | PostgreSQL |
| Patient Service | PostgreSQL |

Database-per-service design helps maintain service independence and prevents direct database coupling between microservices.

## Security

Security is an important part of the system architecture.

Current security implementation and integration areas include:

- Spring Security.
- JWT-based authentication.
- Login and credential validation.
- Protected REST endpoints.
- Authentication through the API Gateway.
- Internal service communication.

The objective is to ensure that only authenticated and authorized requests can access protected resources.

## Docker & Containerization

Each microservice is packaged as a Docker container to provide consistent execution across development and deployment environments.

Docker Compose is used to manage multiple application services and their dependencies.

Key concepts explored:
- Docker images and containers.
- Multi-container application deployment.
- Docker networks.
- Container-to-container communication.
- Environment-based configuration.
- PostgreSQL containerization.
- Persistent database volumes.
- Service health and availability.

### Running the Project

**Prerequisites**

- Java 21 or compatible project-supported JDK.
- Maven.
- Docker Desktop.
- Git.

**1. Clone the repository**

```bash
git clone <YOUR_REPOSITORY_URL>
```

```bash
cd patient-management-service
```

**2. Configure environment variables**

Create the required environment configuration for database credentials, JWT settings, and service connections.

Do not commit real credentials or secret keys to GitHub.

**3. Start the infrastructure**

If your repository contains a Docker Compose configuration:

```bash
docker compose up -d
```

**4. Check running containers**

```bash
docker ps
```

**5. Stop the containers**

```bash
docker compose down
```

*The exact startup procedure depends on the Docker Compose configuration in the repository.*

## Testing

Testing is used to verify service functionality, API behavior, and integration between components.

Technologies and testing approaches:

- JUnit 5 – Unit testing.
- Mockito – Mocking dependencies.
- REST Assured – API and integration testing.
- Spring Boot Test – Spring application testing.
- Integration testing – Verifying communication between services.

Example testing command:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

## AWS Deployment Roadmap

The project is being prepared to explore cloud-based deployment using AWS.

Planned deployment architecture:

| AWS Service | Purpose |
|---|---|
| Amazon ECR | Store Docker images |
| Amazon ECS | Container orchestration |
| AWS Fargate | Serverless container execution |
| Amazon VPC | Network isolation |
| Application Load Balancer | Distribute incoming traffic |
| Amazon RDS | Managed PostgreSQL database |
| Amazon CloudWatch | Logs and monitoring |
| AWS Secrets Manager | Secure credential management |

The deployment objective is to move the containerized microservices from a local Docker environment to a scalable AWS infrastructure.

## Key Concepts Demonstrated

This project is designed to demonstrate practical backend engineering concepts:

- Microservices architecture.
- RESTful API development.
- API Gateway pattern.
- JWT authentication and authorization.
- Spring Security.
- Database-per-service architecture.
- PostgreSQL integration.
- Docker containerization.
- Inter-service communication using REST and gRPC.
- Event-driven architecture and messaging concepts.
- Unit and integration testing.
- Distributed application deployment.
- AWS cloud infrastructure fundamentals.

## Project Structure

The exact structure may evolve as the project grows.

```text
patient-management-service/
│
├── api-gateway/
│   ├── src/
│   └── pom.xml
│
├── auth-service/
│   ├── src/
│   └── pom.xml
│
├── patient-service/
│   ├── src/
│   └── pom.xml
│
├── billing-service/
│   ├── src/
│   └── pom.xml
│
├── analytics-service/
│   ├── src/
│   └── pom.xml
│
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

## Future Improvements

- Complete integration of all microservices.
- Implement robust service discovery.
- Improve centralized authentication and authorization.
- Complete Kafka-based asynchronous communication.
- Add distributed tracing and centralized observability.
- Implement health checks and resilience mechanisms.
- Add automated CI/CD pipelines using GitHub Actions.
- Deploy services using Amazon ECS with AWS Fargate.
- Integrate managed PostgreSQL using Amazon RDS.
- Implement production-ready monitoring and logging.

## Learning Objectives

The primary objective of this project is to gain practical experience in designing, developing, testing, containerizing, and deploying distributed backend applications using the Spring Boot ecosystem.

It serves as a hands-on exploration of how independently developed services communicate, share responsibilities, handle authentication, and operate together as a distributed application.

---

## Author

**Irfan**

- GitHub: [irfanshakeel1094](https://github.com/irfanshakeel1094)
- Portfolio: [irfan.dev](https://portfolio-gamma-nine-33.vercel.app/)

---

*Built with Java, Spring Boot, and a focus on scalable backend engineering.*