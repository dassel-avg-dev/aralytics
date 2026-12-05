# Multi-stage build for the Aralytics API.
# Build context: ./backend

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine AS runtime
RUN addgroup -S aralytics && adduser -S aralytics -G aralytics
WORKDIR /app
COPY --from=build --chown=aralytics:aralytics /workspace/target/backend-*.jar app.jar
USER aralytics
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
