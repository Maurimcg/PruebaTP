
--======================================================================
------------------- 1.- Datos de prueba (2 estudiantes) ----------------
--======================================================================


-- Estudiante 1 (Sistemas Computacionales)
INSERT INTO ESTUDIANTES (NOMBRE, CORREO, ID_CARRERA, PROMEDIO, FECHA_NACIMIENTO) 
VALUES ('Maria', 'maria@correo.mx', 2, 9.20, DATE '2004-03-15');
INSERT INTO DOMICILIO (NO_CONTROL, CALLE) VALUES (1, 'Av. Hidalgo');
INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (1, 1);
INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (1, 2);
INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (1, 3);

-- Estudiante 2 (TICS)
INSERT INTO ESTUDIANTES (NOMBRE, CORREO, ID_CARRERA, PROMEDIO, FECHA_NACIMIENTO) 
VALUES ('Carlos', 'carlos@correo.mx', 3, 8.70, DATE '2003-11-02');
INSERT INTO DOMICILIO (NO_CONTROL, CALLE) VALUES (2, 'Calle Morelos');
INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (2, 1);
INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (2, 4);

COMMIT;


--======================================================================
----------------------- 1.- Consulta de Información  -------------------
--======================================================================

COLUMN NO_CONTROL     FORMAT 999
COLUMN NOMBRE         FORMAT A15
COLUMN CORREO         FORMAT A20
COLUMN NOMBRE_CARRERA FORMAT A20

SELECT NO_CONTROL
      ,NOMBRE
      ,CORREO
      ,NOMBRE_CARRERA
  FROM ESTUDIANTES
  JOIN CAT_CARRERAS
 USING (ID_CARRERA)
 WHERE ID_CARRERA = 2
 ORDER BY NO_CONTROL;
 
 
SELECT ID_MATERIA
      ,m.NOMBRE
  FROM ESTUDIANTE_MATERIA em
  JOIN CAT_MATERIAS m 
 USING (ID_MATERIA)
 WHERE NO_CONTROL = 1
ORDER BY m.NOMBRE; 



--======================================================================
--======================================================================

