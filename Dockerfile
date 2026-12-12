FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
COPY --from=build /app/target/online-library-1.0.0.jar /app.jar
ENV SERVER_SERVLET_SESSION_COOKIE_SECURE=true
USER 1000
CMD ["java","-XX:MaxRAMPercentage=70","-jar","/app.jar"]
