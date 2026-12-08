# TH8 – Deployment design

Reference: TH8.pdf pp. 18–28 and group repository commit 6b6680de8f2e76286382b563066aa8e593a3d07e, docs/thuc-hanh/deployment/deployment-design.md. Continue the individual practice, not the full group product. Group uses PostgreSQL 17 shared server with separate DBs; this practice retains isolated PostgreSQL 16 containers from TH4, one DB per service. Tournament two instances share one DB. Group uses JWT HS256; keep inherited RS256. Group includes Gateway, Team, Result, Ranking not in this repository. Gateway is optional in TH7/8; not invented here.

| Service | Responsibility | DB | Consumer | Provider | Instances |
|---|---|---|---|---|---:|
| Registry | Eureka registry | none | all services | none | 1 |
| Auth | login/JWT | auth_db | client | none | 1 |
| Athlete | eligibility | athlete_db | Tournament | none | 1 |
| Tournament | registration and schedule | tournament_db | Match | Athlete | 2 |
| Match | schedule, finish event | match_db | client | Tournament, RabbitMQ | 1 |
| Notification | event persistence | notification_db | client | RabbitMQ | 1 |
| RabbitMQ | message broker | rabbit_data | Match/Notification | none | 1 |

6 independently built Java images, 7 Java containers, 5 DB containers, 1 broker: 13 containers. Compose bridge sports-net, DB and broker not published on host, HTTP ports bind loopback. Docker DNS for DB/broker/Eureka; logical Service ID via LoadBalancer for synchronous business requests. Named volumes preserve data. Nonroot multi-stage build. Key mounts read-only; private key only Auth; env generated locally and ignored. Health endpoints return status without details, no env/beans/configprops. Notification event persisted by matchId, not a distributed atomic transaction: inherited Match publish-before-commit is a known limitation; no outbox/guaranteed exactly once. Demo notification endpoint remains public on localhost, do not use real personal data. Lab fast eviction; no Gateway/production TLS/HA/monitoring platform. See deployment architecture and operation guide.
