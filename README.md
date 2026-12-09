# GMM-Java · Gestor Multiproceso Multiplataforma

Proyecto de la UD01 de Programación de Servicios y Procesos (2º DAM, ILERNA).

## Descripción

GMM-Java es una aplicación de consola en Java que reúne en un único menú las operaciones
básicas de gestión de procesos: consultar el entorno, lanzar comandos del sistema, controlar
el ciclo de vida de los procesos hijos, comunicarse con ellos mediante sus flujos, repartir un
trabajo entre varios procesos, analizar dependencias con las condiciones de Bernstein y simular
algoritmos de planificación de CPU.

Funciona en **Windows y Linux sin modificar el código fuente**: el programa detecta el sistema
operativo y elige el comando equivalente en cada caso. No usa rutas propias de ningún equipo:
los procesos Java hijos se lanzan con el mismo classpath con el que se ha arrancado el programa.

Probado en Windows 11 (Java 21) y en Linux (Ubuntu 24.04 en Docker, Java 21) con el mismo jar:
los 19 tests y las 16 ejecuciones del banco de pruebas dan el mismo resultado en los dos.

## Requisitos

- JDK 17 o superior (probado con Java 21).
- Maven 3.x (solo para compilar, ejecutar los tests y generar el jar).
- Consola con UTF-8 recomendada para ver bien las tildes.

## Compilar, probar y empaquetar

Desde la carpeta del proyecto (donde está `pom.xml`):

```bash
mvn clean test package
```

- Compila el código, ejecuta los 19 tests de JUnit 5 y genera `target/gmm-java-1.0.jar`.
- Solo compilar: `mvn compile`. Solo tests: `mvn test`.

## Ejecutar

Siempre desde la carpeta del proyecto, porque el programa usa las rutas relativas
`datos/`, `resultados/` y `logs/`.

### Windows (cmd o PowerShell)

```bat
chcp 65001
java -jar target\gmm-java-1.0.jar
```

o, sin generar el jar:

```bat
java -cp target\classes es.ilerna.psp.gmm.Main
```

### Linux

```bash
java -jar target/gmm-java-1.0.jar
```

o bien:

```bash
java -cp target/classes es.ilerna.psp.gmm.Main
```

También se puede lanzar con Maven en ambos sistemas: `mvn compile exec:exec`.

### Linux desde Windows con Docker

Sin tener un equipo Linux, desde la carpeta del proyecto (PowerShell):

```powershell
docker run --rm -it -v "${PWD}:/app" -w /app maven:3.9-eclipse-temurin-21 `
  sh -c "mvn -q clean package && java -jar target/gmm-java-1.0.jar"
```

## Menú principal

```
====================================================
          GMM-JAVA | GESTOR MULTIPROCESO
====================================================
Sistema operativo: Windows
Version de Java: 21.0.13.1
Procesadores disponibles: 12
====================================================
[1] Informacion del sistema
[2] Ejecutor multiplataforma de comandos
[3] Control y supervision de procesos
[4] Gestion de entrada/salida y logs
[5] Procesamiento paralelo de ficheros
[6] Analisis de dependencias de Bernstein
[7] Simulador de planificacion de CPU
[8] Consultar registros de ejecucion
[0] Salir
```

Cada opción se ejecuta dentro de un `try/catch`: un error en un módulo no cierra el programa.

## Resumen de los módulos

| Opción | Módulo | Qué hace | Clases principales |
|---|---|---|---|
| 1 | 01 · Monitor de entorno | Propiedades del sistema (`System.getProperty`), memoria de la JVM (`Runtime`), variables de entorno (`ProcessBuilder.environment()`) y detección Windows/Linux | `entorno.MonitorEntorno` |
| 2 | 02 · Ejecutor multiplataforma | Listar archivos, red, nombre del equipo, versión de Java y clase auxiliar con el comando de cada SO; cambio de directorio de trabajo; distingue los 3 tipos de error | `procesos.EjecutorMultiplataforma`, `util.EjecutorProcesos` |
| 3 | 03 · Ciclo de vida | Batería de 7 ejecuciones, `waitFor()`, `waitFor(timeout)`, `isAlive()` antes de `exitValue()`, cancelación con `destroy()` / `destroyForcibly()` | `procesos.ControlProcesos`, `RegistroEjecucion`, `EstadoEjecucion` |
| 4 | 04 · Entrada/salida y logs | `getInputStream`, `getErrorStream`, `redirectErrorStream(true)`, ficheros (sobrescribir, añadir, errores aparte), comunicación padre-hijo con `EcoLector` e `inheritIO()` | `comunicacion.GestorEntradaSalida`, `worker.EcoLector` |
| 5 | 05 · Procesamiento paralelo | `Lanzador` reparte el recuento de las 5 vocales entre 5 procesos `ProcesadorFichero`, en secuencial y en concurrente, mide con `System.nanoTime()` y verifica el recuento | `procesos.Lanzador`, `worker.ProcesadorFichero` |
| 6 | 06 · Bernstein | Tareas con L(P) y E(P), 3 condiciones con conflictos RAW/WAR/WAW, matriz de compatibilidad y grafo de dependencias por niveles | `bernstein.AnalizadorBernstein`, `Tarea`, `ComparacionPareja` |
| 7 | 07 · Planificación de CPU | FCFS, SJF, SRTF, Round Robin, prioridades con y sin expropiación; Gantt textual, métricas, comparador y banco de pruebas 01-10 | `planificacion.Planificador`, `SimuladorPlanificacion`, `BancoPruebas` |
| 8 | Historial | Muestra `logs/historial_ejecuciones.log` con todas las ejecuciones registradas | `procesos.HistorialEjecuciones` |

## Estructura del proyecto

```
GMM-Java/
├── pom.xml
├── README.md
├── src/main/java/es/ilerna/psp/gmm/
│   ├── Main.java          Menú principal (solo navegación)
│   ├── entorno/           Módulo 01
│   ├── procesos/          Módulos 02, 03 y 05 + historial de ejecuciones
│   ├── comunicacion/      Módulo 04
│   ├── worker/            Programas que se lanzan como procesos hijos
│   │                      (ProgramaAuxiliar, ProcesoLento, ProgramaConErrores,
│   │                       EcoLector, ProcesadorFichero)
│   ├── bernstein/         Módulo 06
│   ├── planificacion/     Módulo 07
│   └── util/              Componentes comunes (Teclado, SistemaOperativo,
│                          EjecutorProcesos = lanzador reutilizable de procesos)
├── src/test/java/         Tests de JUnit 5 del Módulo 07 (19 tests)
├── datos/                 texto_prueba.txt (2 MB, UTF-8) para el Módulo 05
├── resultados/            Ficheros que generan los procesos (no se suben a Git)
├── logs/                  Historial y errores (no se suben a Git)
├── evidencias/            Salidas reales de todas las pruebas (ver evidencias/LEEME.md)
└── docs/                  Memoria técnica
```

## Planificación de CPU: reglas de desempate

- La prioridad 1 es la más alta.
- En igualdad de condiciones: primero el que llegó antes y, si llegaron a la vez, el ID menor.
- Los algoritmos expropiativos solo expropian si el nuevo proceso es estrictamente mejor.
- En Round Robin, los procesos que llegan justo al acabar un quantum se encolan antes que
  el proceso que acaba de consumirlo.

Las 16 ejecuciones del banco de pruebas coinciden con el cálculo a mano
(`evidencias/planificacion/Banco_comprobacion_completa.txt`).

## Codificación

Todos los ficheros del proyecto y los que genera el programa usan UTF-8. La salida de los
comandos de consola de Windows se lee con la página de códigos de la consola (IBM850) para
que las tildes se vean correctamente.
