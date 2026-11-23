FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY src src
RUN mvn -q package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/target/catalogo-1.0.0.jar app.jar
ENV CATALOGO_DB=/data/catalogo
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
