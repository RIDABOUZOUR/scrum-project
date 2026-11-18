# Build stage
FROM node:22-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build -- --configuration=production

# Serve stage using Nginx
FROM nginx:alpine
# Pick up Alpine security fixes released after the base image was built
RUN apk upgrade --no-cache
# Remove default nginx static assets
RUN rm -rf /usr/share/nginx/html/*
COPY --from=builder /app/dist/frontend/browser /usr/share/nginx/html
# We'll mount the nginx config via docker-compose
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
