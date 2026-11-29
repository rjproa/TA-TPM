# Arquitectura

Yunta sigue MVVM con una capa de repositorios entre los ViewModel y las fuentes de datos. Room es la fuente principal: la app funciona sin internet. Las dependencias se crean a mano en `AppContainer`, sin librerías de inyección.

## Capas

```mermaid
flowchart TB
    subgraph UI["Capa UI: Jetpack Compose y ViewModel"]
        direction LR
        Pantallas["Pantallas Compose<br/>Inicio, Historial, Dashboard,<br/>Asesor, Ajustes, Cuenta, Ranking"]
        VM["ViewModel de cada pantalla"]
        Pantallas --> VM
    end

    subgraph Dominio["Dominio: cálculos y modelos sin Android"]
        Calc["CalculadoraPresupuesto, Periodo, Racha,<br/>Resumen, Recurrentes, InterpreteMensaje"]
    end

    subgraph Repos["Repositorios"]
        direction LR
        RM["Movimiento, Categoria, Ajustes,<br/>Racha, GastoRecurrente, Resumen"]
        RA["Asesor"]
        RC["Auth, Respaldo, Amigos"]
    end

    subgraph Fuentes["Fuentes de datos"]
        Room[("Room<br/>yunta.db v6")]
        Gemini["Retrofit y OkHttp<br/>API Gemini generateContent"]
        FAuth["Firebase Auth"]
        FStore["Cloud Firestore"]
        Voz["SpeechRecognizer y TextToSpeech"]
        Loc["FusedLocation"]
        WM["WorkManager"]
    end

    Contenedor["AppContainer<br/>crea y comparte los repositorios"]

    VM --> Repos
    VM --> Calc
    Repos --> Calc
    RM --> Room
    RA --> Room
    RA --> Gemini
    RC --> FAuth
    RC --> FStore
    RC --> Room
    VM --> Voz
    VM --> Loc
    WM --> RM
    Contenedor -.-> Repos
    Contenedor -.-> WM
    Contenedor -.-> Loc
```

## Responsabilidades

| Elemento | Qué hace |
|---|---|
| `ui/` | Pantallas Compose y su ViewModel, navegación, componentes y tema. Los ViewModel leen los repositorios desde `AppContainer`. |
| `domain/` | Modelos y cálculos puros: periodo, presupuesto, racha, resumen, recurrentes y el intérprete de mensajes del asesor. Tienen pruebas unitarias. |
| `data/repository/` | Interfaces con una implementación para Room y otra para Firestore (`RespaldoRepositoryFirestore`, `AmigosRepositoryFirestore`). |
| `data/local/` | Room: entidades, DAO y migraciones automáticas del esquema 1 al 6. |
| `data/remote/ia/` | Retrofit con conversor Gson hacia Gemini. `ProveedorIA` es la interfaz y `ProveedorGemini` la implementación. Si falla, el asesor responde con `RespuestaSinIA`. |
| `data/remote/firebase/` | Fuentes de datos de Authentication y Firestore. Sin `google-services.json` no hay `FirebaseApp` y la app lo avisa en el acceso. |
| `voz/` | `ReconocedorVoz` (SpeechRecognizer) y `LectorVoz` (TextToSpeech). |
| `ubicacion/` | `ProveedorUbicacionFused`, ubicación actual con Google Play Services. |
| `trabajo/` | `RecordatorioWorker` y `RecurrentesWorker`, programados con WorkManager, y las notificaciones. |
| `di/AppContainer.kt` | Contenedor manual. También publica la racha en Firestore mientras haya sesión. |

## Flujo de datos del asesor

```mermaid
sequenceDiagram
    participant U as Usuario
    participant S as AsesorScreen y ViewModel
    participant R as AsesorRepository
    participant G as Gemini
    participant DB as Room

    U->>S: Escribe o dicta un mensaje
    S->>R: enviar
    R->>DB: Guarda el mensaje y lee el contexto financiero
    R->>G: generateContent con personalidad y contexto
    alt Hay respuesta
        G-->>R: Texto de Yunta
    else Sin internet o error
        R-->>R: Respuesta sin IA con cálculos propios
    end
    R->>DB: Guarda la respuesta
    R-->>S: Respuesta o gasto detectado
    S-->>U: Texto, lectura en voz alta o tarjeta de confirmación
```

## CI/CD

Tres workflows de GitHub Actions publican según la rama. La clave de firma y las claves de servicios viven en los secretos del repositorio.

```mermaid
flowchart LR
    F["feature/*"] -->|push| Dev["dev.yml<br/>Gitleaks, pruebas, assembleDebug"]
    Dev --> RDev["Release dev-latest<br/>Yunta Dev"]
    F -->|PR| D["develop"]
    D -->|push| Cert["cert.yml<br/>Gitleaks, Lint, CodeQL,<br/>pruebas, assembleRelease firmado"]
    Cert --> RC2["Pre-release vX.Y.Z-rc.N<br/>con SHA-256"]
    D -->|PR| M["main"]
    M -->|push| Prod["prod.yml<br/>localiza la candidata y verifica el hash"]
    Prod -->|aprobación manual| ROf["Release oficial vX.Y.Z"]
```

Versión editable: [arquitectura.drawio](arquitectura.drawio) · imagen: [png/arquitectura.png](png/arquitectura.png)

Flujos (registrar un gasto, preguntar a Yunta, respaldo y restauración): [flujos.drawio](flujos.drawio) · imagen: [png/flujos.png](png/flujos.png)
