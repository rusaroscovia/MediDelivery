FROM eclipse-temurin:17-jdk-alpine AS build

WORKDIR /app

COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .
COPY src src

RUN chmod +x ./gradlew
RUN ./gradlew bootJar -x test --no-daemon

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN addgroup -S medidelivery && adduser -S medidelivery -G medidelivery

COPY --from=build /app/build/libs/*.jar app.jar

RUN chown medidelivery:medidelivery app.jar

USER medidelivery

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
