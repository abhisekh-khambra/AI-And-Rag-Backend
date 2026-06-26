FROM openjdk:17-jdk-slim

ARG JAR_FILE=target/ai-chat-backend-1.0.0.jar

COPY ${JAR_FILE} app.jar

ENTRYPOINT ["java", "-jar", "/app.jar"]

EXPOSE 8080
