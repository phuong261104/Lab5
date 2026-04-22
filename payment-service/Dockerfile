# Stage 1: Use Maven for building
FROM maven:3.8.5-openjdk-17-slim AS build
WORKDIR /app

COPY ./payment-service ./payment-service

WORKDIR /app/payment-service
RUN mvn clean package -DskipTests

# Stage 2: use OpenJDK for running
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/payment-service/target/*.jar payment-service.jar
EXPOSE 8084
ENTRYPOINT ["java","-jar","payment-service.jar"]