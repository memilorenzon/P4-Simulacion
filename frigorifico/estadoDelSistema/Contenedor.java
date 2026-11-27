package frigorifico.estadoDelSistema;

/** Contenedor de exportación: sin tiempo ni capacidad; pasa el animal al despacho de exportación. */
public class Contenedor extends EstacionBase {
    public Contenedor() {
        super("Contenedor", Integer.MAX_VALUE);
    }
}
