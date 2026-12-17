-- DML: Datos iniciales de prueba

-- Categorías
INSERT INTO categoria (nombre, tarifa_diaria) VALUES
    ('Económico', 450.00),
    ('Sedán',     700.00),
    ('SUV',       1100.00)
ON CONFLICT (nombre) DO NOTHING;

-- Vehículos
INSERT INTO vehiculo (marca, modelo, anio, placas, color, estado, categoria_id) VALUES
    ('Nissan',     'March',   2023, 'ABC-101', 'Blanco', 'DISPONIBLE',     1),
    ('Chevrolet',  'Aveo',    2024, 'ABC-102', 'Gris',   'DISPONIBLE',     1),
    ('Toyota',     'Corolla', 2023, 'DEF-201', 'Plata',  'DISPONIBLE',     2),
    ('Honda',      'Civic',   2022, 'DEF-202', 'Azul',   'FALLA_MECANICA', 2),
    ('Mazda',      'CX-5',    2024, 'GHI-301', 'Rojo',   'DISPONIBLE',     3),
    ('Volkswagen', 'Tiguan',  2023, 'GHI-302', 'Negro',  'DISPONIBLE',     3)
ON CONFLICT (placas) DO NOTHING;

-- Clientes de prueba
INSERT INTO cliente (nombre_completo, direccion, fecha_nacimiento, telefono) VALUES
    ('María Fernanda López', 'Av. Insurgentes Sur 123, CDMX', '1992-05-14', '5512345678'),
    ('Carlos Ramírez Soto',  'Calle Reforma 456, CDMX',       '1988-11-22', '5598765432');

-- Empleado inicial (rol único: EMPLOYEE)
-- NOTA: password_hash es un valor temporal; en el backend lo reemplazaremos por el hash BCrypt real generado con Spring Security.
INSERT INTO empleado (nombre_completo, numero_empleado, fecha_nacimiento, telefono, password_hash, rol) VALUES
    ('Ana Gómez', 'EMP001', '1999-03-10', '5511223344', '$2a$10$REPLACE_WITH_REAL_BCRYPT_HASH', 'EMPLOYEE')
ON CONFLICT (numero_empleado) DO NOTHING;