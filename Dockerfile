FROM node:24-alpine AS frontend
WORKDIR /app
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

FROM eclipse-temurin:21-jdk-alpine AS backend
WORKDIR /app
COPY backend/.mvn .mvn
COPY backend/mvnw backend/pom.xml ./
RUN sh ./mvnw -B -q dependency:go-offline
COPY backend/src/main src/main
COPY --from=frontend /app/dist/frontend/browser src/main/resources/static
RUN sh ./mvnw -B -q package -Dmaven.test.skip=true \
    && java -Djarmode=tools -jar target/backfill-*.jar extract --destination extracted \
    && mv extracted/backfill-*.jar extracted/app.jar

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=backend /app/extracted/lib lib
COPY --from=backend /app/extracted/app.jar app.jar
USER app
EXPOSE 8080
# Sized for a 512 MB container: heap + metaspace + code cache + thread stacks stay well below it.
ENV JAVA_TOOL_OPTIONS="-Xmx192m -XX:MaxMetaspaceSize=160m -XX:ReservedCodeCacheSize=48m -Xss512k -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["java", "-jar", "app.jar"]
