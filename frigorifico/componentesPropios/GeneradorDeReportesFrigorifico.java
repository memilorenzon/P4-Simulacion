package frigorifico.componentesPropios;

import des.ContadoresEstadisticos;
import des.GeneradorDeReportes;
import frigorifico.estadoDelSistema.EstacionBase;
import frigorifico.estadoDelSistema.EstadoDelFrigorifico;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Informe final de una corrida: lo imprime en pantalla y agrega una línea al
 * CSV de resultados (una fila por corrida) para el análisis del experimento.
 * Los tiempos se informan en horas.
 */
public class GeneradorDeReportesFrigorifico extends GeneradorDeReportes {

    private static final String BARRA = "===============================================================";

    @Override
    public void run(ContadoresEstadisticos contadoresGenericos) {
        ContadoresEstadisticosFrigorifico c = (ContadoresEstadisticosFrigorifico) contadoresGenericos;
        EstadoDelFrigorifico m = EstadoDelFrigorifico.getActual();
        m.cerrarEstadisticas(c.getTiempoActual());

        imprimir(c, m);
        escribirCsv(c, m);
    }

    private static double h(double minutos) {
        return minutos / 60.0;
    }

    private static double pct(double proporcion) {
        return proporcion * 100.0;
    }

    private void imprimir(ContadoresEstadisticosFrigorifico c, EstadoDelFrigorifico m) {
        double semana = ParametrosFrigorifico.duracionMedicion();
        System.out.println(BARRA);
        System.out.println("   INFORME DE SIMULACIÓN - FRIGORÍFICO BOVINO (DESKit)");
        System.out.println(BARRA);
        System.out.printf("Configuración %s | semilla %d | cámara %d animales | desposte %d puestos | carga x%.2f%n",
                ParametrosFrigorifico.CONFIGURACION, ParametrosFrigorifico.SEMILLA,
                ParametrosFrigorifico.CAPACIDAD_CAMARA, ParametrosFrigorifico.PUESTOS_DESPOSTE,
                ParametrosFrigorifico.FACTOR_CARGA);
        System.out.printf("Fin de la corrida: t = %.1f min (%.1f h)%n%n", c.getTiempoActual(), h(c.getTiempoActual()));

        System.out.println("1. VARIABLE DE RESPUESTA (cohorte de la semana de medición)");
        System.out.printf("   Animales de la cohorte:                 %d (salieron %d)%n", c.getCohorteIngresados(), c.getCohorteSalidos());
        System.out.printf("   Tiempo en sistema sin enfriamiento:     %.2f h (desvío %.2f h)%n",
                h(c.getTiempoMedioSinEnfriamiento()), h(c.getDesvioSinEnfriamiento()));
        System.out.printf("   Tiempo en sistema total:                %.2f h (desvío %.2f h)%n",
                h(c.getTiempoMedioSistema()), h(c.getDesvioSistema()));
        String[] grupos = {"Mercado interno", "Exportación aprobada", "Exportación rechazada"};
        for (int g = 0; g < 3; g++) {
            System.out.printf("   %-22s %5d animales | total %.2f h | sin enfriamiento %.2f h%n", grupos[g] + ":",
                    c.getSalidosGrupo(g), h(c.getTiempoMedioGrupo(g)), h(c.getSinEnfriamientoMedioGrupo(g)));
        }
        System.out.printf("   Tiempo hasta que sale la cohorte:       %.2f h%n", h(c.getTiempoHastaSalidaCohorte()));
        System.out.printf("   Espera media por animal:                %.2f h (por cámara %.2f h, por máquina %.2f h)%n%n",
                h(c.getEsperaMediaTotal()), h(c.getEsperaMediaPorCamara()), h(c.getEsperaMediaPorMaquina()));

        System.out.println("2. ESTACIONES (uso en la semana de medición, esperas de la cohorte)");
        for (EstacionBase e : m.getEstacionesConServicio()) {
            System.out.printf("   %-30s uso %5.1f %% | espera media %6.2f h | máx %6.2f h | cola máx %4d | bloqueada %5.1f %%%n",
                    e.getNombre(), pct(e.getUsoPromedio()), h(e.getEsperaPromedioCohorte()),
                    h(e.getEsperaMaximaCohorte()), e.getColaMaxima(), pct(e.getTiempoBloqueada() / semana));
        }
        System.out.printf("   Cámara: ocupación media %.1f %% (%.0f animales), máxima %d de %d%n",
                pct(m.getCamaraFrigorifica().getUsoPromedio()), m.getCamaraFrigorifica().getOcupadosPromedio(),
                m.getCamaraFrigorifica().getOcupadosMaximo(), m.getCamaraFrigorifica().getCapacidad());
        System.out.printf("   Antecámara: ocupación media %.1f animales, espera máxima %.2f h (límite sanitario %.0f h: %s)%n%n",
                m.getAntecamara().getOcupadosPromedio(), h(m.getAntecamara().getEsperaMaxima()),
                h(ParametrosFrigorifico.LIMITE_SANITARIO_ANTECAMARA),
                m.getAntecamara().getEsperaMaxima() <= ParametrosFrigorifico.LIMITE_SANITARIO_ANTECAMARA ? "cumple" : "NO CUMPLE");

        System.out.println("3. PRODUCCIÓN Y VERIFICACIÓN");
        int n = Math.max(1, c.getCohorteIngresados());
        System.out.printf("   Camiones: %d | animales ingresados: %d | salidos: %d | en sistema al final: %d%n",
                c.getCamionesArribados(), c.getAnimalesIngresados(), c.getAnimalesSalidos(), c.getAnimalesEnSistema());
        System.out.printf("   Conservación (ingresados = salidos + en sistema): %s%n",
                c.getAnimalesIngresados() == c.getAnimalesSalidos() + m.getEntidades().size() ? "OK" : "ERROR");
        System.out.printf("   Categorías cohorte: novillo %.1f %%, vaquillona %.1f %%, vaca %.1f %% (esperado 47,1 / 41,4 / 11,5)%n",
                pct((double) c.getNovillos() / n), pct((double) c.getVaquillonas() / n), pct((double) c.getVacas() / n));
        System.out.printf("   Destino exportación: %.1f %% (esperado 30) | rechazo: %.1f %% (esperado 10) | reinspección: %.1f %% (esperado 4)%n",
                pct((double) c.getDestinoExportacion() / n), pct(c.getTasaRechazo()), pct((double) c.getReinspecciones() / n));
        System.out.printf("   Producción cohorte: mercado interno %.0f kg | exportación %.0f kg%n",
                c.getKgInterno(), c.getKgExportacion());
        System.out.println(BARRA);
    }

    private void escribirCsv(ContadoresEstadisticosFrigorifico c, EstadoDelFrigorifico m) {
        double semana = ParametrosFrigorifico.duracionMedicion();
        List<String> columnas = new ArrayList<>();
        List<String> valores = new ArrayList<>();
        agregar(columnas, valores, "config", ParametrosFrigorifico.CONFIGURACION);
        agregar(columnas, valores, "semilla", ParametrosFrigorifico.SEMILLA);
        agregar(columnas, valores, "camara", ParametrosFrigorifico.CAPACIDAD_CAMARA);
        agregar(columnas, valores, "desposte", ParametrosFrigorifico.PUESTOS_DESPOSTE);
        agregar(columnas, valores, "carga", ParametrosFrigorifico.FACTOR_CARGA);
        agregar(columnas, valores, "cohorte", c.getCohorteIngresados());
        agregar(columnas, valores, "t_sin_enfriamiento_h", h(c.getTiempoMedioSinEnfriamiento()));
        agregar(columnas, valores, "t_total_h", h(c.getTiempoMedioSistema()));
        agregar(columnas, valores, "t_interno_h", h(c.getTiempoMedioGrupo(0)));
        agregar(columnas, valores, "t_exportacion_h", h(c.getTiempoMedioGrupo(1)));
        agregar(columnas, valores, "t_rechazado_h", h(c.getTiempoMedioGrupo(2)));
        agregar(columnas, valores, "t_salida_cohorte_h", h(c.getTiempoHastaSalidaCohorte()));
        agregar(columnas, valores, "espera_camara_h", h(c.getEsperaMediaPorCamara()));
        agregar(columnas, valores, "espera_maquina_h", h(c.getEsperaMediaPorMaquina()));
        for (EstacionBase e : m.getEstacionesConServicio()) {
            String clave = e.getNombre().toLowerCase(Locale.ROOT).replaceAll("[^a-z]+", "_").replaceAll("^_|_$", "");
            agregar(columnas, valores, "uso_" + clave, pct(e.getUsoPromedio()));
            agregar(columnas, valores, "espera_" + clave + "_h", h(e.getEsperaPromedioCohorte()));
            agregar(columnas, valores, "bloqueo_" + clave + "_pct", pct(e.getTiempoBloqueada() / semana));
        }
        agregar(columnas, valores, "ocupacion_camara_pct", pct(m.getCamaraFrigorifica().getUsoPromedio()));
        agregar(columnas, valores, "ocupacion_camara_max", m.getCamaraFrigorifica().getOcupadosMaximo());
        agregar(columnas, valores, "espera_max_antecamara_h", h(m.getAntecamara().getEsperaMaxima()));
        agregar(columnas, valores, "kg_interno", c.getKgInterno());
        agregar(columnas, valores, "kg_exportacion", c.getKgExportacion());
        agregar(columnas, valores, "rechazo_pct", pct(c.getTasaRechazo()));

        File archivo = new File(ParametrosFrigorifico.ARCHIVO_CSV);
        boolean nuevo = !archivo.exists() || archivo.length() == 0;
        try (PrintWriter out = new PrintWriter(new FileWriter(archivo, true))) {
            if (nuevo) {
                out.println(String.join(",", columnas));
            }
            out.println(String.join(",", valores));
        } catch (IOException e) {
            System.err.println("No se pudo escribir el CSV de resultados: " + e.getMessage());
        }
    }

    private static void agregar(List<String> columnas, List<String> valores, String nombre, Object valor) {
        columnas.add(nombre);
        if (valor instanceof Double) {
            valores.add(String.format(Locale.ROOT, "%.4f", (Double) valor));
        } else {
            valores.add(String.valueOf(valor));
        }
    }
}
