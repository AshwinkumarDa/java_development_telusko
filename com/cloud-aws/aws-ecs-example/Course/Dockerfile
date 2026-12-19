FROM eclipse-temurin:25-jdk

WORKDIR /app

# Copy build jar into container
ADD target/course-app.jar  app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
