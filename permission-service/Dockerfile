FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy Maven wrapper and pom files
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY permission-service/pom.xml ./permission-service/
COPY common/pom.xml ./common/

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY common/src ./common/src/
COPY permission-service/src ./permission-service/src/

# Build the application
RUN ./mvnw clean package -pl permission-service -am -DskipTests

# Run the application
EXPOSE 8080
CMD ["java", "-jar", "permission-service/target/permission-service-1.0.0.jar"]
