FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy Maven wrapper and pom files
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY document-service/pom.xml ./document-service/
COPY common/pom.xml ./common/

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY common/src ./common/src/
COPY document-service/src ./document-service/src/

# Build the application
RUN ./mvnw clean package -pl document-service -am -DskipTests

# Run the application
EXPOSE 8080
CMD ["java", "-jar", "document-service/target/document-service-1.0.0.jar"]
