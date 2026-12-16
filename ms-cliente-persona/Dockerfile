FROM gradle:8.14-jdk21-alpine AS builder
WORKDIR /workspace
COPY . /workspace
RUN gradle :ms-cliente-persona:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /workspace/ms-cliente-persona/build/libs/ms-cliente-persona-*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]

