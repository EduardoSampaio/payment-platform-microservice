FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw
COPY src/ src/
RUN ./mvnw -B -Dmaven.test.skip=true package

FROM eclipse-temurin:25-jre

WORKDIR /app
ENV SERVER_PORT=8301
EXPOSE 8301

RUN groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app --home-dir /app app

COPY --from=build --chown=app:app /workspace/target/transfer-service-0.0.1-SNAPSHOT.jar /app/app.jar

USER app
ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", "-jar", "/app/app.jar"]
