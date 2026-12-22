#!/bin/bash

set -a
source .env
set +a

./mvnw clean

./mvnw compile

./mvnw spring-boot:run

# ./run.sh
# http://localhost:8080/login
# Online: https://budget-tracker-4w5m.onrender.com/login