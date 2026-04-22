# Stage 1: Use Maven for building
FROM maven:3.8.5-openjdk-17-slim AS build
WORKDIR /app

COPY ./order-service ./order-service

WORKDIR /app/order-service
RUN mvn clean package -DskipTests

# Stage 2: use OpenJDK for running
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/order-service/target/*.jar order-service.jar
EXPOSE 8083
ENTRYPOINT ["java","-jar","order-service.jar"]