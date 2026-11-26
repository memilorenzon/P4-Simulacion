package frigorifico.componentesPropios;

import des.ContadoresEstadisticos;
import des.GeneradorDeReportes;

/**
 * Procesa e imprime el informe final de desempeño del Frigorífico Bovino.
 */
public class GeneradorDeReportesFrigorifico extends GeneradorDeReportes {

    public GeneradorDeReportesFrigorifico() {
        super();
    }

    @Override
    public void run(ContadoresEstadisticos contadoresGenericos) {
        if (!(contadoresGenericos instanceof ContadoresEstadisticosFrigorifico)) {
            System.err.println("Error: El tipo de contadores estadísticos no es compatible.");
            return;
        }

        ContadoresEstadisticosFrigorifico c = (ContadoresEstadisticosFrigorifico) contadoresGenericos;

        System.out.println("===============================================================");
        System.out.println("       INFORME DE SIMULACIÓN - FRIGORÍFICO BOVINO (DES)");
        System.out.println("===============================================================");
        System.out.println("1. PRODUCTIVIDAD Y FLUJO GLOBAL:");
        System.out.println("   - Camiones arribados a planta:       " + c.getTotalCamionesArribados());
        System.out.println("   - Total animales ingresados:        " + c.getTotalAnimalesIngresados());
        System.out.println("   - Total animales faenados:          " + c.getTotalAnimalesFaenados());
        System.out.println("   - Total animales despachados:       " + c.getTotalAnimalesDespachados());
        
        System.out.println("\n2. DISTRIBUCIÓN POR CANAL COMERCIAL:");
        System.out.println("   - Mercado Interno Mayorista:        " + c.getTotalDespachoMayorista());
        System.out.println("   - Mercado Interno Minorista:        " + c.getTotalDespachoMinorista());
        System.out.println("   - Despacho de Exportación:          " + c.getTotalDespachoExportacion());
        System.out.println("   - Redirigidos por control calidad:  " + c.getTotalRedirigidosExportacion());

        double pctRechazo = (c.getTotalDespachoExportacion() + c.getTotalRedirigidosExportacion() > 0)
                ? ((double) c.getTotalRedirigidosExportacion() / (c.getTotalDespachoExportacion() + c.getTotalRedirigidosExportacion())) * 100.0
                : 0.0;
        System.out.printf("   - Tasa de redirección exportación:  %.2f %%\n", pctRechazo);

        System.out.println("\n3. TIEMPOS Y EFICIENCIA:");
        System.out.printf("   - Tiempo medio de permanencia:      %.2f minutos (%.2f horas)\n",
                c.getTiempoMedioPermanencia(), c.getTiempoMedioPermanencia() / 60.0);

        System.out.println("===============================================================");
    }
}
