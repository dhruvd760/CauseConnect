# Stage 1: Build Spring Boot JAR
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Run JAR
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/happy-tails-portal-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "if [ -z \"$DB_URL\" ] && [ -n \"$DB_HOST\" ]; then export DB_URL=\"jdbc:postgresql://${DB_HOST}:${DB_PORT:-5432}/${DB_NAME}\"; fi; exec java -Dserver.port=${PORT:-8080} -jar app.jar"]
