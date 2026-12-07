# Guía de estudio — Examen U3/U4: CRUD con Java Swing + JDBC + Oracle

Basada en:
- `U3_y_U4 - Guía - Alpha - Comandos.java` (plantillas)
- `TP_U2_A6/CRUD - Proyecto/` (esquema, inserts, SELECT, INSERT, SP)
- `TP_U2_A6/Practicas/` (A2 conexión, A3 MVC, A4 excepciones, A5 toString, A6 catálogos, A8 domicilio)
- `TP_U2_A6/Unidad1-G1-master/` (el proyecto)

**Formato del examen:** un proyecto parecido a este, al que hay que hacerle cambios o agregarle funciones al CRUD.
Por eso la guía va de lo general a las "recetas" de cambios típicos (sección 9).

---

## Índice

0. [Plan de estudio rápido](#0-plan-de-estudio-rápido)
1. [Cómo se construyó el proyecto (ruta de las prácticas)](#1-cómo-se-construyó-el-proyecto)
2. [La base de datos real](#2-la-base-de-datos-real)
3. [Arquitectura MVC y flujo de excepciones](#3-arquitectura-mvc-y-flujo-de-excepciones)
4. [La guía de comandos, explicada](#4-la-guía-de-comandos-explicada)
5. [Modelo: ItemCatalogo, toString, Alumno, Domicilio](#5-modelo)
6. [CREATE — dos formas de dar de alta](#6-create--alta)
7. [READ — consultas](#7-read--consultas)
8. [UPDATE y DELETE — lo que falta en el proyecto](#8-update-y-delete)
9. [Recetas de cambios típicos de examen](#9-recetas-de-cambios-típicos-de-examen)
10. [Hilos (SwingWorker)](#10-hilos-swingworker)
11. [Errores frecuentes y cómo diagnosticarlos](#11-errores-frecuentes-y-cómo-diagnosticarlos)
12. [Fallas que ya tiene el proyecto](#12-fallas-que-ya-tiene-el-proyecto)
13. [Preguntas teóricas](#13-preguntas-teóricas)
14. [Simulacro de examen](#14-simulacro-de-examen)

---

## 0. Plan de estudio rápido

1. Ejecuta el script `B0 - Esquema General` y luego `C2 - Restaurar Datos` → tienes 2 alumnos (Maria y Carlos).
2. Ejecuta `C4` (el procedimiento `SP_INSERTAR_ALUMNO`).
3. Corre `PruebaConexion` → debe imprimir `Respuesta de BD: true`.
4. Abre la app: haz un alta y una consulta.
5. Implementa la sección 8 (buscar, editar, eliminar contra la BD).
6. Haz al menos 3 recetas de la sección 9 (recomendado: 9.2 sexo, 9.4 baja lógica, 9.6 buscar por nombre).
7. Haz el simulacro (sección 14) con el reloj corriendo.

Cada vez que algo truene, regresa a la sección 11.

---

## 1. Cómo se construyó el proyecto

Las prácticas siguen el orden en que se armó el proyecto. En el examen te conviene seguir ese **mismo orden** cuando agregues algo nuevo:

| Práctica | Qué se agregó | Archivos que tocó |
|---|---|---|
| **A2** Conexión BD | Usuario Oracle `TP_U3_AD`, catálogos, dependencia `ojdbc11`, clase `Conexion` | script SQL, `pom.xml`, `database/Conexion` |
| **A3** MVC | Separar Ventana / Controller / DAO / Model | paquetes |
| **A4** Excepciones | `AppException`, `MensajesError`, `throws` en DAO y Controller, `try/catch` en la vista | `exception/*`, DAO, Controller, Vistas |
| **A5** toString | Entender por qué un combo muestra el nombre | `Fruta` (prueba) |
| **A6** Catálogos relacionales | Pasar de `List<String>` a `List<ItemCatalogo>` (id + nombre) | `model/ItemCatalogo`, `CatalogoDAO`, `CatalogoController`, Type Parameters del combo y la lista |
| **A8** Domicilio | Nuevo objeto `Domicilio` dentro de `Alumno`, campo `jTxt_Calle` | `model/Domicilio`, `Alumno`, `VentanaAlta` (y "las ventanas con error") |
| **B0** Esquema | Tablas `ESTUDIANTES`, `DOMICILIO`, `ESTUDIANTE_MATERIA` | script |
| **B1-A** SELECT | Consulta por carrera → `AlumnoResumen` + tabla | `AlumnoDAO.consultarPorCarrera`, `VentanaConsulta.cargarTabla` |
| **B1-B** SELECT | Materias de un alumno (botón "Ver") | `AlumnoDAO.consultarMaterias` |
| **C1/C2** | IDENTITY y restaurar datos de prueba | scripts |
| **C3** INSERT | Alta con transacción manual y `getGeneratedKeys` | `AlumnoDAO.insertar` |
| **C4** INSERT con SP | Alta con procedimiento almacenado | `SP_INSERTAR_ALUMNO`, `CallableStatement` |

**Regla para cualquier cambio en el examen (de abajo hacia arriba):**

```
1. BD (ALTER TABLE / nuevo SELECT / SP)  →  pruébalo primero en SQL Developer
2. Model (atributo + constructor + getter)
3. DAO (SQL + setXxx/getXxx)
4. Controller (método que llama al DAO)
5. Vista (componente en Design + leer/validar/mostrar)
6. Arreglar lo que marque error de compilación (practica A8: "actualizar las ventanas con error")
```

---

## 2. La base de datos real

### 2.1 Diagrama

```
CAT_SEXO (sin usar todavía)       CAT_CARRERAS                    CAT_MATERIAS
┌──────────────────────┐          ┌───────────────────────┐       ┌──────────────────────┐
│ ID_SEXO  CHAR(1) PK  │          │ ID_CARRERA NUMBER PK  │◄─┐    │ ID_MATERIA NUMBER PK │◄──┐
│ DESCRIPCION  UQ      │          │ NOMBRE_CARRERA  UQ    │  │    │ NOMBRE  UQ           │   │
└──────────────────────┘          │ ESTATUS 'S'/'N'       │  │    │ ESTATUS 'S'/'N'      │   │
                                  │ FECHA_CREACION        │  │    └──────────────────────┘   │
                                  └───────────────────────┘  │                               │
                                                             │ FK_ESTUDIANTES_CARRERA        │ FK_EM_MATERIAS
  ESTUDIANTES                                                │                               │
  ┌──────────────────────────────────────────────┐           │    ESTUDIANTE_MATERIA (N:M)   │
  │ NO_CONTROL  NUMBER IDENTITY  PK_ESTUDIANTES  │───────────┼──► ┌────────────────────────┐ │
  │ NOMBRE           NOT NULL                    │           │    │ NO_CONTROL  PK, FK     │ │
  │ CORREO   UQ_ESTUDIANTES_CORREO + CK (regex)  │           │    │ ID_MATERIA  PK, FK ────┼─┘
  │ ID_CARRERA       FK ─────────────────────────┼───────────┘    └────────────────────────┘
  │ PROMEDIO NUMBER(4,2)  CK 0..10               │                 FK_EM_ESTUDIANTES
  │ FECHA_NACIMIENTO DATE                        │
  └──────────────────────────────────────────────┘
          │ 1:1  FK_DOMICILIO_ESTUDIANTES
          ▼
  DOMICILIO
  ┌──────────────────────────┐
  │ NO_CONTROL  PK, FK       │
  │ CALLE  NOT NULL          │
  └──────────────────────────┘
```

### 2.2 Lo que tienes que saber del esquema

| Detalle | Consecuencia en Java |
|---|---|
| `NO_CONTROL NUMBER GENERATED ALWAYS AS IDENTITY` | **Oracle lo genera.** No se manda en el INSERT, y en el UPDATE no se puede cambiar (solo va en el `WHERE`). Si intentas: ORA-32795 al insertar, ORA-32796 al actualizar. Por eso el alta hace `new Alumno(null, ...)`. |
| `NO_CONTROL` es `NUMBER`, pero en Java es `String` | El proyecto usa `ps.setString(1, noControl)` y funciona porque Oracle convierte `'1'` → `1`. También es válido `ps.setInt(1, Integer.parseInt(noControl))`. Si el texto no es número: ORA-01722. |
| `DOMICILIO` es una tabla aparte (1 a 1) | Alta, edición y baja tocan **3 tablas** → hace falta una transacción (o un SP). |
| `ESTUDIANTE_MATERIA` tiene PK compuesta `(NO_CONTROL, ID_MATERIA)` | Un alumno no puede tener la misma materia dos veces (ORA-00001). |
| `CK_ESTUDIANTES_PROMEDIO CHECK (0..10)` | Aunque la vista no valide, Oracle rechaza con ORA-02290. |
| `CK_ESTUDIANTES_CORREO` (regex) + `UQ_ESTUDIANTES_CORREO` | Correo mal formado → ORA-02290; correo repetido → ORA-00001. |
| `ESTATUS 'S'/'N'` en catálogos | Las consultas de catálogos filtran `WHERE ESTATUS = 'S'`. "Administracion" y "Matematicas Discretas" están en `'N'` y **no** aparecen en los combos. |
| `ESTUDIANTES` no tiene `ESTATUS` | Por eso la baja es física (`DELETE`). Una baja lógica requiere `ALTER TABLE` (receta 9.4). |
| `CAT_SEXO` existe pero no se usa | Candidato fuerte a pregunta de examen (receta 9.2). Ojo: su id es `CHAR(1)`, no número. |

### 2.3 Scripts y para qué sirve cada uno

| Script | Uso |
|---|---|
| `B0 - Esquema General` | Crea el usuario y **todas** las tablas desde cero. Borra todo. |
| `C2 - Restaurar Datos` | Borra los datos (hijas → padre), reinicia la IDENTITY en 1 y vuelve a meter a Maria y a Carlos. **Úsalo cada vez que tus pruebas ensucien la BD.** |
| `C4 - INSERT SP` | `GRANT CREATE PROCEDURE` + crea `SP_INSERTAR_ALUMNO`. |
| `B1-A Escenario` | SELECT de prueba para comparar con lo que muestra la app. |

```sql
-- Orden de borrado: SIEMPRE de las hijas a la padre (si no: ORA-02292)
DELETE FROM ESTUDIANTE_MATERIA;
DELETE FROM DOMICILIO;
DELETE FROM ESTUDIANTES;

-- Reiniciar el contador de la IDENTITY
ALTER TABLE ESTUDIANTES MODIFY (NO_CONTROL GENERATED ALWAYS AS IDENTITY (RESTART START WITH 1));
```

`GENERATED ALWAYS` vs `GENERATED BY DEFAULT` (práctica C1):
- `ALWAYS`: Oracle **siempre** pone el valor; si tú lo mandas, da error.
- `BY DEFAULT`: Oracle lo pone **solo** si no lo mandas.

---

## 3. Arquitectura MVC y flujo de excepciones

### 3.1 MVC (práctica A3)

```
Ventana (View) ──1 evento──► Controller ──2 pide datos──► DAO ──3 SELECT──► Oracle
      ◄──6 resultado──             ◄──5 datos──              ◄──4 filas──
                       └──────── Model: los datos que viajan entre capas ────────┘
```

| Capa | Paquete | Responsabilidad | Prohibido |
|---|---|---|---|
| View | `views` | Leer campos, validar, armar el objeto, mostrar mensajes | Escribir SQL |
| Controller | `controller` | Recibir el evento, coordinar, llamar al DAO | Tocar componentes Swing |
| DAO | `database` | SQL, `PreparedStatement`, convertir `ResultSet` → objetos | `JOptionPane` |
| Model | `model` | Atributos + constructor + getters | Lógica |

### 3.2 Flujo de excepciones (práctica A4)

```
Ventana ──pide──► Controller ──pide──► DAO ──SELECT──► Oracle
   ▲  catch          throws               │ ◄── SQLException
   │                                      ▼
   └── AppException ◄── AppException ◄── throw new AppException(MensajesError.traducir(e), e)
```

| Quién | Qué hace | Código |
|---|---|---|
| **Oracle** | Falla | lanza `SQLException` (con `getErrorCode()` = número ORA) |
| **DAO** | "Lo traduzco y lo paso" | `catch (SQLException e) { throw new AppException(MensajesError.traducir(e), e); }` |
| **Controller** | "Yo no, se lo paso" | `public ... metodo(...) throws AppException` |
| **Ventana** | "Yo me hago cargo" | `catch (AppException e)` → pantalla: `e.getMessage()`; log: `log.error("...", e)` |

```java
public class AppException extends Exception {          // Exception = checked → el compilador obliga a catch/throws
    public AppException(String mensaje, Throwable causa) { super(mensaje, causa); }
    public AppException(String mensaje) { super(mensaje); }
}
```
- `mensaje` = lo que ve el usuario. `causa` = la `SQLException` original (para el log y la depuración).
- Prueba recomendada (A4): cambia la contraseña en `Conexion` → debe salir "El usuario o la contraseña son incorrectos."

### 3.3 MensajesError con los nombres reales de los constraints

```java
public static String traducir(Exception e) {
    if (e instanceof SQLException) {
        SQLException sqlEx = (SQLException) e;
        String detalle = sqlEx.getMessage();
        switch (sqlEx.getErrorCode()) {
            case 1017:  return "El usuario o la contraseña son incorrectos.";
            case 28000: return "La cuenta de usuario se encuentra bloqueada.";
            case 1:                                                        // ORA-00001 UNIQUE / PK
                if (detalle.contains("PK_ESTUDIANTES"))        return "El número de control ya se encuentra registrado.";
                if (detalle.contains("UQ_ESTUDIANTES_CORREO")) return "El correo electrónico ya se encuentra registrado.";
                if (detalle.contains("PK_ESTUDIANTE_MATERIA")) return "La materia ya está asignada al alumno.";   // nuevo
                return "Ya existe un registro con los datos ingresados.";
            case 2290:                                                     // ORA-02290 CHECK
                if (detalle.contains("CK_ESTUDIANTES_PROMEDIO")) return "El promedio debe estar entre 0 y 10.";  // nuevo
                if (detalle.contains("CK_ESTUDIANTES_CORREO"))   return "El formato del correo no es válido.";   // nuevo
                return "Uno de los datos ingresados no cumple con los valores permitidos.";
            case 1400:  return "Falta un dato obligatorio.";               // ORA-01400 NOT NULL
            case 2291:  return "La carrera o materia seleccionada no existe.";                 // nuevo: FK, padre no existe
            case 2292:  return "No se puede eliminar: tiene registros relacionados.";          // nuevo: FK, tiene hijos
            case 12899: return "Uno de los datos excede la longitud permitida.";               // nuevo: VARCHAR2(80)
        }
    }
    return "Ocurrió un error inesperado. Intente de nuevo.";
}
```
Agregar un `case` aquí es uno de los cambios más fáciles que te pueden pedir.

---

## 4. La guía de comandos, explicada

### 4.1 Conversiones
```java
int    n = Integer.parseInt(texto);     // "12"  → 12
double d = Double.parseDouble(texto);   // "9.5" → 9.5
long   l = Long.parseLong(texto);
String s = String.valueOf(numero);      // al revés: número → texto (para setText)
```
`getText()` **siempre** regresa un String. Si no es número → `NumberFormatException` (atrápala o valida antes).

### 4.2 Logback
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
private static final Logger log = LoggerFactory.getLogger(MiClase.class);
```
| Nivel | Uso | ¿Sale con `root level="INFO"`? |
|---|---|---|
| `debug` | detalle para programador | ❌ |
| `info` | evento normal ("Alumno guardado: 5") | ✅ |
| `warn` | algo rechazado pero esperado ("Alta rechazada: correo duplicado") | ✅ |
| `error` | fallo real (con la excepción) | ✅ |

```java
log.info("Alumno guardado, número de control: {}", noControl);   // cada {} = un argumento, en orden
log.info("Dos valores: {} y {}", noControl, carrera);
log.error("Error al guardar a {}", nombre, e);                   // la excepción AL FINAL → imprime el stack trace
```
`logback.xml` (en `src/main/resources`): `CONSOLA` (consola) + `ARCHIVO` (`logs/crud-alumnos.log`).

### 4.3 try-with-resources
Lo declarado en `try ( ... )` se cierra solo, **en orden inverso**, haya error o no. Sirve para todo lo que sea `AutoCloseable` (`Connection`, `PreparedStatement`, `CallableStatement`, `ResultSet`).

### 4.4 SQL DML
```sql
INSERT INTO t (c1, c2) VALUES (v1, v2);
UPDATE t SET c1 = v1, c2 = v2 WHERE pk = v;      -- ¡siempre WHERE!
DELETE FROM t WHERE pk = v;                      -- ¡siempre WHERE!
SELECT c1, c2 FROM t WHERE c = v;
```
En Java los valores van como `?` (evita inyección SQL y problemas con comillas).

### 4.5 executeQuery / executeUpdate / execute
| Método | Para | Regresa |
|---|---|---|
| `executeQuery()` | SELECT | `ResultSet` |
| `executeUpdate()` | INSERT / UPDATE / DELETE (y DDL) | `int` filas afectadas (0 = no encontró) |
| `execute()` | `CallableStatement` (SP) | `boolean` |

### 4.6 Plantilla SELECT
- **Sin `?`** → el `ResultSet` va en el mismo try.
- **Con `?`** → el `ResultSet` va en un **try anidado**, porque primero se hace `setXxx` y después `executeQuery`.
- `while (rs.next())` para varias filas; `if (rs.next())` para una (búsqueda por PK).

### 4.7 Plantilla INSERT/UPDATE/DELETE
Igual que el SELECT con `?`, pero sin `ResultSet`: `int filas = ps.executeUpdate();`

### 4.8 setXxx / getXxx
| Oracle | set | get |
|---|---|---|
| VARCHAR2 / CHAR | `setString` | `getString` |
| NUMBER entero | `setInt` | `getInt` |
| NUMBER(4,2) | `setDouble` | `getDouble` |
| DATE | `setDate(n, new java.sql.Date(fecha.getTime()))` | `getDate` (es `java.sql.Date`, que hereda de `java.util.Date`) |

Los `?` se numeran **desde 1**, en el orden en que aparecen en el texto del SQL (el del `WHERE` suele ser el último).
`rs.getXxx(1)` también acepta el número de columna.

### 4.9 Transacción manual
```java
try (Connection con = Conexion.obtenerConexion()) {
    con.setAutoCommit(false);
    try (PreparedStatement ps1 = con.prepareStatement(sql1);
         PreparedStatement ps2 = con.prepareStatement(sql2)) {
        ps1.executeUpdate();
        ps2.executeUpdate();
        con.commit();                 // todo bien → se guarda todo
    } catch (SQLException e) {
        con.rollback();               // algo falló → se deshace todo
        throw e;                      // se relanza al catch de afuera
    }
} catch (SQLException e) {
    throw new AppException(MensajesError.traducir(e), e);
}
```
- Sin `setAutoCommit(false)`, cada `executeUpdate` se guarda solo y el `rollback` no deshace nada.
- Todas las sentencias deben usar la **misma** `con`.
- Si olvidas el `commit()`, al cerrar la conexión **no se garantiza que se guarde** (no lo dejes al azar).

---

## 5. Modelo

### 5.1 toString (práctica A5)
```java
Fruta fruta = new Fruta(1, "Manzana");
System.out.println(fruta.toString());   // sin toString propio: pruebas.Fruta@1b6d3586  (clase@hash)
System.out.println(fruta);              // lo mismo: println llama a toString() automáticamente
```
Con `@Override public String toString() { return nombre; }` las dos líneas imprimen `Manzana`.
**`JComboBox` y `JList` también llaman a `toString()`** para mostrar cada elemento. Por eso se puede meter un `ItemCatalogo` completo al combo y se ve solo el nombre.

### 5.2 ItemCatalogo (práctica A6)
```java
public class ItemCatalogo {
    private final int id;
    private String nombre;
    public ItemCatalogo(int id, String nombre) { this.id = id; this.nombre = nombre; }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    @Override public String toString() { return nombre; }
}
```
- El usuario ve el **nombre**; a la BD se manda el **id**.
- En NetBeans Design: combo/lista → Properties → Code → **Type Parameters: `<ItemCatalogo>`**. Si no lo pones, `jCbCarrera.getItemAt(i).getId()` no compila.
- El controller agrega `new ItemCatalogo(0, "Seleccione una carrera")` en la posición 0. La validación es `getSelectedIndex() <= 0`.

```java
ItemCatalogo carrera = (ItemCatalogo) jCbCarrera.getSelectedItem();          // combo: un elemento
List<ItemCatalogo> materias = jListMaterias.getSelectedValuesList();          // lista: varios elementos
jCbCarrera.setModel(new DefaultComboBoxModel<>(lista.toArray(new ItemCatalogo[0])));
jListMaterias.setListData(lista.toArray(new ItemCatalogo[0]));
```

Seleccionar en el combo la carrera de un alumno (para Edición): se compara **por id**, porque son objetos distintos:
```java
for (int i = 0; i < jCbCarrera.getItemCount(); i++) {
    if (jCbCarrera.getItemAt(i).getId() == alumno.getCarrera().getId()) {
        jCbCarrera.setSelectedIndex(i);
        break;
    }
}
```

### 5.3 Alumno, Domicilio, AlumnoResumen
```java
new Alumno(noControl, nombre, correo, carrera, promedio, fechaNacimiento, materias, domicilio)
//          String    String  String  ItemCat.  double   Date             List<ItemCat> Domicilio
```
- `Alumno`: el objeto completo (alta, edición). Tiene `Domicilio` y `List<ItemCatalogo>` → **composición**.
- `AlumnoResumen`: solo lo que muestra la tabla de consulta (4 Strings `final`).
- `Domicilio`: un solo atributo `calle` (`final`). Corresponde a la tabla `DOMICILIO`.
- **No hay setters:** los objetos se crean completos con el constructor y después solo se leen. Para "editar" se crea un objeto nuevo. Ventajas: no quedan objetos a medias, nadie los cambia por accidente y son seguros entre hilos.
- Ojo: el getter se llama `getProemdio()` (error de dedo del proyecto). Los scripts de la carpeta CRUD usan `getPromedio()`. **Usa el nombre que tenga tu proyecto del examen.**

**Cuando agregas un atributo al constructor, deja de compilar todo lo que hace `new Alumno(...)`.** Eso es justo lo que pide la práctica A8 ("actualizar las ventanas con error"). Busca con Ctrl+F `new Alumno(`.

---

## 6. CREATE — alta

### 6.1 Forma A: transacción manual (práctica C3)

```java
public int insertar(Alumno alumno) throws AppException {
    String sqlEstudiante = "INSERT INTO ESTUDIANTES (NOMBRE, CORREO, ID_CARRERA, PROMEDIO, FECHA_NACIMIENTO) "
                         + "VALUES (?, ?, ?, ?, ?)";
    String sqlDomicilio  = "INSERT INTO DOMICILIO (NO_CONTROL, CALLE) VALUES (?, ?)";
    String sqlMateria    = "INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (?, ?)";

    try (Connection con = Conexion.obtenerConexion()) {
        con.setAutoCommit(false);
        try (PreparedStatement psEst = con.prepareStatement(sqlEstudiante, new String[]{"NO_CONTROL"});
             PreparedStatement psDom = con.prepareStatement(sqlDomicilio);
             PreparedStatement psMat = con.prepareStatement(sqlMateria)) {

            psEst.setString(1, alumno.getNombre());
            psEst.setString(2, alumno.getCorreo());
            psEst.setInt(3, alumno.getCarrera().getId());
            psEst.setDouble(4, alumno.getPromedio());
            psEst.setDate(5, new java.sql.Date(alumno.getFechaNacimiento().getTime()));
            psEst.executeUpdate();

            int noControl;
            try (ResultSet rs = psEst.getGeneratedKeys()) {   // el NO_CONTROL que generó Oracle
                rs.next();
                noControl = rs.getInt(1);
            }

            psDom.setInt(1, noControl);
            psDom.setString(2, alumno.getDomicilio().getCalle());
            psDom.executeUpdate();

            for (ItemCatalogo materia : alumno.getMaterias()) {   // un INSERT por materia, reutilizando psMat
                psMat.setInt(1, noControl);
                psMat.setInt(2, materia.getId());
                psMat.executeUpdate();
            }

            con.commit();
            return noControl;
        } catch (SQLException e) {
            con.rollback();
            throw e;
        }
    } catch (SQLException e) {
        throw new AppException(MensajesError.traducir(e), e);
    }
}
```
**Clave:** `prepareStatement(sql, new String[]{"NO_CONTROL"})` + `getGeneratedKeys()` = obtener la IDENTITY recién creada para usarla en las tablas hijas.

### 6.2 Forma B: procedimiento almacenado (práctica C4) ← la que usa el proyecto

```sql
CREATE OR REPLACE PROCEDURE SP_INSERTAR_ALUMNO (
    P_NOMBRE IN VARCHAR2, P_CORREO IN VARCHAR2, P_ID_CARRERA IN NUMBER,
    P_PROMEDIO IN NUMBER, P_FECHA_NACIMIENTO IN DATE, P_CALLE IN VARCHAR2,
    P_MATERIAS IN VARCHAR2,          -- '1,2,3'
    P_NO_CONTROL OUT NUMBER
) AS
BEGIN
    INSERT INTO ESTUDIANTES (NOMBRE, CORREO, ID_CARRERA, PROMEDIO, FECHA_NACIMIENTO)
    VALUES (P_NOMBRE, P_CORREO, P_ID_CARRERA, P_PROMEDIO, P_FECHA_NACIMIENTO)
    RETURNING NO_CONTROL INTO P_NO_CONTROL;                  -- equivalente a getGeneratedKeys

    INSERT INTO DOMICILIO (NO_CONTROL, CALLE) VALUES (P_NO_CONTROL, P_CALLE);

    INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA)   -- parte '1,2,3' en filas
    SELECT P_NO_CONTROL, TO_NUMBER(REGEXP_SUBSTR(P_MATERIAS, '[^,]+', 1, LEVEL))
      FROM DUAL
    CONNECT BY REGEXP_SUBSTR(P_MATERIAS, '[^,]+', 1, LEVEL) IS NOT NULL;

    COMMIT;
EXCEPTION
    WHEN OTHERS THEN ROLLBACK; RAISE;                        -- RAISE: relanza el error a Java
END SP_INSERTAR_ALUMNO;
/
```
Requiere `GRANT CREATE PROCEDURE TO TP_U3_AD;` (como SYS). Sin él: ORA-01031.

```java
String sql = "{call SP_INSERTAR_ALUMNO(?, ?, ?, ?, ?, ?, ?, ?)}";

StringBuilder materias = new StringBuilder();             // [1, 2, 3] → "1,2,3"
for (ItemCatalogo m : alumno.getMaterias()) {
    if (materias.length() > 0) materias.append(",");
    materias.append(m.getId());
}

try (Connection con = Conexion.obtenerConexion();
     CallableStatement cs = con.prepareCall(sql)) {        // prepareCall
    cs.setString(1, alumno.getNombre());
    cs.setString(2, alumno.getCorreo());
    cs.setInt(3, alumno.getCarrera().getId());
    cs.setDouble(4, alumno.getProemdio());
    cs.setDate(5, new java.sql.Date(alumno.getFechaNacimiento().getTime()));
    cs.setString(6, alumno.getDomicilio().getCalle());
    cs.setString(7, materias.toString());
    cs.registerOutParameter(8, Types.INTEGER);             // OUT: hay que registrarlo antes de execute
    cs.execute();
    return cs.getInt(8);                                   // leer el OUT
} catch (SQLException e) {
    throw new AppException(MensajesError.traducir(e), e);
}
```

| | Transacción en Java (C3) | Procedimiento (C4) |
|---|---|---|
| Dónde vive la lógica | En el DAO | En Oracle |
| Obtener el id generado | `getGeneratedKeys()` | `RETURNING ... INTO` + parámetro OUT |
| commit/rollback | `con.commit()` / `con.rollback()` | `COMMIT` / `ROLLBACK` dentro del SP |
| Materias | ciclo `for` con un INSERT por materia | un String `'1,2,3'` que el SP separa |
| Si agregas un campo | cambias el SQL del DAO | cambias el SP **y** el número de `?` en Java |

### 6.3 Vista (VentanaAlta) — patrón
**Leer → Validar → Armar objeto → `try { controller } catch (AppException e) { mensaje + log }` → limpiar.**

```java
try {
    int noControl = controllerAlta.agregarAlumno(nuevoAlumno);
    log.info("Alumno guardado, número de control: {}", noControl);
    JOptionPane.showMessageDialog(this, "Alumno guardado. No. de control: " + noControl,
            "Éxito", JOptionPane.INFORMATION_MESSAGE);
    limpiar();
} catch (AppException e) {
    log.warn("Alta rechazada: {}", e.getMessage());
    JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
}
```

---

## 7. READ — consultas

### 7.1 Catálogos (sin `?`)
```java
String sql = "SELECT ID_CARRERA, NOMBRE_CARRERA FROM CAT_CARRERAS WHERE ESTATUS = 'S' ORDER BY NOMBRE_CARRERA";
try (Connection con = Conexion.obtenerConexion();
     PreparedStatement ps = con.prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {
    while (rs.next()) {
        carreras.add(new ItemCatalogo(rs.getInt("ID_CARRERA"), rs.getString("NOMBRE_CARRERA")));
    }
}
```

### 7.2 Alumnos por carrera (con `?`) → `AlumnoResumen` → tabla
```java
String sql = "SELECT NO_CONTROL, NOMBRE, CORREO, NOMBRE_CARRERA "
           + "FROM ESTUDIANTES JOIN CAT_CARRERAS USING (ID_CARRERA) "
           + "WHERE ID_CARRERA = ? ORDER BY NO_CONTROL";
...
ps.setInt(1, idCarrera);
try (ResultSet rs = ps.executeQuery()) {
    while (rs.next()) {
        lista.add(new AlumnoResumen(rs.getString("NO_CONTROL"), rs.getString("NOMBRE"),
                                    rs.getString("CORREO"), rs.getString("NOMBRE_CARRERA")));
    }
}
```
- `JOIN ... USING (ID_CARRERA)`: une por la columna que se llama igual en las dos tablas. Con `USING`, a esa columna **no** se le pone alias (`e.ID_CARRERA` da error).
- `JOIN ... ON e.ID_CARRERA = c.ID_CARRERA`: forma general; sirve cuando las columnas se llaman distinto.
- En la vista:
```java
DefaultTableModel modelo = new DefaultTableModel(new String[]{"No.Control", "Nombre", "Correo", "Carrera", "Materias"}, 0);
for (AlumnoResumen a : lista) {
    modelo.addRow(new Object[]{a.getNo_control(), a.getNombre(), a.getCorreo(), a.getCarrera(), "Ver"});
}
jTableAlumnos.setModel(modelo);
```

### 7.3 Materias de un alumno (botón "Ver")
```java
String sql = "SELECT ID_MATERIA, m.NOMBRE FROM ESTUDIANTE_MATERIA "
           + "JOIN CAT_MATERIAS m USING (ID_MATERIA) WHERE NO_CONTROL = ? ORDER BY m.NOMBRE";
```
Aquí el alias `m` es opcional (`ESTUDIANTE_MATERIA` no tiene `NOMBRE`), pero acostúmbrate a ponerlo: si un día agregas `JOIN ESTUDIANTES`, que también tiene `NOMBRE`, sin alias da ORA-00918 "columna definida de forma ambigua".

### 7.4 Un alumno completo por número de control (NUEVO — lo necesitan Edición, Baja y BuscarAlumno)
```java
public Alumno consultarPorNoControl(String noControl) throws AppException {
    String sql = "SELECT e.NO_CONTROL, e.NOMBRE, e.CORREO, e.PROMEDIO, e.FECHA_NACIMIENTO, "
               + "       c.ID_CARRERA, c.NOMBRE_CARRERA, d.CALLE "
               + "FROM ESTUDIANTES e "
               + "JOIN CAT_CARRERAS c ON e.ID_CARRERA = c.ID_CARRERA "
               + "LEFT JOIN DOMICILIO d ON e.NO_CONTROL = d.NO_CONTROL "
               + "WHERE e.NO_CONTROL = ?";

    try (Connection con = Conexion.obtenerConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, noControl);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Alumno(
                        rs.getString("NO_CONTROL"),
                        rs.getString("NOMBRE"),
                        rs.getString("CORREO"),
                        new ItemCatalogo(rs.getInt("ID_CARRERA"), rs.getString("NOMBRE_CARRERA")),
                        rs.getDouble("PROMEDIO"),
                        rs.getDate("FECHA_NACIMIENTO"),
                        consultarMaterias(noControl),                 // reutiliza 7.3
                        new Domicilio(rs.getString("CALLE")));
            }
        }
    } catch (SQLException e) {
        throw new AppException(MensajesError.traducir(e), e);
    }
    return null;                                                      // no existe
}
```
- `LEFT JOIN DOMICILIO`: si un alumno no tuviera domicilio, igual sale (con `CALLE` en null). Con `JOIN` normal, desaparecería.
- Antes de llamar a este método, valida en la vista que el texto sea número (`ValidadorAlumno.validarNoControl`), o Oracle da ORA-01722.

---

## 8. UPDATE y DELETE

En el proyecto, **Edición, Baja y BuscarAlumno todavía usan un `ArrayList` en memoria** (`AlumnoController.alumnos`). Por eso no encuentran a los alumnos que están en Oracle. Esto es lo primero que podrían pedirte que completes.

### 8.1 UPDATE — 3 tablas en una transacción
```java
public boolean actualizarAlumno(Alumno alumno) throws AppException {
    String sqlEstudiante = "UPDATE ESTUDIANTES "
                         + "SET NOMBRE = ?, CORREO = ?, ID_CARRERA = ?, PROMEDIO = ?, FECHA_NACIMIENTO = ? "
                         + "WHERE NO_CONTROL = ?";
    String sqlDomicilio  = "UPDATE DOMICILIO SET CALLE = ? WHERE NO_CONTROL = ?";
    String sqlBorrarMat  = "DELETE FROM ESTUDIANTE_MATERIA WHERE NO_CONTROL = ?";
    String sqlInsMat     = "INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (?, ?)";

    try (Connection con = Conexion.obtenerConexion()) {
        con.setAutoCommit(false);
        try (PreparedStatement psEst = con.prepareStatement(sqlEstudiante);
             PreparedStatement psDom = con.prepareStatement(sqlDomicilio);
             PreparedStatement psDel = con.prepareStatement(sqlBorrarMat);
             PreparedStatement psIns = con.prepareStatement(sqlInsMat)) {

            // 1) ESTUDIANTES  (NO_CONTROL solo en el WHERE: es IDENTITY ALWAYS)
            psEst.setString(1, alumno.getNombre());
            psEst.setString(2, alumno.getCorreo());
            psEst.setInt(3, alumno.getCarrera().getId());
            psEst.setDouble(4, alumno.getProemdio());
            psEst.setDate(5, new java.sql.Date(alumno.getFechaNacimiento().getTime()));
            psEst.setString(6, alumno.getNoControl());
            if (psEst.executeUpdate() == 0) {          // no existe ese alumno
                con.rollback();
                return false;
            }

            // 2) DOMICILIO
            psDom.setString(1, alumno.getDomicilio().getCalle());
            psDom.setString(2, alumno.getNoControl());
            psDom.executeUpdate();

            // 3) MATERIAS: borrar todas y volver a insertar las seleccionadas
            psDel.setString(1, alumno.getNoControl());
            psDel.executeUpdate();
            for (ItemCatalogo materia : alumno.getMaterias()) {
                psIns.setString(1, alumno.getNoControl());
                psIns.setInt(2, materia.getId());
                psIns.executeUpdate();
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            con.rollback();
            throw e;
        }
    } catch (SQLException e) {
        throw new AppException(MensajesError.traducir(e), e);
    }
}
```
¿Por qué "borrar e insertar" las materias? Porque es una relación N:M: el usuario pudo quitar unas y agregar otras. Dentro de la transacción es seguro.

### 8.2 DELETE — de las hijas a la padre
```java
public boolean eliminarAlumno(String noControl) throws AppException {
    String sqlMaterias   = "DELETE FROM ESTUDIANTE_MATERIA WHERE NO_CONTROL = ?";
    String sqlDomicilio  = "DELETE FROM DOMICILIO WHERE NO_CONTROL = ?";
    String sqlEstudiante = "DELETE FROM ESTUDIANTES WHERE NO_CONTROL = ?";

    try (Connection con = Conexion.obtenerConexion()) {
        con.setAutoCommit(false);
        try (PreparedStatement ps1 = con.prepareStatement(sqlMaterias);
             PreparedStatement ps2 = con.prepareStatement(sqlDomicilio);
             PreparedStatement ps3 = con.prepareStatement(sqlEstudiante)) {

            ps1.setString(1, noControl);  ps1.executeUpdate();
            ps2.setString(1, noControl);  ps2.executeUpdate();
            ps3.setString(1, noControl);
            int filas = ps3.executeUpdate();

            con.commit();
            return filas > 0;
        } catch (SQLException e) {
            con.rollback();
            throw e;
        }
    } catch (SQLException e) {
        throw new AppException(MensajesError.traducir(e), e);
    }
}
```
Si borras primero `ESTUDIANTES` → **ORA-02292** (tiene registros hijos en `DOMICILIO` y `ESTUDIANTE_MATERIA`).

### 8.3 Alternativa: UPDATE y DELETE con procedimiento (si te piden "hazlo con SP")
```sql
CREATE OR REPLACE PROCEDURE SP_ELIMINAR_ALUMNO (P_NO_CONTROL IN NUMBER, P_FILAS OUT NUMBER) AS
BEGIN
    DELETE FROM ESTUDIANTE_MATERIA WHERE NO_CONTROL = P_NO_CONTROL;
    DELETE FROM DOMICILIO          WHERE NO_CONTROL = P_NO_CONTROL;
    DELETE FROM ESTUDIANTES        WHERE NO_CONTROL = P_NO_CONTROL;
    P_FILAS := SQL%ROWCOUNT;          -- filas del último DELETE (0 = no existía)
    COMMIT;
EXCEPTION
    WHEN OTHERS THEN ROLLBACK; RAISE;
END SP_ELIMINAR_ALUMNO;
/

CREATE OR REPLACE PROCEDURE SP_ACTUALIZAR_ALUMNO (
    P_NO_CONTROL IN NUMBER, P_NOMBRE IN VARCHAR2, P_CORREO IN VARCHAR2, P_ID_CARRERA IN NUMBER,
    P_PROMEDIO IN NUMBER, P_FECHA_NACIMIENTO IN DATE, P_CALLE IN VARCHAR2, P_MATERIAS IN VARCHAR2
) AS
BEGIN
    UPDATE ESTUDIANTES
       SET NOMBRE = P_NOMBRE, CORREO = P_CORREO, ID_CARRERA = P_ID_CARRERA,
           PROMEDIO = P_PROMEDIO, FECHA_NACIMIENTO = P_FECHA_NACIMIENTO
     WHERE NO_CONTROL = P_NO_CONTROL;

    UPDATE DOMICILIO SET CALLE = P_CALLE WHERE NO_CONTROL = P_NO_CONTROL;

    DELETE FROM ESTUDIANTE_MATERIA WHERE NO_CONTROL = P_NO_CONTROL;
    INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA)
    SELECT P_NO_CONTROL, TO_NUMBER(REGEXP_SUBSTR(P_MATERIAS, '[^,]+', 1, LEVEL))
      FROM DUAL CONNECT BY REGEXP_SUBSTR(P_MATERIAS, '[^,]+', 1, LEVEL) IS NOT NULL;

    COMMIT;
EXCEPTION
    WHEN OTHERS THEN ROLLBACK; RAISE;
END SP_ACTUALIZAR_ALUMNO;
/
```
```java
// Java para eliminar con SP
try (Connection con = Conexion.obtenerConexion();
     CallableStatement cs = con.prepareCall("{call SP_ELIMINAR_ALUMNO(?, ?)}")) {
    cs.setInt(1, Integer.parseInt(noControl));
    cs.registerOutParameter(2, Types.INTEGER);
    cs.execute();
    return cs.getInt(2) > 0;
}
```

### 8.4 Controller — cambiar el ArrayList por el DAO
```java
public Alumno consultaPorNoControl(String noControl) throws AppException { return alumnoDao.consultarPorNoControl(noControl); }
public boolean actualizarAlumno(Alumno alumno) throws AppException     { return alumnoDao.actualizarAlumno(alumno); }
public boolean eliminarAlumno(String noControl) throws AppException    { return alumnoDao.eliminarAlumno(noControl); }
```
Borra también `private List<Alumno> alumnos` y `consultarAlumnos()` (la práctica B1 ya lo pedía). El compilador te marcará `VentanaConsulta.jTableAlumnosMouseClicked` y `VentanaBuscarAlumno`: cámbialos para que usen `consultaPorNoControl` / `consultarMaterias`.

### 8.5 Vistas
**Buscar** (VentanaEdicion, VentanaBaja, VentanaBuscarAlumno):
```java
String noControl = jTxt_BuscarNoControl.getText().trim();
String error = ValidadorAlumno.validarNoControl(noControl);       // vacío o no numérico
if (error != null) {
    JOptionPane.showMessageDialog(this, error, "Campo requerido", JOptionPane.WARNING_MESSAGE);
    return;
}
Alumno alumno;
try {
    alumno = controllerEdicion.consultaPorNoControl(noControl);
} catch (AppException e) {
    log.error("Error al buscar al alumno {}", noControl, e);
    JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    return;
}
if (alumno == null) {
    JOptionPane.showMessageDialog(this, "No existe un alumno con ese número de control.");
    return;
}
// llenar campos: setText, seleccionar carrera por id (5.2), materias por id, jDCFechaNac.setDate(...)
jTxt_Calle.setText(alumno.getDomicilio().getCalle());
```

**Guardar edición:**
```java
try {
    if (!controllerEdicion.actualizarAlumno(nuevoAlumno)) {
        JOptionPane.showMessageDialog(this, "No existe un alumno con ese número de control.");
        return;
    }
    log.info("Alumno actualizado: {}", no_control);
    JOptionPane.showMessageDialog(this, "Alumno actualizado correctamente.");
    limpiar();
} catch (AppException e) {
    log.warn("Actualización rechazada para {}: {}", no_control, e.getMessage());
    JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
}
```

**Eliminar:**
```java
int r = JOptionPane.showConfirmDialog(this, "¿Desea dar de baja?", "Baja", JOptionPane.YES_NO_OPTION);
if (r != JOptionPane.YES_OPTION) return;
try {
    if (controllerBaja.eliminarAlumno(numeroControl)) {
        log.info("Alumno eliminado: {}", numeroControl);
        JOptionPane.showMessageDialog(this, "Alumno eliminado correctamente.");
        limpiar();
    } else {
        JOptionPane.showMessageDialog(this, "No existe ese alumno.");
    }
} catch (AppException e) {
    log.error("Error al eliminar a {}", numeroControl, e);
    JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
}
```

---

## 9. Recetas de cambios típicos de examen

Todas siguen el orden **BD → Model → DAO → Controller → Vista → arreglar errores de compilación**.

### 9.1 Checklist "agregar un campo a Alumno"
- [ ] `ALTER TABLE` (y probar un `SELECT` en SQL Developer)
- [ ] Si el alta es con SP: agregar el parámetro al SP **y recorrer los índices de `?`** (el OUT pasa de 8 a 9)
- [ ] `Alumno`: atributo + parámetro en el constructor + getter
- [ ] DAO: INSERT (o SP), `consultarPorNoControl` (SELECT + `rs.getXxx`), UPDATE
- [ ] Si se muestra en la consulta: SELECT de `consultarPorCarrera` + `AlumnoResumen` + columna en el `DefaultTableModel`
- [ ] Vista: componente en Design, leer, validar, armar el objeto, `limpiar()`, llenar al buscar
- [ ] Ctrl+F `new Alumno(` en todo el proyecto y corregir cada uno

### 9.2 Agregar SEXO al alumno (usa `CAT_SEXO`, que ya existe)

**BD**
```sql
ALTER TABLE ESTUDIANTES ADD ID_SEXO CHAR(1);
UPDATE ESTUDIANTES SET ID_SEXO = 'F' WHERE NO_CONTROL = 1;   -- los que ya existen
UPDATE ESTUDIANTES SET ID_SEXO = 'M' WHERE NO_CONTROL = 2;
COMMIT;
ALTER TABLE ESTUDIANTES MODIFY ID_SEXO NOT NULL;              -- NOT NULL hasta que todos tengan valor
ALTER TABLE ESTUDIANTES ADD CONSTRAINT FK_ESTUDIANTES_SEXO
      FOREIGN KEY (ID_SEXO) REFERENCES CAT_SEXO (ID_SEXO);
```
(Si haces `ADD ID_SEXO CHAR(1) NOT NULL` directo con filas existentes → ORA-01758.)

**Model.** El id es `CHAR(1)` (`'F'`, `'M'`): **`ItemCatalogo` no sirve** porque su id es `int`. Hay dos opciones:
- (a) Clase nueva:
```java
public class Sexo {
    private final String id;            // "F" / "M"
    private final String descripcion;
    public Sexo(String id, String descripcion) { this.id = id; this.descripcion = descripcion; }
    public String getId() { return id; }
    public String getDescripcion() { return descripcion; }
    @Override public String toString() { return descripcion; }
}
```
- (b) Dos `JRadioButton` (Femenino/Masculino) en un `ButtonGroup`, y guardar un `String`:
```java
String sexo = jRbFemenino.isSelected() ? "F" : jRbMasculino.isSelected() ? "M" : null;
if (sexo == null) { JOptionPane.showMessageDialog(this, "Seleccione el sexo"); return; }
```

`Alumno`: agrega `private Sexo sexo;` (o `String idSexo`) al constructor y un getter.

**DAO catálogo** (si usas combo)
```java
public List<Sexo> obtenerSexos() throws AppException {
    List<Sexo> lista = new ArrayList<>();
    String sql = "SELECT ID_SEXO, DESCRIPCION FROM CAT_SEXO ORDER BY DESCRIPCION";
    try (Connection con = Conexion.obtenerConexion();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            lista.add(new Sexo(rs.getString("ID_SEXO"), rs.getString("DESCRIPCION")));
        }
    } catch (SQLException e) {
        throw new AppException(MensajesError.traducir(e), e);
    }
    return lista;
}
```
`CatalogoController.obtenerSexos()`: agrega `new Sexo("", "Seleccione")` al inicio, como se hace con las carreras.

**Alta con SP**
```sql
-- agregar  P_ID_SEXO IN CHAR  antes del OUT, y en el INSERT:
INSERT INTO ESTUDIANTES (NOMBRE, CORREO, ID_CARRERA, PROMEDIO, FECHA_NACIMIENTO, ID_SEXO)
VALUES (P_NOMBRE, P_CORREO, P_ID_CARRERA, P_PROMEDIO, P_FECHA_NACIMIENTO, P_ID_SEXO)
RETURNING NO_CONTROL INTO P_NO_CONTROL;
```
```java
String sql = "{call SP_INSERTAR_ALUMNO(?, ?, ?, ?, ?, ?, ?, ?, ?)}";   // ahora 9
...
cs.setString(8, alumno.getSexo().getId());
cs.registerOutParameter(9, Types.INTEGER);                             // el OUT se recorre
cs.execute();
return cs.getInt(9);
```
Si el número de `?` no coincide con el SP: **PLS-00306** "número o tipos de argumentos erróneos".

**Consultar / editar:** agrega `e.ID_SEXO` al SELECT (o un `JOIN CAT_SEXO s ON e.ID_SEXO = s.ID_SEXO` para traer la `DESCRIPCION`) y `ID_SEXO = ?` al UPDATE.

### 9.3 Agregar un campo a DOMICILIO (p. ej. COLONIA o TELEFONO)
```sql
ALTER TABLE DOMICILIO ADD COLONIA VARCHAR2(80);
```
- `Domicilio`: `private final String colonia;` + constructor `(calle, colonia)` + getter → corrige cada `new Domicilio(`.
- SP / INSERT: `INSERT INTO DOMICILIO (NO_CONTROL, CALLE, COLONIA) VALUES (?, ?, ?)` (si es SP, un `?` más).
- UPDATE: `UPDATE DOMICILIO SET CALLE = ?, COLONIA = ? WHERE NO_CONTROL = ?`.
- SELECT por número de control: `d.CALLE, d.COLONIA` → `new Domicilio(rs.getString("CALLE"), rs.getString("COLONIA"))`.
- Vista: `jTxt_Colonia` (leer, validar, limpiar, llenar al buscar).

### 9.4 Baja lógica en lugar de física
```sql
ALTER TABLE ESTUDIANTES ADD ESTATUS CHAR(1) DEFAULT 'S' NOT NULL;     -- con DEFAULT sí se puede NOT NULL directo
ALTER TABLE ESTUDIANTES ADD CONSTRAINT CK_ESTUDIANTES_ESTATUS CHECK (ESTATUS IN ('S','N'));
```
```java
public boolean darDeBaja(String noControl) throws AppException {
    String sql = "UPDATE ESTUDIANTES SET ESTATUS = 'N' WHERE NO_CONTROL = ? AND ESTATUS = 'S'";
    try (Connection con = Conexion.obtenerConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, noControl);
        return ps.executeUpdate() > 0;                   // 0 = no existe o ya estaba dado de baja
    } catch (SQLException e) {
        throw new AppException(MensajesError.traducir(e), e);
    }
}
```
Agrega `AND ESTATUS = 'S'` a **todas** las consultas de alumnos (`consultarPorCarrera`, `consultarPorNoControl`). Sin transacción: es una sola sentencia y no toca a las hijas.
Extra: "Reactivar" = lo mismo con `SET ESTATUS = 'S'`.

### 9.5 "Todas las carreras" en la consulta
Controller: agrega `new ItemCatalogo(-1, "Todas las carreras")` (o usa el índice 0). En el DAO:
```java
String sql = "SELECT NO_CONTROL, NOMBRE, CORREO, NOMBRE_CARRERA "
           + "FROM ESTUDIANTES JOIN CAT_CARRERAS USING (ID_CARRERA) "
           + (idCarrera > 0 ? "WHERE ID_CARRERA = ? " : "")
           + "ORDER BY NO_CONTROL";
...
if (idCarrera > 0) ps.setInt(1, idCarrera);
```
Ajusta también la validación del botón Buscar (que ya no rechace esa opción).

### 9.6 Buscar por nombre (LIKE)
```java
String sql = "SELECT NO_CONTROL, NOMBRE, CORREO, NOMBRE_CARRERA "
           + "FROM ESTUDIANTES JOIN CAT_CARRERAS USING (ID_CARRERA) "
           + "WHERE UPPER(NOMBRE) LIKE ? ORDER BY NOMBRE";
...
ps.setString(1, "%" + texto.toUpperCase() + "%");     // los % van en el VALOR, no en el SQL
```
Reutiliza `AlumnoResumen` y `cargarTabla` (por ejemplo, crea un `cargarTabla(List<AlumnoResumen> lista)` que solo pinte).

### 9.7 Agregar columnas a la tabla de consulta (p. ej. PROMEDIO)
1. SELECT: `..., PROMEDIO, ...`
2. `AlumnoResumen`: `private final double promedio;` + constructor + getter
3. DAO: `rs.getDouble("PROMEDIO")`
4. Vista: `"Promedio"` en `columnas[]` y `a.getPromedio()` en la fila. Ojo: si la columna "Materias" cambia de posición, revisa los índices `getValueAt(row, 0)` del botón "Ver".

### 9.8 Filtros con condición numérica / rango
```java
"... WHERE PROMEDIO >= ? ORDER BY PROMEDIO DESC"          → ps.setDouble(1, minimo);
"... WHERE FECHA_NACIMIENTO BETWEEN ? AND ?"              → ps.setDate(1, ...); ps.setDate(2, ...);
```

### 9.9 Conteos y agregados
```java
String sql = "SELECT NOMBRE_CARRERA, COUNT(*) AS TOTAL, ROUND(AVG(PROMEDIO), 2) AS PROM "
           + "FROM ESTUDIANTES JOIN CAT_CARRERAS USING (ID_CARRERA) "
           + "GROUP BY NOMBRE_CARRERA ORDER BY NOMBRE_CARRERA";
// rs.getString("NOMBRE_CARRERA"), rs.getInt("TOTAL"), rs.getDouble("PROM")
```
Un solo número: `SELECT COUNT(*) FROM ESTUDIANTES WHERE ID_CARRERA = ?` → `if (rs.next()) total = rs.getInt(1);`

### 9.10 CRUD de un catálogo (p. ej. administrar carreras)
```java
// Alta (ID_CARRERA es IDENTITY, ESTATUS y FECHA_CREACION tienen DEFAULT)
"INSERT INTO CAT_CARRERAS (NOMBRE_CARRERA) VALUES (?)"
// Renombrar
"UPDATE CAT_CARRERAS SET NOMBRE_CARRERA = ? WHERE ID_CARRERA = ?"
// Desactivar (no se borra porque ESTUDIANTES la referencia → ORA-02292)
"UPDATE CAT_CARRERAS SET ESTATUS = 'N' WHERE ID_CARRERA = ?"
```
Nombre repetido → ORA-00001 con `UQ_CAT_CARRERA_NOMBRE` (agrega el mensaje en `MensajesError`).

### 9.11 Agregar una materia a un alumno sin editar todo
```java
"INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (?, ?)"   // ORA-00001 si ya la tiene
"DELETE FROM ESTUDIANTE_MATERIA WHERE NO_CONTROL = ? AND ID_MATERIA = ?"  // quitar una
```

### 9.12 Nueva validación
- En la vista, antes de armar el objeto: `if (...) { JOptionPane...; return; }`
- O en la BD, con un CHECK (se traduce con `case 2290` en `MensajesError`):
```sql
ALTER TABLE ESTUDIANTES ADD CONSTRAINT CK_ESTUDIANTES_NOMBRE CHECK (LENGTH(NOMBRE) >= 3);
```
- `ValidadorAlumno` es una **librería aparte** (jar). Si la modificas, tienes que recompilarla e instalarla (Clean and Build en ese proyecto) antes de que el proyecto principal vea el cambio. En el examen es más rápido validar directo en la vista.

### 9.13 Agregar una ventana nueva
1. New → JFrame Form en `views`.
2. Constructor que reciba el controller: `public VentanaX(AlumnoController controller) { initComponents(); this.controller = controller; ... }`
3. En `VentanaHome`: un `JMenuItem` → doble clic → `new VentanaX(controllerGeneral).setVisible(true); this.dispose();`
4. Botón Regresar: `new VentanaHome(controller).setVisible(true); this.dispose();`

### 9.14 Exportar la consulta a PDF (OpenPDF ya está en el pom)
Arregla `ControllerPDF`: que reciba `List<AlumnoResumen>`, que use `PdfPTable(4)` y que agregue **4 celdas por alumno** (no_control, nombre, correo, carrera). En la vista, llámalo con la misma lista de `consultarPorCarrera`.

---

## 10. Hilos (SwingWorker)

| Hilo | Nombre | Qué hace |
|---|---|---|
| main | `main` | `Main.main()`, configura FlatLaf y termina |
| EDT | `AWT-EventQueue-0` | Pinta la interfaz y ejecuta **todos** los `ActionPerformed` |
| Worker | `SwingWorker-pool-1-thread-1` | Trabajo lento (BD) sin congelar la ventana |

Las dos reglas: (1) nada lento en el EDT; (2) los componentes solo se tocan desde el EDT.

Solo `VentanaConsulta.cargarCatalogos()` usa un worker:
```java
SwingWorker<List<ItemCatalogo>, Void> worker = new SwingWorker<>() {
    @Override protected List<ItemCatalogo> doInBackground() throws AppException {
        return new CatalogoController().obtenerCarreras();       // otro hilo: BD, sin tocar componentes
    }
    @Override protected void done() {                            // EDT: ya se puede tocar el combo
        try {
            List<ItemCatalogo> carreras = get();
            jCbFiltroCarrera.setModel(new DefaultComboBoxModel<>(carreras.toArray(new ItemCatalogo[0])));
            jCbFiltroCarrera.setEnabled(true);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            Throwable causa = e.getCause();                      // la AppException real
            JOptionPane.showMessageDialog(VentanaConsulta.this, causa.getMessage());
        }
    }
};
worker.execute();
```
- `EventQueue.invokeLater` / `SwingUtilities.invokeLater`: "ejecuta esto en el EDT cuando puedas" (en `Main` y en el mensaje de error de `VentanaAlta`).
- `Thread.sleep(4000)` comentado en `CatalogoDAO`: descoméntalo para ver la diferencia entre Consulta (abre al instante con "Cargando...") y Alta (tarda 4 s en abrir).
- El log muestra `[Thread-0]`: una versión anterior usaba `new Thread(...)` a mano antes del SwingWorker.

---

## 11. Errores frecuentes y cómo diagnosticarlos

### 11.1 Oracle (los ves en el log, en la causa de la `AppException`)
| Código | Significado | Causa típica en este proyecto |
|---|---|---|
| ORA-00001 | Valor único duplicado | correo repetido, materia repetida al alumno |
| ORA-00904 | Identificador no válido | columna mal escrita en el SQL, o columna nueva que no agregaste con ALTER |
| ORA-00917 / 00933 | Falta coma / comando mal terminado | **espacio faltante al concatenar Strings**: `"...CORREO" + "FROM..."` → `CORREOFROM` |
| ORA-00918 | Columna ambigua | `NOMBRE` existe en las dos tablas del JOIN: usa alias |
| ORA-00942 | La tabla o vista no existe | tabla mal escrita o usuario equivocado en `Conexion` |
| ORA-01017 | Usuario/contraseña inválidos | `Conexion` |
| ORA-01031 | Privilegios insuficientes | falta `GRANT CREATE PROCEDURE` |
| ORA-01400 | NOT NULL | mandaste null (p. ej. calle vacía o fecha nula) |
| ORA-01722 | Número no válido | `NO_CONTROL` con letras, o `'1,2'` donde se esperaba un número |
| ORA-01758 | No se puede agregar NOT NULL a una tabla con datos | usa DEFAULT o llena primero (9.2) |
| ORA-02290 | CHECK violado | promedio fuera de 0–10, correo con formato inválido |
| ORA-02291 | FK: el padre no existe | `ID_CARRERA` = 0 (el "Seleccione") o un id que no existe |
| ORA-02292 | FK: tiene hijos | borraste `ESTUDIANTES` antes que `DOMICILIO`/`ESTUDIANTE_MATERIA` |
| ORA-12899 | Valor demasiado grande | texto de más de 80 caracteres |
| ORA-32795 / 32796 | No se puede insertar/actualizar una IDENTITY ALWAYS | pusiste `NO_CONTROL` en el INSERT o en el SET |
| ORA-12541 / 12514 | No hay listener / servicio desconocido | Oracle apagado o servicio mal escrito en la URL (`orcl19c`) |
| PLS-00306 | Número/tipo de argumentos erróneo | los `?` de `{call ...}` no coinciden con el SP |

### 11.2 JDBC / Java
| Mensaje | Causa |
|---|---|
| "Nombre de columna no válido" (en `rs.getXxx("X")`) | `X` no está en el SELECT (o tiene alias distinto) |
| "Índice de columna no válido" | `setXxx(n, ...)` con un `n` mayor al número de `?`, o empezaste en 0 |
| "Falta el parámetro IN o OUT en el índice: n" | te faltó un `setXxx` o el `registerOutParameter` |
| "Conjunto de resultados agotado" / "operación no permitida" | hiciste `rs.getXxx` sin `rs.next()` |
| `NumberFormatException` | `parseInt`/`parseDouble` con texto no numérico |
| `NullPointerException` en `getFechaNacimiento().getTime()` | fecha no seleccionada: valida `fechaNac == null` |
| `ClassCastException` en `(ItemCatalogo) getSelectedItem()` | el combo tiene Strings: falta Type Parameters / el modelo se llenó con `String[]` |
| "unreported exception AppException" | llamaste a un método con `throws AppException` sin try/catch |
| "constructor Alumno in class Alumno cannot be applied" | cambiaste el constructor: corrige cada `new Alumno(` |
| `ClassNotFoundException oracle.jdbc...` / "No suitable driver" | falta `ojdbc11` en el pom o Maven no descargó (Clean and Build) |

### 11.3 Método para depurar en el examen
1. Lee el **log** (`logs/crud-alumnos.log` o la consola): el `Caused by: java.sql.SQLException: ORA-xxxxx` dice exactamente qué pasó.
2. Copia el SQL del DAO a SQL Developer, cambia los `?` por valores y ejecútalo. Si falla ahí, el problema es el SQL, no Java.
3. Cuenta los `?` y compáralos con los `setXxx` (1, 2, 3... en orden).
4. ¿Hiciste `COMMIT` en SQL Developer? Si no, Java no ve los datos que insertaste ahí.
5. Si la BD quedó sucia: ejecuta `C2 - Restaurar Datos`.

---

## 12. Fallas que ya tiene el proyecto

Sirven como ejercicios de "encuentra y corrige":

| # | Dónde | Problema | Corrección |
|---|---|---|---|
| 1 | `AlumnoController`, `VentanaEdicion`, `VentanaBaja`, `VentanaBuscarAlumno`, `VentanaConsulta.jTableAlumnosMouseClicked` | Usan el `ArrayList` en memoria, no la BD | Sección 8 |
| 2 | `VentanaAlta` | `log.info("...: {}")` sin argumento → en el log sale `{}` literal | `log.info("...: {}", altaEstudiante)` |
| 3 | `VentanaAlta` | `catch (Exception e)` muestra "Error." y se pierde el mensaje traducido | `catch (AppException e)` + `e.getMessage()` |
| 4 | `VentanaAlta` / `VentanaEdicion` | Mensaje "rango (0-100)", pero el rango es 0–10 | Corregir el texto |
| 5 | `VentanaEdicion` | No valida que la calle no esté vacía (el alta sí) → ORA-01400 | Agregar la validación |
| 6 | `VentanaBaja` | No valida el número de control antes de eliminar | Sección 8.5 |
| 7 | `VentanaBaja` | No llena `jDCFechaNac` al buscar (la Edición sí) | `jDCFechaNac.setDate(...)` si la ventana lo tiene |
| 8 | `VentanaEdicion` / `VentanaBaja` `cargarCatalogos` | Sin try/catch: si falla la BD, la ventana no abre y no muestra mensaje | try/catch como en `VentanaAlta` |
| 9 | `VentanaHome` | Atrapa la `AppException` con `System.getLogger(...)` y hace `dispose()` aunque falle → la app se queda sin ventanas | Usar `log.error` + `JOptionPane` y no hacer `dispose` si falla |
| 10 | `VentanaConsulta` | `if (fila >= 0 \|\| columna != 5)` debería ser `&&` | Corregir o quitar (el botón "Ver" ya consulta la BD) |
| 11 | `ControllerPDF` | 4 columnas pero 2 celdas por fila; recibe `Alumno` | Receta 9.14 |
| 12 | `Alumno.getProemdio()` | Error de dedo | Renombrar a `getPromedio()` (Refactor → Rename) |
| 13 | `pom.xml` | `exec.mainClass` apunta a una clase que no existe | `app.Main` |
| 14 | `CatalogoDAO` | `System.out.println` del hilo en un DAO | Quitarlo o cambiarlo a `log.debug` |

---

## 13. Preguntas teóricas

1. ¿Qué responsabilidad tiene cada capa del MVC? ¿Qué no debe hacer el DAO?
2. Explica el flujo de una excepción desde Oracle hasta la ventana. ¿Quién hace `throw`, quién `throws` y quién `catch`?
3. ¿Por qué `AppException` extiende `Exception` y no `RuntimeException`? ¿Qué cambia?
4. ¿Qué recibe `AppException` en su constructor y para qué sirve cada parámetro?
5. ¿Qué método de `SQLException` usa `MensajesError` y cómo distingue el correo duplicado del número de control duplicado?
6. `executeQuery` vs `executeUpdate` vs `execute`.
7. ¿Por qué `PreparedStatement` y no concatenar? ¿Desde qué número se cuentan los `?`?
8. ¿Por qué con parámetros el `ResultSet` va en un try anidado?
9. `while (rs.next())` vs `if (rs.next())`.
10. ¿Qué es una transacción? ¿Para qué sirven `setAutoCommit(false)`, `commit` y `rollback`? ¿Por qué el alta necesita una?
11. ¿Cómo se obtiene el `NO_CONTROL` generado? (dos formas: `getGeneratedKeys` / `RETURNING INTO` + OUT)
12. `PreparedStatement` vs `CallableStatement`. ¿Qué es un parámetro OUT y qué hay que hacer antes de `execute()`?
13. ¿Por qué al eliminar se borra primero en `ESTUDIANTE_MATERIA` y `DOMICILIO`? ¿Qué error da si no?
14. `GENERATED ALWAYS` vs `GENERATED BY DEFAULT`.
15. ¿Qué hace `toString()` en `ItemCatalogo` y por qué el combo muestra el nombre?
16. ¿Para qué sirve el registro "Seleccione una carrera" con id 0?
17. ¿Por qué `Alumno` no tiene setters?
18. ¿Cómo conviertes `java.util.Date` a `java.sql.Date`?
19. Niveles de log; ¿qué hace `{}`? ¿Qué pasa si el último argumento es una excepción?
20. ¿Para qué sirve `SwingWorker`? ¿En qué hilo corren `doInBackground` y `done`?
21. ¿Qué es `JOIN ... USING` y en qué se diferencia de `JOIN ... ON`? ¿Para qué un `LEFT JOIN`?
22. ¿Por qué el SP recibe las materias como `'1,2,3'`?

---

## 14. Simulacro de examen

Tiempo sugerido: 2 horas. Antes de empezar, ejecuta `C2 - Restaurar Datos`.

**Parte 1 – Completar el CRUD (40 min)**
1. Implementa `consultarPorNoControl`, `actualizarAlumno` y `eliminarAlumno` en el DAO (sección 8).
2. Conecta Edición, Baja y BuscarAlumno a la BD.
3. Prueba: busca a Maria (1), cámbiale la calle y una materia, y verifica en SQL Developer:
   ```sql
   SELECT * FROM DOMICILIO WHERE NO_CONTROL = 1;
   SELECT * FROM ESTUDIANTE_MATERIA WHERE NO_CONTROL = 1;
   ```
4. Elimina a Carlos (2) y verifica que no quede nada suyo en las 3 tablas.

**Parte 2 – Agregar un campo (40 min)**
5. Agrega el sexo del alumno (receta 9.2) en el alta, la edición y la consulta.

**Parte 3 – Nueva funcionalidad (25 min)**
6. Agrega a la consulta la opción "Todas las carreras" (9.5) y una columna "Promedio" (9.7).

**Parte 4 – Manejo de errores (15 min)**
7. Agrega a `MensajesError` los casos 2291, 2292 y el mensaje específico de `CK_ESTUDIANTES_PROMEDIO`.
8. Provoca cada uno a propósito y verifica que se vea el mensaje amable en pantalla y la causa técnica en el log.
9. Corrige las fallas 2, 3 y 4 de la sección 12.

**Autoevaluación**
- [ ] Ninguna consulta usa el `ArrayList`.
- [ ] Toda operación con varias tablas está en una transacción o en un SP.
- [ ] Ningún DAO tiene `JOptionPane`; ninguna vista tiene SQL.
- [ ] Toda llamada al controller en la vista está en `try/catch (AppException)`.
- [ ] Cada `log` con `{}` tiene su argumento.
- [ ] Después de cada operación, lo verificaste en SQL Developer.
