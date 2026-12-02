package es.ilerna.psp.gmm.planificacion;

import java.util.ArrayList;

/**
 * Resultado de simular un algoritmo: procesos con sus tiempos finales,
 * tramos del diagrama de Gantt (M7.4) y métricas (M7.3).
 */
public class ResultadoPlanificacion {

    /** Tramos del Gantt que se dibujan en cada línea de la barra. */
    private static final int TRAMOS_POR_LINEA = 8;
    /** Ancho de cada casilla de la barra del Gantt. */
    private static final int ANCHO_CASILLA = 6;

    private final Algoritmo algoritmo;
    private final int quantum;
    private final ArrayList<ProcesoCPU> procesos;
    private final ArrayList<TramoGantt> tramos = new ArrayList<>();

    public ResultadoPlanificacion(Algoritmo algoritmo, int quantum, ArrayList<ProcesoCPU> procesos) {
        this.algoritmo = algoritmo;
        this.quantum = quantum;
        this.procesos = procesos;
    }

    /**
     * Apunta que "proceso" ha usado la CPU desde "tiempo" hasta "tiempo + 1".
     * Si el último tramo es del mismo proceso y acaba justo ahora, se alarga;
     * si no, se empieza un tramo nuevo.
     */
    public void anotarUnidad(String proceso, int tiempo) {
        if (!tramos.isEmpty()) {
            TramoGantt ultimo = tramos.get(tramos.size() - 1);
            if (ultimo.getProceso().equals(proceso) && ultimo.getFin() == tiempo) {
                ultimo.alargar();
                return;
            }
        }
        tramos.add(new TramoGantt(proceso, tiempo, tiempo + 1));
    }

    // ------------------------------------------------------------------
    // Métricas
    // ------------------------------------------------------------------

    public int getTotalRetorno() {
        int total = 0;
        for (ProcesoCPU p : procesos) {
            total += p.getRetorno();
        }
        return total;
    }

    public int getTotalEspera() {
        int total = 0;
        for (ProcesoCPU p : procesos) {
            total += p.getEspera();
        }
        return total;
    }

    public int getTotalRespuesta() {
        int total = 0;
        for (ProcesoCPU p : procesos) {
            total += p.getRespuesta();
        }
        return total;
    }

    public double getMediaRetorno() {
        return (double) getTotalRetorno() / procesos.size();
    }

    public double getMediaEspera() {
        return (double) getTotalEspera() / procesos.size();
    }

    public double getMediaRespuesta() {
        return (double) getTotalRespuesta() / procesos.size();
    }

    /**
     * Cambios de proceso: veces que la CPU pasa a ejecutar un proceso distinto
     * del último que ejecutó. Los huecos IDLE no cuentan como proceso.
     */
    public int getCambiosContexto() {
        int cambios = 0;
        String ultimo = null;
        for (TramoGantt t : tramos) {
            if (!t.esIdle()) {
                if (ultimo != null && !ultimo.equals(t.getProceso())) {
                    cambios++;
                }
                ultimo = t.getProceso();
            }
        }
        return cambios;
    }

    /** Instante en el que termina el último proceso. */
    public int getTiempoTotal() {
        return tramos.get(tramos.size() - 1).getFin();
    }

    /** Unidades de tiempo en las que la CPU ha estado sin hacer nada. */
    public int getTiempoInactivo() {
        int total = 0;
        for (TramoGantt t : tramos) {
            if (t.esIdle()) {
                total += t.getDuracion();
            }
        }
        return total;
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    public Algoritmo getAlgoritmo() {
        return algoritmo;
    }

    public String getNombreAlgoritmo() {
        return algoritmo.getNombre(quantum);
    }

    public ArrayList<ProcesoCPU> getProcesos() {
        return procesos;
    }

    public ArrayList<TramoGantt> getTramos() {
        return tramos;
    }

    /** Busca un proceso por su ID (null si no existe). */
    public ProcesoCPU getProceso(String id) {
        for (ProcesoCPU p : procesos) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    /** Gantt en una línea corta, por ejemplo: P1[0-2] P2[2-4] IDLE[4-5]. */
    public String getGanttCompacto() {
        StringBuilder sb = new StringBuilder();
        for (TramoGantt t : tramos) {
            if (sb.length() > 0) {
                sb.append(" ");
            }
            sb.append(t);
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Diagrama de Gantt (M7.4)
    // ------------------------------------------------------------------

    public void mostrarGantt() {
        System.out.println("Diagrama de Gantt - " + getNombreAlgoritmo());
        System.out.println();
        dibujarBarra();
        System.out.println();
        System.out.println(String.format("  %-6s %6s %6s   %s", "CPU", "Inicio", "Fin", "Observacion"));
        for (int i = 0; i < tramos.size(); i++) {
            TramoGantt t = tramos.get(i);
            System.out.println(String.format("  %-6s %6d %6d   %s",
                    t.getProceso(), t.getInicio(), t.getFin(), describirTramo(i)));
        }
        System.out.println();
        System.out.println("  Tiempo total: " + getTiempoTotal()
                + " | CPU inactiva (IDLE): " + getTiempoInactivo()
                + " | Cambios de proceso: " + getCambiosContexto());
    }

    /**
     * Barra del Gantt, por ejemplo:
     *   |  P1  |  P2  | IDLE |
     *   0      4      7      9
     */
    private void dibujarBarra() {
        int desde = 0;
        while (desde < tramos.size()) {
            int hasta = Math.min(desde + TRAMOS_POR_LINEA, tramos.size());
            StringBuilder barra = new StringBuilder("  |");
            StringBuilder tiempos = new StringBuilder("  ");
            for (int i = desde; i < hasta; i++) {
                TramoGantt t = tramos.get(i);
                barra.append(centrar(t.getProceso(), ANCHO_CASILLA)).append("|");
                tiempos.append(String.format("%-" + (ANCHO_CASILLA + 1) + "d", t.getInicio()));
            }
            tiempos.append(tramos.get(hasta - 1).getFin());
            System.out.println(barra);
            System.out.println(tiempos);
            desde = hasta;
        }
    }

    /**
     * Explica qué pasa en el tramo: termina, se interrumpe (y por qué) o reanuda.
     */
    private String describirTramo(int indice) {
        TramoGantt t = tramos.get(indice);
        if (t.esIdle()) {
            return "CPU inactiva: no hay ningun proceso preparado";
        }
        ProcesoCPU p = getProceso(t.getProceso());

        // ¿Ya había usado la CPU antes? ¿Cuánto lleva ejecutado al final de este tramo?
        boolean reanuda = false;
        int ejecutado = 0;
        for (int i = 0; i <= indice; i++) {
            if (tramos.get(i).getProceso().equals(t.getProceso())) {
                ejecutado += tramos.get(i).getDuracion();
                if (i < indice) {
                    reanuda = true;
                }
            }
        }

        String texto = reanuda ? "reanuda; " : "";
        int quedan = p.getRafaga() - ejecutado;
        if (quedan == 0) {
            return texto + "termina";
        }
        String siguiente = tramos.get(indice + 1).getProceso();
        if (algoritmo == Algoritmo.ROUND_ROBIN) {
            texto += "INTERRUMPIDO por fin de quantum";
        } else {
            texto += "INTERRUMPIDO: lo expulsa " + siguiente;
        }
        return texto + " (le quedan " + quedan + ")";
    }

    private static String centrar(String texto, int ancho) {
        if (texto.length() >= ancho) {
            return texto.substring(0, ancho);
        }
        int izquierda = (ancho - texto.length()) / 2;
        int derecha = ancho - texto.length() - izquierda;
        return " ".repeat(izquierda) + texto + " ".repeat(derecha);
    }

    // ------------------------------------------------------------------
    // Tabla de métricas (M7.3)
    // ------------------------------------------------------------------

    public void mostrarMetricas() {
        System.out.println("Metricas por proceso - " + getNombreAlgoritmo());
        System.out.println();
        System.out.println(String.format("  %-5s %7s %6s %5s %9s %5s | %7s %6s %9s",
                "Proc", "Llegada", "Rafaga", "Prio", "1a ejec.", "Fin", "Retorno", "Espera", "Respuesta"));
        for (ProcesoCPU p : procesos) {
            System.out.println(String.format("  %-5s %7d %6d %5d %9d %5d | %7d %6d %9d",
                    p.getId(), p.getLlegada(), p.getRafaga(), p.getPrioridad(),
                    p.getPrimeraEjecucion(), p.getFinalizacion(),
                    p.getRetorno(), p.getEspera(), p.getRespuesta()));
        }
        System.out.println(String.format("  %-44s| %7.2f %6.2f %9.2f",
                "MEDIAS", getMediaRetorno(), getMediaEspera(), getMediaRespuesta()));
        System.out.println();
        System.out.println("  Cuentas (para comprobar a mano):");
        for (ProcesoCPU p : procesos) {
            System.out.println("   " + p.getId()
                    + ": retorno = " + p.getFinalizacion() + " - " + p.getLlegada() + " = " + p.getRetorno()
                    + " | espera = " + p.getRetorno() + " - " + p.getRafaga() + " = " + p.getEspera()
                    + " | respuesta = " + p.getPrimeraEjecucion() + " - " + p.getLlegada() + " = " + p.getRespuesta());
        }
        int n = procesos.size();
        System.out.println(String.format("   Medias: retorno %d/%d = %.2f | espera %d/%d = %.2f | respuesta %d/%d = %.2f",
                getTotalRetorno(), n, getMediaRetorno(),
                getTotalEspera(), n, getMediaEspera(),
                getTotalRespuesta(), n, getMediaRespuesta()));
        System.out.println();
        System.out.println("  Retorno   = Fin - Llegada         (todo el tiempo dentro del sistema)");
        System.out.println("  Respuesta = 1a ejecucion - Llegada (lo que tarda en entrar en la CPU la PRIMERA vez)");
        System.out.println("  Espera    = Retorno - Rafaga       (tiempo total en la cola sin usar la CPU)");
    }

    /** Gantt + métricas. */
    public void mostrarCompleto() {
        mostrarGantt();
        System.out.println();
        mostrarMetricas();
    }
}
