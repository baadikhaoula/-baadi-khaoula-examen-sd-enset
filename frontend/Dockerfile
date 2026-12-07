FROM node:22-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
# L'API est appelée depuis le navigateur de l'utilisateur -> passerelle exposée sur localhost:9999
ARG VITE_API_URL=http://localhost:9999
ENV VITE_API_URL=$VITE_API_URL
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
