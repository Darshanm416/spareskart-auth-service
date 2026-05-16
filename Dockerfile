# syntax=docker/dockerfile:1

FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
COPY src ./src
RUN mvn -q -ntp -B package -DskipTests

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN useradd --system --home /nonexistent --shell /usr/sbin/nologin appuser
COPY --from=build /src/target/auth-service-*.jar /app/app.jar
USER appuser
EXPOSE 8081
ENV SERVER_PORT=8081
ENTRYPOINT ["java","-jar","/app/app.jar"]
