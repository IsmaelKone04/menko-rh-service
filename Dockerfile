# ─── Stage 1 : Build ───────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /workspace

# Copy POMs first — Docker layer cache : rebuild deps only if POMs change
COPY pom.xml .
COPY menko-domain/pom.xml         menko-domain/
COPY menko-application/pom.xml    menko-application/
COPY menko-infrastructure/pom.xml menko-infrastructure/
COPY menko-presentation/pom.xml   menko-presentation/
COPY menko-boot/pom.xml           menko-boot/

RUN mvn dependency:go-offline -B -q

COPY menko-domain/src         menko-domain/src
COPY menko-application/src    menko-application/src
COPY menko-infrastructure/src menko-infrastructure/src
COPY menko-presentation/src   menko-presentation/src
COPY menko-boot/src           menko-boot/src

RUN mvn clean package -DskipTests -B -q -pl menko-boot -am

# ─── Stage 2 : Runtime ─────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

LABEL org.opencontainers.image.title="Menko RH API" \
      org.opencontainers.image.description="Plateforme RH multi-filiales Groupe Menko" \
      org.opencontainers.image.version="0.1.0" \
      org.opencontainers.image.vendor="Menko Digitech"

WORKDIR /app

RUN addgroup -S menko && adduser -S menko -G menko && \
    mkdir -p /app/storage && \
    chown -R menko:menko /app

COPY --from=builder --chown=menko:menko /workspace/menko-boot/target/menko-boot-*.jar app.jar

USER menko

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health | grep -q '"status":"UP"' || exit 1

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
