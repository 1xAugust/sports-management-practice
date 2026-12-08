# BÁO CÁO BÀI THỰC HÀNH 4 – QUẢN LÝ DỮ LIỆU VÀ KẾT NỐI DỊCH VỤ

Học phần Phát triển phần mềm hướng dịch vụ. Đề tài: Hệ thống quản lý thi đấu thể thao – Nhóm 12. Thực nghiệm ngày 08/12/2026 trên nhánh th4, mã nguồn bfd4e2b.

## 1. Mục tiêu và phạm vi

Chuyển mô hình Patient/Appointment trong tài liệu TH4 của giảng viên sang Athlete/Tournament/Match của đề tài nhóm. Kế thừa API, validation, phân trang và giao tiếp REST từ TH1–TH3; thay lưu trữ RAM bằng Spring Data JPA, Hibernate và PostgreSQL. Không triển khai JWT/OAuth2 hay Gateway trong TH4. Tài liệu thiết kế bắt buộc: [data-and-service-design.md](data-and-service-design.md).

## 2. Thiết kế dữ liệu và kết nối

| Service | HTTP | Database | Cổng PostgreSQL local | Entity |
|---|---:|---|---:|---|
| Athlete | 8086 | athlete_db | 5433 | Athlete |
| Tournament | 8081 | tournament_db | 5434 | Tournament |
| Match | 8082 | match_db | 5435 | Match, MatchAudit |

Mỗi database và tài khoản độc lập, PostgreSQL 16.15 ghi nhận trong log. id là BIGINT tự sinh và PK. matches.tournament_id là tham chiếu logic tới giải đấu, không có FK chéo database; match_audits.match_id là FK nội bộ tới matches.id. Schema thực tế đã được kiểm tra bằng psql `\\d` và SELECT.

```mermaid
flowchart LR
  C[Client] --> A[Athlete Service]
  C --> T[Tournament Service]
  C --> M[Match Service]
  A --> AD[(athlete_db)]
  T --> TD[(tournament_db)]
  M --> MD[(match_db)]
  M -->|REST GET| T
```

`compose.th4.yml` khởi tạo ba PostgreSQL container có volume riêng và healthcheck. Cấu hình JPA sử dụng ddl-auto=update, show-sql=true, open-in-view=false; thông tin kết nối có thể đổi bằng biến môi trường. Hướng dẫn chạy: [TH4-RUN.md](TH4-RUN.md).

## 3. Persistence Layer

Controller → Service → JpaRepository → Hibernate → PostgreSQL. AthleteRepository có findByFullNameContainingIgnoreCase, findByGenderIgnoreCase, JpaSpecificationExecutor; PageRequest thực hiện phân trang, Sort sắp xếp, Specification kết hợp điều kiện. API vẫn trả PageResponse với content, page, size, totalElements, totalPages. Tournament và Match sử dụng repository cho CRUD.

| API | Method |
|---|---|
| /api/v1/athletes | GET, POST |
| /api/v1/athletes/{id} | GET, PUT, PATCH, DELETE |
| /api/tournaments | GET, POST |
| /api/tournaments/{id} | GET, PUT, DELETE |
| /api/matches | GET, POST |
| /api/matches/{id} | GET, PUT, DELETE |

## 4. Transaction và tích hợp dịch vụ

MatchService kiểm tra tournamentId, matchTime, delayMs; TournamentClient gọi GET /api/tournaments/{id}. Nếu giải tồn tại, kiểm tra thời gian trận nằm trong khoảng startDate–endDate. createMatch trong transaction lưu Match bằng saveAndFlush, sau đó lưu MatchAudit CREATED bằng saveAndFlush. Runtime exception tại bước audit làm rollback INSERT trận đã flush. @Transactional chỉ bảo đảm transaction cục bộ của Match DB, không biến REST hay RabbitMQ thành distributed transaction.

```mermaid
sequenceDiagram
  participant C as Client
  participant M as Match Service
  participant T as Tournament Service
  participant TD as Tournament DB
  participant MD as Match DB
  C->>M: POST /api/matches
  M->>T: GET /api/tournaments/id
  T->>TD: SELECT
  TD-->>T: tournament
  T-->>M: 200 JSON
  M->>M: Validate dates
  M->>MD: INSERT matches
  M->>MD: INSERT match_audits
  M-->>C: 201 Created
```

Lỗi đầu vào hoặc lịch ngoài khoảng giải: 400; giải không tồn tại: 404; provider không khả dụng: 503; timeout: 504; upstream response không hợp lệ: 502 (thiết kế, chưa có minh chứng HTTP riêng).

## 5. Kết quả thực nghiệm

Ba container healthy, ba API danh sách HTTP 200; Swagger Athlete hoạt động. Sau nhóm A, mỗi bảng athletes, tournaments, matches, match_audits có 1 row. Athlete id=1, Tournament id=1, Match id=1, Audit id=1/match_id=1/CREATED.

| Nhóm | Request | Assertion chạy và PASS | Lỗi gửi request | Kết quả |
|---|---:|---:|---:|---|
| A Normal | 11 | 17/17 | 0 | PASS; 10.733 s, avg 498 ms |
| B Provider stopped | 1 | 1/1 | 0 | 503; 29 ms |
| C Provider recovery | 2 | 3/3 | 0 | 200, 201; 1.426 s |
| D Restart persistence | 2 | 1/1 | 1 | Athlete 200; Match No response trong Runner; curl sau đó 200 |
| E Cleanup | 5 | 5/5 | 0 | 204, 204, 404, 204, 204 |
| Tổng | 21 | 27/27 đã thực thi (28 dự kiến) | 1 | 20 request có phản hồi; ca còn lại được kiểm tra lại bằng curl |

Không ghi 28/28 Postman PASS: nhóm D request Match không gửi được lúc 21:38:04; 21:38:17 curl GET /api/matches/1 nhận HTTP 200, id=1 và dữ liệu cũ; Athlete và Tournament cũng HTTP 200. Có thể liên quan thời điểm khởi động lại, chưa xác định nguyên nhân bằng log. Không cần chạy lại sau cleanup để tránh thay đổi bộ dữ liệu minh chứng.

MatchPersistenceIntegrationTest: 3 tests, 0 failures, 0 errors, 0 skipped, BUILD SUCCESS; 7.575 s cho test class, Maven 12.410 s. Ba trường hợp: lưu Match+Audit và xóa; từ chối lịch không hợp lệ/provider không khả dụng hoặc thiếu giải mà không ghi; rollback khi audit fail sau flush. Test mock/spy tạo lỗi có kiểm soát; HTTP thực tế được chứng minh riêng qua Postman.

| Thời điểm | matches | match_audits |
|---|---:|---:|
| Trước tắt Tournament | 1 | 1 |
| Sau HTTP 503 | 1 | 1 |
| Sau khôi phục HTTP 201 | 2 | 2 |
| Sau Cleanup | 0 | 0 |

PATCH Athlete đổi số điện thoại 0901234567 → 0987654321; PUT Tournament đổi tên TH4 Student Cup → TH4 Student Cup Updated; PUT Match đổi địa điểm Ha Noi → My Dinh Stadium. Cả ba được SELECT xác nhận. Cleanup xóa hai trận, xác minh GET trận đã xóa 404, xóa giải và vận động viên; cả bốn bảng còn 0 row.

GitHub Actions run #1: [48075858214](https://github.com/1xAugust/sports-management-practice/actions/runs/48075858214), 3/3 jobs success, 55 s, 3 artifacts; có 6 cảnh báo deprecation của actions/Node runtime, không phải test failure.

## 6. Đánh giá và giới hạn

Đáp ứng tám tiêu chí trong đề TH4 ở mức phạm vi thực hành: thiết kế DB/entity, kết nối DB, JPA, CRUD/query/pagination, transaction, REST, xử lý lỗi và áp dụng đề tài nhóm. Không tự chấm điểm thay giảng viên. Dataset chỉ có một giải, một vận động viên và tối đa hai trận; chưa đo tải/concurrency, chưa xử lý race giữa việc xác minh và xóa giải ở service khác, chưa triển khai outbox hay schema migration production. Kiểm thử restart có một lỗi gửi request được xác minh lại bằng curl. Cần bổ sung bảo mật và xác thực theo tài liệu TH5 trước khi công khai service.

## 7. Tài liệu tham khảo

- TH4.pdf của giảng viên: Quản lý dữ liệu và kết nối dịch vụ, mục 1–10.
- Repository đề tài Nhóm 12: https://github.com/vunghia54/sports-management-system
- Mã nguồn và kết quả CI trên nhánh th4.
- 35 ảnh thực nghiệm do sinh viên cung cấp ngày 08/12/2026; [Word](Bao_cao_TH4.docx), [PDF](Bao_cao_TH4.pdf) và [35 ảnh minh chứng](Minh_chung_TH4/README.md) được lưu trong repository.
