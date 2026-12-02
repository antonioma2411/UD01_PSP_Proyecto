package es.ilerna.psp.gmm.planificacion;

import es.ilerna.psp.gmm.util.Teclado;

import java.util.ArrayList;

/**
 * Módulo 07. Simulador de algoritmos de planificación de CPU.
 *
 *  - M7.1 Definición de procesos (a mano o cargando una prueba del banco).
 *  - M7.2 Los 6 algoritmos obligatorios (clase Planificador).
 *  - M7.3 Métricas por proceso y medias (clase ResultadoPlanificacion).
 *  - M7.4 Diagrama de Gantt textual con interrupciones y huecos IDLE.
 *  - M7.5 Comparador de todos los algoritmos sobre los mismos procesos.
 *  - Banco de pruebas 01-08 del enunciado + 09 y 10 propias.
 */
public class SimuladorPlanificacion {

    private static final int MAXIMO_PROCESOS = 15;
    private static final int MAXIMO_QUANTUM = 20;
    private static final int LIMITE_DATO = 9999;

    private static final String LINEA = "====================================================";
    private static final String LINEA_FINA = "----------------------------------------------------";

    /** Procesos actuales. Se conservan al volver al menú principal. */
    private ArrayList<ProcesoCPU> procesos = new ArrayList<>();
    /** De dónde salen los procesos actuales (para mostrarlo en el menú). */
    private String origen = "ninguno";

    private final ArrayList<CasoPrueba> banco = BancoPruebas.crearPruebas();

    /**
     * Menú del módulo. Se repite hasta que el usuario elige volver.
     */
    public void mostrarMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println(LINEA);
            System.out.println(" MODULO 07. SIMULADOR DE PLANIFICACION DE CPU");
            System.out.println(LINEA);
            System.out.println(" Procesos cargados: " + procesos.size() + " (origen: " + origen + ")");
            System.out.println("[1] Introducir procesos a mano (M7.1)");
            System.out.println("[2] Cargar los procesos de una prueba del banco");
            System.out.println("[3] Ver los procesos actuales");
            System.out.println("[4] Ejecutar un algoritmo: Gantt y metricas (M7.2-M7.4)");
            System.out.println("[5] Comparar todos los algoritmos (M7.5)");
            System.out.println("[6] Banco de pruebas: ejecutar una prueba (01-10)");
            System.out.println("[7] Banco de pruebas: comprobar todas con el calculo a mano");
            System.out.println("[0] Volver al menu principal");
            System.out.println();

            opcion = Teclado.leerEntero("Seleccione una opcion: ", 0, 7);
            System.out.println();

            switch (opcion) {
                case 1:
                    introducirProcesos();
                    break;
                case 2:
                    cargarDesdeBanco();
                    break;
                case 3:
                    mostrarProcesos();
                    break;
                case 4:
                    if (hayProcesos()) {
                        ejecutarUnAlgoritmo();
                    }
                    break;
                case 5:
                    if (hayProcesos()) {
                        int quantum = Teclado.leerEntero("Quantum para Round Robin (1-" + MAXIMO_QUANTUM + "): ", 1, MAXIMO_QUANTUM);
                        System.out.println();
                        compararTodos(procesos, quantum);
                    }
                    break;
                case 6:
                    ejecutarPruebaDelBanco();
                    break;
                case 7:
                    comprobarTodoElBanco();
                    break;
                case 0:
                    System.out.println("Volviendo al menu principal...");
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }

            if (opcion != 0) {
                Teclado.pausar();
            }
        }
    }

    // ------------------------------------------------------------------
    // M7.1 Definición de procesos
    // ------------------------------------------------------------------

    /**
     * Pide los procesos uno a uno. Si un dato no es válido, ProcesoCPU lanza
     * una excepción con el motivo y se vuelve a pedir ese proceso.
     */
    private void introducirProcesos() {
        System.out.println("Introduzca los procesos. Reglas:");
        System.out.println(" - Llegada >= 0, rafaga > 0.");
        System.out.println(" - Prioridad: 1 es la MAS ALTA. Si no la necesita, ponga 1 a todos.");
        System.out.println();
        int cantidad = Teclado.leerEntero("Numero de procesos (1-" + MAXIMO_PROCESOS + "): ", 1, MAXIMO_PROCESOS);

        ArrayList<ProcesoCPU> nuevos = new ArrayList<>();
        int i = 0;
        while (i < cantidad) {
            System.out.println();
            System.out.println("--- Proceso " + (i + 1) + " de " + cantidad + " ---");
            String id = Teclado.leerTexto("ID (ENTER = P" + (i + 1) + "): ");
            if (id.isEmpty()) {
                id = "P" + (i + 1);
            }
            if (buscarId(nuevos, id)) {
                System.out.println("  [!] Ya existe un proceso con el ID " + id + ". El ID debe ser unico.");
                continue;
            }
            int llegada = Teclado.leerEntero("Tiempo de llegada: ", -LIMITE_DATO, LIMITE_DATO);
            int rafaga = Teclado.leerEntero("Rafaga de CPU: ", -LIMITE_DATO, LIMITE_DATO);
            int prioridad = Teclado.leerEntero("Prioridad (1 = la mas alta): ", -LIMITE_DATO, LIMITE_DATO);
            try {
                nuevos.add(new ProcesoCPU(id, llegada, rafaga, prioridad));
                i++;
            } catch (IllegalArgumentException e) {
                System.out.println("  [!] " + e.getMessage() + " Vuelva a introducir este proceso.");
            }
        }
        procesos = nuevos;
        origen = "introducidos a mano";
        System.out.println();
        mostrarProcesos();
    }

    private boolean buscarId(ArrayList<ProcesoCPU> lista, String id) {
        for (ProcesoCPU p : lista) {
            if (p.getId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    private void cargarDesdeBanco() {
        CasoPrueba caso = elegirPrueba();
        procesos = new ArrayList<>();
        for (ProcesoCPU p : caso.getProcesos()) {
            procesos.add(p.copiar());
        }
        origen = "prueba " + caso.getCodigo();
        System.out.println();
        mostrarProcesos();
    }

    private void mostrarProcesos() {
        if (procesos.isEmpty()) {
            System.out.println("No hay procesos cargados. Use la opcion 1 o la 2.");
            return;
        }
        System.out.println("Procesos actuales (" + origen + "):");
        System.out.println(String.format("  %-6s %8s %7s %10s", "ID", "Llegada", "Rafaga", "Prioridad"));
        for (ProcesoCPU p : procesos) {
            System.out.println(String.format("  %-6s %8d %7d %10d", p.getId(), p.getLlegada(), p.getRafaga(), p.getPrioridad()));
        }
    }

    private boolean hayProcesos() {
        if (procesos.isEmpty()) {
            System.out.println("[!] Primero cargue procesos (opcion 1 o 2).");
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------
    // M7.2 - M7.4 Ejecutar un algoritmo
    // ------------------------------------------------------------------

    private void ejecutarUnAlgoritmo() {
        Algoritmo[] algoritmos = Algoritmo.values();
        System.out.println("Algoritmos disponibles:");
        for (int i = 0; i < algoritmos.length; i++) {
            String tipo = algoritmos[i].esExpropiativo() ? "expropiativo" : "no expropiativo";
            System.out.println("[" + (i + 1) + "] " + algoritmos[i].getNombre() + " (" + tipo + ")");
        }
        int numero = Teclado.leerEntero("Elija algoritmo (1-" + algoritmos.length + "): ", 1, algoritmos.length);
        Algoritmo algoritmo = algoritmos[numero - 1];

        int quantum = 0;
        if (algoritmo == Algoritmo.ROUND_ROBIN) {
            quantum = Teclado.leerEntero("Quantum (1-" + MAXIMO_QUANTUM + "): ", 1, MAXIMO_QUANTUM);
        }
        System.out.println();

        ResultadoPlanificacion resultado = Planificador.ejecutar(algoritmo, procesos, quantum);
        System.out.println(LINEA_FINA);
        resultado.mostrarCompleto();
    }

    // ------------------------------------------------------------------
    // M7.5 Comparador
    // ------------------------------------------------------------------

    /**
     * Ejecuta los 6 algoritmos sobre los mismos procesos y muestra la tabla y los comentarios.
     */
    public static void compararTodos(ArrayList<ProcesoCPU> lista, int quantum) {
        ArrayList<ResultadoPlanificacion> resultados = new ArrayList<>();
        for (Algoritmo algoritmo : Algoritmo.values()) {
            resultados.add(Planificador.ejecutar(algoritmo, lista, quantum));
        }

        System.out.println("COMPARADOR DE ALGORITMOS (mismos procesos para todos)");
        System.out.println();
        for (ResultadoPlanificacion r : resultados) {
            System.out.println(String.format("  %-32s %s", r.getNombreAlgoritmo(), r.getGanttCompacto()));
        }
        System.out.println();
        mostrarTablaComparativa(resultados);
        System.out.println();
        mostrarComentarios(resultados, lista);
    }

    /**
     * Tabla con las medias y los cambios de proceso de cada resultado.
     */
    public static void mostrarTablaComparativa(ArrayList<ResultadoPlanificacion> resultados) {
        System.out.println(String.format("  %-32s %8s %8s %10s %8s", "Algoritmo", "Espera", "Retorno", "Respuesta", "Cambios"));
        System.out.println("  " + "-".repeat(70));
        for (ResultadoPlanificacion r : resultados) {
            System.out.println(String.format("  %-32s %8.2f %8.2f %10.2f %8d",
                    r.getNombreAlgoritmo(), r.getMediaEspera(), r.getMediaRetorno(),
                    r.getMediaRespuesta(), r.getCambiosContexto()));
        }
        System.out.println("  (Espera, Retorno y Respuesta son medias; Cambios = cambios de proceso en la CPU)");
    }

    /**
     * Comentarios equilibrados: qué algoritmo sale mejor en cada métrica CON ESTOS
     * DATOS y qué ventajas e inconvenientes tiene cada estrategia en general.
     */
    private static void mostrarComentarios(ArrayList<ResultadoPlanificacion> resultados, ArrayList<ProcesoCPU> lista) {
        System.out.println("Comentarios:");
        System.out.println("  Con ESTOS procesos:");
        System.out.println("   - Menor espera media:    " + mejoresEn(resultados, 1));
        System.out.println("   - Menor retorno medio:   " + mejoresEn(resultados, 2));
        System.out.println("   - Menor respuesta media: " + mejoresEn(resultados, 3));
        System.out.println("   - Menos cambios de proceso: " + mejoresEn(resultados, 4));
        if (todasLasPrioridadesIguales(lista)) {
            System.out.println("   - Todos los procesos tienen la misma prioridad: los dos algoritmos de");
            System.out.println("     prioridades desempatan por llegada y se comportan igual que FCFS.");
        }
        System.out.println();
        System.out.println("  Ventajas e inconvenientes:");
        System.out.println("   - FCFS: muy simple y con pocos cambios, pero un proceso largo al principio");
        System.out.println("     hace esperar a todos los demas (efecto convoy).");
        System.out.println("   - SJF: reduce la espera media, pero hay que conocer la rafaga de antemano");
        System.out.println("     (en un SO real se estima) y los procesos largos pueden esperar mucho.");
        System.out.println("   - SRTF: suele dar la menor espera media, a cambio de mas cambios de proceso");
        System.out.println("     (cada cambio tiene un coste real) y posible inanicion de los largos.");
        System.out.println("   - Round Robin: reparto justo y buena primera respuesta (sistemas interactivos),");
        System.out.println("     pero mas cambios y mayor retorno; depende mucho del quantum elegido.");
        System.out.println("   - Prioridades: atienden antes lo importante, pero los de prioridad baja pueden");
        System.out.println("     quedarse sin CPU (inanicion; se soluciona con envejecimiento).");
        System.out.println();
        System.out.println("  Conclusion: ningun algoritmo es el mejor en todos los escenarios. La eleccion");
        System.out.println("  depende de lo que se quiera priorizar: rendimiento, interactividad o justicia.");
    }

    /**
     * Devuelve los nombres de los algoritmos con el valor más bajo en una métrica
     * (puede haber empate).
     *
     * @param metrica 1 = espera, 2 = retorno, 3 = respuesta, 4 = cambios
     */
    private static String mejoresEn(ArrayList<ResultadoPlanificacion> resultados, int metrica) {
        double minimo = Double.MAX_VALUE;
        for (ResultadoPlanificacion r : resultados) {
            minimo = Math.min(minimo, valorMetrica(r, metrica));
        }
        StringBuilder sb = new StringBuilder();
        for (ResultadoPlanificacion r : resultados) {
            // Las medias se comparan con un margen pequeño por los decimales
            if (Math.abs(valorMetrica(r, metrica) - minimo) < 0.0001) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(r.getNombreAlgoritmo());
            }
        }
        if (metrica == 4) {
            return sb + " (" + (int) minimo + ")";
        }
        return sb + String.format(" (%.2f)", minimo);
    }

    private static double valorMetrica(ResultadoPlanificacion r, int metrica) {
        switch (metrica) {
            case 1:
                return r.getMediaEspera();
            case 2:
                return r.getMediaRetorno();
            case 3:
                return r.getMediaRespuesta();
            default:
                return r.getCambiosContexto();
        }
    }

    private static boolean todasLasPrioridadesIguales(ArrayList<ProcesoCPU> lista) {
        for (ProcesoCPU p : lista) {
            if (p.getPrioridad() != lista.get(0).getPrioridad()) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Banco de pruebas
    // ------------------------------------------------------------------

    private CasoPrueba elegirPrueba() {
        System.out.println("Banco de pruebas (formato: ID(llegada, rafaga) o ID(llegada, rafaga, prioridad)):");
        for (int i = 0; i < banco.size(); i++) {
            CasoPrueba c = banco.get(i);
            System.out.println(" [" + (i + 1) + "] " + c.getCodigo() + " " + c.getTitulo());
            System.out.println("      " + c.getDatosTexto());
        }
        int numero = Teclado.leerEntero("Elija prueba (1-" + banco.size() + "): ", 1, banco.size());
        return banco.get(numero - 1);
    }

    /**
     * Ejecuta una prueba: Gantt, métricas y contraste con el cálculo a mano.
     */
    private void ejecutarPruebaDelBanco() {
        CasoPrueba caso = elegirPrueba();
        System.out.println();
        System.out.println(LINEA);
        System.out.println(" PRUEBA " + caso.getCodigo() + " - " + caso.getTitulo());
        System.out.println(LINEA);
        System.out.println(" Datos:    " + caso.getDatosTexto());
        System.out.println(" Objetivo: " + caso.getObjetivo());

        ArrayList<ResultadoPlanificacion> resultados = new ArrayList<>();
        for (EjecucionEsperada esperada : caso.getEjecuciones()) {
            ResultadoPlanificacion r = Planificador.ejecutar(esperada.getAlgoritmo(), caso.getProcesos(), esperada.getQuantum());
            resultados.add(r);
            System.out.println();
            System.out.println(LINEA_FINA);
            r.mostrarCompleto();
            System.out.println();
            mostrarContraste(esperada, r, caso.getProcesos().size());
        }

        if (resultados.size() > 1) {
            System.out.println();
            System.out.println(LINEA_FINA);
            System.out.println("Comparacion de los algoritmos de esta prueba:");
            mostrarTablaComparativa(resultados);
        }
    }

    private void mostrarContraste(EjecucionEsperada e, ResultadoPlanificacion r, int n) {
        System.out.println("  Contraste con el calculo a mano:");
        System.out.println("   Gantt a mano:     " + e.getGanttEsperado());
        System.out.println("   Gantt simulador:  " + r.getGanttCompacto());
        System.out.println(String.format("   A mano:     retorno %d/%d=%.2f  espera %d/%d=%.2f  respuesta %d/%d=%.2f",
                e.getTotalRetorno(), n, (double) e.getTotalRetorno() / n,
                e.getTotalEspera(), n, (double) e.getTotalEspera() / n,
                e.getTotalRespuesta(), n, (double) e.getTotalRespuesta() / n));
        System.out.println(String.format("   Simulador:  retorno %d/%d=%.2f  espera %d/%d=%.2f  respuesta %d/%d=%.2f",
                r.getTotalRetorno(), n, r.getMediaRetorno(),
                r.getTotalEspera(), n, r.getMediaEspera(),
                r.getTotalRespuesta(), n, r.getMediaRespuesta()));
        System.out.println("   Resultado: " + (e.coincideCon(r) ? "COINCIDE" : "NO COINCIDE (revisar reglas de desempate)"));
    }

    /**
     * Ejecuta todas las pruebas del banco y muestra un resumen OK / FALLO.
     */
    private void comprobarTodoElBanco() {
        System.out.println("Comprobacion del banco de pruebas (medias: espera / retorno / respuesta)");
        System.out.println();
        System.out.println(String.format("  %-6s %-32s %-24s %s", "Prueba", "Algoritmo", "Simulador", "Calculo a mano"));
        int correctas = 0;
        int total = 0;
        for (CasoPrueba caso : banco) {
            int n = caso.getProcesos().size();
            for (EjecucionEsperada e : caso.getEjecuciones()) {
                ResultadoPlanificacion r = Planificador.ejecutar(e.getAlgoritmo(), caso.getProcesos(), e.getQuantum());
                boolean ok = e.coincideCon(r);
                total++;
                if (ok) {
                    correctas++;
                }
                String simulado = String.format("%.2f / %.2f / %.2f", r.getMediaEspera(), r.getMediaRetorno(), r.getMediaRespuesta());
                System.out.println(String.format("  %-6s %-32s %-24s %s", caso.getCodigo(), r.getNombreAlgoritmo(), simulado,
                        ok ? "OK" : "FALLO"));
            }
        }
        System.out.println();
        System.out.println("  Ejecuciones correctas: " + correctas + " de " + total);
    }
}
