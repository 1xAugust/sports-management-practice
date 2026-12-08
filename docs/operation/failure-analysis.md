# Failure analysis (design hypotheses, update after actual execution)
| Failure | Expected impact / recovery |
|---|---|
| One Tournament stopped | After Eureka converges, Match uses survivor; transient failures during convergence are possible |
| Both Tournament stopped | Match returns 503; no new match or audit |
| Athlete stopped | Registration cannot verify eligible owner; 503, no insert |
| DB restart | Temporary health/query failure; wait for pool recovery, verify IDs persist |
| Notification stopped | Broker queue can hold event; no guarantee of exactly-once delivery; after restart consume and persist by matchId |
| Broker stopped | Match finish may fail; inherited publication before DB commit not atomic |
| Registry unavailable | Cached discovery may temporarily work; single registry is not HA |
| Port collision | Stop earlier stack or configure port overrides; scripts use default ports |
| Health starting | Container running does not mean app ready; wait for health and registry, then API |
Do not infer actual failure from expected behavior. CI/local reports are evidence; record exceptions and recovery times.
