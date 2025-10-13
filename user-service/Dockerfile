FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY . ./
RUN mvn -pl user-service -am clean package -DskipTests

FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY --from=build /app/user-service/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
