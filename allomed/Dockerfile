# allomed/Dockerfile
FROM maven:3.9-eclipse-temurin-17 AS dev
WORKDIR /app
COPY allomed/pom.xml .
RUN mvn dependency:go-offline
RUN mkdir -p /app/uploads
CMD ["mvn", "spring-boot:run"]

FROM dev AS build
COPY src ./src
RUN mvn package -DskipTests

FROM eclipse-temurin:17-jre-jammy AS prod
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]