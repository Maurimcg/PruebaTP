package database;

import java.sql.Connection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PruebaConexion
{

    private static final Logger log = LoggerFactory.getLogger(PruebaConexion.class);

    public static void main(String[] args)
    {
        try (Connection con = Conexion.obtenerConexion())
        {
            System.out.println("\nRespuesta de BD: " + con.isValid(2));
        } catch (Exception e)
        {
            System.out.println("\nError: " + e.getMessage());
        }
    }
}
