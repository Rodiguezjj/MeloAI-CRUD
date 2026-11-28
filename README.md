# MeloAI - Módulo de proyectos (CRUD con JDBC)

Programa de consola en Java que guarda, consulta, modifica y elimina los proyectos musicales
de MeloAI en una base de datos MySQL.

## Requisitos

- JDK 17 o superior
- MySQL o MariaDB (por ejemplo, con XAMPP)
- NetBeans, o cualquier IDE que abra proyectos Maven

## Cómo ejecutarlo

1. Inicie MySQL desde XAMPP y ejecute el script `sql/meloai.sql` (en phpMyAdmin, pestaña Importar).
2. Revise `src/main/resources/bd.properties`. Por defecto usa el usuario `root` sin contraseña, como XAMPP.
   Si su base de datos tiene otra clave, escríbala ahí o defina la variable de entorno `MELOAI_BD_CLAVE`.
   No suba contraseñas reales a GitHub.
3. Abra el proyecto en NetBeans (Archivo > Abrir proyecto) y ejecute la clase `Principal`.
   También se puede ejecutar por consola con `mvn compile exec:java`.

## Menú del programa

| Opción | Acción |
|--------|--------|
| 1 | Insertar un proyecto |
| 2 | Listar todos los proyectos |
| 3 | Consultar un proyecto por su id |
| 4 | Buscar proyectos por nombre |
| 5 | Actualizar un proyecto (un dato vacío conserva el valor actual) |
| 6 | Eliminar un proyecto (pide confirmación) |
| 0 | Salir |

## Estructura

```
sql/meloai.sql                       Script de la base de datos
src/main/resources/bd.properties     Datos de la conexión
src/main/java/com/meloai/
    conexion/ConexionBD.java         Conexión JDBC
    dao/ProyectoDAO.java             Insertar, consultar, actualizar y eliminar
    modelo/Proyecto.java             Clase del modelo
    util/Validador.java              Validación de los datos
    principal/Principal.java         Menú de consola
```

## Subir el proyecto a GitHub

```
git init
git add .
git commit -m "feat: modulo de proyectos con CRUD en JDBC"
git branch -M main
git remote add origin https://github.com/TU_USUARIO/MeloAI-CRUD.git
git push -u origin main
```

Después copie el enlace del repositorio en el archivo `ENLACE_REPOSITORIO.txt`.
