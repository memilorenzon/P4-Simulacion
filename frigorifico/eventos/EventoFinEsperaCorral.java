package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.componentesPropios.LibreriaDeRutinasFrigorifico;
import frigorifico.estadoDelSistema.Animal;
import frigorifico.estadoDelSistema.Corral;
import frigorifico.estadoDelSistema.EstadoDelFrigorifico;
import frigorifico.estadoDelSistema.Faena;

public class EventoFinEsperaCorral extends Evento {

    private Animal animal;

    public EventoFinEsperaCorral(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modeloGenerico, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreriaGenerica) {
        EstadoDelFrigorifico modelo = (EstadoDelFrigorifico) modeloGenerico;
        LibreriaDeRutinasFrigorifico libreria = (LibreriaDeRutinasFrigorifico) libreriaGenerica;

        Corral corral = modelo.getCorral();
        Faena faena = modelo.getFaena();

        // 1. Liberar espacio en corral
        corral.liberar();
        if (corral.hayCola()) {
            Animal sig = corral.desencolar();
            corral.ocupar();
            sig.setLifecyclePhase("EN_CORRAL");
            eventos.agregar(new EventoFinEsperaCorral(libreria.tiempoEsperaCorral(), sig));
        }

        // 2. Pasar a faena
        if (faena.estaDisponible()) {
            faena.ocupar();
            animal.setLifecyclePhase("EN_FAENA");
            double tiempoFaena = libreria.tiempoFaena();
            eventos.agregar(new EventoFinFaena(tiempoFaena, animal));
        } else {
            animal.setLifecyclePhase("COLA_FAENA");
            faena.encolar(animal);
        }
    }
}
