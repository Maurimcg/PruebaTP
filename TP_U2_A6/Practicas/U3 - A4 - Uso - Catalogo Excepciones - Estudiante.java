Instrucciones:
 Realice cada uno de los siguientes cambios en su aplicación
	
--======================================================================
-------------------- Crear entorno para Excepciones --------------------
--======================================================================
 1.- Crear paquete exception
 2.- Crear clase AppException y colocar el siguiente código:
 
	package exception;

	public class AppException extends Exception {

		public AppException(String mensaje, Throwable causa) {
			super(mensaje, causa);
		}

		public AppException(String mensaje) {
			super(mensaje);
		}
	} 

					 
--======================================================================
---------------- Crear entorno para Traducir Excepciones ---------------
--====================================================================== 

Paso 1.- En el mismo paquete de excepcion, crear la clase MensajesError	

package exception;

import java.sql.SQLException;

public class MensajesError {

    public static String traducir(Exception e) {
        if (e instanceof SQLException) { 
            SQLException sqlEx = (SQLException) e; 

            switch (sqlEx.getErrorCode()) { /

                case 1017:  // ORA-01017
                    return "El usuario o la contraseña son incorrectos.";

                case 28000: // ORA-28000
                    return "La cuenta de usuario se encuentra bloqueada. "
                         + "Comuníquese con el administrador del sistema.";

                case 1: {   // ORA-00001
                    String detalle = sqlEx.getMessage();
                    if (detalle.contains("PK_ESTUDIANTES")) {
                        return "El número de control ya se encuentra registrado.";
                    }
                    if (detalle.contains("UQ_ESTUDIANTES_CORREO")) {
                        return "El correo electrónico ya se encuentra registrado.";
                    }
                    return "Ya existe un registro con los datos ingresados.";
                }

                case 2290:  // ORA-02290
                    return "Uno de los datos ingresados no cumple con los "
                         + "valores permitidos.";

                case 1400:  // ORA-01400
                    return "Falta un dato obligatorio.";
            }
        }
        return "Ocurrió un error inesperado. Intente de nuevo.";
    }
}
 	


--======================================================================
---------------------- Modificar CatalogoDAO ---------------------------
--======================================================================

import exception.AppException;
import exception.MensajesError;

public List<String> obtenerCarreras() throws AppException { // ---- Se anexa
    List<String> carreras = new ArrayList<>();
    String sql = "SELECT NOMBRE_CARRERA FROM CAT_CARRERAS WHERE ESTATUS = 'S' ORDER BY NOMBRE_CARRERA";
    try (Connection con = Conexion.obtenerConexion();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            carreras.add(rs.getString("NOMBRE_CARRERA"));
        }
    } catch (SQLException e) {
        // mensaje amable para el usuario, la excepcion original queda como causa
        throw new AppException(MensajesError.traducir(e), e);  // ---- Se anexa
    }
    return carreras;
}


public List<String> obtenerMaterias() throws AppException { // ---- Se anexa
     List<String> materias = new ArrayList<>();
     String sql = "SELECT NOMBRE FROM CAT_MATERIAS "
                + "WHERE ESTATUS = 'S' ORDER BY NOMBRE";
     try (Connection con = Conexion.obtenerConexion();
          PreparedStatement ps = con.prepareStatement(sql);
          ResultSet rs = ps.executeQuery()) {
         while (rs.next()) {
             materias.add(rs.getString("NOMBRE"));
         }
     } catch (SQLException e) {
        // mensaje amable para el usuario, la excepcion original queda como causa		 
         throw new AppException(MensajesError.traducir(e), e); // ---- Se anexa
     }
     return materias;
}
--======================================================================
-------------------- Modificar CatalogoController ----------------------
--======================================================================


public class CatalogoController {

    private CatalogoDAO catalogoDAO = new CatalogoDAO();

    public List<String> obtenerCarreras() throws AppException { // ---- Se anexa
        List<String> carreras = new ArrayList<>();
        carreras.add("Seleccione una carrera");
        carreras.addAll(catalogoDAO.obtenerCarreras());
        return carreras;
    }

    public List<String> obtenerMaterias() throws AppException { // ---- Se anexa
        return catalogoDAO.obtenerMaterias();
    }
}





--======================================================================
------------------------- Actualización de Vistas ----------------------
--====================================================================== 

Paso 1: Ventana Alta

public void cargarCatalogos() {

    CatalogoController catalogo = new CatalogoController();

    try { 
        jListMaterias.setListData(catalogo.obtenerMaterias().toArray(new String[0]));
        jCbCarrera.setModel(new javax.swing.DefaultComboBoxModel<>(
                catalogo.obtenerCarreras().toArray(new String[0])));
    } catch (AppException e) {  
        log.error("Error al cargar los catalogos", e); 

        JOptionPane.showMessageDialog(this   
            ,e.getMessage()
            ,"Error"
            ,JOptionPane.ERROR_MESSAGE);
    }
}



--======================================================================
----------------------- Al finalizar sus cambios -----------------------
--======================================================================


Si al finalizar su implementacion ocurre un error en alguna otra clase
 que no se VentanaAlta deberá comentar dichas lineas para unicamente 
 verificar el funcionamiento en la VentanaAlta
 
Realice una prueba de su implementación, cambiando desde su clase conexión
 la contraseña del usuario, lo anterior para verificar el error.
 

--====================================================================== 
--====================================================================== 