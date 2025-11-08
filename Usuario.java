public abstract class Usuario {
    protected String nombre;
    protected String correo;
    protected Rol rol;

    protected Usuario(String nombre, String correo, Rol rol) {
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
    }

    public String obtenerNombre() { return nombre; }
    public Rol obtenerRol() { return rol; }

    public abstract boolean puedeCrear();
    public abstract boolean puedeEditar();
    public abstract boolean puedePublicar();
    public abstract boolean puedeEliminar();
}
