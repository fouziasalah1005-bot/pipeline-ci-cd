# ---------- Stage 1 : build (JDK + Maven) ----------
# Image contenant Maven et le JDK 21 : sert uniquement à compiler, elle ne sera pas dans l'image finale.
# --platform=$BUILDPLATFORM : compile sur l'architecture de la machine de build (rapide) ;
# le jar produit fonctionne ensuite sur amd64 comme sur arm64.
FROM --platform=$BUILDPLATFORM maven:3.9.9-eclipse-temurin-21 AS build

# Dossier de travail dans le conteneur de build (créé s'il n'existe pas).
WORKDIR /opt

# Copie d'abord le pom.xml seul : tant qu'il ne change pas, Docker réutilise le cache de l'étape suivante.
COPY pom.xml pom.xml

# Télécharge les dépendances Maven (mises en cache dans une couche Docker -> builds suivants plus rapides).
RUN mvn -q dependency:go-offline

# Copie le code source (cette couche est reconstruite à chaque modification du code).
COPY src src

# Compile et produit le jar exécutable dans /opt/target/ (les tests sont lancés par la CI, pas ici).
RUN mvn -q -DskipTests package

# ---------- Stage 2 : runtime (JRE seul) ----------
# Image finale légère : uniquement le JRE 21 sur Alpine Linux, sans Maven ni code source.
FROM eclipse-temurin:21-jre-alpine

# Dossier de travail de l'application dans l'image finale.
WORKDIR /app

# Crée un utilisateur système sans privilèges (l'application ne doit pas tourner en root).
RUN addgroup -S spring && adduser -S spring -G spring

# Récupère uniquement le jar produit par le stage "build" et le renomme app.jar.
COPY --from=build /opt/target/*.jar app.jar

# Exécute les instructions suivantes, et donc l'application, avec l'utilisateur non-root.
USER spring

# Documente le port écouté par l'application (server.port dans application.yml).
EXPOSE 8081

# Commande lancée au démarrage du conteneur.
ENTRYPOINT ["java", "-jar", "app.jar"]
