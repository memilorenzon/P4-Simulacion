package frigorifico.estadoDelSistema;

/** Almacenamiento de mercado interno: sin tiempo ni capacidad; pasa el animal al despacho interno. */
public class AlmacenamientoFinal extends EstacionBase {
    public AlmacenamientoFinal() {
        super("Almacenamiento", Integer.MAX_VALUE);
    }
}
