# FRONTEND BUILD
FROM node:20--bullseye-slim AS frontend-build
WORKDIR /frontend

COPY frontend/package*.json ./
RUN npm install

COPY frontend .
RUN npm run build

#BACKEND RUNTIME
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY build/libs/*.jar app.jar

# Vue Build nach Spring static
COPY --from=frontend-build /frontend/dist /app/static

EXPOSE 8080
ENV JAVA_OPTS="-Xms128m -Xmx256m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
