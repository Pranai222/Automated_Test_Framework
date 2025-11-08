# Start from a reliable Java environment
FROM eclipse-temurin:17-jdk-jammy



# Define the JAR file location created by Maven
ARG JAR_FILE=target/*.jar

# Copy the compiled JAR file into the container's root directory
COPY ${JAR_FILE} app.jar

# Define the command that runs the application
ENTRYPOINT ["java","-jar","/app.jar"]