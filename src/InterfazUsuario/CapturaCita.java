/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

package InterfazUsuario;

import fachadas.FachadaArchivos;
import ObjetosPeluqueria.Cita;
import ObjetosPeluqueria.Cliente;
import ObjetosPeluqueria.Empleado;
import ObjetosPeluqueria.Mascota;
import ObjetosPeluqueria.Servicio;

import javax.swing.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 *
 * @author 2018i732gb1tb
 */
public class CapturaCita extends javax.swing.JFrame {
  
    private FachadaArchivos fachada;
    private VentanaPrincipal ventanaPrincipal;

    private SimpleDateFormat sdfFecha = new SimpleDateFormat("dd/MM/yyyy");
    private SimpleDateFormat sdfHora = new SimpleDateFormat("HH:mm");

    private List<Empleado> listaEmpleados = new ArrayList<>();
    private List<Servicio> listaServicios = new ArrayList<>();
    private List<Cliente>  listaClientes  = new ArrayList<>();
    private List<Mascota>  listaMascotas  = new ArrayList<>();
    private List<Cita>     listaCitas     = new ArrayList<>();

    private boolean modoEdicion = false;
    private Cita citaActual = null;

    // Arrays para tipo y raza de mascota
    private final String[] TIPOS_MASCOTA = {"Perro", "Gato"};
    private final String[] RAZAS_PERROS = {
        "Labrador Retriever", "Golden Retriever", "Pastor Alemán",
        "Bulldog Francés", "Bulldog Inglés", "Poodle", "Beagle",
        "Rottweiler", "Yorkshire Terrier", "Boxer", "Dachshund",
        "Shiba Inu", "Husky Siberiano", "Doberman", "Gran Danés",
        "Chihuahua", "Border Collie", "Corgi Galés", "Pug", "Mestizo"
    };
    private final String[] RAZAS_GATOS = {
        "Siamés", "Persa", "Maine Coon", "Bengali", "Esfinge",
        "Ragdoll", "British Shorthair", "Scottish Fold",
        "Abisinio", "Birmano", "Azul Ruso", "Angora Turco",
        "Mestizo"
    };

    public CapturaCita(FachadaArchivos fachada, VentanaPrincipal ventanaPrincipal) {
        this.fachada = fachada;
        this.ventanaPrincipal = ventanaPrincipal;
        initComponents();
        configurarVentana();
        cargarDatosIniciales();
        configurarComboboxTipoRaza();
        deshabilitarCampos(false);
    }

    public CapturaCita() {
        initComponents();
        configurarVentana();
        cargarDatosIniciales();
        configurarComboboxTipoRaza();
        deshabilitarCampos(false);
    }

    /* ================= CONFIGURACIÓN DE VENTANA ================= */

    private void configurarVentana() {
        setTitle("Captura de Cita - Peluquería Canina");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        configurarFechas();
        limpiarPlaceholders();
        actualizarEstadoBotones();
    }

    private void limpiarPlaceholders() {
        jTextField1.setText(""); // ID
        jTextField2.setText(""); // Cliente
        jTextField3.setText(""); // Mascota
        jTextField5.setText(""); // Fecha
        jTextField9.setText(""); // Hora
        jTextArea1.setText("");  // Observación
    }

    private void configurarFechas() {
        // Fecha actual
        Date fechaHoy = new Date();
        String fechaActual = sdfFecha.format(fechaHoy);
        jTextField5.setText(fechaActual); // FechaReserva

        // Hora actual redondeada a 0 ó 30 min
        Calendar cal = Calendar.getInstance();
        cal.setTime(fechaHoy);
        int minutos = cal.get(Calendar.MINUTE);
        int minutosRedondeados = ((minutos + 15) / 30) * 30;
        if (minutosRedondeados == 60) {
            cal.add(Calendar.HOUR_OF_DAY, 1);
            minutosRedondeados = 0;
        }
        cal.set(Calendar.MINUTE, minutosRedondeados);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        String horaActual = sdfHora.format(cal.getTime());
        jTextField9.setText(horaActual); // HoraReserva
    }

    /* ================= CONFIGURAR COMBOBOX TIPO Y RAZA ================= */

    private void configurarComboboxTipoRaza() {
        // Configurar combobox de tipo
        jComboBox4.removeAllItems();
        jComboBox4.addItem("Seleccione tipo");
        for (String tipo : TIPOS_MASCOTA) {
            jComboBox4.addItem(tipo);
        }
        
        // Configurar combobox de raza (inicialmente vacío)
        jComboBox5.removeAllItems();
        jComboBox5.addItem("Seleccione tipo primero");
        jComboBox5.setEnabled(false);
        
        // Agregar listener al combobox de tipo
        jComboBox4.addActionListener(e -> {
            String tipoSeleccionado = (String) jComboBox4.getSelectedItem();
            if (tipoSeleccionado != null && !tipoSeleccionado.equals("Seleccione tipo")) {
                cargarRazasPorTipo(tipoSeleccionado);
            } else {
                jComboBox5.removeAllItems();
                jComboBox5.addItem("Seleccione tipo primero");
                jComboBox5.setEnabled(false);
            }
        });
    }

    private void cargarRazasPorTipo(String tipo) {
        jComboBox5.removeAllItems();
        jComboBox5.addItem("Seleccione raza");
        jComboBox5.setEnabled(true);
        
        String[] razas;
        if (tipo.equals("Perro")) {
            razas = RAZAS_PERROS;
        } else if (tipo.equals("Gato")) {
            razas = RAZAS_GATOS;
        } else {
            razas = new String[0];
        }
        
        for (String raza : razas) {
            jComboBox5.addItem(raza);
        }
    }

    /* ================= CARGA INICIAL ================= */

    private void cargarDatosIniciales() {
        try {
            if (fachada == null) {
                System.out.println("[CapturaCita] Fachada es null, usando datos de ejemplo");
                cargarDatosEjemplo();
                return;
            }

            listaEmpleados = fachada.listarEmpleados();
            listaServicios = fachada.listarServicios();
            listaClientes  = fachada.listarClientes();
            listaMascotas  = fachada.listarMascotas();
            listaCitas     = fachada.listarCitas();

            System.out.println("[CapturaCita] Citas cargadas desde archivo: " +
                               (listaCitas != null ? listaCitas.size() : 0));

            if (listaEmpleados == null) listaEmpleados = new ArrayList<>();
            if (listaServicios == null) listaServicios = new ArrayList<>();

            if (listaEmpleados.isEmpty() || listaServicios.isEmpty()) {
                System.out.println("[CapturaCita] No hay empleados/servicios en archivos, usando datos de ejemplo");
                cargarDatosEjemplo();
            } else {
                cargarEmpleadosComboBox();
                cargarServiciosComboBox();
                cargarEstadosComboBox();
            }

        } catch (Exception e) {
            System.out.println("[CapturaCita] Error al cargar datos: " + e.getMessage());
            cargarDatosEjemplo();
        }
    }

    private void cargarDatosEjemplo() {
        listaEmpleados.clear();
        listaServicios.clear();

        // Empleados de ejemplo
        for (int i = 1; i <= 3; i++) {
            Empleado emp = new Empleado();
            emp.setIdEmpleado(i);
            emp.setNombre("Empleado " + i);
            listaEmpleados.add(emp);
        }

        // Servicios de ejemplo
        String[] serviciosEjemplo = {
            "Baño y secado", "Corte de pelo",
            "Cepillado y deslanado", "Corte de uñas",
            "Limpieza de oídos"
        };
        for (int i = 0; i < serviciosEjemplo.length; i++) {
            Servicio serv = new Servicio();
            serv.setIdServicio(i + 1);
            serv.setNombre(serviciosEjemplo[i]);
            listaServicios.add(serv);
        }

        cargarEmpleadosComboBox();
        cargarServiciosComboBox();
        cargarEstadosComboBox();
    }

    private void cargarEmpleadosComboBox() {
        jComboBox1.removeAllItems();
        jComboBox1.addItem("Seleccione empleado");
        for (Empleado empleado : listaEmpleados) {
            jComboBox1.addItem(empleado.getNombre() + " (ID: " + empleado.getIdEmpleado() + ")");
        }
    }

    private void cargarServiciosComboBox() {
        jComboBox3.removeAllItems();
        jComboBox3.addItem("Seleccione servicio");
        for (Servicio servicio : listaServicios) {
            jComboBox3.addItem(servicio.getNombre());
        }
    }

    private void cargarEstadosComboBox() {
        jComboBox2.removeAllItems();
        jComboBox2.addItem("Pendiente");
        jComboBox2.addItem("Confirmada");
        jComboBox2.addItem("En proceso");
        jComboBox2.addItem("Completada");
        jComboBox2.addItem("Cancelada");
    }

    /* ================= VALIDACIONES ================= */

    private void validarFormatoHora() {
        String hora = jTextField9.getText().trim();
        if (!hora.isEmpty() && !hora.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
            jTextField9.setBackground(new java.awt.Color(255, 200, 200));
        } else {
            jTextField9.setBackground(java.awt.Color.WHITE);
        }
    }

    private boolean validarHorarioDisponible(String fecha, String hora, Empleado empleado) {
        try {
            if (!hora.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) return false;

            String[] partesHora = hora.split(":");
            int horaInt = Integer.parseInt(partesHora[0]);
            if (horaInt < 9 || horaInt >= 18) return false;

            int minutos = Integer.parseInt(partesHora[1]);
            if (minutos != 0 && minutos != 30) return false;

            for (Cita cita : listaCitas) {
                if (cita == null) continue;

                if (cita.getEmpleado() != null
                        && cita.getEmpleado().getIdEmpleado() == empleado.getIdEmpleado()
                        && cita.getFecha() != null
                        && sdfFecha.format(cita.getFecha()).equals(fecha)
                        && cita.getHora().equals(hora)
                        && cita.getIdCita() != (citaActual != null ? citaActual.getIdCita() : 0)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            System.out.println("[validarHorarioDisponible] Excepción: " + e.getMessage());
            return false;
        }
    }

    private boolean validarCampos() {
        // ID
        if (jTextField1.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "El ID de la cita es requerido",
                    "Error", JOptionPane.ERROR_MESSAGE);
            jTextField1.requestFocus();
            return false;
        }
        try {
            Integer.parseInt(jTextField1.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "El ID de la cita debe ser un número",
                    "Error", JOptionPane.ERROR_MESSAGE);
            jTextField1.requestFocus();
            return false;
        }

        // Fecha
        if (jTextField5.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "La fecha de reserva es requerida",
                    "Error", JOptionPane.ERROR_MESSAGE);
            jTextField5.requestFocus();
            return false;
        }
        try {
            sdfFecha.parse(jTextField5.getText().trim());
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Formato de fecha inválido. Use dd/MM/yyyy",
                    "Error", JOptionPane.ERROR_MESSAGE);
            jTextField5.requestFocus();
            return false;
        }

        // Hora
        if (jTextField9.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "La hora de reserva es requerida",
                    "Error", JOptionPane.ERROR_MESSAGE);
            jTextField9.requestFocus();
            return false;
        }
        if (!jTextField9.getText().trim().matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
            JOptionPane.showMessageDialog(this,
                    "Formato de hora inválido. Use HH:mm (24 horas)",
                    "Error", JOptionPane.ERROR_MESSAGE);
            jTextField9.requestFocus();
            return false;
        }

        // Tipo de mascota
        if (jComboBox4.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar el tipo de mascota",
                    "Error", JOptionPane.ERROR_MESSAGE);
            jComboBox4.requestFocus();
            return false;
        }

        // Raza de mascota
        if (jComboBox5.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar la raza de la mascota",
                    "Error", JOptionPane.ERROR_MESSAGE);
            jComboBox5.requestFocus();
            return false;
        }

        // Servicio
        if (jComboBox3.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar un servicio",
                    "Error", JOptionPane.ERROR_MESSAGE);
            jComboBox3.requestFocus();
            return false;
        }

        // Empleado
        if (jComboBox1.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar un empleado",
                    "Error", JOptionPane.ERROR_MESSAGE);
            jComboBox1.requestFocus();
            return false;
        }

        Empleado empleado = obtenerEmpleadoSeleccionado();
        if (empleado == null) return false;

        if (!validarHorarioDisponible(jTextField5.getText().trim(),
                                      jTextField9.getText().trim(),
                                      empleado)) {
            JOptionPane.showMessageDialog(this,
                    "El horario seleccionado no está disponible para este empleado",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    /* ================= BÚSQUEDA DE OBJETOS ================= */

    private Empleado obtenerEmpleadoSeleccionado() {
        if (jComboBox1.getSelectedIndex() <= 0) return null;

        String seleccion = (String) jComboBox1.getSelectedItem();
        for (Empleado empleado : listaEmpleados) {
            String empleadoStr = empleado.getNombre() + " (ID: " + empleado.getIdEmpleado() + ")";
            if (empleadoStr.equals(seleccion)) {
                return empleado;
            }
        }
        return null;
    }

    private Servicio obtenerServicioSeleccionado() {
        if (jComboBox3.getSelectedIndex() <= 0) return null;

        String seleccion = (String) jComboBox3.getSelectedItem();
        for (Servicio servicio : listaServicios) {
            if (servicio.getNombre().equals(seleccion)) {
                return servicio;
            }
        }
        return null;
    }

    private Mascota buscarMascotaPorNombre(String nombre) {
        for (Mascota mascota : listaMascotas) {
            if (mascota.getNombre().equalsIgnoreCase(nombre)) {
                return mascota;
            }
        }
        return null;
    }

    private Cliente buscarClientePorNombre(String nombre) {
        for (Cliente cliente : listaClientes) {
            if (cliente.getNombre().equalsIgnoreCase(nombre)) {
                return cliente;
            }
        }
        return null;
    }

    /* ================= CRUD DE CITA ================= */

    private void guardarCita() {
        if (!validarCampos()) return;

        try {
            int idCita = Integer.parseInt(jTextField1.getText().trim());
            Date fecha = sdfFecha.parse(jTextField5.getText().trim());
            String hora = jTextField9.getText().trim();

            Empleado empleado = obtenerEmpleadoSeleccionado();
            Servicio servicio = obtenerServicioSeleccionado();

            if (empleado == null || servicio == null) {
                JOptionPane.showMessageDialog(this,
                        "Error al obtener empleado o servicio",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Obtener tipo y raza de la mascota
            String tipoMascota = (String) jComboBox4.getSelectedItem();
            String razaMascota = (String) jComboBox5.getSelectedItem();

            // Mascota
            Mascota mascota = buscarMascotaPorNombre(jTextField3.getText().trim());
            if (mascota == null) {
                mascota = new Mascota();
                mascota.setIdMascota(generarNuevoIdMascota());
                mascota.setNombre(jTextField3.getText().trim());
                mascota.setTipo(tipoMascota);
                mascota.setColor(razaMascota); // Usamos setColor para almacenar la raza

                Cliente cliente = buscarClientePorNombre(jTextField2.getText().trim());
                if (cliente != null) {
                    mascota.setDueño(cliente);
                    mascota.setIdCliente(cliente.getIdCliente());
                }
            } else {
                // Actualizar tipo y raza de mascota existente
                mascota.setTipo(tipoMascota);
                mascota.setColor(razaMascota);
            }

            if (modoEdicion && citaActual != null) {
                // Actualizar cita existente (en memoria y persistencia)
                citaActual.setIdCita(idCita);
                citaActual.setFecha(fecha);
                citaActual.setHora(hora);
                citaActual.setMascota(mascota);
                citaActual.setEmpleado(empleado);
                citaActual.setServicio(servicio);
                citaActual.setEstado((String) jComboBox2.getSelectedItem());
                citaActual.setObservacion(jTextArea1.getText().trim());

                try {
                    fachada.registrarCita(citaActual);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this,
                            "Error al registrar cita: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                // Nueva cita
                Cita nuevaCita = new Cita();
                nuevaCita.setIdCita(idCita);
                nuevaCita.setFecha(fecha);
                nuevaCita.setHora(hora);
                nuevaCita.setMascota(mascota);
                nuevaCita.setEmpleado(empleado);
                nuevaCita.setServicio(servicio);
                nuevaCita.setEstado((String) jComboBox2.getSelectedItem());
                nuevaCita.setObservacion(jTextArea1.getText().trim());

                try {
                    fachada.registrarCita(nuevaCita);
                    listaCitas.add(nuevaCita);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this,
                            "Error al registrar cita: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            JOptionPane.showMessageDialog(this, "Cita guardada correctamente");
            limpiarCampos();

        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Error en formato de fecha: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error al guardar cita: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private int generarNuevoIdMascota() {
        int maxId = 0;
        for (Mascota mascota : listaMascotas) {
            if (mascota.getIdMascota() > maxId) {
                maxId = mascota.getIdMascota();
            }
        }
        return maxId + 1;
    }

    private List<String> obtenerHorariosDisponibles(Empleado empleado) {
        List<String> horarios = new ArrayList<>();
        String fecha = jTextField5.getText().trim();

        if (fecha.isEmpty() || empleado == null) {
            return horarios;
        }

        // Validar formato de fecha
        Date fechaDate;
        try {
            fechaDate = sdfFecha.parse(fecha);
        } catch (ParseException e) {
            // Si la fecha está mal, simplemente no devolvemos horarios
            return horarios;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTime(fechaDate);
        int diaSemana = cal.get(Calendar.DAY_OF_WEEK);

        // Solo lunes a viernes (2–6)
        if (diaSemana == Calendar.SATURDAY || diaSemana == Calendar.SUNDAY) {
            return horarios;
        }

        // Generar horarios de 9:00 a 17:30 cada 30 min
        for (int hora = 9; hora < 18; hora++) {
            for (int minuto = 0; minuto < 60; minuto += 30) {
                if (hora == 17 && minuto == 30) continue;

                String horaStr = String.format("%02d:%02d", hora, minuto);
                if (validarHorarioDisponible(fecha, horaStr, empleado)) {
                    horarios.add(horaStr);
                }
            }
        }

        return horarios;
    }

    private void mostrarHorariosDisponibles() {
        // Validar fecha escrita
        String fechaStr = jTextField5.getText().trim();
        if (fechaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Ingrese primero una fecha (dd/MM/yyyy)",
                "Fecha requerida", JOptionPane.WARNING_MESSAGE);
            jTextField5.requestFocus();
            return;
        }
        try {
            sdfFecha.parse(fechaStr);
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this,
                "Formato de fecha inválido. Use dd/MM/yyyy",
                "Error de fecha", JOptionPane.ERROR_MESSAGE);
            jTextField5.requestFocus();
            return;
        }

        // Validar empleado
        if (jComboBox1.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this,
                "Primero seleccione un empleado",
                "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Empleado empleadoSeleccionado = obtenerEmpleadoSeleccionado();
        if (empleadoSeleccionado == null) {
            JOptionPane.showMessageDialog(this,
                "Error al obtener empleado seleccionado",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<String> horarios = obtenerHorariosDisponibles(empleadoSeleccionado);

        if (horarios.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No hay horarios disponibles para este empleado en la fecha seleccionada\n" +
                "(puede ser fin de semana o todos los espacios ocupados).",
                "Sin disponibilidad", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] opciones = horarios.toArray(new String[0]);
        String horarioSeleccionado = (String) JOptionPane.showInputDialog(
            this,
            "Seleccione un horario disponible:",
            "Horarios Disponibles",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]);

        if (horarioSeleccionado != null) {
            jTextField9.setText(horarioSeleccionado);
        }
    }

    private void eliminarCita() {
        if (citaActual == null) {
            JOptionPane.showMessageDialog(this,
                    "No hay cita seleccionada para eliminar",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar esta cita?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                fachada.cancelarCita(citaActual);
                listaCitas.removeIf(c -> c.getIdCita() == citaActual.getIdCita());
                JOptionPane.showMessageDialog(this, "Cita eliminada exitosamente");
                limpiarCampos();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error al eliminar cita: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /* ================= ESTADO DE CONTROLES ================= */

    private void limpiarCampos() {
        jTextField1.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        jTextArea1.setText("");
        jTextField5.setText("");
        jTextField9.setText("");
        jComboBox1.setSelectedIndex(0);
        jComboBox2.setSelectedIndex(0);
        jComboBox3.setSelectedIndex(0);
        jComboBox4.setSelectedIndex(0);
        jComboBox5.removeAllItems();
        jComboBox5.addItem("Seleccione tipo primero");
        jComboBox5.setEnabled(false);

        modoEdicion = false;
        citaActual = null;
        configurarFechas();
        deshabilitarCampos(false);
        actualizarEstadoBotones();
        jTextField1.requestFocus();
    }

    private void deshabilitarCampos(boolean deshabilitar) {
        jTextField2.setEnabled(!deshabilitar);
        jTextField3.setEnabled(!deshabilitar);
        jTextField5.setEnabled(!deshabilitar);
        jTextField9.setEnabled(!deshabilitar);
        jTextArea1.setEnabled(!deshabilitar);
        jComboBox1.setEnabled(!deshabilitar);
        jComboBox2.setEnabled(!deshabilitar);
        jComboBox3.setEnabled(!deshabilitar);
        jComboBox4.setEnabled(!deshabilitar);
        jComboBox5.setEnabled(!deshabilitar && jComboBox5.getItemCount() > 1);
    }

    private void actualizarEstadoBotones() {
        // jButton8 es Guardar, jButton7 es Cancelar, jButton1 es Limpiar
        // jButton2, jButton3, jButton4 no están definidos en tu código original
        // Manteniendo la lógica original
        jButton8.setEnabled(!modoEdicion); // Guardar habilitado cuando no es modo edición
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
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        jComboBox2 = new javax.swing.JComboBox<>();
        jComboBox3 = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jLabel9 = new javax.swing.JLabel();
        jTextField9 = new javax.swing.JTextField();
        jButton5 = new javax.swing.JButton();
        jComboBox4 = new javax.swing.JComboBox<>();
        jComboBox5 = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Gestión de Citas - Peluquería Canina");
        setBackground(new java.awt.Color(240, 240, 240));
        setResizable(false);
        setSize(new java.awt.Dimension(900, 600));

        jPanel1.setBackground(new java.awt.Color(204, 204, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));

        jPanel3.setBackground(new java.awt.Color(255, 204, 153));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        jPanel3.setToolTipText("");
        jPanel3.setAutoscrolls(true);
        jPanel3.setName(""); // NOI18N

        jLabel1.setText("ID");

        jLabel2.setText("Cliente");

        jLabel3.setText("Mascota");

        jLabel4.setText("Observación ");

        jTextField1.setText("idCita");
        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        jTextField2.setText("NombreCliente");
        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });

        jTextField3.setText("NombreMascota");
        jTextField3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField3ActionPerformed(evt);
            }
        });

        jLabel5.setText("Fecha");

        jLabel6.setText("Servicio");

        jLabel7.setText("Estado");

        jLabel8.setText("Empleado");

        jTextField5.setText("FechaReserva");
        jTextField5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField5ActionPerformed(evt);
            }
        });

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jScrollPane1.setViewportView(jTextArea1);

        jLabel9.setText("Hora");

        jTextField9.setText("HoraReseva");

        jButton5.setText("Buscar");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jComboBox5.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel10.setText("Tipo");

        jLabel11.setText("Raza");

        jButton1.setText("Limpiar");

        jButton7.setText("Cancelar");

        jButton8.setText("Guardar");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(104, 104, 104)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.TRAILING)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel4)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, 229, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField9, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, 229, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 229, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jTextField5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addComponent(jButton5))
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, 229, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 229, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 229, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(49, Short.MAX_VALUE))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(102, 102, 102)
                .addComponent(jButton1)
                .addGap(57, 57, 57)
                .addComponent(jButton8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton7)
                .addGap(80, 80, 80))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11))
                .addGap(11, 11, 11)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton5)
                    .addComponent(jLabel9))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7))
                        .addGap(8, 8, 8))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6))
                        .addGap(40, 40, 40)))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton1)
                    .addComponent(jButton7)
                    .addComponent(jButton8))
                .addContainerGap(25, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.getAccessibleContext().setAccessibleName("");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
         jTextField2.requestFocus();
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        jTextField3.requestFocus();
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        jComboBox4.requestFocus();
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        if (jComboBox1.getSelectedIndex() > 0 && !jTextField5.getText().isEmpty()) {
            jTextField9.setToolTipText("Presione Enter o haga clic para ver horarios disponibles");
        }
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // Mostrar horarios disponibles para la fecha y el empleado seleccionado
        mostrarHorariosDisponibles();
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jTextField5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField5ActionPerformed
        validarFormatoHora();
    }//GEN-LAST:event_jTextField5ActionPerformed

    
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
            java.util.logging.Logger.getLogger(CapturaCita.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CapturaCita.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CapturaCita.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CapturaCita.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CapturaCita().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JComboBox<String> jComboBox4;
    private javax.swing.JComboBox<String> jComboBox5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField9;
    // End of variables declaration//GEN-END:variables
}
