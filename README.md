# Biblioteca Escolar — Guía para ejecutar en otra PC (Windows)

Este proyecto académico utiliza **Spring Boot (Java 17)**, **Angular 21**, **MySQL 8** y **Maven Wrapper**. Funciona localmente; **no es una aplicación instalable de un solo archivo**. La primera configuración requiere conexión a Internet y permisos para instalar Java, Node y MySQL.

## 1. Primer uso: comprobar el equipo

1. Descomprime la carpeta completa `Biblioteca-Escolar-UPN` (no ejecutes el sistema dentro del ZIP o RAR).
2. Haz doble clic en **`01_COMPROBAR_EQUIPO.cmd`**.
3. Comprueba que estén instalados:
   - **JDK 17 o posterior**. Recomendado: https://adoptium.net/
   - **Node.js compatible con Angular 21**: 20.19+, 22.12+ o 24.x. https://nodejs.org/
   - **MySQL Server 8** en `localhost:3306` (y una herramienta para administrar MySQL). https://dev.mysql.com/downloads/mysql/
   - Un navegador (Edge/Chrome).
4. Instala lo que falte y ejecuta otra vez el verificador. MySQL debe estar iniciado.

No es imprescindible instalar Maven globalmente: el backend incluye `mvnw.cmd`. La primera ejecución puede descargar las dependencias Maven desde Internet.

## 2. Preparar MySQL (solo la primera vez)

**ATENCIÓN:** El respaldo `03-Base-de-Datos/db_biblioteca_escolar.sql` contiene `DROP TABLE IF EXISTS`. **No lo importes sobre una base de datos con información que quieras conservar**. Utiliza una instalación de prueba o haz una copia de seguridad.

1. Instala MySQL Server y configura su usuario administrador `root` durante el asistente de instalación.
2. Haz doble clic en **`03_IMPORTAR_BASE_DE_DATOS.cmd`**. Escribe `IMPORTAR` para confirmar y proporciona la contraseña de `root` cuando MySQL la solicite. Esto creará `db_biblioteca_escolar` e importará las siete tablas con datos de demostración.
3. Abre **MySQL Workbench**, conéctate como `root` y ejecuta estas sentencias, sustituyendo **`TU_CLAVE_LOCAL`** por una contraseña nueva elegida por quien instala:

```sql
CREATE USER IF NOT EXISTS 'biblioteca_app'@'localhost'
IDENTIFIED BY 'TU_CLAVE_LOCAL';

ALTER USER 'biblioteca_app'@'localhost'
IDENTIFIED BY 'TU_CLAVE_LOCAL';

GRANT ALL PRIVILEGES ON db_biblioteca_escolar.*
TO 'biblioteca_app'@'localhost';
```

Si la contraseña contiene una comilla simple (`'`), debes escaparla correctamente en SQL. Para una prueba local, elige una contraseña segura sin comillas.

**No escribas la contraseña real en `application.properties`, el README, GitHub o capturas.** El backend toma la contraseña desde la variable `DB_PASSWORD`.

Si `mysql.exe` no se encuentra, comprueba su ubicación en `C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe`, o importa el archivo `.sql` desde MySQL Workbench y después crea el usuario.

## 3. Iniciar la biblioteca (cada vez que quieras usarla)

1. Haz doble clic en **`02_INICIAR_BIBLIOTECA.cmd`**.
2. Introduce la contraseña de **`biblioteca_app`** que configuraste en MySQL.
3. Elige una contraseña **temporal para el usuario bibliotecario**. No tienes que usar ninguna contraseña de otra persona. Es una contraseña nueva para esta ejecución local.
4. El programa prepara automáticamente `node_modules` si aún no existen, abre una ventana para Spring Boot y otra para Angular, y abre **http://127.0.0.1:4200/** cuando el frontend responda.
5. En la pantalla Angular, introduce usuario **`bibliotecario`** y la contraseña temporal que acabas de elegir. El catálogo público se puede consultar sin iniciar sesión.

**Mantén abiertas las ventanas de Spring Boot y Angular mientras usas el sistema.** Para detenerlo, pulsa `Ctrl+C` en cada una.

Puertos utilizados: **MySQL 3306**, **Spring Boot 8081**, **Angular 4200**. El frontend redirige las peticiones `/api` al backend mediante `proxy.conf.json`.

## 4. Si no abre

- **[FALTA] Java / Node / npm**: instala el programa correspondiente, cierra las ventanas y vuelve a abrir el `.cmd`.
- **MySQL no está iniciado**: inicia el servicio de MySQL desde Windows Servicios o MySQL Workbench.
- **Access denied for user 'biblioteca_app'**: verifica que el usuario exista y que la contraseña ingresada al arrancar sea correcta.
- **Unknown database db_biblioteca_escolar**: importa el respaldo SQL.
- **Port 8081 / 4200 already in use**: cierra otros servidores o ventanas antiguas antes de iniciar.
- **Maven / npm no puede descargar dependencias**: comprueba Internet y vuelve a ejecutar.
- **Angular abre pero no carga datos**: comprueba los errores de la ventana Spring Boot y que el puerto 8081 esté activo.
- **401 en lectores, préstamos o sanciones**: en Angular usa `bibliotecario` y la contraseña temporal establecida en el arranque.

## 5. Qué contiene la entrega

- `01-Backend/`: API Java/Spring Boot y Maven Wrapper.
- `02-Frontend-Angular/`: interfaz Angular y archivo de proxy.
- `03-Base-de-Datos/`: respaldo SQL con siete tablas y registros de prueba.
- `04-Pruebas-Postman/`: solicitudes HTTP empleadas en las pruebas.
- `05-Evidencias/`: capturas de funcionamiento.
- `06-Documentacion/`: capítulos V y VI.

**Uso académico y local.** La autenticación HTTP Basic es temporal, la aplicación no usa HTTPS y no se recomienda publicarla directamente en Internet. Los datos del respaldo son ejemplos de demostración. No uses contraseñas de producción.
