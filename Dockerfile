# Stage 1: Build and test the application
FROM maven:3.9-eclipse-temurin-17-alpine AS builder

WORKDIR /build

ENV MAVEN_OPTS="-Xmx384m"

COPY pom.xml .
COPY src ./src

RUN mvn -B clean verify

# Stage 2: Production runtime
FROM eclipse-temurin:17-jre-jammy

RUN groupadd --gid 10001 educore \
    && useradd --uid 10001 \
    --gid 10001 \
    --no-create-home \
    --shell /usr/sbin/nologin educore

WORKDIR /app

COPY --from=builder \
    --chown=10001:10001 \
    /build/target/student-service-1.0.0.jar \
    /app/app.jar

RUN mkdir -p /app/certs \
    && chown 10001:10001 /app/certs

USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-Xms64m", "-Xmx256m", "-XX:+UseSerialGC", "-jar", "/app/app.jar"]
