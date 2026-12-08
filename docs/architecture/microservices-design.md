# TH7 Microservices – Sports Management System

Reference group: https://github.com/vunghia54/sports-management-system/tree/6b6680de8f2e76286382b563066aa8e593a3d07e (registry-design, service-list, deployment-design). This individual practice extends TH6, not a copy of all 10 group modules. Group uses Tournament 8081/8091 and Match Consumer; retain those ports and the TH6 eligibility flow. Existing RS256 differs from group HS256 and remains unchanged.

| Service ID | Responsibility | DB | Consumer | Provider |
|---|---|---|---|---|
| AUTH-SERVICE | JWT / login | auth_db | Client | none |
| ATHLETE-SERVICE | profiles / eligibility | athlete_db | Tournament | none |
| TOURNAMENT-SERVICE | tournaments / registrations | tournament_db | Match | Athlete |
| MATCH-SERVICE | matches / audit | match_db | Client | Tournament |
| NOTIFICATION-SERVICE | match event demo | in memory in TH7 | Client | RabbitMQ |
| SERVICE-REGISTRY | discovery | none | all services | none |

Before: fixed localhost URLs (TH6). After: RestClient @LoadBalanced + logical URI http://tournament-service and http://athlete-service. Two Tournament instances share the same DB. No API Gateway in this practice (optional); group has Team, Result, Ranking and Gateway outside individual scope.
