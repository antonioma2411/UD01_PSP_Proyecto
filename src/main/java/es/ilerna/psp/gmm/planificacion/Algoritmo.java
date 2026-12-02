package es.ilerna.psp.gmm.planificacion;

/**
 * Los 6 algoritmos obligatorios del Módulo 07 (M7.2).
 */
public enum Algoritmo {

    FCFS("FCFS", false),
    SJF("SJF", false),
    SRTF("SRTF", true),
    ROUND_ROBIN("Round Robin", true),
    PRIORIDAD_SIN_EXPROPIACION("Prioridades sin expropiacion", false),
    PRIORIDAD_CON_EXPROPIACION("Prioridades con expropiacion", true);

    private final String nombre;
    private final boolean expropiativo;

    Algoritmo(String nombre, boolean expropiativo) {
        this.nombre = nombre;
        this.expropiativo = expropiativo;
    }

    public String getNombre() {
        return nombre;
    }

    /** true si el algoritmo puede quitar la CPU a un proceso que todavía no ha terminado. */
    public boolean esExpropiativo() {
        return expropiativo;
    }

    /** Nombre para mostrar; en Round Robin se añade el quantum. */
    public String getNombre(int quantum) {
        if (this == ROUND_ROBIN) {
            return nombre + " (q=" + quantum + ")";
        }
        return nombre;
    }
}
