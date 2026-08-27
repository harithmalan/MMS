# Multi-stage build: compile with a full JDK, run on a slim JRE.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew && ./gradlew -Pprod clean bootJar -x test

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
# $PORT lets platforms that assign a dynamic port (Railway, Render, ...) still work;
# defaults to 8080 for anything that doesn't set it.
ENTRYPOINT ["sh", "-c", "java -jar app.jar --server.port=${PORT:-8080}"]
