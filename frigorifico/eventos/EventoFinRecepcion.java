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
import frigorifico.estadoDelSistema.Recepcion;

public class EventoFinRecepcion extends Evento {

    private Animal animal;

    public EventoFinRecepcion(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modeloGenerico, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreriaGenerica) {
        EstadoDelFrigorifico modelo = (EstadoDelFrigorifico) modeloGenerico;
        LibreriaDeRutinasFrigorifico libreria = (LibreriaDeRutinasFrigorifico) libreriaGenerica;

        Recepcion recepcion = modelo.getRecepcion();
        Corral corral = modelo.getCorral();

        // 1. Liberar el puesto de recepción y atender el siguiente si hay cola
        recepcion.liberar();
        if (recepcion.hayCola()) {
            Animal sig = recepcion.desencolar();
            recepcion.ocupar();
            sig.setLifecyclePhase("EN_RECEPCION");
            eventos.agregar(new EventoFinRecepcion(libreria.tiempoRecepcion(), sig));
        }

        // 2. Pasar el animal actual a los corrales de espera previa a faena
        if (corral.estaDisponible()) {
            corral.ocupar();
            animal.setLifecyclePhase("EN_CORRAL");
            double tiempoEspera = libreria.tiempoEsperaCorral();
            eventos.agregar(new EventoFinEsperaCorral(tiempoEspera, animal));
        } else {
            animal.setLifecyclePhase("COLA_CORRAL");
            corral.encolar(animal);
        }
    }
}
