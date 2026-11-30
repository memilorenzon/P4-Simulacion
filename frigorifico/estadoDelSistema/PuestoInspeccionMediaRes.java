package frigorifico.estadoDelSistema;

/**
 * Inspección veterinaria de las medias reses. Su cola tiene un límite: cuando
 * está llena, la máquina de faena que termina queda bloqueada.
 */
public class PuestoInspeccionMediaRes extends EstacionBase {

    private final int limiteCola;

    public PuestoInspeccionMediaRes(int capacidad, int limiteCola) {
        super("Inspección de media res", capacidad);
        this.limiteCola = limiteCola;
    }

    /** Hay lugar para recibir a un animal: un puesto libre o lugar en la cola. */
    public boolean puedeRecibir() {
        return estaDisponible() || getLongitudCola() < limiteCola;
    }

    public int getLimiteCola() {
        return limiteCola;
    }
}
