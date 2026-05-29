FROM eclipse-temurin:21-jdk-jammy

WORKDIR /app

# Copy Maven wrapper and pom.xml
COPY backend/novapay-api/mvnw ./
COPY backend/novapay-api/.mvn ./.mvn
COPY backend/novapay-api/pom.xml ./

# Build stage
RUN chmod +x ./mvnw && \
    ./mvnw clean package -DskipTests -q

# Runtime stage - Security hardened
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Create non-root user for security
RUN useradd -m -u 1000 -s /sbin/nologin appuser && \
    chown -R appuser:appuser /app

# Copy the JAR from build stage
COPY --from=0 /app/target/*.jar app.jar
RUN chown appuser:appuser app.jar

# Switch to non-root user
USER appuser

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/api/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
