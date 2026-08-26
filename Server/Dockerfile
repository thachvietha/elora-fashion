FROM gradle:7.4.2-jdk17 AS build
WORKDIR /app

# Chỉ copy file cấu hình thư viện trước để tận dụng Docker Cache
COPY build.gradle settings.gradle gradlew ./
COPY gradle ./gradle
RUN chmod +x ./gradlew

# Lệnh này tải toàn bộ thư viện về và được Docker cache lại (rất nhanh cho lần sau)
RUN ./gradlew dependencies --no-daemon || return 0

# Copy mã nguồn và tiến hành build thực sự
COPY src ./src
RUN ./gradlew build -x test --no-daemon

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8386
ENTRYPOINT ["java", "-jar", "app.jar"]