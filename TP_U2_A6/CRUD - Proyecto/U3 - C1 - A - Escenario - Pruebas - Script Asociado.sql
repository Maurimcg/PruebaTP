
--======================================================================
------------------------- 1.- Contexto de INSERT -----------------------
--======================================================================


--------------------------------1.- Ejemplo A:
CREATE TABLE PRUEBA_CAT (
ID       NUMBER(3),
NOMBRE   VARCHAR2(30) NOT NULL,
ESTATUS  CHAR(1) NOT NULL,
CONSTRAINT PK_PRUEBA_CAT PRIMARY KEY (ID)
);

INSERT INTO PRUEBA_CAT (ID, NOMBRE, ESTATUS) VALUES (1, 'Redes', 'S');
INSERT INTO PRUEBA_CAT (ID, NOMBRE, ESTATUS) VALUES (2, 'Bases de Datos', 'S');
INSERT INTO PRUEBA_CAT (ID, NOMBRE, ESTATUS) VALUES (3, 'Programacion', 'N');
COMMIT;

SELECT * FROM PRUEBA_CAT;




------------------------------------2.- Ejemplo B:
DROP TABLE PRUEBA_CAT PURGE;

CREATE TABLE PRUEBA_CAT (
ID       NUMBER(3) GENERATED ALWAYS AS IDENTITY,
NOMBRE   VARCHAR2(30) NOT NULL,
ESTATUS  CHAR(1) DEFAULT 'S' NOT NULL,
CONSTRAINT PK_PRUEBA_CAT PRIMARY KEY (ID)
);

INSERT INTO PRUEBA_CAT (NOMBRE) VALUES ('Redes');
INSERT INTO PRUEBA_CAT (NOMBRE) VALUES ('Bases de Datos');
INSERT INTO PRUEBA_CAT (NOMBRE, ESTATUS) VALUES ('Programacion', 'N');
COMMIT;

SELECT * FROM PRUEBA_CAT;





--======================================================================
---------------------------------------------------- -------------------
--======================================================================
Por lo anterior, ahora se debe de tomar el script actualizado
  




--======================================================================
--======================================================================

