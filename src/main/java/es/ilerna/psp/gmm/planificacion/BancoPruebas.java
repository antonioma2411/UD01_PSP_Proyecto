package es.ilerna.psp.gmm.planificacion;

import java.util.ArrayList;

/**
 * Banco de pruebas del Módulo 07.
 *
 *  - Pruebas 01 a 08: las del enunciado, con los mismos datos.
 *  - Prueba 09 (propia): CPU inactiva al principio y en medio (huecos IDLE).
 *  - Prueba 10 (propia): cuatro procesos que llegan a la vez en el instante 0.
 *
 * Cada prueba guarda el Gantt y las sumas de retorno, espera y respuesta
 * calculados A MANO, para contrastarlos con lo que calcula el simulador.
 * Si en una prueba no hay prioridades, todos los procesos tienen prioridad 1.
 */
public class BancoPruebas {

    public static ArrayList<CasoPrueba> crearPruebas() {
        ArrayList<CasoPrueba> pruebas = new ArrayList<>();
        CasoPrueba c;

        // ---------------- 01 FCFS ----------------
        c = new CasoPrueba("01", "FCFS", "Calcular Gantt, esperas y retornos", false);
        c.agregarProceso(new ProcesoCPU("P1", 0, 4));
        c.agregarProceso(new ProcesoCPU("P2", 1, 3));
        c.agregarProceso(new ProcesoCPU("P3", 2, 2));
        c.agregarProceso(new ProcesoCPU("P4", 3, 1));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.FCFS, 0,
                "P1[0-4] P2[4-7] P3[7-9] P4[9-10]", 24, 14, 14));
        pruebas.add(c);

        // ---------------- 02 SJF (y FCFS para comparar) ----------------
        c = new CasoPrueba("02", "SJF", "Comparar espera media con FCFS", false);
        c.agregarProceso(new ProcesoCPU("P1", 0, 7));
        c.agregarProceso(new ProcesoCPU("P2", 2, 4));
        c.agregarProceso(new ProcesoCPU("P3", 4, 1));
        c.agregarProceso(new ProcesoCPU("P4", 5, 4));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.SJF, 0,
                "P1[0-7] P3[7-8] P2[8-12] P4[12-16]", 32, 16, 16));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.FCFS, 0,
                "P1[0-7] P2[7-11] P3[11-12] P4[12-16]", 35, 19, 19));
        pruebas.add(c);

        // ---------------- 03 RR q=2 ----------------
        c = new CasoPrueba("03", "RR, q=2", "Comprobar los turnos y la espera media", false);
        c.agregarProceso(new ProcesoCPU("P1", 0, 5));
        c.agregarProceso(new ProcesoCPU("P2", 1, 4));
        c.agregarProceso(new ProcesoCPU("P3", 2, 2));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.ROUND_ROBIN, 2,
                "P1[0-2] P2[2-4] P3[4-6] P1[6-8] P2[8-10] P1[10-11]", 24, 13, 3));
        pruebas.add(c);

        // ---------------- 04 Prioridades sin expropiación ----------------
        c = new CasoPrueba("04", "Prioridades sin expropiacion", "Comprobar el orden de ejecucion", true);
        c.agregarProceso(new ProcesoCPU("P1", 0, 4, 3));
        c.agregarProceso(new ProcesoCPU("P2", 1, 3, 1));
        c.agregarProceso(new ProcesoCPU("P3", 2, 1, 4));
        c.agregarProceso(new ProcesoCPU("P4", 3, 2, 2));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.PRIORIDAD_SIN_EXPROPIACION, 0,
                "P1[0-4] P2[4-7] P4[7-9] P3[9-10]", 24, 14, 14));
        pruebas.add(c);

        // ---------------- 05 Prioridades con expropiación ----------------
        c = new CasoPrueba("05", "Prioridades con expropiacion", "Verificar las interrupciones", true);
        c.agregarProceso(new ProcesoCPU("P1", 0, 7, 3));
        c.agregarProceso(new ProcesoCPU("P2", 2, 4, 1));
        c.agregarProceso(new ProcesoCPU("P3", 4, 3, 2));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.PRIORIDAD_CON_EXPROPIACION, 0,
                "P1[0-2] P2[2-6] P3[6-9] P1[9-14]", 23, 9, 2));
        pruebas.add(c);

        // ---------------- 06 RR q=3 ----------------
        c = new CasoPrueba("06", "RR, q=3", "Calcular Gantt y tiempos de espera", false);
        c.agregarProceso(new ProcesoCPU("P1", 0, 9));
        c.agregarProceso(new ProcesoCPU("P2", 1, 5));
        c.agregarProceso(new ProcesoCPU("P3", 2, 3));
        c.agregarProceso(new ProcesoCPU("P4", 3, 5));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.ROUND_ROBIN, 3,
                "P1[0-3] P2[3-6] P3[6-9] P4[9-12] P1[12-15] P2[15-17] P4[17-19] P1[19-22]", 61, 39, 12));
        pruebas.add(c);

        // ---------------- 07 FCFS frente a SJF ----------------
        c = new CasoPrueba("07", "FCFS frente a SJF", "Analizar las llegadas tardias", false);
        c.agregarProceso(new ProcesoCPU("P1", 0, 6));
        c.agregarProceso(new ProcesoCPU("P2", 5, 2));
        c.agregarProceso(new ProcesoCPU("P3", 6, 1));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.FCFS, 0,
                "P1[0-6] P2[6-8] P3[8-9]", 12, 3, 3));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.SJF, 0,
                "P1[0-6] P3[6-7] P2[7-9]", 11, 2, 2));
        pruebas.add(c);

        // ---------------- 08 SRTF ----------------
        c = new CasoPrueba("08", "SRTF", "Analizar las interrupciones y el tiempo medio de espera", false);
        c.agregarProceso(new ProcesoCPU("P1", 0, 10));
        c.agregarProceso(new ProcesoCPU("P2", 1, 4));
        c.agregarProceso(new ProcesoCPU("P3", 2, 2));
        c.agregarProceso(new ProcesoCPU("P4", 6, 1));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.SRTF, 0,
                "P1[0-1] P2[1-2] P3[2-4] P2[4-7] P4[7-8] P1[8-17]", 27, 10, 1));
        pruebas.add(c);

        // ---------------- 09 PROPIA: CPU inactiva ----------------
        c = new CasoPrueba("09", "Propia: FCFS y RR q=2 con CPU inactiva",
                "Comprobar los huecos IDLE (nadie llega en 0 y hay un hueco de 7 a 10)", false);
        c.agregarProceso(new ProcesoCPU("P1", 2, 3));
        c.agregarProceso(new ProcesoCPU("P2", 3, 2));
        c.agregarProceso(new ProcesoCPU("P3", 10, 2));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.FCFS, 0,
                "IDLE[0-2] P1[2-5] P2[5-7] IDLE[7-10] P3[10-12]", 9, 2, 2));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.ROUND_ROBIN, 2,
                "IDLE[0-2] P1[2-4] P2[4-6] P1[6-7] IDLE[7-10] P3[10-12]", 10, 3, 1));
        pruebas.add(c);

        // ---------------- 10 PROPIA: llegadas simultáneas ----------------
        // Se introducen desordenados a propósito: el desempate por ID los ordena.
        c = new CasoPrueba("10", "Propia: llegadas simultaneas en t=0",
                "Comprobar el desempate por ID (empates de rafaga P2-P3 y de prioridad P1-P3)", true);
        c.agregarProceso(new ProcesoCPU("P3", 0, 3, 2));
        c.agregarProceso(new ProcesoCPU("P1", 0, 5, 2));
        c.agregarProceso(new ProcesoCPU("P4", 0, 2, 3));
        c.agregarProceso(new ProcesoCPU("P2", 0, 3, 1));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.FCFS, 0,
                "P1[0-5] P2[5-8] P3[8-11] P4[11-13]", 37, 24, 24));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.SJF, 0,
                "P4[0-2] P2[2-5] P3[5-8] P1[8-13]", 28, 15, 15));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.ROUND_ROBIN, 2,
                "P1[0-2] P2[2-4] P3[4-6] P4[6-8] P1[8-10] P2[10-11] P3[11-12] P1[12-13]", 44, 31, 12));
        c.agregarEjecucion(new EjecucionEsperada(Algoritmo.PRIORIDAD_SIN_EXPROPIACION, 0,
                "P2[0-3] P1[3-8] P3[8-11] P4[11-13]", 35, 22, 22));
        pruebas.add(c);

        return pruebas;
    }
}
