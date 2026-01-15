    /*
     * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
     * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
     */
    package ObjetosServicio;

    import java.text.SimpleDateFormat;
    import java.util.Date;

    /**
     *
     * @author 2018i732gb1tb
     */
    public class FechaUtil {

        public static String formatearFecha(Date fecha) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            return sdf.format(fecha);
        }

        public static String formatearHora(Date fecha) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
            return sdf.format(fecha);
        }
    }
