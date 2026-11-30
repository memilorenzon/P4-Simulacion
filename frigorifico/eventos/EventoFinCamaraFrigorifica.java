package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.estadoDelSistema.Animal;

/** Fin del enfriamiento: se libera un lugar en la cámara, se desbloquea la cadena hacia atrás y se sortea el destino comercial. */
public class EventoFinCamaraFrigorifica extends Evento {

    private final Animal animal;

    public EventoFinCamaraFrigorifica(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modelo, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreria) {
        Flujo flujo = new Flujo(modelo, contadores, eventos, libreria, getTiempoDeOcurrencia());
        flujo.liberarLugarEnCamara();
        boolean exportacion = flujo.libreria().esDestinoExportacion();
        animal.setDestinoComercial(exportacion ? Animal.EXPORTACION : Animal.INTERNO);
        flujo.contadores().registrarDestino(animal);
        if (exportacion) {
            flujo.entrarADesposte(animal);
        } else {
            flujo.salirPorDespachoInterno(animal, Flujo.GRUPO_INTERNO);
        }
    }

    public Animal getAnimal() {
        return animal;
    }
}
