# ============================================================
#  Dockerfile - builds and runs the app in a container (used by Render)
#  Stage 1 compiles the code with Maven, stage 2 runs only the JAR on a small Java runtime.
# ============================================================

# ---------- Stage 1: build ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Download dependencies first (cached between builds if pom.xml doesn't change)
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

# Copy the source code and build the JAR (tests are skipped: they need a local database)
COPY src ./src
RUN mvn -q -B package -DskipTests

# ---------- Stage 2: run ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

# Memory settings that fit a free 512 MB server
ENV JAVA_OPTS="-Xmx300m -Xss512k -XX:MaxMetaspaceSize=128m -XX:+UseSerialGC -XX:TieredStopAtLevel=1"

# Render sets the PORT environment variable; application.properties reads it
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
