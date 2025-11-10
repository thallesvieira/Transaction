FROM gradle:8.10-jdk17 AS builder
WORKDIR /app
COPY . .
RUN gradle clean build -x test

FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar transfer.jar
EXPOSE 7001
ENTRYPOINT ["java", "-jar", "transfer.jar"]