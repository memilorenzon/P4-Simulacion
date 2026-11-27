package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.estadoDelSistema.Animal;

/** Fin de la inspección de exportación: el aprobado sale por el contenedor y el despacho de exportación; el rechazado (10 %) pasa a mercado interno y sale por almacenamiento y el despacho interno. */
public class EventoFinInspeccionExportacion extends Evento {

    private final Animal animal;

    public EventoFinInspeccionExportacion(double saltoDeTiempo, Animal animal) {
        super(saltoDeTiempo);
        this.animal = animal;
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modelo, ContadoresEstadisticos contadores,
                               ListaDeEventos eventos, LibreriaDeRutinas libreria) {
        Flujo flujo = new Flujo(modelo, contadores, eventos, libreria, getTiempoDeOcurrencia());
        flujo.liberarInspeccionExportacion();
        boolean aprobado = flujo.libreria().esAprobadoParaExportacion();
        animal.setAprobadoExportacion(aprobado);
        if (aprobado) {
            flujo.salirPorDespachoExportacion(animal);
        } else {
            animal.setDestinoComercial(Animal.INTERNO);
            flujo.salirPorDespachoInterno(animal, Flujo.GRUPO_RECHAZADO);
        }
    }

    public Animal getAnimal() {
        return animal;
    }
}
