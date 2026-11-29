# Manual de usuario de Yunta

Yunta es una app Android para controlar gastos personales. Calcula cuánto puedes gastar según tu ingreso y tiene un asesor, Yunta, al que le puedes escribir o hablar. Este manual explica cómo instalarla y usarla.

Las capturas citadas están en la carpeta [evidencias](evidencias/) y se tomaron durante la construcción de cada fase.

## Contenido

1. [Instalación](#1-instalación)
2. [Cuenta: crear, iniciar sesión y recuperar la contraseña](#2-cuenta)
3. [Primera configuración](#3-primera-configuración)
4. [Registrar movimientos](#4-registrar-movimientos)
5. [Gastos fijos](#5-gastos-fijos)
6. [Presupuesto y alertas](#6-presupuesto-y-alertas)
7. [Racha y «Hoy no gasté»](#7-racha-y-hoy-no-gasté)
8. [Dashboard y mapa de gastos](#8-dashboard-y-mapa-de-gastos)
9. [Chat con Yunta](#9-chat-con-yunta)
10. [Respaldo y restauración](#10-respaldo-y-restauración)
11. [Ranking de amigos](#11-ranking-de-amigos)
12. [Ajustes y cerrar sesión](#12-ajustes-y-cerrar-sesión)
13. [Preguntas frecuentes](#13-preguntas-frecuentes)

## 1. Instalación

Requisitos: un teléfono con Android 8 o superior.

| Versión | Qué es | Enlace |
|---|---|---|
| Oficial | La última versión promovida a producción | [Descargar](https://github.com/rjproa/TA-TPM/releases/latest) |
| Candidata | Versiones en certificación, etiquetadas `vX.Y.Z-rc.N` | [Ver todas](https://github.com/rjproa/TA-TPM/releases) |
| Yunta Dev | La última compilación de una rama de trabajo | [Descargar](https://github.com/rjproa/TA-TPM/releases/download/dev-latest/yunta-dev.apk) |

Para usar la app normal, elige la versión **Oficial**. También puedes escanear el código QR de la [página principal](../README.md).

Pasos:

1. Abre el enlace desde el teléfono y descarga el archivo `.apk` de la sección «Assets» de la versión.
2. Abre el archivo descargado (desde la notificación de descarga o desde el gestor de archivos).
3. Si Android avisa que no permite instalar apps de este origen, toca **Configuración** y activa **Permitir desde esta fuente** para el navegador o el gestor de archivos que estás usando. Después vuelve atrás y toca **Instalar**.
4. Al terminar, toca **Abrir**.

La ruta exacta del permiso cambia según la marca del teléfono. Suele llamarse «Instalar apps desconocidas» o «Orígenes desconocidos». «Yunta Dev» se instala como una app aparte y puede convivir con la oficial, cada una con sus propios datos.

## 2. Cuenta

La app exige una cuenta para entrar. La cuenta sirve para respaldar tus datos y recuperarlos en otro teléfono.

![Pantalla de inicio de sesión](evidencias/fase-7/01-iniciar-sesion.png)

**Crear una cuenta**

1. En la pantalla de inicio de sesión toca «¿No tienes cuenta? Regístrate».
2. Escribe tu correo y una contraseña de al menos 6 caracteres, y repítela.
3. Toca «Crear cuenta».

La app avisa si el correo no es válido, si la contraseña es corta, si las contraseñas no coinciden o si el correo ya está registrado.

![Validaciones del registro](evidencias/fase-7/02-registro-validaciones.png)

**Iniciar sesión**

Escribe tu correo y contraseña y toca «Entrar». Si algún dato es incorrecto verás «Correo o contraseña incorrectos».

**Recuperar la contraseña**

1. Toca «Olvidé mi contraseña».
2. Escribe tu correo y toca «Enviar enlace».
3. Abre el correo que te llega (revisa también spam) y sigue el enlace para elegir una contraseña nueva.

![Recuperar contraseña](evidencias/fase-7/11-recuperar-contrasena.png)

## 3. Primera configuración

La primera vez que entras con una cuenta nueva, Yunta te da la bienvenida y te pide tres datos.

![Bienvenida](evidencias/fase-2/01-bienvenida.png)

- **Ingreso mensual:** lo que recibes al mes, en soles.
- **Día de cobro:** el día en que empieza tu mes (de 1 a 31). Si cobras el 30, un gasto del 29 cuenta en el periodo anterior y uno del 30 en el actual.
- **Reparto del ingreso:** por defecto sigue la regla 50/30/20: 50 % para necesidades, 30 % para gustos y 20 % para ahorro. Puedes cambiar los porcentajes, pero deben sumar 100. El botón «Usar 50/30/20» restaura el reparto original.

Con un ingreso de S/ 2 000, la app asigna S/ 1 000 a necesidades, S/ 600 a gustos y S/ 400 a ahorro. La pantalla muestra una vista previa antes de guardar.

![Reparto del ingreso](evidencias/fase-2/03-bienvenida-reparto.png)

Toca «Empezar» para entrar a la app. Más tarde puedes cambiar estos datos en Ajustes, Presupuesto.

## 4. Registrar movimientos

La app tiene cinco pestañas en la barra inferior: Inicio, Historial, Dashboard, Yunta y Ajustes.

**Registrar un movimiento**

1. En Inicio toca «Registrar».
2. Elige Gasto o Ingreso.
3. Escribe el monto (solo números, con dos decimales como máximo).
4. Elige la categoría, la fecha (Hoy, Ayer u otra) y el medio de pago: Efectivo, Yape/Plin o Tarjeta.
5. Si quieres, escribe una nota.
6. Si registras un gasto, puedes activar «Guardar ubicación» para verlo luego en el mapa. Está apagado por defecto y la app pide el permiso solo en ese momento.
7. Toca «Guardar».

![Formulario con fecha](evidencias/fase-1/02-formulario-con-fecha.png)

El monto no puede estar vacío ni ser cero, y debes elegir una categoría.

![Validación del formulario](evidencias/fase-0/02-formulario-validacion.png)

**Consultar el historial**

La pestaña Historial agrupa los movimientos por día. Puedes filtrar por fecha, categoría y medio de pago, solos o combinados, y quitarlos con «Quitar filtros». En la parte superior ves el total de ingresos y gastos de lo que estás viendo.

![Historial por día](evidencias/fase-1/04-historial-por-dia.png)
![Filtros combinados](evidencias/fase-1/06-historial-filtros-combinados.png)

**Editar o eliminar**

Toca un movimiento para editarlo. Dentro puedes usar «Eliminar movimiento»; la app pide confirmación porque no se puede deshacer.

![Confirmar eliminación](evidencias/fase-1/09-confirmar-eliminacion.png)

**Categorías**

En Ajustes, Categorías puedes crear, renombrar y ocultar categorías, y asignar el grupo del presupuesto (Necesidad, Gusto o Ahorro) a las de gasto. Una categoría oculta no aparece al registrar, pero sus movimientos se conservan.

![Categorías con una oculta](evidencias/fase-1/10-categorias-ropa-oculta.png)

## 5. Gastos fijos

Sirven para pagos que se repiten cada mes, como el alquiler o una suscripción. Los defines una vez y Yunta los registra sola.

1. Ve a Ajustes, Gastos fijos, y toca «Nuevo gasto fijo».
2. Indica monto, categoría, medio de pago, día del mes y una nota.
3. Toca «Guardar».

![Nuevo gasto fijo](evidencias/fase-3/09-nuevo-gasto-fijo.png)

Si el día de este mes ya pasó, el primer registro ocurre el mes siguiente. Cada gasto fijo se registra una sola vez por mes, aunque abras la app muchas veces. Al registrarse, aparece un aviso y el movimiento figura en el historial como «Gasto fijo».

![Aviso de gasto fijo registrado](evidencias/fase-3/11-aviso-gasto-fijo-registrado.png)

Puedes editar un gasto fijo o eliminarlo. Al eliminarlo se deja de registrar, pero los movimientos que ya se crearon se conservan.

## 6. Presupuesto y alertas

La pantalla de Inicio resume tu periodo: cuánto tienes disponible, cuánto llevas gastado y cuántos días quedan. Debajo hay una barra por cada grupo (necesidades, gustos y ahorro) que indica cuánto te queda o cuánto te pasaste.

![Inicio con presupuesto](evidencias/fase-2/04-inicio-presupuesto.png)

Yunta te avisa dentro de la app cuando llegas al 80 % de un grupo y cuando alcanzas el 100 %.

![Alerta al 80 %](evidencias/fase-2/05-alerta-80.png)
![Alerta al 100 %](evidencias/fase-2/06-alerta-100.png)

Para cambiar el ingreso, el día de cobro o los porcentajes, ve a Ajustes, Presupuesto.

![Editar presupuesto](evidencias/fase-2/08-editar-presupuesto.png)

## 7. Racha y «Hoy no gasté»

La racha cuenta los días seguidos en que registraste al menos un movimiento o marcaste «Hoy no gasté». Se ve en una tarjeta de Inicio, con la racha actual y tu mejor racha.

![Racha en Inicio](evidencias/fase-3/02-inicio-racha.png)

Si un día no gastaste nada, toca «Hoy no gasté» en la tarjeta. La racha se mantiene sin crear ningún movimiento. Si te saltas un día sin registrar nada, la racha vuelve a empezar.

![Racha tras «Hoy no gasté»](evidencias/fase-3/07-racha-tras-hoy-no-gaste.png)

**Recordatorio diario.** En Ajustes puedes activar o desactivar el recordatorio y elegir la hora. Yunta te envía una notificación si ese día todavía no registraste nada. En Android 13 o superior la app pide permiso para mostrar notificaciones; si lo niegas, el recordatorio no llegará hasta que lo actives en los ajustes del teléfono.

![Notificación de recordatorio](evidencias/fase-3/05-notificacion-recordatorio.png)

## 8. Dashboard y mapa de gastos

La pestaña Dashboard muestra tus gastos del periodo en tres bloques:

- **Gasto por categoría:** cómo se reparte el gasto, con montos y porcentajes.
- **Evolución del gasto:** la serie por día o por semana, según elijas «Por día» o «Por semana».
- **Últimos 6 periodos:** comparación con los periodos anteriores, con un texto que indica cuánto más o menos gastaste.

Con las flechas del selector cambias de periodo y los tres bloques se actualizan. Si no hay gastos, aparece el mensaje «Sin gastos en este periodo».

![Dashboard](evidencias/fase-4/01-dashboard-periodo-actual.png)
![Evolución y comparación](evidencias/fase-4/02-dashboard-evolucion-comparacion.png)

**Mapa de gastos.** Los gastos guardados con ubicación se ven en un mapa de OpenStreetMap. Toca «Ver mapa de gastos» en el Dashboard: se muestran los gastos del periodo elegido. Al tocar un marcador ves la categoría, el monto y la fecha. El mapa necesita internet para cargar las teselas.

![Mapa de gastos](evidencias/fase-4/10-mapa-gastos.png)

Si negaste el permiso de ubicación, el gasto se guarda igual, solo que sin ubicación.

![Permiso de ubicación negado](evidencias/fase-4/08-permiso-negado.png)

## 9. Chat con Yunta

La pestaña Yunta es un chat con tu asesor. Yunta conoce tu presupuesto y tus gastos del periodo, y te responde con esos números.

![Chat vacío](evidencias/fase-5/01-chat-vacio.png)

**Por texto**

Escribe un mensaje y toca enviar. Ejemplos: «¿Cuánto me queda este mes?» o «¿Puedo comprarme un polo de 60 soles?». También hay sugerencias para empezar.

![Pregunta de compra](evidencias/fase-5/02-pregunta-polo.png)

**Registrar un gasto desde el chat**

Cuéntale el gasto con tus palabras, por ejemplo «Gasté 30 en comida». Yunta muestra una tarjeta «Gasto detectado» con monto, categoría y fecha. Revísala y confirma para guardarlo, o cancela para no guardar nada. Si Yunta no reconoce la categoría, te pide que la elijas. Nada se guarda sin tu confirmación.

![Tarjeta de confirmación](evidencias/fase-5/04-tarjeta-confirmacion.png)
![Gasto guardado desde el chat](evidencias/fase-5/05-gasto-guardado-desde-chat.png)

**Por voz**

- Toca el micrófono y habla. Puedes hacer una pregunta o dictar un gasto, por ejemplo «hoy gasté treinta soles en comida».
- La app muestra el texto reconocido antes de enviarlo.
- La primera vez Android pide permiso para usar el micrófono.
- Las respuestas de Yunta se leen en voz alta. Con el icono del altavoz puedes silenciar o reactivar la lectura.
- Un gasto dictado también pasa por la tarjeta de confirmación.

![Micrófono y altavoz](evidencias/fase-6/01-chat-con-microfono-y-altavoz.png)
![Escuchando](evidencias/fase-6/07-escuchando.png)
![Tarjeta de un gasto dictado](evidencias/fase-6/10-celular-tarjeta-dictada.png)

**Historial del chat**

Los mensajes se guardan en el teléfono. Con «Borrar historial» y su confirmación se elimina la conversación; los gastos que ya registraste no cambian. El historial del chat no se incluye en el respaldo en la nube.

![Confirmar borrado del historial](evidencias/fase-5/07-confirmar-borrar-historial.png)

## 10. Respaldo y restauración

El respaldo copia tus datos a tu cuenta en la nube para que puedas recuperarlos si cambias de teléfono. No es automático: lo haces tú.

**Respaldar.** Ve a Ajustes, sección «Respaldo en la nube», y toca «Respaldar ahora». Se guardan movimientos, categorías, ajustes, gastos fijos y días sin gasto. La fecha de «Último respaldo» se actualiza al terminar. Cada respaldo reemplaza al anterior.

![Respaldo hecho](evidencias/fase-7/04-respaldo-hecho-fecha-en-vivo.png)

**Restaurar.** Hay dos caminos:

1. Si inicias sesión en un teléfono sin movimientos y tu cuenta tiene respaldo, la app muestra «Respaldo encontrado» y te ofrece restaurarlo.
2. En Ajustes toca «Restaurar» y confirma. Los datos de este teléfono se reemplazan por los del último respaldo; el historial del chat no cambia.

![Oferta de restauración](evidencias/fase-7/05-oferta-restaurar.png)
![Datos restaurados](evidencias/fase-7/06-datos-restaurados.png)

Sin internet, la app avisa que no pudo respaldar y sigue funcionando; inténtalo de nuevo cuando tengas conexión.

![Respaldo sin internet](evidencias/fase-7/07-respaldo-sin-internet.png)

## 11. Ranking de amigos

El ranking compara rachas con tus amigos. Solo se comparte tu nombre, tu código de amigo y tus rachas. Nunca se comparten montos ni movimientos.

Para entrar, toca «Ver ranking ›» en la tarjeta de racha de Inicio, o ve a Ajustes, «Amigos y ranking».

1. **Elige tu nombre.** La primera vez la app te pide el nombre con el que te verán (hasta 30 caracteres). Hasta entonces no se publica nada.
2. **Comparte tu código.** Verás «Tu código de amigo», de 6 caracteres. Puedes copiarlo o compartirlo.
3. **Agrega amigos.** Toca «Agregar amigo» e ingresa el código de otra persona. Si el código no existe o es el tuyo, la app lo indica.
4. **Mira el ranking.** Se ordena por racha actual y se actualiza en vivo cuando cambia la racha de alguien. Los empates comparten posición.
5. **Quita amigos** con el botón de quitar, que pide confirmación.

La amistad funciona en un solo sentido, como «seguir»: agregar a alguien no hace que esa persona te vea a ti. Cada cuenta decide a quién ve en su ranking.

![Tu código y amigos](evidencias/fase-8/02-mi-codigo-sin-amigos.png)
![Ranking actualizado en vivo](evidencias/fase-8/07-ranking-actualizado-en-vivo.png)
![Confirmar quitar amigo](evidencias/fase-8/09-confirmar-quitar-amigo.png)

## 12. Ajustes y cerrar sesión

La pestaña Ajustes reúne:

- **Presupuesto:** ingreso, día de cobro y porcentajes.
- **Categorías** y **Gastos fijos.**
- **Recordatorio diario:** activar y elegir la hora.
- **Amigos y ranking.**
- **Respaldo en la nube:** respaldar y restaurar.
- **Cuenta:** «Cerrar sesión».
- **Versión:** número de versión y de compilación, útil para reportar problemas.

![Ajustes](evidencias/fase-3/03-ajustes.png)

**Cerrar sesión.** Toca «Cerrar sesión» y confirma. Tus datos se quedan en el teléfono y puedes volver a entrar cuando quieras.

![Confirmar cerrar sesión](evidencias/fase-7/08-confirmar-cerrar-sesion.png)

## 13. Preguntas frecuentes

**¿Funciona sin internet?**
Sí, para lo esencial. Registrar movimientos, el historial, el presupuesto, la racha, los gastos fijos y el dashboard funcionan sin conexión porque los datos están en el teléfono. Necesitan internet: iniciar sesión, crear cuenta, recuperar contraseña, respaldar y restaurar, el ranking, el reconocimiento de voz, las respuestas redactadas por la IA y las teselas del mapa.

**Sin internet el chat responde de forma distinta.**
Es normal. Yunta responde con sus propios cálculos, sin redacción de la IA, y marca el mensaje con «Sin conexión con Yunta».

![Chat sin internet](evidencias/fase-5/06-sin-internet.png)

**La IA no responde.**
1. Revisa tu conexión a internet.
2. Si el mensaje aparece como «Sin conexión con Yunta», la app usó sus cálculos porque no pudo consultar a la IA. Prueba de nuevo en unos minutos: el servicio gratuito tiene un límite de uso.
3. Si pasa siempre y compilaste la app tú mismo, comprueba que `GEMINI_API_KEY` está en `local.properties` y vuelve a compilar (ver el [README](../README.md)). El instalador oficial ya la incluye.

**La app me pide permisos. ¿Cuáles y por qué?**

| Permiso | Para qué | Si lo niegas |
|---|---|---|
| Micrófono | Dictar gastos y preguntas | El chat sigue funcionando por texto. Puedes activarlo después en los ajustes del teléfono. |
| Ubicación aproximada | Guardar dónde hiciste un gasto (opcional) | El gasto se guarda sin ubicación. |
| Notificaciones | Recordatorio diario | No recibes el recordatorio. |

![Permiso del micrófono negado](evidencias/fase-6/05-permiso-negado.png)

**El micrófono no entiende lo que digo.**
Habla cerca del teléfono y en un lugar tranquilo. El reconocimiento usa el servicio de voz de Google: comprueba que la app de Google esté instalada, que el español esté disponible y que tengas internet. Si aparece «Este teléfono no tiene servicio de reconocimiento de voz», ese teléfono no lo trae.

**Olvidé mi contraseña.**
Usa «Olvidé mi contraseña» en la pantalla de inicio de sesión.

**Cambié de teléfono. ¿Cómo recupero mis datos?**
Instala la app, inicia sesión con la misma cuenta y acepta «Respaldo encontrado». Solo se recupera lo que respaldaste antes con «Respaldar ahora».

**El instalador no me deja instalar.**
Activa el permiso para instalar desde el navegador o el gestor de archivos que usaste (ver la [instalación](#1-instalación)). Si ya tenías instalada otra versión firmada con una clave distinta, desinstálala primero; «Yunta Dev» no genera ese conflicto porque es una app aparte.

**¿Dónde veo qué versión tengo?**
Al final de Ajustes.
