# =====================================================================
#  webapp - image Docker du frontend (Angular 18)
#  Construction en deux étapes, comme pour les microservices :
#    1. "build"   : Node compile l'application Angular
#    2. "runtime" : Nginx sert les pages et transmet /api à la Gateway
# =====================================================================
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci --no-audit --no-fund
COPY . .
RUN npm run build

FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/web-app/browser /usr/share/nginx/html
EXPOSE 80
