package frigorifico.estadoDelSistema;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Línea de faena con una máquina por categoría. Cada animal usa solo la
 * máquina de su categoría, aunque otra esté libre (regla fija, supuesto S8).
 */
public class Faena {

    public static final String[] CATEGORIAS = {"Novillo", "Vaquillona", "Vaca"};

    private final Map<String, EstacionBase> maquinas = new LinkedHashMap<>();

    public Faena() {
        for (String categoria : CATEGORIAS) {
            maquinas.put(categoria, new EstacionBase("Máquina de faena " + categoria, 1));
        }
    }

    public void inicializar() {
        for (EstacionBase maquina : maquinas.values()) {
            maquina.inicializar();
        }
    }

    public EstacionBase getMaquina(String categoria) {
        return maquinas.get(categoria);
    }

    public List<EstacionBase> getMaquinas() {
        return new ArrayList<>(maquinas.values());
    }
}
