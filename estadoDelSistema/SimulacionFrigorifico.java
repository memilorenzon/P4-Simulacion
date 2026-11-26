package estadoDelSistema;

import des.Entity;
import des.EstadoDelSistema;

public class SimulacionFrigorifico extends EstadoDelSistema{

    private ColaDeSolicitudes cola; //llegada de animales
    private Servidor servidor; //maquinas creo

    public SimulacionFrigorifico(){
        super();
    }

    @Override 
    public void inicializar(){
        cola = new ColaDeSolicitudes();
        servidor = new Servidor();
    }

}