FROM maven:3-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .

RUN mvn clean install -DskipTest
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY --from=build /app/target/*.jar /app/comunicacao_api.jar
EXPOSE 8080
CMD ["java", "-jar", "/app/comunicacao_api.jar"]