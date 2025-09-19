FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/wcd.jar wcd.jar

ENTRYPOINT ["java", "-jar", "wcd.jar"]
