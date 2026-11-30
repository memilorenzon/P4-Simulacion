package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.estadoDelSistema.Animal;

/** Fin de la faena: el animal pasa a MEDIARES y va a inspección, o la máquina queda bloqueada si la cola de inspección está llena. */
public class EventoFinFaena extends Evento {

    private final Animal animal;

    public EventoFinFaena(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modelo, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreria) {
        Flujo flujo = new Flujo(modelo, contadores, eventos, libreria, getTiempoDeOcurrencia());
        animal.setEstadoAnimal(Animal.MEDIARES);
        flujo.salirDeFaena(animal);
    }

    public Animal getAnimal() {
        return animal;
    }
}
