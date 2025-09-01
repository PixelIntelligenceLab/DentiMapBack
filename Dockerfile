  FROM maven:3.9-eclipse-temurin-17 AS build
  WORKDIR /app
  COPY pom.xml .
  RUN mvn -q -B -DskipTests dependency:go-offline
  COPY src ./src
  RUN mvn -q -B -DskipTests package

  # ---- Runtime stage ----
  FROM eclipse-temurin:17-jre
  RUN useradd -ms /bin/sh app
  USER app
  WORKDIR /app
  COPY --from=build /app/target/*.jar /app/app.jar
  EXPOSE 8080
  HEALTHCHECK --interval=30s --timeout=5s --retries=5 CMD curl -fsS http://localhost:8080/actuator/info || exit 1
  ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Dfile.encoding=UTF-8"
  ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]