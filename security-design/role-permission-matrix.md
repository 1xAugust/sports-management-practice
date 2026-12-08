# Ma trận quyền TH5

| API | Guest | USER | ORGANIZER | REFEREE | ADMIN | Điều kiện |
|---|---|---|---|---|---|---|
| POST /api/v1/auth/login | Có | Có | Có | Có | Có | Active, đúng mật khẩu |
| GET /api/tournaments, /{id} | Có | Có | Có | Có | Có | Công khai |
| GET /api/matches, /{id} | Có | Có | Có | Có | Có | Công khai |
| GET /api/v1/athletes, /statistics | Không | Không | Có | Không | Có | Hồ sơ nhạy cảm |
| POST /api/v1/athletes | Không | Có | Có | Không | Có | Owner từ sub; USER health PENDING_REVIEW |
| GET /api/v1/athletes/{id} | Không | Chỉ mình | Có | Không | Có | Ownership |
| PUT/PATCH /api/v1/athletes/{id} | Không | Không | Có | Không | Có | Không đổi owner |
| DELETE /api/v1/athletes/{id} | Không | Không | Không | Không | Có | Quản trị |
| POST /api/tournaments; PUT /{id} | Không | Không | Có | Không | Có | Validation |
| DELETE /api/tournaments/{id} | Không | Không | Không | Không | Có | Không có đăng ký |
| POST /api/matches; PUT /{id} | Không | Không | Có | Không | Có | Xác minh giải |
| DELETE /api/matches/{id} | Không | Không | Không | Không | Có | Xóa audit cục bộ |
| POST /api/matches/{id}/finish | Không | Không | Không | Được phân công | Có | Messaging/RabbitMQ |
| POST /api/v1/registrations | Không | Có | Không | Không | Không | Giải OPEN, owner từ sub |
| GET /api/v1/registrations/{id} | Không | Chỉ mình | Có | Không | Có | Ownership |
| DELETE /api/v1/registrations/{id} | Không | Chỉ mình | Không | Không | Không | PENDING → CANCELLED |
| POST /api/v1/registrations/{id}/confirm | Không | Không | Có | Không | Có | PENDING → CONFIRMED |
| GET /internal/tournaments/{id} | Không | Không | Không | Không | Không | X-Service-Key riêng của Match |

401 thiếu/sai/hết hạn JWT hoặc thiếu service credential, 403 role/owner không hợp lệ, 404 không có tài nguyên, 400 input sai, 409 trạng thái không cho phép. Lab trả 403 khi sai owner; production có thể dùng 404 nhất quán nhằm hạn chế lộ ID.
