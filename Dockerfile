FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app
COPY pom.xml .
COPY src ./src

RUN apk add --no-cache maven && \
    mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Add non-root user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

COPY --from=builder /app/target/*.jar app.jar

# Environment variables for Snowflake configuration
ENV DATACENTER_ID=0
ENV MACHINE_ID=0

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
