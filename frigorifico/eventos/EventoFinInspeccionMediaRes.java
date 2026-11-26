package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.componentesPropios.LibreriaDeRutinasFrigorifico;
import frigorifico.estadoDelSistema.Animal;
import frigorifico.estadoDelSistema.CamaraFrigorifica;
import frigorifico.estadoDelSistema.EstadoDelFrigorifico;
import frigorifico.estadoDelSistema.PuestoInspeccionMediaRes;

public class EventoFinInspeccionMediaRes extends Evento {

    private Animal animal;

    public EventoFinInspeccionMediaRes(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modeloGenerico, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreriaGenerica) {
        EstadoDelFrigorifico modelo = (EstadoDelFrigorifico) modeloGenerico;
        LibreriaDeRutinasFrigorifico libreria = (LibreriaDeRutinasFrigorifico) libreriaGenerica;

        PuestoInspeccionMediaRes inspeccion = modelo.getInspeccionMediaRes();
        CamaraFrigorifica camara = modelo.getCamaraFrigorifica();

        // 1. Liberar puesto de inspección
        inspeccion.liberar();
        if (inspeccion.hayCola()) {
            Animal sig = inspeccion.desencolar();
            inspeccion.ocupar();
            sig.setLifecyclePhase("EN_INSPECCION_MEDIA_RES");
            eventos.agregar(new EventoFinInspeccionMediaRes(libreria.tiempoInspeccionMediaRes(), sig));
        }

        // 2. Ingresar a cámara frigorífica para enfriamiento
        if (camara.estaDisponible()) {
            camara.ocupar();
            animal.setLifecyclePhase("EN_CAMARA_FRIGORIFICA");
            double tiempoEnfriamiento = libreria.tiempoCamaraFrigorifica();
            eventos.agregar(new EventoFinCamaraFrigorifica(tiempoEnfriamiento, animal));
        } else {
            animal.setLifecyclePhase("COLA_CAMARA_FRIGORIFICA");
            camara.encolar(animal);
        }
    }
}
