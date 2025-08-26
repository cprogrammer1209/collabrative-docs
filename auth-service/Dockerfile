FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy Maven wrapper and pom files
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY auth-service/pom.xml ./auth-service/
COPY common/pom.xml ./common/

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY common/src ./common/src/
COPY auth-service/src ./auth-service/src/

# Build the application
RUN ./mvnw clean package -pl auth-service -am -DskipTests

# Run the application
EXPOSE 8080
CMD ["java", "-jar", "auth-service/target/auth-service-1.0.0.jar"]
