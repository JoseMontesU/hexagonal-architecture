# Build Stage
FROM gradle:jdk25 AS builder
WORKDIR /app
# Copiamos primero el build para aprovechar la caché de capas de docker
COPY build.gradle settings.gradle ./
# Copiamos el source code y compilamos
COPY src src
RUN gradle build -x test

# Runtime Stage
FROM eclipse-temurin:25-jre
WORKDIR /app
# Copiamos el jar generado en la fase anterior
COPY --from=builder /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
