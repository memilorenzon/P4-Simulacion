package frigorifico.componentesPropios;

import des.ContadoresEstadisticos;
import frigorifico.estadoDelSistema.Animal;

/**
 * Contadores del frigorífico. Los tiempos se miden solo con la cohorte: los
 * animales que llegan durante la semana de medición. La corrida termina cuando
 * sale el último animal de la cohorte (método finCohorte, usado en configuracion.xml).
 */
public class ContadoresEstadisticosFrigorifico extends ContadoresEstadisticos {

    // Flujo total
    private int camionesArribados;
    private int animalesIngresados;
    private int animalesSalidos;
    private double tiempoActual;

    // Cohorte
    private int cohorteIngresados;
    private int cohorteSalidos;
    private boolean ventanaCerrada;
    private double ultimaSalidaCohorte;

    private double sumaTiempoSistema;
    private double sumaCuadTiempoSistema;
    private double sumaTiempoSinEnfriamiento;
    private double sumaCuadTiempoSinEnfriamiento;
    private double sumaEsperaTotal;
    private double sumaEsperaPorCamara;

    // Por grupo de salida: 0 interno, 1 exportación aprobada, 2 exportación rechazada
    private final int[] salidosPorGrupo = new int[3];
    private final double[] sumaTiempoPorGrupo = new double[3];
    private final double[] sumaSinEnfriamientoPorGrupo = new double[3];

    // Verificación (cohorte)
    private int novillos;
    private int vaquillonas;
    private int vacas;
    private int destinoExportacion;
    private int reinspecciones;
    private double kgInterno;
    private double kgExportacion;

    @Override
    public void inicializar() {
        camionesArribados = 0;
        animalesIngresados = 0;
        animalesSalidos = 0;
        tiempoActual = 0;
        cohorteIngresados = 0;
        cohorteSalidos = 0;
        ventanaCerrada = false;
        ultimaSalidaCohorte = 0;
        sumaTiempoSistema = 0;
        sumaCuadTiempoSistema = 0;
        sumaTiempoSinEnfriamiento = 0;
        sumaCuadTiempoSinEnfriamiento = 0;
        sumaEsperaTotal = 0;
        sumaEsperaPorCamara = 0;
        for (int i = 0; i < 3; i++) {
            salidosPorGrupo[i] = 0;
            sumaTiempoPorGrupo[i] = 0;
            sumaSinEnfriamientoPorGrupo[i] = 0;
        }
        novillos = 0;
        vaquillonas = 0;
        vacas = 0;
        destinoExportacion = 0;
        reinspecciones = 0;
        kgInterno = 0;
        kgExportacion = 0;
    }

    // ------------------------------------------------------------------
    // Registro de sucesos
    // ------------------------------------------------------------------

    public void registrarArriboCamion(double ahora) {
        tiempoActual = ahora;
        camionesArribados++;
        if (ahora >= ParametrosFrigorifico.FIN_MEDICION) {
            ventanaCerrada = true;   // ya no pueden entrar animales de la cohorte
        }
    }

    public void registrarIngreso(Animal animal) {
        animalesIngresados++;
        if (animal.isEnCohorte()) {
            cohorteIngresados++;
            switch (animal.getCategoria()) {
                case "Novillo": novillos++; break;
                case "Vaquillona": vaquillonas++; break;
                default: vacas++; break;
            }
        }
    }

    public void registrarReinspeccion(Animal animal) {
        if (animal.isEnCohorte()) {
            reinspecciones++;
        }
    }

    public void registrarDestino(Animal animal) {
        if (animal.isEnCohorte() && Animal.EXPORTACION.equals(animal.getDestinoComercial())) {
            destinoExportacion++;
        }
    }

    /**
     * Única puerta de salida del sistema: el animal llega al despacho interno o
     * al de exportación. Acá se calculan todos los tiempos de la cohorte.
     */
    public void registrarSalida(Animal animal, double ahora, int grupo) {
        tiempoActual = ahora;
        animal.setTiempoSalida(ahora);
        animalesSalidos++;
        if (!animal.isEnCohorte()) {
            return;
        }
        cohorteSalidos++;
        ultimaSalidaCohorte = Math.max(ultimaSalidaCohorte, ahora);

        double total = animal.getTiempoEnSistema();
        double sinEnfriamiento = animal.tiempoSinEnfriamiento();
        sumaTiempoSistema += total;
        sumaCuadTiempoSistema += total * total;
        sumaTiempoSinEnfriamiento += sinEnfriamiento;
        sumaCuadTiempoSinEnfriamiento += sinEnfriamiento * sinEnfriamiento;
        sumaEsperaTotal += animal.getEsperaTotal();
        sumaEsperaPorCamara += animal.getEsperaPorCamara();

        salidosPorGrupo[grupo]++;
        sumaTiempoPorGrupo[grupo] += total;
        sumaSinEnfriamientoPorGrupo[grupo] += sinEnfriamiento;

        double kg = 2 * animal.medianaPesoMediaRes();
        if (grupo == 1) {
            kgExportacion += kg;
        } else {
            kgInterno += kg;
        }
    }

    // ------------------------------------------------------------------
    // Condición de fin (configuracion.xml: tipo "cantidad", valor 1)
    // ------------------------------------------------------------------

    /** Devuelve 1 cuando ya no entran animales de la cohorte y salieron todos. */
    public int finCohorte() {
        return (ventanaCerrada && cohorteIngresados > 0 && cohorteSalidos == cohorteIngresados) ? 1 : 0;
    }

    // ------------------------------------------------------------------
    // Resultados
    // ------------------------------------------------------------------

    private static double promedio(double suma, int n) {
        return n == 0 ? 0 : suma / n;
    }

    private static double desvio(double suma, double sumaCuad, int n) {
        if (n < 2) {
            return 0;
        }
        double media = suma / n;
        return Math.sqrt(Math.max(0, (sumaCuad - n * media * media) / (n - 1)));
    }

    public double getTiempoMedioSinEnfriamiento() { return promedio(sumaTiempoSinEnfriamiento, cohorteSalidos); }
    public double getDesvioSinEnfriamiento() { return desvio(sumaTiempoSinEnfriamiento, sumaCuadTiempoSinEnfriamiento, cohorteSalidos); }
    public double getTiempoMedioSistema() { return promedio(sumaTiempoSistema, cohorteSalidos); }
    public double getDesvioSistema() { return desvio(sumaTiempoSistema, sumaCuadTiempoSistema, cohorteSalidos); }
    public double getEsperaMediaTotal() { return promedio(sumaEsperaTotal, cohorteSalidos); }
    public double getEsperaMediaPorCamara() { return promedio(sumaEsperaPorCamara, cohorteSalidos); }
    public double getEsperaMediaPorMaquina() { return promedio(sumaEsperaTotal - sumaEsperaPorCamara, cohorteSalidos); }
    public int getSalidosGrupo(int grupo) { return salidosPorGrupo[grupo]; }
    public double getTiempoMedioGrupo(int grupo) { return promedio(sumaTiempoPorGrupo[grupo], salidosPorGrupo[grupo]); }
    public double getSinEnfriamientoMedioGrupo(int grupo) { return promedio(sumaSinEnfriamientoPorGrupo[grupo], salidosPorGrupo[grupo]); }

    /** Desde el inicio de la semana de medición hasta que sale el último de la cohorte. */
    public double getTiempoHastaSalidaCohorte() {
        return ultimaSalidaCohorte - ParametrosFrigorifico.INICIO_MEDICION;
    }

    public double getTasaRechazo() {
        int exportados = salidosPorGrupo[1] + salidosPorGrupo[2];
        return exportados == 0 ? 0 : (double) salidosPorGrupo[2] / exportados;
    }

    public int getCamionesArribados() { return camionesArribados; }
    public int getAnimalesIngresados() { return animalesIngresados; }
    public int getAnimalesSalidos() { return animalesSalidos; }
    public int getAnimalesEnSistema() { return animalesIngresados - animalesSalidos; }
    public double getTiempoActual() { return tiempoActual; }
    public int getCohorteIngresados() { return cohorteIngresados; }
    public int getCohorteSalidos() { return cohorteSalidos; }
    public int getNovillos() { return novillos; }
    public int getVaquillonas() { return vaquillonas; }
    public int getVacas() { return vacas; }
    public int getDestinoExportacion() { return destinoExportacion; }
    public int getReinspecciones() { return reinspecciones; }
    public double getKgInterno() { return kgInterno; }
    public double getKgExportacion() { return kgExportacion; }
}
