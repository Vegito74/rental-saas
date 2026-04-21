FROM ubuntu:latest
LABEL authors="Winterhold74"
FROM openjdk:17
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} rental-saas.jar
ENTRYPOINT ["java", "-jar", "rental-saas.jar"]
EXPOSE 8080