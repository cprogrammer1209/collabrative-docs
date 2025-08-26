FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy Maven wrapper and pom files
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY collaboration-service/pom.xml ./collaboration-service/
COPY common/pom.xml ./common/

# Download dependencies
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY common/src ./common/src/
COPY collaboration-service/src ./collaboration-service/src/

# Build the application
RUN ./mvnw clean package -pl collaboration-service -am -DskipTests

# Run the application
EXPOSE 8080
CMD ["java", "-jar", "collaboration-service/target/collaboration-service-1.0.0.jar"]
