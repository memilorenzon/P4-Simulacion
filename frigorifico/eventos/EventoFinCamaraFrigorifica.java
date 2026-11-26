package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.componentesPropios.LibreriaDeRutinasFrigorifico;
import frigorifico.estadoDelSistema.AlmacenamientoFinal;
import frigorifico.estadoDelSistema.Animal;
import frigorifico.estadoDelSistema.CamaraFrigorifica;
import frigorifico.estadoDelSistema.DespachoInterno;
import frigorifico.estadoDelSistema.Desposte;
import frigorifico.estadoDelSistema.Envasado;
import frigorifico.estadoDelSistema.EstadoDelFrigorifico;

public class EventoFinCamaraFrigorifica extends Evento {

    private Animal animal;

    public EventoFinCamaraFrigorifica(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modeloGenerico, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreriaGenerica) {
        EstadoDelFrigorifico modelo = (EstadoDelFrigorifico) modeloGenerico;
        LibreriaDeRutinasFrigorifico libreria = (LibreriaDeRutinasFrigorifico) libreriaGenerica;

        CamaraFrigorifica camara = modelo.getCamaraFrigorifica();

        // 1. Liberar espacio en cámara
        camara.liberar();
        if (camara.hayCola()) {
            Animal sig = camara.desencolar();
            camara.ocupar();
            sig.setLifecyclePhase("EN_CAMARA_FRIGORIFICA");
            eventos.agregar(new EventoFinCamaraFrigorifica(libreria.tiempoCamaraFrigorifica(), sig));
        }

        // 2. Bifurcación por canal comercial
        String destino = animal.getDestinoComercial();

        if ("Mercado Interno Mayorista".equalsIgnoreCase(destino)) {
            // Pasa directo a almacenamiento / bahía de despacho interno (media res entera)
            DespachoInterno despacho = modelo.getDespachoInterno();
            if (despacho.estaDisponible()) {
                despacho.ocupar();
                animal.setLifecyclePhase("EN_DESPACHO_INTERNO");
                eventos.agregar(new EventoFinDespacho(libreria.tiempoDespacho(), animal, "Mercado Interno Mayorista"));
            } else {
                animal.setLifecyclePhase("COLA_DESPACHO_INTERNO");
                despacho.encolar(animal);
            }
        } else if ("Mercado Interno Minorista".equalsIgnoreCase(destino)) {
            // Pasa a sala de desposte
            Desposte desposte = modelo.getDesposte();
            if (desposte.estaDisponible()) {
                desposte.ocupar();
                animal.setLifecyclePhase("EN_DESPOSTE");
                eventos.agregar(new EventoFinDesposte(libreria.tiempoDesposte(), animal));
            } else {
                animal.setLifecyclePhase("COLA_DESPOSTE");
                desposte.encolar(animal);
            }
        } else {
            // Exportación: Pasa a envasado y acondicionamiento
            Envasado envasado = modelo.getEnvasado();
            if (envasado.estaDisponible()) {
                envasado.ocupar();
                animal.setLifecyclePhase("EN_ENVASADO");
                eventos.agregar(new EventoFinEnvasado(libreria.tiempoEnvasado(), animal));
            } else {
                animal.setLifecyclePhase("COLA_ENVASADO");
                envasado.encolar(animal);
            }
        }
    }
}
