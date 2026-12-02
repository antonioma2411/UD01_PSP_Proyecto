# GMM-Java · Gestor Multiproceso Multiplataforma

Proyecto de la UD01 de Programación de Servicios y Procesos (2º DAM, ILERNA).

Aplicación de consola en Java que agrupa en un menú las operaciones de creación,
comunicación, supervisión y planificación de procesos. Funciona en Windows y Linux
sin modificar el código fuente.

## Requisitos

- Java 17 o superior (JDK)
- Maven 3.x

## Compilación

```bash
mvn compile
```

## Ejecución

Tras compilar, desde la carpeta del proyecto:

```bash
java -cp target/classes es.ilerna.psp.gmm.Main
```

## Tests

Tests de JUnit 5 del Módulo 07 (cuentas exactas de las pruebas 01-08 del banco,
validaciones de los procesos y comprobación de todo el banco 01-10):

```bash
mvn test
```

## Estructura

```
src/main/java/es/ilerna/psp/gmm/
├── Main.java          Menú principal
├── entorno/           Módulo 01: monitor de entorno y propiedades del sistema
├── procesos/          Módulo 02: ejecutor multiplataforma
│                      Módulo 03: ciclo de vida, timeout e historial de ejecuciones
│                      Módulo 05: Lanzador (5 procesos, secuencial vs concurrente)
├── comunicacion/      Módulo 04: entrada, salida, ficheros y comunicación padre-hijo
├── worker/            Programas auxiliares lanzados como procesos hijos
│                      (ProgramaAuxiliar, ProcesoLento, ProgramaConErrores, EcoLector,
│                       ProcesadorFichero)
├── bernstein/         Módulo 06: condiciones de Bernstein, matriz y grafo de dependencias
├── planificacion/     Módulo 07: simulador de planificación de CPU
│                      (FCFS, SJF, SRTF, Round Robin, prioridades con y sin expropiación,
│                       Gantt, métricas, comparador y banco de pruebas 01-10)
└── util/              Utilidades comunes (teclado, SO, lanzador de procesos)
src/test/java/         Tests de JUnit 5 (Módulo 07)
datos/                 Ficheros de entrada (texto_prueba.txt, UTF-8, Módulo 05)
resultados/            Ficheros generados por los procesos (Módulos 04 y 05: Resultado_X.txt, Errores_X.txt)
logs/                  Registros de ejecución (historial_ejecuciones.log, errores_procesos.log)
evidencias/            Pruebas de funcionamiento
docs/                  Memoria técnica
```

## Estado

| Opción | Módulo | Estado |
|---|---|---|
| 1 | Información del sistema | Hecho |
| 2 | Ejecutor multiplataforma de comandos | Hecho |
| 3 | Control y supervisión de procesos | Hecho |
| 4 | Gestión de entrada/salida y logs | Hecho |
| 5 | Procesamiento paralelo de ficheros | Hecho |
| 6 | Análisis de dependencias de Bernstein | Hecho |
| 7 | Simulador de planificación de CPU | Hecho |
| 8 | Consultar registros de ejecución | Hecho |
