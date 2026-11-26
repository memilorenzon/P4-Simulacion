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
import frigorifico.estadoDelSistema.PuestoInspeccionExportacion;

public class EventoFinInspeccionExportacion extends Evento {

    private Animal animal;

    public EventoFinInspeccionExportacion(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modeloGenerico, ContadoresEstadisticos contadoresGenericos,
                               ListaDeEventos eventos, LibreriaDeRutinas libreriaGenerica) {
        EstadoDelFrigorifico modelo = (EstadoDelFrigorifico) modeloGenerico;
        ContadoresEstadisticosFrigorifico contadores = (ContadoresEstadisticosFrigorifico) contadoresGenericos;
        LibreriaDeRutinasFrigorifico libreria = (LibreriaDeRutinasFrigorifico) libreriaGenerica;

        PuestoInspeccionExportacion inspeccionExport = modelo.getInspeccionExportacion();

        // 1. Liberar puesto de inspección
        inspeccionExport.liberar();
        if (inspeccionExport.hayCola()) {
            Animal sig = inspeccionExport.desencolar();
            inspeccionExport.ocupar();
            sig.setLifecyclePhase("EN_INSPECCION_EXPORTACION");
            eventos.agregar(new EventoFinInspeccionExportacion(libreria.tiempoInspeccionExportacion(), sig));
        }

        // 2. Control de requisitos de exportación
        boolean aprobado = libreria.esAprobadoParaExportacion();
        animal.setAprobadoExportacion(aprobado);

        if (aprobado) {
            // Cumple requisitos -> Pasa a bahía de despacho de exportación
            DespachoExportacion despachoExp = modelo.getDespachoExportacion();
            if (despachoExp.estaDisponible()) {
                despachoExp.ocupar();
                animal.setLifecyclePhase("EN_DESPACHO_EXPORTACION");
                eventos.agregar(new EventoFinDespacho(libreria.tiempoDespacho(), animal, "Exportación"));
            } else {
                animal.setLifecyclePhase("COLA_DESPACHO_EXPORTACION");
                despachoExp.encolar(animal);
            }
        } else {
            // No cumple requisitos -> Redirigido a mercado interno (no conformidad)
            contadores.registrarRedireccionExportacion();
            animal.setDestinoComercial("Mercado Interno Minorista (Redirigido)");

            DespachoInterno despachoInt = modelo.getDespachoInterno();
            if (despachoInt.estaDisponible()) {
                despachoInt.ocupar();
                animal.setLifecyclePhase("EN_DESPACHO_INTERNO");
                eventos.agregar(new EventoFinDespacho(libreria.tiempoDespacho(), animal, "Mercado Interno Minorista"));
            } else {
                animal.setLifecyclePhase("COLA_DESPACHO_INTERNO");
                despachoInt.encolar(animal);
            }
        }
    }
}
