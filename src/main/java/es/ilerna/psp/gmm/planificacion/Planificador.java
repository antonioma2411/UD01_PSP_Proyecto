package es.ilerna.psp.gmm.planificacion;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Simula los 6 algoritmos de planificación de CPU (M7.2).
 *
 * Todos se simulan con un RELOJ que avanza de uno en uno (tiempo++).
 * En cada vuelta del bucle se hacen siempre los mismos pasos:
 *   1. Pasar a "preparados" los procesos que llegan en este instante.
 *   2. Decidir qué proceso usa la CPU (o ninguno: IDLE).
 *   3. Ejecutar UNA unidad de tiempo y apuntarla en el Gantt.
 *   4. Avanzar el reloj y comprobar si el proceso ha terminado.
 *
 * Reglas fijas (documentadas):
 *  - Desempate: primero el que llegó antes y, si llegaron a la vez, el ID menor
 *    (P1 antes que P2, P2 antes que P10).
 *  - En los expropiativos (SRTF y prioridades con expropiación) solo se quita la CPU
 *    si el otro proceso es ESTRICTAMENTE mejor. Si empatan, sigue el que está en la CPU
 *    (así no se hacen cambios de proceso que no sirven para nada).
 *  - Round Robin: los procesos que llegan justo cuando termina un quantum se ponen
 *    en la cola ANTES que el proceso que acaba de agotar su quantum.
 *
 * Cada algoritmo trabaja con COPIAS de los procesos, por eso se pueden ejecutar
 * todos sobre la misma lista sin que se mezclen los resultados.
 */
public class Planificador {

    /**
     * Ejecuta el algoritmo indicado.
     *
     * @param algoritmo algoritmo que se quiere simular
     * @param procesos  procesos de entrada (no se modifican)
     * @param quantum   quantum para Round Robin (se ignora en los demás)
     * @return resultado con el Gantt y las métricas
     */
    public static ResultadoPlanificacion ejecutar(Algoritmo algoritmo, List<ProcesoCPU> procesos, int quantum) {
        if (procesos == null || procesos.isEmpty()) {
            throw new IllegalArgumentException("No hay procesos que planificar.");
        }
        if (algoritmo == Algoritmo.ROUND_ROBIN) {
            return roundRobin(procesos, quantum);
        }
        return simular(algoritmo, procesos);
    }

    // ------------------------------------------------------------------
    // FCFS, SJF, SRTF y las dos de prioridades: el mismo bucle de reloj.
    // Lo único que cambia es el "valor" con el que se elige el proceso.
    // ------------------------------------------------------------------

    private static ResultadoPlanificacion simular(Algoritmo algoritmo, List<ProcesoCPU> originales) {
        ArrayList<ProcesoCPU> todos = copiarYOrdenar(originales);
        ArrayList<ProcesoCPU> pendientes = new ArrayList<>(todos);   // todavía no han llegado
        ArrayList<ProcesoCPU> preparados = new ArrayList<>();        // han llegado y esperan la CPU
        ResultadoPlanificacion resultado = new ResultadoPlanificacion(algoritmo, 0, todos);

        ProcesoCPU actual = null;   // proceso que tiene la CPU (null = CPU libre)
        int tiempo = 0;
        int terminados = 0;

        while (terminados < todos.size()) {
            // 1. Llegadas en este instante
            moverLlegadas(pendientes, preparados, tiempo);

            // 2. Decidir quién usa la CPU
            if (actual == null) {
                // CPU libre: se elige el mejor de los preparados (puede no haber ninguno)
                actual = elegirMejor(algoritmo, preparados);
                if (actual != null) {
                    preparados.remove(actual);
                }
            } else if (algoritmo.esExpropiativo()) {
                // CPU ocupada: solo los expropiativos miran si hay alguien mejor
                ProcesoCPU candidato = elegirMejor(algoritmo, preparados);
                if (candidato != null && valor(algoritmo, candidato) < valor(algoritmo, actual)) {
                    preparados.add(actual);       // el expropiado vuelve a preparados
                    preparados.remove(candidato);
                    actual = candidato;
                }
            }

            // 3. Ejecutar una unidad de tiempo
            if (actual == null) {
                resultado.anotarUnidad(TramoGantt.IDLE, tiempo);
            } else {
                resultado.anotarUnidad(actual.getId(), tiempo);
                actual.ejecutarUnaUnidad(tiempo);
            }

            // 4. Avanzar el reloj y comprobar si ha terminado
            tiempo++;
            if (actual != null && actual.haTerminado()) {
                terminados++;
                actual = null;
            }
        }
        return resultado;
    }

    /**
     * Número con el que compite cada proceso: gana el MENOR.
     *  - FCFS: llegada.  - SJF: ráfaga.  - SRTF: tiempo restante.
     *  - Prioridades: prioridad (1 es la más alta).
     */
    private static int valor(Algoritmo algoritmo, ProcesoCPU p) {
        switch (algoritmo) {
            case SJF:
                return p.getRafaga();
            case SRTF:
                return p.getRestante();
            case PRIORIDAD_SIN_EXPROPIACION:
            case PRIORIDAD_CON_EXPROPIACION:
                return p.getPrioridad();
            default:
                return p.getLlegada();
        }
    }

    /**
     * Recorre los preparados y devuelve el de menor valor. Si empatan,
     * se aplica el desempate fijo (llegada y luego ID).
     *
     * @return el mejor proceso o null si no hay ninguno preparado
     */
    private static ProcesoCPU elegirMejor(Algoritmo algoritmo, ArrayList<ProcesoCPU> preparados) {
        ProcesoCPU mejor = null;
        for (ProcesoCPU p : preparados) {
            if (mejor == null) {
                mejor = p;
            } else if (valor(algoritmo, p) < valor(algoritmo, mejor)) {
                mejor = p;
            } else if (valor(algoritmo, p) == valor(algoritmo, mejor) && vaAntes(p, mejor)) {
                mejor = p;
            }
        }
        return mejor;
    }

    // ------------------------------------------------------------------
    // Round Robin: cola FIFO (LinkedList) y quantum
    // ------------------------------------------------------------------

    private static ResultadoPlanificacion roundRobin(List<ProcesoCPU> originales, int quantum) {
        if (quantum <= 0) {
            throw new IllegalArgumentException("El quantum debe ser mayor que cero.");
        }
        ArrayList<ProcesoCPU> todos = copiarYOrdenar(originales);
        ArrayList<ProcesoCPU> pendientes = new ArrayList<>(todos);
        LinkedList<ProcesoCPU> cola = new LinkedList<>();
        ResultadoPlanificacion resultado = new ResultadoPlanificacion(Algoritmo.ROUND_ROBIN, quantum, todos);

        ProcesoCPU actual = null;
        int usadoDelQuantum = 0;   // unidades que lleva el proceso actual en este turno
        int tiempo = 0;
        int terminados = 0;

        while (terminados < todos.size()) {
            // 1. Primero entran en la cola los que llegan ahora...
            moverLlegadas(pendientes, cola, tiempo);

            // ...y DESPUÉS se reencola el que ha agotado su quantum (regla del enunciado)
            if (actual != null && usadoDelQuantum == quantum) {
                cola.addLast(actual);
                actual = null;
            }

            // 2. Si la CPU está libre, se coge el primero de la cola
            if (actual == null && !cola.isEmpty()) {
                actual = cola.removeFirst();
                usadoDelQuantum = 0;
            }

            // 3. Ejecutar una unidad de tiempo
            if (actual == null) {
                resultado.anotarUnidad(TramoGantt.IDLE, tiempo);
            } else {
                resultado.anotarUnidad(actual.getId(), tiempo);
                actual.ejecutarUnaUnidad(tiempo);
                usadoDelQuantum++;
            }

            // 4. Avanzar el reloj y comprobar si ha terminado
            tiempo++;
            if (actual != null && actual.haTerminado()) {
                terminados++;
                actual = null;
            }
        }
        return resultado;
    }

    // ------------------------------------------------------------------
    // Utilidades comunes
    // ------------------------------------------------------------------

    /**
     * Pasa de "pendientes" a "destino" los procesos que llegan justo en este instante.
     * Como "pendientes" está ordenada, entran por orden de llegada y de ID.
     */
    private static void moverLlegadas(ArrayList<ProcesoCPU> pendientes, List<ProcesoCPU> destino, int tiempo) {
        int i = 0;
        while (i < pendientes.size()) {
            ProcesoCPU p = pendientes.get(i);
            if (p.getLlegada() == tiempo) {
                destino.add(p);
                pendientes.remove(i);
            } else {
                i++;
            }
        }
    }

    /**
     * Copia los procesos (sin simular) y los ordena por llegada y, si empatan, por ID.
     * Se usa una ordenación por inserción sencilla.
     */
    public static ArrayList<ProcesoCPU> copiarYOrdenar(List<ProcesoCPU> originales) {
        ArrayList<ProcesoCPU> ordenados = new ArrayList<>();
        for (ProcesoCPU original : originales) {
            ProcesoCPU copia = original.copiar();
            int posicion = 0;
            while (posicion < ordenados.size() && !vaAntes(copia, ordenados.get(posicion))) {
                posicion++;
            }
            ordenados.add(posicion, copia);
        }
        return ordenados;
    }

    /**
     * Criterio de desempate: true si "a" va antes que "b".
     * Primero el que llegó antes; si llegaron a la vez, el ID menor.
     */
    public static boolean vaAntes(ProcesoCPU a, ProcesoCPU b) {
        if (a.getLlegada() != b.getLlegada()) {
            return a.getLlegada() < b.getLlegada();
        }
        return compararId(a.getId(), b.getId()) < 0;
    }

    /**
     * Compara dos ID de forma que P2 vaya antes que P10: primero el más corto
     * y, si miden lo mismo, por orden alfabético.
     */
    public static int compararId(String id1, String id2) {
        if (id1.length() != id2.length()) {
            return id1.length() - id2.length();
        }
        return id1.compareTo(id2);
    }
}
