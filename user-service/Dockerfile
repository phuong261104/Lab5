# Stage 1: Use Maven for building
FROM maven:3.8.5-openjdk-17-slim AS build
WORKDIR /app

COPY ./user-service ./user-service

WORKDIR /app/user-service
RUN mvn clean package -DskipTests

# Stage 2: use OpenJDK for running
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/user-service/target/*.jar user-service.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","user-service.jar"]