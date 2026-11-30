package frigorifico.componentesPropios;

/**
 * Parámetros de una corrida. Se leen de las propiedades del sistema
 * (java -Dclave=valor ...) para poder correr el experimento sin recompilar.
 * Si una propiedad no se indica, se usa el valor base aprobado por el grupo.
 *
 * Unidad de tiempo del modelo: minutos.
 */
public final class ParametrosFrigorifico {

    private ParametrosFrigorifico() {
    }

    // Identificación de la corrida
    public static final long SEMILLA = leerLong("semilla", 1L);
    public static final String CONFIGURACION = System.getProperty("config", "base");
    public static final String ARCHIVO_CSV = System.getProperty("csv", "resultados.csv");

    // Factores del experimento
    public static final int CAPACIDAD_CAMARA = leerInt("camara", 600);          // animales (1.200 medias reses)
    public static final int PUESTOS_DESPOSTE = leerInt("desposte", 2);
    public static final double FACTOR_CARGA = leerDouble("carga", 1.0);         // 1.0 = carga actual, 1.5 = +50 %

    // Estaciones (decisiones D1 a D3 aprobadas)
    public static final int PUESTOS_CLASIFICACION = leerInt("clasificacion", 1);
    public static final int PUESTOS_INSPECCION_MEDIA_RES = leerInt("inspeccion", 1);
    public static final int LIMITE_COLA_INSPECCION = leerInt("colaInspeccion", 5);
    public static final int CAPACIDAD_ANTECAMARA = leerInt("antecamara", 20);
    public static final int PUESTOS_ENVASADO = leerInt("envasado", 2);
    public static final int PUESTOS_INSPECCION_EXPORTACION = leerInt("inspeccionExportacion", 2);

    // Corrida: una semana de calentamiento y una semana de medición (cohorte)
    public static final double INICIO_MEDICION = leerDouble("inicioMedicion", 10080.0);
    public static final double FIN_MEDICION = leerDouble("finMedicion", 20160.0);

    // Probabilidades
    public static final double PROB_EXPORTACION = leerDouble("probExportacion", 0.30);
    public static final double PROB_RECHAZO_EXPORTACION = 0.10;
    public static final double PROB_REINSPECCION_MEDIA_RES = 0.02;

    // Límite sanitario de espera en antecámara (D6), solo para verificar
    public static final double LIMITE_SANITARIO_ANTECAMARA = 6 * 60.0;

    public static double duracionMedicion() {
        return FIN_MEDICION - INICIO_MEDICION;
    }

    public static boolean estaEnMedicion(double tiempo) {
        return tiempo >= INICIO_MEDICION && tiempo < FIN_MEDICION;
    }

    private static int leerInt(String clave, int porDefecto) {
        String v = System.getProperty(clave);
        return v == null ? porDefecto : Integer.parseInt(v.trim());
    }

    private static long leerLong(String clave, long porDefecto) {
        String v = System.getProperty(clave);
        return v == null ? porDefecto : Long.parseLong(v.trim());
    }

    private static double leerDouble(String clave, double porDefecto) {
        String v = System.getProperty(clave);
        return v == null ? porDefecto : Double.parseDouble(v.trim());
    }
}
