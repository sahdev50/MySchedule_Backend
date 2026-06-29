# =====================================================================
# STAGE 1: Build the application using Maven & Java 24 (Eclipse Temurin)
# =====================================================================
FROM eclipse-temurin:24-jdk-alpine AS builder

WORKDIR /build

# Copy build manifests first to leverage Docker layer caching for dependencies
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
RUN chmod +x ./mvnw
RUN ./mvnw dependency:go-offline -B

# Copy source code and compile
COPY src src
RUN ./mvnw clean package -DskipTests

# Extract Spring Boot layers for lightning-fast container startup
RUN java -Djarmode=layertools -jar target/*.jar extract

# =====================================================================
# STAGE 2: Create the minimal, secure production runtime image
# =====================================================================
FROM eclipse-temurin:24-jre-alpine AS runtime

# Create a non-root system user for strict container security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

WORKDIR /app

# Copy the extracted layers from the builder stage
COPY --from=builder /build/dependencies/ ./
COPY --from=builder /build/spring-boot-loader/ ./
COPY --from=builder /build/snapshot-dependencies/ ./
COPY --from=builder /build/application/ ./

EXPOSE 8080

# Run the application using Spring's optimized JarLauncher
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]