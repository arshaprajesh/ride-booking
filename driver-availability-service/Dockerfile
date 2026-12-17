
# ==========================================
# Stage 1: Build application
# ==========================================
FROM maven:3.9.11-eclipse-temurin-21 AS build

WORKDIR /workspace

# Copy root Maven configuration
COPY pom.xml .

# Copy all module Maven configurations.
# The root pom.xml references all three modules.
COPY ride-contracts/pom.xml ride-contracts/pom.xml
COPY ride-service/pom.xml ride-service/pom.xml
COPY driver-availability-service/pom.xml driver-availability-service/pom.xml

# Copy module source code
COPY ride-contracts/src ride-contracts/src
COPY ride-service/src ride-service/src
COPY driver-availability-service/src driver-availability-service/src

# Build Driver Availability and its required dependencies
RUN mvn -B -pl driver-availability-service -am clean package -DskipTests

# ==========================================
# Stage 2: Run application
# ==========================================
FROM eclipse-temurin:21-jre

# Install curl for Docker health checks
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy executable Spring Boot JAR
COPY --from=build /workspace/driver-availability-service/target/driver-availability-service-1.0.0-SNAPSHOT.jar app.jar

# Application port
EXPOSE 8081

# Start Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
