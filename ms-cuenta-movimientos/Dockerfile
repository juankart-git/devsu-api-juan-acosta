FROM gradle:8.14-jdk21-alpine AS builder
WORKDIR /workspace
COPY . /workspace
RUN gradle :ms-cuenta-movimientos:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /workspace/ms-cuenta-movimientos/build/libs/ms-cuenta-movimientos-*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app/app.jar"]

