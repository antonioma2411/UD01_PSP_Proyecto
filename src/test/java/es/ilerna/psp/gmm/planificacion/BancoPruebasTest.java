package es.ilerna.psp.gmm.planificacion;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprueba que todas las pruebas del banco (01-10) coinciden con su cálculo a mano.
 */
class BancoPruebasTest {

    @Test
    void elBancoTieneLasDiezPruebas() {
        assertEquals(10, BancoPruebas.crearPruebas().size());
    }

    @Test
    void todasLasPruebasCoincidenConElCalculoAMano() {
        ArrayList<CasoPrueba> pruebas = BancoPruebas.crearPruebas();
        for (CasoPrueba caso : pruebas) {
            for (EjecucionEsperada e : caso.getEjecuciones()) {
                ResultadoPlanificacion r = Planificador.ejecutar(e.getAlgoritmo(), caso.getProcesos(), e.getQuantum());
                assertTrue(e.coincideCon(r), "Prueba " + caso.getCodigo() + " " + r.getNombreAlgoritmo()
                        + ": se obtuvo " + r.getGanttCompacto());
            }
        }
    }
}
