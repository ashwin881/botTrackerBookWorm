# Build stage
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app

# Create directory for SQLite database
RUN mkdir -p /app/data

COPY --from=build /app/target/bookworm-tracker.jar app.jar

EXPOSE 8080

# Use Render's PORT environment variable
ENTRYPOINT ["java", "-Dserver.port=${PORT:8080}", "-jar", "app.jar"]