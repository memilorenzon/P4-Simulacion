package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.componentesPropios.LibreriaDeRutinasFrigorifico;
import frigorifico.estadoDelSistema.Animal;
import frigorifico.estadoDelSistema.Envasado;
import frigorifico.estadoDelSistema.EstadoDelFrigorifico;
import frigorifico.estadoDelSistema.PuestoInspeccionExportacion;

public class EventoFinEnvasado extends Evento {

    private Animal animal;

    public EventoFinEnvasado(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modeloGenerico, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreriaGenerica) {
        EstadoDelFrigorifico modelo = (EstadoDelFrigorifico) modeloGenerico;
        LibreriaDeRutinasFrigorifico libreria = (LibreriaDeRutinasFrigorifico) libreriaGenerica;

        Envasado envasado = modelo.getEnvasado();
        PuestoInspeccionExportacion inspeccionExport = modelo.getInspeccionExportacion();

        // 1. Liberar línea de envasado
        envasado.liberar();
        if (envasado.hayCola()) {
            Animal sig = envasado.desencolar();
            envasado.ocupar();
            sig.setLifecyclePhase("EN_ENVASADO");
            eventos.agregar(new EventoFinEnvasado(libreria.tiempoEnvasado(), sig));
        }

        // 2. Pasar a inspección de control de requisitos de exportación
        if (inspeccionExport.estaDisponible()) {
            inspeccionExport.ocupar();
            animal.setLifecyclePhase("EN_INSPECCION_EXPORTACION");
            double tiempoInspeccion = libreria.tiempoInspeccionExportacion();
            eventos.agregar(new EventoFinInspeccionExportacion(tiempoInspeccion, animal));
        } else {
            animal.setLifecyclePhase("COLA_INSPECCION_EXPORTACION");
            inspeccionExport.encolar(animal);
        }
    }
}
