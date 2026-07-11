ARG REGISTRY_MIRROR=docker.m.daocloud.io
FROM ${REGISTRY_MIRROR}/maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

ARG REGISTRY_MIRROR=docker.m.daocloud.io
FROM ${REGISTRY_MIRROR}/eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/knowledge-service-0.0.1-SNAPSHOT.war app.war
EXPOSE 9091
ENTRYPOINT ["java", "-jar", "app.war"]
