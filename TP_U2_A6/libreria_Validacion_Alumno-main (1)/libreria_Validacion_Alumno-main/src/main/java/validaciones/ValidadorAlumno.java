package validaciones;

import java.awt.Component;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import javax.swing.JTextField;

/**
 * Clase utilitaria para validar entradas de datos de un Alumno en componentes
 * de la interfaz gráfica.
 */
public class ValidadorAlumno
{

    private static final java.util.regex.Pattern NOMBRE = java.util.regex.Pattern.compile("^\\p{L}+(\\s\\p{L}+)*$");
    private static final java.util.regex.Pattern APELLIDOPAT = java.util.regex.Pattern.compile("^\\p{L}+(\\s\\p{L}+)*$");
    private static final java.util.regex.Pattern APELLIDOMAT = java.util.regex.Pattern.compile("^\\p{L}+(\\s\\p{L}+)*$");
    private static final java.util.regex.Pattern CORREO = java.util.regex.Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    /**
     * Verifica si una cadena de texto es nula o está vacía.
     *
     * @param texto El texto a evaluar.
     * @return true si es null o solo contiene espacios, false en caso
     * contrario.
     */
    public static boolean esVacio(String texto)
    {
        return texto == null || texto.trim().isEmpty();
    }

    /**
     * Valida que el nombre contenga únicamente letras y espacios sencillos
     * entre palabras.
     *
     * @param nombre El nombre a evaluar.
     * @return true si cumple con el formato, false en caso contrario.
     */
    
    public static boolean nombreValido(String nombre)
    {
        return nombre != null && NOMBRE.matcher(nombre.trim()).matches();
    }
    
    public static boolean apellidoValido(String apellido)
    {
        return apellido != null && APELLIDOPAT.matcher(apellido.trim()).matches();
    }
    
    public static boolean apellidoPatValido(String apellidopat)
    {
        return apellidopat != null && APELLIDOPAT.matcher(apellidopat.trim()).matches();
    }
    
    public static boolean apellidoMatValido(String apellidomat)
    {
        return apellidomat != null && APELLIDOMAT.matcher(apellidomat.trim()).matches();
    }
    

    /**
     * Valida que el texto tenga el formato correcto de un correo electrónico.
     *
     * @param correo El correo electrónico a evaluar.
     * @return true si es un correo válido, false en caso contrario.
     */
    public static boolean correoValido(String correo)
    {
        return correo != null && CORREO.matcher(correo.trim()).matches();
    }

    /**
     * Convierte una cadena a número entero de manera segura.
     *
     * @param texto La cadena a convertir.
     * @return El entero convertido o -1 si ocurre un error de formato.
     */
    public static int enteroConversion(String texto)
    {
        if (esVacio(texto))
        {
            return -1;
        }
        try
        {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e)
        {
            return -1;
        }
    }

    /**
     * Valida que el promedio ingresado sea un número entero entre 0.0 y 10.0.
     *
     * @param promedio El texto que representa el promedio.
     * @return El número entero validado, o -1 si no es un número o está fuera
     * de rango.
     */
    public static double promedioValido(String promedio)
    {
        double prom;
        try
        {
            prom = Double.parseDouble(promedio.trim());
        } catch (NumberFormatException e)
        {
            return -1;
        }

        if (prom > 10.0 || prom < 0.0)
        {
            return -2;
        }
        return prom;
    }

    /**
     * Valida que la fecha de nacimiento ingresada sea lógica (mayor a 1930 y no
     * sea una fecha en el futuro).
     *
     * @param fecha La fecha a evaluar.
     * @return true si la fecha es coherente, false en caso contrario.
     */
    public static boolean fechaValida(Date fecha)
    {
        Date minima = new GregorianCalendar(1930, 0, 1).getTime();

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -17);
        Date maximaPermitida = cal.getTime();

        return fecha != null && !fecha.before(minima) && !fecha.after(maximaPermitida);
    }

    /**
     * Valida que se haya seleccionado un elemento válido en un JComboBox
     * (un índice distinto al valor por defecto 0).
     *
     * @param indiceSeleccionado El índice actual del JComboBox.
     * @return true si el índice es mayor a 0, false en caso contrario.
     */
    public static boolean seleccionComboValida(int indiceSeleccionado)
    {
        return indiceSeleccionado > 0;
    }

    /**
     * Valida que la lista de materias contenga al menos un elemento seleccionado
     * y que no corresponda a los mensajes estáticos orientativos.
     *
     * @param materiasSeleccionadas Lista de cadenas con las materias elegidas.
     * @return true si hay al menos una materia válida seleccionada, false en caso contrario.
     */
    public static boolean materiasValidas(List<String> materiasSeleccionadas)
    {
        if (materiasSeleccionadas == null || materiasSeleccionadas.isEmpty())
        {
            return false;
        }
        
        for (String materia : materiasSeleccionadas)
        {
            if (materia.contains("Seleccione") || materia.contains("<-"))
            {
                return false;
            }
        }
        return true;
    }

    /**
     * Se pasa al siguinte componente al presionar la tecla Enter, solo si el
     * campo de texto no está vacío.
     *
     * @param jt El JTextField donde se presiona Enter.
     * @param siguiente El componente que recibirá el foco.
     */
    public static void enterCadenaNoVacia(JTextField jt, Component siguiente)
    {
        jt.addActionListener(e ->
        {
            if (!esVacio(jt.getText()))
            {
                siguiente.requestFocus();
            }
        });
    }
    
    /**
     * Valida la cadena del número de control.
     *
     * @param noControl El texto del número de control a evaluar.
     * @return Un mensaje de error si no pasa la validación, o null si es válido.
     */
    public static String validarNoControl(String noControl)
    {
        if (esVacio(noControl))
        {
            return "Necesitas colocar el número de control ";
        }
        int noC = enteroConversion(noControl);
        if (noC == -1)
        {
            return "El número de control es incorrecto, no cumple con el formato de solo números";
        }
        return null;
    }
}