FROM eclipse-temurin:17-jre-alpine
ARG MODULE
COPY ${MODULE}/target/${MODULE}-2.0.0.jar /opt/menu/app.jar
USER 10001:10001
ENTRYPOINT ["java","-XX:MaxRAMPercentage=65","-jar","/opt/menu/app.jar"]