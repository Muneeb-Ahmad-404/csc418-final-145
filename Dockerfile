# Stage 1: build the JAR with Maven and Java 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# Stage 2: small Java 17 runtime that only holds the JAR
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /src/target/shopcalc.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
