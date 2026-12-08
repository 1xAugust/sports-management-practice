# Deployment architecture
```mermaid
flowchart TB
C[Client localhost] --> A[Auth 8083]
C --> M[Match 8082]
C --> T1[Tournament 8081]
C --> T2[Tournament 8091]
C --> AT[Athlete 8086]
C --> N[Notification 8084]
subgraph NET[Docker sports-net]
E[Eureka 8761] -. registry .- A & M & T1 & T2 & AT & N
M -->|Service ID / LoadBalancer| T1 & T2
T1 & T2 -->|Service ID / JWT| AT
A --> AD[(auth_db)]
M --> MD[(match_db)]
AT --> ATD[(athlete_db)]
T1 & T2 --> TD[(tournament_db)]
M --> R[RabbitMQ]
R --> N
N --> ND[(notification_db)]
end
```
All DBs and RabbitMQ have named volumes.
