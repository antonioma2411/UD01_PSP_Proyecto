package es.ilerna.psp.gmm.planificacion;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Comprueba que las cuentas de las pruebas 01 a 08 del enunciado salen exactas.
 * Los valores esperados están calculados a mano (ver Apuntes del día 4).
 */
class PlanificadorTest {

    /** Margen para comparar medias con decimales (por ejemplo 13/3). */
    private static final double MARGEN = 0.001;

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private static ArrayList<ProcesoCPU> lista(ProcesoCPU... procesos) {
        ArrayList<ProcesoCPU> l = new ArrayList<>();
        for (ProcesoCPU p : procesos) {
            l.add(p);
        }
        return l;
    }

    /** Comprueba fin, retorno, espera y primera respuesta de un proceso. */
    private static void comprobar(ResultadoPlanificacion r, String id, int fin, int retorno, int espera, int respuesta) {
        ProcesoCPU p = r.getProceso(id);
        assertEquals(fin, p.getFinalizacion(), id + " fin");
        assertEquals(retorno, p.getRetorno(), id + " retorno");
        assertEquals(espera, p.getEspera(), id + " espera");
        assertEquals(respuesta, p.getRespuesta(), id + " respuesta");
    }

    private static void comprobarMedias(ResultadoPlanificacion r, double retorno, double espera, double respuesta) {
        assertEquals(retorno, r.getMediaRetorno(), MARGEN, "media retorno");
        assertEquals(espera, r.getMediaEspera(), MARGEN, "media espera");
        assertEquals(respuesta, r.getMediaRespuesta(), MARGEN, "media respuesta");
    }

    // ------------------------------------------------------------------
    // Pruebas 01 a 08
    // ------------------------------------------------------------------

    @Test
    void prueba01Fcfs() {
        ResultadoPlanificacion r = Planificador.ejecutar(Algoritmo.FCFS, lista(
                new ProcesoCPU("P1", 0, 4), new ProcesoCPU("P2", 1, 3),
                new ProcesoCPU("P3", 2, 2), new ProcesoCPU("P4", 3, 1)), 0);

        assertEquals("P1[0-4] P2[4-7] P3[7-9] P4[9-10]", r.getGanttCompacto());
        comprobar(r, "P1", 4, 4, 0, 0);
        comprobar(r, "P2", 7, 6, 3, 3);
        comprobar(r, "P3", 9, 7, 5, 5);
        comprobar(r, "P4", 10, 7, 6, 6);
        comprobarMedias(r, 6.0, 3.5, 3.5);
        assertEquals(3, r.getCambiosContexto());
    }

    @Test
    void prueba02SjfFrenteAFcfs() {
        ArrayList<ProcesoCPU> procesos = lista(
                new ProcesoCPU("P1", 0, 7), new ProcesoCPU("P2", 2, 4),
                new ProcesoCPU("P3", 4, 1), new ProcesoCPU("P4", 5, 4));
        ResultadoPlanificacion sjf = Planificador.ejecutar(Algoritmo.SJF, procesos, 0);

        assertEquals("P1[0-7] P3[7-8] P2[8-12] P4[12-16]", sjf.getGanttCompacto());
        comprobar(sjf, "P1", 7, 7, 0, 0);
        comprobar(sjf, "P2", 12, 10, 6, 6);
        comprobar(sjf, "P3", 8, 4, 3, 3);
        comprobar(sjf, "P4", 16, 11, 7, 7);
        comprobarMedias(sjf, 8.0, 4.0, 4.0);

        // Con FCFS la espera media es peor: 19/4 = 4.75
        ResultadoPlanificacion fcfs = Planificador.ejecutar(Algoritmo.FCFS, procesos, 0);
        assertEquals(4.75, fcfs.getMediaEspera(), MARGEN);
    }

    @Test
    void prueba03RoundRobinQuantum2() {
        ResultadoPlanificacion r = Planificador.ejecutar(Algoritmo.ROUND_ROBIN, lista(
                new ProcesoCPU("P1", 0, 5), new ProcesoCPU("P2", 1, 4),
                new ProcesoCPU("P3", 2, 2)), 2);

        // En t=2 llega P3 y se encola ANTES que P1, que acaba de agotar su quantum
        assertEquals("P1[0-2] P2[2-4] P3[4-6] P1[6-8] P2[8-10] P1[10-11]", r.getGanttCompacto());
        comprobar(r, "P1", 11, 11, 6, 0);
        comprobar(r, "P2", 10, 9, 5, 1);
        comprobar(r, "P3", 6, 4, 2, 2);
        comprobarMedias(r, 8.0, 13.0 / 3, 1.0);
        assertEquals(5, r.getCambiosContexto());
    }

    @Test
    void prueba04PrioridadesSinExpropiacion() {
        ResultadoPlanificacion r = Planificador.ejecutar(Algoritmo.PRIORIDAD_SIN_EXPROPIACION, lista(
                new ProcesoCPU("P1", 0, 4, 3), new ProcesoCPU("P2", 1, 3, 1),
                new ProcesoCPU("P3", 2, 1, 4), new ProcesoCPU("P4", 3, 2, 2)), 0);

        assertEquals("P1[0-4] P2[4-7] P4[7-9] P3[9-10]", r.getGanttCompacto());
        comprobar(r, "P1", 4, 4, 0, 0);
        comprobar(r, "P2", 7, 6, 3, 3);
        comprobar(r, "P3", 10, 8, 7, 7);
        comprobar(r, "P4", 9, 6, 4, 4);
        comprobarMedias(r, 6.0, 3.5, 3.5);
    }

    @Test
    void prueba05PrioridadesConExpropiacion() {
        ResultadoPlanificacion r = Planificador.ejecutar(Algoritmo.PRIORIDAD_CON_EXPROPIACION, lista(
                new ProcesoCPU("P1", 0, 7, 3), new ProcesoCPU("P2", 2, 4, 1),
                new ProcesoCPU("P3", 4, 3, 2)), 0);

        // P2 (prioridad 1) interrumpe a P1 en t=2; P3 (prioridad 2) NO interrumpe a P2
        assertEquals("P1[0-2] P2[2-6] P3[6-9] P1[9-14]", r.getGanttCompacto());
        comprobar(r, "P1", 14, 14, 7, 0);
        comprobar(r, "P2", 6, 4, 0, 0);
        comprobar(r, "P3", 9, 5, 2, 2);
        comprobarMedias(r, 23.0 / 3, 3.0, 2.0 / 3);
    }

    @Test
    void prueba06RoundRobinQuantum3() {
        ResultadoPlanificacion r = Planificador.ejecutar(Algoritmo.ROUND_ROBIN, lista(
                new ProcesoCPU("P1", 0, 9), new ProcesoCPU("P2", 1, 5),
                new ProcesoCPU("P3", 2, 3), new ProcesoCPU("P4", 3, 5)), 3);

        // En t=3 llega P4 justo cuando P1 agota el quantum: P4 entra en la cola antes que P1
        assertEquals("P1[0-3] P2[3-6] P3[6-9] P4[9-12] P1[12-15] P2[15-17] P4[17-19] P1[19-22]",
                r.getGanttCompacto());
        comprobar(r, "P1", 22, 22, 13, 0);
        comprobar(r, "P2", 17, 16, 11, 2);
        comprobar(r, "P3", 9, 7, 4, 4);
        comprobar(r, "P4", 19, 16, 11, 6);
        comprobarMedias(r, 15.25, 9.75, 3.0);
        assertEquals(7, r.getCambiosContexto());
    }

    @Test
    void prueba07FcfsFrenteASjf() {
        ArrayList<ProcesoCPU> procesos = lista(
                new ProcesoCPU("P1", 0, 6), new ProcesoCPU("P2", 5, 2), new ProcesoCPU("P3", 6, 1));

        ResultadoPlanificacion fcfs = Planificador.ejecutar(Algoritmo.FCFS, procesos, 0);
        assertEquals("P1[0-6] P2[6-8] P3[8-9]", fcfs.getGanttCompacto());
        comprobar(fcfs, "P1", 6, 6, 0, 0);
        comprobar(fcfs, "P2", 8, 3, 1, 1);
        comprobar(fcfs, "P3", 9, 3, 2, 2);
        comprobarMedias(fcfs, 4.0, 1.0, 1.0);

        ResultadoPlanificacion sjf = Planificador.ejecutar(Algoritmo.SJF, procesos, 0);
        assertEquals("P1[0-6] P3[6-7] P2[7-9]", sjf.getGanttCompacto());
        comprobar(sjf, "P1", 6, 6, 0, 0);
        comprobar(sjf, "P2", 9, 4, 2, 2);
        comprobar(sjf, "P3", 7, 1, 0, 0);
        comprobarMedias(sjf, 11.0 / 3, 2.0 / 3, 2.0 / 3);
    }

    @Test
    void prueba08Srtf() {
        ResultadoPlanificacion r = Planificador.ejecutar(Algoritmo.SRTF, lista(
                new ProcesoCPU("P1", 0, 10), new ProcesoCPU("P2", 1, 4),
                new ProcesoCPU("P3", 2, 2), new ProcesoCPU("P4", 6, 1)), 0);

        // En t=6 llega P4 (1) y a P2 le queda 1: empate, P2 sigue (no se expropia por empate)
        assertEquals("P1[0-1] P2[1-2] P3[2-4] P2[4-7] P4[7-8] P1[8-17]", r.getGanttCompacto());
        comprobar(r, "P1", 17, 17, 7, 0);
        comprobar(r, "P2", 7, 6, 2, 0);
        comprobar(r, "P3", 4, 2, 0, 0);
        comprobar(r, "P4", 8, 2, 1, 1);
        comprobarMedias(r, 6.75, 2.5, 0.25);
        assertEquals(5, r.getCambiosContexto());
    }

    // ------------------------------------------------------------------
    // Otros comportamientos
    // ------------------------------------------------------------------

    @Test
    void cpuInactivaApareceComoIdle() {
        ResultadoPlanificacion r = Planificador.ejecutar(Algoritmo.FCFS, lista(
                new ProcesoCPU("P1", 2, 3), new ProcesoCPU("P2", 3, 2), new ProcesoCPU("P3", 10, 2)), 0);

        assertEquals("IDLE[0-2] P1[2-5] P2[5-7] IDLE[7-10] P3[10-12]", r.getGanttCompacto());
        assertEquals(5, r.getTiempoInactivo());
    }

    @Test
    void simularNoModificaLosProcesosOriginales() {
        ArrayList<ProcesoCPU> procesos = lista(new ProcesoCPU("P1", 0, 4));
        Planificador.ejecutar(Algoritmo.FCFS, procesos, 0);

        assertEquals(4, procesos.get(0).getRestante());
        assertEquals(ProcesoCPU.SIN_VALOR, procesos.get(0).getFinalizacion());
    }

    @Test
    void desempatePorIdOrdenaP2AntesQueP10() {
        ResultadoPlanificacion r = Planificador.ejecutar(Algoritmo.FCFS, lista(
                new ProcesoCPU("P10", 0, 1), new ProcesoCPU("P2", 0, 1)), 0);

        assertEquals("P2[0-1] P10[1-2]", r.getGanttCompacto());
    }
}
