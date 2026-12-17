FROM gradle:8.7-jdk21 AS build
WORKDIR /app
COPY settings.gradle.kts build.gradle.kts gradlew ./
COPY gradle gradle
COPY src src
RUN chmod +x gradlew && ./gradlew bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
# Keep the base image patched (fixes available CVEs reported by Trivy)
RUN apk upgrade --no-cache
WORKDIR /app
RUN addgroup -g 1000 -S wowsm && adduser -u 1000 -S wowsm -G wowsm
COPY --from=build /app/build/libs/*.jar app.jar
RUN mkdir -p /app/data /app/logs && chown -R wowsm:wowsm /app
USER wowsm
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
