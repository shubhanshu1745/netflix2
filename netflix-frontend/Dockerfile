# Stage 1: Build the Angular application
FROM node:18-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .

# Build with docker configuration (uses relative URLs for API)
# This allows nginx to proxy requests to the API gateway
ARG BUILD_CONFIG=docker
RUN npm run build -- --configuration=${BUILD_CONFIG}

# Stage 2: Serve the application with Nginx
FROM nginx:alpine
COPY --from=build /app/dist/netflix-frontend/browser /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
