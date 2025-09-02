# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

# ---- Runtime stage ----
FROM eclipse-temurin:17-jre

# Install curl for the healthcheck (must be done as root)
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl \
 && rm -rf /var/lib/apt/lists/*

# Create an unprivileged user and switch to it
RUN useradd -ms /bin/sh app
USER app

WORKDIR /app
COPY --from=build /app/target/*.jar /app/app.jar

EXPOSE 8080

# Use exec-form healthcheck; keep it simple and fail fast
HEALTHCHECK --interval=30s --timeout=5s --retries=5 \
  CMD curl -fsS http://localhost:8080/actuator/info || exit 1

# JVM tweaks
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Dfile.encoding=UTF-8"

# Start the app
ENTRYPOINT ["sh","-c","exec java $JAVA_OPTS -jar /app/app.jar"]
