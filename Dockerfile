# ==========================================
# Stage 1: Build the application
# ==========================================
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml and cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B || true

# Copy project source code and build the WAR package
COPY src ./src
RUN mvn clean package -DskipTests

# ==========================================
# Stage 2: Production runtime environment (Tomcat 10)
# ==========================================
FROM tomcat:10.1-jdk17-temurin
WORKDIR /usr/local/tomcat

# Clean up default Tomcat webapps to prevent conflicts
RUN rm -rf webapps/*

# Copy the generated WAR file from Stage 1 to Tomcat's webapps directory as ROOT.war
COPY --from=build /app/target/*.war webapps/ROOT.war

# Set Timezone to Asia/Phnom_Penh (matches scheduler configuration)
ENV TZ=Asia/Phnom_Penh


# >>> CHANGE TOMCAT PORT FROM 8080 TO 8091 AND INCREASE MAX LOCALES <<<
RUN sed -i 's/port="8080"/port="8091" maxLocaleCount="100"/' conf/server.xml

# Application port
EXPOSE 8091

# Launch Tomcat
CMD ["catalina.sh", "run"]
