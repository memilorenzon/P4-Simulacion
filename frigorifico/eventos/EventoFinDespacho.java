package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.componentesPropios.ContadoresEstadisticosFrigorifico;
import frigorifico.componentesPropios.LibreriaDeRutinasFrigorifico;
import frigorifico.estadoDelSistema.Animal;
import frigorifico.estadoDelSistema.DespachoExportacion;
import frigorifico.estadoDelSistema.DespachoInterno;
import frigorifico.estadoDelSistema.EstadoDelFrigorifico;

public class EventoFinDespacho extends Evento {

    private Animal animal;
    private String canalDespachado;

    public EventoFinDespacho(double saltoDeTiempo, Animal animal, String canalDespachado) {
        super(saltoDeTiempo);
        this.animal = animal;
        this.canalDespachado = canalDespachado;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modeloGenerico, ContadoresEstadisticos contadoresGenericos,
                               ListaDeEventos eventos, LibreriaDeRutinas libreriaGenerica) {
        EstadoDelFrigorifico modelo = (EstadoDelFrigorifico) modeloGenerico;
        ContadoresEstadisticosFrigorifico contadores = (ContadoresEstadisticosFrigorifico) contadoresGenericos;
        LibreriaDeRutinasFrigorifico libreria = (LibreriaDeRutinasFrigorifico) libreriaGenerica;

        double tiempoFin = this.getTiempoDeOcurrencia();
        double tiempoTotalCiclo = tiempoFin - animal.getTiempoArribo();

        // 1. Registrar estadísticas del animal despachado
        contadores.registrarDespacho(canalDespachado, tiempoTotalCiclo);

        // 2. Liberar el recurso correspondiente y atender el siguiente
        if ("Exportación".equalsIgnoreCase(canalDespachado)) {
            DespachoExportacion despachoExp = modelo.getDespachoExportacion();
            despachoExp.liberar();
            if (despachoExp.hayCola()) {
                Animal sig = despachoExp.desencolar();
                despachoExp.ocupar();
                sig.setLifecyclePhase("EN_DESPACHO_EXPORTACION");
                eventos.agregar(new EventoFinDespacho(libreria.tiempoDespacho(), sig, "Exportación"));
            }
        } else {
            DespachoInterno despachoInt = modelo.getDespachoInterno();
            despachoInt.liberar();
            if (despachoInt.hayCola()) {
                Animal sig = despachoInt.desencolar();
                despachoInt.ocupar();
                sig.setLifecyclePhase("EN_DESPACHO_INTERNO");
                eventos.agregar(new EventoFinDespacho(libreria.tiempoDespacho(), sig, sig.getDestinoComercial()));
            }
        }

        // 3. Salida definitiva del animal del sistema
        animal.setLifecyclePhase("DESPACHADO");
        modelo.removerEntidad(animal);
    }
}
