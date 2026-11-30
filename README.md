# Simulador de Eventos Discretos (DES)

Este proyecto es un motor de simulación de eventos discretos escrito en Java. Está diseñado bajo una arquitectura desacoplada para permitir la modelización y simulación de distintos problemas y sistemas de colas.

La arquitectura se basa en la inyección dinámica de componentes a través de un archivo XML, utilizando la API de *Reflection* de Java para vincular e instanciar dinámicamente las clases del modelo sin necesidad de recompilar el paquete del motor.

---

## 1. Arquitectura del Motor (Paquete `des`)

El motor de simulación está contenido en el paquete `des`. **Estas clases representan el núcleo genérico y no estan hechas para ser modificadas**:

*   **`ProgramaPrincipal`**: Punto de entrada de la aplicación. Gestiona el ciclo de vida y la ejecución del bucle principal de simulación (`do-while`).
*   **`ConfiguradorXML`**: Encargado de leer `configuracion.xml` y cargar e instanciar dinámicamente las clases concretas del modelo y la condición de parada por reflexión.
*   **`RelojDeSimulacion`**: Administra la variable de tiempo virtual de la simulación ($t$).
*   **`ListaDeEventos`**: Administra la *Future Event List* (FEL) de sucesos futuros ordenados por el menor tiempo de ocurrencia.
*   **`RutinaDeTiempo`**: Sincroniza la lista de eventos con el avance del reloj simulado.
*   **`RutinaDeInicializacion`**: Configura las variables del motor y del modelo a su estado en $t = 0$.
*   **Clases Base Abstractas (Puntos de Extensión)**:
    *   `EstadoDelSistema`: Atributos y variables de estado del modelo.
    *   `ContadoresEstadisticos`: Acumuladores de métricas de rendimiento.
    *   `Evento`: Clase base para cada suceso con firma abstracta `rutinaDeEvento()`.
    *   `LibreriaDeRutinas`: Generador de variables aleatorias.
    *   `GeneradorDeReportes`: Procesamiento final e impresión de métricas.

---

## 2. Diagrama de Diseño (UML)

### A. Diagrama de Clases UML
```mermaid
classDiagram
    namespace des {
        class ProgramaPrincipal {
            -EstadoDelSistema modelo$
            -ContadoresEstadisticos contadores$
            -GeneradorDeReportes reporte$
            -LibreriaDeRutinas libreria$
            -ListaDeEventos eventos$
            -ConfiguradorXML configurador$
            +ProgramaPrincipal()
            +main(args: String[]) void$
            -crearComponentesDependientes() void$
            -terminoLaSimulacion(reloj: RelojDeSimulacion, contadores: ContadoresEstadisticos) boolean$
        }

        class ConfiguradorXML {
            -EstadoDelSistema modelo
            -ContadoresEstadisticos contadores
            -GeneradorDeReportes reporte
            -LibreriaDeRutinas libreria
            -Evento eventoInicial
            -String tipoFin
            -double valorFin
            -String metodoContadorFin
            +ConfiguradorXML()
            +cargarConfiguracion(rutaXML: String) void
            +getModelo() EstadoDelSistema
            +getContadores() ContadoresEstadisticos
            +getReporte() GeneradorDeReportes
            +getLibreria() LibreriaDeRutinas
            +getEventoInicial() Evento
            +getTipoFin() String
            +getValorFin() double
            +getMetodoContadorFin() String
        }

        class RelojDeSimulacion {
            -double valor
            +RelojDeSimulacion()
            +inicializar() void
            +actualizar(valor: double) void
            +getValor() double
        }

        class Evento {
            <<abstract>>
            -double tiempoQueFaltaParaQueOcurra
            -double tiempoDeOcurrencia
            +Evento(saltoDeTiempo: double)
            +getTiempoDeOcurrencia() double
            +getTiempoQueFaltaParaQueOcurra() double
            +setTiempoDeOcurrencia(tiempoDeReloj: double) void
            -setTiempoQueFaltaParaQueOcurra(saltoDeTiempo: double) void
            +refreshTiempo(elapsedTime: double) void
            +rutinaDeEvento(modelo: EstadoDelSistema, contadores: ContadoresEstadisticos, eventos: ListaDeEventos, libreria: LibreriaDeRutinas)* void
        }

        class ListaDeEventos {
            #List~Evento~ lista
            #Evento primerEvento
            +ListaDeEventos(primerEvento: Evento)
            +inicializar() void
            +obtenerMasInminente() Evento
            -actualizarListado(tiempoTranscurrido: double) void
            +agregar(nuevoEvento: Evento) void
        }

        class EstadoDelSistema {
            <<abstract>>
            +EstadoDelSistema()
            +inicializar()* void
        }

        class ContadoresEstadisticos {
            <<abstract>>
            +ContadoresEstadisticos()
            +inicializar()* void
        }

        class LibreriaDeRutinas {
            <<abstract>>
            +LibreriaDeRutinas()
        }

        class GeneradorDeReportes {
            <<abstract>>
            +GeneradorDeReportes()
            +run(contadores: ContadoresEstadisticos)* void
        }

        class RutinaDeInicializacion {
            +RutinaDeInicializacion()
            +run(reloj: RelojDeSimulacion, modelo: EstadoDelSistema, contadores: ContadoresEstadisticos, eventos: ListaDeEventos, libreria: LibreriaDeRutinas) void
        }

        class RutinaDeTiempo {
            +RutinaDeTiempo()
            +run(eventos: ListaDeEventos, reloj: RelojDeSimulacion) Evento
        }
    }

    %% Relaciones
    ProgramaPrincipal ..> ConfiguradorXML : Instancia y consulta
    ProgramaPrincipal ..> RutinaDeInicializacion : Ejecuta
    ProgramaPrincipal ..> RutinaDeTiempo : Ejecuta ciclo
    ProgramaPrincipal --> RelojDeSimulacion : Utiliza
    ProgramaPrincipal --> ListaDeEventos : Utiliza
    ProgramaPrincipal --> EstadoDelSistema : Ref. Polimórfica
    ProgramaPrincipal --> ContadoresEstadisticos : Ref. Polimórfica
    ProgramaPrincipal --> GeneradorDeReportes : Ref. Polimórfica
    ProgramaPrincipal --> LibreriaDeRutinas : Ref. Polimórfica

    ConfiguradorXML --> EstadoDelSistema : Instancia vía Reflection
    ConfiguradorXML --> ContadoresEstadisticos : Instancia vía Reflection
    ConfiguradorXML --> GeneradorDeReportes : Instancia vía Reflection
    ConfiguradorXML --> LibreriaDeRutinas : Instancia vía Reflection
    ConfiguradorXML --> Evento : Instancia evento inicial

    ListaDeEventos "1" o-- "*" Evento : Contiene listado activo
    ListaDeEventos --> Evento : primerEvento

    RutinaDeInicializacion ..> RelojDeSimulacion : Reinicia a 0
    RutinaDeInicializacion ..> EstadoDelSistema : Inicializa
    RutinaDeInicializacion ..> ContadoresEstadisticos : Inicializa
    RutinaDeInicializacion ..> ListaDeEventos : Inicializa

    RutinaDeTiempo ..> ListaDeEventos : Extrae evento mas inminente
    RutinaDeTiempo ..> RelojDeSimulacion : Avanza tiempo

    Evento ..> EstadoDelSistema : Modifica en rutinaDeEvento
    Evento ..> ContadoresEstadisticos : Actualiza métricas en rutinaDeEvento
    Evento ..> ListaDeEventos : Agenda nuevos eventos en rutinaDeEvento
    Evento ..> LibreriaDeRutinas : Genera muestras aleatorias en rutinaDeEvento

    GeneradorDeReportes ..> ContadoresEstadisticos : Procesa métricas finales

```

---

## 3. ¿Cómo implementar una nueva simulación?

### Paso 1: Crear los paquetes y clases concretas
1. **Crear un paquete nuevo:** Crea un paquete para tu problema, por ejemplo: `ejercicio1`.
2. **Heredar de los componentes base:** Implementa las clases concretas heredando de las abstractas del paquete `des`:
   *   `EstadoDelSistema` (ej. `ejercicio1.estadoDelSistema.Ejercicio1`)
   *   `ContadoresEstadisticos` (ej. `ejercicio1.componentesPropios.ContadoresEstadisticosEjercicio1`)
   *   `LibreriaDeRutinas` (ej. `ejercicio1.componentesPropios.LibreriaDeRutinasEjercicio1`)
   *   `GeneradorDeReportes` (ej. `ejercicio1.componentesPropios.GeneradorDeReportesEjercicio1`)
3. **Crear los Eventos:** Crea clases que hereden de `Evento` (ej. `ejercicio1.eventos.EventoArribarACola`), implementando su correspondiente lógica en el método `rutinaDeEvento()`.

### Paso 2: Configurar `configuracion.xml`
Vincula tus clases del modelo con el motor genérico configurándolas en el archivo XML de la raíz:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<simulacion>
    <!-- 1. Clases concretas del modelo -->
    <modelo>ejercicio1.estadoDelSistema.Ejercicio1</modelo>
    <contadores>ejercicio1.componentesPropios.ContadoresEstadisticosEjercicio1</contadores>
    <reporte>ejercicio1.componentesPropios.GeneradorDeReportesEjercicio1</reporte>
    <libreria>ejercicio1.componentesPropios.LibreriaDeRutinasEjercicio1</libreria>
    
    <!-- 2. Evento inicial  -->
    <eventoInicial>
        <clase>ejercicio1.eventos.EventoArribarACola</clase>
        <metodoTiempo>tiempoEntreArribosSolicitudes</metodoTiempo>
    </eventoInicial>
    
    <!-- 3. Condición de fin de simulación (tipo: tiempo o cantidad) -->
    <condicionFin>
        <tipo>tiempo</tipo>
        <valor>1000</valor>
        <!-- Dejar vacío si el tipo es tiempo. Si es de tipo cantidad, se debe colocar el nombre del método de la clase contadores que devuelve el valor que funciona como umbral para que se detenga la simulación.  -->
        <metodoContador></metodoContador> 
    </condicionFin>
</simulacion>
```

### Paso 3: Ejecutar la simulación
1. Ejecuta el método `main()` de la clase [ProgramaPrincipal.java](file:///c:/Users/Pc/Documents/UTN/Beca/simuladorJava/des/ProgramaPrincipal.java).
2. El simulador cargará el XML, instanciará los componentes dinámicamente y computará la simulación hasta cumplir con la condición de fin especificada.

---

## 4. Requisitos y Notas de Implementación
*   **Nombres y mayúsculas:** Las rutas en el XML no son sensibles a mayúsculas y minúsculas y deben coincidir exactamente con los nombres de paquete y clase en Java.
*   **Tipo de finalización:** La etiqueta de tipo de finalización no es sensible a mayúsculas y minúsculas.

---

## 5. Documentación Javadoc

El proyecto cuenta con documentación para que puedas comprender fácilmente la finalidad, rol y fase de ejecución de cada una de las clases y métodos principales en el paquete base `des`.

### Cómo generar y visualizar la documentación

Para generar la página web interactiva con la documentación (usando las etiquetas personalizadas de este simulador), abre una terminal en la carpeta principal del proyecto (donde se ubica este archivo) y ejecuta el siguiente comando:

```bash
javadoc -d javadoc -sourcepath . -subpackages des -windowtitle "Documentación DESKit" -tag Objective:a:"Objetivo:" -tag role:a:"Rol:" -tag simulationPhase:a:"Fase de Simulación:" -tag xmlBinding:a:"Etiqueta XML:"
```

Una vez que termine, verás que se creó una carpeta llamada `javadoc`. Sólo tienes que abrir el archivo `index.html` contenido en ella con tu navegador web preferido para empezar a navegar por la documentación interactiva.

---

## 6. Enlaces Útiles

*   **Ejemplo resuelto:** https://github.com/SofiaBolea/Ejemplo-DESKit
*   **Sitio web oficial:** https://github.com/SofiaBolea/Web-DESKit

---

## Modelo del frigorífico

Recorrido del animal: clasificación → faena (una máquina por categoría) → inspección de media res → antecámara si la cámara está llena → cámara → sorteo de destino. Mercado interno (70 %) sale por almacenamiento y despacho interno; exportación (30 %) pasa por desposte, envasado e inspección de exportación y sale por contenedor y despacho de exportación (el 10 % rechazado sale por despacho interno). Los despachos no tienen tiempo.

- **Corrida:** arranca vacía, una semana de calentamiento (0 a 10.080 min) y una semana de medición. Se miden solo los animales que llegan en la semana de medición (cohorte) y la corrida termina cuando sale el último (`configuracion.xml`, fin por `cantidad` con `finCohorte`).
- **Variable principal:** tiempo en sistema sin el enfriamiento, en horas. También se informa el tiempo total, por grupo de salida, la espera por cámara y por máquina, el uso de cada estación, la ocupación de la cámara y la espera máxima en la antecámara de la cohorte (criterio de 6 h).
- **Parámetros** (`-Dclave=valor`, ver `ParametrosFrigorifico`):

| Parámetro | Qué es | Base |
|---|---|---|
| `semilla` | Semilla de la réplica | 1 |
| `camara` | Capacidad de la cámara (animales) | 600 |
| `inspeccion` | Puestos de inspección de media res | 1 |
| `colaInspeccion` | Animales que pueden esperar antes de la inspección; al llenarse bloquea la faena | 5 |
| `antecamara` | Capacidad de la antecámara (animales) | 20 |
| `desposte` | Puestos de desposte | 2 |
| `envasado` | Puestos de envasado | 2 |
| `clasificacion` | Puestos de clasificación | 1 |
| `inspeccionExportacion` | Puestos de inspección de exportación | 2 |
| `carga` | Factor que multiplica la tasa de llegadas (1.0 actual, 1.5 = +50 %) | 1.0 |
| `csv` | Archivo de resultados | `resultados.csv` |
| `config` | Nombre de la corrida (primera columna del CSV) | `base` |

### Correr una simulación

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem des, frigorifico -Recurse -Filter *.java).FullName
java -Dsemilla=1 -cp bin des.ProgramaPrincipal
```

### Correr los experimentos

Son los mismos dos diseños que se corrieron en SIMIO. Cada configuración se corre con sus parámetros (`-D`) y una semilla por réplica:

| Diseño | Factores y niveles | Fijos | Réplicas |
|---|---|---|---|
| Exploratorio 2^5 | cámara 200/300, inspección 1/2, desposte 2/3, cola de la inspección 20/40, envasado 1/2 | carga 1.0 | semillas 1 a 5 (160 corridas) |
| Multifactorial 5 × 2 × 2 | cámara 200/250/300/350/400, inspección 1/2, carga 1.0/1.5 | desposte 2, envasado 2, cola de la inspección 5 | semillas 1 a 10 (200 corridas) |

Cada corrida agrega una fila al CSV indicado en `csv`. Por ejemplo, el multifactorial completo, después de compilar:

```powershell
foreach ($camara in 200, 250, 300, 350, 400) { foreach ($inspeccion in 1, 2) { foreach ($carga in "1.0", "1.5") { foreach ($s in 1..10) {
    java "-Dconfig=c$camara-i$inspeccion-x$carga" "-Dcamara=$camara" "-Dinspeccion=$inspeccion" "-Dcarga=$carga" "-Dsemilla=$s" "-Dcsv=resultados_multifactorial.csv" -cp bin des.ProgramaPrincipal | Out-Null
} } } }
```

El exploratorio se corre igual, recorriendo `camara`, `inspeccion`, `desposte`, `colaInspeccion` y `envasado` con `-Dcarga=1.0` y semillas 1 a 5. El valor de `config` es el nombre de la configuración en la primera columna del CSV.

Cada proceso aleatorio (llegadas, servicios, enfriamiento, destinos) tiene su propio generador. Con la misma semilla, todas las configuraciones reciben las mismas llegadas, los mismos enfriamientos y los mismos destinos; los tiempos de servicio comparten un generador, así que los números aleatorios comunes son parciales.

El modelo de SIMIO y sus resultados no están en este repositorio: se entregan aparte, junto con el informe.
