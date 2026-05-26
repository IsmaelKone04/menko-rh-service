# Stage 1 — Build
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /workspace

COPY pom.xml .
COPY menko-domain/pom.xml menko-domain/
COPY menko-application/pom.xml menko-application/
COPY menko-infrastructure/pom.xml menko-infrastructure/
COPY menko-presentation/pom.xml menko-presentation/
COPY menko-boot/pom.xml menko-boot/

# Download dependencies first (cache layer)
RUN apk add --no-cache maven && \
    mvn dependency:go-offline -B

COPY menko-domain/src menko-domain/src
COPY menko-application/src menko-application/src
COPY menko-infrastructure/src menko-infrastructure/src
COPY menko-presentation/src menko-presentation/src
COPY menko-boot/src menko-boot/src

RUN mvn clean package -DskipTests -B -pl menko-boot -am

# Stage 2 — Runtime
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

RUN addgroup -S menko && adduser -S menko -G menko

COPY --from=builder /workspace/menko-boot/target/*.jar app.jar
RUN chown menko:menko app.jar

USER menko

EXPOSE 8080

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
