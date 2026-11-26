package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.componentesPropios.ContadoresEstadisticosFrigorifico;
import frigorifico.componentesPropios.LibreriaDeRutinasFrigorifico;
import frigorifico.estadoDelSistema.Animal;
import frigorifico.estadoDelSistema.EstadoDelFrigorifico;
import frigorifico.estadoDelSistema.Faena;
import frigorifico.estadoDelSistema.PuestoInspeccionMediaRes;

public class EventoFinFaena extends Evento {

    private Animal animal;

    public EventoFinFaena(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modeloGenerico, ContadoresEstadisticos contadoresGenericos,
                               ListaDeEventos eventos, LibreriaDeRutinas libreriaGenerica) {
        EstadoDelFrigorifico modelo = (EstadoDelFrigorifico) modeloGenerico;
        ContadoresEstadisticosFrigorifico contadores = (ContadoresEstadisticosFrigorifico) contadoresGenericos;
        LibreriaDeRutinasFrigorifico libreria = (LibreriaDeRutinasFrigorifico) libreriaGenerica;

        Faena faena = modelo.getFaena();
        PuestoInspeccionMediaRes inspeccion = modelo.getInspeccionMediaRes();

        // 1. Contabilizar animal faenado
        contadores.registrarFaena();

        // 2. Liberar puesto de faena
        faena.liberar();
        if (faena.hayCola()) {
            Animal sig = faena.desencolar();
            faena.ocupar();
            sig.setLifecyclePhase("EN_FAENA");
            eventos.agregar(new EventoFinFaena(libreria.tiempoFaena(), sig));
        }

        // 3. Pasar a inspección veterinaria de media res
        if (inspeccion.estaDisponible()) {
            inspeccion.ocupar();
            animal.setLifecyclePhase("EN_INSPECCION_MEDIA_RES");
            double tiempoInspeccion = libreria.tiempoInspeccionMediaRes();
            eventos.agregar(new EventoFinInspeccionMediaRes(tiempoInspeccion, animal));
        } else {
            animal.setLifecyclePhase("COLA_INSPECCION_MEDIA_RES");
            inspeccion.encolar(animal);
        }
    }
}
