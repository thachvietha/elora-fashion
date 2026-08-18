FROM gradle:7.4.2-jdk17 AS build
WORKDIR /app
COPY . /app/
RUN chmod +x ./gradlew
RUN ./gradlew build -x test

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8386
ENTRYPOINT ["java", "-jar", "app.jar"]