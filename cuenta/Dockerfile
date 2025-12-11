# Multi-stage build para optimizar tamaño de imagen
FROM maven:3.9-amazoncorretto-17 AS build

WORKDIR /app

# Copiar pom.xml y descargar dependencias (layer cacheada)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copiar código fuente y compilar
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage de runtime
FROM amazoncorretto:17-alpine

WORKDIR /app

RUN apk add --no-cache wget

# Crear usuario no-root para seguridad
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copiar JAR desde build stage
COPY --from=build /app/target/*.jar app.jar

# Exponer puerto
EXPOSE 8082

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8082/actuator/health || exit 1

# Variables de entorno por defecto (se pueden sobrescribir en docker-compose)
ENV SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-cuenta:5432/cuentadb
ENV SPRING_DATASOURCE_USERNAME=admin
ENV SPRING_DATASOURCE_PASSWORD=admin123
ENV SPRING_RABBITMQ_HOST=rabbitmq
ENV SPRING_RABBITMQ_PORT=5672
ENV CLIENTE_SERVICE_URL=http://cliente-service:8081

# Ejecutar aplicación con optimizaciones JVM
ENTRYPOINT ["java", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-jar", \
    "app.jar"]