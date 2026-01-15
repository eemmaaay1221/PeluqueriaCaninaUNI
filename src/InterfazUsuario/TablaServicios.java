/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package InterfazUsuario;

import fachadas.FachadaArchivos;
import ObjetosPeluqueria.Servicio;
import excepciones.FachadaException;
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
public class TablaServicios extends javax.swing.JFrame {

    private DefaultTableModel modeloTabla;
    private FachadaArchivos fachada;
    private List<Servicio> todosServicios;

    /**
     * Creates new form TablaServicios
     */
    public TablaServicios() {
        initComponents();
        configurarTabla();
        configurarFachada();
        cargarDatosDesdeArchivo();
        configurarListeners();
        configurarBotones();
        setLocationRelativeTo(null); // Centrar ventana
    }

    private void configurarFachada() {
        try {
            fachada = new FachadaArchivos();
            System.out.println("Fachada inicializada para TablaServicios");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al conectar con la base de datos: " + e.getMessage(),
                "Error de conexión",
                JOptionPane.ERROR_MESSAGE);
            System.out.println("Error inicializando fachada: " + e.getMessage());
        }
    }

    private void configurarTabla() {
        // Configurar modelo de tabla con las columnas correctas
        String[] columnas = {"ID", "Nombre", "Tipo Mascota", "Tamaño", "Duración (min)", "Precio", "Descripción"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hacer todas las celdas no editables
            }
        };
        
        jTable1.setModel(modeloTabla);
        jTable1.setRowHeight(25);
        
        // Ajustar ancho de columnas
        jTable1.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        jTable1.getColumnModel().getColumn(1).setPreferredWidth(150); // Nombre
        jTable1.getColumnModel().getColumn(2).setPreferredWidth(80);  // Tipo Mascota
        jTable1.getColumnModel().getColumn(3).setPreferredWidth(80);  // Tamaño
        jTable1.getColumnModel().getColumn(4).setPreferredWidth(80);  // Duración
        jTable1.getColumnModel().getColumn(5).setPreferredWidth(80);  // Precio
        jTable1.getColumnModel().getColumn(6).setPreferredWidth(200); // Descripción
    }

    private void configurarListeners() {
        // Listener para búsqueda en tiempo real
        jTextField1.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                buscarServicios();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                buscarServicios();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                buscarServicios();
            }
        });
    }

    private void configurarBotones() {
        // Configurar acción del botón Actualizar
        jButton3.addActionListener((ActionEvent e) -> {
            actualizarTabla();
            JOptionPane.showMessageDialog(this, 
                "Tabla de servicios actualizada correctamente", 
                "Actualización", 
                JOptionPane.INFORMATION_MESSAGE);
        });

        // Configurar acción del botón Cerrar
        jButton4.addActionListener((ActionEvent e) -> {
            this.dispose();
        });

        // Configurar botón Modificar
        jButton1.addActionListener((ActionEvent e) -> {
            modificarServicioSeleccionado();
        });

        // Configurar botón Eliminar
        jButton2.addActionListener((ActionEvent e) -> {
            eliminarServicioSeleccionado();
        });
    }

    private void cargarDatosDesdeArchivo() {
        System.out.println("\n📋 CARGANDO SERVICIOS DESDE ARCHIVO");
        
        // Limpiar tabla
        modeloTabla.setRowCount(0);
        
        try {
            if (fachada == null) {
                throw new Exception("No se pudo conectar a la base de datos");
            }
            
            // Obtener todos los servicios - Convertir Vector a ArrayList
            todosServicios = new ArrayList<>();
            java.util.Vector<Servicio> serviciosVector = fachada.listarServicios();
            
            if (serviciosVector != null) {
                // Convertir Vector a ArrayList
                for (Servicio servicio : serviciosVector) {
                    todosServicios.add(servicio);
                }
            }
            
            if (todosServicios == null || todosServicios.isEmpty()) {
                modeloTabla.addRow(new Object[]{
                    "No hay", "servicios", "registrados", 
                    "", "Use 'Ingresar Servicios'", "para comenzar", ""
                });
                System.out.println("ℹ️  No hay servicios registrados");
                return;
            }
            
            // Mostrar todos los servicios usando ArrayList
            for (Servicio servicio : todosServicios) {
                if (servicio != null && servicio.getIdServicio() > 0) {
                    modeloTabla.addRow(new Object[]{
                        String.valueOf(servicio.getIdServicio()),
                        servicio.getNombre() != null ? servicio.getNombre() : "",
                        servicio.getTipoMascota() != null ? servicio.getTipoMascota() : "",
                        servicio.getTamanoMascota() != null ? servicio.getTamanoMascota() : "",
                        String.valueOf(servicio.getDuracionMin()),
                        "$" + String.format("%.2f", servicio.getPrecio()),
                        servicio.getDescripcion() != null ? servicio.getDescripcion() : ""
                    });
                }
            }
            
            System.out.println("✅ " + todosServicios.size() + " servicios cargados");
            
        } catch (FachadaException e) {
            System.out.println("❌ Error cargando servicios: " + e.getMessage());
            modeloTabla.addRow(new Object[]{
                "Error", "cargando", "datos", 
                e.getMessage(), "", "", ""
            });
            JOptionPane.showMessageDialog(this,
                "Error al cargar servicios: " + e.getMessage(),
                "Error de carga",
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            System.out.println("❌ Error inesperado: " + e.getMessage());
            modeloTabla.addRow(new Object[]{
                "Error", "inesperado", "", 
                e.getMessage(), "", "", ""
            });
        }
    }

    private void buscarServicios() {
        String textoBusqueda = jTextField1.getText().trim().toLowerCase();
        
        if (textoBusqueda.isEmpty()) {
            // Si no hay texto, mostrar todos los servicios
            cargarDatosDesdeArchivo();
            return;
        }
        
        // Filtrar por nombre, tipo o descripción
        modeloTabla.setRowCount(0);
        int encontrados = 0;
        
        if (todosServicios != null) {
            for (Servicio servicio : todosServicios) {
                if (servicio != null) {
                    String nombre = servicio.getNombre() != null ? servicio.getNombre().toLowerCase() : "";
                    String tipo = servicio.getTipoMascota() != null ? servicio.getTipoMascota().toLowerCase() : "";
                    String tamaño = servicio.getTamanoMascota() != null ? servicio.getTamanoMascota().toLowerCase() : "";
                    String descripcion = servicio.getDescripcion() != null ? servicio.getDescripcion().toLowerCase() : "";
                    String id = String.valueOf(servicio.getIdServicio());
                    
                    if (nombre.contains(textoBusqueda) || 
                        tipo.contains(textoBusqueda) || 
                        tamaño.contains(textoBusqueda) ||
                        descripcion.contains(textoBusqueda) ||
                        id.contains(textoBusqueda)) {
                        
                        modeloTabla.addRow(new Object[]{
                            String.valueOf(servicio.getIdServicio()),
                            servicio.getNombre() != null ? servicio.getNombre() : "",
                            servicio.getTipoMascota() != null ? servicio.getTipoMascota() : "",
                            servicio.getTamanoMascota() != null ? servicio.getTamanoMascota() : "",
                            String.valueOf(servicio.getDuracionMin()),
                            "$" + String.format("%.2f", servicio.getPrecio()),
                            servicio.getDescripcion() != null ? servicio.getDescripcion() : ""
                        });
                        encontrados++;
                    }
                }
            }
        }
        
        if (encontrados == 0) {
            modeloTabla.addRow(new Object[]{
                "No se", "encontraron", "servicios con", 
                "el criterio:", "'" + jTextField1.getText() + "'", "", ""
            });
        }
    }

    private void actualizarTabla() {
        cargarDatosDesdeArchivo();
        jTextField1.setText(""); // Limpiar campo de búsqueda
    }

    private void modificarServicioSeleccionado() {
        int filaSeleccionada = jTable1.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this,
                "Por favor, seleccione un servicio para modificar",
                "Selección requerida",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int rowIndex = jTable1.convertRowIndexToModel(filaSeleccionada);
        String idServicioStr = (String) modeloTabla.getValueAt(rowIndex, 0);

        try {
            int idServicio = Integer.parseInt(idServicioStr);
            Servicio servicio = buscarServicioPorId(idServicio);

            if (servicio == null) {
                JOptionPane.showMessageDialog(this,
                    "No se encontró el servicio en la lista interna.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            String nombreActual = servicio.getNombre();
            String tipoActual = servicio.getTipoMascota();
            String tamanoActual = servicio.getTamanoMascota();
            String duracionActual = String.valueOf(servicio.getDuracionMin());
            String precioActual = String.valueOf(servicio.getPrecio());
            String descripcionActual = servicio.getDescripcion() != null ? servicio.getDescripcion() : "";

            JPanel panel = new JPanel(new GridLayout(0, 2));
            JTextField txtNombre = new JTextField(nombreActual);
            JTextField txtTipo = new JTextField(tipoActual);
            JTextField txtTamano = new JTextField(tamanoActual);
            JTextField txtDuracion = new JTextField(duracionActual);
            JTextField txtPrecio = new JTextField(precioActual);
            JTextField txtDescripcion = new JTextField(descripcionActual);

            panel.add(new JLabel("Nombre:"));
            panel.add(txtNombre);
            panel.add(new JLabel("Tipo mascota (PERRO/GATO):"));
            panel.add(txtTipo);
            panel.add(new JLabel("Tamaño (PEQUEÑO/MEDIANO/GRANDE):"));
            panel.add(txtTamano);
            panel.add(new JLabel("Duración (min):"));
            panel.add(txtDuracion);
            panel.add(new JLabel("Precio:"));
            panel.add(txtPrecio);
            panel.add(new JLabel("Descripción:"));
            panel.add(txtDescripcion);

            int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Modificar Servicio ID: " + idServicioStr,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (result == JOptionPane.OK_OPTION) {
                String nuevoNombre = txtNombre.getText().trim();
                String nuevoTipo = txtTipo.getText().trim();
                String nuevoTamano = txtTamano.getText().trim();
                String nuevaDuracionStr = txtDuracion.getText().trim();
                String nuevoPrecioStr = txtPrecio.getText().trim();
                String nuevaDescripcion = txtDescripcion.getText().trim();

                if (nuevoNombre.isEmpty()) {
                    throw new IllegalArgumentException("El nombre no puede estar vacío.");
                }

                int nuevaDuracion = Integer.parseInt(nuevaDuracionStr);
                if (nuevaDuracion <= 0) {
                    throw new IllegalArgumentException("La duración debe ser mayor que cero.");
                }

                float nuevoPrecio = Float.parseFloat(nuevoPrecioStr);
                if (nuevoPrecio <= 0) {
                    throw new IllegalArgumentException("El precio debe ser mayor que cero.");
                }

                servicio.setNombre(nuevoNombre);
                servicio.setTipoMascota(nuevoTipo);
                servicio.setTamanoMascota(nuevoTamano);
                servicio.setDuracionMin(nuevaDuracion);
                servicio.setPrecio(nuevoPrecio);
                servicio.setDescripcion(nuevaDescripcion);

                if (fachada != null) {
                    fachada.actualizarServicio(servicio);
                } else {
                    System.out.println("⚠️ Fachada nula: no se pudo actualizar en archivo.");
                }

                // Actualizar tabla
                modeloTabla.setValueAt(nuevoNombre, rowIndex, 1);
                modeloTabla.setValueAt(nuevoTipo, rowIndex, 2);
                modeloTabla.setValueAt(nuevoTamano, rowIndex, 3);
                modeloTabla.setValueAt(nuevaDuracion, rowIndex, 4);
                modeloTabla.setValueAt(nuevoPrecio, rowIndex, 5);
                modeloTabla.setValueAt(nuevaDescripcion, rowIndex, 6);

                JOptionPane.showMessageDialog(this,
                    "Servicio actualizado correctamente.",
                    "Actualización exitosa",
                    JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Error en formato numérico (duración/precio/ID).",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Error de validación",
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al actualizar servicio: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void eliminarServicioSeleccionado() {
        int filaSeleccionada = jTable1.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this,
                "Por favor, seleccione un servicio para eliminar",
                "Selección requerida",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int rowIndex = jTable1.convertRowIndexToModel(filaSeleccionada);

        String idServicioStr = (String) modeloTabla.getValueAt(rowIndex, 0);
        String nombreServicio = (String) modeloTabla.getValueAt(rowIndex, 1);

        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de eliminar el servicio?\n\n" +
            "ID: " + idServicioStr + "\n" +
            "Nombre: " + nombreServicio,
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                int idServicio = Integer.parseInt(idServicioStr);

                Servicio servicioAEliminar = buscarServicioPorId(idServicio);

                if (servicioAEliminar != null) {
                    // Eliminar del ArrayList
                    todosServicios.remove(servicioAEliminar);

                    // Eliminar en archivo binario
                    if (fachada != null) {
                        fachada.eliminarServicio(idServicio);
                    } else {
                        System.out.println("⚠️ Fachada nula: no se pudo eliminar en archivo.");
                    }

                    // Eliminar de la tabla
                    modeloTabla.removeRow(rowIndex);

                    JOptionPane.showMessageDialog(this,
                        "Servicio eliminado:\n" +
                        "ID: " + idServicioStr + "\n" +
                        "Nombre: " + nombreServicio + "\n\n" +
                        "El registro fue eliminado también del archivo.",
                        "Servicio eliminado",
                        JOptionPane.INFORMATION_MESSAGE);
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Error: ID de servicio inválido",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error al eliminar servicio: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Métodos auxiliares para buscar servicios
    private Servicio buscarServicioPorId(int id) {
        if (todosServicios == null) {
            return null;
        }
        
        for (Servicio servicio : todosServicios) {
            if (servicio.getIdServicio() == id) {
                return servicio;
            }
        }
        return null;
    }
    
    public Servicio buscarServicioPorNombre(String nombre) {
        if (todosServicios == null || nombre == null || nombre.trim().isEmpty()) {
            return null;
        }
        
        for (Servicio servicio : todosServicios) {
            if (servicio.getNombre() != null && 
                servicio.getNombre().equalsIgnoreCase(nombre.trim())) {
                return servicio;
            }
        }
        return null;
    }
    
    // Método para filtrar servicios por tipo y tamaño
    public List<Servicio> filtrarServicios(String tipoMascota, String tamanoMascota) {
        List<Servicio> filtrados = new ArrayList<>();
        
        if (todosServicios == null) {
            return filtrados;
        }
        
        for (Servicio servicio : todosServicios) {
            boolean coincideTipo = tipoMascota == null || 
                                  servicio.getTipoMascota() == null || 
                                  servicio.getTipoMascota().equalsIgnoreCase(tipoMascota);
            boolean coincideTamano = tamanoMascota == null || 
                                     servicio.getTamanoMascota() == null || 
                                     servicio.getTamanoMascota().equalsIgnoreCase(tamanoMascota);
            
            if (coincideTipo && coincideTamano) {
                filtrados.add(servicio);
            }
        }
        
        return filtrados;
    }
    
    // Método para agregar servicios desde otras ventanas
    public void agregarServicioATabla(Servicio servicio) {
        if (servicio == null) {
            return;
        }
        
        // Agregar a la tabla
        modeloTabla.addRow(new Object[]{
            String.valueOf(servicio.getIdServicio()),
            servicio.getNombre() != null ? servicio.getNombre() : "",
            servicio.getTipoMascota() != null ? servicio.getTipoMascota() : "",
            servicio.getTamanoMascota() != null ? servicio.getTamanoMascota() : "",
            String.valueOf(servicio.getDuracionMin()),
            "$" + String.format("%.2f", servicio.getPrecio()),
            servicio.getDescripcion() != null ? servicio.getDescripcion() : ""
        });
        
        // También agregar al ArrayList si existe
        if (todosServicios != null) {
            todosServicios.add(servicio);
        }
    }
    
    // Método para obtener todos los servicios como ArrayList
    public List<Servicio> obtenerTodosServicios() {
        if (todosServicios == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(todosServicios); // Devuelve una copia
    }
    
    // Método para obtener servicios por tipo de mascota
    public List<Servicio> obtenerServiciosPorTipo(String tipoMascota) {
        List<Servicio> serviciosTipo = new ArrayList<>();
        
        if (todosServicios == null || tipoMascota == null) {
            return serviciosTipo;
        }
        
        for (Servicio servicio : todosServicios) {
            if (servicio.getTipoMascota() != null && 
                servicio.getTipoMascota().equalsIgnoreCase(tipoMascota)) {
                serviciosTipo.add(servicio);
            }
        }
        
        return serviciosTipo;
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
        setTitle("Gestion Servicios");

        jPanel1.setBackground(new java.awt.Color(255, 204, 153));

        jLabel1.setText("Buscar Servicios");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 467, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Nombre", "Tipo Mascota ", "Tamaño", "Duración", "Precio", "Observación"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, true, true, false, true, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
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
                .addGap(16, 16, 16)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 771, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton1)
                .addGap(18, 18, 18)
                .addComponent(jButton2)
                .addGap(18, 18, 18)
                .addComponent(jButton3)
                .addGap(18, 18, 18)
                .addComponent(jButton4)
                .addGap(35, 35, 35))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 274, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4))
                .addContainerGap(17, Short.MAX_VALUE))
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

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
            java.util.logging.Logger.getLogger(TablaServicios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TablaServicios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TablaServicios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TablaServicios.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TablaServicios().setVisible(true);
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
