# Memoria técnica · GMM-Java (borrador)

> **Borrador para revisar.** Los datos (tiempos, resultados, clases) son los reales del proyecto.
> Los huecos marcados con **[COMPLETAR]** son personales o dependen de una prueba que tengo que
> hacer yo (por ejemplo, la ejecución en Linux). Al terminar, exportar a PDF como
> `UD01_PSP_GMM_NombreApellidos.pdf`.

---

## 1. Portada e índice

**Programación de Servicios y Procesos · UD01 · Proyecto**
**GMM-Java: Gestor Multiproceso Multiplataforma**

- Alumno/a: **[COMPLETAR: Nombre y apellidos]**
- Ciclo y curso: 2º DAM · ILERNA
- Fecha de entrega: **[COMPLETAR]**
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

**[COMPLETAR opcional: insertar un diagrama de clases o el mapa de módulos]**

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

**[COMPLETAR: añadir si hay alguna decisión que quiera explicar con mis palabras]**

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

**[COMPLETAR: añadir 3-5 capturas de pantalla que aporten evidencia (menú, módulo 5, un Gantt)]**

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

Resultados en Windows 11 (Java 21, 12 núcleos): todos los módulos funcionan (ver sección 6);
secuencial 873,7 ms frente a concurrente 257,4 ms.

Resultados en Linux: **[COMPLETAR tras ejecutar en Linux (máquina virtual, WSL o equipo del
aula): distribución, versión de Java, núcleos, tiempos del Módulo 05 y observaciones. Pasos:
`mvn clean package` y `java -jar target/gmm-java-1.0.jar`; probar las opciones 1, 2, 3 y 5]**

| Medida | Windows | Linux |
|---|---|---|
| Tiempo secuencial (Módulo 05) | 873,7 ms | [COMPLETAR] |
| Tiempo concurrente (Módulo 05) | 257,4 ms | [COMPLETAR] |
| Recuento total de vocales | 709 857 | [COMPLETAR: debe coincidir] |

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

**[COMPLETAR: adjuntar o resumir mis cálculos a mano de al menos 2-3 pruebas (por ejemplo 01, 06
y 08) para demostrar el contraste]**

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

**[COMPLETAR/REVISAR: dejar solo las que me hayan pasado de verdad y añadir otras que recuerde]**

---

## 10. Conclusiones personales y posibles mejoras

**Conclusiones** **[COMPLETAR con mis palabras; ideas de partida]**:

- He entendido la diferencia entre programa y proceso, y que un proceso hijo tiene sus propios
  flujos que el padre tiene que leer o redirigir.
- Lanzar procesos tiene un coste real: la ejecución concurrente fue 3,39 veces más rápida, pero
  no 5 veces, por el arranque de cada JVM y la competencia por los recursos.
- Las condiciones de Bernstein permiten decidir de forma sistemática qué tareas pueden ir en
  paralelo, aunque solo como modelo estático.
- Hacer los cálculos de planificación a mano y compararlos con el simulador me ha obligado a
  fijar reglas de desempate claras.

**Posibles mejoras**:

- Probar y documentar a fondo la ejecución en Linux y en macOS.
- Leer stdout y stderr en hilos separados para procesos que generan mucha salida.
- Cargar los procesos de planificación desde un fichero de `datos/planificacion/`.
- Exportar el Gantt y las tablas a fichero (CSV o HTML) y añadir más algoritmos (colas multinivel).
- Contar también las vocales acentuadas como versión ampliada del Módulo 05.
- Más tests automáticos para los módulos 05 y 06.
