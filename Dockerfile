# syntax=docker/dockerfile:1

# ---------- Etapa 1: compilación con Maven y JDK 25 ----------
FROM maven:3.10-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

# El proyecto necesita Java 25 (ver <java.version> del pom).
RUN mvn -B -q clean package -Dmaven.test.skip=true

# ---------- Etapa 2: ejecución con solo el JRE ----------
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/*.jar /app/app.jar

# Usuario sin privilegios (no es necesario que exista en /etc/passwd).
USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
