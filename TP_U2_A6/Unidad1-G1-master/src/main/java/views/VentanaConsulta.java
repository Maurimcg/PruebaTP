package views;

import controller.AlumnoController;
import controller.CatalogoController;
import controller.ControllerPDF;
import exception.AppException;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import model.Alumno;
import model.AlumnoResumen;
import model.ItemCatalogo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Cristopher
 */
public class VentanaConsulta extends javax.swing.JFrame
{

    private static final Logger log = LoggerFactory.getLogger(VentanaConsulta.class);
    private AlumnoController controllerConsulta;

    /**
     * Creates new form VentanaConsulta1
     */
    public VentanaConsulta(AlumnoController controller) throws AppException
    {
        initComponents();
        setSize(674, 547);
        controllerConsulta = controller;
        setTitle("Consulta alumno");
        setLocationRelativeTo(null);
        setResizable(false);
        cargarCatalogos();
    }
//-------------------------------------------------------------------------------

    private void cargarCatalogos()
    {

        System.out.println("cargarCatalogos corre en el hilo: " + Thread.currentThread().getName());

        jCbFiltroCarrera.setModel(new javax.swing.DefaultComboBoxModel<>(
                new ItemCatalogo[]
                {
                    new ItemCatalogo(0, "Cargando...")
                }));
        jCbFiltroCarrera.setEnabled(false);
        jBBuscar.setEnabled(false);

        SwingWorker<List<ItemCatalogo>, Void> worker = new SwingWorker<>()
        {

            @Override
            protected List<ItemCatalogo> doInBackground() throws AppException
            {
                System.out.println("doInBackground corre en el hilo: " + Thread.currentThread().getName());
                return new CatalogoController().obtenerCarreras();
            }

            @Override
            protected void done()
            {
                System.out.println("done corre en el hilo: " + Thread.currentThread().getName());
                try
                {
                    List<ItemCatalogo> carreras = get();
                    jCbFiltroCarrera.setModel(new javax.swing.DefaultComboBoxModel<>(
                            carreras.toArray(new ItemCatalogo[0])));
                    jCbFiltroCarrera.setEnabled(true);
                    jBBuscar.setEnabled(true);

                } catch (InterruptedException e)
                {
                    Thread.currentThread().interrupt();

                } catch (ExecutionException e)
                {
                    Throwable causa = e.getCause();
                    String msg = (causa instanceof AppException)
                            ? causa.getMessage()
                            : "Error inesperado al cargar las carreras.";
                    log.error("Error al cargar el filtro de carreras", e);

                    jCbFiltroCarrera.setModel(new javax.swing.DefaultComboBoxModel<>(
                            new ItemCatalogo[]
                            {
                                new ItemCatalogo(0, "Error al cargar")
                            }));
                    JOptionPane.showMessageDialog(VentanaConsulta.this, msg,
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }
//-------------------------------------------------------------------------------

    public void cargarTabla(int idCarrera)
    {
        String[] columnas =
        {
            "No.Control", "Nombre", "Correo", "Carrera", "Materias"
        };
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0);

        List<AlumnoResumen> lista;

        try
        {
            lista = controllerConsulta.consultarPorCarrera(idCarrera);
        } catch (Exception e)
        {
//            log.error("Error al consultar los alumnos",e);
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (lista.isEmpty())
        {
            String[] columnaVacia =
            {
                ""
            };
            DefaultTableModel modeloVacio = new DefaultTableModel(columnaVacia, 0);
            modeloVacio.addRow(new Object[]
            {
                "No existen estudiantes registrados"
            });
            jTableAlumnos.setModel(modeloVacio);
            return;
        }

        for (AlumnoResumen alumno : lista)
        {
            Object[] fila =
            {
                alumno.getNo_control(),
                alumno.getNombre(),
                alumno.getCorreo(),
                alumno.getCarrera(),
                "Ver"
            };
            modelo.addRow(fila);
        }

        jTableAlumnos.setModel(modelo);

        jTableAlumnos.getColumn("Materias").setCellRenderer(new javax.swing.table.TableCellRenderer()
        {
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)
            {
                javax.swing.JButton boton = new javax.swing.JButton("Ver");
                return boton;
            }
        });

        jTableAlumnos.getColumn("Materias").setCellEditor(new javax.swing.DefaultCellEditor(new javax.swing.JCheckBox())
        {
            public java.awt.Component getTableCellEditorComponent(javax.swing.JTable table, Object value, boolean isSelected, int row, int column)
            {
                javax.swing.JButton boton = new javax.swing.JButton("Ver");
                boton.addActionListener(e ->
                {
                    String noControl = table.getValueAt(row, 0).toString();
                    String nombre = table.getValueAt(row, 1).toString();

                    try
                    {
                        List<ItemCatalogo> lista = controllerConsulta.consultarMaterias(noControl);

                        StringBuilder materias = new StringBuilder("Materias inscritas:\n\n");
                        for (ItemCatalogo materia : lista)
                        {
                            materias.append("- ").append(materia).append("\n");
                        }

                        javax.swing.JOptionPane.showMessageDialog(jTableAlumnos, materias.toString(), "Materias de " + nombre, javax.swing.JOptionPane.INFORMATION_MESSAGE);
                    } catch (AppException ex)
                    {
                        log.error("Error al consultar las materias", ex);
                        javax.swing.JOptionPane.showMessageDialog(jTableAlumnos, ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                    }
                    fireEditingStopped();
                });
                return boton;
            }
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents()
    {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTableAlumnos = new javax.swing.JTable();
        jButtonRegresar = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jCbFiltroCarrera = new javax.swing.JComboBox<>();
        jBBuscar = new javax.swing.JButton();
        jButtonExportarPDF = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(674, 547));
        setMinimumSize(new java.awt.Dimension(674, 547));
        setPreferredSize(new java.awt.Dimension(674, 547));

        jTableAlumnos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][]
            {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String []
            {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTableAlumnos.addMouseListener(new java.awt.event.MouseAdapter()
        {
            public void mouseClicked(java.awt.event.MouseEvent evt)
            {
                jTableAlumnosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(jTableAlumnos);

        jButtonRegresar.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jButtonRegresar.setText("REGRESAR");
        jButtonRegresar.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButtonRegresarActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("CONSULTA DE ALUMNOS");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel2.setText("Carrera:");

        jCbFiltroCarrera.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jCbFiltroCarrera.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jCbFiltroCarreraActionPerformed(evt);
            }
        });

        jBBuscar.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jBBuscar.setText("Buscar");
        jBBuscar.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jBBuscarActionPerformed(evt);
            }
        });

        jButtonExportarPDF.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jButtonExportarPDF.setText("PDF");
        jButtonExportarPDF.addActionListener(new java.awt.event.ActionListener()
        {
            public void actionPerformed(java.awt.event.ActionEvent evt)
            {
                jButtonExportarPDFActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jCbFiltroCarrera, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jBBuscar))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 609, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(39, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(186, 186, 186))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jButtonRegresar)
                        .addGap(199, 199, 199))))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(173, 173, 173)
                    .addComponent(jButtonExportarPDF)
                    .addContainerGap(432, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addGap(49, 49, 49)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jCbFiltroCarrera, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jBBuscar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 29, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButtonRegresar)
                .addGap(83, 83, 83))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                    .addContainerGap(429, Short.MAX_VALUE)
                    .addComponent(jButtonExportarPDF)
                    .addGap(79, 79, 79)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTableAlumnosMouseClicked(java.awt.event.MouseEvent evt)//GEN-FIRST:event_jTableAlumnosMouseClicked
    {//GEN-HEADEREND:event_jTableAlumnosMouseClicked
        int fila = jTableAlumnos.getSelectedRow();
        int columna = jTableAlumnos.getSelectedColumn();

        if (fila >= 0 || columna != 5)
        {
            String noControl = jTableAlumnos.getValueAt(fila, 0).toString();
            if (noControl.equals("SIN REGISTROS"))
            {
                return;
            }

            model.Alumno alumnoSeleccionado = null;
            for (model.Alumno alumno : controllerConsulta.consultarAlumnos())
            {
                if (alumno.getNoControl().equals(noControl))
                {
                    alumnoSeleccionado = alumno;
                    break;
                }
            }

            if (alumnoSeleccionado != null)
            {
                String mensaje = "Materias: \n";
                for (ItemCatalogo materia : alumnoSeleccionado.getMaterias())
                {
                    mensaje += "- " + materia + "\n";
                }
                javax.swing.JOptionPane.showMessageDialog(this,
                        mensaje,
                        "Materias del Alumno " + alumnoSeleccionado.getNombre(),
                        javax.swing.JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
    }//GEN-LAST:event_jTableAlumnosMouseClicked

    private void jButtonRegresarActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButtonRegresarActionPerformed
    {//GEN-HEADEREND:event_jButtonRegresarActionPerformed
        new VentanaHome(controllerConsulta).setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButtonRegresarActionPerformed

    private void jBBuscarActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jBBuscarActionPerformed
    {//GEN-HEADEREND:event_jBBuscarActionPerformed
        if (jCbFiltroCarrera.getSelectedIndex() <= 0)
        {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar una carrera.",
                    "Campo requerido",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        ItemCatalogo carrera = (ItemCatalogo) jCbFiltroCarrera.getSelectedItem();
        cargarTabla(carrera.getId());
    }//GEN-LAST:event_jBBuscarActionPerformed

    private void jButtonExportarPDFActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jButtonExportarPDFActionPerformed
    {//GEN-HEADEREND:event_jButtonExportarPDFActionPerformed
        ItemCatalogo carreraSeleccionada = (ItemCatalogo) jCbFiltroCarrera.getSelectedItem();
        if (carreraSeleccionada == null || jCbFiltroCarrera.getSelectedIndex() <= 0)
        {
            JOptionPane.showMessageDialog(this, "Necesitas seleccionar una carrera");
            return;
        }
        String filtroCarrera = carreraSeleccionada.getNombre();

        // 2. Obtener la lista total de alumnos usando tu controlador
        //java.util.List<model.Alumno> listaAlumnos = controllerConsulta.consultarAlumnos();
//        if (listaAlumnos == null || listaAlumnos.isEmpty())
//        {
//            javax.swing.JOptionPane.showMessageDialog(this,
//                    "Aún no hay alumnos registrados para exportar.",
//                    "Sin datos",
//                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
//            return;
//        }
//
//        // 3. Aplicar el mismo filtro que usas en cargarTabla
//        java.util.List<model.Alumno> listaFiltrada = new java.util.ArrayList<>();
//        for (model.Alumno alumno : listaAlumnos)
//        {
//            if (filtroCarrera.equals("Todas las carreras") || alumno.getCarrera().getNombre().equals(filtroCarrera))
//            {
//                listaFiltrada.add(alumno);
//            }
//        }
//        if (listaFiltrada.isEmpty())
//        {
//            javax.swing.JOptionPane.showMessageDialog(this,
//                    "No se encontraron alumnos pertenecientes a la carrera seleccionada.",
//                    "Sin resultados",
//                    javax.swing.JOptionPane.INFORMATION_MESSAGE);
//            return;
//        }
//
//        // 4. Generar el reporte en PDF
//        String nombreArchivo = "Reporte_Alumnos_" + filtroCarrera.replaceAll(" ", "_") + ".pdf";
//        ControllerPDF.generarReporteAlumnos(listaFiltrada, filtroCarrera, nombreArchivo);
//
//        // 5. Confirmar al usuario
//        javax.swing.JOptionPane.showMessageDialog(this,
//                "Reporte generado con éxito:\n" + nombreArchivo,
//                "Éxito",
//                javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_jButtonExportarPDFActionPerformed

    private void jCbFiltroCarreraActionPerformed(java.awt.event.ActionEvent evt)//GEN-FIRST:event_jCbFiltroCarreraActionPerformed
    {//GEN-HEADEREND:event_jCbFiltroCarreraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCbFiltroCarreraActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBBuscar;
    private javax.swing.JButton jButtonExportarPDF;
    private javax.swing.JButton jButtonRegresar;
    private javax.swing.JComboBox<ItemCatalogo> jCbFiltroCarrera;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTableAlumnos;
    // End of variables declaration//GEN-END:variables
}
