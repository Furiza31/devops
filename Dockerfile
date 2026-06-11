FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /workspace

COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw
RUN ./mvnw -q -DskipTests dependency:go-offline

COPY src src
RUN ./mvnw -q -DskipTests package \
    && mkdir -p /workspace/dist \
    && cp target/*.jar /workspace/dist/calculator.jar

FROM build AS jar

RUN cp /workspace/dist/calculator.jar /calculator.jar

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=build /workspace/dist/calculator.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
