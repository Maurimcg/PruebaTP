
--======================================================================
------------ 0.- Permisos para el usuario BD - TP_U3_AD  ---------------
--======================================================================

CONN SYS/ORACLE AS SYSDBA
GRANT CREATE PROCEDURE TO TP_U3_AD;


--======================================================================
------------ 1.- Insert - Procedimiento Almacenado  --------------------
--======================================================================
CONN TP_U3_AD/123

DROP PROCEDURE SP_INSERTAR_ALUMNO;

CREATE OR REPLACE PROCEDURE SP_INSERTAR_ALUMNO (P_NOMBRE            IN  VARCHAR2,
												P_CORREO            IN  VARCHAR2,
												P_ID_CARRERA        IN  NUMBER,
												P_PROMEDIO          IN  NUMBER,
												P_FECHA_NACIMIENTO  IN  DATE,
												P_CALLE             IN  VARCHAR2,
												P_MATERIAS          IN  VARCHAR2,    
												P_NO_CONTROL        OUT NUMBER     
) 
AS
BEGIN
    -- 1) ESTUDIANTES: 
    INSERT INTO ESTUDIANTES (NOMBRE, CORREO, ID_CARRERA, PROMEDIO, FECHA_NACIMIENTO)
    VALUES (P_NOMBRE, P_CORREO, P_ID_CARRERA, P_PROMEDIO, P_FECHA_NACIMIENTO)
    RETURNING NO_CONTROL INTO P_NO_CONTROL;

    -- 2) DOMICILIO
    INSERT INTO DOMICILIO (NO_CONTROL, CALLE)
    VALUES (P_NO_CONTROL, P_CALLE);

    -- 3) ESTUDIANTE_MATERIA
    INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA)
    SELECT P_NO_CONTROL, TO_NUMBER(REGEXP_SUBSTR(P_MATERIAS, '[^,]+', 1, LEVEL))
      FROM DUAL
    CONNECT BY REGEXP_SUBSTR(P_MATERIAS, '[^,]+', 1, LEVEL) IS NOT NULL;

    COMMIT; 
	
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;          
        RAISE;     
END SP_INSERTAR_ALUMNO;
/



--======================================================================
---------------------- 3.- Crear el DAO - AlumnoDAO  -------------------
--====================================================================== 

public int insertar(Alumno alumno) throws AppException {

  
    String sql = "{call SP_INSERTAR_ALUMNO(?, ?, ?, ?, ?, ?, ?, ?)}";


    StringBuilder materias = new StringBuilder();
    for (ItemCatalogo materia : alumno.getMaterias()) {
        if (materias.length() > 0) {
            materias.append(",");
        }
        materias.append(materia.getId());
    }

   
    try (Connection con = Conexion.obtenerConexion();
         CallableStatement cs = con.prepareCall(sql)) {

        
        cs.setString(1, alumno.getNombre());
        cs.setString(2, alumno.getCorreo());
        cs.setInt(3, alumno.getCarrera().getId());
        cs.setDouble(4, alumno.getPromedio());
        cs.setDate(5, new java.sql.Date(alumno.getFechaNacimiento().getTime()));
        cs.setString(6, alumno.getDomicilio().getCalle());
        cs.setString(7, materias.toString());

        
        cs.registerOutParameter(8, Types.INTEGER);

        cs.execute();

        return cs.getInt(8);  

    } catch (SQLException e) {

        throw new AppException(MensajesError.traducir(e), e);
    }
}


--====================================================================== 
--====================================================================== 
