
# ==========================================
# Stage 1: Build React application
# ==========================================
FROM node:20-alpine AS build

WORKDIR /app

# Copy dependency files
COPY package*.json ./

# Install dependencies
RUN npm ci

# Copy React source code
COPY . .

# API URL used by the React production build
ARG VITE_API_URL=http://localhost:8085/api/v1
ENV VITE_API_URL=${VITE_API_URL}

# Build production files
RUN npm run build


# ==========================================
# Stage 2: Serve React using Nginx
# ==========================================
FROM nginx:alpine

# Copy custom Nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy React production build
COPY --from=build /app/dist /usr/share/nginx/html

# Expose Nginx port
EXPOSE 80

# Start Nginx
CMD ["nginx", "-g", "daemon off;"]
