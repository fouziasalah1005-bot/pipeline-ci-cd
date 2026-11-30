# ---------- Stage 1 : build (Node.js) ----------
# Image Node.js 24 : sert uniquement à compiler l'application Angular, elle ne sera pas dans l'image finale.
# --platform=$BUILDPLATFORM : compile sur l'architecture de la machine de build (rapide) ;
# les fichiers HTML/JS produits sont les mêmes pour amd64 et arm64.
FROM --platform=$BUILDPLATFORM node:24-alpine AS build

# Dossier de travail dans le conteneur de build.
WORKDIR /app

# Copie d'abord les fichiers de dépendances seuls : tant qu'ils ne changent pas, Docker réutilise le cache.
COPY package.json package-lock.json ./

# Installe les versions exactes du package-lock.json (installation reproductible, plus stricte que npm install).
RUN npm ci

# Copie uniquement ce qui est nécessaire à la compilation (pas de node_modules local, pas de tests e2e...).
COPY angular.json tsconfig.json tsconfig.app.json ./
COPY public public
COPY src src

# Compile en mode production (URLs des API lues dans environment.ts) vers dist/frontend/browser.
RUN npx ng build

# ---------- Stage 2 : runtime (Nginx) ----------
# Serveur web léger qui sert les fichiers statiques d'Angular.
FROM nginx:1.27-alpine

# Remplace la configuration par défaut de Nginx par la nôtre.
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Récupère uniquement les fichiers compilés depuis le stage "build".
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html

# Documente le port écouté par Nginx.
EXPOSE 80
