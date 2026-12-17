-- =====================================================================
-- BikeLab - gestión de empresa de taxis
-- Base de datos relacional para MySQL 8 / Laragon
-- =====================================================================

CREATE DATABASE IF NOT EXISTS bikelab CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE bikelab;

CREATE TABLE IF NOT EXISTS taxi (
    id_taxi             INT          NOT NULL AUTO_INCREMENT,
    patente             VARCHAR(15)  NOT NULL,
    modelo              VARCHAR(60)  NOT NULL,
    capacidad_pasajeros INT          NOT NULL,
    nombre_conductor    VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_taxi PRIMARY KEY (id_taxi),
    CONSTRAINT uq_taxi_patente UNIQUE (patente),
    CONSTRAINT ck_taxi_capacidad CHECK (capacidad_pasajeros > 0)
);

CREATE TABLE IF NOT EXISTS viaje (
    id_viaje            INT            NOT NULL AUTO_INCREMENT,
    id_taxi             INT            NOT NULL,
    origen              VARCHAR(120)   NOT NULL,
    destino             VARCHAR(120)   NOT NULL,
    fecha_servicio      DATE           NOT NULL,
    distancia_km        DECIMAL(8, 2)  NOT NULL,
    tarifa_por_km       DECIMAL(10, 2) NOT NULL,
    cantidad_pasajeros  INT            NOT NULL,
    CONSTRAINT pk_viaje PRIMARY KEY (id_viaje),
    CONSTRAINT fk_viaje_taxi FOREIGN KEY (id_taxi)
        REFERENCES taxi (id_taxi)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT ck_viaje_distancia CHECK (distancia_km > 0),
    CONSTRAINT ck_viaje_tarifa CHECK (tarifa_por_km > 0),
    CONSTRAINT ck_viaje_pasajeros CHECK (cantidad_pasajeros > 0)
);

INSERT IGNORE INTO taxi (patente, modelo, capacidad_pasajeros, nombre_conductor) VALUES
('ABCD12', 'Toyota Yaris', 4, 'Carlos Mendoza'),
('EFGH34', 'Hyundai Accent', 4, 'Andrea Paredes');
