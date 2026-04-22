# Stage 1: Use Maven for building
FROM maven:3.8.5-openjdk-17-slim AS build
WORKDIR /app

COPY ./food-service ./food-service

WORKDIR /app/food-service
RUN mvn clean package -DskipTests

# Stage 2: use OpenJDK for running
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/food-service/target/*.jar food-service.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","food-service.jar"]