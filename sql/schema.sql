-- Персональный каталог-трекер уходовой косметики.
-- Запуск от пользователя с правом создавать базу, обычно root:
--   mysql -u root -p --default-character-set=utf8mb4 < sql/schema.sql
-- Скрипт удаляет таблицы этого проекта и создаёт их заново.

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS skincare_tracker
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE skincare_tracker;

DROP TABLE IF EXISTS Routine_Product;
DROP TABLE IF EXISTS Product;
DROP TABLE IF EXISTS Routine;
DROP TABLE IF EXISTS Category;
DROP TABLE IF EXISTS Brand;

CREATE TABLE Brand (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_brand_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE Category (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_category_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE Product (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    ingredients TEXT NOT NULL,
    is_empty BOOLEAN NOT NULL DEFAULT FALSE,
    brand_id INT NOT NULL,
    category_id INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_product_brand FOREIGN KEY (brand_id) REFERENCES Brand (id),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES Category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE Routine (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    time_of_day VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_routine_time CHECK (time_of_day IN ('Утро', 'Вечер', 'Любое'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE Routine_Product (
    id INT NOT NULL AUTO_INCREMENT,
    routine_id INT NOT NULL,
    product_id INT NOT NULL,
    step_order INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_rp_routine FOREIGN KEY (routine_id) REFERENCES Routine (id) ON DELETE CASCADE,
    CONSTRAINT fk_rp_product FOREIGN KEY (product_id) REFERENCES Product (id),
    CONSTRAINT uq_routine_step UNIQUE (routine_id, step_order),
    CONSTRAINT uq_routine_product UNIQUE (routine_id, product_id),
    CONSTRAINT chk_step_order CHECK (step_order > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Необязательный локальный пользователь JDBC. Выполнить от root, если root по паролю вам не подходит.
-- CREATE USER IF NOT EXISTS 'skincare'@'localhost' IDENTIFIED BY 'Skincare_1';
-- GRANT ALL PRIVILEGES ON skincare_tracker.* TO 'skincare'@'localhost';
-- FLUSH PRIVILEGES;
