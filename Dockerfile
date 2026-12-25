# 1. Tela
FROM node:24-alpine AS tela
WORKDIR /app/frontend
COPY frontend/package*.json ./
RUN npm ci
COPY exemplos /app/exemplos
COPY frontend ./
RUN npm run build

# 2. API, com a tela dentro
FROM maven:3.9-eclipse-temurin-21 AS api
WORKDIR /app
COPY backend/pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY backend/src ./src
COPY --from=tela /app/frontend/dist ./src/main/resources/static
RUN mvn -B -q package -DskipTests

# 3. Só o necessário para rodar
FROM eclipse-temurin:21-jre
RUN useradd --system app
USER app
COPY --from=api /app/target/analisador-contratos-lgpd-*.jar /app.jar
# Ajustes para o plano gratuito: pouca memória e início mais rápido.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC -XX:TieredStopAtLevel=1"
EXPOSE 8080
CMD ["java", "-jar", "/app.jar"]
