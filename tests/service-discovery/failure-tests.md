# Discovery tests – expected, not actual
| Case | Expected |
|---|---|
| TC01 Registry | All services registered, Tournament 2 UP |
| TC02 Setup | Real POST tournament and POST match return 201 |
| TC03 20 Consumer requests | Both instances selected |
| TC04 Stop 8091 | After convergence 8081 only |
| TC05 Stop both | 503, no hang |
| TC06 Restart 8081,8091 | Both available again |
