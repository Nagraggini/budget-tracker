# Build stage: a projekt lefordítása és JAR csomagolása Maven segítségével.
# Java verzió a pom.xml-ben van beállítva (Java 21).

# A FROM sor létrehoz egy ideiglenes konténert.
FROM maven:3.9-eclipse-temurin-21 AS build
# Fordításra szolgál.
WORKDIR /app

# Előbb csak a pom.xml-t másoljuk, hogy a függőségek gyorsítótárazva legyenek.
COPY pom.xml .
RUN mvn -B dependency:go-offline

# A forráskód bemásolása a build konténerbe.
COPY src ./src

# Lefordítja a Java kódot és létrehozza a JAR fájlt. Ezt a jar fájlt használjuk lentebb a COPY sorban.
RUN mvn -B clean package -DskipTests

# Run stage: ez a konténer fogja futtatni az alkalmazást.
# Java verzió a pom.xml-ben van beállítva (Java 21 JRE a futtatáshoz).
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Nem-root felhasználó létrehozása a biztonságosabb futtatáshoz.
RUN useradd -r -s /bin/false appuser

# Ez átmásolja a fentebb létrehozott JAR fájlt a build stage-ből a run stage-be (/app/budget_tracker.jar).
COPY --from=build /app/target/budget-tracker-*.jar /app/budget_tracker.jar
RUN chown appuser:appuser /app/budget_tracker.jar

USER appuser

# A Spring Boot alkalmazás a 8080-as porton fut.
EXPOSE 8080

# Alkalmazás futtatása. ENTRYPOINT: a konténer indításakor a JAR futtatása.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/budget_tracker.jar"]