FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY kafka-event-listener/pom.xml .
RUN mvn -q -B dependency:go-offline
COPY kafka-event-listener/src ./src
RUN mvn -q -B package

FROM quay.io/keycloak/keycloak:26.4.7
COPY --from=build /build/target/keycloak-kafka-event-listener.jar /opt/keycloak/providers/
COPY themes/bricklayers /opt/keycloak/themes/bricklayers
