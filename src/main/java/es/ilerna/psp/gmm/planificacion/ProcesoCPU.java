package es.ilerna.psp.gmm.planificacion;

/**
 * Proceso que se usa en el simulador de planificación (M7.1).
 *
 * Datos de entrada (no cambian): ID, tiempo de llegada, ráfaga de CPU y prioridad.
 * Datos de la simulación (cambian mientras se simula): tiempo restante,
 * instante de la primera ejecución e instante de finalización.
 *
 * La prioridad 1 es la MÁS ALTA (cuanto menor es el número, más prioritario).
 * Si un proceso no tiene prioridad se le pone 1, así todos empatan y se decide
 * por orden de llegada.
 */
public class ProcesoCPU {

    /** Prioridad que se usa cuando el enunciado no da ninguna. */
    public static final int PRIORIDAD_POR_DEFECTO = 1;

    /** Valor que indica "todavía no ha pasado". */
    public static final int SIN_VALOR = -1;

    private final String id;
    private final int llegada;
    private final int rafaga;
    private final int prioridad;

    private int restante;
    private int primeraEjecucion;
    private int finalizacion;

    /**
     * Crea un proceso comprobando que los datos son correctos.
     *
     * @param id        identificador (no puede estar vacío)
     * @param llegada   instante de llegada (0 o más)
     * @param rafaga    tiempo de CPU que necesita (mayor que 0)
     * @param prioridad prioridad (1 = la más alta, nunca menor que 1)
     * @throws IllegalArgumentException si algún dato no es válido
     */
    public ProcesoCPU(String id, int llegada, int rafaga, int prioridad) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del proceso no puede estar vacio.");
        }
        if (llegada < 0) {
            throw new IllegalArgumentException("El tiempo de llegada no puede ser negativo (" + id + ").");
        }
        if (rafaga <= 0) {
            throw new IllegalArgumentException("La rafaga de CPU debe ser mayor que cero (" + id + ").");
        }
        if (prioridad < 1) {
            throw new IllegalArgumentException("La prioridad debe ser 1 o mayor; 1 es la mas alta (" + id + ").");
        }
        this.id = id.trim();
        this.llegada = llegada;
        this.rafaga = rafaga;
        this.prioridad = prioridad;
        this.restante = rafaga;
        this.primeraEjecucion = SIN_VALOR;
        this.finalizacion = SIN_VALOR;
    }

    /**
     * Crea un proceso sin prioridad (se le asigna la prioridad por defecto).
     */
    public ProcesoCPU(String id, int llegada, int rafaga) {
        this(id, llegada, rafaga, PRIORIDAD_POR_DEFECTO);
    }

    /**
     * Devuelve un proceso nuevo con los mismos datos de entrada y sin simular.
     * Cada algoritmo trabaja con copias para no estropear los datos originales.
     */
    public ProcesoCPU copiar() {
        return new ProcesoCPU(id, llegada, rafaga, prioridad);
    }

    /**
     * El proceso usa la CPU durante una unidad de tiempo, desde "tiempo" hasta "tiempo + 1".
     *
     * @param tiempo instante en el que empieza esa unidad
     */
    public void ejecutarUnaUnidad(int tiempo) {
        if (primeraEjecucion == SIN_VALOR) {
            primeraEjecucion = tiempo;
        }
        restante--;
        if (restante == 0) {
            finalizacion = tiempo + 1;
        }
    }

    public boolean haTerminado() {
        return restante == 0;
    }

    // ------------------------------------------------------------------
    // Métricas (M7.3). Solo tienen sentido cuando el proceso ha terminado.
    // ------------------------------------------------------------------

    /** T_retorno = T_finalizacion - T_llegada (todo el tiempo que pasa en el sistema). */
    public int getRetorno() {
        return finalizacion - llegada;
    }

    /** T_espera = T_retorno - T_rafaga (tiempo en la cola de preparados sin usar la CPU). */
    public int getEspera() {
        return getRetorno() - rafaga;
    }

    /** T_respuesta = T_primera_ejecucion - T_llegada (lo que tarda en usar la CPU por primera vez). */
    public int getRespuesta() {
        return primeraEjecucion - llegada;
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    public String getId() {
        return id;
    }

    public int getLlegada() {
        return llegada;
    }

    public int getRafaga() {
        return rafaga;
    }

    public int getPrioridad() {
        return prioridad;
    }

    public int getRestante() {
        return restante;
    }

    public int getPrimeraEjecucion() {
        return primeraEjecucion;
    }

    public int getFinalizacion() {
        return finalizacion;
    }

    /**
     * Formato del banco de pruebas: P1(llegada, rafaga, prioridad).
     */
    @Override
    public String toString() {
        return id + "(" + llegada + "," + rafaga + "," + prioridad + ")";
    }
}
