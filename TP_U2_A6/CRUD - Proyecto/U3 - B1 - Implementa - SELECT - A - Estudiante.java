
--======================================================================
------------------ 1.- Crear el Modelo - AlumnoResumen -----------------
--====================================================================== 	
package model;

public class AlumnoResumen {

	//Notamos que son datos que no se van a modificar
    private final String no_control;
    private final String nombre;
    private final String correo;
    private final String carrera;     

    public AlumnoResumen(String no_control, String nombre,String correo, String carrera) {
        this.no_control = no_control;
        this.nombre = nombre;
        this.correo = correo;
        this.carrera = carrera;
    }

    public String getNo_control() {
        return no_control;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getCarrera() {
        return carrera;
    }
}




--======================================================================
---------------------- 2.- Crear el DAO - AlumnoDAO  -------------------
--====================================================================== 

executeQuery()    SELECT
                  devuelve un ResultSet, las filas que encontró

executeUpdate()   INSERT, UPDATE y DELETE (también DDL, como CREATE TABLE)
                  devuelve un int, cuántas filas se afectaron

------------------------------------------------------------------------	

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.AlumnoResumen;


public List< /*----*/  > consultarPorCarrera( /*----*/ ) throws AppException {
    List< /*----*/  > lista = new ArrayList<>();


    String sql = "SELECT NO_CONTROL, NOMBRE, CORREO, NOMBRE_CARRERA "
               + "FROM ESTUDIANTES JOIN CAT_CARRERAS USING (ID_CARRERA) "
               + "WHERE ID_CARRERA = ? "
               + "ORDER BY NO_CONTROL";

    try (Connection con = Conexion.obtenerConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        /*----*/ 

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                /*----*/ 
            }
        }
    } catch (SQLException e) {
        throw new AppException(MensajesError.traducir(e), e);
    }
    return lista;
}


--======================================================================
---------------------- 3.- Actualizar - AlumnoController  --------------
---------------------------- Quitar consultarAlumno --------------------
--======================================================================

 Eliminar el método:
 
  public List<Alumno> consultarAlumno(){
      return alumnos;
  }




--======================================================================
---------------------- 4.- Actualizar - AlumnoController  --------------
--======================================================================
 

  /*----*/ 


--======================================================================
---------------------- 5.- Actualizar - VentanaConsulta   --------------
----------------------------- cargarTabla ------------------------------
--======================================================================




  /*----*/ 



--======================================================================
---------------------- 6.- Actualizar - Botón Buscar    --------------
--======================================================================

private void jBBuscarActionPerformed(java.awt.event.ActionEvent evt) {
    // la opcion "Seleccione una carrera" tiene el indice 0
    if (jCbFiltroCarrera.getSelectedIndex() <= 0) {
        JOptionPane.showMessageDialog(this
            ,"Debe seleccionar una carrera."
            ,"Campo requerido"
            ,JOptionPane.WARNING_MESSAGE);
        return;
    }

    ItemCatalogo carrera = (ItemCatalogo) jCbFiltroCarrera.getSelectedItem();
    cargarTabla(carrera.getId());
}

--====================================================================== 
--====================================================================== 

