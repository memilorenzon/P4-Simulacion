package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.estadoDelSistema.Animal;

/** Fin del envasado: el animal va a la inspección de exportación. */
public class EventoFinEnvasado extends Evento {

    private final Animal animal;

    public EventoFinEnvasado(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modelo, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreria) {
        Flujo flujo = new Flujo(modelo, contadores, eventos, libreria, getTiempoDeOcurrencia());
        flujo.liberarEnvasado();
        flujo.entrarAInspeccionExportacion(animal);
    }

    public Animal getAnimal() {
        return animal;
    }
}
