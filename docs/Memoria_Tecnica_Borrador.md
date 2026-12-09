# Memoria técnica · GMM-Java (borrador)

> **Borrador para revisar.** Todos los datos (tiempos, resultados, clases, capturas) son los reales
> del proyecto en Windows 11 y en Linux (contenedor Docker con Ubuntu 24.04). Antes de entregarlo,
> repasar la redacción, sobre todo la sección 10, y exportar a PDF como
> `UD01_PSP_GMM_AntonioManuelGonzalezMartinez.pdf`.

---

## 1. Portada e índice

**Programación de Servicios y Procesos · UD01 · Proyecto**
**GMM-Java: Gestor Multiproceso Multiplataforma**

- Alumno: **Antonio Manuel González Martínez**
- Ciclo y curso: 2º DAM · ILERNA
- Fecha: diciembre de 2026
- Repositorio: https://github.com/antonioma2411/UD01_PSP_Proyecto

**Índice**

1. Portada e índice
2. Descripción del problema y objetivos
3. Arquitectura y organización de clases
4. Descripción de los siete módulos
5. Explicación de las decisiones técnicas
6. Pruebas realizadas y resultados
7. Comparativa de ejecución en Windows y Linux
8. Resultados de los ejercicios de planificación
9. Incidencias encontradas y soluciones aplicadas
10. Conclusiones personales y posibles mejoras

---

## 2. Descripción del problema y objetivos

Una empresa de desarrollo trabaja con equipos Windows y Linux y necesita una herramienta que
controle la ejecución de otros programas, supervise su funcionamiento, registre los errores y
reparta tareas entre varios procesos, sin tener que cambiar el código según el sistema operativo.
Además, quiere una parte educativa para estudiar cuándo pueden ejecutarse tareas a la vez
(condiciones de Bernstein) y para comparar algoritmos de planificación de CPU.

Objetivos del proyecto:

- Construir una aplicación de consola en Java con un menú principal y siete módulos.
- Usar la API de procesos de Java (`ProcessBuilder`, `Process`) para lanzar, esperar, cancelar y
  comunicarse con procesos hijos.
- Funcionar igual en Windows y Linux eligiendo el comando adecuado en tiempo de ejecución.
- Registrar todas las ejecuciones (PID, comando, horas, duración, código y estado).
- Repartir un trabajo real (contar vocales en un fichero de 2 MB) entre cinco procesos y comparar
  la ejecución secuencial con la concurrente.
- Analizar dependencias entre tareas y simular seis algoritmos de planificación, contrastando los
  resultados con cálculos hechos a mano.

---

## 3. Arquitectura y organización de clases

Proyecto Maven (`pom.xml`, Java 17 como mínimo, UTF-8, JUnit 5 para los tests). Paquete base
`es.ilerna.psp.gmm`:

```
es.ilerna.psp.gmm
├── Main                      Menú principal: solo navegación y try/catch por opción
├── util/                     Componentes comunes
│   ├── Teclado               Un único Scanner; leerEntero con rango, leerTexto, pausar
│   ├── SistemaOperativo      esWindows / esLinux / getCharsetConsola (IBM850 o UTF-8)
│   ├── EjecutorProcesos      Lanzador reutilizable: crearComando, crearComandoJava,
│   │                         ejecutar, comandoDisponible
│   └── ResultadoProceso      Salida, errores, código y tipo de error de una ejecución
├── entorno/MonitorEntorno    Módulo 01
├── procesos/
│   ├── EjecutorMultiplataforma   Módulo 02
│   ├── ControlProcesos           Módulo 03
│   ├── RegistroEjecucion, EstadoEjecucion, HistorialEjecuciones   Registro (M3.4 y opción 8)
│   ├── Lanzador                  Módulo 05
│   └── ProcesoVocal              Datos de cada proceso hijo del Módulo 05
├── comunicacion/GestorEntradaSalida   Módulo 04
├── worker/                   Programas que se ejecutan como procesos hijos
│   ├── ProgramaAuxiliar      Saluda y termina con System.exit(n)
│   ├── ProcesoLento          Tarda N segundos (para timeouts y cancelación)
│   ├── ProgramaConErrores    Escribe en stdout y stderr y termina con error
│   ├── EcoLector             Lee de stdin y devuelve el texto en mayúsculas
│   └── ProcesadorFichero     Cuenta una vocal y guarda Resultado_X / Errores_X
├── bernstein/
│   ├── Tarea                 Identificador, L(P) y E(P)
│   ├── ComparacionPareja     Las 3 condiciones y los conflictos RAW/WAR/WAW de una pareja
│   └── AnalizadorBernstein   Módulo 06: menú, diagnóstico, matriz y grafo
└── planificacion/
    ├── ProcesoCPU            Atributos de M7.1 con validación
    ├── Algoritmo             enum de los 6 algoritmos
    ├── Planificador          Simulación con un reloj de 1 en 1 (tiempo++)
    ├── TramoGantt, ResultadoPlanificacion   Gantt, métricas y cambios de proceso
    ├── SimuladorPlanificacion               Módulo 07: menú y comparador
    └── CasoPrueba, EjecucionEsperada, BancoPruebas   Banco 01-10 con el cálculo a mano
```

Separación de responsabilidades: `Main` no tiene lógica; cada módulo tiene su clase con su menú;
la creación de procesos está centralizada en `EjecutorProcesos` (requisito de "componente
reutilizable"); y los programas hijos están aislados en `worker/`.

Carpetas de trabajo: `datos/` (entrada), `resultados/` y `logs/` (generados, fuera de Git),
`evidencias/` (salidas guardadas) y `docs/` (esta memoria).

Mapa de cómo se conectan los módulos:

```
                         Main (menú [1..8] + try/catch)
                                      │
  ┌─────────┬─────────┬─────────┬─────┴───┬─────────┬─────────┬─────────┐
  ▼         ▼         ▼         ▼         ▼         ▼         ▼         ▼
 [1]M01    [2]M02    [3]M03    [4]M04    [5]M05    [6]M06    [7]M07    [8]
 Monitor   Ejecutor  Ciclo de  Entrada/  Lanzador  Bernstein Planif.   Historial
 Entorno   Multipl.  vida      Salida    paralelo  (sin      CPU (sin     │
    │         │         │         │         │      procesos) procesos)    │
    │         └─────────┴────┬────┴─────────┘                             │
    │                        ▼                                            │
    │        util/EjecutorProcesos (componente reutilizable)              │
    │        crearComando · crearComandoJava · ejecutar                   │
    │                        │ ProcessBuilder.start()                     │
    ▼                        ▼                                            │
 util/SistemaOperativo   worker/ (procesos hijos en otra JVM)             │
 Windows / Linux         ProgramaAuxiliar · ProcesoLento ·                │
 charset IBM850/UTF-8    ProgramaConErrores · EcoLector ·                 │
                         ProcesadorFichero ──▶ resultados/Resultado_X.txt │
                                                                          │
 procesos/RegistroEjecucion ──▶ logs/historial_ejecuciones.log ◀──────────┘
```

---

## 4. Descripción de los siete módulos

### Módulo 01 · Monitor de entorno y propiedades del sistema
- M1.1: `System.getProperty()` → nombre, versión y arquitectura del SO, versión y fabricante de
  Java, directorio de trabajo, personal y temporal.
- M1.2: `Runtime.getRuntime()` → procesadores, memoria total, libre, usada y máxima del heap.
  Se avisa de que es la memoria gestionada por la JVM, no la RAM del equipo.
- M1.3: `ProcessBuilder.environment()` → `JAVA_HOME`, `TEMP`/`TMP`, `USERNAME`, `COMPUTERNAME`
  en Windows; `HOME`, `USER`, `SHELL` en Linux; `PATH` carpeta a carpeta. Si una variable no
  existe se muestra "(no definida)" sin error.
- M1.4: reconoce Windows y Linux; con otro SO avisa de que no se podrán ejecutar los comandos
  específicos.

### Módulo 02 · Ejecutor de comandos multiplataforma
- M2.1: menú cerrado con 5 operaciones: `cmd.exe /c dir` / `ls -la`, `ipconfig` / `ip addr`
  (o `ifconfig`), `hostname`, `java -version` y una clase Java auxiliar con el classpath actual.
- M2.2: los argumentos se pasan uno a uno en una lista (`crearComando(...)`), nunca concatenados
  en una cadena. Ejemplo: el nombre "Ana Garcia" llega al hijo como un único argumento.
- M2.3: se puede elegir el directorio de trabajo (`ProcessBuilder.directory()`), comprobando que
  existe, que es una carpeta y que se puede leer.
- M2.4: distingue (1) programa que no se puede iniciar (`IOException` en `start()`), (2) proceso
  que arranca y devuelve código ≠ 0 y (3) comando no disponible en este SO.

### Módulo 03 · Control del ciclo de vida
- M3.1: batería de 7 ejecuciones: `hostname`, `java -version`, auxiliar con `System.exit(0)`,
  ejecutable inexistente, `dir` de una carpeta inexistente (código 1), auxiliar con
  `System.exit(4)` y `ProcesoLento` que supera el timeout de 3 s.
- M3.2: `waitFor()`, `waitFor(timeout, TimeUnit.SECONDS)` e `isAlive()` antes de `exitValue()`
  (se muestra que con el proceso vivo `exitValue()` lanza `IllegalThreadStateException`).
- M3.3: al superar el timeout se avisa, se llama a `destroy()`, si sigue vivo a
  `destroyForcibly()` y se espera a confirmar el fin. También hay cancelación manual.
- M3.4: cada ejecución crea un `RegistroEjecucion` (PID, comando, inicio, fin, duración, código,
  estado COMPLETADO / ERROR / TIMEOUT / CANCELADO) que se guarda en
  `logs/historial_ejecuciones.log` y se consulta con la opción [8].

### Módulo 04 · Gestión de entrada, salida y registros
- M4.1: `getInputStream()` → `InputStreamReader` (con el charset de la consola) → `BufferedReader`.
- M4.2: `getErrorStream()` con `ProgramaConErrores`, que provoca un error controlado.
- M4.3: el mismo programa con flujos separados y con `redirectErrorStream(true)` (todo llega
  mezclado por `getInputStream()` y ya no se sabe qué línea era error).
- M4.4: escritura en UTF-8 sobrescribiendo, añadiendo y guardando los errores en un fichero aparte.
- M4.5: `EcoLector` lee de su entrada estándar y responde en mayúsculas; el padre le escribe con
  `getOutputStream()` + `PrintWriter`. El hijo termina con la orden `FIN` o al cerrarse su entrada
  (se prueban los dos casos).
- M4.6: demostración separada de `inheritIO()` (el hijo escribe directamente en la consola).

### Módulo 05 · Procesamiento paralelo (Lanzador y ProcesadorFichero)
- `Lanzador` valida el fichero, construye los comandos, lanza 5 procesos `ProcesadorFichero`
  (uno por vocal), espera, recoge los códigos de salida y lee los `Resultado_X.txt`.
- `ProcesadorFichero` recibe fichero, vocal y fichero de resultado; lee en UTF-8 y cuenta sin
  distinguir mayúsculas (las vocales acentuadas cuentan como caracteres distintos).
- Se ejecuta en secuencial (lanzar y esperar uno a uno) y en concurrente (lanzar los 5 y después
  esperar), midiendo con `System.nanoTime()`, y se compara con un recuento de referencia.

### Módulo 06 · Analizador de dependencias de Bernstein
- M6.1: el usuario introduce identificador, L(P) y E(P) (o carga un ejemplo de 4 tareas).
- M6.2/M6.3: para cada pareja (Pi antes que Pj) se comprueban E(Pi)∩L(Pj), L(Pi)∩E(Pj) y
  E(Pi)∩E(Pj), indicando qué condición falla, el tipo de conflicto (RAW, WAR, WAW) y las variables.
- M6.4: matriz de compatibilidad (OK o tipo de conflicto).
- M6.5: grafo como lista de aristas respetando el orden de referencia y esquema por niveles.
- Se recuerda que es un modelo estático y no garantiza la ausencia de todos los problemas de
  concurrencia.

### Módulo 07 · Simulador de algoritmos de planificación de CPU
- M7.1: procesos con ID, llegada, ráfaga, prioridad, tiempo restante y finalización; la llegada
  no puede ser negativa y la ráfaga debe ser mayor que 0.
- M7.2: FCFS, SJF, SRTF, Round Robin (quantum configurable), prioridades sin y con expropiación.
- M7.3: tiempo de retorno, espera y primera respuesta por proceso y sus medias.
- M7.4: Gantt textual con inicio y fin de cada tramo, interrupciones/reanudaciones y huecos `IDLE`.
- M7.5: comparador de los 6 algoritmos sobre los mismos procesos con espera, retorno, respuesta
  medias y número de cambios de proceso.
- Banco de pruebas 01-10 ejecutable desde el menú, con contraste automático con el cálculo a mano.

---

## 5. Explicación de las decisiones técnicas

- **Componente reutilizable para lanzar procesos** (`util.EjecutorProcesos`): todos los módulos
  construyen sus comandos con `crearComando(...)` y los procesos Java con `crearComandoJava(...)`,
  que usa `java.home` y `java.class.path` del propio programa. Así no hay rutas del equipo y el
  mismo código funciona en Windows y Linux.
- **Argumentos en lista**: nunca se concatena un comando en un `String`; cada argumento es un
  elemento de la lista, por lo que los espacios y las rutas no rompen el comando.
- **Detección del SO en un único sitio** (`SistemaOperativo`): los módulos preguntan
  `esWindows()` / `esLinux()` y eligen el comando equivalente.
- **Charset de lectura**: los comandos de consola de Windows escriben en IBM850; los hijos Java y
  los comandos de Linux en UTF-8. Leer con el charset correcto evita las tildes rotas. Todos los
  ficheros se escriben en UTF-8.
- **try-with-resources** en todos los lectores y escritores de flujos y ficheros.
- **Un solo `Scanner`** sobre `System.in` (clase `Teclado`), con lectura de enteros validada por
  rango para que una entrada incorrecta no rompa el menú.
- **Estados con `enum`** (`EstadoEjecucion`, `Algoritmo`) en lugar de cadenas sueltas.
- **Módulo 05**: en la modalidad concurrente se hacen todos los `start()` antes del primer
  `waitFor()`, para que los procesos se solapen. El recuento de referencia lo hace el padre solo
  para verificar, no como trabajo principal.
- **Módulo 07**: simulación con un reloj que avanza de 1 en 1 (`tiempo++`), que es fácil de
  seguir y de comparar con el cálculo a mano. Reglas de desempate documentadas: primero el que
  llegó antes y luego el ID menor; la prioridad 1 es la más alta; los expropiativos solo expropian
  si el nuevo es estrictamente mejor; en Round Robin los que llegan al acabar el quantum se encolan
  antes que el proceso expulsado (cola `LinkedList`).
- **Tests de JUnit 5** para el Módulo 07 (19 tests): son cálculos deterministas que se pueden
  comprobar automáticamente.
- **Código sencillo a propósito**: bucles `for`, `ArrayList`, `HashSet` y `switch`, sin streams ni
  lambdas, para que cada paso se pueda seguir y explicar.

---

## 6. Pruebas realizadas y resultados

Todas las salidas están en la carpeta `evidencias/` del proyecto (índice en `evidencias/LEEME.md`).
Pruebas hechas el 09/12/2026 en Windows 11, Java 21, 12 núcleos.

**Compilación y tests**: `mvn clean test package` → `Tests run: 19, Failures: 0, Errors: 0`,
BUILD SUCCESS y `target/gmm-java-1.0.jar` ejecutable con `java -jar`.

**Módulo 03 · batería de 7 ejecuciones** (`modulo3_Ciclo_vida_procesos.txt`):

| # | Comando | Estado | Código | Duración |
|---|---|---|---|---|
| 1 | `hostname` | COMPLETADO | 0 | 75 ms |
| 2 | `java -version` | COMPLETADO | 0 | 140 ms |
| 3 | `ProgramaAuxiliar bateria 0` | COMPLETADO | 0 | 209 ms |
| 4 | `programa_inexistente_gmm` | ERROR (no se inicia) | – | 1 ms |
| 5 | `cmd.exe /c dir carpeta_inexistente_gmm` | ERROR | 1 | 84 ms |
| 6 | `ProgramaAuxiliar bateria 4` (`System.exit(4)`) | ERROR | 4 | 184 ms |
| 7 | `ProcesoLento 30` con timeout de 3 s | TIMEOUT (destroy) | 1 | 3024 ms |

**Módulo 04** (`modulo4_Entrada_salida_logs.txt`): error controlado detectado por stderr con
código 1; EcoLector responde `ECO> HOLA HIJO` y termina con la orden `FIN`, y en la prueba
automática termina al cerrarse su entrada ("Fin de entrada detectado. He procesado 3 mensaje(s)").
Los ficheros de los tres modos están en `evidencias/ficheros_modulo4/`.

**Módulo 05** (`procesamiento_concurrente/`), fichero `datos/texto_prueba.txt` (2,0 MB):

| Vocal | Apariciones | Referencia | Estado |
|---|---|---|---|
| A | 171 630 | 171 630 | Finalizado |
| E | 226 550 | 226 550 | Finalizado |
| I | 94 737 | 94 737 | Finalizado |
| O | 151 033 | 151 033 | Finalizado |
| U | 65 907 | 65 907 | Finalizado |
| **Total** | **709 857** | **709 857** | COMPLETADA |

- Tiempo secuencial: **873,7 ms** · Tiempo concurrente: **257,4 ms** (3,39 veces más rápido).
- La prueba con vocal no válida termina con código 1 y escribe `Errores_X.txt`.
- El concurrente no llega a ser 5 veces más rápido porque cada hijo arranca su propia JVM (coste
  fijo que con 2 MB pesa más que el recuento), los 5 leen el mismo fichero y compiten por disco y
  memoria, y depende de los núcleos libres. Con un fichero pequeño o pocos núcleos la ganancia
  puede desaparecer.

**Módulo 06** (`modulo6_Bernstein.txt`), ejemplo P1: a=x+y, P2: b=z*2, P3: c=a+b, P4: a=z-1:

```
            P1     P2     P3     P4
P1          -      OK     RAW    WAW
P2          OK     -      RAW    OK
P3          RAW    RAW    -      WAR
P4          WAW    OK     WAR    -
```

Grafo: P1 --RAW{a}--> P3, P1 --WAW{a}--> P4, P2 --RAW{b}--> P3, P3 --WAR{a}--> P4.
Niveles: {P1 ‖ P2} → P3 → P4: 3 pasos en lugar de 4.

**Módulos 01 y 02**: informe completo del sistema y ejecución de `dir`, `hostname`,
`java -version`, clase auxiliar con el argumento "Ana Garcia" y código 3, cambio de directorio a
`datos/` y demostración de los tres tipos de error.

Capturas de las ejecuciones reales (también en `evidencias/capturas/`):

![Figura 1. Menú principal de GMM-Java en Windows](../evidencias/capturas/01_menu_principal_windows.png)

*Figura 1. Menú principal en Windows: cabecera con SO, versión de Java y procesadores.*

![Figura 2. Módulo 05: secuencial frente a concurrente en Windows](../evidencias/capturas/02_modulo5_concurrente_windows.png)

*Figura 2. Módulo 05 en Windows: los 5 procesos, el recuento coincide con la referencia y los tiempos.*

![Figura 3. Módulo 06: matriz de compatibilidad y grafo](../evidencias/capturas/05_modulo6_matriz_grafo_windows.png)

*Figura 3. Módulo 06: matriz de compatibilidad, grafo de dependencias y esquema por niveles.*

---

## 7. Comparativa de ejecución en Windows y Linux

El código es el mismo en los dos sistemas; solo cambia el comando que se elige en tiempo de
ejecución:

| Operación | Windows | Linux |
|---|---|---|
| Listar archivos | `cmd.exe /c dir` | `ls -la` |
| Información de red | `ipconfig` | `ip addr` (o `ifconfig` si no existe `ip`) |
| Nombre del equipo | `hostname` | `hostname` |
| Versión de Java | `java -version` | `java -version` |
| Clase Java auxiliar | `java -cp <classpath> Clase` | `java -cp <classpath> Clase` |
| Charset de la salida de comandos | IBM850 | UTF-8 |
| Separador del classpath / PATH | `;` | `:` |
| Variables de entorno mostradas | `TEMP`, `TMP`, `USERNAME`, `COMPUTERNAME` | `HOME`, `USER`, `SHELL` |
| `destroy()` | Termina el proceso de forma forzosa | Envía SIGTERM (el proceso puede cerrar ordenadamente) |

**Entornos de prueba**

- Windows: Windows 11, Microsoft OpenJDK 21.0.13, 12 núcleos, Maven de NetBeans.
- Linux: contenedor Docker `maven:3.9-eclipse-temurin-21` (Ubuntu 24.04.5 LTS, kernel
  6.6 WSL2, OpenJDK Temurin 21.0.12, 12 núcleos). Se copió el proyecto sin `target/` y se ejecutó
  `mvn clean test package` y después `java -jar target/gmm-java-1.0.jar` con las mismas entradas
  que en Windows. Salidas en `evidencias/linux/`.

**Resultados comparados**

| Medida | Windows | Linux |
|---|---|---|
| `mvn clean test package` | BUILD SUCCESS, 19 tests OK | BUILD SUCCESS, 19 tests OK |
| Comando para listar archivos | `cmd.exe /c dir` | `ls -la` |
| Módulo 03 · `dir`/`ls` de carpeta inexistente | código 1 | código 2 |
| Módulo 03 · `ProcesoLento` cancelado por timeout | código 1 (`TerminateProcess`) | código **143** = 128 + 15 (SIGTERM) |
| Módulo 03 · `hostname` | 75 ms | 20 ms |
| Módulo 02 · comando del otro SO (`ipconfig` en Linux / `ifconfig` en Windows) | ERROR TIPO 3 | ERROR TIPO 3 |
| Módulo 04 · EcoLector y tildes (`AÑO 2026: ÑANDÚ`) | correcto | correcto |
| Módulo 05 · tiempo secuencial | 873,7 ms | 866,0 ms |
| Módulo 05 · tiempo concurrente | 257,4 ms | 270,2 ms |
| Módulo 05 · total de vocales | 709 857 | 709 857 (coincide) |
| Módulo 07 · banco de pruebas | 16 de 16 OK | 16 de 16 OK |
| Separador decimal en la salida | coma (`873,7`) | punto (`866.0`) |

**Observaciones**

- El mismo jar funciona en los dos sistemas sin tocar el código: solo cambia el comando elegido
  por `SistemaOperativo`.
- El código 143 en Linux demuestra que `destroy()` envía SIGTERM; el proceso terminó al recibirlo
  y no hizo falta `destroyForcibly()`. En Windows `destroy()` ya es una terminación forzosa.
- Los comandos del sistema arrancan más rápido en Linux (20 ms frente a 75 ms en `hostname`);
  en el Módulo 05 los tiempos son muy parecidos porque el coste lo marca arrancar cada JVM.
- El separador decimal cambia porque `String.format` usa la configuración regional del sistema
  (español en Windows, la predeterminada en el contenedor).
- En el contenedor no existen `USER` ni `SHELL`; el Módulo 01 muestra "(no definida)" sin fallar,
  que es justo lo que pide el enunciado.

![Figura 4. Linux: entorno y Módulo 05](../evidencias/capturas/06_linux_entorno_y_modulo5.png)

*Figura 4. Linux (Docker, Ubuntu 24.04): versión de Java, núcleos y Módulo 05 con el mismo recuento.*

![Figura 5. Linux: cancelación por timeout con SIGTERM](../evidencias/capturas/07_linux_modulo3_timeout_sigterm.png)

*Figura 5. Linux: el timeout del Módulo 03 termina con código 143 (SIGTERM) y resumen de la batería.*

---

## 8. Resultados de los ejercicios de planificación

Reglas aplicadas: prioridad 1 = la más alta; desempate por llegada y después por ID; los
expropiativos solo expropian si el nuevo es estrictamente mejor; en Round Robin los que llegan al
acabar el quantum se encolan antes que el proceso expulsado.

Las 16 ejecuciones del banco coinciden con el cálculo a mano
(`evidencias/planificacion/Banco_comprobacion_completa.txt`: **16 de 16 OK**).

| Prueba | Algoritmo | Datos | Gantt | Espera media | Retorno medio | Respuesta media |
|---|---|---|---|---|---|---|
| 01 | FCFS | P1(0,4) P2(1,3) P3(2,2) P4(3,1) | P1[0-4] P2[4-7] P3[7-9] P4[9-10] | 3,50 | 6,00 | 3,50 |
| 02 | SJF | P1(0,7) P2(2,4) P3(4,1) P4(5,4) | P1[0-7] P3[7-8] P2[8-12] P4[12-16] | 4,00 | 8,00 | 4,00 |
| 02 | FCFS (comparación) | ídem | P1[0-7] P2[7-11] P3[11-12] P4[12-16] | 4,75 | 8,75 | 4,75 |
| 03 | RR q=2 | P1(0,5) P2(1,4) P3(2,2) | P1[0-2] P2[2-4] P3[4-6] P1[6-8] P2[8-10] P1[10-11] | 4,33 | 8,00 | 1,00 |
| 04 | Prioridades sin expropiación | P1(0,4,3) P2(1,3,1) P3(2,1,4) P4(3,2,2) | P1[0-4] P2[4-7] P4[7-9] P3[9-10] | 3,50 | 6,00 | 3,50 |
| 05 | Prioridades con expropiación | P1(0,7,3) P2(2,4,1) P3(4,3,2) | P1[0-2] P2[2-6] P3[6-9] P1[9-14] | 3,00 | 7,67 | 0,67 |
| 06 | RR q=3 | P1(0,9) P2(1,5) P3(2,3) P4(3,5) | P1[0-3] P2[3-6] P3[6-9] P4[9-12] P1[12-15] P2[15-17] P4[17-19] P1[19-22] | 9,75 | 15,25 | 3,00 |
| 07 | FCFS | P1(0,6) P2(5,2) P3(6,1) | P1[0-6] P2[6-8] P3[8-9] | 1,00 | 4,00 | 1,00 |
| 07 | SJF | ídem | P1[0-6] P3[6-7] P2[7-9] | 0,67 | 3,67 | 0,67 |
| 08 | SRTF | P1(0,10) P2(1,4) P3(2,2) P4(6,1) | P1[0-1] P2[1-2] P3[2-4] P2[4-7] P4[7-8] P1[8-17] | 2,50 | 6,75 | 0,25 |
| 09 (propia) | FCFS | P1(2,3) P2(3,2) P3(10,2) | IDLE[0-2] P1[2-5] P2[5-7] IDLE[7-10] P3[10-12] | 0,67 | 3,00 | 0,67 |
| 09 (propia) | RR q=2 | ídem | IDLE[0-2] P1[2-4] P2[4-6] P1[6-7] IDLE[7-10] P3[10-12] | 1,00 | 3,33 | 0,33 |
| 10 (propia) | FCFS | P3(0,3,2) P1(0,5,2) P4(0,2,3) P2(0,3,1) | P1[0-5] P2[5-8] P3[8-11] P4[11-13] | 6,00 | 9,25 | 6,00 |
| 10 (propia) | SJF | ídem | P4[0-2] P2[2-5] P3[5-8] P1[8-13] | 3,75 | 7,00 | 3,75 |
| 10 (propia) | RR q=2 | ídem | P1[0-2] P2[2-4] P3[4-6] P4[6-8] P1[8-10] P2[10-11] P3[11-12] P1[12-13] | 7,75 | 11,00 | 3,00 |
| 10 (propia) | Prioridades sin expropiación | ídem | P2[0-3] P1[3-8] P3[8-11] P4[11-13] | 5,50 | 8,75 | 5,50 |

Análisis:

- **02 y 07 (SJF frente a FCFS)**: SJF reduce la espera media (4,00 frente a 4,75; 0,67 frente a
  1,00) porque adelanta los trabajos cortos, pero un proceso largo puede esperar mucho
  (inanición si siguen llegando cortos).
- **03 y 06 (Round Robin)**: la primera respuesta es muy buena (1,00 y 3,00) pero el retorno y
  la espera empeoran porque los procesos largos se interrumpen muchas veces. El quantum decide el
  equilibrio entre respuesta y cambios de proceso.
- **05 y 08 (expropiativos)**: se ven las interrupciones (P1 se corta en t=2 en la 05 y en t=1 en
  la 08) y la respuesta media baja mucho (0,67 y 0,25). En la 08, en t=6 P4 llega con ráfaga 1 y
  P2 tiene restante 1: hay empate y **no** se expropia, porque solo se expropia si el nuevo es
  estrictamente mejor.
- **09 (CPU inactiva)**: el Gantt muestra los huecos `IDLE[0-2]` e `IDLE[7-10]`; los huecos no
  cuentan como espera de ningún proceso.
- **10 (llegadas simultáneas)**: los procesos se introducen desordenados y el desempate por ID los
  ordena. SJF empata P2 y P3 (ráfaga 3) → va antes P2; prioridades empata P1 y P3 (prioridad 2) →
  va antes P1.
- **Diferencias con el cálculo a mano**: ninguna; cuando hay empates, el resultado depende de la
  regla de desempate elegida, que está documentada y aplicada igual en el cálculo a mano.
- No hay un algoritmo óptimo para todo: SJF/SRTF minimizan la espera pero necesitan conocer la
  ráfaga y pueden provocar inanición; RR es más justo y da mejor respuesta a costa de más cambios
  de proceso; FCFS es simple pero sufre el efecto convoy.

### Cálculos a mano

Las métricas usadas: **Retorno = Fin − Llegada**, **Espera = Retorno − Ráfaga**,
**Respuesta = 1ª ejecución − Llegada**.

**Prueba 01 · FCFS · P1(0,4), P2(1,3), P3(2,2), P4(3,1)**

```
  |  P1  |  P2  |  P3  |  P4  |
  0      4      7      9      10
```

| Proc | Llegada | Ráfaga | 1ª ejec | Fin | Retorno | Espera | Respuesta |
|---|---|---|---|---|---|---|---|
| P1 | 0 | 4 | 0 | 4 | 4 − 0 = 4 | 4 − 4 = 0 | 0 − 0 = 0 |
| P2 | 1 | 3 | 4 | 7 | 7 − 1 = 6 | 6 − 3 = 3 | 4 − 1 = 3 |
| P3 | 2 | 2 | 7 | 9 | 9 − 2 = 7 | 7 − 2 = 5 | 7 − 2 = 5 |
| P4 | 3 | 1 | 9 | 10 | 10 − 3 = 7 | 7 − 1 = 6 | 9 − 3 = 6 |
| **Medias** | | | | | 24/4 = **6,00** | 14/4 = **3,50** | 14/4 = **3,50** |

**Prueba 06 · Round Robin q=3 · P1(0,9), P2(1,5), P3(2,3), P4(3,5)**

Es la prueba que comprueba la regla de la cola: en t=3 llega P4 justo cuando P1 agota su quantum.

| t | Qué pasa | Cola después | CPU |
|---|---|---|---|
| 0 | Llega P1 y entra en la CPU | `[ ]` | P1 |
| 1-2 | Llegan P2 y P3 | `[P2, P3]` | P1 |
| 3 | 1º llega P4; 2º P1 agota q (le quedan 6) y va al final | `[P3, P4, P1]` | P2 (3-6) |
| 6 | P2 agota q (le quedan 2) | `[P4, P1, P2]` | P3 (6-9) |
| 9 | P3 termina | `[P1, P2]` | P4 (9-12) |
| 12 | P4 agota q (le quedan 2) | `[P2, P4]` | P1 (12-15) |
| 15 | P1 agota q (le quedan 3) | `[P4, P1]` | P2 (15-17) |
| 17 | P2 termina | `[P1]` | P4 (17-19) |
| 19 | P4 termina | `[ ]` | P1 (19-22) |

```
  |  P1  |  P2  |  P3  |  P4  |  P1  |  P2  |  P4  |  P1  |
  0      3      6      9      12     15     17     19     22
```

| Proc | Llegada | Ráfaga | 1ª ejec | Fin | Retorno | Espera | Respuesta |
|---|---|---|---|---|---|---|---|
| P1 | 0 | 9 | 0 | 22 | 22 | 13 | 0 |
| P2 | 1 | 5 | 3 | 17 | 16 | 11 | 2 |
| P3 | 2 | 3 | 6 | 9 | 7 | 4 | 4 |
| P4 | 3 | 5 | 9 | 19 | 16 | 11 | 6 |
| **Medias** | | | | | 61/4 = **15,25** | 39/4 = **9,75** | 12/4 = **3,00** |

Si en t=3 se encolara P1 antes que P4, el Gantt cambiaría
(`P1[0-3] P2[3-6] P3[6-9] P1[9-12] P4[12-15] P2[15-17] P1[17-20] P4[20-22]`) y la espera media
sería 40/4 = 10,00. Por eso el enunciado fija la regla, y el simulador la aplica.

**Prueba 08 · SRTF · P1(0,10), P2(1,4), P3(2,2), P4(6,1)**

| t | Llega | Candidatos (restante) | CPU | Motivo |
|---|---|---|---|---|
| 0 | P1 | P1(10) | P1 | es el único |
| 1 | P2 | P1(9), P2(4) | P2 | 4 < 9 → expropia a P1 |
| 2 | P3 | P2(3), P1(9), P3(2) | P3 | 2 < 3 → expropia a P2 |
| 4 | — | P1(9), P2(3) | P2 | P3 terminó; el menor es P2 |
| 6 | P4 | P2(1), P1(9), P4(1) | P2 | empate 1 = 1 → no expropia; P2 termina en 7 |
| 7 | — | P1(9), P4(1) | P4 | termina en 8 |
| 8 | — | P1(9) | P1 | termina en 17 |

| Proc | Llegada | Ráfaga | 1ª ejec | Fin | Retorno | Espera | Respuesta |
|---|---|---|---|---|---|---|---|
| P1 | 0 | 10 | 0 | 17 | 17 | 7 | 0 |
| P2 | 1 | 4 | 1 | 7 | 6 | 2 | 0 |
| P3 | 2 | 2 | 2 | 4 | 2 | 0 | 0 |
| P4 | 6 | 1 | 7 | 8 | 2 | 1 | 1 |
| **Medias** | | | | | 27/4 = **6,75** | 10/4 = **2,50** | 1/4 = **0,25** |

En el empate de t=6 el resultado sería el mismo aunque se expropiara en caso de empate, porque el
desempate por llegada también daría ganador a P2 (llegó en 1; P4 en 6). No hay diferencia que
justificar.

![Figura 6. Prueba 08 en el simulador](../evidencias/capturas/03_modulo7_prueba08_srtf_windows.png)

*Figura 6. Prueba 08 (SRTF) en el simulador: Gantt con interrupciones, métricas y contraste con el
cálculo a mano.*

![Figura 7. Comprobación de todo el banco](../evidencias/capturas/04_modulo7_banco_16_de_16_windows.png)

*Figura 7. Comprobación automática del banco de pruebas: 16 de 16 ejecuciones coinciden.*

---

## 9. Incidencias encontradas y soluciones aplicadas

| Incidencia | Causa | Solución |
|---|---|---|
| Tildes mal (`�`) al leer la salida de `dir` en Windows | La consola de Windows escribe en IBM850, no en UTF-8 | `SistemaOperativo.getCharsetConsola()` elige IBM850 en Windows y UTF-8 en Linux |
| `PATH -> (no definida)` en Windows aunque la variable existe | En Windows se llama `Path` y el mapa de `ProcessBuilder.environment()` distingue mayúsculas | Búsqueda de la variable sin distinguir mayúsculas (`buscarVariable`) |
| La primera opción del menú fallaba al automatizar pruebas con una tubería de PowerShell | PowerShell añade un BOM al principio de la entrada | Pruebas con un fichero de entrada en UTF-8 sin BOM redirigido con `<` |
| Rutas del equipo al lanzar las clases hijas | Usar una ruta fija al classpath no funcionaría en otro ordenador | `crearComandoJava` usa `java.home` y `java.class.path` del propio programa |
| `exitValue()` lanzaba `IllegalThreadStateException` | Se consultaba con el proceso aún vivo | Comprobar `isAlive()` o esperar con `waitFor()` antes |
| `destroy()` no se comporta igual en los dos sistemas | En Windows es forzoso; en Linux envía SIGTERM | Secuencia `destroy()` → comprobar → `destroyForcibly()` → `waitFor()` |
| Resultados de planificación que dependen de los empates | Si dos procesos empatan, el orden cambia el Gantt | Regla fija y documentada (llegada, después ID; en RR los que llegan al acabar el quantum van antes que el expulsado) y comprobada con 19 tests |
| Riesgo de que el hijo se bloquee si nadie lee su salida | El buffer de la tubería se llena | Leer siempre la salida (o redirigirla / `inheritIO()`) antes de esperar al proceso |
| Probar en Linux sin tener un equipo Linux | Solo disponía de Windows | Contenedor Docker con Ubuntu 24.04 y Java 21: mismo proyecto, mismas entradas, salidas en `evidencias/linux/` |
| Códigos de salida distintos en Linux (143 tras el timeout, 2 en `ls`) | Cada SO usa sus propios códigos (128 + nº de señal en Linux) | No es un error: el programa guarda el código que devuelve el SO y el estado (TIMEOUT / ERROR) se decide igual en los dos |

---

## 10. Conclusiones personales y posibles mejoras

**Conclusiones**

Este proyecto me ha servido para ver en la práctica la diferencia entre un programa y un
proceso. Al lanzar procesos hijos desde Java he comprobado que cada uno tiene sus propios flujos
de entrada, salida y error, y que el padre tiene que leerlos, redirigirlos o heredarlos; si no lo
hace, el hijo se puede bloquear.

También he aprendido que hacer las cosas en paralelo no es gratis. En el Módulo 05 la ejecución
concurrente fue unas 3,4 veces más rápida en Windows (873,7 ms frente a 257,4 ms) y algo más de
3 veces en Linux (866,0 ms frente a 270,2 ms), pero nunca 5 veces, porque cada proceso arranca su
propia JVM y los cinco compiten por el mismo fichero y por los núcleos.

Probar el mismo jar en Windows y en Linux me ha demostrado que la portabilidad depende de no
escribir rutas ni comandos fijos: con `ProcessBuilder`, los argumentos en lista y una clase que
detecta el sistema operativo, el código no cambia. Las diferencias que aparecieron (códigos de
salida, `destroy()` con SIGTERM, separador decimal) son del sistema, no del programa.

Las condiciones de Bernstein me han dado una forma sistemática de decidir qué tareas pueden ir en
paralelo, entendiendo que es solo un modelo estático. Y en la planificación de CPU, hacer los
cálculos a mano y compararlos con el simulador me obligó a fijar reglas de desempate claras;
también me quedó claro que no hay un algoritmo mejor para todo, sino que cada uno favorece una
métrica distinta.

**Posibles mejoras**:

- Probar en un Linux real con escritorio (no solo en un contenedor) y añadir soporte para macOS.
- Usar siempre `Locale` español al dar formato a los números para que la salida sea igual en
  todos los sistemas.
- Leer stdout y stderr en hilos separados para procesos que generan mucha salida.
- Cargar los procesos de planificación desde un fichero de `datos/planificacion/`.
- Exportar el Gantt y las tablas a fichero (CSV o HTML) y añadir más algoritmos (colas multinivel).
- Contar también las vocales acentuadas como versión ampliada del Módulo 05.
- Más tests automáticos para los módulos 05 y 06.
