# FROM maven:3.9-eclipse-temurin-17 AS build
# WORKDIR /workspace
# COPY pom.xml ./pom.xml
# COPY user-service/pom.xml ./user-service/pom.xml
# COPY user-service/src ./user-service/src
# RUN mvn -f user-service/pom.xml -DskipTests package

# FROM eclipse-temurin:17-jre
# WORKDIR /app
# COPY --from=build /workspace/user-service/target/*.jar app.jar
# EXPOSE 8081
# ENTRYPOINT ["java","-jar","/app/app.jar"]
