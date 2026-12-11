FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre

WORKDIR /app
RUN groupadd --system civicconnect && \
    useradd --system --gid civicconnect --home-dir /app civicconnect
COPY --from=build --chown=civicconnect:civicconnect \
    /workspace/target/civicconnect-backend-1.0.0.jar /app/app.jar
USER civicconnect
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
