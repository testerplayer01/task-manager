FROM eclipse-temurin:21-jre
WORKDIR /app
COPY build/libs/task-manager-0.0.1-SNAPSHOT.jar app.jar
LABEL authors="danik"

ENTRYPOINT ["java", "-jar", "app.jar"]