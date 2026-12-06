# Yunta

App Android para controlar tus gastos personales, con un asesor al que le puedes hablar o escribir.

Yunta calcula cuánto puedes gastar según tu ingreso (regla 50/30/20), te ayuda a mantener el hábito de registrar con una racha diaria y respalda tus datos en la nube.

## Descargar

| Versión | Enlace |
|---|---|
| Oficial | [Descargar](https://github.com/rjproa/Yunta/releases/latest) |
| Candidatas | [Ver todas](https://github.com/rjproa/Yunta/releases) |
| Yunta Dev (pruebas) | [Descargar](https://github.com/rjproa/Yunta/releases/download/dev-latest/yunta-dev.apk) |

![Código QR hacia la página de descargas](docs/descargas-qr.png)

Requiere Android 8 o superior. La instalación paso a paso está en el [manual de usuario](docs/manual-de-usuario.md#1-instalación).

## Funcionalidades

- **Movimientos:** ingresos y gastos con categoría, fecha y nota, e historial con filtros.
- **Presupuesto:** reparto 50/30/20 editable, con alertas al 80 % y al 100 %.
- **Hábitos:** racha diaria, recordatorio y gastos fijos que se registran solos.
- **Dashboard:** gasto por categoría, evolución en el tiempo y mapa de gastos.
- **Asesor Yunta:** chat con IA que responde con tus números. También funciona por voz.
- **Cuenta y respaldo:** inicio de sesión, respaldo en la nube y restauración en otro teléfono.
- **Amigos:** ranking de rachas, sin mostrar montos.

## Tecnologías

Kotlin · Jetpack Compose · Room · WorkManager · Firebase (Auth y Firestore) · Gemini · OpenStreetMap

Las versiones exactas están en [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Desarrollo local

1. Abre el proyecto en Android Studio 2026.1 o superior.
2. Agrega tu clave de Gemini en `local.properties`: `GEMINI_API_KEY=tu_clave`. Es opcional: sin la clave, el asesor responde con sus propios cálculos.
3. Copia `google-services.json` en `app/`. Pídelo al equipo; sin él no se puede iniciar sesión.
4. Pulsa Run, o ejecuta `./gradlew installDebug`.

## Flujo de trabajo

```
feature/*  →  construccion  →  develop  →  main
  pruebas       desarrollo      certificación   producción
```

- Cada etapa publica su propia versión de la app: Yunta Dev, candidata y oficial.
- `develop` y `main` solo reciben cambios por pull request desde la rama anterior. El paso a producción requiere aprobación manual.
- Para publicar una versión nueva, sube `yunta.versionName` en `gradle.properties`.

Las reglas completas, los secretos de CI y la configuración de Firebase están en la [guía de desarrollo](docs/guia-de-desarrollo.md).

## Documentación

- [Manual de usuario](docs/manual-de-usuario.md)
- [Guía de desarrollo](docs/guia-de-desarrollo.md)
- [Plan de pruebas](docs/pruebas/plan-de-pruebas.md) y [resultados](docs/pruebas/resultados.md)
- [Arquitectura](docs/diagramas/arquitectura.md), [modelo de datos](docs/diagramas/modelo-de-datos.md) y [navegación](docs/diagramas/navegacion.md)
- [Plan de fases](PLAN-DE-FASES.md) y [evidencias](docs/evidencias/)

## Licencia

[MIT](LICENSE)
