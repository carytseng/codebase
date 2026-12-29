FROM eclipse-temurin:25-jre-alpine
ENV TZ=Asia/Shanghai
RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
COPY target/codebase-0.0.1-SNAPSHOT.jar /app.jar
CMD ["java", "-Xmx1024m", "-Xms256m", "-jar", "/app.jar"]
