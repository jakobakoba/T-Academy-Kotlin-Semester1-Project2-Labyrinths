ARG RUNTIME_IMAGE=gradle:8.14.0-jdk24

FROM ${RUNTIME_IMAGE}

WORKDIR /app
USER nobody
COPY build/libs/hw-2-labyrinths-1.0.jar .

ENTRYPOINT ["java", "-jar", "hw-2-labyrinths-1.0.jar"]
