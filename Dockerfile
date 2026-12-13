# ---------- Stage 1: build the production jar ----------
# Multi-arch images: work on Apple silicon (arm64), Intel Macs and Windows (amd64).
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Download dependencies first so later builds are faster.
COPY pom.xml .
RUN mvn -B -q -Pproduction dependency:go-offline || true

# Build: compiles Java, builds the Vaadin frontend bundle (Node.js is
# downloaded automatically by the Vaadin Maven plugin) and packages the jar.
COPY src ./src
RUN mvn -B -Pproduction -DskipTests package

# ---------- Stage 2: small runtime image ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN groupadd --system pulselink && useradd --system --gid pulselink pulselink
COPY --from=build /app/target/pulselink-*.jar /app/app.jar
USER pulselink

EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
