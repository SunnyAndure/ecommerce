
# Stage 1: Build the Spring Boot application
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

# Copy the User Service project
COPY . .

# Make Gradle wrapper executable
RUN chmod +x gradlew

# Build the executable Spring Boot JAR
RUN ./gradlew clean bootJar -x test

# Find the executable JAR and rename it
RUN JAR_FILE=$(find build/libs -maxdepth 1 -type f -name "*.jar" ! -name "*-plain.jar" | head -n 1) \
    && test -n "$JAR_FILE" \
    && cp "$JAR_FILE" /app/app.jar


# Stage 2: Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy only the executable JAR from the build stage
COPY --from=build /app/app.jar app.jar

# User Service port
EXPOSE 8081

# Start Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
