-- Учебные данные, чтобы полка и утренняя схема сразу выглядели как макет.
-- Скрипт стирает текущие строки этих пяти таблиц.
--   mysql -u root -p --default-character-set=utf8mb4 < sql/demo-data.sql

SET NAMES utf8mb4;
USE skincare_tracker;

DELETE FROM Routine_Product;
DELETE FROM Product;
DELETE FROM Routine;
DELETE FROM Category;
DELETE FROM Brand;

INSERT INTO Brand (name) VALUES ('CeraVe'), ('The Ordinary'), ('Neutral');
INSERT INTO Category (name) VALUES ('Пенка'), ('Мист'), ('Сыворотка'), ('Крем'), ('Шампунь');

INSERT INTO Product (name, ingredients, is_empty, brand_id, category_id)
SELECT 'Мягкая пенка для умывания',
       'Aqua, Glycerin, Cocamidopropyl Betaine, Ceramide NP',
       FALSE, b.id, c.id
FROM Brand b, Category c
WHERE b.name = 'CeraVe' AND c.name = 'Пенка';

INSERT INTO Product (name, ingredients, is_empty, brand_id, category_id)
SELECT 'Увлажняющий мист',
       'Aqua, Ceramide NP, Ceramide AP, Ceramide EOP, Phytosphingosine',
       FALSE, b.id, c.id
FROM Brand b, Category c
WHERE b.name = 'CeraVe' AND c.name = 'Мист';

INSERT INTO Product (name, ingredients, is_empty, brand_id, category_id)
SELECT 'Сыворотка Niacinamide 10%',
       'Aqua, Niacinamide, Pentylene Glycol, Zinc PCA',
       FALSE, b.id, c.id
FROM Brand b, Category c
WHERE b.name = 'The Ordinary' AND c.name = 'Сыворотка';

INSERT INTO Product (name, ingredients, is_empty, brand_id, category_id)
SELECT 'Базовый крем',
       'Aqua, Glycerin, Cetearyl Alcohol, Ceramide NP, Hyaluronic Acid',
       FALSE, b.id, c.id
FROM Brand b, Category c
WHERE b.name = 'CeraVe' AND c.name = 'Крем';

INSERT INTO Product (name, ingredients, is_empty, brand_id, category_id)
SELECT 'Мягкая шампунь-база',
       'Aqua, Cocamidopropyl Betaine, Glycerin, Sodium Chloride',
       FALSE, b.id, c.id
FROM Brand b, Category c
WHERE b.name = 'Neutral' AND c.name = 'Шампунь';

INSERT INTO Routine (name, time_of_day) VALUES ('Утреннее увлажнение', 'Утро');

INSERT INTO Routine_Product (routine_id, product_id, step_order)
SELECT r.id, p.id, 1
FROM Routine r, Product p
WHERE r.name = 'Утреннее увлажнение' AND p.name = 'Мягкая пенка для умывания';

INSERT INTO Routine_Product (routine_id, product_id, step_order)
SELECT r.id, p.id, 2
FROM Routine r, Product p
WHERE r.name = 'Утреннее увлажнение' AND p.name = 'Увлажняющий мист';

INSERT INTO Routine_Product (routine_id, product_id, step_order)
SELECT r.id, p.id, 3
FROM Routine r, Product p
WHERE r.name = 'Утреннее увлажнение' AND p.name = 'Сыворотка Niacinamide 10%';

INSERT INTO Routine_Product (routine_id, product_id, step_order)
SELECT r.id, p.id, 4
FROM Routine r, Product p
WHERE r.name = 'Утреннее увлажнение' AND p.name = 'Базовый крем';
