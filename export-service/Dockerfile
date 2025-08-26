FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy Maven wrapper and pom files
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY export-service/pom.xml ./export-service/
COPY common/pom.xml ./common/

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY common/src ./common/src/
COPY export-service/src ./export-service/src/

# Build the application
RUN ./mvnw clean package -pl export-service -am -DskipTests

# Create exports directory
RUN mkdir -p /app/exports

# Run the application
EXPOSE 8080
CMD ["java", "-jar", "export-service/target/export-service-1.0.0.jar"]
