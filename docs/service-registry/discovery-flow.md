# Sequence
```mermaid
sequenceDiagram
participant M as Match
participant E as Eureka
participant T1 as Tournament 8081
participant T2 as Tournament 8091
participant D as Shared tournament_db
T1->>E: Register and heartbeat
T2->>E: Register and heartbeat
M->>E: Fetch registry
E-->>M: Both instances
M->>T1: GET internal tournament (service credential)
T1->>D: SELECT
T1-->>M: DTO + X-Instance-Id
M->>T2: Next request via LoadBalancer
T2->>D: SELECT same DB
T2-->>M: DTO + X-Instance-Id
```
