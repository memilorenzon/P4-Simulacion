package frigorifico.componentesPropios;

import des.ContadoresEstadisticos;

/**
 * Acumula métricas y estadísticas durante el transcurso de la simulación.
 */
public class ContadoresEstadisticosFrigorifico extends ContadoresEstadisticos {

    // Contadores de flujo y productividad
    private int totalCamionesArribados;
    private int totalAnimalesIngresados;
    private int totalAnimalesFaenados;
    private int totalAnimalesDespachados;

    // Desglose por canal comercial final
    private int totalDespachoMayorista;
    private int totalDespachoMinorista;
    private int totalDespachoExportacion;
    private int totalRedirigidosExportacion; // No conformes en exportación -> desviados a interno

    // Tiempos de permanencia acumulados (en minutos)
    private double tiempoTotalPermanencia;
    private int totalAnimalesMedidos;

    // Horas activas estimadas de cámaras y máquinas para estimación de emisiones/consumo
    private double tiempoOperativoCamaras;

    public ContadoresEstadisticosFrigorifico() {
        super();
    }

    @Override
    public void inicializar() {
        this.totalCamionesArribados = 0;
        this.totalAnimalesIngresados = 0;
        this.totalAnimalesFaenados = 0;
        this.totalAnimalesDespachados = 0;

        this.totalDespachoMayorista = 0;
        this.totalDespachoMinorista = 0;
        this.totalDespachoExportacion = 0;
        this.totalRedirigidosExportacion = 0;

        this.tiempoTotalPermanencia = 0.0;
        this.totalAnimalesMedidos = 0;
        this.tiempoOperativoCamaras = 0.0;
    }

    public void registrarArriboCamion(int cantidadAnimales) {
        this.totalCamionesArribados++;
        this.totalAnimalesIngresados += cantidadAnimales;
    }

    public void registrarFaena() {
        this.totalAnimalesFaenados++;
    }

    public void registrarDespacho(String destinoFinal, double tiempoCiclo) {
        this.totalAnimalesDespachados++;
        this.tiempoTotalPermanencia += tiempoCiclo;
        this.totalAnimalesMedidos++;

        if ("Mercado Interno Mayorista".equalsIgnoreCase(destinoFinal)) {
            this.totalDespachoMayorista++;
        } else if ("Mercado Interno Minorista".equalsIgnoreCase(destinoFinal)) {
            this.totalDespachoMinorista++;
        } else if ("Exportación".equalsIgnoreCase(destinoFinal)) {
            this.totalDespachoExportacion++;
        }
    }

    public void registrarRedireccionExportacion() {
        this.totalRedirigidosExportacion++;
    }

    // Getters
    public int getTotalCamionesArribados() { return totalCamionesArribados; }
    public int getTotalAnimalesIngresados() { return totalAnimalesIngresados; }
    public int getTotalAnimalesFaenados() { return totalAnimalesFaenados; }
    public int getTotalAnimalesDespachados() { return totalAnimalesDespachados; }
    public int getTotalDespachoMayorista() { return totalDespachoMayorista; }
    public int getTotalDespachoMinorista() { return totalDespachoMinorista; }
    public int getTotalDespachoExportacion() { return totalDespachoExportacion; }
    public int getTotalRedirigidosExportacion() { return totalRedirigidosExportacion; }
    public double getTiempoTotalPermanencia() { return tiempoTotalPermanencia; }
    public int getTotalAnimalesMedidos() { return totalAnimalesMedidos; }

    public double getTiempoMedioPermanencia() {
        return totalAnimalesMedidos > 0 ? tiempoTotalPermanencia / totalAnimalesMedidos : 0.0;
    }
}
