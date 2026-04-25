# build angular
FROM node:20 AS build
WORKDIR /app
COPY . .
RUN npm ci
RUN npm run build

# servir con nginx
FROM nginx:alpine
COPY nginx/default.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontendangular/browser /usr/share/nginx/html
EXPOSE 80
