# Frontend de produção: build do Angular servido pelo nginx (ver docker-compose.prod.yml).
FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npx ng build --configuration production

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY api-proxy.conf /etc/nginx/api-proxy.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
