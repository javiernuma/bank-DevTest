# 🏦 Banking Microservices Architecture

> Production-grade microservices implementation for banking systems using 
> Spring Boot, Event-Driven Architecture, and Clean Architecture principles.

[![Java](https://img.shields.io/badge/Java-17-red?logo=openjdk)]
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.1.5-green?logo=spring)]
[![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.12-orange?logo=rabbitmq)]
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?logo=postgresql)]
[![Docker](https://img.shields.io/badge/Docker-Compose-blue?logo=docker)]

## 🎯 Overview

Enterprise-grade banking system demonstrating microservices architecture 
patterns, event-driven communication, and clean architecture principles. 
Built for scalability, resilience, and maintainability.

### Key Features

- ✅ **Event-Driven Architecture** with RabbitMQ messaging
- ✅ **Clean Architecture** with clear separation of concerns
- ✅ **Database per Service** pattern for data isolation
- ✅ **Docker-first** deployment strategy
- ✅ **Comprehensive testing** (Unit + Integration)
- ✅ **Production-ready** monitoring and health checks

---

## 🏗️ Architecture

### System Overview

![Architecture Diagram](arquitectura.png)

### Microservices

**Client Service** (Port 8081)
- Manages customer and person entities
- PostgreSQL database (clientedb)
- Publishes domain events via RabbitMQ
- RESTful API for client management

**Account Service** (Port 8082)
- Manages accounts and transactions
- PostgreSQL database (cuentadb)
- Consumes client events
- Generates account statements and reports

### Communication Patterns

**Synchronous:**
- HTTP REST for direct queries between services

**Asynchronous:**
- RabbitMQ for domain events
- Event-driven updates for data consistency

### Event Flow
```
Client Service          RabbitMQ           Account Service
      |                    |                      |
      |-- CLIENT_CREATED ->|                      |
      |                    |-> Event Listener -->|
      |                    |                      |
      |-- CLIENT_DELETED ->|                      |
      |                    |-> Deactivate Accounts|
```

---

## 🛠️ Tech Stack

### Backend
- **Java 17** - Modern Java features
- **Spring Boot 3.1.5** - Application framework
- **Spring Data JPA** - Data persistence
- **Spring Validation** - Input validation
- **Lombok** - Boilerplate reduction
- **MapStruct** - Object mapping

### Messaging & Data
- **RabbitMQ 3.12** - Event-driven messaging
- **PostgreSQL 15** - Relational database
- **Flyway** - Database migrations (optional)

### DevOps & Testing
- **Docker & Docker Compose** - Containerization
- **JUnit 5** - Unit testing
- **Mockito** - Mocking framework
- **Jacoco** - Code coverage
- **Spring Boot Actuator** - Health checks

---

## 🚀 Quick Start

### Prerequisites

- Docker Desktop
- Docker Compose
- (Optional) Java 17 + Maven for local development

### Run with Docker

1. **Clone the repository**
```bash
git clone https://github.com/javiernuma/banking-microservices-architecture.git
cd banking-microservices-architecture
```

2. **Start all services**
```bash
docker-compose up --build
```

3. **Verify services are running**
```bash
# Client Service
curl http://localhost:8081/actuator/health

# Account Service
curl http://localhost:8082/actuator/health

# RabbitMQ Management
# Open: http://localhost:15672
# Credentials: guest/guest
```

### Stop services
```bash
docker-compose down
```

---

## 📡 API Documentation

### Client Service (Port 8081)

#### Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/clientes` | List all clients |
| GET | `/api/clientes/{id}` | Get client by ID |
| POST | `/api/clientes` | Create new client |
| PUT | `/api/clientes/{id}` | Update client |
| DELETE | `/api/clientes/{id}` | Delete client |

#### Create Client Example
```json
{
  "clienteId": "CLI001",
  "contrasena": "securePassword123",
  "estado": true,
  "persona": {
    "nombre": "John Doe",
    "genero": "Masculino",
    "edad": 35,
    "identificacion": "1234567890",
    "direccion": "123 Main St",
    "telefono": "555-0123"
  }
}
```

### Account Service (Port 8082)

#### Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/cuentas` | List all accounts |
| POST | `/api/cuentas` | Create new account |
| GET | `/api/movimientos` | List transactions |
| POST | `/api/movimientos` | Create transaction |
| GET | `/api/reportes?fechaInicio={date}&fechaFin={date}&clienteId={id}` | Generate report |

#### Create Account Example
```json
{
  "numeroCuenta": "585545",
  "tipoCuenta": "Corriente",
  "saldoInicial": 1000.00,
  "estado": true,
  "clienteId": "CLI001"
}
```

---

## 🏛️ Architecture Patterns

### Implemented Patterns

- **Repository Pattern** - Data access abstraction
- **DTO Pattern** - Data transfer objects
- **Builder Pattern** - Complex object construction
- **Strategy Pattern** - Transaction validation
- **Observer Pattern** - Event-driven communication
- **Factory Pattern** - Event creation

### SOLID Principles

✅ **Single Responsibility** - Each class has one job
✅ **Open/Closed** - Extensible without modification
✅ **Liskov Substitution** - Proper inheritance
✅ **Interface Segregation** - Specific interfaces
✅ **Dependency Inversion** - Depend on abstractions

---

## 🧪 Testing

### Run Tests
```bash
# Unit Tests
mvn test

# Integration Tests
mvn verify

# Coverage Report
mvn jacoco:report
```

Coverage reports: `target/site/jacoco/index.html`

---

## 📦 Project Structure
```
banking-microservices/
├── client-service/
│   ├── src/main/java/
│   │   ├── domain/          # Entities
│   │   ├── application/     # Services
│   │   ├── infrastructure/  # Controllers, Repos
│   │   ├── dto/            # Data Transfer Objects
│   │   └── messaging/      # RabbitMQ
│   └── Dockerfile
├── account-service/
│   └── [Similar structure]
├── docker-compose.yml
└── BaseDatos.sql
```

---

## 🔒 Security Features

- ✅ BCrypt password encryption
- ✅ Input validation
- ✅ SQL injection prevention (JPA)
- ✅ Secure exception handling

---

## 📈 Scalability Considerations

### Current Implementation

- Independent service scaling
- Separate databases per service
- Asynchronous communication
- Health checks for monitoring
- Database indexing

### Future Enhancements

- Circuit Breaker (Resilience4j)
- Service Discovery (Eureka)
- API Gateway (Spring Cloud Gateway)
- Distributed Tracing (Sleuth + Zipkin)
- Distributed Cache (Redis)

---

## 🐛 Troubleshooting

### Services won't start
```bash
# Check logs
docker-compose logs -f client-service
docker-compose logs -f account-service

# Verify containers
docker-compose ps
```

### Database connection errors
```bash
# Restart databases
docker-compose restart postgres-client postgres-account
```

---

## 📚 Additional Resources

- [Postman Collection](Microservicios-Bancarios.postman_collection.json) - API testing
- [Database Schema](BaseDatos.sql) - SQL initialization script
- [Architecture Diagram](arquitectura.png) - System overview

---

## 👨‍💻 Author

**Javier Vidal Numa Mendoza**

Software Architect specializing in:
- Event-Driven Architecture
- Microservices
- Cloud-Native Applications
- Clean Architecture

[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-blue?logo=linkedin)](https://linkedin.com/in/ing-javier-vidal-numa-mendoza)
[![GitHub](https://img.shields.io/badge/GitHub-Follow-black?logo=github)](https://github.com/javiernuma)

---

## 📄 License

This project demonstrates software architecture patterns and best practices 
for educational and portfolio purposes.

---

## 🌟 Highlights

- ⚡ **Event-Driven** - Asynchronous communication
- 🏗️ **Clean Architecture** - Maintainable codebase
- 🐳 **Docker-first** - Easy deployment
- ✅ **Well-tested** - Comprehensive test coverage
- 📚 **Documented** - Clear documentation

---

**Built with ❤️ demonstrating enterprise-grade microservices architecture**
```
