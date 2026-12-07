
--======================================================================
------------------------ 0.- Script: Ejecutar --------------------------
--======================================================================

 // Se trata del U3 - A2 . Conexion BD - Script Asociado
			

 
--======================================================================
--------------- 1.- Crear un nuevo model - ItemCatalogo ----------------
--====================================================================== 






--======================================================================
------------------------- 2.- Actualizar el DAO  -----------------------
--====================================================================== 

package database;

import exception.AppException;
import exception.MensajesError;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.ItemCatalogo;                                        // ---- Actualizar

public class CatalogoDAO {

    public List<ItemCatalogo> obtenerCarreras() throws AppException {   // ---- Actualizar
        List<ItemCatalogo> carreras = new ArrayList<>();                // ---- Actualizar
        String sql = "SELECT ID_CARRERA, NOMBRE_CARRERA FROM CAT_CARRERAS "   // ---- Actualizar
                   + "WHERE ESTATUS = 'S' ORDER BY NOMBRE_CARRERA";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                carreras.add(new ItemCatalogo(rs.getInt("ID_CARRERA"),          // ---- Actualizar
                                              rs.getString("NOMBRE_CARRERA")));
            }
        } catch (SQLException e) {
            throw new AppException(MensajesError.traducir(e), e);
        }
        return carreras;
    }

    public List<ItemCatalogo> obtenerMaterias() throws AppException {   // ---- Actualizar
        List<ItemCatalogo> materias = new ArrayList<>();                // ---- Actualizar
        String sql = "SELECT ID_MATERIA, NOMBRE FROM CAT_MATERIAS "     // ---- Actualizar
                   + "WHERE ESTATUS = 'S' ORDER BY NOMBRE";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                materias.add(new ItemCatalogo(rs.getInt("ID_MATERIA"),          // ---- Actualizar
                                              rs.getString("NOMBRE")));
            }
        } catch (SQLException e) {
            throw new AppException(MensajesError.traducir(e), e);
        }
        return materias;
    }
}


--======================================================================
--------------------- 3.- Actualizar el CatalogoController  ------------
--====================================================================== 






 
--======================================================================
------------- 4.- Alumno.java (model): ----------- --------------
--======================================================================







--======================================================================
------------------ 5.- Ajustar Ventana Alta / Design -------------------
--====================================================================== 

	1) Abre VentanaAlta en la vista Design.
	2) Clic en el combo de carreras (jCbCarrera), panel Properties,
	   pestaña Code, campo Type Parameters: colocar .. ItemCatalogo
	3) Lo mismo con el JList de materias (jListMaterias)







--======================================================================
------------------ 6.- Ajustar Ventana Alta / Code  --------------------
--======================================================================


public void cargarCatalogos() {
    CatalogoController catalogo = new CatalogoController();

    try {                                                          
        jListMaterias.setListData(catalogo.obtenerMaterias().toArray(new ItemCatalogo[0])); // ---- Actualizar

        jCbCarrera.setModel(new javax.swing.DefaultComboBoxModel<>(
                catalogo.obtenerCarreras().toArray(new ItemCatalogo[0]))); // ---- Actualizar
    } catch (AppException e) {                                     
        log.error("Error al cargar los catalogos", e);
        jBGuardar.setEnabled(false);
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this
            ,e.getMessage()
            ,"Error"
            ,JOptionPane.ERROR_MESSAGE));
    }
}


ItemCatalogo carrera = (ItemCatalogo) jCbCarrera.getSelectedItem();


List<ItemCatalogo> materiasSeleccionadas = jListMaterias.getSelectedValuesList();



// Importante
        Alumno nuevoAlumno = new Alumno(no_control
                                       ,nombre
                                       ,correo
                                       ,carrera  
                                       ,dpromedio
                                       ,fechaNacimiento
                                       ,materiasSeleccionadas 
                                        );



--======================================================================
---------------- 7.- Ajustar Ventana Consulta / Code  ------------------
--======================================================================


		


--======================================================================
---------------- 8.- Ajustar Ventana Edicion / Code  ------------------
--======================================================================



--====================================================================== 
--====================================================================== 