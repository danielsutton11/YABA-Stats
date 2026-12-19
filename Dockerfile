# Build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

# Run
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/yaba-stats.jar app.jar
# Memory: Railway bills for what the container holds. Cap the heap (the app needs well under 384 MB), use the
# serial collector (lean, and it hands freed memory back), keep thread stacks small, and restart cleanly
# rather than limp on if memory ever runs out. Override on Railway with a JAVA_OPTS variable if needed.
ENV JAVA_OPTS="-Xms64m -Xmx384m -XX:+UseSerialGC -XX:MinHeapFreeRatio=10 -XX:MaxHeapFreeRatio=30 -XX:MaxMetaspaceSize=160m -XX:ReservedCodeCacheSize=64m -Xss512k -XX:+ExitOnOutOfMemoryError"
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
