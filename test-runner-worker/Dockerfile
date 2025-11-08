# Start from Java 17 base
FROM eclipse-temurin:17-jdk-jammy

WORKDIR /app

# Install Maven and copy project files
RUN apt-get update && apt-get install -y maven

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src

# Build the jar
RUN mvn clean package -DskipTests

# Run the worker Spring Boot app
CMD ["java", "-jar", "target/test-runner-worker-0.0.1-SNAPSHOT.jar"]
