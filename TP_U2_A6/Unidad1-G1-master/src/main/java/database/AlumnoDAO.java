package database;

import exception.AppException;
import exception.MensajesError;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Alumno;
import model.AlumnoResumen;
import model.ItemCatalogo;

public class AlumnoDAO
{

    public List<AlumnoResumen> consultarPorCarrera(int idCarrera) throws AppException
    {
        List<AlumnoResumen> lista = new ArrayList<>();

        String sql = "SELECT NO_CONTROL, NOMBRE, CORREO, NOMBRE_CARRERA "
                + "FROM ESTUDIANTES JOIN CAT_CARRERAS USING (ID_CARRERA) "
                + "WHERE ID_CARRERA = ? "
                + "ORDER BY NO_CONTROL";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql))
        {
            ps.setInt(1, idCarrera);
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    lista.add(new AlumnoResumen(
                            rs.getString("NO_CONTROL"),
                            rs.getString("NOMBRE"),
                            rs.getString("CORREO"),
                            rs.getString("NOMBRE_CARRERA")));
                }
            }
        } catch (SQLException e)
        {
            throw new AppException(MensajesError.traducir(e), e);
        }
        return lista;
    }

    public List<ItemCatalogo> consultarMaterias(String noControl) throws AppException
    {

        List<ItemCatalogo> materias = new ArrayList<>();

        String sql = "SELECT ID_MATERIA, m.NOMBRE "
                + "FROM ESTUDIANTE_MATERIA "
                + "JOIN CAT_MATERIAS m USING (ID_MATERIA) "
                + "WHERE NO_CONTROL = ? "
                + "ORDER BY m.NOMBRE";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql))
        {

            ps.setString(1, noControl);

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    materias.add(new ItemCatalogo(rs.getInt("ID_MATERIA"),
                            rs.getString("NOMBRE")));
                }
            }
        } catch (SQLException e)
        {
            throw new AppException(MensajesError.traducir(e), e);
        }
        return materias;
    }
//-------------------------------------------------------------------------------
    public int agregarAlumno(Alumno alumno) throws AppException {

  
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
        cs.setDouble(4, alumno.getProemdio());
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

}
