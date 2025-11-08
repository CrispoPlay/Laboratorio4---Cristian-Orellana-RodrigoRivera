public class Editor extends Usuario {
    public Editor(String nombre, String correo) { super(nombre, correo, Rol.EDITOR); }
    @Override public boolean puedeCrear() {return false;}
    @Override public boolean puedeEditar() {return true; }   
    @Override public boolean puedePublicar() { return true; }
    @Override public boolean puedeEliminar() { return false; }
}
