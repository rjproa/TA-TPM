# Mapa de navegación

La app tiene dos grafos de navegación. Sin sesión solo se ve `FlujoCuenta`; con sesión, `YuntaRaiz` elige entre la bienvenida y la app según haya o no un presupuesto configurado.

## Elección de la pantalla inicial

```mermaid
flowchart TD
    Inicio(("Abrir la app")) --> Estado{"Estado de la sesión"}
    Estado -->|Cargando| Vacia["Pantalla vacía"]
    Estado -->|Sin sesión| FlujoCuenta["FlujoCuenta"]
    Estado -->|Con sesión| Arranque{"Presupuesto configurado"}
    Arranque -->|No| Bienvenida["BienvenidaScreen"]
    Arranque -->|Sí| App["YuntaApp: pestañas y rutas"]
    Bienvenida -->|Empezar y guardar| App
    FlujoCuenta -->|Iniciar sesión o crear cuenta| Arranque
    App -->|Cerrar sesión en Ajustes| FlujoCuenta
```

## Flujo sin sesión

```mermaid
flowchart LR
    LOGIN["cuenta/login"] -->|Regístrate| REGISTRO["cuenta/registro"]
    LOGIN -->|Olvidé mi contraseña| RECUPERAR["cuenta/recuperar"]
    REGISTRO -->|Iniciar sesión, atrás| LOGIN
    RECUPERAR -->|Volver, atrás| LOGIN
```

## App con sesión

```mermaid
flowchart TD
    subgraph Pestañas["Barra inferior"]
        INICIO["inicio"]
        HISTORIAL["historial"]
        DASHBOARD["dashboard"]
        ASESOR["asesor"]
        AJUSTES["ajustes"]
    end

    NUEVO["movimientos/nuevo"]
    EDITAR["movimientos/editar/id"]
    MAPA["dashboard/mapa/desde/hasta"]
    PRESUPUESTO["ajustes/presupuesto"]
    CATEGORIAS["ajustes/categorias"]
    RECURRENTES["ajustes/recurrentes"]
    RANKING["amigos/ranking"]

    INICIO -->|Registrar| NUEVO
    INICIO -->|Tocar un movimiento| EDITAR
    INICIO -->|Ver ranking| RANKING
    HISTORIAL -->|Tocar un movimiento| EDITAR
    DASHBOARD -->|Ver mapa de gastos| MAPA
    AJUSTES --> PRESUPUESTO
    AJUSTES --> CATEGORIAS
    AJUSTES --> RECURRENTES
    AJUSTES -->|Amigos y ranking| RANKING
```

Las rutas secundarias no muestran la barra inferior. Al guardar o al pulsar atrás se regresa a la pantalla desde la que se abrió la ruta, según la pila de navegación.

## Rutas

| Ruta | Pantalla | Se llega desde |
|---|---|---|
| `inicio` | InicioScreen | Barra inferior (destino inicial) |
| `historial` | HistorialScreen | Barra inferior |
| `dashboard` | DashboardScreen | Barra inferior |
| `asesor` | AsesorScreen | Barra inferior |
| `ajustes` | AjustesScreen | Barra inferior |
| `movimientos/nuevo` | FormularioMovimientoScreen | Inicio, botón Registrar |
| `movimientos/editar/{id}` | FormularioMovimientoScreen | Inicio e Historial, al tocar un movimiento |
| `dashboard/mapa/{desde}/{hasta}` | MapaGastosScreen | Dashboard. Los extremos son días de la época (`LocalDate.toEpochDay`) |
| `ajustes/presupuesto` | PresupuestoScreen | Ajustes |
| `ajustes/categorias` | CategoriasScreen | Ajustes |
| `ajustes/recurrentes` | RecurrentesScreen | Ajustes |
| `amigos/ranking` | RankingScreen | Inicio (tarjeta de racha) y Ajustes |
| `cuenta/login` | LoginScreen | Destino inicial sin sesión |
| `cuenta/registro` | RegistroScreen | Login |
| `cuenta/recuperar` | RecuperarScreen | Login |

Versión editable: [navegacion.drawio](navegacion.drawio) · imagen: [png/navegacion.png](png/navegacion.png)
