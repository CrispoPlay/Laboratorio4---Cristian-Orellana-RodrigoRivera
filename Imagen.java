import java.util.ArrayList;

public class Imagen extends Contenido {
    private byte[] datosImagen;

    public Imagen(String id, String titulo, String autor, Categoria categoria, ArrayList<Etiqueta> etiquetas, byte[] datosImagen) {
        super(id, titulo, autor, categoria, etiquetas);
        this.datosImagen = (datosImagen != null) ? datosImagen : new byte[0];
    }

    public byte[] getImageBytes() { return datosImagen; }
    public void setImageBytes(byte[] bytes) { this.datosImagen = (bytes != null) ? bytes : new byte[0]; }

    @Override
    public String publicar() {
        marcarPublicado();
        return "[IMAGEN] " + getTitle() + " (" + (datosImagen != null ? datosImagen.length : 0) + " bytes)";
    }

    @Override
    public String toString() {
        return "Imagen{id=" + getId() + ", titulo=" + getTitle() + ", categoria=" + getCategory() + ", publicado=" + isPublished() + ", bytes=" + (datosImagen != null ? datosImagen.length : 0) + "}";
    }
}
