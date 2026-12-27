-- Exécuté UNE SEULE FOIS, au premier démarrage du volume PostgreSQL.
-- Une base par service (aucune table partagée) : user_db et foret_db (avec PostGIS).
CREATE DATABASE user_db;
CREATE DATABASE foret_db;
\c foret_db
CREATE EXTENSION IF NOT EXISTS postgis;
