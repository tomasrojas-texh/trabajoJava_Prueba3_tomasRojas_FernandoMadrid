-- Ejecutar como SYS/SYSTEM contra el PDB (en Docker gvenzl/oracle-free: FREEPDB1)
-- sqlplus sys/oracle@//localhost:1521/FREEPDB1 as sysdba @sql/script.sql

-- "Base de datos" en Oracle = esquema/usuario
CREATE USER taller IDENTIFIED BY taller123 QUOTA UNLIMITED ON USERS;
GRANT CREATE SESSION, CREATE TABLE TO taller;

-- Una sola tabla para todas las subclases (columna discriminadora TIPO)
CREATE TABLE taller.repuesto (
    id               NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tipo             VARCHAR2(10)  NOT NULL,
    es_original      NUMBER(1)     NOT NULL,
    descripcion      VARCHAR2(200) NOT NULL,
    anio_compatible  NUMBER(4)     NOT NULL,
    precio           NUMBER(12,2)  NOT NULL,

    -- columnas de Filtro
    es_reutilizable  NUMBER(1),
    tipo_filtro      VARCHAR2(20),

    -- columnas de Neumatico
    es_radial        NUMBER(1),
    rodado           VARCHAR2(10),
    CONSTRAINT ck_rep_tipo     CHECK (tipo IN ('FILTRO', 'NEUMATICO')),
    CONSTRAINT ck_rep_original CHECK (es_original IN (0, 1)),
    CONSTRAINT ck_rep_anio     CHECK (anio_compatible BETWEEN 1950 AND 2100),
    CONSTRAINT ck_rep_precio   CHECK (precio > 0),
    CONSTRAINT ck_rep_subtipo  CHECK (
        (tipo = 'FILTRO'
            AND es_reutilizable IN (0, 1)
            AND tipo_filtro IN ('Aceite', 'Aire', 'Combustible')
            AND es_radial IS NULL AND rodado IS NULL)
        OR
        (tipo = 'NEUMATICO'
            AND es_radial IN (0, 1)
            AND rodado IN ('Aro 14', 'Aro 15', 'Aro 16')
            AND es_reutilizable IS NULL AND tipo_filtro IS NULL)
    )
);

