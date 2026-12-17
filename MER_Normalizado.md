# Modelo Entidad-Relación (MER) — BikeLab

El esquema de servicios de taxi separa los datos de la flota de los recorridos y mantiene sus relaciones mediante claves foráneas.

```mermaid
erDiagram
    TAXI ||--o{ VIAJE : "realiza"

    TAXI {
        int id_taxi PK
        varchar patente UK
        varchar modelo
        int capacidad_pasajeros
        varchar nombre_conductor
    }

    VIAJE {
        int id_viaje PK
        int id_taxi FK
        varchar origen
        varchar destino
        date fecha_servicio
        decimal distancia_km
        decimal tarifa_por_km
        int cantidad_pasajeros
    }
```

## Normalización

1. **1FN:** Cada columna contiene un valor atómico y cada tabla tiene una clave primaria.
2. **2FN:** Los atributos no clave dependen de la clave primaria completa.
3. **3FN:** Los datos del taxi y su conductor se almacenan una sola vez en `taxi`; cada `viaje` conserva únicamente su taxi asociado y los datos propios del servicio. La relación usa `VIAJE.id_taxi` como clave foránea y restringe eliminar taxis que tengan servicios registrados.
