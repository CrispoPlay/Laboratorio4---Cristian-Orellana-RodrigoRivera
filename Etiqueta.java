public class Etiqueta {
    private final String valor;

    public Etiqueta(String valor) {
        this.valor = valor.trim().toLowerCase();
    }

    public String valor() { return valor; }

    @Override
    public boolean equals(Object o) {
        if(!(o instanceof Etiqueta)) return false;
        Etiqueta e = (Etiqueta)o;
        return valor.equals(e.valor);
    }

    @Override
    public int hashCode() { return valor.hashCode(); }

    @Override
    public String toString() { return "#" + valor; }
}
