/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package InterfazUsuario;
import fachadas.FachadaArchivos;
import ObjetosPeluqueria.Mascota;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;
import java.awt.GridLayout;
/**
 *
 * @author Usuario
 */
public class TablaMascotas extends javax.swing.JFrame {

    
    private DefaultTableModel modeloTabla;
    private FachadaArchivos fachada;
    private List<Mascota> todosMascotas = new ArrayList<>();
    /**
     * Creates new form TablaMascotas
     */
    public TablaMascotas() {
    initComponents();
    configurarTabla();
    configurarFachada();
    cargarDatosDesdeArchivo();
    configurarBotones();
    configurarBusqueda();
}
     private void configurarTabla() {
    String[] columnas = { "ID", "Nombre", "Color", "Edad", "Peso", "IDCliente" };

    modeloTabla = new DefaultTableModel(columnas, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    jTable1.setModel(modeloTabla);
    jTable1.setRowHeight(25);
}
     private void configurarFachada() {
    try {
        fachada = new FachadaArchivos();
        System.out.println("Fachada inicializada para TablaMascotas");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Error al conectar con los archivos: " + e.getMessage(),
            "Error de conexión",
            JOptionPane.ERROR_MESSAGE);
        System.out.println("Error inicializando fachada (TablaMascotas): " + e.getMessage());
    }
}
     private void cargarDatosDesdeArchivo() {
    System.out.println("\n📋 CARGANDO MASCOTAS DESDE ARCHIVO");
    modeloTabla.setRowCount(0);
    todosMascotas.clear();

    try {
        if (fachada == null) {
            throw new Exception("No se pudo conectar a la base de datos");
        }

        java.util.Vector<Mascota> mascotasVector = fachada.listarMascotas();
        if (mascotasVector != null) {
            for (Mascota m : mascotasVector) {
                todosMascotas.add(m);
            }
        }

        if (todosMascotas.isEmpty()) {
            modeloTabla.addRow(new Object[]{
                "No hay", "mascotas", "registradas",
                "", "", "Use 'Agregar Mascotas'"
            });
            return;
        }

        for (Mascota m : todosMascotas) {
            if (m == null) continue;

            modeloTabla.addRow(new Object[]{
                String.valueOf(m.getIdMascota()),
                m.getNombre() != null ? m.getNombre() : "",
                m.getColor() != null ? m.getColor() : "",
                m.getEdad(),
                m.getPeso(),
                String.valueOf(m.getIdCliente())
            });
        }

        System.out.println("✅ " + todosMascotas.size() + " mascotas cargadas");

    } catch (Exception e) {
        System.out.println("❌ Error cargando mascotas: " + e.getMessage());
        modeloTabla.addRow(new Object[]{
            "Error", "cargando", "datos",
            e.getMessage(), "", ""
        });
    }
}
     private void configurarBusqueda() {
    jTextField1.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            filtrarMascotas();
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            filtrarMascotas();
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            filtrarMascotas();
        }
    });
}

private void filtrarMascotas() {
    String texto = jTextField1.getText().trim().toLowerCase();
    modeloTabla.setRowCount(0);

    if (texto.isEmpty()) {
        for (Mascota m : todosMascotas) {
            if (m == null) continue;
            modeloTabla.addRow(new Object[]{
                String.valueOf(m.getIdMascota()),
                m.getNombre() != null ? m.getNombre() : "",
                m.getColor() != null ? m.getColor() : "",
                m.getEdad(),
                m.getPeso(),
                String.valueOf(m.getIdCliente())
            });
        }
        return;
    }

    int encontrados = 0;
    for (Mascota m : todosMascotas) {
        if (m != null && m.getNombre() != null &&
            m.getNombre().toLowerCase().contains(texto)) {
            modeloTabla.addRow(new Object[]{
                String.valueOf(m.getIdMascota()),
                m.getNombre(),
                m.getColor() != null ? m.getColor() : "",
                m.getEdad(),
                m.getPeso(),
                String.valueOf(m.getIdCliente())
            });
            encontrados++;
        }
    }

    if (encontrados == 0) {
        modeloTabla.addRow(new Object[]{
            "No se", "encontraron", "mascotas con",
            "el criterio:", "'" + jTextField1.getText() + "'", ""
        });
    }
}
private void configurarBotones() {
    jButton3.addActionListener(e -> {
        cargarDatosDesdeArchivo();
        JOptionPane.showMessageDialog(this,
            "Tabla de mascotas actualizada",
            "Actualización", JOptionPane.INFORMATION_MESSAGE);
    });

    jButton4.addActionListener(e -> this.dispose());

    // Botón Modificar
    jButton1.addActionListener(e -> modificarMascotaSeleccionada());

    // Botón Eliminar
    jButton2.addActionListener(e -> eliminarMascotaSeleccionada());
}

private void modificarMascotaSeleccionada() {
    int filaSeleccionada = jTable1.getSelectedRow();

    if (filaSeleccionada == -1) {
        JOptionPane.showMessageDialog(this,
            "Por favor, seleccione una mascota para modificar",
            "Selección requerida",
            JOptionPane.WARNING_MESSAGE);
        return;
    }

    int rowIndex = jTable1.convertRowIndexToModel(filaSeleccionada);

    String idStr = (String) modeloTabla.getValueAt(rowIndex, 0);
    String nombreActual = (String) modeloTabla.getValueAt(rowIndex, 1);
    String colorActual = (String) modeloTabla.getValueAt(rowIndex, 2);
    String edadActual = String.valueOf(modeloTabla.getValueAt(rowIndex, 3));
    String pesoActual = String.valueOf(modeloTabla.getValueAt(rowIndex, 4));
    String idClienteActual = (String) modeloTabla.getValueAt(rowIndex, 5);

    JPanel panel = new JPanel(new GridLayout(0, 2));
    JTextField txtNombre = new JTextField(nombreActual);
    JTextField txtColor = new JTextField(colorActual);
    JTextField txtEdad = new JTextField(edadActual);
    JTextField txtPeso = new JTextField(pesoActual);
    JTextField txtIdCliente = new JTextField(idClienteActual);

    panel.add(new JLabel("Nombre:"));
    panel.add(txtNombre);
    panel.add(new JLabel("Color:"));
    panel.add(txtColor);
    panel.add(new JLabel("Edad (1-25):"));
    panel.add(txtEdad);
    panel.add(new JLabel("Peso (kg):"));
    panel.add(txtPeso);
    panel.add(new JLabel("ID Cliente:"));
    panel.add(txtIdCliente);

    int result = JOptionPane.showConfirmDialog(
        this,
        panel,
        "Modificar Mascota ID: " + idStr,
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (result == JOptionPane.OK_OPTION) {
        try {
            String nuevoNombre = txtNombre.getText().trim();
            String nuevoColor = txtColor.getText().trim();
            int nuevaEdad = Integer.parseInt(txtEdad.getText().trim());
            float nuevoPeso = Float.parseFloat(txtPeso.getText().trim());
            int nuevoIdCliente = Integer.parseInt(txtIdCliente.getText().trim());

            if (nuevoNombre.isEmpty()) {
                throw new IllegalArgumentException("El nombre no puede estar vacío.");
            }
            if (nuevaEdad < 1 || nuevaEdad > 25) {
                throw new IllegalArgumentException("La edad debe estar entre 1 y 25 años.");
            }
            if (nuevoPeso <= 0) {
                throw new IllegalArgumentException("El peso debe ser mayor que cero.");
            }
            if (nuevoIdCliente <= 0) {
                throw new IllegalArgumentException("El ID de cliente debe ser positivo.");
            }

            int idMascota = Integer.parseInt(idStr);
            Mascota mascotaModificar = null;
            if (todosMascotas != null) {
                for (Mascota m : todosMascotas) {
                    if (m.getIdMascota() == idMascota) {
                        mascotaModificar = m;
                        break;
                    }
                }
            }

            if (mascotaModificar == null) {
                JOptionPane.showMessageDialog(this,
                    "No se encontró la mascota en la lista interna.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            mascotaModificar.setNombre(nuevoNombre);
            mascotaModificar.setColor(nuevoColor);
            mascotaModificar.setEdad(nuevaEdad);
            mascotaModificar.setPeso(nuevoPeso);
            mascotaModificar.setIdCliente(nuevoIdCliente);

            if (fachada != null) {
                fachada.actualizarMascota(mascotaModificar);
            } else {
                System.out.println("⚠️ Fachada nula: no se pudo actualizar en archivo.");
            }

            modeloTabla.setValueAt(nuevoNombre, rowIndex, 1);
            modeloTabla.setValueAt(nuevoColor, rowIndex, 2);
            modeloTabla.setValueAt(nuevaEdad, rowIndex, 3);
            modeloTabla.setValueAt(nuevoPeso, rowIndex, 4);
            modeloTabla.setValueAt(String.valueOf(nuevoIdCliente), rowIndex, 5);

            JOptionPane.showMessageDialog(this,
                "Mascota actualizada correctamente.",
                "Actualización exitosa",
                JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Error en formato numérico (edad/peso/ID cliente).",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Error de validación",
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al actualizar mascota: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}

private void eliminarMascotaSeleccionada() {
    int filaSeleccionada = jTable1.getSelectedRow();

    if (filaSeleccionada == -1) {
        JOptionPane.showMessageDialog(this,
            "Por favor, seleccione una mascota para eliminar",
            "Selección requerida",
            JOptionPane.WARNING_MESSAGE);
        return;
    }

    int rowIndex = jTable1.convertRowIndexToModel(filaSeleccionada);

    String idStr = (String) modeloTabla.getValueAt(rowIndex, 0);
    String nombre = (String) modeloTabla.getValueAt(rowIndex, 1);

    int confirmacion = JOptionPane.showConfirmDialog(this,
        "¿Está seguro de eliminar la mascota?\n\n" +
        "ID: " + idStr + "\n" +
        "Nombre: " + nombre,
        "Confirmar eliminación",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE);

    if (confirmacion == JOptionPane.YES_OPTION) {
        try {
            int idMascota = Integer.parseInt(idStr);

            Mascota mascotaAEliminar = null;
            if (todosMascotas != null) {
                for (Mascota m : todosMascotas) {
                    if (m.getIdMascota() == idMascota) {
                        mascotaAEliminar = m;
                        break;
                    }
                }
            }

            if (mascotaAEliminar != null) {
                todosMascotas.remove(mascotaAEliminar);

                if (fachada != null) {
                    fachada.eliminarMascota(idMascota);
                } else {
                    System.out.println("⚠️ Fachada nula: no se pudo eliminar en archivo.");
                }

                modeloTabla.removeRow(rowIndex);

                JOptionPane.showMessageDialog(this,
                    "Mascota eliminada correctamente.",
                    "Eliminación exitosa",
                    JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "ID de mascota inválido.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al eliminar mascota: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}

// Método para agregar una mascota a la tabla desde otras ventanas
    public void agregarMascotaATabla(String id, String nombre, String raza,
                                     String edad, String peso, String idCliente) {

        if (modeloTabla == null) {
            configurarTabla();
        }

        modeloTabla.addRow(new Object[] {
            id,
            nombre,
            "Perro",      // Tipo fijo por ahora; luego puedes parametrizar
            raza,
            edad,
            peso,
            idCliente
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Gestionar Clientes");

        jPanel1.setBackground(new java.awt.Color(255, 204, 153));

        jLabel1.setText("Buscar Mascotas");

        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Nombre", "Tipo", "Raza", "Edad", "Peso", "IDCliente"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jButton1.setText("Modificar");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Eliminar");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("Actualizar");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setText("Cerrar");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 588, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)
                        .addGap(9, 9, 9)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 308, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4))
                .addContainerGap(13, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton4ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(TablaMascotas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TablaMascotas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TablaMascotas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TablaMascotas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TablaMascotas().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
