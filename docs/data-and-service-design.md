# TH4 – Quản lý dữ liệu và kết nối dịch vụ

Đề tài: Hệ thống quản lý thi đấu thể thao – Nhóm 12. Kế thừa TH1–TH3, không triển khai JWT/Gateway/Eureka trong TH4.

## 1. Service và quyền sở hữu dữ liệu

| Service | Cổng HTTP | PostgreSQL (cổng local) | Entity |
|---|---:|---|---|
| Athlete | 8086 | athlete_db (5433) | Athlete |
| Tournament | 8081 | tournament_db (5434) | Tournament |
| Match | 8082 | match_db (5435) | Match, MatchAudit |

Mỗi database có tài khoản riêng. Match không kết nối trực tiếp Tournament DB. tournament_id là tham chiếu logic, không phải FK vật lý giữa database. match_audits.match_id là FK cục bộ hợp lệ trong Match DB.

## 2. Entity và quy tắc

| Bảng | Thuộc tính chính và kiểu Java/SQL | Ràng buộc |
|---|---|---|
| athletes | id Long/BIGINT, fullName String/VARCHAR, dateOfBirth LocalDate/DATE, gender String/VARCHAR, phone String/VARCHAR, email, identityCardNumber, nationality, avatarUrl, healthStatus String/VARCHAR | PK tự sinh; họ tên 3–100 ký tự, ngày sinh không ở tương lai, gender hợp lệ, phone 10 số, email đúng định dạng nếu có |
| tournaments | id Long/BIGINT, name, description, location, status String/VARCHAR; startDate, endDate, registrationStartDate, registrationEndDate LocalDate/DATE | PK tự sinh; tên, địa điểm, status và ngày bắt buộc; khoảng ngày hợp lệ |
| matches | id Long/BIGINT, tournamentId, competitionId, participant1Id, participant2Id Long/BIGINT; matchTime LocalDateTime/TIMESTAMP; round, groupName, location, referee, participant1, participant2, status String/VARCHAR; scoreParticipant1, scoreParticipant2, penaltyScore1, penaltyScore2 Integer/INTEGER | PK tự sinh; tournamentId và matchTime bắt buộc, lịch nằm trong khoảng giải |
| match_audits | id Long/BIGINT, match_id BIGINT, event_type VARCHAR, created_at TIMESTAMP | PK tự sinh; FK nội bộ tới matches; các trường bắt buộc |

Các quy tắc API do Bean Validation và Service Layer thực thi. Hibernate sinh schema theo entity trong môi trường thực hành. Không dùng ddl-auto=update như chiến lược migration production.

## 3. Database diagram

```mermaid
flowchart LR
  A[Athlete Service :8086] --> AD[(athlete_db: athletes)]
  T[Tournament Service :8081] --> TD[(tournament_db: tournaments)]
  M[Match Service :8082] --> MD[(match_db: matches, match_audits)]
  M -->|REST GET /api/tournaments/id| T
```

```mermaid
erDiagram
  MATCHES ||--o{ MATCH_AUDITS : has
  ATHLETES {
    bigint id PK
    varchar full_name
    date date_of_birth
    varchar gender
    varchar phone
  }
  TOURNAMENTS {
    bigint id PK
    varchar name
    date start_date
    date end_date
  }
  MATCHES {
    bigint id PK
    bigint tournament_id "logical reference only"
    timestamp match_time
    varchar status
  }
  MATCH_AUDITS {
    bigint id PK
    bigint match_id FK
    varchar event_type
    timestamp created_at
  }
```

## 4. API và kết nối

- Athlete: GET/POST /api/v1/athletes; GET/PUT/PATCH/DELETE /api/v1/athletes/{id}; search, filter, sort, pagination và statistics từ PostgreSQL.
- Tournament: GET/POST /api/tournaments; GET/PUT/DELETE /api/tournaments/{id}.
- Match: GET/POST /api/matches; GET/PUT/DELETE /api/matches/{id}. Endpoint finish của TH2 được giữ lại.
- Match gọi GET /api/tournaments/{id} qua RestClient; nhận JSON giải đấu, gồm id, startDate, endDate.
- Lỗi 400 dữ liệu sai, 404 giải đấu không tồn tại, 503 provider không hoạt động, 504 timeout, 502 phản hồi không hợp lệ. Không lưu trận nếu xác minh thất bại.

## 5. Sequence diagram – tạo trận đấu

```mermaid
sequenceDiagram
  participant C as Client/Postman
  participant M as Match Service
  participant T as Tournament Service
  participant TD as Tournament DB
  participant MD as Match DB
  C->>M: POST /api/matches
  M->>T: GET /api/tournaments/{id}
  T->>TD: SELECT tournament
  TD-->>T: row
  T-->>M: 200 JSON
  M->>M: validate match date
  M->>MD: INSERT match
  M->>MD: INSERT match_audit
  Note over M,MD: Commit both or rollback both
  M-->>C: 201 Created
```

## 6. Transaction và nhất quán

createMatch sử dụng @Transactional, lưu trận và bản ghi audit CREATED trong cùng transaction. Nếu ghi audit thất bại sau khi INSERT match đã flush, rollback cả hai. REST call không thuộc transaction database phân tán; kiểm tra giải không ngăn được giải bị xóa đồng thời ở service khác. Không khẳng định RabbitMQ và DB có tính nguyên tử; outbox là hướng mở rộng ngoài phạm vi TH4.

## 7. Kiểm thử và minh chứng

Tất cả kết quả chạy thực tế phải thu thập riêng: build, PostgreSQL, CRUD, SQL SELECT, restart persistence, 201/400/404/503/504, rollback và service recovery. Các mã HTTP trên là kỳ vọng thiết kế, không phải kết quả đã đo.
