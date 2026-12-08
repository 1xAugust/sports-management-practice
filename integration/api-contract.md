# Hợp đồng API TH6

| API | Provider | Auth | Kết quả |
|---|---|---|---|
| POST /api/v1/auth/login | Auth :8083 | username/password | 200 JWT |
| POST /api/v1/athletes | Athlete :8086 | USER | 201 PENDING_REVIEW |
| PATCH /api/v1/athletes/{id} | Athlete | ORGANIZER/ADMIN | 200 QUALIFIED |
| GET /api/v1/athletes/{id}/eligibility | Athlete | JWT USER, đúng owner | 200 DTO, 401/403/404 |
| POST /api/tournaments | Tournament :8081 | ORGANIZER/ADMIN | 201 |
| POST /api/v1/registrations | Tournament | USER + Idempotency-Key | 201/200, 400/401/403/404/409/502/503/504 |
| GET /api/v1/registrations/{id} | Tournament | owner/staff | 200 |
| POST /api/v1/registrations/{id}/confirm | Tournament | ORGANIZER/ADMIN | 200 CONFIRMED |
| DELETE /api/v1/registrations/{id} | Tournament | owner, PENDING | 204 CANCELLED |

Request: {"athleteId":1,"tournamentId":1}, header Authorization: Bearer <JWT>, Idempotency-Key: demo-001. Không dùng owner từ request. Provider DTO: {"athleteId":1,"ownerUsername":"user01","eligible":true}. Consumer phải kiểm tra đủ field, ID, owner, eligible. Response: {"id":1,"athleteId":1,"tournamentId":1,"ownerUsername":"user01","status":"PENDING","createdAt":"..."}.

400 input/key thiếu hoặc fault flag không hợp lệ; 401 thiếu/token bị từ chối; 403 sai owner/role; 404 không có vận động viên/giải; 409 chưa đủ điều kiện, giải đóng/ngoài cửa sổ đăng ký, trùng hoặc key conflict; 502 DTO lỗi; 503 Provider không khả dụng; 504 timeout. Timeout mặc định 3000ms; URL mặc định http://localhost:8086. Tham số delayMs, malformed chỉ bật khi chạy lab trên Athlete và Tournament.
