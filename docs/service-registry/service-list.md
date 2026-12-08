# Service IDs

| ID | Ports | Instance count |
|---|---|---:|
| AUTH-SERVICE | 8083 | 1 |
| ATHLETE-SERVICE | 8086 | 1 |
| TOURNAMENT-SERVICE | 8081, 8091 | 2 |
| MATCH-SERVICE | 8082 | 1 |
| NOTIFICATION-SERVICE | 8084 | 1 |

Registry dashboard :8761. Direct /api/v1/instance-info on each Tournament. Consumer GET /api/v1/matches/discovery/tournament-instance?tournamentId=... with organizer JWT.
