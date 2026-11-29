# Plan de pruebas de Yunta

Este plan describe las pruebas manuales que se ejecutan sobre la versión final de la app. Cada prueba tiene un identificador que se repite en [resultados.md](resultados.md), donde se registran el resultado, el dispositivo, la evidencia y las observaciones.

Las pruebas unitarias de los cálculos (`app/src/test/`) se ejecutan con `./gradlew testDebugUnitTest` y no se repiten aquí.

## Alcance y convenciones

- Versión probada: el instalador publicado en GitHub Releases (ver el [README](../../README.md)).
- Dispositivos: los de la sección «Dispositivos usados» de [resultados.md](resultados.md).
- Los requerimientos (RFxx) son los de [PLAN-DE-FASES.md](../../PLAN-DE-FASES.md). Una prueba que no corresponde a un requerimiento funcional se marca como «RNF» (requerimiento no funcional).
- Cuenta A y cuenta B: dos cuentas de correo distintas, creadas para las pruebas.
- Salvo que se indique otra cosa, las pruebas parten de una instalación nueva, con sesión iniciada y presupuesto configurado (ingreso S/ 2 000, día de cobro 1, reparto 50/30/20).
- Prefijos: PF funcionales, PI interfaz, PN navegación, PD datos, PS seguridad, PV dispositivos.

| Tipo | Prefijo | Cantidad |
|---|---|---|
| Funcionales | PF | 32 |
| De interfaz | PI | 4 |
| De navegación | PN | 5 |
| De datos (Room, migraciones y Firestore) | PD | 7 |
| De seguridad (reglas de Firestore y repositorio) | PS | 7 |
| En dispositivos e instalación | PV | 5 |
| **Total** | | **60** |

## 1. Pruebas funcionales

| ID | Requerimiento | Descripción | Pasos | Resultado esperado |
|---|---|---|---|---|
| PF-01 | RF01 | Registro con correo y contraseña, y sus validaciones | 1) Abrir la app sin sesión y tocar «¿No tienes cuenta? Regístrate». 2) Probar un correo sin formato válido, una contraseña de 5 caracteres y contraseñas distintas. 3) Probar un correo ya registrado. 4) Registrar un correo nuevo con contraseña de 6 o más caracteres. | Los tres primeros casos muestran su mensaje (formato de correo, mínimo 6 caracteres, contraseñas que no coinciden, correo ya registrado) y no crean cuenta. El caso válido crea la cuenta y abre la bienvenida. |
| PF-02 | RF01 | Inicio de sesión | 1) Sin sesión, escribir correo y contraseña de la cuenta A. 2) Tocar «Entrar». 3) Repetir con una contraseña incorrecta. | Con los datos correctos entra a la app. Con contraseña incorrecta muestra «Correo o contraseña incorrectos». |
| PF-03 | RF02 | Recuperar contraseña | 1) En el inicio de sesión tocar «Olvidé mi contraseña». 2) Escribir el correo de la cuenta A y tocar «Enviar enlace». 3) Revisar el correo y la carpeta de spam. | Aparece el aviso de envío y llega el correo con el enlace para elegir una contraseña nueva. |
| PF-04 | RF02 | Cerrar sesión | 1) En Ajustes tocar «Cerrar sesión» y confirmar. 2) Volver a iniciar sesión. | Vuelve a la pantalla de inicio de sesión. Al entrar de nuevo, los datos locales siguen en el teléfono. |
| PF-05 | RF07, RF08 | Primera configuración | 1) Con una cuenta sin presupuesto, tocar «Empezar» en la bienvenida. 2) Escribir ingreso 2000 y día de cobro 1. 3) Dejar 50/30/20 y guardar. | Inicio muestra el presupuesto de S/ 2 000 repartido en S/ 1 000 para necesidades, S/ 600 para gustos y S/ 400 para ahorro. |
| PF-06 | RF07, RF08 | Validar y editar el presupuesto | 1) En Ajustes, Presupuesto, dejar el ingreso vacío, escribir día de cobro 32 y porcentajes que no sumen 100. 2) Corregir y cambiar a 60/20/20. 3) Tocar «Usar 50/30/20». | Se muestran los errores «Ingresa tu ingreso mensual», «Escribe un día entre 1 y 31» y «Los porcentajes deben sumar 100» y no se guarda. Con datos válidos, el resumen de Inicio se recalcula; «Usar 50/30/20» restaura el reparto por defecto. |
| PF-07 | RF03 | Registrar gastos e ingresos y validar el monto | 1) En Inicio tocar «Registrar». 2) Registrar un gasto de 25 en Comida, medio Efectivo, con nota. 3) Registrar un ingreso de 500 en Otros ingresos. 4) Probar monto vacío, 0, tres decimales y sin categoría. | Los movimientos válidos muestran «Movimiento registrado» y aparecen en Inicio e Historial. Cada monto o categoría inválidos muestran su error y no se guardan. |
| PF-08 | RF04 | Editar y eliminar un movimiento | 1) En Historial tocar un movimiento, cambiar monto y categoría y guardar. 2) Abrirlo de nuevo, tocar «Eliminar movimiento» y cancelar. 3) Repetir y confirmar. | Al editar la lista se actualiza al instante. El diálogo de eliminar advierte que no se puede deshacer; cancelar no borra nada y confirmar quita el movimiento de Historial e Inicio. |
| PF-09 | RF05 | Filtros del historial | 1) En Historial aplicar el filtro de fecha «Últimos 7 días». 2) Agregar el de categoría y el de medio de pago. 3) Tocar «Quitar filtros». | Los filtros funcionan solos y combinados, el resumen superior cambia con ellos y, sin coincidencias, aparece «No hay movimientos con estos filtros». |
| PF-10 | RF09 | Gestionar categorías | 1) En Ajustes, Categorías, crear una categoría de gasto del grupo Gusto y renombrarla. 2) Probar un nombre vacío y uno repetido. 3) Ocultar «Ropa». 4) Abrir el formulario de movimiento y el Historial. | La categoría nueva aparece al registrar y «Ropa» ya no. Los errores de nombre se muestran. Los movimientos de «Ropa» siguen en Historial marcados como «(oculta)». |
| PF-11 | RF10, RF11 | Alertas al 80 % y al 100 % | 1) Con presupuesto de S/ 2 000, registrar gastos de Comida hasta sumar S/ 800. 2) Seguir hasta superar S/ 1 000. | A los S/ 800 aparece «Ya usaste el 80 % de…» con lo que queda. Al pasar S/ 1 000 aparece «Llegaste al límite de…» y la barra dice «Te pasaste por…». El resumen coincide con la suma de los gastos. |
| PF-12 | RF20 | Racha y «Hoy no gasté» | 1) Registrar un movimiento en tres días seguidos (se puede cambiar la fecha del movimiento). 2) Revisar la tarjeta de racha. 3) Saltarse un día. 4) Otro día sin movimientos, tocar «Hoy no gasté». | Con tres días seguidos la racha es 3 y la mejor racha se conserva. Saltar un día reinicia la racha. «Hoy no gasté» mantiene la racha sin crear un movimiento. |
| PF-13 | RF21 | Recordatorio diario | 1) En Ajustes activar el recordatorio, fijar una hora próxima y conceder el permiso de notificaciones. 2) Esperar la hora sin registrar movimientos. 3) Repetir registrando un movimiento antes de la hora. | La notificación llega a la hora configurada. Si ya se registró algo ese día, no llega. |
| PF-14 | RF06 | Gastos fijos | 1) En Ajustes, Gastos fijos, tocar «Nuevo gasto fijo». 2) Monto 50, categoría Suscripciones, día del mes igual al de hoy. 3) Guardar y abrir la app varias veces. 4) Editar el monto y luego eliminar el gasto fijo. | Se registra un solo movimiento en el mes, con el aviso «Se registró…» y la marca «Gasto fijo» en Historial. Al eliminar, deja de registrarse y los movimientos ya creados se conservan. |
| PF-15 | RF16 | Preguntas al asesor por texto | 1) Con internet, abrir la pestaña Yunta. 2) Escribir «¿Puedo comprarme un polo de 60 soles?». 3) Tocar la sugerencia «¿Cuánto me queda este mes?». | Yunta responde en texto y la respuesta es coherente con el disponible del grupo Gustos y con los montos reales del periodo. |
| PF-16 | RF15, RF17 | Registrar un gasto desde el chat | 1) Escribir «Gasté 30 en comida». 2) Revisar la tarjeta «Gasto detectado» y confirmar. 3) Escribir «Gasté 40 en transporte» y cancelar en la tarjeta. | La tarjeta muestra monto, categoría y fecha antes de guardar. Al confirmar, el gasto aparece en Historial con la marca «Desde el chat». Al cancelar, Yunta indica que no guardó nada. |
| PF-17 | RF19 | Historial del chat | 1) Conversar con Yunta. 2) Cerrar la app desde recientes y reabrirla. 3) Tocar «Borrar historial» y confirmar. | Los mensajes persisten tras reabrir. Al borrar, la conversación queda vacía y los gastos ya registrados no cambian. |
| PF-18 | RF16 | Gemini sin internet | 1) Activar el modo avión. 2) Escribir «¿Cuánto me queda este mes?» en el chat. | La app no se cierra. Responde con el cálculo propio, sin redacción de IA, y marca el mensaje con «Sin conexión con Yunta». |
| PF-19 | RF14 | Dictar un gasto por voz | 1) Con internet y permiso concedido, tocar el micrófono. 2) Decir «hoy gasté treinta soles en comida». 3) Revisar el texto reconocido y enviarlo. | Se muestra el texto reconocido, aparece la tarjeta con monto, categoría y fecha correctos y, tras confirmar, el gasto se guarda con origen voz. |
| PF-20 | RF16, RF18 | Pregunta hablada y lectura en voz alta | 1) Con la lectura activada, tocar el micrófono y decir «¿cuánto me queda este mes?». 2) Mientras Yunta habla, tocar el icono de silenciar. 3) Enviar otra pregunta. | La respuesta aparece por escrito y se lee en voz alta. Al silenciar, la lectura se detiene y las respuestas siguientes no se leen hasta reactivarla. |
| PF-21 | RF14 | Permiso de micrófono negado | 1) Revocar el permiso de micrófono. 2) Tocar el micrófono y negar. 3) Repetir negando de forma permanente. | Se muestra la explicación del permiso y, en el segundo caso, el botón «Abrir ajustes». El chat sigue funcionando por texto. |
| PF-22 | RF14 | Voz sin entender o sin conexión | 1) Tocar el micrófono y no decir nada. 2) Repetir con el modo avión. | Aparece «No te entendí, intenta de nuevo» o «Sin conexión para reconocer la voz». La app no se cierra. |
| PF-23 | RF23 | Respaldar ahora | 1) Con internet y la cuenta A, tocar «Respaldar ahora» en Ajustes. | Aparece «Respaldo guardado» y la fecha de «Último respaldo» cambia en pantalla apenas termina. |
| PF-24 | RF23 | Respaldo sin internet | 1) Activar el modo avión. 2) Tocar «Respaldar ahora». | Aparece un error claro de falta de conexión en pocos segundos y la app sigue funcionando. No queda ninguna escritura pendiente. |
| PF-25 | RF23 | Restaurar desde Ajustes | 1) Con un respaldo hecho, eliminar un movimiento. 2) Tocar «Restaurar» y confirmar. | Los datos locales se reemplazan por los del respaldo: el movimiento eliminado vuelve y el historial del chat no cambia. |
| PF-26 | RF23 | Oferta de restauración en un teléfono sin datos | 1) Instalar la app en un teléfono sin datos (o borrar los datos de la app). 2) Iniciar sesión con la cuenta A, que tiene respaldo. 3) Probar «Restaurar» y, en otra ocasión, «Ahora no». | Aparece «Respaldo encontrado». Al restaurar se traen movimientos, categorías y ajustes; «Ahora no» cierra el diálogo sin cambios. |
| PF-27 | RF22 | Crear el perfil del ranking | 1) Entrar a Ajustes, «Amigos y ranking». 2) Escribir un nombre y guardar. | Se muestra «Tu código de amigo» de 6 caracteres con los botones Copiar y Compartir. |
| PF-28 | RF22 | Agregar y quitar amigos | 1) Con la cuenta B, tocar «Agregar amigo» e ingresar el código de A. 2) Probar un código inexistente y el código propio. 3) Quitar al amigo y confirmar. | El amigo se agrega con «Amigo agregado». Los errores son «No encontramos ese código» y «Ese es tu propio código». Al quitarlo desaparece del ranking. |
| PF-29 | RF22 | Ranking en vivo | 1) Con dos teléfonos, la cuenta B tiene a A como amigo y tiene abierto el ranking. 2) En el teléfono de A, tocar «Hoy no gasté» o registrar un movimiento. | El ranking de B actualiza la racha de A y se reordena sin recargar. Los empates comparten posición. |
| PF-30 | RF12, RF13 | Dashboard | 1) Con gastos de varias categorías, abrir Dashboard. 2) Alternar «Por día» y «Por semana». 3) Revisar «Últimos 6 periodos». 4) Cambiar al periodo anterior. 5) En una cuenta sin gastos, abrir Dashboard. | El gráfico por categoría coincide con la suma del Historial del mismo periodo, la evolución cambia con la vista, la comparación muestra el porcentaje frente al periodo anterior y los tres bloques se actualizan al cambiar de periodo. Sin gastos aparece «Sin gastos en este periodo». |
| PF-31 | RF24 | Gasto con ubicación y mapa | 1) En el formulario de gasto activar «Guardar ubicación» y conceder el permiso. 2) Guardar. 3) En Dashboard tocar «Ver mapa de gastos». 4) Tocar el marcador. | El marcador aparece en el mapa y al tocarlo muestra categoría, monto y fecha. |
| PF-32 | RF24 | Permiso de ubicación negado | 1) Activar «Guardar ubicación» y negar el permiso. 2) Guardar el gasto. | Aparece «Sin permiso de ubicación: el gasto se guardará sin ubicación», el gasto se guarda y la app sigue funcionando. |

## 2. Pruebas de interfaz

| ID | Requerimiento | Descripción | Pasos | Resultado esperado |
|---|---|---|---|---|
| PI-01 | RNF | Tema claro y oscuro | 1) Cambiar el tema del sistema entre claro y oscuro con la app abierta. 2) Recorrer las cinco pestañas. | Todos los textos se leen con contraste suficiente en ambos temas y no hay áreas sin fondo. |
| PI-02 | RNF | Estados vacíos | 1) Con una cuenta nueva, abrir Inicio, Historial, Dashboard, Mapa, Gastos fijos y Ranking. | Cada pantalla muestra un mensaje que indica qué hacer, en lugar de una lista o un gráfico vacío. |
| PI-03 | RNF | Teclado, rotación y tamaño de letra | 1) Abrir el teclado en el formulario, el inicio de sesión y el chat. 2) Rotar el teléfono en el formulario y el chat. 3) Subir el tamaño de fuente del sistema al máximo. | El campo activo queda visible, el campo de monto usa teclado numérico, no se pierde lo escrito al rotar y los textos no se cortan al punto de impedir el uso. |
| PI-04 | RNF | Diálogos, mensajes de error y accesibilidad | 1) Eliminar un movimiento, borrar el historial del chat, quitar un amigo y cerrar sesión. 2) Provocar errores de cuenta, de formulario y de red. 3) Activar TalkBack y recorrer Inicio y el chat. | Cada acción destructiva pide confirmación y permite cancelar. Los mensajes de error están en español y no muestran códigos técnicos. Los botones de icono (micrófono, silenciar, enviar, atrás) tienen descripción. |

## 3. Pruebas de navegación

| ID | Requerimiento | Descripción | Pasos | Resultado esperado |
|---|---|---|---|---|
| PN-01 | RNF | Barra inferior | 1) Tocar en orden Inicio, Historial, Dashboard, Yunta y Ajustes y volver a Inicio. | Cada pestaña abre su pantalla sin cierres inesperados. |
| PN-02 | RNF | Flujo sin sesión | 1) Sin sesión, ir de Login a Registro, volver, ir a Recuperar y volver. | La navegación es consistente: «Volver a iniciar sesión» y atrás regresan al login. No se ve la barra inferior. |
| PN-03 | RNF | Arranque según el estado | 1) Abrir la app sin sesión. 2) Con sesión y sin presupuesto. 3) Con sesión y presupuesto. | Sin sesión solo se ve el acceso; sin presupuesto, la bienvenida; con presupuesto, Inicio. |
| PN-04 | RNF | Rutas secundarias | 1) Desde Ajustes entrar a Presupuesto, Categorías, Gastos fijos y Amigos y ranking, y volver con atrás. 2) Desde Inicio tocar «Registrar» y un movimiento de la lista. 3) Desde Inicio tocar «Ver ranking ›». | Cada ruta (`ajustes/presupuesto`, `ajustes/categorias`, `ajustes/recurrentes`, `amigos/ranking`, `movimientos/nuevo`, `movimientos/editar/{id}`) abre y regresa a la pantalla de origen. |
| PN-05 | RF24 | Mapa y botón atrás | 1) En Dashboard cambiar de periodo y tocar «Ver mapa de gastos». 2) Volver con atrás. 3) Desde una pestaña, pulsar atrás varias veces. | El mapa muestra los gastos del periodo elegido (`dashboard/mapa/{desde}/{hasta}`). Atrás regresa al Dashboard y, en la raíz, sale de la app sin bucles ni pantallas en blanco. |

## 4. Pruebas de datos

| ID | Requerimiento | Descripción | Pasos | Resultado esperado |
|---|---|---|---|---|
| PD-01 | RF03 | Persistencia en Room | 1) Registrar varios movimientos. 2) Cerrar la app desde recientes y reabrir. | Los movimientos siguen en Historial e Inicio. Los montos se conservan exactos (por ejemplo 10.05 y 0.10). |
| PD-02 | RF09 | Categorías iniciales e integridad | 1) En un teléfono nuevo, abrir el formulario. 2) Ocultar una categoría con movimientos y revisar sus movimientos. | Existen las 12 categorías iniciales (2 de ingreso y 10 de gasto repartidas en Necesidad, Gusto y Ahorro). La categoría oculta no se borra y ningún movimiento queda sin categoría. |
| PD-03 | RNF | Migración de la base local | 1) Instalar una versión anterior (esquema 1 a 5) con datos. 2) Actualizar a la versión final (esquema 6). | La app abre sin borrar datos: los movimientos, ajustes, gastos fijos y mensajes anteriores siguen presentes. |
| PD-04 | RNF | Esquemas exportados | 1) Revisar la carpeta `app/schemas`. 2) Compilar el proyecto. | Existen los esquemas 1 a 6 y la compilación no reporta errores de migración. |
| PD-05 | RF23 | Estructura de Firestore tras respaldar | 1) Respaldar con la cuenta A. 2) En la consola de Firebase revisar `usuarios/{uid}`. | El documento tiene `ultimoRespaldo`, `version` y los conteos, y existen las subcolecciones `movimientos`, `categorias`, `gastosRecurrentes`, `diasSinGasto` y `config/ajustes`. No hay mensajes del chat. |
| PD-06 | RF23 | El respaldo reemplaza al anterior y la restauración es completa | 1) Respaldar, eliminar un movimiento y respaldar otra vez. 2) Revisar la nube. 3) Restaurar en otro teléfono y comparar movimientos, categorías, ajustes, gastos fijos y días sin gasto. | El movimiento eliminado desaparece de la nube y los conteos coinciden con los locales. La restauración deja los datos idénticos al respaldo y el historial del chat no se copia. |
| PD-07 | RF22 | Perfil público sin montos | 1) Crear el perfil del ranking. 2) Revisar `perfiles/{uid}` en la consola. | Solo contiene `nombre`, `codigo`, `racha`, `mejorRacha` y `actualizadoEn`. No hay montos ni movimientos. |

## 5. Pruebas de seguridad

Las pruebas PS-01 a PS-05 se ejecutan con la API REST de Firestore (por ejemplo con `curl`), usando el token de ID de cada cuenta. El resultado esperado de un acceso rechazado es HTTP 403 (`PERMISSION_DENIED`). Las reglas están en [firestore.rules](../../firestore.rules).

| ID | Requerimiento | Descripción | Pasos | Resultado esperado |
|---|---|---|---|---|
| PS-01 | RF23 | Sin sesión no se lee nada | 1) Enviar una lectura de `usuarios/{uid}/movimientos` sin token. | Firestore responde HTTP 403. |
| PS-02 | RF23 | Una cuenta no lee los datos de otra | 1) Con el token de B, leer `usuarios/{uid de A}/movimientos`. | Firestore responde HTTP 403. |
| PS-03 | RF23 | Una cuenta no escribe en la de otra | 1) Con el token de B, crear un documento en `usuarios/{uid de A}/movimientos`. | Firestore responde HTTP 403 y el documento no se crea. |
| PS-04 | RF22 | Perfiles: lectura solo con sesión | 1) Leer `perfiles/{uid}` con el token de cualquier cuenta. 2) Repetir sin token. | Con sesión la lectura funciona; sin sesión responde HTTP 403. |
| PS-05 | RF22 | Perfiles: solo el dueño escribe, con campos válidos | 1) Con el token de B, actualizar `perfiles/{uid de A}`. 2) Con el token de A, escribir su perfil con un campo extra (por ejemplo `saldo`). 3) Con A, usar un nombre de más de 30 caracteres o un código de 5 caracteres. | Los tres intentos responden HTTP 403. Solo se aceptan los cinco campos con sus tipos y límites. |
| PS-06 | RNF | Sin secretos en el repositorio | 1) Revisar el job «Buscar secretos» (Gitleaks) de la última ejecución de GitHub Actions. 2) Confirmar que `local.properties` y `app/google-services.json` no están en el repositorio. | Gitleaks no reporta hallazgos y los dos archivos están ignorados por git. |
| PS-07 | RNF | Lint, CodeQL e instalador firmado | 1) Revisar los jobs de lint y CodeQL del workflow `cert`. 2) Descargar el instalador oficial y verificar su firma y su SHA-256 con el archivo `.sha256` de la versión. | Lint y CodeQL pasan sin hallazgos graves, la firma es válida y el hash coincide. |

## 6. Pruebas en dispositivos e instalación

| ID | Requerimiento | Descripción | Pasos | Resultado esperado |
|---|---|---|---|---|
| PV-01 | RNF | Instalación desde GitHub en un teléfono limpio | 1) En un teléfono que nunca tuvo la app, abrir el enlace «Oficial» del README o escanear el QR. 2) Descargar el instalador. 3) Permitir la instalación desde el navegador. 4) Instalar y abrir. | La app se instala y abre en la pantalla de inicio de sesión. |
| PV-02 | RNF | Recorrido completo en cada dispositivo | 1) En el Samsung Galaxy A15 y en el emulador Medium Phone API 37: crear cuenta, configurar el presupuesto, registrar movimientos, usar el chat, ver Dashboard y respaldar. | Todo el recorrido funciona sin cierres inesperados en ambos dispositivos. |
| PV-03 | RF14, RF21 | Voz y notificaciones en teléfono físico | 1) En el Galaxy A15, con la app de Google y el español instalados, dictar un gasto y una pregunta. 2) Conceder el permiso de notificaciones y programar el recordatorio. | El reconocimiento y la lectura funcionan en español y la notificación llega a la hora en el canal «Recordatorios». |
| PV-04 | RF24 | Ubicación en cada dispositivo | 1) En el emulador fijar una posición en Extended controls, Location. 2) En el teléfono usar la ubicación real. 3) Guardar un gasto con ubicación en cada uno y abrir el mapa. | El marcador aparece en el mapa en ambos y el mapa carga con internet. |
| PV-05 | RF23 | Respaldo entre dispositivos | 1) Respaldar en el emulador con la cuenta A. 2) Iniciar sesión con A en el Galaxy A15 sin datos. | El teléfono ofrece restaurar y trae los mismos datos. |
