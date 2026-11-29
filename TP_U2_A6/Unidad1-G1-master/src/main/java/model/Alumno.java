package model;

import java.util.Date;
import java.util.List;

public class Alumno
{

    private String noControl;
    private String nombre;
    private String correo;
    private ItemCatalogo carrera;
    private double promedio;
    private Date fechaNacimiento;
    private List<ItemCatalogo> materias;
    private Domicilio domicilio;

    public Alumno(String noControl, String nombre, String correo, ItemCatalogo carrera, double promedio, Date fechaNacimiento, List<ItemCatalogo> materias, Domicilio domicilio)
    {
        this.noControl = noControl;
        this.nombre = nombre;
        this.correo = correo;
        this.carrera = carrera;
        this.promedio = promedio;
        this.fechaNacimiento = fechaNacimiento;
        this.materias = materias;
        this.domicilio = domicilio;
    }

    public String getNoControl()
    {
        return noControl;
    }

    public String getNombre()
    {
        return nombre;
    }

    public String getCorreo()
    {
        return correo;
    }

    public ItemCatalogo getCarrera()
    {
        return carrera;
    }

    public double getProemdio()
    {
        return promedio;
    }

    public List<ItemCatalogo> getMaterias()
    {
        return materias;
    }

    public Date getFechaNacimiento()
    {
        return fechaNacimiento;
    }

    public Domicilio getDomicilio()
    {
        return domicilio;
    }

}
