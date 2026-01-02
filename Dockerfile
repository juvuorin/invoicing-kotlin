# Build stage
FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /app

# Copy Gradle wrapper and build files first (for better caching)
COPY gradlew gradlew
COPY gradle gradle
COPY build.gradle.kts build.gradle.kts
COPY settings.gradle.kts settings.gradle.kts

# Make gradlew executable
RUN chmod +x gradlew

# Download dependencies (cached layer)
RUN ./gradlew dependencies --no-daemon

# Copy source code
COPY src src

# Copy additional resources needed for the build
COPY Finvoice3.0.xsd Finvoice3.0.xsd
COPY samples samples

# Build the application distribution
RUN ./gradlew installDist --no-daemon

# Runtime stage
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Create a non-root user for security
RUN groupadd -r invoicing && useradd -r -g invoicing invoicing

# Copy the built distribution from builder stage
COPY --from=builder /app/build/install/invoicing-kotlin ./

# Create data directory for SQLite database
RUN mkdir -p /app/data && chown -R invoicing:invoicing /app

# Switch to non-root user
USER invoicing

# Expose the application port
EXPOSE 8080

# Set environment variables
ENV JAVA_OPTS="-Xmx512m -Xms256m"

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
    CMD curl -f http://localhost:8080/health || exit 1

# Run the application
CMD ["./bin/invoicing-kotlin"]
