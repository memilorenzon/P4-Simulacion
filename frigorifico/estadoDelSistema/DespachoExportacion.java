package frigorifico.estadoDelSistema;

/** Despacho de exportación: salida del sistema, sin tiempo ni capacidad. */
public class DespachoExportacion extends EstacionBase {
    public DespachoExportacion() {
        super("Despacho de exportación", Integer.MAX_VALUE);
    }
}
