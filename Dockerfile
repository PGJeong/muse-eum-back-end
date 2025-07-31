FROM openjdk:17-alpine
RUN apk add --no-cache curlWORKDIR /app
COPY build/libs/*.jar ./app.jar
ENTRYPOINT ["java","-jar", "-Duser.timezone=Asia/Seoul", "app.jar"]