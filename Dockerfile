# ---------- Etapa 1: build (tem Maven/JDK, só serve para compilar) ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build

# Copia primeiro só o necessário para baixar dependências (aproveita o cache do Docker)
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw -q dependency:go-offline

COPY src src
RUN ./mvnw -q package -DskipTests

# ---------- Etapa 2: runtime (imagem final, só com o JRE) ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Roda sem ser root
RUN useradd --system --uid 1001 spring
USER spring

COPY --from=build /build/target/hello-counter-*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
