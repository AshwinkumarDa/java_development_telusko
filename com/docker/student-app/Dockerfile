# • Dockerfile: A plain-text script containing step-by-step instructions to package your compiled Spring Boot .jar file, a Java Runtime Environment (JRE), and any necessary dependencies into a portable, isolated snapshot called a Docker Image.

FROM eclipse-temurin:25-jdk
ADD target/student-app.jar  student-app.jar
ENTRYPOINT ["java", "-jar", "/student-app.jar"]