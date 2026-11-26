package frigorifico.componentesPropios;

import des.LibreriaDeRutinas;
import java.util.Random;

/**
 * Centraliza la generación de variables estocásticas y determinísticas
 * para la simulación del Frigorífico Bovino.
 * 
 * NOTA: Los métodos contienen valores base/estimados que pueden ser reemplazados
 * fácilmente con las distribuciones reales obtenidas en la recolección de datos.
 */
public class LibreriaDeRutinasFrigorifico extends LibreriaDeRutinas {

    private Random random;

    public LibreriaDeRutinasFrigorifico() {
        super();
        this.random = new Random();
    }

    // Constructor con semilla para reproducibilidad experimental
    public LibreriaDeRutinasFrigorifico(long seed) {
        super();
        this.random = new Random(seed);
    }

    // ==========================================
    // 1. GENERACIÓN DE LLEGADAS Y TAMAÑO DE LOTE
    // ==========================================

    /**
     * Tiempo entre arribos de camiones jaula (en minutos).
     * Por defecto: Exponencial con media de 60 minutos.
     */
    public double tiempoEntreArribosCamiones() {
        double media = 60.0;
        return -media * Math.log(1.0 - random.nextDouble());
    }

    /**
     * Cantidad de animales transportados por un camión jaula.
     * Por defecto: Uniforme discreta entre 20 y 40 animales.
     */
    public int cantidadAnimalesPorCamion() {
        return 20 + random.nextInt(21);
    }

    // ==========================================
    // 2. ATRIBUTOS DEL ANIMAL
    // ==========================================

    /**
     * Determina la categoría del animal: Novillo (50%), Vaquillona (30%), Vaca (20%).
     */
    public String determinarCategoriaAnimal() {
        double r = random.nextDouble();
        if (r < 0.50) {
            return "Novillo";
        } else if (r < 0.80) {
            return "Vaquillona";
        } else {
            return "Vaca";
        }
    }

    /**
     * Determina el canal comercial inicial:
     * - Mercado Interno Mayorista (35%)
     * - Mercado Interno Minorista (40%)
     * - Exportación (25%)
     */
    public String determinarDestinoComercial() {
        double r = random.nextDouble();
        if (r < 0.35) {
            return "Mercado Interno Mayorista";
        } else if (r < 0.75) {
            return "Mercado Interno Minorista";
        } else {
            return "Exportación";
        }
    }

    // ==========================================
    // 3. TIEMPOS DE SERVICIO POR ETAPA (minutos)
    // ==========================================

    public double tiempoRecepcion() {
        // Tiempo de descarga y clasificación por animal (ej. 1 a 2 min)
        return 1.0 + random.nextDouble() * 1.0;
    }

    public double tiempoEsperaCorral() {
        // Tiempo mínimo/estándar de permanencia y reposo en corrales (ej. 120 a 180 min)
        return 120.0 + random.nextDouble() * 60.0;
    }

    public double tiempoFaena() {
        // Faena e insensibilizado por animal (ej. 1.2 a 2.0 min)
        return 1.2 + random.nextDouble() * 0.8;
    }

    public double tiempoInspeccionMediaRes() {
        // Inspección veterinaria sanitaria (ej. 0.5 a 1.0 min)
        return 0.5 + random.nextDouble() * 0.5;
    }

    public double tiempoCamaraFrigorifica() {
        // Enfriamiento de medias reses (ej. 720 a 1440 min = 12 a 24 hs)
        return 720.0 + random.nextDouble() * 720.0;
    }

    public double tiempoDesposte() {
        // Desposte y fraccionamiento para mercado minorista (ej. 3 a 5 min)
        return 3.0 + random.nextDouble() * 2.0;
    }

    public double tiempoEnvasado() {
        // Envasado al vacío / etiquetado para exportación (ej. 2 a 4 min)
        return 2.0 + random.nextDouble() * 2.0;
    }

    public double tiempoInspeccionExportacion() {
        // Control de requisitos aduaneros/sanitarios para exportación (ej. 1 a 2 min)
        return 1.0 + random.nextDouble() * 1.0;
    }

    /**
     * Probabilidad de cumplir requisitos de exportación.
     * Si no cumple (aprox 5% rechazo), se redirige a Mercado Interno.
     */
    public boolean esAprobadoParaExportacion() {
        double probabilidadRechazo = 0.05;
        return random.nextDouble() >= probabilidadRechazo;
    }

    public double tiempoDespacho() {
        // Bahía de carga y despacho (ej. 1 a 2 min por lote/animal)
        return 1.0 + random.nextDouble() * 1.0;
    }
}
