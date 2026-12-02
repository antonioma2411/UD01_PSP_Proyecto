package es.ilerna.psp.gmm.planificacion;

import java.util.ArrayList;

/**
 * Una prueba del banco: datos de entrada, objetivo y uno o varios algoritmos
 * con sus resultados calculados a mano.
 */
public class CasoPrueba {

    private final String codigo;
    private final String titulo;
    private final String objetivo;
    private final boolean conPrioridad;
    private final ArrayList<ProcesoCPU> procesos = new ArrayList<>();
    private final ArrayList<EjecucionEsperada> ejecuciones = new ArrayList<>();

    /**
     * @param conPrioridad true si los datos del enunciado traen prioridad: P1(llegada, rafaga, prioridad)
     */
    public CasoPrueba(String codigo, String titulo, String objetivo, boolean conPrioridad) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.objetivo = objetivo;
        this.conPrioridad = conPrioridad;
    }

    public void agregarProceso(ProcesoCPU proceso) {
        procesos.add(proceso);
    }

    public void agregarEjecucion(EjecucionEsperada ejecucion) {
        ejecuciones.add(ejecucion);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public ArrayList<ProcesoCPU> getProcesos() {
        return procesos;
    }

    public ArrayList<EjecucionEsperada> getEjecuciones() {
        return ejecuciones;
    }

    /** Datos de entrada en el formato del enunciado: P1(0,4), P2(1,3)... o P1(0,4,3)... */
    public String getDatosTexto() {
        StringBuilder sb = new StringBuilder();
        for (ProcesoCPU p : procesos) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            if (conPrioridad) {
                sb.append(p);
            } else {
                sb.append(p.getId()).append("(").append(p.getLlegada()).append(",").append(p.getRafaga()).append(")");
            }
        }
        return sb.toString();
    }
}
