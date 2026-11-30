package frigorifico.estadoDelSistema;

/**
 * Zona refrigerada de espera antes de la cámara, con capacidad limitada.
 * Los animales esperan en orden de llegada. Toda espera acá la causa la cámara.
 */
public class Antecamara extends EstacionBase {

    private double esperaMaxima;

    public Antecamara(int capacidad) {
        super("Antecámara", capacidad);
    }

    @Override
    public void inicializar() {
        super.inicializar();
        esperaMaxima = 0;
    }

    public boolean hayLugar() {
        return estaDisponible();
    }

    public void ingresar(Animal animal, double ahora) {
        ocupar(ahora);
        encolar(animal, ahora);
    }

    /** Saca al primero y devuelve su espera en la antecámara. */
    public Animal retirar(double ahora) {
        Animal primero = getCola().peek();
        double desde = primero == null ? ahora : primero.getTiempoUltimoCambio();
        Animal animal = desencolar(ahora, true);
        if (animal != null) {
            // Solo la cohorte, igual que la variable de respuesta (y que el tally de Simio)
            if (animal.isEnCohorte()) {
                esperaMaxima = Math.max(esperaMaxima, ahora - desde);
            }
            liberar(ahora);
        }
        return animal;
    }

    public double getEsperaMaxima() {
        return esperaMaxima;
    }
}
