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

public class CatalogoDAO
{

    public List<ItemCatalogo> obtenerCarreras() throws AppException
    { // ---- Actualizar
        List<ItemCatalogo> carreras = new ArrayList<>();
        String sql = "SELECT ID_CARRERA, NOMBRE_CARRERA FROM CAT_CARRERAS "
                + "WHERE ESTATUS = 'S' ORDER BY NOMBRE_CARRERA";

        // simula una base de datos lenta
//        try
//        {
//            Thread.sleep(4000);   // 4 segundos
//        } catch (InterruptedException e)
//        {
//            System.out.println("Error en la simulación del hilo");
//        }
        
        System.out.println("cargarCatalogos corre en el hilo: " + Thread.currentThread().getName());


        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                carreras.add(new ItemCatalogo(rs.getInt("ID_CARRERA"), // ---- Actualizar
                        rs.getString("NOMBRE_CARRERA")));
            }
        } catch (SQLException e)
        {
            throw new AppException(MensajesError.traducir(e), e);
        }
        return carreras;
    }
//---------------------------------------------------------------------------------------

    public List<ItemCatalogo> obtenerMaterias() throws AppException
    {   // ---- Actualizar
        List<ItemCatalogo> materias = new ArrayList<>();                // ---- Actualizar
        String sql = "SELECT ID_MATERIA, NOMBRE FROM CAT_MATERIAS " // ---- Actualizar
                + "WHERE ESTATUS = 'S' ORDER BY NOMBRE";
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                materias.add(new ItemCatalogo(rs.getInt("ID_MATERIA"), // ---- Actualizar
                        rs.getString("NOMBRE")));
            }
        } catch (SQLException e)
        {
            throw new AppException(MensajesError.traducir(e), e);
        }
        return materias;
    }
//-------------------------------------------------------------------------------
}
