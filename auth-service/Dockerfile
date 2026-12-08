FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests package && cp target/*-SNAPSHOT.jar /workspace/app.jar
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=build --chown=appuser:appgroup /workspace/app.jar /app/app.jar
USER appuser
EXPOSE 8083
ENTRYPOINT ["java","-jar","/app/app.jar"]
