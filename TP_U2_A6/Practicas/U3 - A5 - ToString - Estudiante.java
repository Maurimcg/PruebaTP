
--======================================================================
------------------------ 1.- Crear el entorno --------------------------
--======================================================================
Crear un paquete de prueba (por ejemplo pruebas) con dos clases:
Fruta y PruebaToString. No necesita librerías.


--======================================================================
----------------------- 2.- Crear la clase Fruta -----------------------
--======================================================================
public class Fruta {

    private final int id;
    private final String nombre;

    public Fruta(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }
}


--======================================================================
---------------------- 3.- Crear la clase PruebaToString ---------------
--======================================================================
public class PruebaToString {

    public static void main(String[] args) {
        Fruta fruta = new Fruta(1, "Manzana");

        System.out.println(fruta.toString());
        System.out.println(fruta);   
    }
}


 1.- ¿Qué imprime?
 2.- ¿Por que las dos lineas imprimen lo mismo?



--======================================================================
------------------- 4.- Implementar toString en Fruta ------------------
--======================================================================
Agregue a la clase Fruta, debajo de los getters:

    @Override
    public String toString() {
        return nombre;
    }

Ejecutar nuevamente PruebaToString.


 1.- ¿Qué imprime?


--======================================================================
--======================================================================