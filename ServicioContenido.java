import java.util.ArrayList;
import java.util.NoSuchElementException;

public class ServicioContenido {
    private final RepositorioContenido repo;

    public ServicioContenido(RepositorioContenido repo) { this.repo = repo; }

    public void crear(Usuario usuario, Contenido contenido) {
        if (!usuario.puedeCrear()) throw new SecurityException("Sin permiso para crear");
        repo.guardar(contenido);
    }

    public void editar(Usuario usuario, String id, String nuevoTitulo, Categoria categoria, ArrayList<Etiqueta> etiquetas) {
        if (!usuario.puedeEditar()) throw new SecurityException("Sin permiso para editar");
        Contenido c = repo.buscarPorId(id);
        if (c == null) throw new NoSuchElementException("No existe contenido con id " + id);
        c.editar(nuevoTitulo, categoria, etiquetas);
    }

    public String publicar(Usuario usuario, String id) {
        if (!usuario.puedePublicar()) throw new SecurityException("Sin permiso para publicar");
        Contenido c = repo.buscarPorId(id);
        if (c == null) throw new NoSuchElementException("No existe contenido con id " + id);
        return c.publicar();
    }

    public void eliminar(Usuario usuario, String id) {
        if (!usuario.puedeEliminar()) throw new SecurityException("Sin permiso para eliminar");
        repo.eliminarPorId(id);
    }

    public ArrayList<Contenido> listarTodos() { return repo.listarTodos(); }
    public ArrayList<Contenido> filtrarPorCategoria(Categoria c) { return repo.filtrarPorCategoria(c); }
    public ArrayList<Contenido> filtrarPorTipo(Class<?> t) { return repo.filtrarPorTipo(t); }
    public ArrayList<Contenido> buscarPorPalabra(String q) { return repo.buscarPorPalabra(q); }
}
