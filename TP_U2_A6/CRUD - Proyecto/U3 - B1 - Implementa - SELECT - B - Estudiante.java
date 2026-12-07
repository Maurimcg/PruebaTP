
executeQuery()    SELECT
                  devuelve un ResultSet, las filas que encontró

executeUpdate()   INSERT, UPDATE y DELETE (también DDL, como CREATE TABLE)
                  devuelve un int, cuántas filas se afectaron

--======================================================================
------------------ 1.- Crear método en el DAO - AlumnoDAO  -------------
--====================================================================== 	

public List</*----*/ > consultarMaterias(/*----*/ ) throws AppException {

    List</*----*/ > materias = new ArrayList<>();

    String sql = "SELECT ID_MATERIA, m.NOMBRE "
               + "FROM ESTUDIANTE_MATERIA "
               + "JOIN CAT_MATERIAS m USING (ID_MATERIA) "
               + "WHERE NO_CONTROL = ? "
               + "ORDER BY m.NOMBRE";

    try (Connection con = Conexion.obtenerConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        /*----*/ 

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                materias.add(new ItemCatalogo(rs.getInt("ID_MATERIA"),
                                              rs.getString("NOMBRE")));
            }
        }
    } catch (SQLException e) {
        throw new AppException(MensajesError.traducir(e), e);
    }
    return materias;
}





--======================================================================
---------------------- 2.- Actualizar - AlumnoController  --------------
--======================================================================
Crear el método con nombre: consultarMaterias

/*----*/ 



--======================================================================
---------------------- 3.- Actualizar - Vista  --------------
--======================================================================

jTableAlumnos.getColumn("Materias").setCellEditor(new javax.swing.DefaultCellEditor(new javax.swing.JCheckBox()) {
    public java.awt.Component getTableCellEditorComponent(javax.swing.JTable table, Object value, boolean isSelected, int row, int column) {
        javax.swing.JButton boton = new javax.swing.JButton("Ver");
        boton.addActionListener(e -> {
            String noControl = table.getValueAt(row, 0).toString();  // ** ------ ACTUALIZAR -------- **
            String nombre = table.getValueAt(row, 1).toString();     // ** ------ ACTUALIZAR -------- **

            try {  // ** ------ ACTUALIZAR -------- **
                List<ItemCatalogo> lista = controllerConsulta.consultarMaterias(noControl);  // ** ------ ACTUALIZAR -------- **

                StringBuilder materias = new StringBuilder("Materias inscritas:\n\n");
                for (ItemCatalogo materia : lista) {
                    materias.append("- ").append(materia).append("\n");
                }

                javax.swing.JOptionPane.showMessageDialog(jTableAlumnos, materias.toString(), "Materias de " + nombre, javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } catch (AppException ex) {  // ** ------ ACTUALIZAR -------- **
                log.error("Error al consultar las materias", ex);
                javax.swing.JOptionPane.showMessageDialog(jTableAlumnos, ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            fireEditingStopped();
        });
        return boton;
    }
});


--====================================================================== 
--====================================================================== 

