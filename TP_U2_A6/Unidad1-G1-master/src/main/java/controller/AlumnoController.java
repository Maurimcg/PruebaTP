package controller;

import database.AlumnoDAO;
import exception.AppException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Alumno;
import model.AlumnoResumen;
import model.ItemCatalogo;

/**
 *
 * @author Alumno
 */
public class AlumnoController
{

    private List<Alumno> alumnos = new ArrayList();
    private AlumnoDAO alumnoDao = new AlumnoDAO();

//    public boolean agregarAlumno(Alumno alumno)
//    {
//        for (Alumno obj_alumno : alumnos)
//        {
//            if (obj_alumno.getNoControl().equals(alumno.getNoControl()))
//            {
//                return false;
//            }
//        }
//        alumnos.add(alumno);
//        return true;
//    }
    public List<Alumno> consultarAlumnos()
    {
        return alumnos;
    }

    public List<AlumnoResumen> consultarPorCarrera(int idCarrera) throws AppException
    {
        return alumnoDao.consultarPorCarrera(idCarrera);
    }

    public List<ItemCatalogo> consultarMaterias(String noControl) throws AppException
    {
        return alumnoDao.consultarMaterias(noControl);
    }

    public int agregarAlumno(Alumno alumno) throws AppException
    {
        return alumnoDao.agregarAlumno(alumno);
    }

    public Alumno consultaPorNoControl(String noControl)
    {
        for (Alumno alumno : alumnos)
        {
            if (alumno.getNoControl().equals(noControl))
            {
                return alumno;
            }
        }
        return null;
    }

    public boolean actualizarAlumno(Alumno alumnoActualizado)
    {
        for (int i = 0; i < alumnos.size(); i++)
        {
            if (alumnos.get(i).getNoControl().equals(alumnoActualizado.getNoControl()))
            {
                alumnos.set(i, alumnoActualizado);
                return true;
            }
        }
        return false;
    }

    public boolean eliminarAlumno(String noControl)
    {
        Alumno alumnoAEliminar = consultaPorNoControl(noControl);

        if (alumnoAEliminar != null)
        {
            return alumnos.remove(alumnoAEliminar);
        }
        return false;
    }

}
