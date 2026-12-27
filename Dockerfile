# Build the Spring Boot application with Java 21.
FROM maven:3.10.2-eclipse-temurin-27 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -B -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B -DskipTests package

# Run as a non-root user in a small Java runtime image.
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S veyora && adduser -S veyora -G veyora
COPY --from=build /workspace/target/veyora-1.1.0.jar /app/app.jar
USER veyora
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-Djava.security.egd=file:/dev/./urandom", "-jar", "/app/app.jar"]
