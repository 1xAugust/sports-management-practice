# Test cases – pending live verification
| ID | Test | Expected |
|---|---|---|
| DEP01 | Compose up and Eureka | All five IDs, Tournament two UP |
| DEP02 | Health | Seven Java processes UP |
| BUS01 | End-to-end | Registration + idempotent replay; match finished + notification persisted |
| TC03 | Twenty Consumer requests | Both Tournament instances used |
| DEP03a | Stop 8091 | Survivor after convergence |
| DEP03b | Stop all Tournament | 503; no additional matches |
| DEP04 | Restart providers | Both discovered |
| DEP05 | Restart DB and Notification | Data retained |
| DEP06 | Compose down/up | Same athlete, registration, match, notification IDs persist |
Run scripts/th8-smoke.py; JSON and CSV are generated from actual HTTP responses and counts. No expected results represented as PASS until executed.
