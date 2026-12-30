# Builds the server into one image.
# Tests run separately, with the commands in CLAUDE.md.

FROM eclipse-temurin:25-jdk AS build
WORKDIR /server
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sh ./mvnw -B -ntp dependency:go-offline
COPY src/ src/
RUN sh ./mvnw -B -ntp package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system app
COPY --from=build /server/target/server-*.jar app.jar
USER app
# Vercel sends traffic to port 80 by default. Other hosts can set PORT.
ENV PORT=80
EXPOSE 80
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
