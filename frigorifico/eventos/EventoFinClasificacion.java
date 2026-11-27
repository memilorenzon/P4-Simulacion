package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.estadoDelSistema.Animal;

/** Fin del pesaje y la clasificación: el animal va a la máquina de faena de su categoría. */
public class EventoFinClasificacion extends Evento {

    private final Animal animal;

    public EventoFinClasificacion(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modelo, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreria) {
        Flujo flujo = new Flujo(modelo, contadores, eventos, libreria, getTiempoDeOcurrencia());
        flujo.liberarClasificacion();
        flujo.entrarAFaena(animal);
    }

    public Animal getAnimal() {
        return animal;
    }
}
