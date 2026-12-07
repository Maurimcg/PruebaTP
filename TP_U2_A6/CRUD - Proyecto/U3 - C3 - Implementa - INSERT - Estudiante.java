
		

			
--======================================================================
---------------------- 1.- Crear el DAO - AlumnoDAO  -------------------
--====================================================================== 	
package database;

import exception.AppException;
import exception.MensajesError;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Alumno;
import model.ItemCatalogo;

public class AlumnoDAO {

//---------------------------------------------- --------------------------------------	
	public int insertar(Alumno alumno) throws AppException {

		String sqlEstudiante = "INSERT INTO ESTUDIANTES "
				+ "(NOMBRE, CORREO, ID_CARRERA, PROMEDIO, FECHA_NACIMIENTO) "
				+ "VALUES (?, ?, ?, ?, ?)";
		String sqlDomicilio = "INSERT INTO DOMICILIO (NO_CONTROL, CALLE) VALUES (?, ?)";
		String sqlMateria = "INSERT INTO ESTUDIANTE_MATERIA (NO_CONTROL, ID_MATERIA) VALUES (?, ?)";

		try (Connection con = Conexion.obtenerConexion()) {

			con.setAutoCommit(false);   

			
			try (PreparedStatement psEst = con.prepareStatement(sqlEstudiante, new String[]{"NO_CONTROL"});
				 PreparedStatement psDom = con.prepareStatement(sqlDomicilio);
				 PreparedStatement psMat = con.prepareStatement(sqlMateria)) {


				// NOMBRE, CORREO, ID_CARRERA, PROMEDIO, FECHA_NACIMIENTO
				//    1       2         3          4            5
				psEst.setString(1, alumno.getNombre());
				psEst.setString(2, alumno.getCorreo());
				psEst.setInt(3, alumno.getCarrera().getId());
				psEst.setDouble(4, alumno.getPromedio());

				psEst.setDate(5, new java.sql.Date(alumno.getFechaNacimiento().getTime()));
				psEst.executeUpdate();


				int noControl;
				try (ResultSet rs = psEst.getGeneratedKeys()) {
					rs.next();
					noControl = rs.getInt(1);      
				}

				// 2) DOMICILIO
				psDom.setInt(1, noControl);
				psDom.setString(2, alumno.getDomicilio().getCalle());
				psDom.executeUpdate();

				// 3) ESTUDIANTE_MATERIA
				for (ItemCatalogo materia : alumno.getMaterias()) {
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
	
	
//---------------------------------------------- --------------------------------------	
}



--======================================================================
---------------------- 2.- Actualizar - AlumnoController  --------------
--====================================================================== 

/*----*/ 




--======================================================================
---------------------- 3.- Actualizar - VentanaAlta   ------------------
--====================================================================== 

Ejercicio de laboratorio.




--====================================================================== 
--====================================================================== 

