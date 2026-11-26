package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.componentesPropios.LibreriaDeRutinasFrigorifico;
import frigorifico.estadoDelSistema.Animal;
import frigorifico.estadoDelSistema.DespachoInterno;
import frigorifico.estadoDelSistema.Desposte;
import frigorifico.estadoDelSistema.EstadoDelFrigorifico;

public class EventoFinDesposte extends Evento {

    private Animal animal;

    public EventoFinDesposte(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modeloGenerico, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreriaGenerica) {
        EstadoDelFrigorifico modelo = (EstadoDelFrigorifico) modeloGenerico;
        LibreriaDeRutinasFrigorifico libreria = (LibreriaDeRutinasFrigorifico) libreriaGenerica;

        Desposte desposte = modelo.getDesposte();
        DespachoInterno despacho = modelo.getDespachoInterno();

        // 1. Liberar puesto de desposte
        desposte.liberar();
        if (desposte.hayCola()) {
            Animal sig = desposte.desencolar();
            desposte.ocupar();
            sig.setLifecyclePhase("EN_DESPOSTE");
            eventos.agregar(new EventoFinDesposte(libreria.tiempoDesposte(), sig));
        }

        // 2. Tras el desposte minorista, pasa a despacho interno
        if (despacho.estaDisponible()) {
            despacho.ocupar();
            animal.setLifecyclePhase("EN_DESPACHO_INTERNO");
            eventos.agregar(new EventoFinDespacho(libreria.tiempoDespacho(), animal, "Mercado Interno Minorista"));
        } else {
            animal.setLifecyclePhase("COLA_DESPACHO_INTERNO");
            despacho.encolar(animal);
        }
    }
}
