package controller; // O en un paquete service / util

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import model.Alumno;

import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class ControllerPDF {

    public static void generarReporteAlumnos(List<Alumno> listaAlumnos, String carreraSeleccionada, String rutaDestino) {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(rutaDestino));
            document.open();

            // Título
            Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLUE);
            Paragraph titulo = new Paragraph("Reporte de Alumnos", fontTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);

            // Subtítulo / Filtro de Carrera
            Font fontSub = FontFactory.getFont(FontFactory.HELVETICA, 12, Color.DARK_GRAY);
            String textoFiltro = "Carrera: " + (carreraSeleccionada == null || carreraSeleccionada.equalsIgnoreCase("Todas") 
                    ? "Todas las carreras" 
                    : carreraSeleccionada);
            Paragraph subtitulo = new Paragraph(textoFiltro, fontSub);
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            subtitulo.setSpacingAfter(20);
            document.add(subtitulo);

            // Tabla de datos (Número de Control, Nombre, Carrera, Semestre, etc.)
            PdfPTable tabla = new PdfPTable(4); // Ajusta según el número de columnas de Alumno
            tabla.setWidthPercentage(100);

            // Encabezados de la tabla
            String[] encabezados = {"N° Control", "Nombre", "Carrera", "Semestre"};
            for (String enc : encabezados) {
                PdfPCell cell = new PdfPCell(new Phrase(enc, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
                cell.setBackgroundColor(Color.LIGHT_GRAY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                tabla.addCell(cell);
            }

            // Llenar tabla con la lista de alumnos
            for (Alumno alumno : listaAlumnos) {
                tabla.addCell(alumno.getNoControl()); // O el getter correspondiente en tu clase Alumno
                tabla.addCell(alumno.getNombre());
               // tabla.addCell(alumno.getCarrera());
            }

            document.add(tabla);

        } catch (DocumentException | IOException e) {
            e.printStackTrace();
        } finally {
            document.close();
        }
    }
}