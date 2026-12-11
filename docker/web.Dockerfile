FROM nginx:stable-alpine
COPY frontend/dist/ /usr/share/nginx/html/
COPY nginx/config/ /etc/nginx/
