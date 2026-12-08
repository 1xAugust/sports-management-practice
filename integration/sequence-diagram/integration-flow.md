# Sequence diagram

```mermaid
sequenceDiagram
 participant U as USER / Postman
 participant T as Tournament (Consumer)
 participant A as Athlete (Provider)
 participant AD as athlete_db
 participant TD as tournament_db
 U->>T: POST registrations + JWT + Idempotency-Key
 T->>TD: Check key and tournament/window
 alt Same key and same payload
 TD-->>T: Existing registration
 T-->>U: 200 same ID
 else New request
 T->>A: GET athletes/id/eligibility + JWT
 A->>AD: Read athlete, check owner
 AD-->>A: Athlete
 A-->>T: eligibility DTO or error
 alt Eligible and valid DTO
 T->>TD: INSERT registration PENDING
 TD-->>T: Commit local transaction
 T-->>U: 201 Created
 else Error or not eligible
 T-->>U: 403/404/409/502/503/504; no insert
 end
 end
```
