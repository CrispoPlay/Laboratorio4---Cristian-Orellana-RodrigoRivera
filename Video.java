import java.util.ArrayList;

public class Video extends Contenido {
    private String url;

    public Video(String id, String titulo, String autor, Categoria categoria, ArrayList<Etiqueta> etiquetas, String url) {
        super(id, titulo, autor, categoria, etiquetas);
        this.url = url;
    }

    public String getUrl() { return url; }
    public void setUrl(String u) { this.url = u; }

    @Override
    public String publicar() {
        marcarPublicado();
        return "[VIDEO] " + getTitle() + " → " + url;
    }

    @Override
    public String toString() {
        return "Video{id=" + getId() + ", titulo=" + getTitle() + ", categoria=" + getCategory() + ", publicado=" + isPublished() + "}";
    }
}
