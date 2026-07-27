# Stage 1: Build JAR using Maven 3.9 & JDK 21
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder
WORKDIR /app
COPY pom.xml ../pom.xml
COPY discovery-server/pom.xml ./pom.xml
COPY discovery-server/src ./src
RUN mvn clean package -DskipTests

# Stage 2: Minimal Runtime Environment with JDK 21 Alpine JRE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8761
HEALTHCHECK --interval=10s --timeout=5s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8761/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
