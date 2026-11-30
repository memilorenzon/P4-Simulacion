package frigorifico.estadoDelSistema;

/** Despacho de mercado interno: salida del sistema, sin tiempo ni capacidad. */
public class DespachoInterno extends EstacionBase {
    public DespachoInterno() {
        super("Despacho interno", Integer.MAX_VALUE);
    }
}
