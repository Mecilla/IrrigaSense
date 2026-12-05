# Domain entity structure

Each arrow represents a one-to-many relationship. The database uses numeric
primary keys and foreign keys. The corresponding Java entities use JPA
ManyToOne associations.

```mermaid
classDiagram
    AppUser "1" --> "0..*" Farm : owns
    Farm "1" --> "0..*" Field : contains
    Field "1" --> "0..*" Sensor : has
    Sensor "1" --> "0..*" Reading : records
    Field "1" --> "0..*" IrrigationEvent : tracks
    class AppUser {
        Long id
        String email
        String passwordHash
        String role
    }
    class Farm {
        Long id
        String name
        String location
    }
    class Field {
        Long id
        String name
        String cropType
        double areaM2
        double thresholdPct
    }
    class Sensor {
        Long id
        String code
        boolean active
    }
    class Reading {
        Long id
        double moisturePct
        Instant recordedAt
    }
    class IrrigationEvent {
        Long id
        Instant startedAt
        int durationMin
        String status
    }
```
