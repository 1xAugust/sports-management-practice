# Thiết kế API và bảo mật liên dịch vụ

```mermaid
flowchart LR
 C[Client/Postman] -->|Login| A[Auth :8083]
 A --> DB[(auth_db users BCrypt)]
 A -->|RS256 JWT| C
 C -->|Bearer JWT| AT[Athlete :8086]
 C -->|Bearer JWT / public GET| T[Tournament :8081]
 C -->|Bearer JWT / public GET| M[Match :8082]
 AT --> AD[(athlete_db)]
 T --> TD[(tournament_db)]
 M --> MD[(match_db)]
 M -->|X-Service-Key internal GET| T
```

POST /api/v1/auth/login trả accessToken, tokenType Bearer, expiresIn 900. Sai mật khẩu, unknown và inactive cùng 401 Invalid credentials. Resource service xác minh RS256 signature, iss, aud, exp, nbf, role; session stateless. Không token/sai token → 401; thiếu quyền → 403. Subject từ username duy nhất; owner lấy từ JWT thay vì client.

```mermaid
sequenceDiagram
 participant C as Client
 participant M as Match Service
 participant T as Tournament Service
 participant TD as Tournament DB
 participant MD as Match DB
 C->>M: POST /api/matches + Bearer JWT
 M->>M: validate signature claims role
 M->>T: GET /internal/tournaments/id + X-Service-Key
 T->>T: verify service credential
 T->>TD: SELECT tournament
 TD-->>T: row
 T-->>M: 200 JSON
 M->>MD: INSERT Match + Audit transaction
 M-->>C: 201
```

Match không chuyển nguyên token user. API nội bộ từ chối JWT user thay cho credential máy; random 32 bytes, so sánh constant-time, không commit. Đây là shared credential tối thiểu cho lab, không phải OAuth2 Client Credentials. Public GET không còn tham số delay; internal GET có delay phục vụ thử nghiệm. Production: TLS/mTLS hoặc client credentials, audience riêng, scope, rotation, rate limit, audit, network policy. Lab dùng audience chung sports-api.

Registration thuộc tournament_db, FK cục bộ tới tournaments, owner immutable, @Version tránh lost update; PENDING -> CONFIRMED/CANCELLED. Chỉ chủ hủy PENDING. Demo dựa status OPEN, chưa kiểm tra cửa sổ đăng ký thời gian hay chống trùng. Hồ sơ TH4 cũ không có owner, chỉ staff đọc được. Expired fixture ký offline bằng key lab, không có endpoint cấp token tùy ý.
