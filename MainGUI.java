public class MainGUI {
    public static void main(String[] args) {
        try { javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}

        RepositorioContenido repositorio = new RepositorioContenido();
        ServicioContenido servicio = new ServicioContenido(repositorio);
        ServicioReportes reportes = new ServicioReportes();
        ControladorContenido controlador = new ControladorContenido(servicio, reportes);

        javax.swing.SwingUtilities.invokeLater(() -> {
            javax.swing.JFrame dummy = new javax.swing.JFrame();
            DialogoInicioSesion login = new DialogoInicioSesion(dummy);
            login.setVisible(true);
            if (!login.fueConfirmado()) { System.exit(0); }
            Usuario usuarioActual = login.getUsuarioSeleccionado();
            new VistaSwing(controlador, usuarioActual).setVisible(true);
        });
    }
}
