FROM gradle:9.2.1-jdk21-corretto AS builder
WORKDIR /app
COPY ../../build.gradle ../../settings.gradle ../../gradle.properties ./
COPY ../../gradle ./gradle
COPY src ./2.MediatorTopology/camel-app/src
RUN gradle :mediator-topology:build -x test -q

FROM amazoncorretto:21-alpine-jre
WORKDIR /app
COPY --from=builder /app/build/libs/mediator-topology.jar .
EXPOSE 8080
CMD ["java", "-jar", "mediator-topology.jar"]
