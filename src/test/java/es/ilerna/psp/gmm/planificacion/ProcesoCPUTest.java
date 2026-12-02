package es.ilerna.psp.gmm.planificacion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Validaciones de ProcesoCPU (M7.1).
 */
class ProcesoCPUTest {

    @Test
    void llegadaNegativaNoSePermite() {
        assertThrows(IllegalArgumentException.class, () -> new ProcesoCPU("P1", -1, 3));
    }

    @Test
    void rafagaCeroONegativaNoSePermite() {
        assertThrows(IllegalArgumentException.class, () -> new ProcesoCPU("P1", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new ProcesoCPU("P1", 0, -2));
    }

    @Test
    void prioridadMenorQueUnoNoSePermite() {
        assertThrows(IllegalArgumentException.class, () -> new ProcesoCPU("P1", 0, 3, 0));
    }

    @Test
    void idVacioNoSePermite() {
        assertThrows(IllegalArgumentException.class, () -> new ProcesoCPU("  ", 0, 3));
    }

    @Test
    void sinPrioridadSeUsaLaPorDefecto() {
        assertEquals(ProcesoCPU.PRIORIDAD_POR_DEFECTO, new ProcesoCPU("P1", 0, 3).getPrioridad());
    }

    @Test
    void ejecutarUnidadesActualizaRestantePrimeraEjecucionYFin() {
        ProcesoCPU p = new ProcesoCPU("P1", 1, 2);
        p.ejecutarUnaUnidad(3);
        assertEquals(1, p.getRestante());
        assertEquals(3, p.getPrimeraEjecucion());
        assertFalse(p.haTerminado());

        p.ejecutarUnaUnidad(5);
        assertTrue(p.haTerminado());
        assertEquals(3, p.getPrimeraEjecucion());   // la primera ejecución no cambia
        assertEquals(6, p.getFinalizacion());
        assertEquals(5, p.getRetorno());             // 6 - 1
        assertEquals(3, p.getEspera());              // 5 - 2
        assertEquals(2, p.getRespuesta());           // 3 - 1
    }
}
