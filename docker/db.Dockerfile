FROM postgres:15-alpine
COPY docker/init-databases.sh /docker-entrypoint-initdb.d/10-menu.sh