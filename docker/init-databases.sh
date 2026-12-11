#!/bin/sh
set -eu
for service in users catalog promotions publication; do
  case "$service" in
    users)      database=users_db;      password="$USERS_DB_PASSWORD" ;;
    catalog)    database=catalog_db;    password="$CATALOG_DB_PASSWORD" ;;
    promotions) database=promotion_db;  password="$PROMOTIONS_DB_PASSWORD" ;;
    publication) database=menu_db;      password="$PUBLICATION_DB_PASSWORD" ;;
  esac
  export MENU_INIT_PASSWORD="$password"
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres -v role="lipa_$service" -v db="$database" <<'SQL'
\getenv password MENU_INIT_PASSWORD
CREATE ROLE :"role" LOGIN PASSWORD :'password';
CREATE DATABASE :"db" OWNER :"role";
REVOKE CONNECT,TEMPORARY ON DATABASE :"db" FROM PUBLIC;
SQL
done
unset MENU_INIT_PASSWORD
