# Guía de estudio: CRUD con Java + JDBC + Oracle (U3 y U4)

Basada en la guía "Alpha - Comandos" y en el proyecto `TP_U2_A6/Unidad1-G1-master`.

---

## Índice

1. [Mapa del proyecto (arquitectura por capas)](#1-mapa-del-proyecto)
2. [Explicación de cada sección de la guía](#2-la-guía-sección-por-sección)
3. [El CRUD del proyecto, operación por operación](#3-el-crud-del-proyecto)
4. [Lo que falta: UPDATE y DELETE contra la BD (código listo)](#4-completar-update-y-delete)
5. [Cómo armar un proyecto igual desde cero](#5-armar-un-proyecto-desde-cero)
6. [Errores que tiene el proyecto (buenos para practicar)](#6-errores-del-proyecto)
7. [Preguntas tipo examen](#7-preguntas-tipo-examen)

---

## 1. Mapa del proyecto

```
src/main/java/
├── app/          Main.java              → arranca la app (FlatLaf + VentanaHome)
├── model/        Alumno, AlumnoResumen, ItemCatalogo, Domicilio   → solo datos (POJOs)
├── database/     Conexion.java          → abre la conexión a Oracle
│                 AlumnoDAO.java         → SQL de alumnos (CRUD)
│                 CatalogoDAO.java       → SQL de catálogos (carreras, materias)
├── controller/   AlumnoController, CatalogoController → intermediario vista ↔ DAO
├── exception/    AppException           → excepción propia de la app
│                 MensajesError          → traduce errores ORA-xxxxx a español
└── views/        VentanaHome, VentanaAlta, VentanaConsulta, VentanaEdicion, VentanaBaja
src/main/resources/
└── logback.xml   → configuración del log (consola + archivo logs/crud-alumnos.log)
```

### El flujo de una operación (memorízalo, es la idea central)

```
 [Vista]  --objeto Alumno-->  [Controller]  ----->  [DAO]  --SQL-->  [Oracle]
   ▲                                                  │
   │                                    SQLException  │
   └──── AppException (mensaje en español) ◄──────────┘
         (MensajesError.traducir(e))
```

| Capa | Qué hace | Qué NO hace |
|------|----------|-------------|
| **Vista** (`views`) | Lee los campos, valida, arma el objeto, muestra mensajes | No escribe SQL |
| **Controller** | Recibe el objeto y llama al DAO (puede agregar lógica, p. ej. el "Seleccione una carrera") | No toca componentes Swing |
| **DAO** (`database`) | Escribe el SQL, usa `PreparedStatement`, convierte `ResultSet` → objetos | No muestra `JOptionPane` |
| **Model** | Guarda datos (atributos + getters) | No tiene lógica |
| **Exception** | Convierte el error técnico de Oracle en un mensaje para el usuario | — |

### Tablas que usa el proyecto (deducidas del SQL del código)

```
CAT_CARRERAS        (ID_CARRERA PK, NOMBRE_CARRERA, ESTATUS 'S'/'N')
CAT_MATERIAS        (ID_MATERIA PK, NOMBRE, ESTATUS 'S'/'N')
ESTUDIANTES         (NO_CONTROL PK, NOMBRE, CORREO UNIQUE, ID_CARRERA FK, promedio, fecha nac., calle)
ESTUDIANTE_MATERIA  (NO_CONTROL FK, ID_MATERIA FK)      ← relación muchos a muchos
```

> Los nombres exactos de las columnas de promedio, fecha y calle no aparecen en el código
> (los maneja el procedimiento `SP_INSERTAR_ALUMNO`). En esta guía uso `PROMEDIO`,
> `FECHA_NACIMIENTO` y `CALLE`; ajústalos a tu script de BD.

---

## 2. La guía sección por sección

### 2.1 Conversiones (String → número)

```java
int    edad     = Integer.parseInt("20");
double promedio = Double.parseDouble("9.5");
long   grande   = Long.parseLong("123456789012");
```

- Todo lo que viene de un `JTextField` es **String** (`getText()`), por eso hay que convertir.
- Si el texto no es número (`"abc"`, `""`) lanza **`NumberFormatException`**.
- En el proyecto lo hace la librería `ValidadorAlumno`:

```java
public static double promedioValido(String promedio) {
    double prom;
    try {
        prom = Double.parseDouble(promedio.trim());
    } catch (NumberFormatException e) {
        return -1;              // no es número
    }
    if (prom > 10.0 || prom < 0.0) return -2;   // fuera de rango
    return prom;
}
```

Al revés (número → String) se usa `String.valueOf(numero)`, como en
`jTxt_Promedio.setText(String.valueOf(alumno.getProemdio()))`.

---

### 2.2 Logback (bitácora / logs)

**¿Para qué?** Para registrar lo que pasa en la app (inicios, altas, errores) en consola y
en un archivo, en lugar de usar `System.out.println`.

**Paso 1 – dependencia en `pom.xml`:**
```xml
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId>
    <version>1.5.20</version>
</dependency>
```

**Paso 2 – en cada clase que quiera loguear:**
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VentanaAlta extends javax.swing.JFrame {
    private static final Logger log = LoggerFactory.getLogger(VentanaAlta.class);
```
- `slf4j` es la *interfaz* (lo que importas); `logback` es la *implementación*.
- `static final` → un solo logger por clase, no cambia.
- `VentanaAlta.class` → en el log aparece de qué clase vino el mensaje.

**Niveles (de menor a mayor gravedad):**

| Método | Cuándo usarlo | Ejemplo |
|--------|---------------|---------|
| `log.debug()` | Detalles para el programador | valores de variables |
| `log.info()` | Eventos normales | "Iniciando aplicación", "Alumno guardado" |
| `log.warn()` | Algo raro pero no grave | "Alta rechazada: correo duplicado" |
| `log.error()` | Fallo real | "Error al cargar catálogos" |

En `logback.xml` está `<root level="INFO">`: se imprimen INFO, WARN y ERROR; **DEBUG no**.

**Marcadores `{}`:** cada `{}` se reemplaza por el siguiente argumento, en orden.
```java
log.info("Un valor: {}", noControl);
log.info("Dos valores: {} y {}", noControl, carrera);
log.error("Error inesperado con el promedio de {}", noControl, e);
```
- Si el **último** argumento es una excepción (`e`), logback imprime el *stack trace* completo.
- Si pones `{}` pero no pasas el argumento, se imprime literal `{}` (le pasa al proyecto, ver sección 6).

**`logback.xml`** (en `src/main/resources`):
- `appender CONSOLA` → imprime en la consola.
- `appender ARCHIVO` → escribe en `logs/crud-alumnos.log`.
- `pattern` → formato: fecha, hilo `[%thread]`, nivel `%-5level`, clase `%logger{20}`, mensaje `%msg`.

---

### 2.3 try-with-resources

```java
try (Connection con = Conexion.obtenerConexion();
     PreparedStatement ps = con.prepareStatement(sql)) {
    // usar con y ps
} catch (SQLException e) {
    // manejar error
}
```

- Lo que declares dentro de `try ( ... )` se **cierra automáticamente** al terminar el bloque,
  haya o no error. Funciona con cualquier clase que implemente `AutoCloseable`
  (`Connection`, `PreparedStatement`, `ResultSet`, archivos...).
- Se cierran en **orden inverso** a como se abrieron (primero `ps`, luego `con`).
- Ventaja: no se quedan conexiones abiertas en Oracle (antes había que poner
  `finally { con.close(); }` a mano).

---

### 2.4 SQL DML básico

```sql
INSERT INTO ESTUDIANTES (NO_CONTROL, NOMBRE, CORREO) VALUES ('2101', 'Ana', 'ana@mail.com');   -- C
SELECT NO_CONTROL, NOMBRE FROM ESTUDIANTES WHERE ID_CARRERA = 3;                                -- R
UPDATE ESTUDIANTES SET NOMBRE = 'Ana María', CORREO = 'am@mail.com' WHERE NO_CONTROL = '2101';  -- U
DELETE FROM ESTUDIANTES WHERE NO_CONTROL = '2101';                                              -- D
```

**Regla de oro:** `UPDATE` y `DELETE` **siempre con `WHERE`**; sin él afectan a *toda* la tabla.

En Java los valores se cambian por `?`:
```java
String sql = "UPDATE ESTUDIANTES SET NOMBRE = ?, CORREO = ? WHERE NO_CONTROL = ?";
//                                            1           2                   3
```
¿Por qué `?` y no concatenar? Porque concatenar (`"... WHERE NO_CONTROL = '" + txt + "'"`)
permite **inyección SQL** y falla con comillas. `PreparedStatement` escapa los valores.

---

### 2.5 executeQuery vs executeUpdate

| Método | Para | Regresa |
|--------|------|---------|
| `executeQuery()` | `SELECT` | `ResultSet` (las filas) |
| `executeUpdate()` | `INSERT`, `UPDATE`, `DELETE` | `int` = filas afectadas |
| `execute()` | procedimientos almacenados (`CallableStatement`) | `boolean` |

```java
int filas = ps.executeUpdate();
if (filas == 0) { /* no existía ese NO_CONTROL */ }
```
Ese `int` es como sabes si el UPDATE/DELETE realmente encontró el registro.

---

### 2.6 Plantilla SELECT

**A) Sin `?`** — el `ResultSet` puede ir en el mismo `try` porque no hay que asignar nada antes de ejecutar:
```java
// CatalogoDAO.obtenerCarreras()
String sql = "SELECT ID_CARRERA, NOMBRE_CARRERA FROM CAT_CARRERAS "
           + "WHERE ESTATUS = 'S' ORDER BY NOMBRE_CARRERA";

try (Connection con = Conexion.obtenerConexion();
     PreparedStatement ps = con.prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {

    while (rs.next()) {                                   // avanza fila por fila
        carreras.add(new ItemCatalogo(rs.getInt("ID_CARRERA"),
                                      rs.getString("NOMBRE_CARRERA")));
    }
} catch (SQLException e) {
    throw new AppException(MensajesError.traducir(e), e);
}
```

**B) Con `?`** — el `ResultSet` va en un **try anidado** porque *primero* hay que hacer
`ps.setXxx(...)` y *después* `executeQuery()`:
```java
// AlumnoDAO.consultarPorCarrera(int idCarrera)
String sql = "SELECT NO_CONTROL, NOMBRE, CORREO, NOMBRE_CARRERA "
           + "FROM ESTUDIANTES JOIN CAT_CARRERAS USING (ID_CARRERA) "
           + "WHERE ID_CARRERA = ? ORDER BY NO_CONTROL";

try (Connection con = Conexion.obtenerConexion();
     PreparedStatement ps = con.prepareStatement(sql)) {

    ps.setInt(1, idCarrera);                 // 1) asignar parámetros

    try (ResultSet rs = ps.executeQuery()) { // 2) ejecutar
        while (rs.next()) {                  // 3) recorrer
            lista.add(new AlumnoResumen(rs.getString("NO_CONTROL"),
                                        rs.getString("NOMBRE"),
                                        rs.getString("CORREO"),
                                        rs.getString("NOMBRE_CARRERA")));
        }
    }
} catch (SQLException e) {
    throw new AppException(MensajesError.traducir(e), e);
}
```

- `rs.next()` mueve el cursor a la siguiente fila y regresa `false` cuando ya no hay.
- **`while`** si esperas varias filas; **`if (rs.next())`** si esperas una sola (buscar por PK).
- El nombre en `rs.getXxx("COL")` es el de la columna del `SELECT` (o su alias).

---

### 2.7 Plantilla INSERT / UPDATE / DELETE

```java
String sql = "UPDATE ESTUDIANTES SET NOMBRE = ?, PROMEDIO = ? WHERE NO_CONTROL = ?";

try (Connection con = Conexion.obtenerConexion();
     PreparedStatement ps = con.prepareStatement(sql)) {

    ps.setString(1, alumno.getNombre());
    ps.setDouble(2, alumno.getProemdio());
    ps.setString(3, alumno.getNoControl());

    int filas = ps.executeUpdate();
    return filas > 0;

} catch (SQLException e) {
    throw new AppException(MensajesError.traducir(e), e);
}
```

Aquí no hay `ResultSet`: no se leen filas, solo se cuenta cuántas cambiaron.

---

### 2.8 setXxx y getXxx

| Oracle | `ps.setXxx(n, valor)` | `rs.getXxx("COL")` | Java |
|--------|----------------------|--------------------|------|
| VARCHAR2 | `setString` | `getString` | `String` |
| NUMBER entero | `setInt` | `getInt` | `int` |
| NUMBER decimal | `setDouble` | `getDouble` | `double` |
| DATE | `setDate(n, new java.sql.Date(fecha.getTime()))` | `getDate` | `java.util.Date` |

- Los `?` se numeran **desde 1** (no desde 0), en el orden en que aparecen en el texto del SQL.
- **Fechas:** el `JDateChooser` da un `java.util.Date`, pero JDBC pide `java.sql.Date`.
  `getTime()` da los milisegundos y con eso se construye el `java.sql.Date`.
  Al leer, `rs.getDate()` regresa `java.sql.Date`, que *hereda* de `java.util.Date`, así que se
  puede asignar directo.

---

### 2.9 Transacción manual (commit / rollback)

**Problema:** dar de alta / editar / borrar un alumno toca **dos tablas**
(`ESTUDIANTES` y `ESTUDIANTE_MATERIA`). Si la primera sentencia funciona y la segunda falla,
quedan datos a medias.

**Solución:** agrupar las sentencias en una transacción → **o se guardan todas o ninguna**.

```java
try (Connection con = Conexion.obtenerConexion()) {

    con.setAutoCommit(false);                 // 1) desactivar el guardado automático

    try (PreparedStatement ps1 = con.prepareStatement(sql1);
         PreparedStatement ps2 = con.prepareStatement(sql2)) {

        ps1.executeUpdate();
        ps2.executeUpdate();

        con.commit();                         // 2) todo bien → se guarda todo

    } catch (SQLException e) {
        con.rollback();                       // 3) algo falló → se deshace todo
        throw e;                              //    y se relanza al catch de afuera
    }

} catch (SQLException e) {
    throw new AppException(MensajesError.traducir(e), e);
}
```

- Por defecto JDBC está en **autoCommit = true**: cada `executeUpdate()` se guarda solo.
- Todas las sentencias deben usar **la misma `Connection`** (`con`); por eso los
  `PreparedStatement` se crean con `con.prepareStatement(...)` dentro del try interno.
- ¿Por qué dos `try`? El interno necesita a `con` vivo para hacer `rollback()`; el externo
  traduce el error a `AppException`.

---

### 2.10 Extra que usa el proyecto: CallableStatement (procedimiento almacenado)

El alta no hace `INSERT` directo, llama a un procedimiento de Oracle:

```java
String sql = "{call SP_INSERTAR_ALUMNO(?, ?, ?, ?, ?, ?, ?, ?)}";

try (Connection con = Conexion.obtenerConexion();
     CallableStatement cs = con.prepareCall(sql)) {      // prepareCall, no prepareStatement

    cs.setString(1, alumno.getNombre());                 // parámetros IN
    ...
    cs.setString(7, "1,4,7");                            // ids de materias separados por coma
    cs.registerOutParameter(8, Types.INTEGER);           // parámetro OUT

    cs.execute();
    return cs.getInt(8);                                 // leer lo que regresó el SP
}
```

- **IN**: valores que mandas. **OUT**: valor que el procedimiento regresa (aquí el número de
  control generado).
- La ventaja: el procedimiento hace el INSERT en `ESTUDIANTES` y en `ESTUDIANTE_MATERIA`
  dentro de la BD, como una sola unidad.

Ejemplo de cómo podría verse el procedimiento (orientativo):
```sql
CREATE OR REPLACE PROCEDURE SP_INSERTAR_ALUMNO (
    p_nombre IN VARCHAR2, p_correo IN VARCHAR2, p_id_carrera IN NUMBER,
    p_promedio IN NUMBER, p_fecha IN DATE, p_calle IN VARCHAR2,
    p_materias IN VARCHAR2, p_no_control OUT NUMBER
) AS
BEGIN
    p_no_control := SEQ_NO_CONTROL.NEXTVAL;
    INSERT INTO ESTUDIANTES (NO_CONTROL, NOMBRE, CORREO, ID_CARRERA, PROMEDIO, FECHA_NACIMIENTO, CALLE)
    VALUES (p_no_control, p_nombre, p_correo, p_id_carrera, p_promedio, p_fecha, p_calle);

    INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA)
    SELECT p_no_control, TO_NUMBER(REGEXP_SUBSTR(p_materias, '[^,]+', 1, LEVEL))
      FROM DUAL CONNECT BY REGEXP_SUBSTR(p_materias, '[^,]+', 1, LEVEL) IS NOT NULL;

    COMMIT;
EXCEPTION
    WHEN OTHERS THEN ROLLBACK; RAISE;
END;
```

---

### 2.11 Extra: AppException y MensajesError

```java
public class AppException extends Exception {          // checked → obliga a usar throws/try
    public AppException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
```
Cada DAO hace `throw new AppException(MensajesError.traducir(e), e);`
- 1er argumento: mensaje amigable (lo que se muestra al usuario con `e.getMessage()`).
- 2do argumento: la `SQLException` original (la *causa*), para el log.

`MensajesError.traducir` revisa `sqlEx.getErrorCode()`:

| Código | Error Oracle | Mensaje |
|--------|--------------|---------|
| 1017 | ORA-01017 usuario/contraseña inválidos | "El usuario o la contraseña son incorrectos." |
| 28000 | ORA-28000 cuenta bloqueada | "La cuenta ... bloqueada" |
| 1 | ORA-00001 llave única duplicada | revisa si es `PK_ESTUDIANTES` o `UQ_ESTUDIANTES_CORREO` |
| 2290 | ORA-02290 CHECK violado | "no cumple con los valores permitidos" |
| 1400 | ORA-01400 NOT NULL | "Falta un dato obligatorio." |

Si mañana quieres traducir otro error, p. ej. **ORA-02292** (intentas borrar un registro que
tiene hijos), agregas `case 2292: return "No se puede eliminar: tiene registros relacionados.";`

---

## 3. El CRUD del proyecto

### Estado actual

| Operación | Ventana | ¿Usa la BD? | Dónde |
|-----------|---------|-------------|-------|
| **C**reate (Alta) | `VentanaAlta` | ✅ Sí (procedimiento) | `AlumnoDAO.agregarAlumno` |
| **R**ead (Consulta por carrera) | `VentanaConsulta` | ✅ Sí | `AlumnoDAO.consultarPorCarrera`, `consultarMaterias` |
| **R**ead (catálogos) | Alta/Edición/Baja/Consulta | ✅ Sí | `CatalogoDAO.obtenerCarreras`, `obtenerMaterias` |
| **R**ead (buscar 1 alumno) | Edición / Baja | ❌ No, busca en un `ArrayList` | `AlumnoController.consultaPorNoControl` |
| **U**pdate | `VentanaEdicion` | ❌ No, `ArrayList` | `AlumnoController.actualizarAlumno` |
| **D**elete | `VentanaBaja` | ❌ No, `ArrayList` | `AlumnoController.eliminarAlumno` |

Consecuencia: si das de alta un alumno (se guarda en Oracle) y luego lo buscas en Edición o
Baja, dice "No se encontró", porque busca en la lista en memoria, que está vacía.

### C — Alta (recorrido completo)

1. `VentanaAlta` constructor → `cargarCatalogos()` llena el combo de carreras y la lista de
   materias desde la BD (vía `CatalogoController` → `CatalogoDAO`).
2. Botón Guardar (`jBGuardarActionPerformed`):
   - Lee campos (`getText().trim()`, `getSelectedItem()`, `getSelectedValuesList()`, `getDate()`).
   - Valida con `ValidadorAlumno` (si algo falla → `JOptionPane` + `return`).
   - Arma `new Alumno(null, nombre, correo, carrera, prom, fechaNac, materias, domicilio)`.
     El `noControl` va en `null` porque lo genera la BD.
   - `controllerAlta.agregarAlumno(alumno)` → `alumnoDao.agregarAlumno(alumno)`.
3. El DAO convierte la lista de materias a `"1,4,7"` con `StringBuilder`, llama al SP y
   regresa el `NO_CONTROL` generado (parámetro OUT).
4. La vista muestra éxito y llama a `limpiar()`.

### R — Consulta

- **Carga del combo con `SwingWorker`** (`VentanaConsulta.cargarCatalogos`):
  - `doInBackground()` corre en un hilo aparte → consulta la BD sin congelar la ventana.
  - `done()` corre en el hilo de Swing (EDT) → ahí sí se pueden tocar componentes.
  - `get()` obtiene el resultado; si hubo error lanza `ExecutionException` y la
    `AppException` real está en `e.getCause()`.
- **Botón Buscar** → `cargarTabla(idCarrera)` → `controller.consultarPorCarrera` → llena un
  `DefaultTableModel` con `addRow(...)`.
- **Botón "Ver" de cada fila** → `consultarMaterias(noControl)` (SELECT con `JOIN` a
  `CAT_MATERIAS`) → muestra las materias en un `JOptionPane`.

### ¿Por qué `ItemCatalogo`?

Guarda **id + nombre**. El combo y la lista muestran el nombre (por el `toString()`), pero
cuando guardas usas `getId()` para la BD. Por eso el controller agrega
`new ItemCatalogo(0, "Seleccione una carrera")` en la posición 0, y la validación es
`getSelectedIndex() <= 0`.

---

## 4. Completar UPDATE y DELETE

Todo lo que sigue usa exactamente las plantillas de la guía. Si la practicas, cubres casi todo
lo que te pueden preguntar.

### 4.1 DAO — `AlumnoDAO.java`

Agrega estos imports si faltan: `model.Domicilio`.

#### R: buscar un alumno por número de control (plantilla SELECT con `?`)

```java
public Alumno consultarPorNoControl(String noControl) throws AppException
{
    String sql = "SELECT e.NO_CONTROL, e.NOMBRE, e.CORREO, e.PROMEDIO, "
               + "e.FECHA_NACIMIENTO, e.CALLE, c.ID_CARRERA, c.NOMBRE_CARRERA "
               + "FROM ESTUDIANTES e "
               + "JOIN CAT_CARRERAS c ON e.ID_CARRERA = c.ID_CARRERA "
               + "WHERE e.NO_CONTROL = ?";

    try (Connection con = Conexion.obtenerConexion();
         PreparedStatement ps = con.prepareStatement(sql))
    {
        ps.setString(1, noControl);

        try (ResultSet rs = ps.executeQuery())
        {
            if (rs.next())                        // if: esperamos 1 fila o ninguna
            {
                ItemCatalogo carrera = new ItemCatalogo(rs.getInt("ID_CARRERA"),
                                                        rs.getString("NOMBRE_CARRERA"));
                return new Alumno(
                        rs.getString("NO_CONTROL"),
                        rs.getString("NOMBRE"),
                        rs.getString("CORREO"),
                        carrera,
                        rs.getDouble("PROMEDIO"),
                        rs.getDate("FECHA_NACIMIENTO"),
                        consultarMaterias(noControl),      // reutiliza el método existente
                        new Domicilio(rs.getString("CALLE")));
            }
        }
    } catch (SQLException e)
    {
        throw new AppException(MensajesError.traducir(e), e);
    }
    return null;                                  // no existe
}
```

#### U: actualizar (transacción: UPDATE + reemplazar materias)

```java
public boolean actualizarAlumno(Alumno alumno) throws AppException
{
    String sqlActualizar = "UPDATE ESTUDIANTES "
                         + "SET NOMBRE = ?, CORREO = ?, ID_CARRERA = ?, PROMEDIO = ?, "
                         + "    FECHA_NACIMIENTO = ?, CALLE = ? "
                         + "WHERE NO_CONTROL = ?";
    String sqlBorrarMaterias  = "DELETE FROM ESTUDIANTE_MATERIA WHERE NO_CONTROL = ?";
    String sqlInsertarMateria = "INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (?, ?)";

    try (Connection con = Conexion.obtenerConexion())
    {
        con.setAutoCommit(false);

        try (PreparedStatement ps1 = con.prepareStatement(sqlActualizar);
             PreparedStatement ps2 = con.prepareStatement(sqlBorrarMaterias);
             PreparedStatement ps3 = con.prepareStatement(sqlInsertarMateria))
        {
            // 1) datos del alumno
            ps1.setString(1, alumno.getNombre());
            ps1.setString(2, alumno.getCorreo());
            ps1.setInt(3, alumno.getCarrera().getId());
            ps1.setDouble(4, alumno.getProemdio());
            ps1.setDate(5, new java.sql.Date(alumno.getFechaNacimiento().getTime()));
            ps1.setString(6, alumno.getDomicilio().getCalle());
            ps1.setString(7, alumno.getNoControl());          // el del WHERE

            int filas = ps1.executeUpdate();
            if (filas == 0)                                   // no existe ese alumno
            {
                con.rollback();
                return false;
            }

            // 2) borrar sus materias anteriores
            ps2.setString(1, alumno.getNoControl());
            ps2.executeUpdate();

            // 3) insertar las materias nuevas (se reutiliza ps3 en cada vuelta)
            for (ItemCatalogo materia : alumno.getMaterias())
            {
                ps3.setString(1, alumno.getNoControl());
                ps3.setInt(2, materia.getId());
                ps3.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException e)
        {
            con.rollback();
            throw e;
        }
    } catch (SQLException e)
    {
        throw new AppException(MensajesError.traducir(e), e);
    }
}
```

> ¿Por qué "borrar e insertar" las materias en vez de actualizarlas? Porque es una relación
> muchos a muchos: el usuario pudo quitar unas y agregar otras. Borrar todas y volver a
> insertar las seleccionadas es lo más simple y, dentro de la transacción, es seguro.

#### D: eliminar (transacción: primero hijos, luego padre)

```java
public boolean eliminarAlumno(String noControl) throws AppException
{
    String sqlMaterias   = "DELETE FROM ESTUDIANTE_MATERIA WHERE NO_CONTROL = ?";
    String sqlEstudiante = "DELETE FROM ESTUDIANTES WHERE NO_CONTROL = ?";

    try (Connection con = Conexion.obtenerConexion())
    {
        con.setAutoCommit(false);

        try (PreparedStatement ps1 = con.prepareStatement(sqlMaterias);
             PreparedStatement ps2 = con.prepareStatement(sqlEstudiante))
        {
            ps1.setString(1, noControl);
            ps1.executeUpdate();

            ps2.setString(1, noControl);
            int filas = ps2.executeUpdate();

            con.commit();
            return filas > 0;

        } catch (SQLException e)
        {
            con.rollback();
            throw e;
        }
    } catch (SQLException e)
    {
        throw new AppException(MensajesError.traducir(e), e);
    }
}
```

> El orden importa: `ESTUDIANTE_MATERIA` tiene una **llave foránea** hacia `ESTUDIANTES`.
> Si borras primero al estudiante, Oracle lanza **ORA-02292** (registro hijo encontrado).
> (Alternativa: definir la FK con `ON DELETE CASCADE` y hacer un solo DELETE).

**Variante "baja lógica"** (muy común en exámenes): en lugar de borrar, se marca inactivo.
```java
String sql = "UPDATE ESTUDIANTES SET ESTATUS = 'N' WHERE NO_CONTROL = ?";
// plantilla INSERT/UPDATE/DELETE normal, sin transacción (una sola sentencia)
```
Igual que los catálogos, que se filtran con `WHERE ESTATUS = 'S'`.

### 4.2 Controller — `AlumnoController.java`

Reemplaza los métodos que usan el `ArrayList` por llamadas al DAO:

```java
public Alumno consultaPorNoControl(String noControl) throws AppException
{
    return alumnoDao.consultarPorNoControl(noControl);
}

public boolean actualizarAlumno(Alumno alumno) throws AppException
{
    return alumnoDao.actualizarAlumno(alumno);
}

public boolean eliminarAlumno(String noControl) throws AppException
{
    return alumnoDao.eliminarAlumno(noControl);
}
```

Ahora lanzan `AppException`, así que **las vistas deben usar try/catch** (el compilador te
lo va a exigir: es una excepción *checked*).

### 4.3 Vistas

**`VentanaEdicion` / `VentanaBaja` – botón Buscar:**
```java
Alumno alumno;
try
{
    alumno = controllerEdicion.consultaPorNoControl(noControl);
} catch (AppException e)
{
    log.error("Error al buscar alumno {}", noControl, e);
    JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    return;
}
if (alumno == null) { /* "No se encontró..." como ya está */ }
// ... llenar campos como ya está
```

**`VentanaEdicion` – botón Guardar** (al final, en lugar de la llamada directa):
```java
try
{
    boolean ok = controllerEdicion.actualizarAlumno(nuevoAlumno);
    if (!ok)
    {
        JOptionPane.showMessageDialog(this, "No existe un alumno con ese número de control.",
                "Sin cambios", JOptionPane.WARNING_MESSAGE);
        return;
    }
    log.info("Alumno actualizado: {}", no_control);
    JOptionPane.showMessageDialog(this, "Alumno actualizado correctamente.",
            "Éxito", JOptionPane.INFORMATION_MESSAGE);
    limpiar();
} catch (AppException e)
{
    log.warn("Actualización rechazada para {}: {}", no_control, e.getMessage());
    JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
}
```

**`VentanaBaja` – botón Eliminar:**
```java
String numeroControl = jTxt_BuscarNoControl.getText().trim();
if (numeroControl.isEmpty())
{
    JOptionPane.showMessageDialog(this, "Primero busca un alumno.");
    return;
}
int respuesta = JOptionPane.showConfirmDialog(this, "¿Desea dar de baja?",
        "Baja de estudiante", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
if (respuesta != JOptionPane.YES_OPTION) return;

try
{
    if (controllerBaja.eliminarAlumno(numeroControl))
    {
        log.info("Alumno eliminado: {}", numeroControl);
        JOptionPane.showMessageDialog(this, "Alumno eliminado correctamente.");
        limpiar();
    } else
    {
        JOptionPane.showMessageDialog(this, "No existe ese alumno.");
    }
} catch (AppException e)
{
    log.error("Error al eliminar {}", numeroControl, e);
    JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
}
```
(Agrega el `Logger` a estas ventanas igual que en `VentanaAlta`.)

---

## 5. Armar un proyecto desde cero

Ejemplo: CRUD de **Productos** (sirve para cualquier entidad que te pidan).

### Paso 0 — Base de datos (SQL Developer)
```sql
CREATE TABLE CAT_CATEGORIAS (
    ID_CATEGORIA NUMBER PRIMARY KEY,
    NOMBRE       VARCHAR2(50) NOT NULL,
    ESTATUS      CHAR(1) DEFAULT 'S' CHECK (ESTATUS IN ('S','N'))
);

CREATE TABLE PRODUCTOS (
    ID_PRODUCTO  NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    NOMBRE       VARCHAR2(100) NOT NULL,
    PRECIO       NUMBER(10,2) CHECK (PRECIO >= 0),
    FECHA_ALTA   DATE,
    ID_CATEGORIA NUMBER REFERENCES CAT_CATEGORIAS(ID_CATEGORIA)
);

INSERT INTO CAT_CATEGORIAS VALUES (1, 'Bebidas', 'S');
INSERT INTO CAT_CATEGORIAS VALUES (2, 'Snacks',  'S');
COMMIT;
```

### Paso 1 — Proyecto Maven en NetBeans y `pom.xml`
Java with Maven → Java Application. Dependencias mínimas:
```xml
<dependencies>
    <dependency>                         <!-- driver de Oracle -->
        <groupId>com.oracle.database.jdbc</groupId>
        <artifactId>ojdbc11</artifactId>
        <version>23.26.3.0.0</version>
    </dependency>
    <dependency>                         <!-- logs -->
        <groupId>ch.qos.logback</groupId>
        <artifactId>logback-classic</artifactId>
        <version>1.5.20</version>
    </dependency>
    <dependency>                         <!-- selector de fecha (opcional) -->
        <groupId>com.toedter</groupId>
        <artifactId>jcalendar</artifactId>
        <version>1.4</version>
    </dependency>
</dependencies>
```
Y en `<properties>`: `<exec.mainClass>app.Main</exec.mainClass>`.

### Paso 2 — Paquetes
`app`, `model`, `database`, `controller`, `exception`, `views` y `src/main/resources/logback.xml`
(copia el del proyecto).

### Paso 3 — `database/Conexion.java`
```java
public class Conexion {
    private static final String URL     = "jdbc:oracle:thin:@//localhost:1521/orcl19c";
    private static final String USUARIO = "MI_USUARIO";
    private static final String CLAVE   = "mi_clave";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
```
Pruébala con una clase `PruebaConexion` (`con.isValid(2)` debe dar `true`) **antes** de seguir.
Formato de la URL: `jdbc:oracle:thin:@//HOST:PUERTO/SERVICIO`.

### Paso 4 — `exception/AppException` y `MensajesError`
Cópialas del proyecto (cambia los nombres de constraints en el `case 1`).

### Paso 5 — Modelo
```java
public class Producto {
    private int id;
    private String nombre;
    private double precio;
    private Date fechaAlta;
    private ItemCatalogo categoria;
    // constructor + getters
}
```
Y `ItemCatalogo` (id + nombre + `toString()` que regrese el nombre) para el combo.

### Paso 6 — DAO (las 5 operaciones)

```java
public class ProductoDAO {

    // C
    public int agregar(Producto p) throws AppException {
        String sql = "INSERT INTO PRODUCTOS (NOMBRE, PRECIO, FECHA_ALTA, ID_CATEGORIA) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            ps.setDate(3, new java.sql.Date(p.getFechaAlta().getTime()));
            ps.setInt(4, p.getCategoria().getId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException(MensajesError.traducir(e), e);
        }
    }

    // R (todos)
    public List<Producto> consultarTodos() throws AppException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.ID_PRODUCTO, p.NOMBRE, p.PRECIO, p.FECHA_ALTA, "
                   + "c.ID_CATEGORIA, c.NOMBRE AS NOMBRE_CAT "
                   + "FROM PRODUCTOS p JOIN CAT_CATEGORIAS c ON p.ID_CATEGORIA = c.ID_CATEGORIA "
                   + "ORDER BY p.ID_PRODUCTO";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Producto(rs.getInt("ID_PRODUCTO"), rs.getString("NOMBRE"),
                        rs.getDouble("PRECIO"), rs.getDate("FECHA_ALTA"),
                        new ItemCatalogo(rs.getInt("ID_CATEGORIA"), rs.getString("NOMBRE_CAT"))));
            }
        } catch (SQLException e) {
            throw new AppException(MensajesError.traducir(e), e);
        }
        return lista;
    }

    // R (uno) → igual que el anterior pero con WHERE p.ID_PRODUCTO = ?, try anidado e if (rs.next())

    // U
    public boolean actualizar(Producto p) throws AppException {
        String sql = "UPDATE PRODUCTOS SET NOMBRE = ?, PRECIO = ?, ID_CATEGORIA = ? WHERE ID_PRODUCTO = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            ps.setInt(3, p.getCategoria().getId());
            ps.setInt(4, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException(MensajesError.traducir(e), e);
        }
    }

    // D
    public boolean eliminar(int id) throws AppException {
        String sql = "DELETE FROM PRODUCTOS WHERE ID_PRODUCTO = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException(MensajesError.traducir(e), e);
        }
    }
}
```

Fíjate que **C, U y D son la misma plantilla**; solo cambia el SQL y los `setXxx`.

### Paso 7 — Controller
```java
public class ProductoController {
    private final ProductoDAO dao = new ProductoDAO();
    public int agregar(Producto p) throws AppException          { return dao.agregar(p); }
    public List<Producto> consultarTodos() throws AppException  { return dao.consultarTodos(); }
    public boolean actualizar(Producto p) throws AppException   { return dao.actualizar(p); }
    public boolean eliminar(int id) throws AppException         { return dao.eliminar(id); }
}
```

### Paso 8 — Vista (JFrame Form) — patrón de cada botón
```java
private void jBGuardarActionPerformed(java.awt.event.ActionEvent evt) {
    // 1. Leer
    String nombre = jTxtNombre.getText().trim();
    String txtPrecio = jTxtPrecio.getText().trim();
    // 2. Validar
    if (nombre.isEmpty()) { JOptionPane.showMessageDialog(this, "Falta el nombre"); return; }
    double precio;
    try { precio = Double.parseDouble(txtPrecio); }
    catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Precio inválido"); return; }
    // 3. Armar objeto
    Producto p = new Producto(0, nombre, precio, new Date(),
                              (ItemCatalogo) jCbCategoria.getSelectedItem());
    // 4. Llamar al controller dentro de try/catch
    try {
        controller.agregar(p);
        log.info("Producto guardado: {}", nombre);
        JOptionPane.showMessageDialog(this, "Guardado");
        limpiar();
    } catch (AppException e) {
        log.error("Error al guardar {}", nombre, e);
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
```
**Leer → Validar → Armar objeto → try { controller } catch (AppException) { mensaje }.**
Ese patrón se repite en Alta, Edición y Baja.

### Paso 9 — Main
```java
public static void main(String[] args) {
    java.awt.EventQueue.invokeLater(() -> new VentanaHome(new ProductoController()).setVisible(true));
}
```

### Checklist si "no conecta"
- ¿Está levantado Oracle y el listener? ¿El servicio es `orcl19c` (o `XEPDB1`, `FREEPDB1`...)?
- ¿Usuario/contraseña correctos? → ORA-01017.
- ¿Está `ojdbc11` en el pom y Maven descargó dependencias (Clean and Build)?
- ¿El usuario tiene permisos sobre las tablas?
- ¿Hiciste `COMMIT` después de insertar datos de prueba en SQL Developer? Si no, Java no los ve.

---

## 6. Errores del proyecto

Buenos para practicar "encuentra y corrige el error":

| # | Dónde | Problema | Corrección |
|---|-------|----------|------------|
| 1 | `VentanaAlta` línea `log.info("Alumno guardado, número de control: {}")` | Tiene `{}` pero no se pasa el valor: el log imprime literal `{}` (se ve en `logs/crud-alumnos.log`) | `log.info("Alumno guardado, número de control: {}", altaEstudiante);` |
| 2 | `VentanaAlta` `catch (Exception e)` | Muestra "Error." y pierde el mensaje traducido de `MensajesError` | `catch (AppException e)` y mostrar `e.getMessage()`; `log.warn("Alta rechazada: {}", e.getMessage());` |
| 3 | `AlumnoController` | Buscar/editar/eliminar usan `ArrayList` en memoria, no la BD | Sección 4 |
| 4 | `VentanaBaja.jBElminar` | No valida que el número de control no esté vacío y no avisa si no se eliminó | Sección 4.3 |
| 5 | Mensaje del promedio | Dice "rango (0-100)" pero la validación es 0 a 10 | Cambiar texto a "(0-10)" |
| 6 | `Alumno.getProemdio()` | Error de dedo en el nombre del getter | Renombrar a `getPromedio()` (y sus usos) |
| 7 | `pom.xml` `exec.mainClass` | Apunta a `com.mycompany.tp_u2_a3.TP_U2_A3`, que no existe | `<exec.mainClass>app.Main</exec.mainClass>` |
| 8 | `VentanaConsulta.jTableAlumnosMouseClicked` | Usa `fila >= 0 \|\| columna != 5` (debería ser `&&`) y busca en el `ArrayList` | Usar `&&` o quitarlo: el botón "Ver" ya consulta la BD |
| 9 | `ControllerPDF` | La tabla tiene 4 columnas pero solo agrega 2 celdas por alumno → filas desfasadas; además recibe `List<Alumno>` y la consulta da `AlumnoResumen` | Recibir `List<AlumnoResumen>` y agregar 4 celdas (no_control, nombre, correo, carrera) |
| 10 | `VentanaEdicion` / `VentanaBaja` `cargarCatalogos` | Si falla la BD, la excepción sale del constructor y la ventana no abre sin mensaje claro | try/catch como en `VentanaAlta` |
| 11 | `Conexion` | Usuario y contraseña escritos en el código | En un proyecto real, en un archivo `.properties` fuera del repositorio |

**Ojo con la dependencia `validacion-alumno`:** es una librería propia (carpeta
`libreria_Validacion_Alumno-main`). No está en Maven Central, así que antes de compilar el
proyecto principal hay que instalarla en tu repositorio local: abrir ese proyecto en NetBeans y
hacer **Clean and Build** (o `mvn install` en su carpeta).

---

## 7. Preguntas tipo examen

1. ¿Qué diferencia hay entre `executeQuery` y `executeUpdate`? ¿Qué regresa cada uno?
2. ¿Por qué se usa `PreparedStatement` con `?` en lugar de concatenar Strings?
3. ¿Desde qué número se cuentan los `?`?
4. ¿Por qué en la plantilla SELECT con parámetros el `ResultSet` va en un try anidado?
5. ¿Qué cierra el try-with-resources y en qué orden?
6. ¿Cuándo usas `while (rs.next())` y cuándo `if (rs.next())`?
7. ¿Cómo conviertes un `java.util.Date` a `java.sql.Date`?
8. ¿Qué pasa si haces un `UPDATE` sin `WHERE`?
9. ¿Qué es una transacción? ¿Qué hacen `setAutoCommit(false)`, `commit()` y `rollback()`?
10. ¿Por qué al eliminar un alumno hay que borrar primero en `ESTUDIANTE_MATERIA`? ¿Qué error da si no?
11. ¿Para qué sirve `AppException` y qué recibe en su constructor?
12. ¿Qué hace `MensajesError.traducir` y qué método de `SQLException` usa?
13. ¿Cuál es la diferencia entre `log.info` y `log.error`? ¿Por qué no se ven los `log.debug`?
14. ¿Qué significan los `{}` en un mensaje de log? ¿Qué pasa si el último argumento es una excepción?
15. ¿Qué diferencia hay entre `PreparedStatement` y `CallableStatement`? ¿Qué es un parámetro OUT?
16. ¿Para qué sirve `SwingWorker`? ¿En qué hilo corre `doInBackground()` y en cuál `done()`?
17. ¿Qué responsabilidades tiene cada capa (vista, controller, DAO, modelo)?

### Ejercicios para "moverle"
- [ ] Implementar la sección 4 (buscar, actualizar y eliminar contra la BD) y probar el ciclo completo: alta → consulta → edición → consulta → baja → consulta.
- [ ] Corregir los errores 1, 2 y 5 de la sección 6 y revisar el archivo de log.
- [ ] Agregar el `case 2292` en `MensajesError` y provocarlo borrando un alumno sin borrar sus materias.
- [ ] Cambiar la baja física por una baja lógica (`ESTATUS = 'N'`) y filtrar la consulta con `WHERE ESTATUS = 'S'`.
- [ ] Agregar a `VentanaConsulta` la opción "Todas las carreras" (id 0) y en el DAO usar un SELECT sin `WHERE` cuando el id sea 0.
- [ ] Arreglar `ControllerPDF` para que exporte la tabla de la consulta.
- [ ] Quitar a propósito el `con.commit()` del método `actualizarAlumno`, ejecutar y revisar en SQL Developer: ¿se guardó el cambio? ¿por qué no?
