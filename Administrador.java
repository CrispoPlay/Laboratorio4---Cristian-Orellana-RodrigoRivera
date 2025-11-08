public class Administrador extends Usuario {
    public Administrador(String nombre, String correo) { super(nombre, correo, Rol.ADMINISTRADOR); }
    @Override public boolean puedeCrear() {return true;}
    @Override public boolean puedeEditar() {return false; }
    @Override public boolean puedePublicar() { return false; }
    @Override public boolean puedeEliminar() { return true; }
}
