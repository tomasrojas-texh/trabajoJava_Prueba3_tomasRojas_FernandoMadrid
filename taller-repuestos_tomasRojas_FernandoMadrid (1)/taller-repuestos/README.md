# Taller mecánico - Repuestos (JavaFX + Oracle)

## Base de datos (Docker)
    docker run -d --name oracle -p 1521:1521 -e ORACLE_PASSWORD=oracle gvenzl/oracle-free:slim
    sqlplus sys/oracle@//localhost:1521/FREEPDB1 as sysdba @sql/script.sql

La conexión está en `com.taller.db.ConexionDB` (usuario `taller`, clave `taller123`).
Si instalas Oracle a mano, cambia la URL (por ejemplo `//localhost:1521/XEPDB1`).

## Ejecutar
    mvn clean javafx:run
