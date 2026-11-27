# Casos de verificación y evidencias

Hay dos tipos de evidencia:

1. **Automática:** `cine.verificacion.VerificacionCasos`. Se ejecuta con `ant verificar`, o en NetBeans con clic derecho sobre el archivo → *Run File*. Usa una fecha simulada fija y una carpeta temporal, así que no toca `datos/cine.dat`. Su salida completa está en [`evidencias/verificacion-consola.txt`](evidencias/verificacion-consola.txt). **Resultado: 16 aprobados, 0 fallidos.**
2. **Manual desde la interfaz:** capturas en [`evidencias/`](evidencias/).

| # | Caso de la consigna | Cómo se verifica | Resultado esperado | Evidencia |
|---|---|---|---|---|
| 1 | Reserva de varias butacas | Reservar F1, F2 y F3 (2 generales y 1 estudiante) | Reserva creada; las 3 quedan ocupadas; total $ 24.300 | consola caso 1 · `03-usuario-butacas.png`, `05-usuario-datos.png`, `07-usuario-reserva-exitosa.png` |
| 2 | Rechazo de una butaca ocupada | Intentar reservar F1 otra vez en la misma función | "La butaca F1 ya está reservada para esta función." No se crea reserva. En la interfaz, las ocupadas aparecen tachadas y no se pueden cliquear | consola caso 2 · `03-usuario-butacas.png`, `11-usuario-reserva-con-error.png` |
| 3 | Misma ubicación en otra función | Reservar F1 en otra función de la misma sala | Se acepta | consola caso 3 (la demo trae D5 reservada en dos funciones de la Sala 1) |
| 4 | Cancelación y reutilización | Reservar F6 → cancelar → reservar F6 de nuevo | F6 se libera y se reutiliza; la cancelada conserva su historial; una segunda cancelación se rechaza | consola caso 4 · `08-usuario-consultar.png`, `09-usuario-confirmar-cancelacion.png`, `10-usuario-reserva-cancelada.png` |
| 5 | Rechazo de funciones superpuestas | Programar una función que empieza antes de que termine otra en la misma sala | "La sala ya tiene una función entre las 15:00 y las 17:08…" | consola caso 5 · `13-admin-agregar-superpuesta.png` |
| 6 | Recuperación tras reiniciar | Cerrar y volver a abrir la aplicación | Se ven las mismas reservas y la misma disponibilidad | consola caso 9 (un estado nuevo se carga desde el archivo) |
| 7 | Precios por polimorfismo | Cotizar una entrada general y una de estudiante con precio $ 9.000 | `EntradaGeneral` $ 9.000; `EntradaEstudiante` $ 6.300 (-30 %) | consola caso 6 · `05-usuario-datos.png`, `06-usuario-confirmacion.png` |
| 8 | Exportación | Exportar todas las reservas a CSV | Archivo con encabezado y una línea por reserva; la disponibilidad no cambia | consola caso 8 · `ejemplo-exportacion-reservas.csv` |
| 9 | Guardado y recuperación completa por serialización | Leer `cine.dat` y comparar con el estado en memoria | Coinciden las cantidades de las 5 entidades, y la reserva apunta al **mismo** objeto `Funcion` del repositorio | consola caso 9 |
| 10 | Datos incompletos o incorrectos sin cierre | DNI con letras, sin butacas, nombre vacío, butaca inexistente, duración 0, título vacío, precio negativo, hora 25:99, función en el pasado | Cada caso muestra un mensaje claro, el estado no cambia y la aplicación sigue abierta | consola caso 10 · `04-usuario-datos-error.png`, `01-ingreso-contrasena-incorrecta.png` |
| + | Importe conservado al cambiar el precio | Reservar a $ 9.000 y cambiar la función a $ 15.000 | La reserva sigue en $ 9.000 | consola caso 7 |
| + | No se reservan funciones que ya comenzaron | Simular una fecha posterior | Se rechaza | consola "Extra" |
| + | Baja lógica protegida | Desactivar una película, sala o función en uso | Se rechaza con su motivo | consola "Extra" |
| + | Falla de escritura | Guardar en una ruta inválida | `PersistenciaException`; el alta se deshace | consola "Extra" |
| + | Ingreso por rol | Usuario sin clave; administrador con `admin`; clave incorrecta | Solo entra el administrador con la clave correcta | consola "Extra" · `00-ingreso.png`, `01-ingreso-contrasena-incorrecta.png` |
| + | Reservas agrupadas (admin) | Ver película → día → función → reservas, filtrar por sala | Ocupación, reservas e importes por función | `15-admin-reservas.png`, `16-…`, `17-…` |
| + | Dar de baja y de alta (admin) | Dar de baja una función y volver a darla de alta; intentar el alta si otra ocupa el horario | Baja y alta con confirmación; alta rechazada si hay cruce | consola "Extra" · `14b-…`, `14c-…`, `14d-…` |
| + | Archivo dañado | Leer un archivo que no es un objeto serializado | `PersistenciaException`; el archivo queda intacto | consola "Extra" |

## Prueba manual sugerida para la defensa (5 minutos)

1. Abrir → **Ingresar como usuario** → Cartelera → **Ver funciones y reservar** en una película → elegir una función → **Reservar**.
2. Elegir 3 butacas (ver el resumen al costado) → *Continuar →*.
3. *Continuar* sin nombre → banda roja; completar nombre y DNI, poner una entrada como *Estudiante* (baja 30 %) → *Continuar →* → **Sí, reservar** → *¡Reserva confirmada!*
4. *Ver mis reservas* → aparece en **Consultar** → *Cancelar esta reserva* → *Sí, cancelar*.
5. **Iniciar como admin** (se abre el ingreso con la contraseña desplegada) → probar una contraseña incorrecta → ingresar con `admin`.
6. **Cartelera (admin)** → elegir una película, agregar una función en un horario que se cruza → rechazo; cambiar el horario → se agrega y aparece en la lista de esa película.
7. **Reservas (admin)** → ver película → día → función → reservas; filtrar por sala; *Exportar CSV*.
8. Cerrar la aplicación y volver a abrirla: todo sigue igual (serialización).

