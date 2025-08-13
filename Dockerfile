FROM openjdk:17-alpine
RUN apk add --no-cache ffmpeg ca-certificates tzdata && update-ca-certificates
WORKDIR /app
COPY build/libs/*.jar ./app.jar
ENV MEDIA_FFPROBE_PATH=/usr/bin/ffprobe
ENTRYPOINT ["java","-jar", "-Duser.timezone=Asia/Seoul", "app.jar"]