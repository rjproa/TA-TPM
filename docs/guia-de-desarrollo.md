# Guía de desarrollo

Detalles técnicos para trabajar en el proyecto. La presentación general está en el [README](../README.md).

## Compilar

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
| `feature/*` | [dev](../.github/workflows/dev.yml) | Busca secretos, prueba, compila y publica "Yunta Dev" |
| `construccion` | [dev](../.github/workflows/dev.yml) | Rama principal de desarrollo: lo mismo que `feature/*` |
| `develop` | [cert](../.github/workflows/cert.yml) | Revisa secretos, configuración y código; si todo pasa, compila, firma y publica una versión candidata |
| `main` | [prod](../.github/workflows/prod.yml) | No compila: promueve a versión oficial el instalador ya certificado, previa aprobación manual |

Flujo: `feature/*` → `construccion` → `develop` → `main`.

Reglas del flujo:

- Las ramas `feature/*` salen de `construccion` y vuelven a ella; en `construccion` también se puede trabajar directo.
- `develop` solo recibe PR desde `construccion`, y `main` solo desde `develop` (lo comprueba [origen-pr](../.github/workflows/origen-pr.yml)). Nadie hace push directo a `develop` ni a `main`, ni siquiera para correcciones urgentes: prod solo promueve código idéntico al que se certificó.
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

Las reglas están en [`firestore.rules`](../firestore.rules) y deben publicarse en la consola de Firebase (Firestore, Reglas) para que el respaldo y el ranking funcionen:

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
