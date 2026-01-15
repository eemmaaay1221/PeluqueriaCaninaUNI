/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package InterfazUsuario;

import ObjetosPeluqueria.Cita;
import ObjetosPeluqueria.Empleado;
import ObjetosPeluqueria.Mascota;
import ObjetosPeluqueria.Servicio;
import ObjetosPeluqueria.Cliente;
import ObjetosPeluqueria.Raza;
import excepciones.FachadaException;
import fachadas.FachadaArchivos;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import java.awt.GridLayout;

/**
 *
 * @author Joel
 */
public class TablaCitas extends javax.swing.JFrame {
    private List<Cita> listaCitas = new ArrayList<>();
    private List<Cita> todasLasCitas = new ArrayList<>();
    private SimpleDateFormat sdfFecha = new SimpleDateFormat("dd/MM/yyyy");
    private DefaultTableModel modeloTabla;
    private FachadaArchivos fachada;
    private TableRowSorter<DefaultTableModel> sorter;
    
    /**
     * Creates new form TablaCitas
     */
    public TablaCitas() {
        initComponents();
        configurarInterfaz();
        configurarFachada();
        cargarDatos();
        configurarListeners();
        configurarBotones();
        setLocationRelativeTo(null);
        setTitle("Listado de Citas");
    }
    
    private void configurarInterfaz() {
        // Configurar modelo de tabla
        String[] columnas = {"ID", "Cliente", "Mascota", "Tipo", "Raza", "Empleado", "Servicio", "Fecha", "Hora", "Estado", "Observación"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                return String.class;
            }
        };
        
        jTable1.setModel(modeloTabla);
        jTable1.setRowHeight(25);
        jTable1.getTableHeader().setReorderingAllowed(false);
        
        // Configurar sorter para búsqueda
        sorter = new TableRowSorter<>(modeloTabla);
        jTable1.setRowSorter(sorter);
    }
    
    private void configurarFachada() {
        try {
            fachada = new FachadaArchivos();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error al conectar con la base de datos: " + e.getMessage(),
                "Error de conexión", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void configurarListeners() {
        // Listener para búsqueda en tiempo real
        jTextField10.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                buscarCitas();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                buscarCitas();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                buscarCitas();
            }
        });
    }
    
    private void configurarBotones() {
        // Botón Modificar
        jButton1.addActionListener(e -> modificarCita());
        
        // Botón Eliminar
        jButton2.addActionListener(e -> eliminarCita());
        
        // Botón Actualizar
        jButton4.addActionListener(e -> actualizarTabla());
        
        // Botón Salir
        jButton5.addActionListener(e -> dispose());
    }
    
    private void cargarDatos() {
        try {
            if (fachada == null) {
                JOptionPane.showMessageDialog(this, 
                    "No se pudo conectar a la base de datos",
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Obtener citas de la base de datos
            List<Cita> citas = fachada.listarCitas();
            if (citas != null) {
                listaCitas = citas;
                todasLasCitas = new ArrayList<>(citas);
                actualizarTabla(listaCitas);
            } else {
                listaCitas = new ArrayList<>();
                todasLasCitas = new ArrayList<>();
                JOptionPane.showMessageDialog(this, 
                    "No hay citas registradas", 
                    "Información", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error al cargar citas: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Recibe la lista de citas y llena la tabla */
    public void setCitas(List<Cita> citas) {
        this.listaCitas = (citas != null) ? citas : new ArrayList<>();
        this.todasLasCitas = new ArrayList<>(listaCitas);
        actualizarTabla(this.listaCitas);
    }

    private void actualizarTabla(List<Cita> citas) {
        modeloTabla.setRowCount(0);

        for (Cita cita : citas) {
            String nombreCliente = "";
            String nombreMascota = "";
            String tipoMascota = "";
            String razaMascota = "";
            String nombreEmpleado = "";
            String nombreServicio = "";
            String fechaStr = "";
            String hora = "";
            String estado = "";
            String observaciones = "";

            if (cita != null) {
                // Obtener datos de la mascota
                if (cita.getMascota() != null) {
                    Mascota m = cita.getMascota();
                    nombreMascota = m.getNombre() != null ? m.getNombre() : "";
                    tipoMascota = m.getTipo() != null ? m.getTipo() : "";
                    
                    // Obtener la primera raza de la lista (o todas concatenadas)
                    if (m.getRazas() != null && !m.getRazas().isEmpty()) {
                        List<String> nombresRazas = new ArrayList<>();
                        for (Raza raza : m.getRazas()) {
                            if (raza != null && raza.getNombre() != null) {
                                nombresRazas.add(raza.getNombre());
                            }
                        }
                        if (!nombresRazas.isEmpty()) {
                            razaMascota = String.join(", ", nombresRazas);
                        }
                    }
                    
                    // Obtener datos del cliente
                    if (m.getDueño() != null) {
                        Cliente cliente = m.getDueño();
                        nombreCliente = cliente.getNombre() != null ? cliente.getNombre() : "";
                    } else if (m.getClienteParaTabla() != null) {
                        // Usar el método de tabla para obtener cliente temporal
                        Cliente tempCliente = m.getClienteParaTabla();
                        nombreCliente = tempCliente.getNombre() != null ? tempCliente.getNombre() : "";
                    }
                }
                
                // Obtener datos del empleado
                if (cita.getEmpleado() != null) {
                    Empleado e = cita.getEmpleado();
                    nombreEmpleado = e.getNombre() != null ? e.getNombre() : "";
                }
                
                // Obtener datos del servicio
                if (cita.getServicio() != null) {
                    Servicio s = cita.getServicio();
                    nombreServicio = s.getNombre() != null ? s.getNombre() : "";
                }
                
                // Obtener fecha y hora
                if (cita.getFecha() != null) {
                    try {
                        fechaStr = sdfFecha.format(cita.getFecha());
                    } catch (Exception e) {
                        fechaStr = "Fecha inválida";
                    }
                }
                
                hora = cita.getHora() != null ? cita.getHora() : "";
                estado = cita.getEstado() != null ? cita.getEstado() : "";
                observaciones = cita.getObservacion() != null ? cita.getObservacion() : "";

                modeloTabla.addRow(new Object[]{
                    cita.getIdCita(),
                    nombreCliente,
                    nombreMascota,
                    tipoMascota,
                    razaMascota,
                    nombreEmpleado,
                    nombreServicio,
                    fechaStr,
                    hora,
                    estado,
                    observaciones
                });
            }
        }
        
        // Actualizar contador
        jLabel10.setText("Citas encontradas: " + citas.size());
    }
    
    private void buscarCitas() {
        String textoBusqueda = jTextField10.getText().trim().toLowerCase();
        
        if (textoBusqueda.isEmpty()) {
            // Mostrar todas las citas
            listaCitas = new ArrayList<>(todasLasCitas);
            actualizarTabla(listaCitas);
            return;
        }
        
        // Filtrar citas
        List<Cita> citasFiltradas = new ArrayList<>();
        
        for (Cita cita : todasLasCitas) {
            boolean coincide = false;
            
            // Buscar en cliente
            if (cita.getMascota() != null && cita.getMascota().getDueño() != null) {
                Cliente cliente = cita.getMascota().getDueño();
                if (cliente.getNombre() != null && 
                    cliente.getNombre().toLowerCase().contains(textoBusqueda)) {
                    coincide = true;
                }
                if (cliente.getCedula() != null && 
                    cliente.getCedula().toLowerCase().contains(textoBusqueda)) {
                    coincide = true;
                }
            }
            
            // Buscar en mascota
            if (cita.getMascota() != null) {
                Mascota mascota = cita.getMascota();
                if (mascota.getNombre() != null && 
                    mascota.getNombre().toLowerCase().contains(textoBusqueda)) {
                    coincide = true;
                }
                
                // Buscar en razas de la mascota
                if (mascota.getRazas() != null && !mascota.getRazas().isEmpty()) {
                    for (Raza raza : mascota.getRazas()) {
                        if (raza != null && raza.getNombre() != null && 
                            raza.getNombre().toLowerCase().contains(textoBusqueda)) {
                            coincide = true;
                            break;
                        }
                    }
                }
                
                // Buscar en tipo de mascota
                if (mascota.getTipo() != null && 
                    mascota.getTipo().toLowerCase().contains(textoBusqueda)) {
                    coincide = true;
                }
            }
            
            // Buscar en estado
            if (cita.getEstado() != null && 
                cita.getEstado().toLowerCase().contains(textoBusqueda)) {
                coincide = true;
            }
            
            // Buscar en servicio
            if (cita.getServicio() != null && 
                cita.getServicio().getNombre() != null &&
                cita.getServicio().getNombre().toLowerCase().contains(textoBusqueda)) {
                coincide = true;
            }
            
            // Buscar en observaciones
            if (cita.getObservacion() != null && 
                cita.getObservacion().toLowerCase().contains(textoBusqueda)) {
                coincide = true;
            }
            
            if (coincide) {
                citasFiltradas.add(cita);
            }
        }
        
        listaCitas = citasFiltradas;
        actualizarTabla(listaCitas);
    }
    
    private void modificarCita() {
        int filaSeleccionada = jTable1.getSelectedRow();
        
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this,
                "Por favor, seleccione una cita para modificar",
                "Selección requerida",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Convertir índice de fila filtrada a índice del modelo
        int rowIndex = jTable1.convertRowIndexToModel(filaSeleccionada);
        int idCita = (Integer) modeloTabla.getValueAt(rowIndex, 0);
        
        // Buscar la cita en la lista
        Cita citaSeleccionada = null;
        for (Cita cita : listaCitas) {
            if (cita.getIdCita() == idCita) {
                citaSeleccionada = cita;
                break;
            }
        }
        
        if (citaSeleccionada == null) {
            JOptionPane.showMessageDialog(this,
                "No se pudo encontrar la cita seleccionada",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Crear diálogo para modificar la cita
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        
        // Usar valores actuales o cadenas vacías si son null
        String estadoActual = citaSeleccionada.getEstado() != null ? citaSeleccionada.getEstado() : "";
        String horaActual = citaSeleccionada.getHora() != null ? citaSeleccionada.getHora() : "";
        String observacionActual = citaSeleccionada.getObservacion() != null ? citaSeleccionada.getObservacion() : "";
        
        JTextField txtEstado = new JTextField(estadoActual);
        JTextField txtHora = new JTextField(horaActual);
        JTextField txtObservacion = new JTextField(observacionActual);
        
        panel.add(new javax.swing.JLabel("Estado:"));
        panel.add(txtEstado);
        panel.add(new javax.swing.JLabel("Hora:"));
        panel.add(txtHora);
        panel.add(new javax.swing.JLabel("Observación:"));
        panel.add(txtObservacion);
        
        int result = JOptionPane.showConfirmDialog(this, panel, 
            "Modificar Cita ID: " + idCita, 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                // Validar campos obligatorios
                if (txtEstado.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                        "El estado no puede estar vacío",
                        "Error de validación",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (txtHora.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                        "La hora no puede estar vacía",
                        "Error de validación",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Actualizar la cita
                citaSeleccionada.setEstado(txtEstado.getText().trim());
                citaSeleccionada.setHora(txtHora.getText().trim());
                citaSeleccionada.setObservacion(txtObservacion.getText().trim());
                
                // Actualizar en la base de datos
                if (fachada != null) {
                    fachada.actualizarCita(citaSeleccionada);
                    System.out.println("✅ Cita actualizada en BD: ID " + idCita);
                }
                
                // Actualizar en la tabla
                actualizarTabla(listaCitas);
                JOptionPane.showMessageDialog(this,
                    "Cita modificada correctamente",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error al modificar: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
    
    private void eliminarCita() {
        int filaSeleccionada = jTable1.getSelectedRow();
        
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this,
                "Por favor, seleccione una cita para eliminar",
                "Selección requerida",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Convertir índice de fila filtrada a índice del modelo
        int rowIndex = jTable1.convertRowIndexToModel(filaSeleccionada);
        int idCita = (Integer) modeloTabla.getValueAt(rowIndex, 0);
        
        // Obtener valores de la tabla
        Object clienteObj = modeloTabla.getValueAt(rowIndex, 1);
        Object mascotaObj = modeloTabla.getValueAt(rowIndex, 2);
        Object fechaObj = modeloTabla.getValueAt(rowIndex, 7);
        Object estadoObj = modeloTabla.getValueAt(rowIndex, 9);
        
        String cliente = clienteObj != null ? clienteObj.toString() : "Sin cliente";
        String mascota = mascotaObj != null ? mascotaObj.toString() : "Sin mascota";
        String fecha = fechaObj != null ? fechaObj.toString() : "Sin fecha";
        String estado = estadoObj != null ? estadoObj.toString() : "Sin estado";
        
        // Verificar si ya está cancelada
        if ("CANCELADA".equalsIgnoreCase(estado) || "ELIMINADA".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this,
                "Esta cita ya está cancelada/eliminada.\n" +
                "ID: " + idCita + "\n" +
                "Estado: " + estado,
                "Cita ya eliminada",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de ELIMINAR esta cita?\n\n" +
            "📋 INFORMACIÓN DE LA CITA:\n" +
            "ID: " + idCita + "\n" +
            "Cliente: " + cliente + "\n" +
            "Mascota: " + mascota + "\n" +
            "Fecha: " + fecha + "\n" +
            "Estado actual: " + estado + "\n\n" +
            "⚠️  NOTA: La cita será marcada como 'CANCELADA'\n" +
            "y se agregará una observación de eliminación.",
            "Confirmar eliminación (lógica)",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                // Eliminar de la base de datos
                if (fachada != null) {
                    fachada.eliminarCita(idCita);
                    System.out.println("✅ Cita eliminada de BD: ID " + idCita);
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Error: No hay conexión con la base de datos",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Eliminar de las listas en memoria
                for (int i = 0; i < listaCitas.size(); i++) {
                    if (listaCitas.get(i).getIdCita() == idCita) {
                        listaCitas.remove(i);
                        break;
                    }
                }
                
                for (int i = 0; i < todasLasCitas.size(); i++) {
                    if (todasLasCitas.get(i).getIdCita() == idCita) {
                        todasLasCitas.remove(i);
                        break;
                    }
                }
                
                // Actualizar tabla
                actualizarTabla(listaCitas);
                
                JOptionPane.showMessageDialog(this,
                    "Cita eliminada correctamente\n" +
                    "ID: " + idCita + "\n" +
                    "Estado: CANCELADA",
                    "Eliminación exitosa",
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error al eliminar: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
    
    private void actualizarTabla() {
        cargarDatos();
        jTextField10.setText(""); // Limpiar campo de búsqueda
    }
    
    // Método para agregar una nueva cita
    public void agregarCita(Cita nuevaCita) {
        try {
            if (nuevaCita != null) {
                listaCitas.add(nuevaCita);
                todasLasCitas.add(nuevaCita);
                actualizarTabla(listaCitas);
                JOptionPane.showMessageDialog(this,
                    "Cita agregada correctamente",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al agregar cita: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Método para obtener citas por cliente
    public List<Cita> getCitasPorCliente(String cedulaCliente) {
        List<Cita> citasCliente = new ArrayList<>();
        for (Cita cita : todasLasCitas) {
            if (cita.getMascota() != null && 
                cita.getMascota().getDueño() != null &&
                cita.getMascota().getDueño().getCedula() != null &&
                cita.getMascota().getDueño().getCedula().equals(cedulaCliente)) {
                citasCliente.add(cita);
            }
        }
        return citasCliente;
    }
    
    // Método para obtener citas por fecha
    public List<Cita> getCitasPorFecha(Date fecha) {
        List<Cita> citasFecha = new ArrayList<>();
        String fechaStr = sdfFecha.format(fecha);
        
        for (Cita cita : todasLasCitas) {
            if (cita.getFecha() != null) {
                String citaFechaStr = sdfFecha.format(cita.getFecha());
                if (citaFechaStr.equals(fechaStr)) {
                    citasFecha.add(cita);
                }
            }
        }
        return citasFecha;
    }
    
    // Método para obtener todas las citas
    public List<Cita> getTodasLasCitas() {
        return new ArrayList<>(todasLasCitas);
    }
    
    // Método para limpiar la tabla
    public void limpiarTabla() {
        modeloTabla.setRowCount(0);
        listaCitas.clear();
        todasLasCitas.clear();
        jLabel10.setText("Citas encontradas: 0");
    }
    
    // Método para buscar citas por estado
    public List<Cita> getCitasPorEstado(String estado) {
        List<Cita> citasEstado = new ArrayList<>();
        for (Cita cita : todasLasCitas) {
            if (cita.getEstado() != null && cita.getEstado().equalsIgnoreCase(estado)) {
                citasEstado.add(cita);
            }
        }
        return citasEstado;
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton3 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jTextField10 = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();

        jButton3.setText("jButton3");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel4.setBackground(new java.awt.Color(255, 204, 153));

        jLabel10.setText("Buscar Citas");

        jTextField10.setText("EncontrarCita");
        jTextField10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField10ActionPerformed(evt);
            }
        });

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Cliente", "Mascota", "Tipo", "Raza", "Empleado", "Servicio", "Fecha", "Hora", "Estado", "Observación"
            }
        ));
        jTable1.setCellSelectionEnabled(true);
        jScrollPane2.setViewportView(jTable1);
        jTable1.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_INTERVAL_SELECTION);

        jButton1.setText("Modificar");

        jButton2.setText("Eliminar");

        jButton4.setText("Actualizar");

        jButton5.setText("Salir");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 392, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 854, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addGap(18, 18, 18)
                        .addComponent(jButton2)
                        .addGap(18, 18, 18)
                        .addComponent(jButton4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton5)
                        .addGap(42, 42, 42))))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton4)
                    .addComponent(jButton5))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 888, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 378, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField10ActionPerformed
        //buscarCitasPorCliente();
    }//GEN-LAST:event_jTextField10ActionPerformed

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
            java.util.logging.Logger.getLogger(TablaCitas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TablaCitas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TablaCitas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TablaCitas.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TablaCitas().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField10;
    // End of variables declaration//GEN-END:variables
}
