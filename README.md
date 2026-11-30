# Cliente MySQL en Consola (Java + JDBC)

Aplicación de consola desarrollada en **Java** que actúa como un cliente interactivo para servidores **MySQL** mediante **JDBC**, permitiendo gestionar tanto el servidor como bases de datos específicas desde una interfaz de comandos con colores ANSI.

## Cómo funciona

1. **Inicio y conexión al servidor (`ServerManager` y `ConnectionManager`):**
   - Al arrancar (`ServerManager.main`), solicita por consola los datos de conexión (`Server`, `Port`, `Username` y `Password`).
   - Establece la conexión con el SGBD MySQL y abre una primera shell interactiva de servidor (`(usuario) on servidor:puerto> `).
2. **Modo servidor (`ConnectionManager`):**
   - Permite listar las bases de datos existentes (`show databases`), consultar información del servidor y driver (`info`), importar scripts `.sql` (`import <ruta>`) o seleccionar una base de datos concreta (`use <nombre_bd>`).
3. **Modo base de datos (`DatabaseManager`):**
   - Al ejecutar `use <nombre_bd>`, abre una segunda shell (`(usuario) on servidor:puerto[bd]> `) enfocada en esa base de datos.
   - Permite listar tablas (`show tables`), inspeccionar su estructura (`describe <tabla>`), realizar inserciones guiadas leyendo metadatos de columnas y tipos (`insert <tabla>`) y ejecutar sentencias SQL directamente (`SELECT`, `UPDATE`, `DELETE`, `CREATE`, `ALTER`, `DROP`).

## Estructura del proyecto

```text
org.dam/
├── ServerManager.java       # Punto de entrada: pide credenciales e inicia la conexión
├── ConnectionManager.java   # Gestión de la conexión al servidor MySQL y shell de servidor
├── DatabaseManager.java     # Gestión de una BD concreta, inserciones guiadas y shell SQL
├── ConexionDB.java          # Clase alternativa de conexión mediante archivo conexion.properties
├── Utilidades.java          # Lectura de consola, ejecución de scripts SQL y formateo de ResultSet
└── Colores.java             # Constantes de códigos ANSI para dar color a la salida por consola