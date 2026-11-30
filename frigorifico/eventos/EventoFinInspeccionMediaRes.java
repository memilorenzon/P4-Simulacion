package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.estadoDelSistema.Animal;

/** Fin de la inspección de media res: el animal entra a la cámara, espera en la antecámara o bloquea el puesto. */
public class EventoFinInspeccionMediaRes extends Evento {

    private final Animal animal;

    public EventoFinInspeccionMediaRes(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modelo, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreria) {
        Flujo flujo = new Flujo(modelo, contadores, eventos, libreria, getTiempoDeOcurrencia());
        flujo.salirDeInspeccion(animal);
    }

    public Animal getAnimal() {
        return animal;
    }
}
