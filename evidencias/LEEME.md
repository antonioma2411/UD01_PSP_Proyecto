# Evidencias de funcionamiento (Entregable C)

Salidas reales de GMM-Java obtenidas el 09/12/2026 en Windows 11 (Java 21, 12 núcleos),
ejecutando el programa desde la carpeta del proyecto con la entrada redirigida desde un
fichero de texto (cada fichero contiene todo lo que mostró la consola, menús incluidos).

## planificacion/ (Módulo 07)

| Fichero | Contenido |
|---|---|
| `Prueba_01.txt` … `Prueba_08.txt` | Los 8 ejercicios del banco de pruebas del enunciado: Gantt, tabla de métricas y contraste con el cálculo a mano |
| `Prueba_09.txt` | Prueba propia 1: FCFS y RR q=2 con intervalos de CPU inactiva (IDLE) |
| `Prueba_10.txt` | Prueba propia 2: cuatro procesos que llegan a la vez en t=0 (desempate por ID) |
| `Banco_comprobacion_completa.txt` | Opción [7]: las 16 ejecuciones del banco contrastadas con el cálculo a mano → 16 de 16 OK |
| `Comparador_prueba01.txt` | Comparador de algoritmos (M7.5) sobre los procesos de la prueba 01 con q=2 |

## procesamiento_concurrente/ (Módulo 05)

| Fichero | Contenido |
|---|---|
| `Resultado_A.txt` … `Resultado_U.txt` | Fichero escrito por cada proceso `ProcesadorFichero` (vocal, apariciones, tiempo, PID) |
| `Errores_A.txt` … `Errores_U.txt` | Ficheros de errores de cada proceso (vacíos: no hubo errores) |
| `Errores_X.txt` | Prueba de error controlado (vocal no válida, código de salida 1) |
| `Tiempos_secuencial_vs_concurrente.txt` | Tabla de tiempos de las dos modalidades y resumen final |

## modulos/

| Fichero | Módulo |
|---|---|
| `modulo1_Informacion_sistema.txt` | 01 · Monitor de entorno |
| `modulo2_Ejecutor_comandos.txt` | 02 · Ejecutor multiplataforma (dir, hostname, java -version, clase auxiliar, cambio de directorio y los 3 tipos de error) |
| `modulo3_Ciclo_vida_procesos.txt` | 03 · Batería de 7 ejecuciones, esperas y cancelación por timeout |
| `modulo4_Entrada_salida_logs.txt` | 04 · Captura de flujos, redirectErrorStream, ficheros, EcoLector e inheritIO |
| `modulo5_Procesamiento_paralelo.txt` | 05 · Análisis completo de `datos/texto_prueba.txt` y prueba de error |
| `modulo6_Bernstein.txt` | 06 · Ejemplo de 4 tareas: diagnóstico, matriz y grafo |
| `modulo8_Historial_ejecuciones.txt` | Opción [8] · Historial de ejecuciones registradas |

La opción "Mostrar información de red" del módulo 02 no se ha guardado para no publicar
las direcciones de red del equipo.

## linux/

Misma prueba en Linux: contenedor Docker `maven:3.9-eclipse-temurin-21` (Ubuntu 24.04.5 LTS,
OpenJDK Temurin 21.0.12, 12 núcleos) con `mvn clean test package` (19 tests OK) y
`java -jar target/gmm-java-1.0.jar` usando las mismas entradas que en Windows.

| Fichero | Contenido |
|---|---|
| `entorno_linux.txt` | `uname -a`, distribución, `java -version` y `nproc` |
| `modulo1_…` … `modulo5_…` | Módulos 01 a 05 en Linux (`ls -la`, `hostname`, SIGTERM con código 143…) |
| `planificacion_Banco_comprobacion_completa.txt` | Banco de pruebas en Linux: 16 de 16 OK |
| `procesamiento_concurrente/` | `Resultado_A..U.txt` y `Errores_*.txt` generados en Linux |

## capturas/

Imágenes de las salidas reales anteriores con formato de terminal, para la memoria técnica:
menú principal, Módulo 05, Prueba 08 (SRTF), banco 16/16, Módulo 06 y dos de Linux.

## ficheros_modulo4/ y logs/

Copias de los ficheros generados por el programa (`resultados/` y `logs/` no se suben a Git
porque se regeneran en cada ejecución): modos sobrescribir / añadir / errores aparte del
Módulo 04, `historial_ejecuciones.log` y `errores_procesos.log`.
