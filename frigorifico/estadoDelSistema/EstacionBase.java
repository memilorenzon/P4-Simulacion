package frigorifico.estadoDelSistema;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Representa una estación de trabajo o recurso del frigorífico.
 * Gestiona capacidad de servicio/almacenamiento, ocupación actual y cola de espera.
 */
public class EstacionBase {

    private String nombre;
    private int capacidad;
    private int ocupados;
    private Queue<Animal> cola;

    public EstacionBase(String nombre, int capacidad) {
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.ocupados = 0;
        this.cola = new LinkedList<>();
    }

    public void inicializar() {
        this.ocupados = 0;
        this.cola.clear();
    }

    public boolean estaDisponible() {
        return this.ocupados < this.capacidad;
    }

    public void ocupar() {
        if (estaDisponible()) {
            this.ocupados++;
        }
    }

    public void liberar() {
        if (this.ocupados > 0) {
            this.ocupados--;
        }
    }

    public void encolar(Animal animal) {
        this.cola.offer(animal);
    }

    public Animal desencolar() {
        return this.cola.poll();
    }

    public boolean hayCola() {
        return !this.cola.isEmpty();
    }

    public int getLongitudCola() {
        return this.cola.size();
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public int getOcupados() {
        return ocupados;
    }

    public Queue<Animal> getCola() {
        return cola;
    }
}
