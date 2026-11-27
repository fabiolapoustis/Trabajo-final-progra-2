# Informe de diseño · Sistema de reservas de un cine

Programación 2 · Segundo Trabajo Final · UTN FRA · 2026

## 1. Arquitectura en capas

| Paquete | Responsabilidad | Clases principales |
|---|---|---|
| `cine.modelo` | Entidades, relaciones y reglas propias de cada objeto | `Pelicula`, `Sala`, `Butaca`, `Funcion`, `Cliente`, `Reserva`, `Entrada` (+ subclases) |
| `cine.servicio` | Casos de uso que coordinan varias entidades | `ServicioPeliculas`, `ServicioSalas`, `ServicioFunciones`, `ServicioReservas`, `ContextoCine` |
| `cine.persistencia` | Archivos: serialización, recuperación y exportación CSV | `EstadoCine`, `Repositorio<K,T>`, `AlmacenArchivoSerializado`, `ExportadorCsv` |
| `cine.ui` | Pantallas JavaFX (FXML), navegación y atención de eventos | `Navegador`, `AccesoController`, `PanelController`, `ReservaEnCurso`, `*Controller`, `vistas/*.fxml` |
| `cine.excepciones` | Tipos de error | `NegocioException`, `PersistenciaException` |

**Regla de dependencia:** `ui → servicio → modelo/persistencia`. Los controladores no contienen reglas de negocio: leen los campos, llaman a un servicio y muestran el resultado o el error. Por ejemplo, `ConfirmacionController.reservar()` delega todo en `ServicioReservas.confirmar(...)`.

Los controladores reciben los servicios y el navegador **por constructor**. `FabricaControladores` es la *controller factory* del `FXMLLoader` que se encarga de pasárselos. Así ningún controlador crea servicios ni toca archivos.

### Interfaz y navegación

- **Ingreso por rol.** `Acceso.fxml` muestra un único recuadro con *Ingresar como usuario* y, debajo, *Ingresar como administrador*, que despliega el campo de contraseña. `ServicioAcceso` valida la contraseña del administrador (`admin`) y devuelve el `Rol`. La consigna no pide autenticación: esto solo separa las pantallas de cada perfil.
- **Paneles.** `PanelUsuario.fxml` (Cartelera, Consultar) y `PanelAdmin.fxml` (Cartelera, Reservas, Películas, Salas) comparten `PanelController`. Cada botón del menú indica en su `userData` a qué `Seccion` lleva.
- **Navegación.** `Navegador` cambia lo que se ve: la pantalla de ingreso, el panel del rol y cada pantalla dentro del contenido. Cada pantalla se carga de nuevo al mostrarse, así siempre lee los datos actuales.
- **Compra del usuario:** Cartelera (una fila por película, con `ServicioFunciones.peliculasEnCartelera`) → Funciones de la película (`funcionesDePelicula`) → Butacas → Tus datos → Confirmación → Resultado (éxito o error). El borrador `ReservaEnCurso` guarda lo elegido entre pasos: no es una reserva y no bloquea butacas. *Cancelar reserva* lo descarta.
- **Administrador.** En *Cartelera* se elige una película del catálogo y se le agregan funciones con `ServicioFunciones.programar(...)`, que valida película y sala activas, fecha futura y que no haya superposición en la sala. *Películas* administra el catálogo. *Reservas* agrupa con `TreeMap` (película → día) y muestra un `TreeTableView` de cuatro niveles.
- **Errores.**
  - De negocio: banda dentro de la pantalla (`Avisos`), que conserva los datos, o pantalla de *Resultado* con el motivo.
  - De archivo: diálogo aparte o resultado *"Error al guardar los datos"*, que aclara que la reserva no se realizó.
- **Estilos.** Una sola hoja, `estilos.css`, con la paleta "Pochoclo". Los colores se definen una vez como variables (`-c-acento`, `-c-menu`…) en `.root`, y el resto de las reglas las usan.

## 2. Recorrido de una operación: de la interfaz al archivo

Ejemplo: confirmar una reserva.

1. **Interfaz · Butacas.** El usuario hace clic en butacas del `GridPane` (`ButacasController`). Solo se guardan en el borrador `ReservaEnCurso`: **la selección no es una reserva**.
2. **Interfaz · Tus datos.** Nombre, DNI y tipo de cada entrada. El total sale de `cotizar(...)` (precios por polimorfismo, sin guardar nada). *Continuar* valida con `validarDatosCliente(...)`.
3. **Interfaz · Confirmación.** Muestra todo y pregunta si se quiere reservar. *Sí, reservar* llama al servicio (`ConfirmacionController.reservar()`).
4. **Servicio.** `ServicioReservas.confirmar(...)` ejecuta una lambda dentro de `ContextoCine.ejecutarYGuardar(...)`:
   - función existente, activa y que no comenzó (`Funcion.yaComenzo`);
   - butacas existentes en la sala, no repetidas y no ocupadas *en esa función*;
   - cliente válido (se registra o se actualizan sus datos);
   - `new Reserva(código, cliente, función, entradas, ahora)`: el constructor vuelve a validar y congela el importe.
5. **Persistencia.** `ContextoCine` guarda el `EstadoCine` completo con `AlmacenArchivoSerializado.guardar()`: escribe `cine.dat.tmp` y lo mueve sobre `cine.dat`.
6. **Resultado.** Solo si el guardado terminó bien, el `Navegador` muestra *¡Reserva confirmada!* con el código. Si algo falla, `ContextoCine` restaura la copia en memoria tomada antes de la operación y relanza la excepción. La pantalla de Resultado muestra el error según su tipo (`NegocioException` o `PersistenciaException`) y ofrece volver a las butacas sin perder lo cargado.

## 3. Decisiones de diseño

- **La disponibilidad pertenece a la función, no a la butaca.** `Butaca` es inmutable y no tiene un campo "ocupada". Las ocupadas de una función se calculan a partir de sus reservas confirmadas (`ServicioReservas.butacasOcupadas`). Por eso la misma ubicación puede estar libre en otra función, y cancelar una reserva libera sus butacas automáticamente.
- **Precio congelado.** Cada `Entrada` copia el precio base de la función al crearse y la `Reserva` guarda `importeTotal`. Cambiar después el precio de la función no altera reservas confirmadas (caso 7 de la verificación).
- **Descuento estudiante: 30 %.** `EntradaEstudiante.aplicarRegla` devuelve `base × 0,70`; `EntradaGeneral` devuelve el precio completo. Los importes se redondean a 2 decimales con `BigDecimal` (nunca `double`, para evitar errores de redondeo con dinero).
- **Superposición.** Dos funciones de una misma sala se superponen si `inicioA < finB` y `inicioB < finA`, con `fin = inicio + duración de la película`. Si una termina a las 17:08, otra puede empezar a las 17:08. Si se modifica la duración de una película, se verifica que sus funciones no pasen a superponerse.
- **Baja lógica** (en pantalla: *Dar de baja* / *Dar de alta*, con confirmación). Películas, salas y funciones implementan `Desactivable` y nunca se borran. Una función dada de baja se puede volver a dar de alta si todavía no pasó y no se cruza con otra de la sala (`ServicioFunciones.reactivar`). Además se rechaza la baja si deja datos inconsistentes:
  - una película o sala con funciones futuras no se puede desactivar;
  - una función con reservas confirmadas tampoco.
- **Reservas.** Tienen código correlativo único (`R-00001`, que nunca se reutiliza) y estado `CONFIRMADA` o `CANCELADA`. Al cancelar se guarda la fecha y se conserva todo el detalle. Cancelar dos veces se rechaza, y también cancelar cuando la función ya comenzó.
- **Salas de 36 butacas.** Las salas del cine tienen 6 filas (A-F) × 6 butacas. El formulario propone 6 × 6, y el modelo admite otras medidas (la consigna pide definir la distribución). Al crear una sala se generan sus butacas; después solo se puede cambiar el nombre, porque las reservas apuntan a esas butacas.
- **Ingreso.** Usuario sin contraseña y administrador con la contraseña `admin` (`ServicioAcceso`). Es una separación de pantallas, no un sistema de seguridad.
- **Cliente identificado por DNI** (7 u 8 dígitos, se aceptan puntos). Si el DNI ya existe se reutiliza el cliente y la pantalla autocompleta el nombre.
- **Reloj inyectable (`Clock`).** Todo "ahora" sale de `ContextoCine.ahora()`. Esto permite que la verificación simule fechas fijas.
- **Guardado transaccional.** Copia previa en memoria + archivo temporal + reemplazo. Nunca se anuncia un guardado que no ocurrió y nunca se pisa automáticamente un archivo existente que no se pudo leer.

## 4. Conceptos de POO aplicados

| Concepto | Dónde se aplica | Por qué |
|---|---|---|
| **Clases y objetos** | `Pelicula`, `Sala`, `Butaca`, `Funcion`, `Cliente`, `Reserva`, `Entrada` | Cada clase representa algo real del cine. |
| **Encapsulamiento** | Atributos `private`. Los cambios pasan por métodos que validan: `Pelicula.actualizarDatos`, `Funcion.cambiarPrecio`, `Reserva.cancelar`. Las listas se exponen como no modificables (`getEntradas()`) | Ningún objeto puede quedar en un estado inválido, por ejemplo una duración de 0 o una reserva cancelada dos veces. |
| **Abstracción** | Capas modelo / servicio / persistencia / ui | Cada capa tiene una sola responsabilidad. |
| **Herencia y polimorfismo** | `Entrada` (abstracta) → `EntradaGeneral` y `EntradaEstudiante`. `Reserva.calcularTotal` suma `e.getPrecio()` sin preguntar el tipo | Jerarquía pequeña con contrato común (`aplicarRegla`). Agregar, por ejemplo, "jubilado" sería una subclase nueva y un valor del enum, sin tocar `Reserva`. |
| **Clase abstracta** | `Entrada` (comparte butaca, precio base y redondeo) y `ServicioBase` (comparte acceso al contexto) | Comportamiento común que no tiene sentido instanciar solo. |
| **Interfaces** | `Identificable<K>`, `Desactivable`, `AlmacenEstado` (2 implementaciones: archivo y memoria), `OperacionCine<R>` (funcional, se usa con lambdas) | Contratos que cumplen clases sin relación de herencia entre sí. |
| **Composición** | `Sala` crea y posee sus `Butaca`. `Reserva` crea y posee sus `Entrada` | Las partes no existen sin el todo. |
| **Asociación** | `Funcion → Pelicula` y `Funcion → Sala`; `Reserva → Cliente` y `Reserva → Funcion`; `Entrada → Butaca` | Se referencian objetos que existen por su cuenta. |
| **Colecciones** | `LinkedHashMap` en el repositorio y en las butacas de la sala (búsqueda por clave en O(1) y orden estable). `HashSet<Butaca>` para ocupadas y para detectar butacas repetidas. `TreeMap<Butaca, TipoEntrada>` en el borrador de la reserva (mantiene las butacas ordenadas A1, A2, B1…). `TreeMap<String, TreeMap<LocalDate, List<Funcion>>>` para agrupar las reservas del administrador por película y día. `List` para entradas y resultados ordenados | Cada estructura elegida según la operación que más se usa. |
| **Genéricos** | `Repositorio<K, T extends Identificable<K>>` sirve para las 5 entidades. También `OperacionCine<R>` y `ContextoCine.ejecutarYGuardar` | Se evitan cinco clases casi iguales, y el compilador impide mezclar tipos. |
| **Identidad e igualdad** | `equals`/`hashCode` por id (`Pelicula`, `Sala`, `Funcion`), por DNI (`Cliente`), por código (`Reserva`) y por sala+fila+número (`Butaca`) | Necesario para `HashSet`/`HashMap` y para comparar objetos recuperados del archivo. |
| **Excepciones** | `NegocioException` (reglas y datos inválidos) y `PersistenciaException` (archivos), ambas verificadas. Un *handler* global muestra los errores inesperados sin cerrar la aplicación | La consigna pide distinguir los dos tipos de error y mostrarlos en pantalla, no solo en consola. |
| **Fechas y horarios** | `LocalDateTime` (inicio, fin, fecha de reserva y de cancelación), `LocalDate`/`LocalTime` (formularios), `Clock` (ahora), `DateTimeFormatter` | Fin de función, superposición, "ya comenzó", búsqueda por fecha. |
| **JavaFX** | FXML + controladores, pantalla de ingreso, menú lateral por rol con `ToggleButton`, `Navegador` que cambia pantallas, `TableView` con botón Reservar, `TreeTableView` de reservas agrupadas, `GridPane` de 36 botones para las butacas, CSS (disponible / seleccionada / no disponible tachada), `FileChooser`, `Alert` | Eventos que delegan en servicios. Cada pantalla se carga con datos frescos. |
| **Serialización** | `EstadoCine` (contenedor `Serializable`) con todos los repositorios. `serialVersionUID` en cada clase | Un solo `writeObject` guarda todo. Al leerlo, Java reconstruye el grafo **con las mismas referencias compartidas**: la reserva apunta al mismo objeto `Funcion` del repositorio (caso 9). |
| **Archivos** | `Files`/`Path` (NIO) para el temporal y el reemplazo atómico. `BufferedWriter` UTF-8 para el CSV, con `;` y comillas cuando hace falta | Escritura segura y CSV que Excel abre en columnas. |

## 5. Persistencia

- **Formato principal:** `datos/cine.dat`, un único `EstadoCine` serializado con `ObjectOutputStream`.
- **Cuándo se guarda:** después de cada alta, modificación, baja, confirmación y cancelación.
- **Primer inicio:** `DatosDemostracion.crear(reloj)` arma el estado usando los mismos servicios, así los datos de prueba cumplen todas las reglas.
- **Fallas:** si la lectura falla, se informa el error y la aplicación se cierra sin sobrescribir el archivo; si la escritura falla, se deshace la operación y se informa.
- **CSV:** columnas `codigo; estado; fecha_reserva; dni_cliente; nombre_cliente; pelicula; sala; fecha_funcion; hora_funcion; butacas; cant_general; cant_estudiante; importe_total; fecha_cancelacion`. Solo lee: no pasa por `ejecutarYGuardar` y no cambia la disponibilidad.

## 6. Posibles extensiones

- Nuevo tipo de entrada: crear una subclase de `Entrada` y agregar un valor a `TipoEntrada`.
- Otro formato de almacenamiento: crear una implementación de `AlmacenEstado`.
