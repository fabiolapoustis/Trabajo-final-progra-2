# CineUTN · Sistema de reservas de un cine

Segundo Trabajo Final · Programación 2 · UTN FRA · 2026
Aplicación de escritorio en **Java + JavaFX** con persistencia por **serialización**. Es un proyecto **NetBeans con Ant**.

---

## 1. Requisitos (dependencias)

| Componente | Versión usada | Notas |
|---|---|---|
| JDK | 27 (funciona desde 21) | El proyecto compila con `source/target = 21`. |
| JavaFX SDK | 27.0.1.1 | Descargado de https://gluonhq.com/products/javafx/ (no viene con el JDK). |
| NetBeans | cualquiera reciente | Proyecto *Java with Ant*. |
| Ant | el que trae NetBeans | Opcional por consola. |

No usa librerías externas, base de datos ni JPA.

## 2. Configurar la ruta de JavaFX (una sola vez)

La ruta está en **`nbproject/project.properties`**, primera línea útil:

```properties
javafx.lib=C:/Users/fabiola/OneDrive/Desktop/javafx-sdk-27.0.1.1/lib
```

Si el SDK está en otra carpeta (por ejemplo, en la PC de otro integrante), cambiar solo esa línea, **usando barras `/`**. De ahí salen:
- el *classpath* de compilación (`javac.classpath`), y
- las opciones de VM para ejecutar: `--module-path "${javafx.lib}" --add-modules javafx.controls,javafx.fxml`.

Si la ruta está mal, Ant lo avisa con un mensaje claro antes de compilar.

## 3. Ejecutar

**En NetBeans:** `File → Open Project…` → elegir la carpeta `CineUTN` → **Run** (F6).
La clase principal es `cine.Lanzador`.

**Por consola** (desde la carpeta del proyecto):

```bash
ant run          # compila y abre la aplicación
ant verificar    # corre los casos de verificación (sin ventana)
ant clean jar    # genera dist/CineUTN.jar
```

Para ejecutar el `.jar`:

```bash
java --module-path "C:/ruta/javafx-sdk-27.0.1.1/lib" --add-modules javafx.controls,javafx.fxml -jar dist/CineUTN.jar
```

## 4. Ubicación de los archivos

| Archivo | Ubicación | Para qué |
|---|---|---|
| `cine.dat` | `datos/cine.dat` dentro de la carpeta desde la que se ejecuta (en NetBeans, la del proyecto) | **Almacenamiento principal**: todo el estado del cine serializado. |
| `cine.dat.tmp` | misma carpeta (transitorio) | Se escribe primero acá y recién después reemplaza a `cine.dat`. |
| `reservas-*.csv` | donde elija el usuario (por defecto, `datos/`) | Exportación para consulta. No modifica nada. |

La ruta exacta se ve en la barra inferior del panel del administrador.
Para usar otra carpeta: opción de VM `-Dcine.datos=C:/otra/carpeta`.

## 5. Carga inicial

- **Primer inicio** (no existe `datos/cine.dat`): se crea un estado inicial válido con datos de demostración y se guarda. Incluye 3 salas de **36 butacas** (6 filas A-F × 6), 5 películas (una dada de baja), 12 funciones para **mañana y pasado mañana** y 5 reservas (una cancelada).
- **Inicios siguientes:** se recupera el archivo serializado con todas sus relaciones.
- **Archivo dañado o ilegible:** se informa el error y la aplicación se cierra **sin sobrescribir** el archivo.
- **Volver a empezar** (por ejemplo, el día de la defensa, para tener funciones futuras): cerrar la aplicación, borrar `datos/cine.dat` y volver a abrirla.

## 6. Uso rápido

Al abrir se ve un único recuadro con el botón **Ingresar como usuario** y, más chico abajo, **Ingresar como administrador**, que despliega el campo de contraseña:

| Rol | Contraseña | Menú lateral |
|---|---|---|
| **Usuario** (cliente) | ninguna | Cartelera · Consultar · botón *Iniciar como admin* |
| **Administrador** | `admin` | Cartelera · Reservas · Películas · Salas · botón *Cerrar sesión* |

**Usuario: comprar entradas**
1. **Cartelera:** una fila por película (género, duración, cantidad de funciones y próxima función), con filtros por película y por fecha. El botón **Ver funciones y reservar** abre la película.
   - **Funciones de la película:** todas sus funciones por fecha, horario y sala, con precio, butacas libres y el botón **Reservar**. Se puede filtrar por fecha.
2. **Butacas:** la pantalla y las 36 butacas: blancas = disponibles, de color = seleccionadas, tachadas = no disponibles. Al costado, el resumen de la reserva. *Continuar →*.
3. **Tus datos:** nombre y apellido, DNI y tipo de entrada de cada butaca. Muestra butacas, día, horario, sala y el total. Se puede **Cancelar reserva** (descarta todo y vuelve a la cartelera) o volver a las butacas.
4. **Confirmá tu reserva:** todos los datos y la pregunta *¿Querés confirmar la reserva?* → **Sí, reservar**.
5. **Resultado:** *¡Reserva confirmada!* con el código, o *No se pudo completar la reserva* con el motivo (por ejemplo, alguien reservó la misma butaca antes).
6. **Consultar:** ingresar el DNI para ver tus reservas. Al elegir una aparece el detalle debajo, con **Cancelar esta reserva** (si todavía no empezó) y **✕ Cerrar**. Al cancelar, el detalle se cierra solo y la lista queda actualizada.

**Administrador**
1. **Cartelera:** se elige una **película del catálogo** (las registradas en *Películas*) y se le agregan funciones con **sala, fecha, horario y precio**. La duración sale de la película y se muestra la hora de fin. Debajo, la tabla muestra las funciones de esa película (o todas, con *Ver todas las funciones*), con su ocupación. Si la sala ya tiene otra función en ese horario, se rechaza. También permite cambiar el precio y **dar de baja** o **dar de alta** una función (con confirmación).
2. **Reservas:** árbol **Película → Día → Función (sala y ocupación) → Reservas**, con filtros por sala y película, resumen de entradas vendidas y recaudación, cancelación y exportación a CSV.
3. **Películas** (el catálogo: se registran acá antes de programarlas) y **Salas:** registrar, modificar y dar de baja o de alta (con confirmación).

**Colores:** la aplicación usa una única paleta, "Pochoclo" (bordó, crema y amarillo), definida en `src/cine/ui/estilos.css`.

Todas las operaciones se **guardan automáticamente**. Si el guardado falla, la operación se deshace y se informa el error.

## 7. Estructura

```
CineUTN/
├─ build.xml                 Ant (importa nbproject/build-impl.xml y agrega "verificar")
├─ nbproject/                Configuración NetBeans (project.properties = ruta JavaFX)
├─ src/cine/
│  ├─ App.java, Lanzador.java
│  ├─ modelo/                Entidades y reglas del dominio
│  ├─ servicio/              Casos de uso (confirmar, cancelar, programar…)
│  ├─ persistencia/          Repositorio genérico, serialización, CSV
│  ├─ excepciones/           NegocioException / PersistenciaException
│  ├─ ui/                    Navegador, ingreso, paneles por rol, pantallas (vistas/*.fxml) y estilos.css
│  └─ verificacion/          VerificacionCasos (casos mínimos de la consigna)
└─ docs/
   ├─ INFORME.md             Decisiones de diseño y conceptos aplicados
   ├─ CASOS_DE_VERIFICACION.md
   ├─ diagrama-clases.png / .svg / .puml
   └─ evidencias/            Capturas, salida de la verificación y CSV de ejemplo
```
