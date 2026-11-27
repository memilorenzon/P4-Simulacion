package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.estadoDelSistema.Animal;

/**
 * Evento inicial y recurrente: llega un camión con N animales ya descansados.
 * Cada animal se crea en el mismo instante y entra a clasificación en orden FIFO.
 */
public class EventoArriboCamion extends Evento {

    private static int ultimoIdentificador = 0;

    public EventoArriboCamion(double saltoDeTiempo) {
        super(saltoDeTiempo);
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modelo, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreria) {
        Flujo flujo = new Flujo(modelo, contadores, eventos, libreria, getTiempoDeOcurrencia());
        double ahora = getTiempoDeOcurrencia();
        flujo.contadores().registrarArriboCamion(ahora);

        int cantidad = flujo.libreria().cantidadAnimalesPorCamion();
        for (int i = 0; i < cantidad; i++) {
            Animal animal = new Animal(++ultimoIdentificador, ahora, flujo.libreria().determinarCategoriaAnimal());
            modelo.agregarEntidad(animal);
            flujo.contadores().registrarIngreso(animal);
            flujo.entrarAClasificacion(animal);
        }

        eventos.agregar(new EventoArriboCamion(flujo.libreria().tiempoEntreArribosCamiones()));
    }
}
