# Multi-stage build for Java Spring IM server
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /build
COPY pom.xml .
COPY im-common/pom.xml im-common/
COPY im-domain/pom.xml im-domain/
COPY im-infrastructure/pom.xml im-infrastructure/
COPY im-api/pom.xml im-api/
COPY im-websocket/pom.xml im-websocket/
COPY im-app/pom.xml im-app/
RUN apk add --no-cache maven && mvn -q dependency:go-offline -DskipTests || true
COPY . .
RUN mvn -q install -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /build/im-app/target/im-app-*.jar app.jar
ENV PORT=3000
EXPOSE 3000
ENTRYPOINT ["java", "-jar", "app.jar"]
