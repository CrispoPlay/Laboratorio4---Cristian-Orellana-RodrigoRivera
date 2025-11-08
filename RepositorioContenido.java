import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class RepositorioContenido {
    private final Map<String, Contenido> datos = new HashMap<>();

    public void guardar(Contenido c) { datos.put(c.getId(), c); }
    public Contenido buscarPorId(String id) { return datos.get(id); }
    public void eliminarPorId(String id) { datos.remove(id); }

    public ArrayList<Contenido> listarTodos() { return new ArrayList<>(datos.values()); }

    public ArrayList<Contenido> filtrarPorCategoria(Categoria cat) {
        ArrayList<Contenido> resultado = new ArrayList<>();
        for (Contenido c : datos.values()) if (c.getCategory() == cat) resultado.add(c);
        return resultado;
    }

    public ArrayList<Contenido> filtrarPorTipo(Class<?> tipo) {
        ArrayList<Contenido> resultado = new ArrayList<>();
        for (Contenido c : datos.values()) if (tipo.isInstance(c)) resultado.add(c);
        return resultado;
    }

    public ArrayList<Contenido> buscarPorPalabra(String palabra) {
        String q = palabra.toLowerCase();
        ArrayList<Contenido> resultado = new ArrayList<>();
        for (Contenido c : datos.values()) {
            boolean coincideTitulo = c.getTitle().toLowerCase().contains(q);
            boolean coincideAutor = c.getAuthor().toLowerCase().contains(q);
            boolean coincideEtiqueta = false;
            for (Etiqueta e : c.getTags()) { if (e.valor().contains(q)) { coincideEtiqueta = true; break; } }
            if (coincideTitulo || coincideAutor || coincideEtiqueta) resultado.add(c);
        }
        return resultado;
    }
}
