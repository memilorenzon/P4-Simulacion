package frigorifico.estadoDelSistema;

import frigorifico.componentesPropios.ParametrosFrigorifico;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Estación de trabajo o recurso del frigorífico: capacidad, lugares ocupados,
 * cola FIFO y animales bloqueados (terminaron su servicio y no pueden avanzar
 * porque la estación siguiente está llena).
 *
 * También acumula las estadísticas de la estación. Las de tiempo (uso, bloqueo)
 * se miden solo dentro de la semana de medición; las esperas, solo de la cohorte.
 */
public class EstacionBase {

    private final String nombre;
    private int capacidad;
    private int ocupados;
    private final Queue<Animal> cola = new LinkedList<>();
    private final Queue<Animal> bloqueados = new LinkedList<>();

    // Estadísticas ponderadas por tiempo (semana de medición)
    private double ultimaActualizacion;
    private double areaOcupados;
    private int ocupadosMaximo;
    private double inicioBloqueo = -1;
    private double tiempoBloqueada;          // dentro de la semana de medición
    private double tiempoBloqueadaTotal;     // en toda la corrida

    // Estación cuyo bloqueo indica que la cámara detuvo la línea (la inspección).
    // Solo la tienen las estaciones que la cámara puede frenar: faena e inspección.
    private EstacionBase referenciaCamara;

    // Estadísticas de espera en cola (cohorte)
    private int atendidosCohorte;
    private double sumaEsperaCohorte;
    private double esperaMaximaCohorte;
    private int colaMaxima;
    private int pasaron;

    public EstacionBase(String nombre, int capacidad) {
        this.nombre = nombre;
        this.capacidad = capacidad;
    }

    public void inicializar() {
        ocupados = 0;
        cola.clear();
        bloqueados.clear();
        ultimaActualizacion = 0;
        areaOcupados = 0;
        ocupadosMaximo = 0;
        inicioBloqueo = -1;
        tiempoBloqueada = 0;
        tiempoBloqueadaTotal = 0;
        atendidosCohorte = 0;
        sumaEsperaCohorte = 0;
        esperaMaximaCohorte = 0;
        colaMaxima = 0;
        pasaron = 0;
    }

    // ------------------------------------------------------------------
    // Capacidad
    // ------------------------------------------------------------------

    public boolean estaDisponible() {
        return ocupados < capacidad;
    }

    public void ocupar(double ahora) {
        if (estaDisponible()) {
            actualizar(ahora);
            ocupados++;
            ocupadosMaximo = Math.max(ocupadosMaximo, ocupados);
        }
    }

    public void liberar(double ahora) {
        if (ocupados > 0) {
            actualizar(ahora);
            ocupados--;
        }
    }

    // ------------------------------------------------------------------
    // Cola
    // ------------------------------------------------------------------

    public void encolar(Animal animal, double ahora) {
        animal.setTiempoUltimoCambio(ahora);
        marcar(animal, ahora);
        cola.offer(animal);
        colaMaxima = Math.max(colaMaxima, cola.size());
    }

    /** Saca al primero de la cola y registra su espera como espera por máquina. */
    public Animal desencolar(double ahora) {
        return desencolar(ahora, false);
    }

    /** Saca al primero de la cola y registra su espera, indicando si la causó la cámara. */
    public Animal desencolar(double ahora, boolean causadaPorCamara) {
        Animal animal = cola.poll();
        if (animal != null) {
            double espera = animal.sumarEspera(ahora, causadaPorCamara);
            if (!causadaPorCamara) {
                atribuirACamara(animal, ahora);
            }
            registrarEspera(animal, espera);
        }
        return animal;
    }

    /** Registra a un animal que empezó el servicio sin hacer cola. */
    public void registrarAtencionDirecta(Animal animal, double ahora) {
        animal.setTiempoUltimoCambio(ahora);
        registrarEspera(animal, 0.0);
    }

    private void registrarEspera(Animal animal, double espera) {
        if (animal.isEnCohorte()) {
            atendidosCohorte++;
            sumaEsperaCohorte += espera;
            esperaMaximaCohorte = Math.max(esperaMaximaCohorte, espera);
        }
    }

    public boolean hayCola() {
        return !cola.isEmpty();
    }

    public int getLongitudCola() {
        return cola.size();
    }

    // ------------------------------------------------------------------
    // Bloqueo (el animal terminó el servicio y no tiene lugar adelante)
    // ------------------------------------------------------------------

    /** El animal queda ocupando su lugar en la estación hasta que haya lugar adelante. */
    public void bloquear(Animal animal, double ahora) {
        animal.setTiempoUltimoCambio(ahora);
        marcar(animal, ahora);
        bloqueados.offer(animal);
        if (estaBloqueada() && inicioBloqueo < 0) {
            inicioBloqueo = ahora;
        }
    }

    public boolean hayBloqueados() {
        return !bloqueados.isEmpty();
    }

    /** Instante en que se bloqueó el primer animal bloqueado (infinito si no hay). */
    public double getInicioPrimerBloqueo() {
        Animal primero = bloqueados.peek();
        return primero == null ? Double.MAX_VALUE : primero.getTiempoUltimoCambio();
    }

    /**
     * Saca al primer animal bloqueado. El lugar sigue ocupado: lo libera quien llama.
     * Si la estación es la inspección, el bloqueo lo causa la cámara llena y todo ese
     * tiempo es espera por cámara. En la faena, el bloqueo lo causa la cola de
     * inspección llena; solo cuenta como espera por cámara la parte en que la
     * inspección también estaba bloqueada.
     */
    public Animal desbloquear(double ahora) {
        Animal animal = bloqueados.poll();
        if (animal == null) {
            return null;
        }
        if (referenciaCamara == this) {
            animal.sumarEspera(ahora, true);
        } else {
            animal.sumarEspera(ahora, false);
            atribuirACamara(animal, ahora);
        }
        if (inicioBloqueo >= 0 && !estaBloqueada()) {
            tiempoBloqueada += solapamientoConMedicion(inicioBloqueo, ahora);
            tiempoBloqueadaTotal += ahora - inicioBloqueo;
            inicioBloqueo = -1;
        }
        return animal;
    }

    /** Tiempo total que la estación estuvo bloqueada desde el inicio hasta ahora. */
    public double bloqueoAcumulado(double ahora) {
        return tiempoBloqueadaTotal + (inicioBloqueo >= 0 ? ahora - inicioBloqueo : 0);
    }

    public void setReferenciaCamara(EstacionBase referenciaCamara) {
        this.referenciaCamara = referenciaCamara;
    }

    private void marcar(Animal animal, double ahora) {
        if (referenciaCamara != null) {
            animal.setMarcaCamara(referenciaCamara.bloqueoAcumulado(ahora));
        }
    }

    /** Suma como espera por cámara la parte de la espera en que la inspección estuvo bloqueada por la cámara. */
    private void atribuirACamara(Animal animal, double ahora) {
        if (referenciaCamara != null) {
            animal.sumarEsperaPorCamara(referenciaCamara.bloqueoAcumulado(ahora) - animal.getMarcaCamara());
        }
    }

    /** Todos los lugares de la estación están ocupados por animales bloqueados. */
    public boolean estaBloqueada() {
        return capacidad > 0 && bloqueados.size() >= capacidad;
    }

    // ------------------------------------------------------------------
    // Salidas y puntos de paso sin tiempo
    // ------------------------------------------------------------------

    public void registrarPaso(Animal animal) {
        pasaron++;
    }

    public int getPasaron() {
        return pasaron;
    }

    // ------------------------------------------------------------------
    // Estadísticas
    // ------------------------------------------------------------------

    private void actualizar(double ahora) {
        areaOcupados += ocupados * solapamientoConMedicion(ultimaActualizacion, ahora);
        ultimaActualizacion = ahora;
    }

    /** Cierra las integrales al final de la corrida. */
    public void cerrar(double ahora) {
        actualizar(ahora);
        if (inicioBloqueo >= 0) {
            tiempoBloqueada += solapamientoConMedicion(inicioBloqueo, ahora);
            tiempoBloqueadaTotal += ahora - inicioBloqueo;
            inicioBloqueo = ahora;
        }
    }

    public static double solapamientoConMedicion(double desde, double hasta) {
        double a = Math.max(desde, ParametrosFrigorifico.INICIO_MEDICION);
        double b = Math.min(hasta, ParametrosFrigorifico.FIN_MEDICION);
        return Math.max(0.0, b - a);
    }

    /** Uso: tiempo ocupado sobre tiempo disponible en la semana de medición. */
    public double getUsoPromedio() {
        return capacidad <= 0 ? 0 : areaOcupados / (capacidad * ParametrosFrigorifico.duracionMedicion());
    }

    /** Lugares ocupados en promedio durante la semana de medición. */
    public double getOcupadosPromedio() {
        return areaOcupados / ParametrosFrigorifico.duracionMedicion();
    }

    public double getAreaOcupados() { return areaOcupados; }
    public int getOcupadosMaximo() { return ocupadosMaximo; }
    public double getTiempoBloqueada() { return tiempoBloqueada; }
    public int getAtendidosCohorte() { return atendidosCohorte; }
    public double getEsperaPromedioCohorte() { return atendidosCohorte == 0 ? 0 : sumaEsperaCohorte / atendidosCohorte; }
    public double getEsperaMaximaCohorte() { return esperaMaximaCohorte; }
    public int getColaMaxima() { return colaMaxima; }
    public String getNombre() { return nombre; }
    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }
    public int getOcupados() { return ocupados; }
    public Queue<Animal> getCola() { return cola; }
}
