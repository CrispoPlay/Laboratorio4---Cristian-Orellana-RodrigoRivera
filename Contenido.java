import java.time.LocalDate;
import java.util.ArrayList;

public abstract class Contenido implements Publicable {
    protected String id;
    protected String titulo;
    protected String autor;
    protected Categoria categoria;
    protected ArrayList<Etiqueta> etiquetas;
    protected boolean publicado;
    protected LocalDate fechaPublicacion;

    protected Contenido(String id, String titulo, String autor, Categoria categoria, ArrayList<Etiqueta> etiquetas) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.categoria = categoria;
        this.etiquetas = (etiquetas != null) ? etiquetas : new ArrayList<>();
        this.publicado = false;
    }

    // Getters/Setters en inglés
    public String getId() { return id; }
    public String getTitle() { return titulo; }
    public String getAuthor() { return autor; }
    public Categoria getCategory() { return categoria; }
    public ArrayList<Etiqueta> getTags() { return etiquetas; }
    public boolean isPublished() { return publicado; }
    public LocalDate getPublishedAt() { return fechaPublicacion; }

    public void setTitle(String newTitle) { this.titulo = newTitle; }
    public void setCategory(Categoria newCategory) { this.categoria = newCategory; }
    public void setTags(ArrayList<Etiqueta> newTags) { this.etiquetas = (newTags != null) ? newTags : new ArrayList<>(); }

    // Español dominio
    public void editar(String nuevoTitulo, Categoria nuevaCategoria, ArrayList<Etiqueta> nuevasEtiquetas) {
        setTitle(nuevoTitulo);
        setCategory(nuevaCategoria);
        setTags(nuevasEtiquetas);
    }

    protected void marcarPublicado() {
        this.publicado = true;
        this.fechaPublicacion = LocalDate.now();
    }

    @Override
    public abstract String publicar();
}
