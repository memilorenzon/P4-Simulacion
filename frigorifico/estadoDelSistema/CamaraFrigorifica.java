package frigorifico.estadoDelSistema;

/**
 * Cámara frigorífica modelada como capacidad, no como servidor: cada animal
 * ocupa un lugar (sus 2 medias reses) durante su tiempo de enfriamiento.
 */
public class CamaraFrigorifica extends EstacionBase {
    public CamaraFrigorifica(int capacidadEnAnimales) {
        super("Cámara frigorífica", capacidadEnAnimales);
    }

    public boolean hayLugar() {
        return estaDisponible();
    }
}
