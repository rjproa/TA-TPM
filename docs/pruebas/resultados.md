# Resultados de las pruebas

Registro de la ejecución del [plan de pruebas](plan-de-pruebas.md). Cada fila usa el mismo ID del plan. En «Resultado» se anota Aprobada, Fallida u Omitida; la evidencia es la ruta de la captura o del archivo que respalda el resultado.

## Dispositivos usados

| Dispositivo | Sistema | Tipo | Notas |
|---|---|---|---|
| Emulador Medium Phone API 37 | Android 17, x86_64 | Emulador | El micrófono del emulador no es fiable para las pruebas de voz. |
| Samsung Galaxy A15 (SM-A155M) | Android 16 | Teléfono físico | Se usa para voz, notificaciones, ubicación real e instalación desde GitHub. |

Versión probada: 1.0.0 (compilación de desarrollo de la rama `feature/fase-9-cierre`; PS-07 y PV se completan con el instalador oficial).  Fecha de ejecución: pruebas de cada fase entre el 25 y el 29 de noviembre de 2026.  Responsable: Richard Vega Proa.


## 1. Pruebas funcionales

| ID | Requerimiento | Descripción | Resultado | Dispositivo | Evidencia | Observaciones |
|---|---|---|---|---|---|---|
| PF-01 | RF01 | Registro con correo y contraseña, y sus validaciones | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-7/02-registro-validaciones.png`, `evidencias/fase-7/09-contrasenas-distintas.png`, `evidencias/fase-9/07-registro-correo-ya-registrado.png` | Formato de correo, contraseñas distintas y correo ya registrado muestran su mensaje; el registro válido entra a la app. |
| PF-02 | RF01 | Inicio de sesión | Aprobada | Emulador API 37 | `evidencias/fase-7/01-iniciar-sesion.png`, `evidencias/fase-7/10-contrasena-incorrecta.png` | Con contraseña incorrecta aparece «Correo o contraseña incorrectos». |
| PF-03 | RF02 | Recuperar contraseña | Aprobada | Emulador API 37 | `evidencias/fase-7/11-recuperar-contrasena.png` | El correo de restablecimiento llegó a la bandeja de una cuenta real de Gmail. |
| PF-04 | RF02 | Cerrar sesión | Aprobada | Emulador API 37 | `evidencias/fase-7/08-confirmar-cerrar-sesion.png` | Pide confirmación; al volver a entrar los datos locales siguen en el teléfono. |
| PF-05 | RF07, RF08 | Primera configuración | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-2/01-bienvenida.png`, `evidencias/fase-2/03-bienvenida-reparto.png` | Probado con ingreso S/ 3 000; el reparto 50/30/20 coincide. |
| PF-06 | RF07, RF08 | Validar y editar el presupuesto | Aprobada | Emulador API 37 | `evidencias/fase-2/02-bienvenida-validacion.png`, `evidencias/fase-2/08-editar-presupuesto.png` |  |
| PF-07 | RF03 | Registrar gastos e ingresos y validar el monto | Aprobada | Emulador API 37 | `evidencias/fase-1/02-formulario-con-fecha.png`, `evidencias/fase-0/02-formulario-validacion.png` |  |
| PF-08 | RF04 | Editar y eliminar un movimiento | Aprobada | Emulador API 37 | `evidencias/fase-1/08-editar-movimiento.png`, `evidencias/fase-1/09-confirmar-eliminacion.png` |  |
| PF-09 | RF05 | Filtros del historial | Aprobada | Emulador API 37 | `evidencias/fase-1/06-historial-filtros-combinados.png`, `evidencias/fase-1/07-historial-sin-resultados.png` |  |
| PF-10 | RF09 | Gestionar categorías | Aprobada | Emulador API 37 | `evidencias/fase-1/10-categorias-ropa-oculta.png`, `evidencias/fase-1/11-categoria-validacion.png` |  |
| PF-11 | RF10, RF11 | Alertas al 80 % y al 100 % | Aprobada | Emulador API 37 | `evidencias/fase-2/05-alerta-80.png`, `evidencias/fase-2/06-alerta-100.png` | Totales comparados contra la suma directa en la base de datos. |
| PF-12 | RF20 | Racha y «Hoy no gasté» | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-3/06-racha-hoy-no-gaste-antes.png`, `evidencias/fase-3/07-racha-tras-hoy-no-gaste.png` | La racha se reinicia al saltar un día (observado el 29-nov en el Galaxy A15). |
| PF-13 | RF21 | Recordatorio diario | Aprobada | Emulador API 37 | `evidencias/fase-3/05-notificacion-recordatorio.png` |  |
| PF-14 | RF06 | Gastos fijos | Aprobada | Emulador API 37 | `evidencias/fase-3/09-nuevo-gasto-fijo.png`, `evidencias/fase-3/11-aviso-gasto-fijo-registrado.png`, `evidencias/fase-3/12-historial-gasto-fijo.png` |  |
| PF-15 | RF16 | Preguntas al asesor por texto | Aprobada | Emulador API 37 | `evidencias/fase-5/02-pregunta-polo.png`, `evidencias/fase-5/03-pregunta-resumen.png` | Respuestas de Gemini coherentes con el disponible real (S/ 1 074.50). |
| PF-16 | RF15, RF17 | Registrar un gasto desde el chat | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-5/04-tarjeta-confirmacion.png`, `evidencias/fase-5/05-gasto-guardado-desde-chat.png` | Fechas relativas («hace 3 días», «el lunes», «el 25») verificadas en la fase 9: `evidencias/fase-9/01-chat-fecha-hace-3-dias.png`. |
| PF-17 | RF19 | Historial del chat | Aprobada | Emulador API 37 | `evidencias/fase-5/07-confirmar-borrar-historial.png`, `evidencias/fase-5/08-historial-desde-chat.png` |  |
| PF-18 | RF16 | Gemini sin internet | Aprobada | Emulador API 37 | `evidencias/fase-5/06-sin-internet.png` |  |
| PF-19 | RF14 | Dictar un gasto por voz | Aprobada | Galaxy A15 | `evidencias/fase-6/09-celular-texto-dictado.png`, `evidencias/fase-6/10-celular-tarjeta-dictada.png` | El texto reconocido queda en el campo y no se envía solo. |
| PF-20 | RF16, RF18 | Pregunta hablada y lectura en voz alta | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-6/11-celular-pregunta-hablada.png`, `evidencias/fase-6/02-lectura-silenciada.png` | Silenciar se conserva al reabrir la app. |
| PF-21 | RF14 | Permiso de micrófono negado | Aprobada | Emulador API 37 | `evidencias/fase-6/05-permiso-negado.png`, `evidencias/fase-6/06-permiso-negado-permanente.png` |  |
| PF-22 | RF14 | Voz sin entender o sin conexión | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-6/08-error-no-entendido.png`, `evidencias/fase-9/06-voz-sin-conexion.png` | En el Galaxy A15 sin red salía un mensaje genérico; se corrigió en la fase 9 y ahora muestra «Sin conexión para reconocer la voz». |
| PF-23 | RF23 | Respaldar ahora | Aprobada | Emulador API 37 | `evidencias/fase-7/04-respaldo-hecho-fecha-en-vivo.png` | La fecha del último respaldo cambia en vivo. |
| PF-24 | RF23 | Respaldo sin internet | Aprobada | Emulador API 37 | `evidencias/fase-7/07-respaldo-sin-internet.png` |  |
| PF-25 | RF23 | Restaurar desde Ajustes | Aprobada | Emulador API 37 | `evidencias/fase-7/06-datos-restaurados.png` |  |
| PF-26 | RF23 | Oferta de restauración en un teléfono sin datos | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-7/05-oferta-restaurar.png`, `evidencias/fase-9/08-celular-oferta-restaurar.png` |  |
| PF-27 | RF22 | Crear el perfil del ranking | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-8/01-pedir-nombre.png`, `evidencias/fase-8/02-mi-codigo-sin-amigos.png` |  |
| PF-28 | RF22 | Agregar y quitar amigos | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-8/03-error-codigo-propio.png`, `evidencias/fase-8/04-error-no-encontrado.png`, `evidencias/fase-8/09-confirmar-quitar-amigo.png` |  |
| PF-29 | RF22 | Ranking en vivo | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-8/07-ranking-actualizado-en-vivo.png`, `evidencias/fase-8/08-ranking-reordenado-en-vivo.png` | El cambio en un teléfono se vio en el otro en unos 3 segundos y la lista se reordenó sola. |
| PF-30 | RF12, RF13 | Dashboard | Aprobada | Emulador API 37 | `evidencias/fase-4/01-dashboard-periodo-actual.png`, `evidencias/fase-4/03-dashboard-por-semana.png`, `evidencias/fase-4/06-dashboard-sin-gastos.png` | Totales comparados contra SQL directo (S/ 1 910.50); los porcentajes suman 100. |
| PF-31 | RF24 | Gasto con ubicación y mapa | Aprobada | Emulador API 37 | `evidencias/fase-4/09-gasto-con-ubicacion.png`, `evidencias/fase-4/10-mapa-gastos.png` | Varios gastos en el mismo punto se agrupan en un marcador. |
| PF-32 | RF24 | Permiso de ubicación negado | Aprobada | Emulador API 37 | `evidencias/fase-4/08-permiso-negado.png` |  |

## 2. Pruebas de interfaz

| ID | Requerimiento | Descripción | Resultado | Dispositivo | Evidencia | Observaciones |
|---|---|---|---|---|---|---|
| PI-01 | RNF | Tema claro y oscuro | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-0/04-inicio-tema-oscuro.png` | El emulador se usó en tema claro y el Galaxy A15 en tema oscuro. |
| PI-02 | RNF | Estados vacíos | Aprobada | Emulador API 37 | `evidencias/fase-1/01-inicio-vacio.png`, `evidencias/fase-3/08-gastos-fijos-vacio.png`, `evidencias/fase-4/06-dashboard-sin-gastos.png`, `evidencias/fase-8/02-mi-codigo-sin-amigos.png` | Historial, Gastos fijos y Categorías pasaron a usar el componente de estado vacío en la fase 9. |
| PI-03 | RNF | Teclado, rotación y tamaño de letra | Aprobada | Galaxy A15 | `evidencias/fase-9/04-chat-horizontal-conserva-texto.png`, `evidencias/fase-9/05-inicio-letra-grande.png` | Al rotar no se pierde lo escrito. Con letra al 150 % las etiquetas de la barra inferior se partían a mitad de palabra; se corrigió con una sola línea y puntos suspensivos. |
| PI-04 | RNF | Diálogos, mensajes de error y accesibilidad | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-1/09-confirmar-eliminacion.png`, `evidencias/fase-5/07-confirmar-borrar-historial.png`, `evidencias/fase-8/09-confirmar-quitar-amigo.png`, `evidencias/fase-7/08-confirmar-cerrar-sesion.png` | Las descripciones de los botones de icono se verificaron con el árbol de accesibilidad (uiautomator); no se hizo un recorrido completo con TalkBack. |

## 3. Pruebas de navegación

| ID | Requerimiento | Descripción | Resultado | Dispositivo | Evidencia | Observaciones |
|---|---|---|---|---|---|---|
| PN-01 | RNF | Barra inferior | Aprobada | Emulador API 37 y Galaxy A15 |  | Recorrido repetido en todas las fases. |
| PN-02 | RNF | Flujo sin sesión | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-7/01-iniciar-sesion.png`, `evidencias/fase-7/11-recuperar-contrasena.png` |  |
| PN-03 | RNF | Arranque según el estado | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-2/01-bienvenida.png`, `evidencias/fase-7/01-iniciar-sesion.png` |  |
| PN-04 | RNF | Rutas secundarias | Aprobada | Emulador API 37 y Galaxy A15 |  | Incluye la entrada al ranking desde la tarjeta de racha y desde Ajustes. |
| PN-05 | RF24 | Mapa y botón atrás | Aprobada | Emulador API 37 | `evidencias/fase-4/10-mapa-gastos.png` |  |

## 4. Pruebas de datos

| ID | Requerimiento | Descripción | Resultado | Dispositivo | Evidencia | Observaciones |
|---|---|---|---|---|---|---|
| PD-01 | RF03 | Persistencia en Room | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-1/03-inicio-tras-reabrir.png` |  |
| PD-02 | RF09 | Categorías iniciales e integridad | Aprobada | Emulador API 37 | `evidencias/fase-1/10-categorias-ropa-oculta.png` |  |
| PD-03 | RNF | Migración de la base local | Aprobada | Emulador API 37 y Galaxy A15 |  | La app se actualizó sobre instalaciones con datos en cada fase (esquemas 1 a 6) sin perder movimientos, ajustes ni mensajes. |
| PD-04 | RNF | Esquemas exportados | Aprobada | Repositorio | `app/schemas/` | Existen 1.json a 6.json y la compilación no reporta errores de migración. |
| PD-05 | RF23 | Estructura de Firestore tras respaldar | Aprobada | API REST de Firestore |  | Cuenta de prueba A: 42 movimientos, 13 categorías, 2 gastos fijos, 1 día sin gasto y `config/ajustes`; los conteos del documento coinciden y no hay mensajes del chat. |
| PD-06 | RF23 | El respaldo reemplaza al anterior y la restauración es completa | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-9/09-celular-datos-restaurados.png` | La restauración en el Galaxy A15 dejó los mismos totales que el emulador (S/ 1 074.50 disponibles). El borrado de documentos que ya no existen en el teléfono está cubierto por pruebas unitarias. |
| PD-07 | RF22 | Perfil público sin montos | Aprobada | API REST de Firestore |  | El perfil solo tiene `nombre`, `codigo`, `racha`, `mejorRacha` y `actualizadoEn`. |

## 5. Pruebas de seguridad

| ID | Requerimiento | Descripción | Resultado | Dispositivo | Evidencia | Observaciones |
|---|---|---|---|---|---|---|
| PS-01 | RF23 | Sin sesión no se lee nada | Aprobada | API REST de Firestore |  | HTTP 403. |
| PS-02 | RF23 | Una cuenta no lee los datos de otra | Aprobada | API REST de Firestore |  | HTTP 403. |
| PS-03 | RF23 | Una cuenta no escribe en la de otra | Aprobada | API REST de Firestore |  | HTTP 403; no se creó el documento. |
| PS-04 | RF22 | Perfiles: lectura solo con sesión | Aprobada | API REST de Firestore |  | Con sesión HTTP 200; sin sesión HTTP 403. |
| PS-05 | RF22 | Perfiles: solo el dueño escribe, con campos válidos | Aprobada | API REST de Firestore |  | Perfil ajeno, campo `saldo`, nombre de 31 caracteres y código de 5: los cuatro intentos dieron HTTP 403. |
| PS-06 | RNF | Sin secretos en el repositorio | Aprobada | GitHub Actions |  | El job «Buscar secretos» pasó en todas las ejecuciones; `git check-ignore` confirma que ambos archivos están ignorados. |
| PS-07 | RNF | Lint, CodeQL e instalador firmado | Aprobada | GitHub Actions y PC |  | En el workflow cert pasaron Lint, CodeQL y la búsqueda de secretos. El instalador yunta-1.0.0.apk tiene firma v2 válida (apksigner) y su SHA-256 coincide con el archivo .sha256 publicado. |

## 6. Pruebas en dispositivos e instalación

| ID | Requerimiento | Descripción | Resultado | Dispositivo | Evidencia | Observaciones |
|---|---|---|---|---|---|---|
| PV-01 | RNF | Instalación desde GitHub en un teléfono limpio | Aprobada | Galaxy A15 | `evidencias/fase-9/10-oficial-primera-apertura.png`, `evidencias/fase-9/11-oficial-chat-con-ia.png` | Se instaló yunta-1.0.0.apk (paquete com.yunta.app, nunca instalado en el teléfono), el mismo archivo certificado que el workflow prod publicó como versión oficial v1.0.0 el 3 de diciembre de 2026 (SHA-256 idéntico). Abrió en el inicio de sesión, restauró el respaldo y el chat respondió con Gemini. |
| PV-02 | RNF | Recorrido completo en cada dispositivo | Aprobada | Emulador API 37 y Galaxy A15 |  | Cuenta, presupuesto, movimientos, chat, Dashboard y respaldo funcionaron en ambos sin cierres inesperados. |
| PV-03 | RF14, RF21 | Voz y notificaciones en teléfono físico | Aprobada | Galaxy A15 | `evidencias/fase-6/09-celular-texto-dictado.png`, `evidencias/fase-6/11-celular-pregunta-hablada.png` | Dictado y lectura en español funcionan en el Galaxy A15. La notificación del recordatorio se verificó en el emulador (fase 3). |
| PV-04 | RF24 | Ubicación en cada dispositivo | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-4/10-mapa-gastos.png` | En el Galaxy A15 se usó la ubicación real con permiso aproximado; el marcador apareció en el mapa. No se adjunta captura del teléfono para no publicar la ubicación del responsable. |
| PV-05 | RF23 | Respaldo entre dispositivos | Aprobada | Emulador API 37 y Galaxy A15 | `evidencias/fase-9/08-celular-oferta-restaurar.png`, `evidencias/fase-9/09-celular-datos-restaurados.png` | Respaldo hecho en el emulador y restaurado en el Galaxy A15 tras borrar los datos de la app. |
