
		
			
--======================================================================
------------------ 1.- Crear el model - Domicilio  -----------------
--====================================================================== 			

package model;

public class Domicilio {

    private final String calle;

    public Domicilio(String calle) {
        this.calle = calle;
    }

    public String getCalle() {
        return calle;
    }
}



		
--======================================================================
------------------ 2.- Actualización - model - Alumno  -----------------
--====================================================================== 
package model;

import java.util.Date;
import java.util.List;

public class Alumno {
    .......
    private List<ItemCatalogo> materias;
    private Domicilio domicilio;                              // ---- Actualización 1

    public Alumno(String no_control, String nombre, String correo,
                  ItemCatalogo carrera, double promedio,
                  Date fechaNacimiento, List<ItemCatalogo> materias,
                  Domicilio domicilio) {                      // ---- Actualización 2
        this.no_control = no_control;
        this.nombre = nombre;
        this.correo = correo;
        this.carrera = carrera;
        this.promedio = promedio;
        this.fechaNacimiento = fechaNacimiento;
        this.materias = materias;
        this.domicilio = domicilio;                           // ---- Actualización 3
    }

    ......
    public Date getFechaNacimiento() { return fechaNacimiento; }
    public List<ItemCatalogo> getMaterias() { return materias; }
    
	public Domicilio getDomicilio() { // ---- Actualización 4
	return domicilio; 
	}     
}


--======================================================================
--------------------- 3.- Actualización - VentanaAlta  -----------------
--====================================================================== 

a) Anexar el componente  jTxt_Calle

b) Colocar:
   import model.Domicilio;
	
c) Leer la calle:
   String calle = jTxt_Calle.getText().trim();

d) Validar la calle:
   if (ValidadorAlumno.esVacio(calle)) {
    JOptionPane.showMessageDialog(this
        ,"La calle es obligatoria."
        ,"Campo requerido"
        ,JOptionPane.WARNING_MESSAGE);
    return;
   }

e) Actualización de alumno

	Domicilio domicilio = new Domicilio(calle);

	Alumno nuevoAlumno = new Alumno(no_control
								   ,nombre
								   ,correo
								   ,carrera
								   ,dpromedio
								   ,fechaNacimiento
								   ,materiasSeleccionadas
								   ,domicilio   // ---- Nuevo
									);	

f) limpiarFormulario()
   jTxt_Calle.setText("");




--======================================================================
-------------------- 4.- Actualización - Ventanas      -----------------
--====================================================================== 
 
 Ejercicio:
   Deberá Actualizar aquellas ventanas con error.


--====================================================================== 
--====================================================================== 


