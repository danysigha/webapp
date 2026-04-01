# ---------- Build stage ----------
FROM sapmachine:21-jdk-ubuntu-24.04 AS builder

WORKDIR /opt/app

# Copy Gradle wrapper & config first (for layer caching)
COPY gradlew ./
COPY gradle gradle
COPY settings.gradle build.gradle ./

RUN chmod +x gradlew

# Pre-download dependencies
RUN ./gradlew dependencies --no-daemon

# Copy source
COPY ./src ./src

# Build the app
RUN ./gradlew build -x test --no-daemon

# ---------- Runtime stage ----------
FROM sapmachine:21-jre-ubuntu-24.04 AS final

WORKDIR /opt/app
EXPOSE 8080

# Setup an app user so the container doesn't run as the root user
RUN useradd app && chown app:app /opt/app

# Create log directory with proper permissions
RUN mkdir -p /var/log/csye6225 && chown app:app /var/log/csye6225

USER app

COPY --from=builder /opt/app/build/libs/app.jar app.jar
ENTRYPOINT ["java", "-jar", "/opt/app/app.jar"]