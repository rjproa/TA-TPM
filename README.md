# Yunta

App Android de control de gastos personales con un asesor al que se le habla o escribe. Calcula cuánto se puede gastar según el ingreso mensual (regla 50/30/20 editable), ayuda a mantener el hábito de registrar con una racha diaria y respalda los datos en la nube.

El plan de construcción está en [PLAN-DE-FASES.md](PLAN-DE-FASES.md). Estado actual: fases 0 a 8 terminadas; la fase 9 (cierre) reúne las pruebas y la documentación.

## Descargar la app

| Versión | Qué es | Enlace |
|---|---|---|
| Oficial | La última versión promovida a producción | [Descargar](https://github.com/rjproa/TA-TPM/releases/latest) |
| Candidata | Versiones en certificación, etiquetadas `vX.Y.Z-rc.N` | [Ver todas](https://github.com/rjproa/TA-TPM/releases) |
| Yunta Dev | La última compilación de una rama de trabajo | [Descargar](https://github.com/rjproa/TA-TPM/releases/download/dev-latest/yunta-dev.apk) |

![Código QR hacia la página de descargas](docs/descargas-qr.png)

Al abrir el archivo, Android pide permitir la instalación desde el navegador o el gestor de archivos. "Yunta Dev" se instala como una app aparte y convive con la oficial. Los pasos con más detalle están en el [manual de usuario](docs/manual-de-usuario.md#1-instalación).

## Funcionalidades

- Cuenta con correo y contraseña: registro, inicio de sesión, recuperación de contraseña y cierre de sesión.
- Registro de ingresos y gastos con categoría, fecha, medio de pago y nota; edición, eliminación e historial con filtros.
- Categorías predefinidas y personalizables, que se pueden ocultar sin perder los movimientos.
- Presupuesto: ingreso mensual, día de cobro y reparto 50/30/20 editable, con alertas al 80 % y al 100 % de cada grupo.
- Gastos fijos que se registran solos cada mes.
- Racha de registro diario, botón «Hoy no gasté» y recordatorio diario por notificación.
- Dashboard con gasto por categoría, evolución por día o semana y comparación con periodos anteriores.
- Ubicación opcional por gasto y mapa de gastos con OpenStreetMap.
- Asesor Yunta: chat con Gemini que responde con los números del usuario y registra gastos con confirmación previa. Si no hay internet o la IA falla, responde con cálculos propios.
- Voz: dictado de gastos y preguntas, y lectura en voz alta de las respuestas.
- Respaldo manual en la nube y restauración, también al iniciar sesión en un teléfono sin datos.
- Ranking de rachas entre amigos con un código de amigo, sin exponer montos.

## Tecnologías

| Área | Tecnología | Versión |
|---|---|---|
| Lenguaje | Kotlin | 2.2.10 |
| Interfaz | Jetpack Compose (BOM) con Material 3 | 2026.09.00 |
| Compilación | Android Gradle Plugin | 9.4.0 |
| Navegación | Navigation Compose | 2.10.2 |
| Ciclo de vida | Lifecycle | 2.11.0 |
| Datos locales | Room (con KSP 2.3.14) | 2.8.5 |
| Tareas programadas | WorkManager | 2.12.0 |
| Gráficos | Vico | 3.2.3 |
| Mapa | osmdroid (OpenStreetMap) | 6.1.20 |
| Ubicación | Google Play Services Location | 21.4.0 |
| Red | Retrofit con conversor Gson | 3.0.0 |
| Red | OkHttp | 4.12.0 |
| Nube | Firebase (BOM): Authentication y Cloud Firestore | 34.19.0 |
| IA | Gemini, API REST `generateContent` (Google AI Studio) | modelo `gemini-3.5-flash-lite` |
| Voz | SpeechRecognizer y TextToSpeech de Android | incluidos en el sistema |

Android 8 (API 26) como mínimo y compilación con el SDK 37. Todas las versiones están en [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Requisitos

- Android Studio 2026.1 o superior, con el SDK de Android 37. Usa el JDK que trae incluido; no hace falta instalar otro.
- Un emulador o un teléfono con Android 8 o superior.

## Cómo compilar

1. Abre la carpeta del proyecto en Android Studio y espera a que termine la sincronización de Gradle.
2. Crea o edita `local.properties` en la raíz con la clave de Gemini (ver más abajo). Este archivo no se sube al repositorio.
3. Pide al equipo el archivo `google-services.json` por un canal privado y cópialo en `app/`. Tampoco se sube al repositorio. Sin él la app compila, pero la pantalla de inicio de sesión muestra «Falta configurar Firebase» y no se puede entrar.
4. Pulsa Run, o desde la terminal:

```
./gradlew installDebug        # compila e instala "Yunta Dev" en el dispositivo conectado
./gradlew testDebugUnitTest   # ejecuta las pruebas unitarias
```

### Clave de Gemini

El asesor usa Gemini (Google AI Studio). La clave se crea en aistudio.google.com y se guarda en `local.properties`:

```
GEMINI_API_KEY=tu_clave_aqui
```

Sin la clave la app compila y funciona igual: el asesor responde con sus propios cálculos y avisa que no pudo consultar a Yunta. Después de cambiar la clave hay que volver a compilar.

## Ramas y publicación

| Rama | Workflow | Qué ocurre en cada push |
|---|---|---|
| `feature/*` | [dev](.github/workflows/dev.yml) | Busca secretos, prueba, compila y publica "Yunta Dev" |
| `construccion` | [dev](.github/workflows/dev.yml) | Rama principal de desarrollo: lo mismo que `feature/*` |
| `develop` | [cert](.github/workflows/cert.yml) | Revisa secretos, configuración y código; si todo pasa, compila, firma y publica una versión candidata |
| `main` | [prod](.github/workflows/prod.yml) | No compila: promueve a versión oficial el instalador ya certificado, previa aprobación manual |

Flujo: `feature/*` → `construccion` → `develop` → `main`.

Reglas del flujo:

- Las ramas `feature/*` salen de `construccion` y vuelven a ella; en `construccion` también se puede trabajar directo.
- `develop` solo recibe PR desde `construccion`, y `main` solo desde `develop` (lo comprueba [origen-pr](.github/workflows/origen-pr.yml)). Nadie hace push directo a `develop` ni a `main`, ni siquiera para correcciones urgentes: prod solo promueve código idéntico al que se certificó.
- Los PR hacia `develop` y `main` se fusionan con merge commit (no squash ni rebase), para que las tres ramas compartan historia.
- Las ramas `feature/*` se borran solas al fusionar su PR. `construccion`, `develop` y `main` no se pueden borrar.
- Los cambios que solo tocan `.github/`, `docs/` o archivos `.md` no ejecutan cert ni prod: no son una versión nueva de la app.
- Para publicar una versión oficial nueva hay que subir `yunta.versionName` en `gradle.properties`.
- La clave de firma no está en el repositorio. El archivo `app/debug.keystore` es una clave de pruebas compartida y no es secreta.
- La versión instalada se ve en la app, en Ajustes.

### Secretos de GitHub Actions

Se configuran en Settings, Secrets and variables, Actions. Aquí solo se listan los nombres.

| Secreto | Para qué sirve | Lo usan |
|---|---|---|
| `GOOGLE_SERVICES_JSON` | Contenido de `google-services.json`; se escribe en `app/` durante la compilación para que el instalador pueda iniciar sesión y respaldar. | dev, cert |
| `GEMINI_API_KEY` | Clave de Gemini que se incorpora a la app compilada. | dev, cert |
| `KEYSTORE_BASE64` | Archivo de la clave de firma codificado en base64. | cert |
| `KEYSTORE_PASSWORD` | Contraseña del archivo de claves. | cert |
| `KEY_ALIAS` | Alias de la clave dentro del archivo. | cert |
| `KEY_PASSWORD` | Contraseña de esa clave. | cert |

Sin `GOOGLE_SERVICES_JSON` o `GEMINI_API_KEY`, el workflow `dev` compila igual pero el instalador no podrá iniciar sesión o responderá sin IA. El workflow `cert` se detiene si faltan los de firma o `GOOGLE_SERVICES_JSON`. Además, `prod` usa el entorno `produccion` de GitHub, que exige una aprobación manual.

## Reglas de seguridad de Firestore

Las reglas están en [`firestore.rules`](firestore.rules) y deben publicarse en la consola de Firebase (Firestore, Reglas) para que el respaldo y el ranking funcionen:

- `usuarios/{uid}/**`: solo lo lee y escribe la cuenta dueña.
- `perfiles/{uid}`: lo lee cualquier cuenta con sesión; solo el dueño lo crea, actualiza o borra, y el documento solo puede tener los campos `nombre`, `codigo`, `racha`, `mejorRacha` y `actualizadoEn`, con sus tipos y límites.

## Estructura

El código está en `app/src/main/java/com/yunta/app/`:

| Carpeta | Contenido |
|---|---|
| `domain/` | Modelos y cálculos, sin dependencias de Android |
| `data/` | Repositorios y fuentes de datos (Room, Gemini, Firebase) |
| `di/` | Contenedor que crea los objetos compartidos |
| `ui/` | Pantallas, ViewModels, navegación, componentes y tema |
| `voz/` | Reconocimiento y lectura en voz alta |
| `ubicacion/` | Ubicación actual |
| `trabajo/` | Tareas programadas y notificaciones |

## Documentación

| Documento | Contenido |
|---|---|
| [Manual de usuario](docs/manual-de-usuario.md) | Instalación y uso de cada función |
| [Plan de pruebas](docs/pruebas/plan-de-pruebas.md) | Pruebas funcionales, de interfaz, navegación, datos, seguridad y dispositivos |
| [Resultados de las pruebas](docs/pruebas/resultados.md) | Registro de la ejecución del plan |
| [Arquitectura](docs/diagramas/arquitectura.md) | Capas, fuentes de datos y CI/CD |
| [Modelo de datos](docs/diagramas/modelo-de-datos.md) | Tablas de Room y estructura de Firestore |
| [Mapa de navegación](docs/diagramas/navegacion.md) | Rutas y flujo entre pantallas |
| [Evidencias](docs/evidencias/) | Capturas por fase |
| [Plan de fases](PLAN-DE-FASES.md) | Requerimientos, fases y decisiones técnicas |
