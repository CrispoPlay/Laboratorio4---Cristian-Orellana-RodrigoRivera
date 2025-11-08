import java.util.ArrayList;
import java.util.Scanner;
import java.nio.file.Files;
import java.nio.file.Paths;

public class MainConsola {

    private static ControladorContenido controlador;
    private static Scanner entrada;

    public static void main(String[] args) {
        RepositorioContenido repositorio = new RepositorioContenido();
        ServicioContenido servicio = new ServicioContenido(repositorio);
        ServicioReportes reportes = new ServicioReportes();
        controlador = new ControladorContenido(servicio, reportes);
        entrada = new Scanner(System.in);

        Usuario usuarioActual = elegirUsuario();

        boolean salir = false;
        while (!salir) {
            System.out.println("\n=== CMS BÁSICO (Consola) === Usuario: " + usuarioActual.obtenerNombre() + " (" + usuarioActual.obtenerRol() + ")");
            System.out.println("1) Crear  2) Editar  3) Publicar  4) Eliminar  5) Buscar");
            System.out.println("6) Filtrar por categoría  7) Filtrar por tipo  8) Reportes  9) Listar  0) Salir");
            String op = entrada.nextLine();
            try {
                switch (op) {
                    case "1": crear(usuarioActual); break;
                    case "2": editar(usuarioActual); break;
                    case "3": publicar(usuarioActual); break;
                    case "4": eliminar(usuarioActual); break;
                    case "5": buscar(); break;
                    case "6": filtrarCategoria(); break;
                    case "7": filtrarTipo(); break;
                    case "8": verReportes(); break;
                    case "9": listar(); break;
                    case "0": salir = true; break;
                    default: System.out.println("Opción inválida");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static Usuario elegirUsuario() {
        System.out.println("Seleccione usuario: 1) Administrador  2) Editor");
        String op = new Scanner(System.in).nextLine();
        if ("2".equals(op)) return new Editor("Elena Editora", "elena@ejemplo.com");
        return new Administrador("Alberto Admin", "alberto@ejemplo.com");
    }

    private static void crear(Usuario usuarioActual) {
        System.out.println("Tipo: 1) Artículo  2) Video  3) Imagen");
        String t = entrada.nextLine();
        System.out.print("ID: "); String id = entrada.nextLine();
        System.out.print("Título: "); String titulo = entrada.nextLine();
        System.out.print("Autor: "); String autor = entrada.nextLine();
        Categoria categoria = leerCategoria();
        ArrayList<Etiqueta> etiquetas = leerEtiquetas();

        if ("1".equals(t)) {
            System.out.print("Cuerpo: "); String cuerpo = entrada.nextLine();
            controlador.crear(usuarioActual, new Articulo(id, titulo, autor, categoria, etiquetas, cuerpo));
        } else if ("2".equals(t)) {
            System.out.print("URL del video: "); String url = entrada.nextLine();
            controlador.crear(usuarioActual, new Video(id, titulo, autor, categoria, etiquetas, url));
        } else if ("3".equals(t)) {
            System.out.print("Ruta de la imagen: "); String ruta = entrada.nextLine();
            try {
                byte[] bytes = Files.readAllBytes(Paths.get(ruta));
                controlador.crear(usuarioActual, new Imagen(id, titulo, autor, categoria, etiquetas, bytes));
            } catch (Exception ex) {
                System.out.println("No se pudo leer la imagen: " + ex.getMessage());
                return;
            }
        } else {
            System.out.println("Tipo inválido");
            return;
        }
        System.out.println("Creado correctamente.");
    }

    private static void editar(Usuario usuarioActual) {
        System.out.print("ID a editar: "); String id = entrada.nextLine();
        System.out.print("Nuevo título: "); String titulo = entrada.nextLine();
        Categoria categoria = leerCategoria();
        ArrayList<Etiqueta> etiquetas = leerEtiquetas();
        controlador.editar(usuarioActual, id, titulo, categoria, etiquetas);
        System.out.println("Editado correctamente.");
    }

    private static void publicar(Usuario usuarioActual) {
        System.out.print("ID a publicar: "); String id = entrada.nextLine();
        String salidaPublicacion = controlador.publicar(usuarioActual, id);
        System.out.println("Publicado:\n" + salidaPublicacion);
    }

    private static void eliminar(Usuario usuarioActual) {
        System.out.print("ID a eliminar: "); String id = entrada.nextLine();
        controlador.eliminar(usuarioActual, id);
        System.out.println("Eliminado correctamente.");
    }

    private static void buscar() {
        System.out.print("Palabra clave: ");
        String q = entrada.nextLine();
        ArrayList<Contenido> hallados = controlador.buscarPorPalabra(q);
        for (Contenido c : hallados) System.out.println(c);
        if (hallados.isEmpty()) System.out.println("Sin resultados.");
    }

    private static void filtrarCategoria() {
        Categoria c = leerCategoria();
        ArrayList<Contenido> lista = controlador.filtrarPorCategoria(c);
        for (Contenido cont : lista) System.out.println(cont);
        if (lista.isEmpty()) System.out.println("No hay elementos en esa categoría.");
    }

    private static void filtrarTipo() {
        System.out.println("Tipo: 1) Artículo  2) Video  3) Imagen");
        String t = entrada.nextLine();
        ArrayList<Contenido> lista = new ArrayList<>();
        if ("1".equals(t)) lista = controlador.filtrarPorTipo(Articulo.class);
        else if ("2".equals(t)) lista = controlador.filtrarPorTipo(Video.class);
        else if ("3".equals(t)) lista = controlador.filtrarPorTipo(Imagen.class);
        else System.out.println("Tipo inválido");

        for (Contenido cont : lista) System.out.println(cont);
        if (lista.isEmpty()) System.out.println("No hay elementos de ese tipo.");
    }

    private static void verReportes() {
        ArrayList<Contenido> todos = controlador.listarTodos();
        System.out.println("— Publicados —");
        for (Contenido c : controlador.obtenerReportes().soloPublicados(todos)) System.out.println(c);
        System.out.println("— Conteo por tipo — " + controlador.obtenerReportes().contarPorTipo(todos));
        System.out.println("— Conteo por categoría — " + controlador.obtenerReportes().contarPorCategoria(todos));
    }

    private static void listar() {
        ArrayList<Contenido> todos = controlador.listarTodos();
        for (Contenido c : todos) System.out.println(c);
        if (todos.isEmpty()) System.out.println("No hay contenidos.");
    }

    private static Categoria leerCategoria() {
        System.out.println("Categoría: 1=ARTES  2=CIENCIA  3=TECNOLOGIA  4=EDUCACION  5=NOTICIAS  6=ENTRETENIMIENTO");
        String op = entrada.nextLine();
        switch (op) {
            case "1": return Categoria.ARTES;
            case "2": return Categoria.CIENCIA;
            case "3": return Categoria.TECNOLOGIA;
            case "4": return Categoria.EDUCACION;
            case "5": return Categoria.NOTICIAS;
            case "6": return Categoria.ENTRETENIMIENTO;
            default:  return Categoria.EDUCACION;
        }
    }

    private static ArrayList<Etiqueta> leerEtiquetas() {
        System.out.print("Etiquetas separadas por coma: ");
        String linea = entrada.nextLine();
        ArrayList<Etiqueta> lista = new ArrayList<>();
        if (!linea.isBlank()) {
            String[] partes = linea.split(",");
            for (String s : partes) lista.add(new Etiqueta(s));
        }
        return lista;
    }
}
