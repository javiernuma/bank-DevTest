# Sistema de Gestión Bancaria - Arquitectura de Microservicios

## 📋 Descripción

Sistema bancario implementado con arquitectura de microservicios utilizando Java Spring Boot. La solución incluye gestión de clientes, cuentas y movimientos con comunicación asíncrona entre servicios.

## 🏗️ Arquitectura

## 📐 Diagrama de Arquitectura

### Vista General del Sistema

![Arquitectura](/arquitectura.png)

### Componentes Principales

#### Microservicios
- **Cliente-Service** (:8081): Gestión de Clientes y Personas
- **Cuenta-Service** (:8082): Gestión de Cuentas, Movimientos y Reportes

#### Comunicación
- **Síncrona**: HTTP REST para consultas entre servicios
- **Asíncrona**: RabbitMQ para eventos de dominio

#### Bases de Datos
- **clientedb**: PostgreSQL para Cliente-Service
- **cuentadb**: PostgreSQL para Cuenta-Service

### Flujo de Eventos
```
Cliente-Service                RabbitMQ                Cuenta-Service
      |                           |                           |
      |-- CLIENTE_CREADO -------->|                           |
      |                           |-----> Listener procesa -->|
      |                           |                           |
      |-- CLIENTE_ELIMINADO ----->|                           |
      |                           |-----> Desactiva cuentas ->|
```

### Microservicios

1. **Cliente-Service** (Puerto 8081)
    - Gestiona Personas y Clientes
    - Base de datos: PostgreSQL (clientedb)
    - Publica eventos de clientes via RabbitMQ

2. **Cuenta-Service** (Puerto 8082)
    - Gestiona Cuentas y Movimientos
    - Base de datos: PostgreSQL (cuentadb)
    - Consume eventos de clientes
    - Genera reportes de estado de cuenta

### Tecnologías

- **Java 17**
- **Spring Boot 3.1.5**
- **Spring Data JPA**
- **PostgreSQL 15**
- **RabbitMQ 3.12**
- **Docker & Docker Compose**
- **JUnit 5 & Mockito**
- **Lombok**
- **MapStruct**
- **Spring Validation**

## 🚀 Inicio Rápido

### Prerrequisitos

- Docker Desktop instalado
- Docker Compose
- Java 17 (solo para desarrollo local)
- Maven 3.8+ (solo para desarrollo local)

### Despliegue con Docker

1. **Clonar el repositorio**
```bash
git clone <URL_DEL_REPOSITORIO>
cd microservicios-bancarios
```

2. **Construir y levantar los servicios**
```bash
docker-compose up --build
```

3. **Verificar que los servicios están activos**
```bash
# Cliente Service
curl http://localhost:8081/actuator/health

# Cuenta Service
curl http://localhost:8082/actuator/health

# RabbitMQ Management Console
# Abrir en navegador: http://localhost:15672
# Usuario: guest / Contraseña: guest
```

### Detener los servicios

```bash
docker-compose down
```

### Limpiar volúmenes (reiniciar bases de datos)

```bash
docker-compose down -v
```

## 📊 Base de Datos

### Inicialización

El script `BaseDatos.sql` se ejecuta automáticamente al iniciar los contenedores. Incluye:

- Creación de tablas
- Índices para optimización
- Datos de prueba
- Triggers para auditoría

### Conexión a PostgreSQL

**Cliente DB:**
```bash
docker exec -it postgres-cliente psql -U admin -d clientedb
```

**Cuenta DB:**
```bash
docker exec -it postgres-cuenta psql -U admin -d cuentadb
```

## 🔌 API Endpoints

### Cliente-Service (Puerto 8081)

#### Clientes

- `GET /api/clientes` - Listar todos los clientes
- `GET /api/clientes/{id}` - Obtener cliente por ID
- `GET /api/clientes/by-cliente-id/{clienteId}` - Obtener por clienteId
- `POST /api/clientes` - Crear cliente
- `PUT /api/clientes/{id}` - Actualizar cliente completo
- `PATCH /api/clientes/{id}` - Actualizar parcialmente
- `DELETE /api/clientes/{id}` - Eliminar cliente

#### Ejemplo Request - Crear Cliente

```json
{
  "clienteId": "CLI004",
  "contrasena": "password123",
  "estado": true,
  "persona": {
    "nombre": "Ana García",
    "genero": "Femenino",
    "edad": 30,
    "identificacion": "9988776655",
    "direccion": "Av. Principal 123",
    "telefono": "099123456"
  }
}
```

### Cuenta-Service (Puerto 8082)

#### Cuentas

- `GET /api/cuentas` - Listar todas las cuentas
- `GET /api/cuentas/{id}` - Obtener cuenta por ID
- `GET /api/cuentas/numero/{numeroCuenta}` - Obtener por número
- `GET /api/cuentas/cliente/{clienteId}` - Cuentas por cliente
- `POST /api/cuentas` - Crear cuenta
- `PUT /api/cuentas/{id}` - Actualizar cuenta
- `PATCH /api/cuentas/{id}` - Actualizar parcialmente

#### Ejemplo Request - Crear Cuenta

```json
{
  "numeroCuenta": "585545",
  "tipoCuenta": "Corriente",
  "saldoInicial": 1000.00,
  "estado": true,
  "clienteId": "CLI001"
}
```

#### Movimientos

- `GET /api/movimientos` - Listar todos los movimientos
- `GET /api/movimientos/{id}` - Obtener movimiento por ID
- `GET /api/movimientos/cuenta/{cuentaId}` - Movimientos por cuenta
- `POST /api/movimientos` - Crear movimiento
- `PUT /api/movimientos/{id}` - Actualizar movimiento

#### Ejemplo Request - Crear Movimiento

```json
{
  "numeroCuenta": "478758",
  "tipoMovimiento": "Retiro",
  "valor": 575.00
}
```

**Nota:** Los valores negativos representan retiros automáticamente.

#### Reportes

- `GET /api/reportes?fechaInicio=YYYY-MM-DD&fechaFin=YYYY-MM-DD&clienteId=CLI001`

#### Ejemplo Response - Reporte

```json
{
  "cliente": "Jose Lema",
  "clienteId": "CLI001",
  "fechaInicio": "2024-01-01",
  "fechaFin": "2024-12-31",
  "cuentas": [
    {
      "numeroCuenta": "478758",
      "tipo": "Ahorros",
      "saldoInicial": 2000.00,
      "estado": true,
      "movimientos": [
        {
          "fecha": "2024-02-10T10:30:00",
          "tipoMovimiento": "Retiro",
          "valor": -575.00,
          "saldo": 1425.00
        }
      ],
      "saldoDisponible": 1425.00
    }
  ]
}
```

## 🧪 Pruebas

### Pruebas Unitarias

```bash
# Cliente Service
cd cliente-service
mvn test

# Cuenta Service
cd cuenta-service
mvn test
```

### Pruebas de Integración

Las pruebas de integración se ejecutan con:

```bash
mvn verify
```

### Cobertura de Código

```bash
mvn jacoco:report
```

Los reportes se generan en `target/site/jacoco/index.html`

## 📦 Importar Colección de Postman

1. Abrir Postman
2. Ir a File > Import
3. Seleccionar el archivo `Microservicios-Bancarios.postman_collection.json`
4. Seleccionar el archivo `Microservicios-Bancarios.postman_environment.json`

La colección incluye todos los endpoints con ejemplos de requests.

## 🏛️ Patrones y Buenas Prácticas

### Clean Architecture

- **Capa de Dominio:** Entidades y lógica de negocio
- **Capa de Aplicación:** Casos de uso y servicios
- **Capa de Infraestructura:** Repositorios, controladores, mensajería
- **Capa de Presentación:** DTOs y mappers

### Patrones Implementados

- **Repository Pattern:** Abstracción de acceso a datos
- **DTO Pattern:** Separación de modelos de dominio y presentación
- **Builder Pattern:** Construcción de objetos complejos
- **Strategy Pattern:** Validaciones y cálculos de movimientos
- **Observer Pattern:** Comunicación asíncrona con RabbitMQ
- **Factory Pattern:** Creación de eventos y mensajes

### Principios SOLID

- **Single Responsibility:** Cada clase tiene una única responsabilidad
- **Open/Closed:** Extensible sin modificar código existente
- **Liskov Substitution:** Herencia apropiada (Cliente hereda de Persona)
- **Interface Segregation:** Interfaces específicas por función
- **Dependency Inversion:** Dependencias basadas en abstracciones

### Clean Code

- Nombres descriptivos y significativos
- Métodos pequeños y focalizados
- Comentarios donde agregan valor
- Manejo consistente de excepciones
- Validaciones exhaustivas

## 🔒 Seguridad

- Contraseñas encriptadas con BCrypt
- Validación de datos de entrada
- Manejo seguro de excepciones
- SQL Injection prevention con JPA

## 📈 Escalabilidad y Resiliencia

### Implementado

- **Separación de servicios:** Escalado independiente
- **Bases de datos separadas:** Sin acoplamiento de datos
- **Mensajería asíncrona:** Desacoplamiento temporal
- **Health checks:** Monitoreo de servicios
- **Índices de BD:** Optimización de consultas

### Considerado (No implementado en esta versión)

- **Circuit Breaker:** (Resilience4j)
- **Service Discovery:** (Eureka)
- **API Gateway:** (Spring Cloud Gateway)
- **Distributed Tracing:** (Sleuth + Zipkin)
- **Cache distribuido:** (Redis)
- **Rate Limiting**
- **Load Balancing**

## 🐛 Troubleshooting

### Los servicios no inician

```bash
# Verificar logs
docker-compose logs -f cliente-service
docker-compose logs -f cuenta-service

# Verificar estado de contenedores
docker-compose ps
```

### Error de conexión a base de datos

```bash
# Reiniciar servicios de BD
docker-compose restart postgres-cliente postgres-cuenta
```

### RabbitMQ no está disponible

```bash
# Verificar estado de RabbitMQ
docker-compose logs rabbitmq

# Reiniciar RabbitMQ
docker-compose restart rabbitmq
```

## 📁 Estructura del Proyecto

```
microservicios-bancarios/
├── cliente-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/banco/cliente/
│   │   │   │   ├── domain/          # Entidades
│   │   │   │   ├── application/     # Servicios
│   │   │   │   ├── infrastructure/  # Repositorios, Controllers
│   │   │   │   ├── dto/            # DTOs
│   │   │   │   ├── mapper/         # Mappers
│   │   │   │   ├── exception/      # Excepciones
│   │   │   │   └── messaging/      # RabbitMQ
│   │   │   └── resources/
│   │   │       └── application.yml
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
├── cuenta-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/banco/cuenta/
│   │   │   │   ├── domain/
│   │   │   │   ├── application/
│   │   │   │   ├── infrastructure/
│   │   │   │   ├── dto/
│   │   │   │   ├── mapper/
│   │   │   │   ├── exception/
│   │   │   │   └── messaging/
│   │   │   └── resources/
│   │   │       └── application.yml
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
├── docker-compose.yml
├── BaseDatos.sql
├── README.md
└── Microservicios-Bancarios.postman_collection.json
```

## 👥 Autor

Desarrollado como parte de una prueba técnica para demostrar habilidades en:
- Arquitectura de Microservicios
- Spring Boot
- Docker
- Clean Architecture
- Patrones de Diseño
- Buenas Prácticas de Programación

## 📝 Licencia

Este proyecto es de uso educativo y de demostración técnica.
