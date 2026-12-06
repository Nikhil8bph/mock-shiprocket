# syntax=docker/dockerfile:1
FROM eclipse-temurin:21-jdk-noble AS build
WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN --mount=type=cache,target=/root/.m2 chmod +x mvnw && ./mvnw --batch-mode --no-transfer-progress dependency:go-offline

COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 ./mvnw --batch-mode --no-transfer-progress -Dmaven.test.skip=true package

FROM eclipse-temurin:21-jre-noble
WORKDIR /app

COPY --from=build /workspace/target/shiprocket-mock-*.jar /app/shiprocket-mock.jar

ENV SERVER_ADDRESS=0.0.0.0
EXPOSE 8080
# Render grants access to mounted secret files through group 1000.
USER 10001:1000

ENTRYPOINT ["java", "-jar", "/app/shiprocket-mock.jar"]
