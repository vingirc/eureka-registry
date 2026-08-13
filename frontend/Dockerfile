# syntax=docker/dockerfile:1
FROM node:20-alpine AS build
WORKDIR /build
COPY package.json package-lock.json* ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine AS runtime
COPY --from=build /build/dist /usr/share/nginx/html
# Template + envsubst (mecanismo propio de la imagen oficial de nginx) en vez de
# un nginx.conf fijo: así la misma imagen sirve para Docker Compose (valores por
# defecto de abajo) y Railway (se sobreescriben GATEWAY_HOST/AUTH_HOST al desplegar).
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
ENV GATEWAY_HOST=gateway \
    AUTH_HOST=auth-server \
    RESOLVER_IP=127.0.0.11
EXPOSE 80
