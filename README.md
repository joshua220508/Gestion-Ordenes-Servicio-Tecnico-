# Gestión de órdenes de servicio técnico

JavaFX 21 + PostgreSQL (JDBC puro) + JasperReports 6.21.3. JDK 17 o 21.

## 1. Base de datos
```
psql -U postgres -c "CREATE DATABASE bdservicio_tecnico ENCODING = 'UTF8';"
psql -U postgres -d bdservicio_tecnico -f sql/bdservicio_tecnico.sql
```
En pgAdmin: crear la base, abrir Query Tool sobre ella y ejecutar el script.
El script borra y recrea el schema `servicios`.

## 2. Configuración
Copiar `src/main/resources/config.properties.example` como
`src/main/resources/config.properties` y poner su usuario y contraseña.

## 3. Ejecutar
- IntelliJ IDEA: *Open* sobre la carpeta (o `pom.xml`), cargar Maven y ejecutar `com.serviciotecnico.Launcher`.
- Terminal (requiere Maven): `mvn clean javafx:run`

La primera carga necesita internet para descargar las dependencias.

## Pruebas manuales
| Acción | Resultado esperado |
|---|---|
| Reporte general | PDF con 16 órdenes |
| Reporte por cliente sin seleccionar | Aviso |
| Reporte de Carlos Mendoza | PDF con 4 órdenes |
| Reporte de Valeria Torres | Mensaje "no tiene órdenes" |
| PostgreSQL detenido | Alerta de error |

## Reportes
Las plantillas están en `src/main/resources/reports/` y se pueden editar con
Jaspersoft Studio 6.20/6.21. Se compilan en tiempo de ejecución.
En Linux el PDF se abre con `xdg-open` directamente.
