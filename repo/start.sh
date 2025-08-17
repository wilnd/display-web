#!/bin/bash
export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3307/linkwall?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export SPRING_DATASOURCE_USERNAME=linkwall
export SPRING_DATASOURCE_PASSWORD=strong_password
cd /Users/chenhao/code/personal/display-web/repo/apps/server-java
./mvnw spring-boot:run