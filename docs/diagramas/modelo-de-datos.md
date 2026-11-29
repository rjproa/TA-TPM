# Modelo de datos

## Room (esquema 6)

Base de datos `yunta.db`, versión 6, con migraciones automáticas del 1 al 6. Los montos se guardan en céntimos (`Long`). Las fechas (`LocalDate`) se guardan como número entero de días desde 1970 (`toEpochDay`) mediante convertidores. Las columnas `tipo`, `grupo`, `medio_pago`, `origen` y `autor` guardan el nombre de un enum.

```mermaid
erDiagram
    categorias {
        INTEGER id PK
        TEXT nombre
        TEXT tipo
        TEXT grupo
        INTEGER visible
    }
    movimientos {
        INTEGER id PK
        TEXT tipo
        INTEGER monto_centimos
        INTEGER categoria_id FK
        INTEGER fecha
        TEXT medio_pago
        TEXT nota
        TEXT origen
        REAL latitud
        REAL longitud
    }
    gastos_recurrentes {
        INTEGER id PK
        INTEGER monto_centimos
        INTEGER categoria_id FK
        TEXT medio_pago
        INTEGER dia_del_mes
        TEXT nota
        INTEGER activo
        TEXT ultimo_mes_aplicado
    }
    ajustes {
        INTEGER id PK
        INTEGER ingreso_mensual_centimos
        INTEGER dia_inicio_periodo
        INTEGER pct_necesidades
        INTEGER pct_gustos
        INTEGER pct_ahorro
        INTEGER hora_recordatorio
        INTEGER recordatorio_activo
        INTEGER voz_activada
    }
    dias_sin_gasto {
        INTEGER fecha PK
    }
    mensajes_chat {
        INTEGER id PK
        TEXT autor
        TEXT texto
        INTEGER fecha_hora
        INTEGER sin_ia
    }
    categorias ||--o{ movimientos : "categoria_id RESTRICT"
    categorias ||--o{ gastos_recurrentes : "categoria_id RESTRICT"
```

Notas:

- `categorias` tiene un índice único sobre `nombre` (sin distinguir mayúsculas) y `tipo`. Una categoría se oculta con `visible = 0` en lugar de borrarse, y la clave foránea es `RESTRICT`, así que ningún movimiento queda sin categoría.
- `movimientos` tiene índices en `categoria_id` y `fecha`. `latitud` y `longitud` son opcionales y van juntas o ninguna.
- `ajustes` tiene una sola fila (`id = 1`).
- `tipo` toma los valores `INGRESO` o `GASTO`; `grupo`, `NECESIDAD`, `GUSTO` o `AHORRO` (nulo en ingresos); `medio_pago`, `EFECTIVO`, `YAPE_PLIN` o `TARJETA`; `origen`, `MANUAL`, `VOZ`, `CHAT` o `RECURRENTE`.
- `ultimo_mes_aplicado` usa el formato `AAAA-MM`.
- `mensajes_chat` no se respalda en la nube.

## Cloud Firestore

El id de cada documento es el id local; en `diasSinGasto` es la fecha. Las reglas están en [firestore.rules](../../firestore.rules).

```mermaid
flowchart LR
    U["usuarios / uid<br/>ultimoRespaldo, version, conteos"]
    U --> M["movimientos / id"]
    U --> C["categorias / id"]
    U --> GR["gastosRecurrentes / id"]
    U --> DS["diasSinGasto / fecha"]
    U --> CFG["config / ajustes<br/>presupuesto, porcentajes,<br/>recordatorio, voz"]
    U --> A["amigos / amigoUid<br/>agregadoEn"]
    P["perfiles / uid<br/>nombre, codigo, racha,<br/>mejorRacha, actualizadoEn"]
```

| Ruta | Quién la lee y escribe | Contenido |
|---|---|---|
| `usuarios/{uid}` | Solo el dueño | `ultimoRespaldo` (hora del servidor), `version` y el conteo de cada colección. |
| `usuarios/{uid}/movimientos`, `categorias`, `gastosRecurrentes`, `diasSinGasto` | Solo el dueño | Una copia de las filas de Room con los mismos campos. |
| `usuarios/{uid}/config/ajustes` | Solo el dueño | Presupuesto, porcentajes, recordatorio y voz. |
| `usuarios/{uid}/amigos/{amigoUid}` | Solo el dueño | `agregadoEn` (hora del servidor). La amistad es de un solo sentido. |
| `perfiles/{uid}` | Lectura: cualquier cuenta con sesión. Escritura: solo el dueño | `nombre` (1 a 30 caracteres), `codigo` (6 caracteres), `racha`, `mejorRacha` (enteros mayores o iguales a 0) y `actualizadoEn`. No contiene montos ni movimientos. |

Versión editable: [modelo-de-datos.drawio](modelo-de-datos.drawio) · imagen: [png/modelo-de-datos.png](png/modelo-de-datos.png)
