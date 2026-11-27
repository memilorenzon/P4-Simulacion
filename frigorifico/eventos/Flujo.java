package frigorifico.eventos;

import des.ContadoresEstadisticos;
import des.EstadoDelSistema;
import des.Evento;
import des.LibreriaDeRutinas;
import des.ListaDeEventos;
import frigorifico.componentesPropios.ContadoresEstadisticosFrigorifico;
import frigorifico.componentesPropios.LibreriaDeRutinasFrigorifico;
import frigorifico.estadoDelSistema.Animal;
import frigorifico.estadoDelSistema.Antecamara;
import frigorifico.estadoDelSistema.CamaraFrigorifica;
import frigorifico.estadoDelSistema.EstacionBase;
import frigorifico.estadoDelSistema.EstadoDelFrigorifico;
import frigorifico.estadoDelSistema.PuestoInspeccionMediaRes;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Funciones comunes de las rutinas de evento: mover un animal a la estación
 * siguiente, tomar al siguiente de la cola, el bloqueo hacia atrás por cámara
 * llena y la salida del sistema. Cada evento crea un Flujo con su instante.
 */
public class Flujo {

    public static final int GRUPO_INTERNO = 0;
    public static final int GRUPO_EXPORTACION = 1;
    public static final int GRUPO_RECHAZADO = 2;

    private final EstadoDelFrigorifico modelo;
    private final ContadoresEstadisticosFrigorifico contadores;
    private final ListaDeEventos eventos;
    private final LibreriaDeRutinasFrigorifico libreria;
    private final double ahora;

    public Flujo(EstadoDelSistema modelo, ContadoresEstadisticos contadores, ListaDeEventos eventos,
                 LibreriaDeRutinas libreria, double ahora) {
        this.modelo = (EstadoDelFrigorifico) modelo;
        this.contadores = (ContadoresEstadisticosFrigorifico) contadores;
        this.eventos = eventos;
        this.libreria = (LibreriaDeRutinasFrigorifico) libreria;
        this.ahora = ahora;
    }

    public EstadoDelFrigorifico modelo() { return modelo; }
    public ContadoresEstadisticosFrigorifico contadores() { return contadores; }
    public LibreriaDeRutinasFrigorifico libreria() { return libreria; }
    public ListaDeEventos eventos() { return eventos; }
    public double ahora() { return ahora; }

    // ------------------------------------------------------------------
    // Estaciones con servicio simple (cola FIFO sin límite)
    // ------------------------------------------------------------------

    /** Si hay lugar, empieza el servicio; si no, el animal hace cola. */
    private void entrar(EstacionBase estacion, Animal animal, String fase, Supplier<Double> tiempo,
                        BiFunction<Double, Animal, Evento> fin) {
        if (estacion.estaDisponible()) {
            estacion.ocupar(ahora);
            estacion.registrarAtencionDirecta(animal, ahora);
            animal.setLifecyclePhase("EN_" + fase);
            eventos.agregar(fin.apply(tiempo.get(), animal));
        } else {
            animal.setLifecyclePhase("COLA_" + fase);
            estacion.encolar(animal, ahora);
        }
    }

    /** Libera un lugar y, si hay cola, empieza el servicio del siguiente. */
    private void liberarYSiguiente(EstacionBase estacion, String fase, Supplier<Double> tiempo,
                                   BiFunction<Double, Animal, Evento> fin) {
        estacion.liberar(ahora);
        siguiente(estacion, fase, tiempo, fin);
    }

    private void siguiente(EstacionBase estacion, String fase, Supplier<Double> tiempo,
                           BiFunction<Double, Animal, Evento> fin) {
        while (estacion.estaDisponible() && estacion.hayCola()) {
            Animal siguiente = estacion.desencolar(ahora);
            estacion.ocupar(ahora);
            siguiente.setLifecyclePhase("EN_" + fase);
            eventos.agregar(fin.apply(tiempo.get(), siguiente));
        }
    }

    // Clasificación
    public void entrarAClasificacion(Animal a) {
        entrar(modelo.getClasificacion(), a, "CLASIFICACION", libreria::tiempoClasificacion, EventoFinClasificacion::new);
    }

    public void liberarClasificacion() {
        liberarYSiguiente(modelo.getClasificacion(), "CLASIFICACION", libreria::tiempoClasificacion, EventoFinClasificacion::new);
    }

    // Faena: cada animal va solo a la máquina de su categoría
    public void entrarAFaena(Animal a) {
        EstacionBase maquina = modelo.getFaena().getMaquina(a.getCategoria());
        entrar(maquina, a, "FAENA", () -> libreria.tiempoFaena(a.getCategoria()), EventoFinFaena::new);
    }

    private void siguienteEnFaena(EstacionBase maquina) {
        String categoria = maquina.getNombre().substring(maquina.getNombre().lastIndexOf(' ') + 1);
        siguiente(maquina, "FAENA", () -> libreria.tiempoFaena(categoria), EventoFinFaena::new);
    }

    // Desposte, envasado e inspección de exportación
    public void entrarADesposte(Animal a) {
        entrar(modelo.getDesposte(), a, "DESPOSTE", libreria::tiempoDesposte, EventoFinDesposte::new);
    }

    public void liberarDesposte() {
        liberarYSiguiente(modelo.getDesposte(), "DESPOSTE", libreria::tiempoDesposte, EventoFinDesposte::new);
    }

    public void entrarAEnvasado(Animal a) {
        entrar(modelo.getEnvasado(), a, "ENVASADO", libreria::tiempoEnvasado, EventoFinEnvasado::new);
    }

    public void liberarEnvasado() {
        liberarYSiguiente(modelo.getEnvasado(), "ENVASADO", libreria::tiempoEnvasado, EventoFinEnvasado::new);
    }

    public void entrarAInspeccionExportacion(Animal a) {
        entrar(modelo.getInspeccionExportacion(), a, "INSPECCION_EXPORTACION", libreria::tiempoInspeccionExportacion,
                EventoFinInspeccionExportacion::new);
    }

    public void liberarInspeccionExportacion() {
        liberarYSiguiente(modelo.getInspeccionExportacion(), "INSPECCION_EXPORTACION",
                libreria::tiempoInspeccionExportacion, EventoFinInspeccionExportacion::new);
    }

    // ------------------------------------------------------------------
    // Faena → inspección → cámara, con bloqueo hacia atrás
    // ------------------------------------------------------------------

    /** Al terminar la faena: pasa a inspección o la máquina queda bloqueada. */
    public void salirDeFaena(Animal a) {
        EstacionBase maquina = modelo.getFaena().getMaquina(a.getCategoria());
        if (modelo.getInspeccionMediaRes().puedeRecibir()) {
            maquina.liberar(ahora);
            entrarAInspeccion(a);
            siguienteEnFaena(maquina);
        } else {
            a.setLifecyclePhase("BLOQUEADO_EN_FAENA");
            maquina.bloquear(a, ahora);
        }
    }

    /** Tiempo de inspección del animal (dos medias reses) más la reinspección si toca. */
    private double tiempoInspeccion(Animal a) {
        double tiempo = libreria.tiempoInspeccionAnimal();
        if (libreria.requiereReinspeccion()) {
            a.setReinspeccionado(true);
            contadores.registrarReinspeccion(a);
            tiempo += libreria.tiempoInspeccionAnimal();
        }
        return tiempo;
    }

    private void entrarAInspeccion(Animal a) {
        entrar(modelo.getInspeccionMediaRes(), a, "INSPECCION_MEDIA_RES", () -> tiempoInspeccion(a),
                EventoFinInspeccionMediaRes::new);
    }

    /** Al terminar la inspección: cámara, antecámara o el puesto queda bloqueado. */
    public void salirDeInspeccion(Animal a) {
        PuestoInspeccionMediaRes inspeccion = modelo.getInspeccionMediaRes();
        if (modelo.getCamaraFrigorifica().hayLugar()) {
            inspeccion.liberar(ahora);
            entrarACamara(a);
            despuesDeLiberarInspeccion();
        } else if (modelo.getAntecamara().hayLugar()) {
            inspeccion.liberar(ahora);
            a.setLifecyclePhase("EN_ANTECAMARA");
            modelo.getAntecamara().ingresar(a, ahora);
            despuesDeLiberarInspeccion();
        } else {
            a.setLifecyclePhase("BLOQUEADO_EN_INSPECCION");
            inspeccion.bloquear(a, ahora);
        }
    }

    /** Se liberó un puesto de inspección: entra el siguiente de la cola y se desbloquea la faena. */
    private void despuesDeLiberarInspeccion() {
        PuestoInspeccionMediaRes inspeccion = modelo.getInspeccionMediaRes();
        while (inspeccion.estaDisponible() && inspeccion.hayCola()) {
            Animal siguiente = inspeccion.desencolar(ahora);
            inspeccion.ocupar(ahora);
            siguiente.setLifecyclePhase("EN_INSPECCION_MEDIA_RES");
            eventos.agregar(new EventoFinInspeccionMediaRes(tiempoInspeccion(siguiente), siguiente));
        }
        avanzarFaenasBloqueadas();
    }

    /** Pasa a inspección a los animales bloqueados en faena, primero el que se bloqueó antes. */
    private void avanzarFaenasBloqueadas() {
        while (modelo.getInspeccionMediaRes().puedeRecibir()) {
            EstacionBase primera = null;
            for (EstacionBase maquina : modelo.getFaena().getMaquinas()) {
                if (maquina.hayBloqueados() && (primera == null
                        || maquina.getInicioPrimerBloqueo() < primera.getInicioPrimerBloqueo())) {
                    primera = maquina;
                }
            }
            if (primera == null) {
                return;
            }
            Animal animal = primera.desbloquear(ahora);
            primera.liberar(ahora);
            entrarAInspeccion(animal);
            siguienteEnFaena(primera);
        }
    }

    public void entrarACamara(Animal a) {
        CamaraFrigorifica camara = modelo.getCamaraFrigorifica();
        camara.ocupar(ahora);
        double enfriamiento = libreria.tiempoEnfriamiento();
        a.setTiempoEnfriamiento(enfriamiento);
        a.setTiempoUltimoCambio(ahora);
        a.setLifecyclePhase("EN_CAMARA");
        eventos.agregar(new EventoFinCamaraFrigorifica(enfriamiento, a));
    }

    /**
     * Se liberó un lugar en la cámara: entra el primero de la antecámara y la
     * cadena se desbloquea hacia atrás (antecámara → inspección → faena).
     */
    public void liberarLugarEnCamara() {
        CamaraFrigorifica camara = modelo.getCamaraFrigorifica();
        Antecamara antecamara = modelo.getAntecamara();
        PuestoInspeccionMediaRes inspeccion = modelo.getInspeccionMediaRes();
        camara.liberar(ahora);
        while (camara.hayLugar() && antecamara.hayCola()) {
            entrarACamara(antecamara.retirar(ahora));
        }
        while (inspeccion.hayBloqueados() && (camara.hayLugar() || antecamara.hayLugar())) {
            Animal animal = inspeccion.desbloquear(ahora);
            inspeccion.liberar(ahora);
            if (camara.hayLugar()) {
                entrarACamara(animal);
            } else {
                animal.setLifecyclePhase("EN_ANTECAMARA");
                antecamara.ingresar(animal, ahora);
            }
            despuesDeLiberarInspeccion();
        }
    }

    // ------------------------------------------------------------------
    // Salidas del sistema: despacho interno o de exportación, sin tiempo
    // ------------------------------------------------------------------

    public void salirPorDespachoInterno(Animal a, int grupo) {
        modelo.getAlmacenamientoFinal().registrarPaso(a);
        modelo.getDespachoInterno().registrarPaso(a);
        a.setLifecyclePhase("DESPACHADO_INTERNO");
        contadores.registrarSalida(a, ahora, grupo);
        modelo.removerEntidad(a);
    }

    public void salirPorDespachoExportacion(Animal a) {
        modelo.getContenedor().registrarPaso(a);
        modelo.getDespachoExportacion().registrarPaso(a);
        a.setLifecyclePhase("DESPACHADO_EXPORTACION");
        contadores.registrarSalida(a, ahora, GRUPO_EXPORTACION);
        modelo.removerEntidad(a);
    }
}
