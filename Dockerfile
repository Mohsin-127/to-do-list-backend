# syntax=docker/dockerfile:1

# =====================================================================
# 1) Build stage: compile and package the Spring Boot jar
# =====================================================================
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Copy the POM first so the dependency layer is cached across code changes
COPY pom.xml ./
RUN mvn -B -ntp dependency:go-offline

COPY src ./src
RUN mvn -B -ntp -DskipTests package

# =====================================================================
# 2) Runtime stage: small JRE image, non-root user
# =====================================================================
FROM eclipse-temurin:21-jre-jammy AS runtime

LABEL org.opencontainers.image.title="to-do-list-backend"
LABEL org.opencontainers.image.description="Spring Boot to-do list REST API"

WORKDIR /app

RUN groupadd --system spring \
    && useradd --system --gid spring --home-dir /app spring

COPY --from=build --chown=spring:spring /workspace/target/to-do-list-*.jar /app/app.jar

USER spring:spring

EXPOSE 8080

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
