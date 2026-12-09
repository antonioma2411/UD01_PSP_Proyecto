# Memoria técnica - GMM-Java

> Borrador de la memoria. Se exporta a PDF como `UD01_PSP_GMM_AntonioManuelGonzalezMartinez.pdf`.

## 1. Portada e índice

Programación de Servicios y Procesos - UD01 - Proyecto

GMM-Java: Gestor Multiproceso Multiplataforma

Alumno: Antonio Manuel González Martínez  
2º DAM, ILERNA. Diciembre de 2026  
Repositorio: https://github.com/antonioma2411/UD01_PSP_Proyecto

Índice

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

El enunciado plantea una empresa que trabaja con equipos Windows y Linux y que quiere una
herramienta para lanzar otros programas, vigilar cómo terminan, guardar los errores y repartir
trabajo entre varios procesos, todo ello sin tener que cambiar el código según el sistema
operativo. También quiere una parte más didáctica para estudiar qué tareas se pueden ejecutar a la
vez (condiciones de Bernstein) y para comparar algoritmos de planificación de CPU.

Mi objetivo ha sido hacer una aplicación de consola en Java con un menú principal y los siete
módulos que se piden, usando `ProcessBuilder` y `Process` para todo lo relacionado con procesos, y
comprobar que funciona igual en Windows y en Linux.

## 3. Arquitectura y organización de clases

Es un proyecto Maven (Java 17 como mínimo, UTF-8 y JUnit 5 para los tests). He seguido la
estructura de paquetes que propone el enunciado dentro de `es.ilerna.psp.gmm`:

| Paquete | Clases | Para qué sirve |
|---|---|---|
| (raíz) | `Main` | Menú principal. Solo llama a cada módulo dentro de un try/catch |
| `util` | `Teclado`, `SistemaOperativo`, `EjecutorProcesos`, `ResultadoProceso` | Lectura de teclado, detección del SO y la clase común para lanzar procesos |
| `entorno` | `MonitorEntorno` | Módulo 01 |
| `procesos` | `EjecutorMultiplataforma`, `ControlProcesos`, `Lanzador`, `ProcesoVocal`, `RegistroEjecucion`, `EstadoEjecucion`, `HistorialEjecuciones` | Módulos 02, 03 y 05 y el historial de la opción 8 |
| `comunicacion` | `GestorEntradaSalida` | Módulo 04 |
| `worker` | `ProgramaAuxiliar`, `ProcesoLento`, `ProgramaConErrores`, `EcoLector`, `ProcesadorFichero` | Programas pequeños que se lanzan como procesos hijos |
| `bernstein` | `Tarea`, `ComparacionPareja`, `AnalizadorBernstein` | Módulo 06 |
| `planificacion` | `ProcesoCPU`, `Algoritmo`, `Planificador`, `TramoGantt`, `ResultadoPlanificacion`, `SimuladorPlanificacion`, `CasoPrueba`, `EjecucionEsperada`, `BancoPruebas` | Módulo 07 |

La idea principal es que todos los módulos que lanzan procesos pasan por `EjecutorProcesos`, y
que los programas hijos están separados en `worker`. Así no se repite el código de crear y leer
procesos en cada módulo. El esquema general queda así:

```
                    Main (menú 1-8)
                          |
   M01  M02  M03  M04  M05  M06  M07  Historial
         \    |    |    /
          EjecutorProcesos  --->  worker/ (procesos hijos)
                 |                    |
          SistemaOperativo     resultados/ y logs/
```

Además están las carpetas `datos/` (fichero de entrada), `resultados/` y `logs/` (se generan al
ejecutar y no se suben a Git), `evidencias/` y `docs/`.

## 4. Descripción de los siete módulos

**Módulo 01. Monitor de entorno.** Muestra con `System.getProperty()` el sistema operativo, su
versión y arquitectura, la versión de Java y los directorios de trabajo, personal y temporal. Con
`Runtime.getRuntime()` saca los procesadores y la memoria del heap, avisando de que es la memoria
de la JVM y no la RAM del ordenador. Las variables de entorno se leen con
`ProcessBuilder.environment()` y, si alguna no existe, se muestra "(no definida)".

**Módulo 02. Ejecutor de comandos.** Tiene un menú cerrado para listar archivos, ver la red, el
nombre del equipo, la versión de Java y ejecutar una clase auxiliar. Cada opción elige el comando
según el sistema (`cmd.exe /c dir` o `ls -la`, `ipconfig` o `ip addr`). Los argumentos se pasan
por separado en una lista, se puede cambiar el directorio de trabajo con `directory()` comprobando
antes que existe, y se distinguen los tres errores que pide el enunciado: programa que no arranca,
proceso que termina con código distinto de 0 y comando que no existe en ese sistema.

**Módulo 03. Ciclo de vida.** Hace una batería de 7 ejecuciones (tres correctas, un ejecutable
que no existe, un `dir` de una carpeta que no existe, una clase que termina con `System.exit(4)`
y un proceso lento que supera el tiempo máximo). Se usan `waitFor()`, `waitFor(timeout)` y
`isAlive()` antes de `exitValue()`. Cuando se pasa el tiempo se llama a `destroy()`, si sigue vivo a
`destroyForcibly()`, y se espera a que termine. Cada ejecución se guarda en
`logs/historial_ejecuciones.log` con su PID, comando, horas, duración, código y estado.

**Módulo 04. Entrada, salida y registros.** Lee la salida de un comando con
`InputStreamReader` y `BufferedReader`, captura los errores con `getErrorStream()` usando un
programa que falla a propósito y compara los flujos separados con `redirectErrorStream(true)`.
También guarda resultados en fichero en los tres modos (sobrescribir, añadir y errores aparte). Para
la comunicación padre-hijo hice `EcoLector`, que lee líneas y las devuelve en mayúsculas, y termina
al recibir `FIN` o cuando se cierra su entrada. Por último hay una prueba separada de `inheritIO()`.

**Módulo 05. Procesamiento paralelo.** El `Lanzador` comprueba el fichero, lanza cinco procesos
`ProcesadorFichero` (uno por vocal), espera a que terminen, recoge los códigos y lee los ficheros
`Resultado_X.txt`. Se hace de dos maneras, secuencial y concurrente, midiendo con
`System.nanoTime()`, y el resultado se compara con un recuento hecho por el propio programa.

**Módulo 06. Bernstein.** Para cada tarea se introducen las variables que lee y las que escribe.
Por cada pareja se comprueban las tres condiciones y se indica si hay conflicto RAW, WAR o WAW y
con qué variables. Después se muestra la matriz de compatibilidad y el grafo de dependencias por
niveles. El módulo recuerda que es un análisis estático.

**Módulo 07. Planificación de CPU.** Permite introducir procesos (llegada no negativa y ráfaga
mayor que 0) y ejecutar FCFS, SJF, SRTF, Round Robin y prioridades con y sin expropiación. Saca el
diagrama de Gantt en texto, los tiempos de retorno, espera y respuesta con sus medias, y un
comparador de todos los algoritmos. Las pruebas 01 a 10 se pueden lanzar desde el menú y se
comparan automáticamente con mis cálculos a mano.

## 5. Explicación de las decisiones técnicas

La decisión más importante fue hacer una sola clase para lanzar procesos (`EjecutorProcesos`).
Los comandos se crean como una lista de argumentos y nunca juntando texto, así un nombre con
espacios como "Ana Garcia" llega como un único argumento. Para lanzar las clases Java hijas uso la
ruta de Java y el classpath del propio programa (`java.home` y `java.class.path`), de forma que no
hay ninguna ruta de mi ordenador en el código.

El sistema operativo se comprueba solo en `SistemaOperativo`, y el resto de clases le preguntan si
es Windows o Linux. Ahí también está el juego de caracteres para leer la consola: en Windows los
comandos escriben en IBM850 y si lo leía como UTF-8 las tildes salían mal. Los ficheros siempre se
escriben en UTF-8 y los flujos se cierran con try-with-resources.

Para el teclado uso un único `Scanner`, porque si se cierra uno se cierra `System.in` para todo el
programa, y la lectura de números comprueba el rango para que una entrada mal escrita no rompa el
menú.

En el Módulo 05 la parte concurrente hace todos los `start()` antes del primer `waitFor()`; si no,
no habría solapamiento. En el Módulo 07 el simulador avanza el tiempo de uno en uno, que es más
lento que saltar de evento en evento pero se parece mucho a como lo hago a mano y es fácil de
depurar. Las reglas de desempate que he usado son: primero el que llegó antes y luego el ID menor,
la prioridad 1 es la más alta, solo se expropia si el nuevo es estrictamente mejor, y en Round
Robin los que llegan justo al acabar un quantum entran en la cola antes que el proceso expulsado.
El Módulo 07 tiene 19 tests de JUnit porque son cálculos que se pueden comprobar solos.

## 6. Pruebas realizadas y resultados

Todas las salidas están en la carpeta `evidencias/` del proyecto. Las pruebas en Windows las hice
en Windows 11 con Java 21 y 12 núcleos. `mvn clean test package` termina con BUILD SUCCESS y los
19 tests pasan.

Batería del Módulo 03:

| # | Comando | Estado | Código | Tiempo |
|---|---|---|---|---|
| 1 | `hostname` | COMPLETADO | 0 | 75 ms |
| 2 | `java -version` | COMPLETADO | 0 | 140 ms |
| 3 | `ProgramaAuxiliar` con exit 0 | COMPLETADO | 0 | 209 ms |
| 4 | `programa_inexistente_gmm` | ERROR (no arranca) | - | 1 ms |
| 5 | `dir carpeta_inexistente_gmm` | ERROR | 1 | 84 ms |
| 6 | `ProgramaAuxiliar` con exit 4 | ERROR | 4 | 184 ms |
| 7 | `ProcesoLento 30` (límite 3 s) | TIMEOUT | 1 | 3024 ms |

En el Módulo 04 el error controlado se detecta por stderr con código 1, y `EcoLector` termina
bien en los dos casos (con `FIN` y al cerrarse la entrada).

En el Módulo 05, con `datos/texto_prueba.txt` (2 MB), los cinco procesos cuentan A = 171 630,
E = 226 550, I = 94 737, O = 151 033 y U = 65 907, en total 709 857, igual que el recuento de
referencia. La versión secuencial tardó 873,7 ms y la concurrente 257,4 ms, unas 3,4 veces menos.
No llega a ser 5 veces más rápida porque cada proceso tiene que arrancar su propia JVM, que con
un fichero de 2 MB cuesta casi tanto como contar, y porque los cinco leen el mismo fichero a la
vez. También probé una vocal no válida, que termina con código 1 y escribe `Errores_X.txt`.

![Módulo 05 en Windows](../evidencias/capturas/02_modulo5_concurrente_windows.png)

*Figura 1. Módulo 05 en Windows.*

En el Módulo 06 usé el ejemplo P1: a = x + y, P2: b = z * 2, P3: c = a + b, P4: a = z - 1. P1 y P2
son compatibles, P3 depende de los dos por RAW, y P4 choca con P1 (WAW) y con P3 (WAR). Por eso se
pueden hacer en tres pasos (P1 y P2 a la vez, luego P3 y luego P4) en lugar de cuatro.

![Módulo 06](../evidencias/capturas/05_modulo6_matriz_grafo_windows.png)

*Figura 2. Matriz de compatibilidad y grafo del Módulo 06.*

## 7. Comparativa de ejecución en Windows y Linux

Como no tengo un equipo con Linux, lo probé en un contenedor Docker con Ubuntu 24.04 y Java 21
(imagen `maven:3.9-eclipse-temurin-21`, también con 12 núcleos). Copié el proyecto, ejecuté
`mvn clean test package` y luego el jar con las mismas entradas que en Windows. Las salidas están
en `evidencias/linux/`.

| Prueba | Windows | Linux |
|---|---|---|
| Compilación y tests | 19 tests OK | 19 tests OK |
| Listar archivos | `cmd.exe /c dir` | `ls -la` |
| Carpeta inexistente (Módulo 03) | código 1 | código 2 |
| Proceso cancelado por timeout | código 1 | código 143 |
| `hostname` | 75 ms | 20 ms |
| Módulo 05 secuencial / concurrente | 873,7 / 257,4 ms | 866,0 / 270,2 ms |
| Total de vocales | 709 857 | 709 857 |
| Banco de planificación | 16 de 16 | 16 de 16 |

El mismo jar funcionó en los dos sin cambiar nada. Lo que más me llamó la atención fue el código
143 en Linux: es 128 + 15, es decir, el proceso terminó por la señal SIGTERM que envía `destroy()`,
y por eso no hizo falta `destroyForcibly()`. En Windows `destroy()` ya mata el proceso directamente.
Los comandos del sistema arrancan bastante más rápido en Linux, pero en el Módulo 05 los tiempos
son casi iguales porque lo que más pesa es arrancar las JVM. Otra diferencia es que en Linux los
decimales salen con punto, porque `String.format` usa la configuración regional del sistema. Y en
el contenedor no existen las variables `USER` ni `SHELL`, cosa que el Módulo 01 muestra sin dar
error.

![Linux](../evidencias/capturas/06_linux_entorno_y_modulo5.png)

*Figura 3. Versión de Java y Módulo 05 en Linux.*

## 8. Resultados de los ejercicios de planificación

Las 16 ejecuciones del banco (las 8 del enunciado y mis dos pruebas propias) coinciden con lo que
calculé a mano. Las medias son de espera, retorno y primera respuesta.

| Prueba | Algoritmo | Gantt | Espera | Retorno | Respuesta |
|---|---|---|---|---|---|
| 01 | FCFS | P1[0-4] P2[4-7] P3[7-9] P4[9-10] | 3,50 | 6,00 | 3,50 |
| 02 | SJF | P1[0-7] P3[7-8] P2[8-12] P4[12-16] | 4,00 | 8,00 | 4,00 |
| 02 | FCFS | P1[0-7] P2[7-11] P3[11-12] P4[12-16] | 4,75 | 8,75 | 4,75 |
| 03 | RR q=2 | P1[0-2] P2[2-4] P3[4-6] P1[6-8] P2[8-10] P1[10-11] | 4,33 | 8,00 | 1,00 |
| 04 | Prioridad sin exp. | P1[0-4] P2[4-7] P4[7-9] P3[9-10] | 3,50 | 6,00 | 3,50 |
| 05 | Prioridad con exp. | P1[0-2] P2[2-6] P3[6-9] P1[9-14] | 3,00 | 7,67 | 0,67 |
| 06 | RR q=3 | P1[0-3] P2[3-6] P3[6-9] P4[9-12] P1[12-15] P2[15-17] P4[17-19] P1[19-22] | 9,75 | 15,25 | 3,00 |
| 07 | FCFS | P1[0-6] P2[6-8] P3[8-9] | 1,00 | 4,00 | 1,00 |
| 07 | SJF | P1[0-6] P3[6-7] P2[7-9] | 0,67 | 3,67 | 0,67 |
| 08 | SRTF | P1[0-1] P2[1-2] P3[2-4] P2[4-7] P4[7-8] P1[8-17] | 2,50 | 6,75 | 0,25 |
| 09 | FCFS | IDLE[0-2] P1[2-5] P2[5-7] IDLE[7-10] P3[10-12] | 0,67 | 3,00 | 0,67 |
| 09 | RR q=2 | IDLE[0-2] P1[2-4] P2[4-6] P1[6-7] IDLE[7-10] P3[10-12] | 1,00 | 3,33 | 0,33 |
| 10 | FCFS | P1[0-5] P2[5-8] P3[8-11] P4[11-13] | 6,00 | 9,25 | 6,00 |
| 10 | SJF | P4[0-2] P2[2-5] P3[5-8] P1[8-13] | 3,75 | 7,00 | 3,75 |
| 10 | RR q=2 | P1[0-2] P2[2-4] P3[4-6] P4[6-8] P1[8-10] P2[10-11] P3[11-12] P1[12-13] | 7,75 | 11,00 | 3,00 |
| 10 | Prioridad sin exp. | P2[0-3] P1[3-8] P3[8-11] P4[11-13] | 5,50 | 8,75 | 5,50 |

La prueba 09 es la de CPU inactiva: P1(2,3), P2(3,2) y P3(10,2), con huecos de 0 a 2 y de 7 a 10.
La 10 es la de llegadas simultáneas: P3(0,3,2), P1(0,5,2), P4(0,2,3) y P2(0,3,1), metidos
desordenados para comprobar que el desempate por ID los ordena bien.

Como ejemplo de cálculo a mano dejo la prueba 08 (SRTF), que es la que tiene más interrupciones:

| t | Quién está y cuánto le queda | Usa la CPU | Motivo |
|---|---|---|---|
| 0 | P1(10) | P1 | es el único |
| 1 | P1(9), P2(4) | P2 | 4 < 9, expulsa a P1 |
| 2 | P2(3), P1(9), P3(2) | P3 | 2 < 3, expulsa a P2 |
| 4 | P1(9), P2(3) | P2 | P3 ha terminado |
| 6 | P2(1), P1(9), P4(1) | P2 | empate a 1, no se expulsa |
| 7 | P1(9), P4(1) | P4 | termina en 8 |
| 8 | P1(9) | P1 | termina en 17 |

| Proceso | Llegada | Ráfaga | Fin | Retorno | Espera | Respuesta |
|---|---|---|---|---|---|---|
| P1 | 0 | 10 | 17 | 17 | 7 | 0 |
| P2 | 1 | 4 | 7 | 6 | 2 | 0 |
| P3 | 2 | 2 | 4 | 2 | 0 | 0 |
| P4 | 6 | 1 | 8 | 2 | 1 | 1 |
| Media | | | | 6,75 | 2,50 | 0,25 |

En t = 6 hay un empate entre P2 y P4. Aunque se expulsara en caso de empate, ganaría igualmente P2
porque llegó antes, así que el resultado no cambia. Donde sí importa la regla es en la prueba 06:
en t = 3 llega P4 justo cuando P1 acaba su quantum. Si P1 se pusiera en la cola antes que P4, la
espera media pasaría de 9,75 a 10,00.

![Prueba 08](../evidencias/capturas/03_modulo7_prueba08_srtf_windows.png)

*Figura 4. Prueba 08 en el simulador, con el contraste con el cálculo a mano.*

Comparando los resultados: SJF mejora la espera frente a FCFS (4,00 frente a 4,75 en la 02), pero
un proceso largo puede quedarse esperando mucho. Round Robin da muy buena primera respuesta pero
peor retorno, porque los procesos largos se cortan muchas veces. Los algoritmos con expropiación
bajan mucho la respuesta (0,25 en la 08). No hay uno que sea el mejor siempre; depende de qué
interese más.

## 9. Incidencias encontradas y soluciones aplicadas

- Al leer la salida de `dir` en Windows las tildes salían como símbolos raros. Era porque la
  consola de Windows usa IBM850 y yo lo leía como UTF-8. Lo arreglé eligiendo el juego de
  caracteres según el sistema.
- En el Módulo 01 la variable PATH aparecía como "no definida" en Windows. Resulta que allí se
  llama `Path` y el mapa de `ProcessBuilder.environment()` distingue mayúsculas, así que ahora se
  busca sin distinguirlas.
- Al automatizar las pruebas metiendo la entrada con una tubería de PowerShell, la primera opción
  del menú fallaba porque PowerShell añade un BOM al principio. Lo solucioné pasando la entrada
  desde un fichero UTF-8 sin BOM.
- Para lanzar las clases hijas hace falta saber dónde están compiladas. Escribir esa ruta en el
  código solo funcionaría en mi ordenador, así que se usa el classpath del propio programa.
- Si se llama a `exitValue()` con el proceso todavía vivo salta `IllegalThreadStateException`, así
  que antes se comprueba con `isAlive()` o se espera con `waitFor()`.
- Para probar en Linux sin tener un equipo con Linux usé un contenedor Docker. Ahí vi que los
  códigos de salida no coinciden con los de Windows (143 y 2), pero no es un fallo: el programa
  guarda el código que devuelve cada sistema y el estado se decide igual en los dos.

## 10. Conclusiones personales y posibles mejoras

Con este proyecto he entendido mucho mejor la diferencia entre un programa y un proceso. Hasta
ahora no había tenido que preocuparme de que un proceso hijo tiene su propia salida y su propia
entrada, y que si el padre no las lee el hijo se puede quedar bloqueado.

Lo que más me ha sorprendido es que repartir el trabajo entre procesos no siempre compensa tanto
como parece. Con cinco procesos esperaba que fuera cinco veces más rápido y se quedó en algo más de
tres, porque arrancar cada JVM tiene un coste. También me ha servido probarlo en Linux: el código
era el mismo y funcionó, y las diferencias que salieron eran del sistema y no del programa.

La parte de planificación me costó más por los empates. Al hacer los cálculos a mano vi que, según
el orden que eligiera, el Gantt podía salir distinto (como en la prueba 06), y eso me hizo entender
por qué el enunciado insiste tanto en el criterio de desempate.

Como mejoras, me gustaría poder cargar los procesos de planificación desde un fichero de
`datos/planificacion/`, leer la salida y los errores de los hijos en hilos separados para procesos
que escriben mucho, y probarlo también en un Linux real además del contenedor.
