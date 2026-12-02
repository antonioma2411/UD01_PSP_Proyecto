package es.ilerna.psp.gmm.planificacion;

/**
 * Un tramo del diagrama de Gantt: un proceso (o IDLE) que usa la CPU
 * sin interrupción desde "inicio" hasta "fin".
 */
public class TramoGantt {

    /** Nombre que se usa cuando la CPU no tiene ningún proceso que ejecutar. */
    public static final String IDLE = "IDLE";

    private final String proceso;
    private final int inicio;
    private int fin;

    public TramoGantt(String proceso, int inicio, int fin) {
        this.proceso = proceso;
        this.inicio = inicio;
        this.fin = fin;
    }

    /** Alarga el tramo una unidad de tiempo (el mismo proceso sigue en la CPU). */
    public void alargar() {
        fin++;
    }

    public boolean esIdle() {
        return IDLE.equals(proceso);
    }

    public String getProceso() {
        return proceso;
    }

    public int getInicio() {
        return inicio;
    }

    public int getFin() {
        return fin;
    }

    public int getDuracion() {
        return fin - inicio;
    }

    @Override
    public String toString() {
        return proceso + "[" + inicio + "-" + fin + "]";
    }
}
