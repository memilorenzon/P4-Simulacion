package frigorifico.estadoDelSistema;

import des.Entity;

/**
 * Representa a un animal (bovino) que ingresa y fluye a través de las
 * distintas etapas del proceso productivo del frigorífico.
 */
public class Animal extends Entity {

    private double tiempoArribo;
    private String categoria;           // Novillo, Vaquillona, Vaca
    private String destinoComercial;    // Mercado Interno Mayorista, Mercado Interno Minorista, Exportación
    private boolean aprobadoExportacion;
    private double tiempoUltimoCambio;

    public Animal(String id, double tiempoArribo, String categoria, String destinoComercial) {
        super(id, "ARRIBADO");
        this.tiempoArribo = tiempoArribo;
        this.categoria = categoria;
        this.destinoComercial = destinoComercial;
        this.aprobadoExportacion = true; // Por defecto apto hasta la inspección
        this.tiempoUltimoCambio = tiempoArribo;
    }

    public double getTiempoArribo() {
        return tiempoArribo;
    }

    public void setTiempoArribo(double tiempoArribo) {
        this.tiempoArribo = tiempoArribo;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDestinoComercial() {
        return destinoComercial;
    }

    public void setDestinoComercial(String destinoComercial) {
        this.destinoComercial = destinoComercial;
    }

    public boolean isAprobadoExportacion() {
        return aprobadoExportacion;
    }

    public void setAprobadoExportacion(boolean aprobadoExportacion) {
        this.aprobadoExportacion = aprobadoExportacion;
    }

    public double getTiempoUltimoCambio() {
        return tiempoUltimoCambio;
    }

    public void setTiempoUltimoCambio(double tiempoUltimoCambio) {
        this.tiempoUltimoCambio = tiempoUltimoCambio;
    }
}
