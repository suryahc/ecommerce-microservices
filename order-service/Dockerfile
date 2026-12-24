# FROM maven:3.9-eclipse-temurin-17 AS build
# WORKDIR /workspace
# COPY pom.xml ./pom.xml
# COPY order-service/pom.xml ./order-service/pom.xml
# COPY order-service/src ./order-service/src
# RUN mvn -f order-service/pom.xml -DskipTests package

# FROM eclipse-temurin:17-jre
# WORKDIR /app
# COPY --from=build /workspace/order-service/target/*.jar app.jar
# EXPOSE 8083
# ENTRYPOINT ["java","-jar","/app/app.jar"]
