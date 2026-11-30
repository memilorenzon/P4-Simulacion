package frigorifico.componentesPropios;

import des.LibreriaDeRutinas;

import java.util.Random;

/**
 * Generación de las variables aleatorias del frigorífico, con los datos finales
 * acordados (hoja "Datos a utilizar" y decisiones D1 a D9). Tiempos en minutos.
 *
 * La semilla sale de ParametrosFrigorifico.SEMILLA para que cada réplica sea
 * reproducible y todas las configuraciones usen los mismos números aleatorios.
 */
public class LibreriaDeRutinasFrigorifico extends LibreriaDeRutinas {

    // Un generador por proceso: así las llegadas y los sorteos son los mismos en
    // todas las configuraciones con la misma semilla (números aleatorios comunes).
    private final Random llegadas;
    private final Random servicios;
    private final Random enfriamiento;
    private final Random destinos;

    // Animales por camión: tabla empírica de 74 tropas (2021), tope de 50 por camión
    private static final int[] DESDE = {1, 11, 21, 31, 41, 51};
    private static final int[] HASTA = {10, 20, 30, 40, 50, 60};
    private static final double[] ACUMULADA = {22 / 74.0, 50 / 74.0, 60 / 74.0, 70 / 74.0, 72 / 74.0, 1.0};
    private static final int TOPE_POR_CAMION = 50;

    // Categoría: NT 45,1 %, VQ 39,6 %, VA 11,0 %; "otros" (4,3 %) excluido y renormalizado
    private static final double P_NOVILLO = 45.1 / 95.7;
    private static final double P_VAQUILLONA = 39.6 / 95.7;

    public LibreriaDeRutinasFrigorifico() {
        this(ParametrosFrigorifico.SEMILLA);
    }

    public LibreriaDeRutinasFrigorifico(long semilla) {
        super();
        this.llegadas = new Random(semilla * 1_000 + 1);
        this.servicios = new Random(semilla * 1_000 + 2);
        this.enfriamiento = new Random(semilla * 1_000 + 3);
        this.destinos = new Random(semilla * 1_000 + 4);
    }

    // ------------------------------------------------------------------
    // Distribuciones básicas
    // ------------------------------------------------------------------

    public static double exponencial(Random r, double media) {
        return -media * Math.log(1.0 - r.nextDouble());
    }

    /** Triangular por transformada inversa: mínimo a, moda c, máximo b. */
    public static double triangular(Random r, double a, double c, double b) {
        double u = r.nextDouble();
        double corte = (c - a) / (b - a);
        if (u < corte) {
            return a + Math.sqrt(u * (b - a) * (c - a));
        }
        return b - Math.sqrt((1 - u) * (b - a) * (b - c));
    }

    public static boolean bernoulli(Random r, double p) {
        return r.nextDouble() < p;
    }

    // ------------------------------------------------------------------
    // Llegadas
    // ------------------------------------------------------------------

    /** Exponencial con media 240 min (42 camiones por semana, sin calendario), dividida por el factor de carga. */
    public double tiempoEntreArribosCamiones() {
        return exponencial(llegadas, 240.0 / ParametrosFrigorifico.FACTOR_CARGA);
    }

    /** Empírica por intervalos: se elige el intervalo y adentro es uniforme discreta. */
    public int cantidadAnimalesPorCamion() {
        double u = llegadas.nextDouble();
        int i = 0;
        while (u > ACUMULADA[i]) {
            i++;
        }
        int cantidad = DESDE[i] + llegadas.nextInt(HASTA[i] - DESDE[i] + 1);
        return Math.min(cantidad, TOPE_POR_CAMION);
    }

    /** Novillo 47,1 %, Vaquillona 41,4 %, Vaca 11,5 %. */
    public String determinarCategoriaAnimal() {
        double u = llegadas.nextDouble();
        if (u < P_NOVILLO) {
            return "Novillo";
        } else if (u < P_NOVILLO + P_VAQUILLONA) {
            return "Vaquillona";
        }
        return "Vaca";
    }

    // ------------------------------------------------------------------
    // Tiempos de servicio (minutos por animal)
    // ------------------------------------------------------------------

    public double tiempoClasificacion() {
        return triangular(servicios, 0.5, 1.0, 2.0);
    }

    /** Faena por categoría (D4): más lenta y variable cuanto más pesada. */
    public double tiempoFaena(String categoria) {
        switch (categoria) {
            case "Vaquillona": return triangular(servicios, 2.0, 2.5, 3.5);
            case "Novillo":    return triangular(servicios, 2.0, 3.0, 4.0);
            default:           return triangular(servicios, 2.5, 3.5, 5.0);
        }
    }

    /** Inspección de una media res: triangular 1 / 3 / 5 min. */
    public double tiempoInspeccionUnaMediaRes() {
        return triangular(servicios, 1.0, 3.0, 5.0);
    }

    /** Inspección del animal: dos medias reses (dos sorteos). */
    public double tiempoInspeccionAnimal() {
        return tiempoInspeccionUnaMediaRes() + tiempoInspeccionUnaMediaRes();
    }

    /** Reinspección: 2 % por media res, o sea 1 - 0,98^2 (cerca del 4 %) por animal. */
    public boolean requiereReinspeccion() {
        double p = 1 - Math.pow(1 - ParametrosFrigorifico.PROB_REINSPECCION_MEDIA_RES, 2);
        return bernoulli(servicios, p);
    }

    /** Enfriamiento: triangular 24 / 38,5 / 50 h. */
    public double tiempoEnfriamiento() {
        return triangular(enfriamiento, 24.0, 38.5, 50.0) * 60.0;
    }

    /** Desposte: triangular 20 / 30 / 40 min por media res, dos sorteos. */
    public double tiempoDesposte() {
        return triangular(servicios, 20.0, 30.0, 40.0) + triangular(servicios, 20.0, 30.0, 40.0);
    }

    /** Envasado: triangular 5 / 10 / 20 min por media res, dos sorteos. */
    public double tiempoEnvasado() {
        return triangular(servicios, 5.0, 10.0, 20.0) + triangular(servicios, 5.0, 10.0, 20.0);
    }

    /** Inspección de exportación (D5): triangular 5 / 10 / 15 min por animal. */
    public double tiempoInspeccionExportacion() {
        return triangular(servicios, 5.0, 10.0, 15.0);
    }

    // ------------------------------------------------------------------
    // Sorteos de destino
    // ------------------------------------------------------------------

    /** 30 % exportación, 70 % mercado interno; independiente de la categoría (S9). */
    public boolean esDestinoExportacion() {
        return bernoulli(destinos, ParametrosFrigorifico.PROB_EXPORTACION);
    }

    /** 90 % aprobado, 10 % rechazado. */
    public boolean esAprobadoParaExportacion() {
        return !bernoulli(destinos, ParametrosFrigorifico.PROB_RECHAZO_EXPORTACION);
    }
}
