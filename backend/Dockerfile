FROM maven:3.9.11-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY pom.xml ./
RUN mvn -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine

RUN apk add --no-cache wget

WORKDIR /app

COPY --from=build /workspace/target/todo-backend-0.0.1-SNAPSHOT.jar /app/todo-backend.jar

EXPOSE 8080

CMD ["java", "-jar", "/app/todo-backend.jar"]
