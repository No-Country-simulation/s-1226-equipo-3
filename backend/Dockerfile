# Imagen del backend de Startup CRM para Render (Web Service con runtime Docker)
# Contexto de build: raíz del repositorio. En Render configurar Dockerfile Path = backend/Dockerfile.

FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
COPY backend/.mvn ./.mvn
COPY backend/mvnw ./mvnw
COPY backend/pom.xml ./pom.xml
COPY backend/src ./src
RUN chmod +x ./mvnw && ./mvnw -B clean package -DskipTests

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
COPY --from=build /build/target/backend-0.0.1-SNAPSHOT.jar /app/app.jar
EXPOSE 8080
# Render inyecta PORT (por defecto 10000) en los Web Services.
ENTRYPOINT ["sh", "-c", "exec java -jar /app/app.jar --server.port=${PORT:-8080}"]
