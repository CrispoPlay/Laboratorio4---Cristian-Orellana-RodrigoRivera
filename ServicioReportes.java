import java.util.ArrayList;
import java.util.HashMap;

public class ServicioReportes {
    public HashMap<String, Integer> contarPorTipo(ArrayList<Contenido> todos) {
        HashMap<String, Integer> mapa = new HashMap<>();
        for (Contenido c : todos) {
            String clave = c.getClass().getSimpleName();
            mapa.put(clave, mapa.getOrDefault(clave, 0) + 1);
        }
        return mapa;
    }

    public HashMap<Categoria, Integer> contarPorCategoria(ArrayList<Contenido> todos) {
        HashMap<Categoria, Integer> mapa = new HashMap<>();
        for (Contenido c : todos) {
            Categoria clave = c.getCategory();
            mapa.put(clave, mapa.getOrDefault(clave, 0) + 1);
        }
        return mapa;
    }

    public ArrayList<Contenido> soloPublicados(ArrayList<Contenido> todos) {
        ArrayList<Contenido> resultado = new ArrayList<>();
        for (Contenido c : todos) if (c.isPublished()) resultado.add(c);
        return resultado;
    }
}
