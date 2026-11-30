package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.estadoDelSistema.Animal;

/** Fin del desposte: el animal pasa a CORTES y va a envasado. */
public class EventoFinDesposte extends Evento {

    private final Animal animal;

    public EventoFinDesposte(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modelo, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreria) {
        Flujo flujo = new Flujo(modelo, contadores, eventos, libreria, getTiempoDeOcurrencia());
        animal.setEstadoAnimal(Animal.CORTES);
        flujo.liberarDesposte();
        flujo.entrarAEnvasado(animal);
    }

    public Animal getAnimal() {
        return animal;
    }
}
