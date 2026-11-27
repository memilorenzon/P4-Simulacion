package frigorifico.estadoDelSistema;

import des.EstadoDelSistema;
import frigorifico.componentesPropios.ParametrosFrigorifico;

import java.util.ArrayList;
import java.util.List;

/**
 * Estado del frigorífico: las estaciones del recorrido del animal, desde la
 * clasificación hasta el despacho. Las capacidades salen de ParametrosFrigorifico.
 */
public class EstadoDelFrigorifico extends EstadoDelSistema {

    /** Referencia a la corrida actual, para que el reporte lea las estaciones. */
    private static EstadoDelFrigorifico actual;

    private final PuestoClasificacion clasificacion;
    private final Faena faena;
    private final PuestoInspeccionMediaRes inspeccionMediaRes;
    private final Antecamara antecamara;
    private final CamaraFrigorifica camaraFrigorifica;
    private final Desposte desposte;
    private final Envasado envasado;
    private final PuestoInspeccionExportacion inspeccionExportacion;
    private final AlmacenamientoFinal almacenamientoFinal;
    private final Contenedor contenedor;
    private final DespachoInterno despachoInterno;
    private final DespachoExportacion despachoExportacion;

    public EstadoDelFrigorifico() {
        super();
        clasificacion = new PuestoClasificacion(ParametrosFrigorifico.PUESTOS_CLASIFICACION);
        faena = new Faena();
        inspeccionMediaRes = new PuestoInspeccionMediaRes(ParametrosFrigorifico.PUESTOS_INSPECCION_MEDIA_RES,
                ParametrosFrigorifico.LIMITE_COLA_INSPECCION);
        antecamara = new Antecamara(ParametrosFrigorifico.CAPACIDAD_ANTECAMARA);
        camaraFrigorifica = new CamaraFrigorifica(ParametrosFrigorifico.CAPACIDAD_CAMARA);
        desposte = new Desposte(ParametrosFrigorifico.PUESTOS_DESPOSTE);
        envasado = new Envasado(ParametrosFrigorifico.PUESTOS_ENVASADO);
        inspeccionExportacion = new PuestoInspeccionExportacion(ParametrosFrigorifico.PUESTOS_INSPECCION_EXPORTACION);
        almacenamientoFinal = new AlmacenamientoFinal();
        contenedor = new Contenedor();
        despachoInterno = new DespachoInterno();
        despachoExportacion = new DespachoExportacion();
        // La cámara frena la línea a través de la inspección: cuando la inspección está
        // bloqueada, las esperas en faena e inspección cuentan como espera por cámara.
        inspeccionMediaRes.setReferenciaCamara(inspeccionMediaRes);
        for (EstacionBase maquina : faena.getMaquinas()) {
            maquina.setReferenciaCamara(inspeccionMediaRes);
        }
        actual = this;
    }

    @Override
    public void inicializar() {
        clasificacion.inicializar();
        faena.inicializar();
        inspeccionMediaRes.inicializar();
        antecamara.inicializar();
        camaraFrigorifica.inicializar();
        desposte.inicializar();
        envasado.inicializar();
        inspeccionExportacion.inicializar();
        almacenamientoFinal.inicializar();
        contenedor.inicializar();
        despachoInterno.inicializar();
        despachoExportacion.inicializar();
        getEntidades().clear();
    }

    /** Estaciones con servicio, en el orden del recorrido (para el reporte). */
    public List<EstacionBase> getEstacionesConServicio() {
        List<EstacionBase> lista = new ArrayList<>();
        lista.add(clasificacion);
        lista.addAll(faena.getMaquinas());
        lista.add(inspeccionMediaRes);
        lista.add(desposte);
        lista.add(envasado);
        lista.add(inspeccionExportacion);
        return lista;
    }

    /** Cierra las estadísticas de todas las estaciones al final de la corrida. */
    public void cerrarEstadisticas(double ahora) {
        for (EstacionBase estacion : getEstacionesConServicio()) {
            estacion.cerrar(ahora);
        }
        antecamara.cerrar(ahora);
        camaraFrigorifica.cerrar(ahora);
    }

    public static EstadoDelFrigorifico getActual() { return actual; }

    public PuestoClasificacion getClasificacion() { return clasificacion; }
    public Faena getFaena() { return faena; }
    public PuestoInspeccionMediaRes getInspeccionMediaRes() { return inspeccionMediaRes; }
    public Antecamara getAntecamara() { return antecamara; }
    public CamaraFrigorifica getCamaraFrigorifica() { return camaraFrigorifica; }
    public Desposte getDesposte() { return desposte; }
    public Envasado getEnvasado() { return envasado; }
    public PuestoInspeccionExportacion getInspeccionExportacion() { return inspeccionExportacion; }
    public AlmacenamientoFinal getAlmacenamientoFinal() { return almacenamientoFinal; }
    public Contenedor getContenedor() { return contenedor; }
    public DespachoInterno getDespachoInterno() { return despachoInterno; }
    public DespachoExportacion getDespachoExportacion() { return despachoExportacion; }
}
