# =====================================================================
#  ms-coordination-crise - image Docker (Spring Boot, Java 17)
#  Construction en deux étapes (multi-stage build), comme dans l'atelier Docker :
#    1. "build"   : Maven + JDK compilent le projet et produisent le .jar
#    2. "runtime" : un JRE seul exécute ce .jar
# =====================================================================

# ---------- Étape 1 : compiler avec Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
# Le pom.xml d'abord : la couche des dépendances reste en cache tant qu'il ne change pas
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# ---------- Étape 2 : exécuter avec un JRE seul ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Limite la mémoire de la JVM : une dizaine de conteneurs Java tournent sur le même poste
ENV JAVA_TOOL_OPTIONS="-Xmx256m"
EXPOSE 8086
ENTRYPOINT ["java", "-jar", "app.jar"]
