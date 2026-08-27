FROM gradle:9.2.1-jdk21-corretto AS builder
WORKDIR /app
COPY ../../build.gradle ../../settings.gradle ../../gradle.properties ./
COPY ../../gradle ./gradle
COPY src ./1.BrokerTopology/camel-app/src
RUN gradle :broker-topology:build -x test -q

FROM amazoncorretto:21-alpine-jre
WORKDIR /app
COPY --from=builder /app/build/libs/broker-topology.jar .
EXPOSE 8080
CMD ["java", "-jar", "broker-topology.jar"]
