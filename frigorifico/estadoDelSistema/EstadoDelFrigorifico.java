package frigorifico.estadoDelSistema;

import des.EstadoDelSistema;

/**
 * Representa el estado global del sistema de simulación del Frigorífico Bovino.
 * Agrupa y coordina todos los recursos y estaciones del flujo de producción.
 */
public class EstadoDelFrigorifico extends EstadoDelSistema {

    private Recepcion recepcion;
    private Corral corral;
    private Faena faena;
    private PuestoInspeccionMediaRes inspeccionMediaRes;
    private CamaraFrigorifica camaraFrigorifica;
    private Desposte desposte;
    private Envasado envasado;
    private AlmacenamientoFinal almacenamientoFinal;
    private PuestoInspeccionExportacion inspeccionExportacion;
    private DespachoInterno despachoInterno;
    private DespachoExportacion despachoExportacion;

    public EstadoDelFrigorifico() {
        super();
        // Capacidades nominales por defecto (editables según parámetros)
        this.recepcion = new Recepcion(2);
        this.corral = new Corral(200);
        this.faena = new Faena(40);
        this.inspeccionMediaRes = new PuestoInspeccionMediaRes(2);
        this.camaraFrigorifica = new CamaraFrigorifica(500);
        this.desposte = new Desposte(5);
        this.envasado = new Envasado(5);
        this.almacenamientoFinal = new AlmacenamientoFinal(1000);
        this.inspeccionExportacion = new PuestoInspeccionExportacion(1);
        this.despachoInterno = new DespachoInterno(2);
        this.despachoExportacion = new DespachoExportacion(2);
    }

    @Override
    public void inicializar() {
        this.recepcion.inicializar();
        this.corral.inicializar();
        this.faena.inicializar();
        this.inspeccionMediaRes.inicializar();
        this.camaraFrigorifica.inicializar();
        this.desposte.inicializar();
        this.envasado.inicializar();
        this.almacenamientoFinal.inicializar();
        this.inspeccionExportacion.inicializar();
        this.despachoInterno.inicializar();
        this.despachoExportacion.inicializar();
    }

    public Recepcion getRecepcion() {
        return recepcion;
    }

    public Corral getCorral() {
        return corral;
    }

    public Faena getFaena() {
        return faena;
    }

    public PuestoInspeccionMediaRes getInspeccionMediaRes() {
        return inspeccionMediaRes;
    }

    public CamaraFrigorifica getCamaraFrigorifica() {
        return camaraFrigorifica;
    }

    public Desposte getDesposte() {
        return desposte;
    }

    public Envasado getEnvasado() {
        return envasado;
    }

    public AlmacenamientoFinal getAlmacenamientoFinal() {
        return almacenamientoFinal;
    }

    public PuestoInspeccionExportacion getInspeccionExportacion() {
        return inspeccionExportacion;
    }

    public DespachoInterno getDespachoInterno() {
        return despachoInterno;
    }

    public DespachoExportacion getDespachoExportacion() {
        return despachoExportacion;
    }
}
