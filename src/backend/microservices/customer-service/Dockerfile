FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw
COPY src/ src/
RUN ./mvnw -B verify

FROM eclipse-temurin:21-jre

WORKDIR /app
ENV SERVER_PORT=8101
EXPOSE 8101

RUN groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app --home-dir /app app

COPY --from=build --chown=app:app /workspace/target/customer-service-0.0.1-SNAPSHOT.jar /app/app.jar

USER app
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
