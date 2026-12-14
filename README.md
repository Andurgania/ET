# Museo — Modalidades de visita

Examen Transversal DSY1102 · Caso 13 · Sección 006.

Aplicación de escritorio JavaFX que registra, lista, edita y elimina modalidades de visita de un museo
(**Escolar** y **Público General**) y estima cuántos guías necesita cada grupo. Los datos se guardan en MySQL.

## Integrantes

| Nombre | Usuario GitHub |
|---|---|
| _(completar)_ | _(completar)_ |

## Reglas de negocio

| Tipo | Regla | Ejemplo (20 visitantes) |
|---|---|---|
| Escolar | 1 guía por cada 15 visitantes o fracción | 20 / 15 = 1 y sobran 5 → **2 guías** |
| Público General | 1 guía por cada 25 visitantes o fracción | 20 / 25 = 0 y sobran 20 → **1 guía** |

Validaciones: código y nombre obligatorios (sin quedar solo espacios), código único sin distinguir mayúsculas,
visitantes entero positivo y tipo seleccionado.

## Requisitos

- JDK 21 (en IntelliJ: *File → Project Structure → Project SDK* y en *Settings → Build Tools → Maven → Runner*).
- Maven (incluido en IntelliJ).
- MySQL 8 en `localhost:3306`.

## Cómo ejecutar

1. **Crear la base de datos.** Abre `scripts/museo_mysql.sql` en MySQL Workbench y ejecuta el script completo.
   Crea la base `museo`, las tablas `tipo_visita` y `visita` y dos registros de ejemplo (A-01 y B-02).
2. **Configurar la conexión.** En `src/main/java/museo/entretenido/conexion/ConexionBD.java` cambia
   `URL`, `USUARIO` y `CLAVE` según tu instalación de MySQL. Es el único lugar con esos datos.
3. **Abrir el proyecto.** En IntelliJ abre la carpeta que contiene `pom.xml` como proyecto Maven y recarga Maven.
   Si usas el espejo académico NORA: *Settings → Build Tools → Maven → User settings file* → `.mvn/settings.xml`
   del proyecto (activar *Override*). Si no responde, quita ese override y usa Maven Central.
4. **Ejecutar.** Panel Maven → *Plugins → javafx → javafx:run*, o desde la terminal:

       mvn -s .mvn/settings.xml clean javafx:run

   (sin el espejo NORA: `mvn clean javafx:run`).

Errores frecuentes:

- `Access denied for user`: revisa `USUARIO` y `CLAVE` en `ConexionBD`.
- `Unknown database 'museo'`: no se ejecutó `scripts/museo_mysql.sql`.
- `Communications link failure`: el servicio de MySQL no está iniciado o el puerto no es 3306.

## Estructura

```
src/main/java/
├── module-info.java                      Módulo: JavaFX, FXML y java.sql
└── museo/entretenido/
    ├── App.java                          Inicia JavaFX y carga main-view.fxml
    ├── model/
    │   ├── EstimadorGuias.java           Interfaz de comportamiento (calcularGuias, obtenerResultado)
    │   ├── Visita.java                   Clase abstracta: id, codigo, nombre
    │   ├── Escolar.java                  Subclase: visitantes, 1 guía cada 15
    │   └── PublicoGeneral.java           Subclase: visitantes, 1 guía cada 25
    ├── conexion/ConexionBD.java          Conexión centralizada (URL, USUARIO, CLAVE)
    ├── dao/
    │   ├── VisitaDAO.java                Interfaz DAO (obtenerTodos, insertar, actualizar, eliminar)
    │   ├── VisitaDAOImpl.java            Implementación MySQL con PreparedStatement
    │   └── PersistenciaException.java    Excepción propia de almacenamiento
    ├── repository/VisitaRepository.java  Colección de dominio, búsqueda y código único; depende de VisitaDAO
    ├── validacion/Validacion.java        Conversión y validación de lo que se escribe en el formulario
    └── controller/MainController.java    Eventos de la ventana; usa solo el Repository
src/main/resources/museo/entretenido/view/
└── main-view.fxml                        Pantalla única (Scene Builder)
scripts/museo_mysql.sql                   Script de la base de datos
docs/MER.png                              Modelo entidad-relación (fuente: docs/MER.dot)
```

Recorrido de una operación: **Vista → Controlador → Repository → DAO → ConexionBD → MySQL**.

## Pruebas manuales

| Acción | Resultado esperado |
|---|---|
| Abrir la aplicación | A-01 (Escolar, 2 guías) y B-02 (Público General, 1 guía) |
| Elegir un tipo | Se muestran solo los campos de ese tipo |
| Registrar Escolar C-03 con 45 visitantes | Nueva fila con 3 guías |
| Guardar con visitantes `abc`, `0` o `-1` | Mensaje de error; no se registra |
| Guardar con código vacío o solo espacios | Mensaje de error; no se registra |
| Registrar con código `a-01` | Rechazado: el código ya existe |
| Seleccionar B-02, cambiar a 60 y guardar | Mismo código, 3 guías, sin filas nuevas |
| Eliminar → Cancelar | La fila permanece |
| Eliminar → OK | Solo se elimina la fila seleccionada |
| Eliminar sin selección | Mensaje pidiendo seleccionar una fila |
| Escribir en el buscador | La tabla se filtra al escribir, por código o nombre |
| Filtro de tipo | Muestra solo ese tipo (combinable con el texto) |
| Cerrar y volver a abrir | Los datos permanecen (están en MySQL) |
