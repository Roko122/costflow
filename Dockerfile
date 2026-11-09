FROM eclipse-temurin:27-jre-alpine

WORKDIR /opt/costflow

COPY target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]