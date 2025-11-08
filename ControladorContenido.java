import java.util.ArrayList;

public class ControladorContenido {
    private final ServicioContenido servicio;
    private final ServicioReportes reportes;

    public ControladorContenido(ServicioContenido servicio, ServicioReportes reportes) {
        this.servicio = servicio;
        this.reportes = reportes;
    }

    public void crear(Usuario usuario, Contenido contenido) { servicio.crear(usuario, contenido); }
    public void editar(Usuario usuario, String id, String titulo, Categoria categoria, ArrayList<Etiqueta> etiquetas) {
        servicio.editar(usuario, id, titulo, categoria, etiquetas);
    }
    public String publicar(Usuario usuario, String id) { return servicio.publicar(usuario, id); }
    public void eliminar(Usuario usuario, String id) { servicio.eliminar(usuario, id); }

    public ArrayList<Contenido> listarTodos() { return servicio.listarTodos(); }
    public ArrayList<Contenido> filtrarPorCategoria(Categoria c) { return servicio.filtrarPorCategoria(c); }
    public ArrayList<Contenido> filtrarPorTipo(Class<?> t) { return servicio.filtrarPorTipo(t); }
    public ArrayList<Contenido> buscarPorPalabra(String q) { return servicio.buscarPorPalabra(q); }

    public ServicioReportes obtenerReportes() { return reportes; }
}
