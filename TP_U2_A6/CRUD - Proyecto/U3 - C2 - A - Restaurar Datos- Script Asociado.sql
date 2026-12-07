
--======================================================================
------------------ 1.- Restaurar Datos para pruebas --------------------
--======================================================================

-- 1) Borrar los datos, de las tablas hijas a la padre
CONN TP_U3_AD/123
DELETE FROM ESTUDIANTE_MATERIA;
DELETE FROM DOMICILIO;
DELETE FROM ESTUDIANTES;
COMMIT;


-- 2) Reiniciar el IDENTITY de NO_CONTROL en 1
ALTER TABLE ESTUDIANTES
MODIFY (NO_CONTROL GENERATED ALWAYS AS IDENTITY (RESTART START WITH 1));


-- 3) Ingresar datos escenario pruebas consulta
INSERT INTO ESTUDIANTES (NOMBRE, CORREO, ID_CARRERA, PROMEDIO, FECHA_NACIMIENTO)
VALUES ('Maria', 'maria@correo.mx', 2, 9.20, DATE '2004-03-15');
INSERT INTO DOMICILIO (NO_CONTROL, CALLE) VALUES (1, 'Av. Hidalgo');
INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (1, 1);
INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (1, 2);
INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (1, 3);

INSERT INTO ESTUDIANTES (NOMBRE, CORREO, ID_CARRERA, PROMEDIO, FECHA_NACIMIENTO)
VALUES ('Carlos', 'carlos@correo.mx', 3, 8.70, DATE '2003-11-02');
INSERT INTO DOMICILIO (NO_CONTROL, CALLE) VALUES (2, 'Calle Morelos');
INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (2, 1);
INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (2, 4);

COMMIT;




--- 4) Verificación
SELECT NO_CONTROL, NOMBRE 
  FROM ESTUDIANTES 
 ORDER BY NO_CONTROL; 


--======================================================================
---------------------------------------------------- -------------------
--======================================================================