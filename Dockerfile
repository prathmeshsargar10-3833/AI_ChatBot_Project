# Use an official OpenJDK runtime as a parent image
FROM eclipse-temurin:17-jdk-alpine

# Set the working directory in the container
WORKDIR /app

# Copy the project's Maven wrapper and pom.xml (for caching dependencies if we were doing a multi-stage build, but keeping it simple here)
# For simplicity in this student project, we will just copy the JAR file after building locally
# OR we can build inside the container. Let's build inside to be "ready to run" without local Maven.

# Install Maven
RUN apk add --no-cache maven

# Copy the project files
COPY . .

# Build the application
RUN mvn clean package -DskipTests

# Expose the port the app runs on
EXPOSE 8081

# Run the jar file
CMD ["java", "-jar", "target/java-sentiment-ai-0.0.1-SNAPSHOT.jar"]
