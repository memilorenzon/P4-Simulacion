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
import frigorifico.estadoDelSistema.Recepcion;

/**
 * Evento inicial y recurrente que representa el arribo de un camión jaula a planta.
 * Genera un lote de N animales, los procesa o encola en recepción y programa el próximo arribo.
 */
public class EventoArriboCamion extends Evento {

    private static int contadorAnimales = 0;

    public EventoArriboCamion(double saltoDeTiempo) {
        super(saltoDeTiempo);
    }

    @Override
    public void rutinaDeEvento(EstadoDelSistema modeloGenerico, ContadoresEstadisticos contadoresGenericos,
                               ListaDeEventos eventos, LibreriaDeRutinas libreriaGenerica) {
        EstadoDelFrigorifico modelo = (EstadoDelFrigorifico) modeloGenerico;
        ContadoresEstadisticosFrigorifico contadores = (ContadoresEstadisticosFrigorifico) contadoresGenericos;
        LibreriaDeRutinasFrigorifico libreria = (LibreriaDeRutinasFrigorifico) libreriaGenerica;

        double tiempoActual = this.getTiempoDeOcurrencia();

        // 1. Determinar tamaño de tropa y registrar arribo
        int cantidadBovinos = libreria.cantidadAnimalesPorCamion();
        contadores.registrarArriboCamion(cantidadBovinos);

        Recepcion recepcion = modelo.getRecepcion();

        // 2. Crear y procesar cada animal del camión
        for (int i = 0; i < cantidadBovinos; i++) {
            contadorAnimales++;
            String idAnimal = "BOV-" + contadorAnimales;
            String categoria = libreria.determinarCategoriaAnimal();
            String destino = libreria.determinarDestinoComercial();

            Animal animal = new Animal(idAnimal, tiempoActual, categoria, destino);
            modelo.agregarEntidad(animal);

            if (recepcion.estaDisponible()) {
                recepcion.ocupar();
                animal.setLifecyclePhase("EN_RECEPCION");
                double tiempoServicio = libreria.tiempoRecepcion();
                eventos.agregar(new EventoFinRecepcion(tiempoServicio, animal));
            } else {
                animal.setLifecyclePhase("COLA_RECEPCION");
                recepcion.encolar(animal);
            }
        }

        // 3. Programar el próximo arribo de camión jaula
        double tiempoProximoArribo = libreria.tiempoEntreArribosCamiones();
        eventos.agregar(new EventoArriboCamion(tiempoProximoArribo));
    }
}
