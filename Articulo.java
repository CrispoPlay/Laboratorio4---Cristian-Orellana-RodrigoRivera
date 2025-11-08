import java.util.ArrayList;

public class Articulo extends Contenido {
    private String cuerpo;

    public Articulo(String id, String titulo, String autor, Categoria categoria, ArrayList<Etiqueta> etiquetas, String cuerpo) {
        super(id, titulo, autor, categoria, etiquetas);
        this.cuerpo = cuerpo;
    }

    public String getBody() { return cuerpo; }
    public void setBody(String body) { this.cuerpo = body; }

    @Override
    public String publicar() {
        marcarPublicado();
        return "[ARTÍCULO] " + getTitle() + " por " + getAuthor() + "\n" + cuerpo;
    }

    @Override
    public String toString() {
        return "Articulo{id=" + getId() + ", titulo=" + getTitle() + ", categoria=" + getCategory() + ", publicado=" + isPublished() + "}";
    }
}
