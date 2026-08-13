# Despliegue en Railway — microservicios A y B (eureka-registry)

Checklist para desplegar este proyecto en Railway (cuenta y CLI del usuario —
esto no se puede automatizar desde aquí). Cada servicio se despliega desde su
propio Dockerfile (ya creado en `registry/`, `gateway/`, `client/`, `clientB/`,
`server/`, `frontend/`).

## 0. Prerequisito: subir a GitHub

Este proyecto no es un repo git todavía. Antes de Railway:

```bash
cd eureka-registry
git init
git add .
git commit -m "Dockerize microservicios A y B"
# crear el repo en GitHub y luego:
git remote add origin <url-de-tu-repo>
git push -u origin main
```

## 1. Crear el proyecto en Railway

- Nuevo proyecto en Railway, conectado a este repo de GitHub.
- Añadir primero el plugin **Postgres** (Railway → New → Database → PostgreSQL).
  Railway inyecta automáticamente `PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER`,
  `PGPASSWORD` en las variables del proyecto — no hace falta un contenedor
  Postgres propio como en el compose local.

## 2. Crear un servicio por módulo backend

Para cada uno de `registry`, `server`, `gateway`, `client`, `clientB`:
"New Service → Deploy from GitHub repo" → **Root Directory** = la carpeta del
módulo (ej. `client`). Railway detecta el `Dockerfile` automáticamente.

**Nombra los servicios exactamente así** (el nombre es también el hostname
interno `<nombre>.railway.internal` que usan las otras variables de este
checklist):

| Carpeta | Nombre del servicio Railway |
|---|---|
| `registry` | `registry` |
| `server` | `auth-server` |
| `gateway` | `gateway` |
| `client` | `ms-a` |
| `clientB` | `ms-b` |

## 3. Variables de entorno por servicio

**registry**: ninguna (no es cliente de Eureka).

**auth-server** (carpeta `server`):
```
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://registry.railway.internal:8761/eureka/
AUTH_ISSUER_URI=https://<dominio-publico-del-auth-server>.up.railway.app
APP_FRONTEND_ORIGIN=https://<dominio-publico-del-frontend>.up.railway.app
```
(genera primero el dominio público del auth-server — paso 5 — antes de fijar `AUTH_ISSUER_URI`)

**gateway**:
```
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://registry.railway.internal:8761/eureka/
CORS_ALLOWED_ORIGINS=https://<dominio-publico-del-frontend>.up.railway.app
```

**ms-a** (carpeta `client`) y **ms-b** (carpeta `clientB`):
```
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://registry.railway.internal:8761/eureka/
SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI=https://<dominio-publico-del-auth-server>.up.railway.app
SPRING_DATASOURCE_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
SPRING_DATASOURCE_USERNAME=${{Postgres.PGUSER}}
SPRING_DATASOURCE_PASSWORD=${{Postgres.PGPASSWORD}}
SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.postgresql.Driver
```
(la sintaxis `${{Postgres.PGHOST}}` es la referencia de Railway a variables de
otro servicio del mismo proyecto — ajusta el nombre `Postgres` al que tenga tu
plugin)

## 4. Servicio del frontend

"New Service" → Root Directory = `frontend` → Railway detecta el
`Dockerfile` (si en vez de eso intenta un build Nixpacks por el `package.json`,
fija manualmente el builder a Dockerfile en Settings → Build).

**Ajuste necesario en `frontend/nginx.conf` antes de desplegar a Railway:**
la línea `resolver 127.0.0.11 valid=10s;` apunta al DNS embebido de Docker
Compose, que no existe en Railway. Para Railway, quita esa línea (o
reemplázala por el resolver que documente Railway para redes privadas) y dale
a `proxy_pass` los hostnames `.railway.internal` reales:

```nginx
location /api/ {
    proxy_pass http://gateway.railway.internal:8080/api/;
    ...
}
location /auth/ {
    proxy_pass http://auth-server.railway.internal:9000/;
    ...
    proxy_redirect http://auth-server.railway.internal:9000/ http://$http_host/auth/;
}
```

Esto es un cambio manual porque los hostnames `.railway.internal` solo se
conocen una vez que los servicios existen en Railway (a diferencia de
docker-compose, donde los nombres de servicio son fijos desde el principio).

## 5. Dominios públicos

En **gateway**, **auth-server** y **frontend**: Settings → Networking →
Generate Domain. Sin dominio público, esos servicios solo son alcanzables
dentro de la red privada de Railway.

## 6. Orden de despliegue recomendado

Postgres → registry → auth-server → gateway → ms-a → ms-b → frontend (para
evitar ruido en los logs del primer arranque; el registro/reintento de Eureka
y JWKS se recuperan solos si el orden no es exacto).

## 7. Verificación

- `https://<dominio-gateway>/actuator/health` → 200
- Dashboard de Eureka no es público por defecto en `registry` (no le
  generamos dominio); para verlo, genera un dominio temporal en `registry` o
  revisa los logs de arranque de cada servicio buscando "registered with
  Eureka".
- Login OIDC completo en `https://<dominio-frontend>/` → confirma que no
  aparece ningún hostname `.railway.internal` en la barra de direcciones ni
  en las cabeceras `Location` (equivalente a la prueba que se hizo local con
  `curl -sD -` contra el proxy `/auth/`).
