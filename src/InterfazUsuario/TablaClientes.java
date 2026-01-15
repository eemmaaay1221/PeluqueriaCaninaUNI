package InterfazUsuario;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

import fachadas.FachadaArchivos;
import ObjetosPeluqueria.Cliente;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.ActionEvent;
import java.awt.GridLayout;

/**
 *
 * @author Usuario
 */
public class TablaClientes extends javax.swing.JFrame {

    private DefaultTableModel modeloTabla;
    private FachadaArchivos fachada;
    private List<Cliente> todosClientes;

    /**
     * Creates new form TablaClientes
     */
    public TablaClientes() {
        initComponents();
        configurarTabla();
        configurarFachada();
        cargarDatosDesdeArchivo();
        configurarListeners();
        configurarBotones();
    }

    private void configurarFachada() {
        try {
            fachada = new FachadaArchivos();
            System.out.println("Fachada inicializada para TablaClientes");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al conectar con la base de datos: " + e.getMessage(),
                "Error de conexión",
                JOptionPane.ERROR_MESSAGE);
            System.out.println("Error inicializando fachada: " + e.getMessage());
        }
    }

    private void configurarTabla() {
        // Configurar modelo de tabla
        String[] columnas = {"ID", "Cédula", "Nombre", "Teléfono", "Email", "Dirección"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        jTable1.setModel(modeloTabla);
        jTable1.setRowHeight(25);
    }

    private void configurarListeners() {
        // Listener para búsqueda en tiempo real
        jTextField1.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                buscarClientes();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                buscarClientes();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                buscarClientes();
            }
        });
    }

    private void configurarBotones() {
        // Configurar acción del botón Actualizar
        jButton3.addActionListener((ActionEvent e) -> {
            actualizarTabla();
            JOptionPane.showMessageDialog(this, 
                "Tabla actualizada correctamente", 
                "Actualización", 
                JOptionPane.INFORMATION_MESSAGE);
        });

        // Configurar acción del botón Cerrar
        jButton4.addActionListener((ActionEvent e) -> {
            this.dispose();
        });

        // Configurar botón Modificar (puedes implementar la funcionalidad)
        jButton1.addActionListener((ActionEvent e) -> {
            modificarClienteSeleccionado();
        });

        // Configurar botón Eliminar
        jButton2.addActionListener((ActionEvent e) -> {
            eliminarClienteSeleccionado();
        });
    }

    private void cargarDatosDesdeArchivo() {
        System.out.println("\n CARGANDO CLIENTES DESDE ARCHIVO");
        
        // Limpiar tabla
        modeloTabla.setRowCount(0);
        
        try {
            if (fachada == null) {
                throw new Exception("No se pudo conectar a la base de datos");
            }
            
            // Obtener todos los clientes - Convertir Vector a ArrayList
            todosClientes = new ArrayList<>();
            java.util.Vector<Cliente> clientesVector = fachada.listarClientes();
            
            if (clientesVector != null) {
                // Convertir Vector a ArrayList
                for (Cliente cliente : clientesVector) {
                    todosClientes.add(cliente);
                }
            }
            
            if (todosClientes == null || todosClientes.isEmpty()) {
                modeloTabla.addRow(new Object[]{
                    "No hay", "clientes", "registrados", 
                    "", "Use 'Agregar Clientes'", "para comenzar"
                });
                return;
            }
            
            // Mostrar todos los clientes usando ArrayList
            for (Cliente cliente : todosClientes) {
                if (cliente != null && cliente.getIdCliente() > 0) {
                    modeloTabla.addRow(new Object[]{
                        String.valueOf(cliente.getIdCliente()),
                        cliente.getCedula() != null ? cliente.getCedula() : "",
                        cliente.getNombre() != null ? cliente.getNombre() : "",
                        cliente.getTelefono() != null ? cliente.getTelefono() : "",
                        cliente.getEmail() != null ? cliente.getEmail() : "",
                        cliente.getDireccion() != null ? cliente.getDireccion() : ""
                    });
                }
            }
            
            System.out.println("✅ " + todosClientes.size() + " clientes cargados");
            
        } catch (Exception e) {
            System.out.println(" Error cargando clientes: " + e.getMessage());
            modeloTabla.addRow(new Object[]{
                "Error", "cargando", "datos", 
                e.getMessage(), "", ""
            });
        }
    }

    private void buscarClientes() {
        String textoBusqueda = jTextField1.getText().trim().toLowerCase();
        
        if (textoBusqueda.isEmpty()) {
            // Si no hay texto, mostrar todos los clientes
            cargarDatosDesdeArchivo();
            return;
        }
        
        // Filtrar por cédula o nombre
        modeloTabla.setRowCount(0);
        int encontrados = 0;
        
        if (todosClientes != null) {
            // Usar ArrayList para iterar
            for (Cliente cliente : todosClientes) {
                if (cliente != null) {
                    // Buscar en cédula (prioridad)
                    String cedula = cliente.getCedula() != null ? cliente.getCedula().toLowerCase() : "";
                    String nombre = cliente.getNombre() != null ? cliente.getNombre().toLowerCase() : "";
                    
                    if (cedula.contains(textoBusqueda) || nombre.contains(textoBusqueda)) {
                        modeloTabla.addRow(new Object[]{
                            String.valueOf(cliente.getIdCliente()),
                            cliente.getCedula() != null ? cliente.getCedula() : "",
                            cliente.getNombre() != null ? cliente.getNombre() : "",
                            cliente.getTelefono() != null ? cliente.getTelefono() : "",
                            cliente.getEmail() != null ? cliente.getEmail() : "",
                            cliente.getDireccion() != null ? cliente.getDireccion() : ""
                        });
                        encontrados++;
                    }
                }
            }
        }
        
        if (encontrados == 0) {
            modeloTabla.addRow(new Object[]{
                "No se", "encontraron", "clientes con", 
                "el criterio:", "'" + jTextField1.getText() + "'", ""
            });
        }
    }

    private void actualizarTabla() {
        cargarDatosDesdeArchivo();
        jTextField1.setText(""); // Limpiar campo de búsqueda
    }

    private void modificarClienteSeleccionado() {
        int filaSeleccionada = jTable1.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this,
                "Por favor, seleccione un cliente para modificar",
                "Selección requerida",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // En caso de que la tabla tenga un RowSorter activo
        int rowIndex = jTable1.convertRowIndexToModel(filaSeleccionada);

        String idClienteStr = (String) modeloTabla.getValueAt(rowIndex, 0);
        String cedulaActual = (String) modeloTabla.getValueAt(rowIndex, 1);
        String nombreActual = (String) modeloTabla.getValueAt(rowIndex, 2);
        String telefonoActual = (String) modeloTabla.getValueAt(rowIndex, 3);
        String emailActual = (String) modeloTabla.getValueAt(rowIndex, 4);
        String direccionActual = (String) modeloTabla.getValueAt(rowIndex, 5);

        JPanel panel = new JPanel(new GridLayout(0, 2));
        JTextField txtCedula = new JTextField(cedulaActual);
        JTextField txtNombre = new JTextField(nombreActual);
        JTextField txtTelefono = new JTextField(telefonoActual);
        JTextField txtEmail = new JTextField(emailActual);
        JTextField txtDireccion = new JTextField(direccionActual);

        panel.add(new JLabel("Cédula:"));
        panel.add(txtCedula);
        panel.add(new JLabel("Nombre:"));
        panel.add(txtNombre);
        panel.add(new JLabel("Teléfono (10 dígitos):"));
        panel.add(txtTelefono);
        panel.add(new JLabel("Email:"));
        panel.add(txtEmail);
        panel.add(new JLabel("Dirección:"));
        panel.add(txtDireccion);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Modificar Cliente ID: " + idClienteStr,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                String nuevaCedula = txtCedula.getText().trim();
                String nuevoNombre = txtNombre.getText().trim();
                String nuevoTelefono = txtTelefono.getText().trim();
                String nuevoEmail = txtEmail.getText().trim();
                String nuevaDireccion = txtDireccion.getText().trim();

                if (nuevoNombre.isEmpty()) {
                    throw new IllegalArgumentException("El nombre no puede estar vacío.");
                }
                if (nuevaCedula.isEmpty()) {
                    throw new IllegalArgumentException("La cédula no puede estar vacía.");
                }
                if (!nuevoTelefono.matches("\\d{10}")) {
                    throw new IllegalArgumentException("El teléfono debe tener exactamente 10 dígitos numéricos.");
                }
                if (!nuevoEmail.contains("@") || !nuevoEmail.contains(".")) {
                    throw new IllegalArgumentException("El email no tiene un formato válido.");
                }

                int idCliente = Integer.parseInt(idClienteStr);
                Cliente clienteModificar = null;
                if (todosClientes != null) {
                    for (Cliente c : todosClientes) {
                        if (c.getIdCliente() == idCliente) {
                            clienteModificar = c;
                            break;
                        }
                    }
                }

                if (clienteModificar == null) {
                    JOptionPane.showMessageDialog(this,
                        "No se encontró el cliente en la lista interna.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }

                clienteModificar.setCedula(nuevaCedula);
                clienteModificar.setNombre(nuevoNombre);
                clienteModificar.setTelefono(nuevoTelefono);
                clienteModificar.setEmail(nuevoEmail);
                clienteModificar.setDireccion(nuevaDireccion);

                if (fachada != null) {
                    fachada.actualizarCliente(clienteModificar);
                } else {
                    System.out.println("⚠️ Fachada nula: no se pudo actualizar en archivo.");
                }

                // Actualizar tabla
                modeloTabla.setValueAt(nuevaCedula, rowIndex, 1);
                modeloTabla.setValueAt(nuevoNombre, rowIndex, 2);
                modeloTabla.setValueAt(nuevoTelefono, rowIndex, 3);
                modeloTabla.setValueAt(nuevoEmail, rowIndex, 4);
                modeloTabla.setValueAt(nuevaDireccion, rowIndex, 5);

                JOptionPane.showMessageDialog(this,
                    "Cliente actualizado correctamente.",
                    "Actualización exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "ID del cliente inválido.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Error de validación",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error al actualizar cliente: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void eliminarClienteSeleccionado() {
        int filaSeleccionada = jTable1.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this,
                "Por favor, seleccione un cliente para eliminar",
                "Selección requerida",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int rowIndex = jTable1.convertRowIndexToModel(filaSeleccionada);

        String idClienteStr = (String) modeloTabla.getValueAt(rowIndex, 0);
        String nombreCliente = (String) modeloTabla.getValueAt(rowIndex, 2);

        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de eliminar al cliente?\n\n" +
            "ID: " + idClienteStr + "\n" +
            "Nombre: " + nombreCliente,
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                int idCliente = Integer.parseInt(idClienteStr);

                Cliente clienteAEliminar = null;
                if (todosClientes != null) {
                    for (Cliente cliente : todosClientes) {
                        if (cliente.getIdCliente() == idCliente) {
                            clienteAEliminar = cliente;
                            break;
                        }
                    }
                }

                if (clienteAEliminar != null) {
                    // Eliminar del ArrayList
                    todosClientes.remove(clienteAEliminar);

                    // Eliminar en archivo binario
                    if (fachada != null) {
                        fachada.eliminarCliente(idCliente);
                    } else {
                        System.out.println("⚠️ Fachada nula: no se pudo eliminar en archivo.");
                    }

                    // Eliminar de la tabla
                    modeloTabla.removeRow(rowIndex);

                    JOptionPane.showMessageDialog(this,
                        "Cliente eliminado:\n" +
                        "ID: " + idClienteStr + "\n" +
                        "Nombre: " + nombreCliente + "\n\n" +
                        "El registro fue eliminado también del archivo.",
                        "Cliente eliminado",
                        JOptionPane.INFORMATION_MESSAGE);
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "ID del cliente inválido.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error al eliminar cliente: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Método para agregar clientes desde otras ventanas
    // MÉTODO CORREGIDO:
public void agregarClienteATabla(String id, String nombre, String cedula, String telefono, String email, String direccion) {
    modeloTabla.addRow(new Object[]{id, cedula, nombre, telefono, email, direccion});
    
    // 2. También lo agregamos a la lista interna para que funcione la búsqueda
    if (todosClientes != null) {
        try {
            Cliente nuevoCliente = new Cliente();
            nuevoCliente.setIdCliente(Integer.parseInt(id));
            nuevoCliente.setNombre(nombre);
            nuevoCliente.setCedula(cedula); // <--- Ahora sí se guarda
            nuevoCliente.setTelefono(telefono);
            nuevoCliente.setEmail(email);
            nuevoCliente.setDireccion(direccion);
            todosClientes.add(nuevoCliente);
        } catch (NumberFormatException e) {
            System.out.println("Error al agregar cliente: ID no numérico");
        }
    }
}
    
    // Método para buscar cliente por cédula usando ArrayList
    public Cliente buscarClientePorCedula(String cedula) {
        if (todosClientes == null || cedula == null || cedula.trim().isEmpty()) {
            return null;
        }
        
        for (Cliente cliente : todosClientes) {
            if (cliente.getCedula() != null && cliente.getCedula().equals(cedula.trim())) {
                return cliente;
            }
        }
        return null;
    }
    
    // Método para buscar cliente por ID usando ArrayList
    public Cliente buscarClientePorId(int id) {
        if (todosClientes == null) {
            return null;
        }
        
        for (Cliente cliente : todosClientes) {
            if (cliente.getIdCliente() == id) {
                return cliente;
            }
        }
        return null;
    }
    
    // Método para obtener todos los clientes como ArrayList
    public List<Cliente> obtenerTodosClientes() {
        return new ArrayList<>(todosClientes); // Devuelve una copia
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
        setSize(new java.awt.Dimension(900, 600));

        jPanel1.setBackground(new java.awt.Color(255, 204, 153));

        jLabel1.setText("Buscar Cliente");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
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
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Cédula", "Nombre", "Teléfono", "Email", "Dirección"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jButton1.setText("Modificar");

        jButton2.setText("Eliminar");

        jButton3.setText("Actualizar");

        jButton4.setText("Cerrar");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 648, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)
                        .addGap(20, 20, 20)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4))
                .addContainerGap(8, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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

        jPanel3.getAccessibleContext().setAccessibleName("panelTabla");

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

        jPanel1.getAccessibleContext().setAccessibleName("panelPrincipal");

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
            java.util.logging.Logger.getLogger(TablaClientes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TablaClientes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TablaClientes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TablaClientes.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TablaClientes().setVisible(true);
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
