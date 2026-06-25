# ===================================================================
# DEVBANK — Dockerfile (multi-stage build)
# Stage 1: build com Maven
# Stage 2: imagem final enxuta com JRE
# ===================================================================

# -------------------------------------------------------------------
# Stage 1 — Build
# -------------------------------------------------------------------
FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

# Copia apenas o pom.xml primeiro para aproveitar cache de dependências
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia o restante do código e compila (pula testes — rodam separado)
COPY src ./src
RUN mvn clean package -DskipTests -B

# -------------------------------------------------------------------
# Stage 2 — Runtime
# -------------------------------------------------------------------
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Usuário não-root por segurança
RUN addgroup -S devbank && adduser -S devbank -G devbank
USER devbank

# Copia o jar gerado no stage de build
COPY --from=build /app/target/*.jar app.jar

# Porta exposta
EXPOSE 8080

# Health check básico
HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
