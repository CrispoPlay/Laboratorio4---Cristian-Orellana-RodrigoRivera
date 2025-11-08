import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.nio.file.Files;

public class VistaSwing extends JFrame {

    private final ControladorContenido controlador;
    private Usuario usuarioActual;

    private JTextField campoBuscar;
    private JComboBox<String> comboCategoria;
    private JComboBox<String> comboTipo;
    private JTable tabla;
    private DefaultTableModel modelo;

    public VistaSwing(ControladorContenido controlador, Usuario usuarioActual) {
        super("EGA — Sistema de Gestión de Contenidos");
        this.controlador = controlador;
        this.usuarioActual = usuarioActual;
        construirUI();
        cargarTabla();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 600);
        setLocationRelativeTo(null);
    }

    private void construirUI() {
        setLayout(new BorderLayout(10,10));

        // ===== Menú (cerrar sesión) =====
        JMenuBar barra = new JMenuBar();
        JMenu menuUsuario = new JMenu("Usuario");
        JMenuItem itemCerrar = new JMenuItem("Cerrar sesión");
        itemCerrar.addActionListener(e -> cerrarSesion());
        menuUsuario.add(itemCerrar);
        barra.add(menuUsuario);
        setJMenuBar(barra);

        // ===== Barra de acciones =====
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        acciones.setBackground(new Color(230,243,255));
        JButton btnNuevoArticulo = new JButton("📝 Nuevo Artículo");
        JButton btnNuevoVideo = new JButton("▶ Nuevo Video");
        JButton btnNuevaImagen = new JButton("🖼️ Nueva Imagen");
        JButton btnReporte = new JButton("📊 Generar Reporte");
        acciones.add(btnNuevoArticulo);
        acciones.add(btnNuevoVideo);
        acciones.add(btnNuevaImagen);
        acciones.add(btnReporte);
        add(acciones, BorderLayout.NORTH);

        // ===== Centro: filtros + tabla =====
        JPanel centro = new JPanel(new BorderLayout(8,8));
        centro.setBackground(new Color(250,250,252));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        filtros.setBackground(new Color(245,245,245));
        campoBuscar = new JTextField(18);
        filtros.add(new JLabel("Buscar:"));
        filtros.add(campoBuscar);

        comboCategoria = new JComboBox<>(new String[]{"Todas", "ARTES","CIENCIA","TECNOLOGIA","EDUCACION","NOTICIAS","ENTRETENIMIENTO"});
        filtros.add(new JLabel("Categoría:"));
        filtros.add(comboCategoria);

        comboTipo = new JComboBox<>(new String[]{"Todos","Artículo","Video","Imagen"});
        filtros.add(new JLabel("Tipo:"));
        filtros.add(comboTipo);

        JButton btnAplicarFiltros = new JButton("Aplicar filtros");
        filtros.add(btnAplicarFiltros);

        centro.add(filtros, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new String[]{"Miniatura","ID","Título","Tipo","Autor","Estado"}, 0) {
            public boolean isCellEditable(int r, int c){ return false; }
            public Class<?> getColumnClass(int columnIndex){ return columnIndex==0 ? Icon.class : Object.class; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(48);
        tabla.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(tabla);
        centro.add(scroll, BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        // ===== Inferior: acciones de fila =====
        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        JButton btnEditar = new JButton("✏ Editar");
        JButton btnEliminar = new JButton("🗑 Eliminar");
        JButton btnPublicar = new JButton("✅ Publicar");
        JButton btnVer = new JButton("👁 Ver imagen");
        inferior.add(btnEditar);
        inferior.add(btnEliminar);
        inferior.add(btnPublicar);
        inferior.add(btnVer);
        add(inferior, BorderLayout.SOUTH);

        // Listeners
        btnNuevoArticulo.addActionListener(e -> crearContenido("Articulo"));
        btnNuevoVideo.addActionListener(e -> crearContenido("Video"));
        btnNuevaImagen.addActionListener(e -> crearContenido("Imagen"));
        btnReporte.addActionListener(e -> mostrarReporte());
        btnAplicarFiltros.addActionListener(e -> cargarTabla());
        btnEditar.addActionListener(e -> editarSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        btnPublicar.addActionListener(e -> publicarSeleccionado());
        btnVer.addActionListener(e -> verImagenSeleccionada());
    }

    private void cargarTabla() {
        ArrayList<Contenido> lista = controlador.listarTodos();

        String catSel = (String) comboCategoria.getSelectedItem();
        if (catSel != null && !"Todas".equals(catSel)) {
            Categoria c = Categoria.valueOf(catSel);
            ArrayList<Contenido> filtrada = new ArrayList<>();
            for (Contenido con : lista) if (con.getCategory() == c) filtrada.add(con);
            lista = filtrada;
        }

        String tipoSel = (String) comboTipo.getSelectedItem();
        if (tipoSel != null && !"Todos".equals(tipoSel)) {
            ArrayList<Contenido> filtrada = new ArrayList<>();
            Class<?> clazz = "Artículo".equals(tipoSel) ? Articulo.class :
                             "Video".equals(tipoSel) ? Video.class : Imagen.class;
            for (Contenido con : lista) if (clazz.isInstance(con)) filtrada.add(con);
            lista = filtrada;
        }

        String busqueda = campoBuscar.getText().trim().toLowerCase();
        if (!busqueda.isEmpty()) {
            ArrayList<Contenido> filtrada = new ArrayList<>();
            for (Contenido con : lista) {
                boolean ok = con.getTitle().toLowerCase().contains(busqueda)
                          || con.getAuthor().toLowerCase().contains(busqueda);
                if (!ok) for (Etiqueta e : con.getTags()) { if (e.valor().contains(busqueda)) { ok = true; break; } }
                if (ok) filtrada.add(con);
            }
            lista = filtrada;
        }

        modelo.setRowCount(0);
        for (Contenido c : lista) {
            String tipo = c.getClass().getSimpleName();
            String estado = c.isPublished() ? "Publicado" : "Borrador";
            Icon mini = null;
            if (c instanceof Imagen) {
                byte[] bytes = ((Imagen)c).getImageBytes();
                mini = crearMiniatura(bytes, 48);
            }
            modelo.addRow(new Object[]{ mini, c.getId(), c.getTitle(), tipo, c.getAuthor(), estado });
        }
    }

    private void crearContenido(String tipo) {
        try {
            String id = JOptionPane.showInputDialog(this, "ID:");
            if (id == null || id.isBlank()) return;
            String titulo = JOptionPane.showInputDialog(this, "Título:");
            if (titulo == null) return;
            String autor = JOptionPane.showInputDialog(this, "Autor:");
            if (autor == null) return;

            Categoria categoria = pedirCategoria();
            ArrayList<Etiqueta> etiquetas = pedirEtiquetas();

            if ("Articulo".equals(tipo)) {
                String cuerpo = JOptionPane.showInputDialog(this, "Cuerpo del artículo:");
                controlador.crear(usuarioActual, new Articulo(id, titulo, autor, categoria, etiquetas, cuerpo));
            } else if ("Video".equals(tipo)) {
                String url = JOptionPane.showInputDialog(this, "URL del video:");
                controlador.crear(usuarioActual, new Video(id, titulo, autor, categoria, etiquetas, url));
            } else if ("Imagen".equals(tipo)) {
                JFileChooser fc = new JFileChooser();
                fc.setDialogTitle("Seleccionar imagen");
                fc.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG, GIF)", "jpg","jpeg","png","gif"));
                int res = fc.showOpenDialog(this);
                if (res != JFileChooser.APPROVE_OPTION) return;
                java.io.File file = fc.getSelectedFile();
                byte[] bytes = Files.readAllBytes(file.toPath());
                controlador.crear(usuarioActual, new Imagen(id, titulo, autor, categoria, etiquetas, bytes));
            }
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Selecciona una fila."); return; }
        String id = (String) modelo.getValueAt(fila, 1);
        String tituloActual = (String) modelo.getValueAt(fila, 2);
        String nuevoTitulo = JOptionPane.showInputDialog(this, "Nuevo título:", tituloActual);
        if (nuevoTitulo == null) return;
        Categoria nuevaCategoria = pedirCategoria();
        ArrayList<Etiqueta> nuevasEtiquetas = pedirEtiquetas();
        try {
            controlador.editar(usuarioActual, id, nuevoTitulo, nuevaCategoria, nuevasEtiquetas);
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Selecciona una fila."); return; }
        String id = (String) modelo.getValueAt(fila, 1);
        int conf = JOptionPane.showConfirmDialog(this, "¿Eliminar el contenido con ID " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;
        try {
            controlador.eliminar(usuarioActual, id);
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void publicarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Selecciona una fila."); return; }
        String id = (String) modelo.getValueAt(fila, 1);
        try {
            String salida = controlador.publicar(usuarioActual, id);
            JOptionPane.showMessageDialog(this, "Publicado:\n" + salida, "Publicación", JOptionPane.INFORMATION_MESSAGE);
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarReporte() {
        ArrayList<Contenido> todos = controlador.listarTodos();
        HashMap<String,Integer> porTipo = controlador.obtenerReportes().contarPorTipo(todos);
        HashMap<Categoria,Integer> porCat = controlador.obtenerReportes().contarPorCategoria(todos);
        ArrayList<Contenido> pubs = controlador.obtenerReportes().soloPublicados(todos);

        StringBuilder sb = new StringBuilder();
        sb.append("— Conteo por tipo —\n").append(porTipo).append("\n\n");
        sb.append("— Conteo por categoría —\n").append(porCat).append("\n\n");
        sb.append("— Publicados —\n");
        for (Contenido c : pubs) sb.append("• ").append(c.getTitle()).append(" (").append(c.getClass().getSimpleName()).append(")\n");

        JOptionPane.showMessageDialog(this, sb.toString(), "Reporte", JOptionPane.INFORMATION_MESSAGE);
    }

    private void cerrarSesion() {
        DialogoInicioSesion login = new DialogoInicioSesion(this);
        login.setVisible(true);
        if (!login.fueConfirmado()) return;
        this.usuarioActual = login.getUsuarioSeleccionado();
        setTitle("EGA — Sistema de Gestión de Contenidos — " + usuarioActual.obtenerNombre() + " (" + usuarioActual.obtenerRol() + ")");
        cargarTabla();
    }

    private Categoria pedirCategoria() {
        Object seleccion = JOptionPane.showInputDialog(this, "Categoría:", "Categoría",
                JOptionPane.QUESTION_MESSAGE, null,
                new Object[]{"ARTES","CIENCIA","TECNOLOGIA","EDUCACION","NOTICIAS","ENTRETENIMIENTO"}, "EDUCACION");
        if (seleccion == null) return Categoria.EDUCACION;
        return Categoria.valueOf(seleccion.toString());
    }

    private ArrayList<Etiqueta> pedirEtiquetas() {
        String linea = JOptionPane.showInputDialog(this, "Etiquetas separadas por coma:");
        ArrayList<Etiqueta> lista = new ArrayList<>();
        if (linea != null && !linea.isBlank()) {
            String[] partes = linea.split(",");
            for (String s : partes) lista.add(new Etiqueta(s));
        }
        return lista;
    }

    private Contenido obtenerPorId(String id) {
        ArrayList<Contenido> todos = controlador.listarTodos();
        for (Contenido c : todos) if (c.getId().equals(id)) return c;
        return null;
    }

    private Icon crearMiniatura(byte[] bytes, int size) {
        if (bytes == null || bytes.length == 0) return null;
        try {
            Image img = Toolkit.getDefaultToolkit().createImage(bytes);
            Image scaled = img.getScaledInstance(size, size, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) { return null; }
    }

    private void verImagenSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Selecciona una fila."); return; }
        String id = (String) modelo.getValueAt(fila, 1);
        Contenido c = obtenerPorId(id);
        if (!(c instanceof Imagen)) {
            JOptionPane.showMessageDialog(this, "La fila seleccionada no es una imagen."); return;
        }
        byte[] bytes = ((Imagen)c).getImageBytes();
        if (bytes == null || bytes.length == 0) {
            JOptionPane.showMessageDialog(this, "La imagen no tiene datos."); return;
        }
        Image img = Toolkit.getDefaultToolkit().createImage(bytes);
        ImageIcon icon = new ImageIcon(img);
        JLabel label = new JLabel();
        label.setIcon(icon);
        JScrollPane sp = new JScrollPane(label);
        sp.setPreferredSize(new java.awt.Dimension(600, 400));
        JOptionPane.showMessageDialog(this, sp, c.getTitle(), JOptionPane.PLAIN_MESSAGE);
    }
}
