-- ============================================================================
-- MealPlan - Base de datos completa para MySQL 8 (XAMPP / phpMyAdmin)
-- ============================================================================
-- Crea la base de datos, todas las tablas y carga los datos iniciales:
--   * 8 categorías
--   * 29 ingredientes
--   * 1 usuario demo (correo: demo@mealplan.co  contraseña: demo1234)
--   * 5 recetas con ingredientes y pasos
--   * 1 plan semanal activo con 13 comidas asignadas
--
-- INSTRUCCIONES DE IMPORTACIÓN EN phpMyAdmin:
--   1. Inicie XAMPP y arranque los módulos Apache y MySQL.
--   2. Abra http://localhost/phpmyadmin
--   3. En la pestaña "Importar", seleccione este archivo y haga clic en
--      "Continuar". phpMyAdmin se encarga de crear la base de datos,
--      las tablas y cargar los datos.
--   4. Compruebe en la barra lateral izquierda que aparece la base de
--      datos "mealplan" con sus 8 tablas.
-- ============================================================================

-- Drop y creación de la base de datos
DROP DATABASE IF EXISTS mealplan;
CREATE DATABASE mealplan
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE mealplan;

-- Desactivar verificación de FK durante la creación
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================================
-- TABLA: usuario
-- ============================================================================
CREATE TABLE usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    fecha_registro DATETIME(6) NOT NULL,
    CONSTRAINT uk_usuario_email UNIQUE (email)
) ENGINE = InnoDB;

-- ============================================================================
-- TABLA: categoria
-- ============================================================================
CREATE TABLE categoria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL,
    CONSTRAINT uk_categoria_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

-- ============================================================================
-- TABLA: ingrediente
-- ============================================================================
CREATE TABLE ingrediente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    unidad_base VARCHAR(20) NOT NULL,
    precio_referencia DECIMAL(10, 2),
    categoria_id BIGINT NOT NULL,
    CONSTRAINT fk_ingrediente_categoria
        FOREIGN KEY (categoria_id) REFERENCES categoria(id)
) ENGINE = InnoDB;

-- ============================================================================
-- TABLA: receta
-- ============================================================================
CREATE TABLE receta (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT,
    tipo_comida VARCHAR(20) NOT NULL,
    tiempo_preparacion INT,
    porciones INT,
    disponible TINYINT(1) NOT NULL DEFAULT 1,
    favorita TINYINT(1) NOT NULL DEFAULT 0,
    usuario_id BIGINT NOT NULL,
    CONSTRAINT fk_receta_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ============================================================================
-- TABLA: receta_ingrediente (relación N:M Receta-Ingrediente)
-- ============================================================================
CREATE TABLE receta_ingrediente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    receta_id BIGINT NOT NULL,
    ingrediente_id BIGINT NOT NULL,
    cantidad DECIMAL(10, 2) NOT NULL,
    unidad VARCHAR(20) NOT NULL,
    CONSTRAINT fk_ri_receta
        FOREIGN KEY (receta_id) REFERENCES receta(id) ON DELETE CASCADE,
    CONSTRAINT fk_ri_ingrediente
        FOREIGN KEY (ingrediente_id) REFERENCES ingrediente(id)
) ENGINE = InnoDB;

-- ============================================================================
-- TABLA: paso_receta
-- ============================================================================
CREATE TABLE paso_receta (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    receta_id BIGINT NOT NULL,
    orden INT NOT NULL,
    descripcion TEXT NOT NULL,
    CONSTRAINT fk_paso_receta
        FOREIGN KEY (receta_id) REFERENCES receta(id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ============================================================================
-- TABLA: plan_semanal
-- ============================================================================
CREATE TABLE plan_semanal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_plan_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ============================================================================
-- TABLA: comida_programada
-- ============================================================================
CREATE TABLE comida_programada (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_id BIGINT NOT NULL,
    receta_id BIGINT NOT NULL,
    dia_semana VARCHAR(15) NOT NULL,
    tipo_comida VARCHAR(20) NOT NULL,
    hora TIME(6),
    notas TEXT,
    CONSTRAINT fk_comida_plan
        FOREIGN KEY (plan_id) REFERENCES plan_semanal(id) ON DELETE CASCADE,
    CONSTRAINT fk_comida_receta
        FOREIGN KEY (receta_id) REFERENCES receta(id),
    CONSTRAINT uk_slot UNIQUE (plan_id, dia_semana, tipo_comida)
) ENGINE = InnoDB;

-- Índices auxiliares para rendimiento
CREATE INDEX idx_receta_usuario ON receta(usuario_id);
CREATE INDEX idx_plan_usuario ON plan_semanal(usuario_id);
CREATE INDEX idx_comida_plan ON comida_programada(plan_id);
CREATE INDEX idx_ingrediente_categoria ON ingrediente(categoria_id);

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- DATOS: categorías
-- ============================================================================
INSERT INTO categoria (id, nombre) VALUES
    (1, 'Proteínas'),
    (2, 'Vegetales'),
    (3, 'Frutas'),
    (4, 'Lácteos'),
    (5, 'Granos'),
    (6, 'Despensa'),
    (7, 'Bebidas'),
    (8, 'Condimentos');

-- ============================================================================
-- DATOS: ingredientes
-- precio_referencia se expresa por la unidad base del ingrediente (en COP)
-- ============================================================================
INSERT INTO ingrediente (id, nombre, unidad_base, precio_referencia, categoria_id) VALUES
    (1,  'Pollo',           'g',       12.00,   1),
    (2,  'Carne molida',    'g',       22.00,   1),
    (3,  'Huevo',           'unidad',  600.00,  1),
    (4,  'Atún en lata',    'lata',    5000.00, 1),
    (5,  'Tomate',          'unidad',  500.00,  2),
    (6,  'Cebolla',         'unidad',  600.00,  2),
    (7,  'Lechuga',         'unidad',  2500.00, 2),
    (8,  'Zanahoria',       'unidad',  400.00,  2),
    (9,  'Papa',            'g',       3.00,    2),
    (10, 'Pimentón',        'unidad',  1200.00, 2),
    (11, 'Manzana',         'unidad',  1200.00, 3),
    (12, 'Banano',          'unidad',  500.00,  3),
    (13, 'Limón',           'unidad',  300.00,  3),
    (14, 'Leche',           'ml',      4.00,    4),
    (15, 'Queso',           'g',       30.00,   4),
    (16, 'Yogurt',          'ml',      8.00,    4),
    (17, 'Arroz',           'g',       4.00,    5),
    (18, 'Pasta',           'g',       6.00,    5),
    (19, 'Pan',             'unidad',  500.00,  5),
    (20, 'Avena',           'g',       7.00,    5),
    (21, 'Frijoles',        'g',       9.00,    5),
    (22, 'Aceite',          'ml',      12.00,   6),
    (23, 'Salsa de tomate', 'ml',      10.00,   6),
    (24, 'Mayonesa',        'ml',      14.00,   6),
    (25, 'Café',            'g',       40.00,   7),
    (26, 'Jugo de naranja', 'ml',      6.00,    7),
    (27, 'Sal',             'g',       2.00,    8),
    (28, 'Pimienta',        'g',       80.00,   8),
    (29, 'Ajo',             'unidad',  300.00,  8);

-- ============================================================================
-- DATOS: usuario demo
-- Credenciales:  email = demo@mealplan.co   password = demo1234
-- Hash BCrypt válido para "demo1234"
-- ============================================================================
INSERT INTO usuario (id, nombre, email, password_hash, fecha_registro) VALUES
    (1, 'Usuario Demo', 'demo@mealplan.co',
     '$2b$10$x4dp7fZ4FlQq9YktOlBjtuS4yZYpBbpwiBlW3tWAmRTshdBRNE.GW',
     '2026-04-20 08:00:00.000000');

-- ============================================================================
-- DATOS: recetas
-- ============================================================================
INSERT INTO receta (id, nombre, descripcion, tipo_comida, tiempo_preparacion, porciones, disponible, favorita, usuario_id) VALUES
    (1, 'Arroz con pollo',              'Plato tradicional colombiano fácil y rendidor.', 'ALMUERZO', 45, 4, 1, 1, 1),
    (2, 'Huevos revueltos con tostada', 'Desayuno rápido y nutritivo.',                   'DESAYUNO', 10, 1, 1, 0, 1),
    (3, 'Pasta con salsa de tomate',    'Cena fácil al estilo italiano.',                 'CENA',     20, 2, 1, 0, 1),
    (4, 'Ensalada de atún',             'Almuerzo ligero y rápido.',                      'ALMUERZO', 15, 2, 1, 0, 1),
    (5, 'Avena con frutas',             'Desayuno saludable lleno de fibra.',             'DESAYUNO',  8, 1, 1, 0, 1);

-- ============================================================================
-- DATOS: ingredientes de cada receta
-- ============================================================================

-- Receta 1: Arroz con pollo
INSERT INTO receta_ingrediente (receta_id, ingrediente_id, cantidad, unidad) VALUES
    (1,  1, 500.00, 'g'),       -- Pollo
    (1, 17, 400.00, 'g'),       -- Arroz
    (1,  6,   1.00, 'unidad'),  -- Cebolla
    (1, 10,   1.00, 'unidad'),  -- Pimentón
    (1,  8,   1.00, 'unidad'),  -- Zanahoria
    (1, 22,  30.00, 'ml'),      -- Aceite
    (1, 27,   5.00, 'g'),       -- Sal
    (1, 29,   2.00, 'unidad');  -- Ajo

-- Receta 2: Huevos revueltos con tostada
INSERT INTO receta_ingrediente (receta_id, ingrediente_id, cantidad, unidad) VALUES
    (2,  3,   2.00, 'unidad'),  -- Huevo
    (2, 19,   2.00, 'unidad'),  -- Pan
    (2, 22,  10.00, 'ml'),      -- Aceite
    (2, 27,   2.00, 'g'),       -- Sal
    (2, 25,  15.00, 'g'),       -- Café
    (2, 14, 150.00, 'ml');      -- Leche

-- Receta 3: Pasta con salsa de tomate
INSERT INTO receta_ingrediente (receta_id, ingrediente_id, cantidad, unidad) VALUES
    (3, 18, 250.00, 'g'),       -- Pasta
    (3, 23, 300.00, 'ml'),      -- Salsa de tomate
    (3,  2, 200.00, 'g'),       -- Carne molida
    (3,  6,   1.00, 'unidad'),  -- Cebolla
    (3, 29,   2.00, 'unidad'),  -- Ajo
    (3, 15,  50.00, 'g'),       -- Queso
    (3, 27,   5.00, 'g');       -- Sal

-- Receta 4: Ensalada de atún
INSERT INTO receta_ingrediente (receta_id, ingrediente_id, cantidad, unidad) VALUES
    (4,  4,   2.00, 'lata'),    -- Atún
    (4,  7,   1.00, 'unidad'),  -- Lechuga
    (4,  5,   2.00, 'unidad'),  -- Tomate
    (4,  6,   1.00, 'unidad'),  -- Cebolla
    (4, 24,  50.00, 'ml'),      -- Mayonesa
    (4, 13,   1.00, 'unidad');  -- Limón

-- Receta 5: Avena con frutas
INSERT INTO receta_ingrediente (receta_id, ingrediente_id, cantidad, unidad) VALUES
    (5, 20,  60.00, 'g'),       -- Avena
    (5, 14, 250.00, 'ml'),      -- Leche
    (5, 12,   1.00, 'unidad'),  -- Banano
    (5, 11,   1.00, 'unidad');  -- Manzana

-- ============================================================================
-- DATOS: pasos de cada receta
-- ============================================================================

-- Receta 1: Arroz con pollo
INSERT INTO paso_receta (receta_id, orden, descripcion) VALUES
    (1, 1, 'Cocinar el pollo en agua con sal hasta que esté tierno.'),
    (1, 2, 'Sofreír cebolla, pimentón y ajo picados en aceite.'),
    (1, 3, 'Agregar el arroz al sofrito y revolver para que tome sabor.'),
    (1, 4, 'Añadir el caldo del pollo y la zanahoria rallada.'),
    (1, 5, 'Cuando el arroz esté listo, mezclar con el pollo desmenuzado.');

-- Receta 2: Huevos revueltos con tostada
INSERT INTO paso_receta (receta_id, orden, descripcion) VALUES
    (2, 1, 'Tostar el pan.'),
    (2, 2, 'Batir los huevos con sal.'),
    (2, 3, 'Cocinar los huevos en sartén caliente con aceite.'),
    (2, 4, 'Servir con el pan tostado y un café con leche.');

-- Receta 3: Pasta con salsa de tomate
INSERT INTO paso_receta (receta_id, orden, descripcion) VALUES
    (3, 1, 'Cocinar la pasta en agua con sal según las instrucciones.'),
    (3, 2, 'Sofreír la cebolla y el ajo picados.'),
    (3, 3, 'Agregar la carne molida y cocinar.'),
    (3, 4, 'Añadir la salsa de tomate y dejar hervir 5 minutos.'),
    (3, 5, 'Servir la pasta con la salsa y queso rallado encima.');

-- Receta 4: Ensalada de atún
INSERT INTO paso_receta (receta_id, orden, descripcion) VALUES
    (4, 1, 'Lavar y picar la lechuga, tomate y cebolla.'),
    (4, 2, 'Mezclar el atún escurrido con la mayonesa y el jugo de limón.'),
    (4, 3, 'Combinar todo en un bowl y servir.');

-- Receta 5: Avena con frutas
INSERT INTO paso_receta (receta_id, orden, descripcion) VALUES
    (5, 1, 'Cocinar la avena con leche durante 5 minutos.'),
    (5, 2, 'Picar las frutas en cubos.'),
    (5, 3, 'Servir la avena caliente con las frutas encima.');

-- ============================================================================
-- DATOS: plan semanal activo (semana del 20 al 26 de abril de 2026)
-- ============================================================================
INSERT INTO plan_semanal (id, usuario_id, fecha_inicio, fecha_fin, activo) VALUES
    (1, 1, '2026-04-20', '2026-04-26', 1);

-- ============================================================================
-- DATOS: comidas programadas en el plan
-- ============================================================================
INSERT INTO comida_programada (plan_id, receta_id, dia_semana, tipo_comida, hora, notas) VALUES
    -- Lunes
    (1, 2, 'LUNES',     'DESAYUNO', '07:30:00', NULL),
    (1, 1, 'LUNES',     'ALMUERZO', '13:00:00', NULL),
    (1, 3, 'LUNES',     'CENA',     '19:30:00', NULL),
    -- Martes
    (1, 5, 'MARTES',    'DESAYUNO', '07:30:00', NULL),
    (1, 4, 'MARTES',    'ALMUERZO', '13:00:00', NULL),
    (1, 3, 'MARTES',    'CENA',     '19:30:00', NULL),
    -- Miércoles
    (1, 2, 'MIERCOLES', 'DESAYUNO', '07:30:00', NULL),
    (1, 1, 'MIERCOLES', 'ALMUERZO', '13:00:00', NULL),
    -- Jueves
    (1, 5, 'JUEVES',    'DESAYUNO', '07:30:00', NULL),
    (1, 4, 'JUEVES',    'ALMUERZO', '13:00:00', NULL),
    -- Viernes
    (1, 2, 'VIERNES',   'DESAYUNO', '07:30:00', NULL),
    (1, 1, 'VIERNES',   'ALMUERZO', '13:00:00', NULL),
    (1, 3, 'VIERNES',   'CENA',     '19:30:00', NULL);

-- ============================================================================
-- VERIFICACIÓN
-- ============================================================================
SELECT '✓ Datos cargados correctamente' AS status,
       (SELECT COUNT(*) FROM categoria)          AS categorias,
       (SELECT COUNT(*) FROM ingrediente)        AS ingredientes,
       (SELECT COUNT(*) FROM usuario)            AS usuarios,
       (SELECT COUNT(*) FROM receta)             AS recetas,
       (SELECT COUNT(*) FROM receta_ingrediente) AS receta_ingredientes,
       (SELECT COUNT(*) FROM paso_receta)        AS pasos,
       (SELECT COUNT(*) FROM plan_semanal)       AS planes,
       (SELECT COUNT(*) FROM comida_programada)  AS comidas;
