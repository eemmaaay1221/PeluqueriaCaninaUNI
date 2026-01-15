
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package InterfazUsuario;

import fachadas.FachadaArchivos;
import ObjetosPeluqueria.Servicio;
import excepciones.FachadaException;
import javax.swing.*;

/**
 *
 * @author Usuario
 */
public class CapturaServicios extends javax.swing.JFrame {
    
    private FachadaArchivos fachada;
    
    public CapturaServicios(FachadaArchivos fachada) {
        this.fachada = fachada;
        initComponents();
        configurarVentana();
    }

    public CapturaServicios() {
        initComponents();
        configurarVentana();
    }
    
    private void configurarVentana() {
        setTitle("Captura de Servicios - Peluquería Canina");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Configurar combo boxes
        jComboBoxTipoMascota.removeAllItems();
        jComboBoxTipoMascota.addItem("PERRO");
        jComboBoxTipoMascota.addItem("GATO");
        
        jTextFieldTamano.setText(" "); // Solo limpiar el campo
        jTextFieldTamano.setToolTipText("Ingrese: PEQUEÑO, MEDIANO o GRANDE");
    }
    
    private void limpiarCampos() {
        jTextField1ID.setText("");
        jTextField2Nombre.setText("");
        jComboBoxTipoMascota.setSelectedIndex(0);
        jTextFieldTamano.setText(" ");
        jTextField4Duracion.setText("");
        jTextFieldPrecio.setText("");
        jTextAreaDescripcion.setText("");
        jTextField1ID.requestFocus();
    }
    
    private boolean validarCampos() {
        // Validar ID
        try {
            String idText = jTextField1ID.getText().trim();
            if (idText.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "El ID del servicio es requerido", 
                    "Error de validación", 
                    JOptionPane.ERROR_MESSAGE);
                jTextField1ID.requestFocus();
                return false;
            }
            
            int id = Integer.parseInt(idText);
            if (id <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "El ID debe ser un número positivo", 
                    "Error de validación", 
                    JOptionPane.ERROR_MESSAGE);
                jTextField1ID.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "El ID debe ser un número válido", 
                "Error de validación", 
                JOptionPane.ERROR_MESSAGE);
            jTextField1ID.requestFocus();
            return false;
        }
        
        // Validar nombre
        if (jTextField2Nombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "El nombre del servicio es obligatorio", 
                "Error de validación", 
                JOptionPane.ERROR_MESSAGE);
            jTextField2Nombre.requestFocus();
            return false;
        }
        
        // Validar duración
        try {
            String duracionText = jTextField4Duracion.getText().trim();
            if (duracionText.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "La duración es requerida", 
                    "Error de validación", 
                    JOptionPane.ERROR_MESSAGE);
                jTextField4Duracion.requestFocus();
                return false;
            }
            
            int duracion = Integer.parseInt(duracionText);
            if (duracion <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "La duración debe ser un número positivo en minutos", 
                    "Error de validación", 
                    JOptionPane.ERROR_MESSAGE);
                jTextField4Duracion.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "La duración debe ser un número válido", 
                "Error de validación", 
                JOptionPane.ERROR_MESSAGE);
            jTextField4Duracion.requestFocus();
            return false;
        }
        
        // Validar precio
        try {
            String precioText = jTextFieldPrecio.getText().trim();
            if (precioText.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "El precio es requerido", 
                    "Error de validación", 
                    JOptionPane.ERROR_MESSAGE);
                jTextFieldPrecio.requestFocus();
                return false;
            }
            
            float precio = Float.parseFloat(precioText);
            if (precio <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "El precio debe ser un número positivo", 
                    "Error de validación", 
                    JOptionPane.ERROR_MESSAGE);
                jTextFieldPrecio.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "El precio debe ser un número válido", 
                "Error de validación", 
                JOptionPane.ERROR_MESSAGE);
            jTextFieldPrecio.requestFocus();
            return false;
        }
        
        return true;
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
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jButtonLimpiar = new javax.swing.JButton();
        jButtonGuardar = new javax.swing.JButton();
        jButtonCancelar = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jTextField1ID = new javax.swing.JTextField();
        jTextField2Nombre = new javax.swing.JTextField();
        jTextField4Duracion = new javax.swing.JTextField();
        jComboBoxTipoMascota = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextAreaDescripcion = new javax.swing.JTextArea();
        jLabel6 = new javax.swing.JLabel();
        jTextFieldPrecio = new javax.swing.JTextField();
        jTextFieldTamano = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Ingresar Servicio");

        jPanel1.setBackground(new java.awt.Color(255, 204, 153));

        jLabel1.setText("ID Servicio");

        jLabel2.setText("Nombre");

        jLabel3.setText("Tipo Mascota");

        jButtonLimpiar.setText("Limpiar");
        jButtonLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonLimpiarActionPerformed(evt);
            }
        });

        jButtonGuardar.setText("Guardar");
        jButtonGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonGuardarActionPerformed(evt);
            }
        });

        jButtonCancelar.setText("Cancelar");
        jButtonCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonCancelarActionPerformed(evt);
            }
        });

        jLabel4.setText("Duración");

        jLabel5.setText("Descripción");

        jComboBoxTipoMascota.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jTextAreaDescripcion.setColumns(20);
        jTextAreaDescripcion.setRows(5);
        jScrollPane1.setViewportView(jTextAreaDescripcion);

        jLabel6.setText("Precio");

        jLabel7.setText("Tamaño");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(126, 126, 126)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2)
                    .addComponent(jLabel1)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4)
                    .addComponent(jLabel6)
                    .addComponent(jLabel5)
                    .addComponent(jLabel7))
                .addGap(36, 36, 36)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField1ID, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextFieldPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(150, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jTextField2Nombre, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jComboBoxTipoMascota, 0, 213, Short.MAX_VALUE)
                            .addComponent(jTextField4Duracion, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextFieldTamano))
                        .addGap(0, 0, Short.MAX_VALUE))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jButtonLimpiar)
                        .addGap(135, 135, 135)
                        .addComponent(jButtonGuardar)
                        .addGap(125, 125, 125))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jButtonCancelar)
                        .addGap(227, 227, 227))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1ID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jTextField2Nombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(jComboBoxTipoMascota, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextFieldTamano, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                        .addComponent(jTextField4Duracion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jTextFieldPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButtonLimpiar)
                    .addComponent(jButtonGuardar))
                .addGap(7, 7, 7)
                .addComponent(jButtonCancelar)
                .addGap(42, 42, 42))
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

    private void jButtonGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonGuardarActionPerformed
try {
            // Validar campos
            if (!validarCampos()) {
                return;
            }
            
            // Obtener valores
            String id = jTextField1ID.getText().trim();
            String nombre = jTextField2Nombre.getText().trim();
            String tipoMascota = (String) jComboBoxTipoMascota.getSelectedItem();
            String tamaño = (String) jTextFieldTamano.getText().trim();
            String duracion = jTextField4Duracion.getText().trim();
            String precio = jTextFieldPrecio.getText().trim();
            String descripcion = jTextAreaDescripcion.getText().trim();
            
            // Crear servicio
            Servicio servicio = new Servicio(
                Integer.parseInt(id), 
                nombre, 
                descripcion, 
                Integer.parseInt(duracion));
            
            // Verificar si ya existe el servicio
            boolean existe = false;
            if (fachada != null) {
                try {
                    for (Servicio s : fachada.listarServicios()) {
                        if (s.getIdServicio() == servicio.getIdServicio()) {
                            existe = true;
                            break;
                        }
                    }
                    
                    if (existe) {
                        int respuesta = JOptionPane.showConfirmDialog(this,
                            "Ya existe un servicio con ID " + servicio.getIdServicio() + 
                            ". ¿Desea sobrescribirlo?",
                            "Servicio existente",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);
                        
                        if (respuesta != JOptionPane.YES_OPTION) {
                            return;
                        }
                    }
                    
                    // Guardar usando la fachada
                    fachada.registrarServicio(servicio);
                    
                    JOptionPane.showMessageDialog(this,
                        "Servicio guardado exitosamente\n" +
                        "ID: " + id + "\n" +
                        "Nombre: " + nombre + "\n" +
                        "Tipo: " + tipoMascota + "\n" +
                        "Tamaño: " + tamaño + "\n" +
                        "Duración: " + duracion + " minutos\n" +
                        "Precio: $" + precio + "\n\n" +
                        "Los datos se han guardado permanentemente.\n" +
                        "Al reiniciar el programa, el servicio seguirá disponible.", 
                        "Éxito", 
                        JOptionPane.INFORMATION_MESSAGE);

                    // Limpiar campos
                    limpiarCampos();
                    
                } catch (FachadaException e) {
                    JOptionPane.showMessageDialog(this,
                        "Error al guardar el servicio en el sistema:\n" + e.getMessage(),
                        "Error del Sistema",
                        JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "No hay conexión con el sistema de archivos",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Error en formato numérico: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, 
                "Error de validación:\n" + e.getMessage(), 
                "Datos Inválidos", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error inesperado: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }                                                 
    }//GEN-LAST:event_jButtonGuardarActionPerformed

    private void jButtonLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonLimpiarActionPerformed
        limpiarCampos();
    }//GEN-LAST:event_jButtonLimpiarActionPerformed

    private void jButtonCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonCancelarActionPerformed
        this.dispose();
    }//GEN-LAST:event_jButtonCancelarActionPerformed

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
            java.util.logging.Logger.getLogger(CapturaServicios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CapturaServicios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CapturaServicios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CapturaServicios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CapturaServicios().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButtonCancelar;
    private javax.swing.JButton jButtonGuardar;
    private javax.swing.JButton jButtonLimpiar;
    private javax.swing.JComboBox<String> jComboBoxTipoMascota;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextArea jTextAreaDescripcion;
    private javax.swing.JTextField jTextField1ID;
    private javax.swing.JTextField jTextField2Nombre;
    private javax.swing.JTextField jTextField4Duracion;
    private javax.swing.JTextField jTextFieldPrecio;
    private javax.swing.JTextField jTextFieldTamano;
    // End of variables declaration//GEN-END:variables
}
