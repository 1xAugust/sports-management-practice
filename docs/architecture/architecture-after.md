# After TH7
```mermaid
flowchart LR
E[Eureka 8761] --- M[Match]
E --- T1[Tournament 8081]
E --- T2[Tournament 8091]
E --- A[Athlete]
M -->|Service ID / LB| T1
M -->|Service ID / LB| T2
T1 --> DB[(tournament_db)]
T2 --> DB
T1 -->|Service ID| A
T2 -->|Service ID| A
```
