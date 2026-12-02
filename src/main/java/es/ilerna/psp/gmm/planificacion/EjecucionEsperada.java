package es.ilerna.psp.gmm.planificacion;

/**
 * Un algoritmo de una prueba del banco junto con los resultados calculados A MANO.
 *
 * Se guardan las SUMAS de cada métrica (números enteros) para poder comparar
 * sin problemas de decimales. La media es la suma entre el número de procesos.
 */
public class EjecucionEsperada {

    private final Algoritmo algoritmo;
    private final int quantum;
    private final String ganttEsperado;
    private final int totalRetorno;
    private final int totalEspera;
    private final int totalRespuesta;

    /**
     * @param algoritmo      algoritmo que se ejecuta
     * @param quantum        quantum (solo Round Robin; 0 en los demás)
     * @param ganttEsperado  Gantt calculado a mano, en formato compacto: P1[0-4] P2[4-7]...
     * @param totalRetorno   suma de los tiempos de retorno calculada a mano
     * @param totalEspera    suma de los tiempos de espera calculada a mano
     * @param totalRespuesta suma de los tiempos de primera respuesta calculada a mano
     */
    public EjecucionEsperada(Algoritmo algoritmo, int quantum, String ganttEsperado,
                             int totalRetorno, int totalEspera, int totalRespuesta) {
        this.algoritmo = algoritmo;
        this.quantum = quantum;
        this.ganttEsperado = ganttEsperado;
        this.totalRetorno = totalRetorno;
        this.totalEspera = totalEspera;
        this.totalRespuesta = totalRespuesta;
    }

    /** true si el resultado de la simulación coincide con el cálculo a mano. */
    public boolean coincideCon(ResultadoPlanificacion r) {
        return ganttEsperado.equals(r.getGanttCompacto())
                && totalRetorno == r.getTotalRetorno()
                && totalEspera == r.getTotalEspera()
                && totalRespuesta == r.getTotalRespuesta();
    }

    public Algoritmo getAlgoritmo() {
        return algoritmo;
    }

    public int getQuantum() {
        return quantum;
    }

    public String getGanttEsperado() {
        return ganttEsperado;
    }

    public int getTotalRetorno() {
        return totalRetorno;
    }

    public int getTotalEspera() {
        return totalEspera;
    }

    public int getTotalRespuesta() {
        return totalRespuesta;
    }
}
