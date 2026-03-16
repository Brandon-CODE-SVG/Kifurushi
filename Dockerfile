# Stage 1: Build the Spring Boot App using Maven & Java 21
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Setup the Runtime Environment with Java 21
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
# This automatically grabs your compiled Kifurushi jar file
COPY --from=build /app/target/*SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]