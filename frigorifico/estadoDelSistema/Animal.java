package frigorifico.estadoDelSistema;

import des.Entity;
import frigorifico.componentesPropios.ParametrosFrigorifico;

/**
 * Entidad transitoria del modelo. El animal viaja entero de principio a fin:
 * sus 2 medias reses van juntas y tiene un solo destino comercial.
 */
public class Animal extends Entity {

    public static final String VIVO = "VIVO";
    public static final String MEDIARES = "MEDIARES";
    public static final String CORTES = "CORTES";

    public static final String INTERNO = "Interno";
    public static final String EXPORTACION = "Exportacion";

    private final int identificador;
    private final double tiempoArribo;
    private final String categoria;          // Novillo, Vaquillona o Vaca
    private final String rangoPeso;          // derivado de la categoría
    private final boolean enCohorte;         // llegó durante la semana de medición

    private String estadoAnimal;             // VIVO, MEDIARES o CORTES
    private String destinoComercial;         // se sortea al salir de la cámara
    private boolean aprobadoExportacion;
    private boolean reinspeccionado;

    private double tiempoUltimoCambio;       // entrada a la cola o servicio actual
    private double tiempoEnfriamiento;
    private double tiempoSalida = -1;

    private double esperaTotal;              // toda la espera en colas, antecámara y bloqueos
    private double esperaPorCamara;          // parte de la espera causada por la cámara llena
    private double marcaCamara;              // bloqueo acumulado de la inspección al empezar a esperar

    public Animal(int identificador, double tiempoArribo, String categoria) {
        super("BOV-" + identificador, "EN_CLASIFICACION");
        this.identificador = identificador;
        this.tiempoArribo = tiempoArribo;
        this.categoria = categoria;
        this.rangoPeso = rangoDe(categoria);
        this.enCohorte = ParametrosFrigorifico.estaEnMedicion(tiempoArribo);
        this.estadoAnimal = VIVO;
        this.tiempoUltimoCambio = tiempoArribo;
    }

    /** Rango de peso de la media res según la mediana de cada categoría. */
    public static String rangoDe(String categoria) {
        switch (categoria) {
            case "Vaquillona": return "Liviano";   // mediana 85 kg (< 93)
            case "Novillo":    return "Medio";     // mediana 101 kg (93 a 110)
            default:           return "Pesado";    // Vaca, mediana 118 kg (>= 110)
        }
    }

    /** Mediana del peso de una media res de la categoría, en kg. */
    public double medianaPesoMediaRes() {
        switch (categoria) {
            case "Vaquillona": return 85.0;
            case "Novillo":    return 101.0;
            default:           return 118.0;
        }
    }

    /** Tiempo en sistema sin el enfriamiento: la variable de respuesta principal. */
    public double tiempoSinEnfriamiento() {
        return getTiempoEnSistema() - tiempoEnfriamiento;
    }

    public double getTiempoEnSistema() {
        return tiempoSalida - tiempoArribo;
    }

    /** Suma una espera ya terminada al animal y devuelve su duración. */
    public double sumarEspera(double ahora, boolean causadaPorCamara) {
        double espera = Math.max(0.0, ahora - tiempoUltimoCambio);
        esperaTotal += espera;
        if (causadaPorCamara) {
            esperaPorCamara += espera;
        }
        tiempoUltimoCambio = ahora;
        return espera;
    }

    public void sumarEsperaPorCamara(double espera) {
        esperaPorCamara += Math.max(0.0, espera);
    }

    @Override
    public void showState() {
        System.out.printf("Animal %s | %s | %s | estado %s | destino %s | arribo %.1f | salida %.1f%n",
                getId(), categoria, rangoPeso, estadoAnimal, destinoComercial, tiempoArribo, tiempoSalida);
    }

    public int getIdentificador() { return identificador; }
    public double getTiempoArribo() { return tiempoArribo; }
    public String getCategoria() { return categoria; }
    public String getRangoPeso() { return rangoPeso; }
    public boolean isEnCohorte() { return enCohorte; }
    public String getEstadoAnimal() { return estadoAnimal; }
    public void setEstadoAnimal(String estadoAnimal) { this.estadoAnimal = estadoAnimal; }
    public String getDestinoComercial() { return destinoComercial; }
    public void setDestinoComercial(String destinoComercial) { this.destinoComercial = destinoComercial; }
    public boolean isAprobadoExportacion() { return aprobadoExportacion; }
    public void setAprobadoExportacion(boolean aprobadoExportacion) { this.aprobadoExportacion = aprobadoExportacion; }
    public boolean isReinspeccionado() { return reinspeccionado; }
    public void setReinspeccionado(boolean reinspeccionado) { this.reinspeccionado = reinspeccionado; }
    public double getTiempoUltimoCambio() { return tiempoUltimoCambio; }
    public void setTiempoUltimoCambio(double tiempoUltimoCambio) { this.tiempoUltimoCambio = tiempoUltimoCambio; }
    public double getTiempoEnfriamiento() { return tiempoEnfriamiento; }
    public void setTiempoEnfriamiento(double tiempoEnfriamiento) { this.tiempoEnfriamiento = tiempoEnfriamiento; }
    public double getTiempoSalida() { return tiempoSalida; }
    public void setTiempoSalida(double tiempoSalida) { this.tiempoSalida = tiempoSalida; }
    public double getEsperaTotal() { return esperaTotal; }
    public double getEsperaPorCamara() { return esperaPorCamara; }
    public double getMarcaCamara() { return marcaCamara; }
    public void setMarcaCamara(double marcaCamara) { this.marcaCamara = marcaCamara; }
}
