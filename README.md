# Sports Management Practice – TH1 đến TH6

Học phần **Phát triển phần mềm hướng dịch vụ** – Đề tài **Hệ thống quản lý thi đấu thể thao (Sports Management System)**.

Các nhánh TH1–TH3 lưu phiên bản đã kiểm thử; nhánh `th4` bổ sung PostgreSQL và tài liệu thực nghiệm. Các nhánh thực hành riêng được giữ nguyên để tra cứu từng bài:

| Nhánh | Bài thực hành | Nội dung |
|---|---|---|
| [th1](https://github.com/1xAugust/sports-management-practice/tree/th1) | TH1 | Athlete Service – REST API và CRUD cơ bản |
| [th2](https://github.com/1xAugust/sports-management-practice/tree/th2) | TH2 | Giao tiếp REST giữa các dịch vụ, Express Consumer, xử lý lỗi và RabbitMQ |
| [th3](https://github.com/1xAugust/sports-management-practice/tree/th3) | TH3 | RESTful API nâng cao cho Athlete Service: validation, error handling, search, filter, sort, pagination, PUT/PATCH và OpenAPI |

| [th4](https://github.com/1xAugust/sports-management-practice/tree/th4) | TH4 | PostgreSQL riêng từng service, JPA, CRUD, transaction, REST integration |

| [th5](https://github.com/1xAugust/sports-management-practice/tree/th5) | TH5 | Auth, BCrypt, JWT RS256, RBAC, ownership và service credential |

| [th6](https://github.com/1xAugust/sports-management-practice/tree/th6) | TH6 | Tích hợp đăng ký thi đấu, eligibility, idempotency |

Nguồn tham khảo nghiệp vụ và cấu trúc: [Sports Management System của Nhóm 12](https://github.com/vunghia54/sports-management-system). Các bài thực hành được điều chỉnh theo phạm vi của đề bài, trên cùng đề tài quản lý thi đấu thể thao.

---

## Hồ sơ nộp bài – TH1 đến TH4

Mỗi bài có báo cáo Word, PDF, kết quả kiểm thử và ảnh minh chứng thực nghiệm. Các phiên bản mã nguồn theo từng buổi được giữ trên nhánh riêng; nhánh th4 tiếp nối TH3 với PostgreSQL.

| Bài thực hành | Kết quả thực nghiệm | Báo cáo Word | Báo cáo PDF | Minh chứng |
|---|---|---|---|---|
| TH1 | 11/11 ca khớp mã HTTP | [Word](docs/Bao_cao_TH1.docx) | [PDF](docs/Bao_cao_TH1.pdf) | [12 ảnh và bảng kết quả](docs/Minh_chung_TH1/README.md) |
| TH2 | 25/25 assertions PASS (17 request) | [Word](docs/Bao_cao_TH2.docx) | [PDF](docs/Bao_cao_TH2.pdf) | [8 ảnh và bảng kết quả](docs/Minh_chung/README.md) |
| TH3 | 27/27 assertions PASS (13 request) | [Word](docs/Bao_cao_TH3.docx) | [PDF](docs/Bao_cao_TH3.pdf) | [6 ảnh và bảng kết quả](docs/Minh_chung_TH3/README.md) |

| TH4 | 27 assertions PASS, 1 request lỗi gửi; curl kiểm tra lại HTTP 200; 3/3 transaction tests và 3/3 CI jobs PASS | [Word](docs/Bao_cao_TH4.docx) | [PDF](docs/Bao_cao_TH4.pdf) | [35 ảnh minh chứng](docs/Minh_chung_TH4/README.md) |

Các báo cáo và ảnh TH1–TH4 được lưu trực tiếp trong repository. Để chạy đúng bộ kiểm thử của từng bài, checkout nhánh tương ứng; Trên th4, API kế thừa hợp đồng TH3 nhưng dùng database; các hướng dẫn RAM bên dưới chỉ áp dụng khi checkout nhánh th1/th2/th3.

## TH6 – Tích hợp và tiêu thụ dịch vụ

- [Hướng dẫn chạy](docs/TH6-RUN.md) · [Thiết kế](integration/integration-design.md) · [API contract](integration/api-contract.md) · [Sequence](integration/sequence-diagram/integration-flow.md) · [Postman](integration/postman/integration-tests.json) · [Test results](integration/test-results.md).
- Tournament gọi Athlete eligibility qua REST + JWT; kiểm tra điều kiện, cửa sổ đăng ký, chống lặp, xử lý timeout/unavailable/invalid DTO. Chưa có kết quả thực nghiệm Postman. API POST registration thay đổi hợp đồng; TH5 collection chỉ chạy trên th5.

## TH5 – Dịch vụ xác thực và bảo mật

- [Hướng dẫn TH5](docs/TH5-RUN.md) · [Yêu cầu](security-design/security-requirements.md) · [Ma trận quyền](security-design/role-permission-matrix.md) · [Thiết kế API](security-design/api-security-design.md) · [Postman](security-design/postman-collection.json) · [Bảng test](security-design/test-results.md).
- Auth 8083/auth_db 5437, Athlete 8086, Tournament 8081, Match 8082. JWT RS256 15 phút; khóa local, không commit.
- Thực nghiệm TH5 ngày 08/12/2026: **68/68 assertions PASS (47 requests), 0 failures/errors**, 4/4 PostgreSQL container Healthy, [CI 4/4 jobs PASS](https://github.com/1xAugust/sports-management-practice/actions/runs/48088868185). Xem [báo cáo thực nghiệm](docs/bao-cao-th5.md), [Word](docs/Bao_cao_TH5.docx), [PDF](docs/Bao_cao_TH5.pdf), [26 ảnh minh chứng](docs/Minh_chung_TH5/README.md) và [bảng kết quả](security-design/test-results.md). Hướng dẫn TH4 bên dưới chỉ chạy trên branch th4.

## TH4 – Quản lý dữ liệu và kết nối dịch vụ

- [Word](docs/Bao_cao_TH4.docx) · [PDF](docs/Bao_cao_TH4.pdf) · [35 ảnh minh chứng](docs/Minh_chung_TH4/README.md) · [Báo cáo thực nghiệm](docs/bao-cao-th4.md) · [Thiết kế dữ liệu và dịch vụ](docs/data-and-service-design.md) · [Hướng dẫn chạy](docs/TH4-RUN.md).
- PostgreSQL 16: `docker compose -f compose.th4.yml up -d`. Athlete 8086/DB 5433, Tournament 8081/DB 5434, Match 8082/DB 5435. Database mới rỗng, tạo dữ liệu qua API.
- Chạy ba service bằng `mvn -f <service>-service/pom.xml spring-boot:run` tại thư mục gốc, mỗi service một terminal.
- Import `postman/TH4.postman_collection.json`; chạy A–E theo điều kiện stop/restart provider, không chạy cả collection cùng lúc. Nhóm D có 1 lỗi gửi request khi restart; curl sau đó xác nhận HTTP 200. Không tính lỗi gửi request là assertion fail.
- [CI run #1](https://github.com/1xAugust/sports-management-practice/actions/runs/48075858214) thành công 3/3 job; 3/3 test MatchPersistenceIntegrationTest PASS tại máy thực nghiệm.

## TH3 – Thiết kế và xây dựng RESTful API nâng cao

### 1. Phạm vi triển khai

TH3 tiếp tục sử dụng **Athlete Service** kế thừa từ TH1, nâng cấp API theo phiên bản URI /api/v1/athletes. Dữ liệu mẫu gồm 5 vận động viên được nạp trong bộ nhớ để hỗ trợ kiểm thử tìm kiếm, lọc, sắp xếp và phân trang.

### 2. Khởi động Athlete Service

Yêu cầu: JDK 17 trở lên và Maven.

    cd athlete-service
    mvn clean package
    mvn spring-boot:run

Athlete Service chạy tại:

- Base URL: http://localhost:8086
- Swagger UI: http://localhost:8086/swagger-ui.html
- OpenAPI JSON: http://localhost:8086/v3/api-docs

### 3. API chính

| Method | Endpoint | Chức năng | HTTP thành công |
|---|---|---|---:|
| GET | /api/v1/athletes | Danh sách, tìm kiếm, lọc, sắp xếp, phân trang | 200 |
| GET | /api/v1/athletes/{id} | Chi tiết vận động viên | 200 |
| POST | /api/v1/athletes | Tạo vận động viên | 201 |
| PUT | /api/v1/athletes/{id} | Thay thế toàn bộ tài nguyên | 200 |
| PATCH | /api/v1/athletes/{id} | Cập nhật một phần tài nguyên | 200 |
| DELETE | /api/v1/athletes/{id} | Xóa vận động viên | 204 |

### 4. Tìm kiếm, lọc, sắp xếp và phân trang

Các tham số của GET /api/v1/athletes:

| Tham số | Ý nghĩa | Ví dụ |
|---|---|---|
| name | Tìm theo họ tên | name=Nguyen |
| keyword | Tìm theo họ tên, số điện thoại hoặc email | keyword=0901 |
| gender | Lọc giới tính | gender=FEMALE |
| healthStatus | Lọc trạng thái sức khỏe | healthStatus=QUALIFIED |
| page | Số trang, bắt đầu từ 0 | page=0 |
| size | Số phần tử/trang, từ 1 đến 100 | size=5 |
| sort | Trường và chiều sắp xếp | sort=fullName,asc |

Ví dụ kết hợp:

    GET http://localhost:8086/api/v1/athletes?name=Nguyen&gender=FEMALE&page=0&size=5&sort=fullName,asc

Response phân trang có các trường content, page, size, totalElements, totalPages.

### 5. Quy tắc validation

- fullName: bắt buộc, từ 3 đến 100 ký tự.
- dateOfBirth: bắt buộc, không được lớn hơn ngày hiện tại.
- gender: chỉ nhận MALE, FEMALE hoặc OTHER.
- phone: bắt buộc, đúng 10 chữ số.
- email: nếu có nhập thì phải đúng định dạng email.

Các lỗi được trả về theo cấu trúc thống nhất gồm timestamp, status, error, message, path và errors khi có lỗi validation.

### 6. Kiểm thử bằng Postman

Import file postman/TH3.postman_collection.json. Collection gồm 13 request:

1. Lấy danh sách vận động viên.
2. Tạo vận động viên hợp lệ.
3. Validation họ tên để trống.
4. Validation số điện thoại sai.
5. Tài nguyên không tồn tại.
6. Phân trang.
7. Lọc theo giới tính.
8. Sắp xếp họ tên tăng dần.
9. Tìm kiếm kết hợp lọc.
10. PUT cập nhật toàn bộ.
11. PATCH cập nhật một phần.
12. DELETE vận động viên.
13. Kiểm tra tài nguyên sau khi xóa.

Kết quả Postman thực tế ngày 08/12/2026: **13 request, 27/27 assertions PASS, 0 failed, 0 errors**. Maven BUILD SUCCESS, Swagger hoạt động. [Minh chứng và bảng kết quả](docs/Minh_chung_TH3/README.md).

### 7. Kiểm thử tự động và báo cáo

- Báo cáo TH3: [Word](docs/Bao_cao_TH3.docx) · [PDF](docs/Bao_cao_TH3.pdf) · [Markdown](docs/bao-cao-th3.md).
- Kiểm thử tích hợp: `athlete-service/src/test/java/com/sports/management/athlete/AthleteApiIntegrationTest.java`.
- Chạy kiểm thử: `cd athlete-service` rồi `mvn clean verify`.
- GitHub Actions tự động build và kiểm thử trên nhánh `th3`. Run #1 ngày 08/12/2026 đã thành công: 1 test, 0 failures, 0 errors. [Xem kết quả workflow](https://github.com/1xAugust/sports-management-practice/actions/runs/47991638174).

### 8. Lưu ý

- Dữ liệu TH3 hiện được lưu trong bộ nhớ; khởi động lại service sẽ nạp lại 5 dữ liệu mẫu và xóa các thay đổi phát sinh trong phiên chạy trước.
- Database, JWT, Eureka và API Gateway không được bổ sung vào phạm vi TH3 này để tránh trộn nội dung của các bài thực hành khác.
- Báo cáo TH3 chỉ ghi nhận kết quả thực tế sau khi chạy kiểm thử, không dùng kết quả kỳ vọng thay cho minh chứng.

---

## TH2 – Kết quả đã xác nhận

Báo cáo TH2 và kết quả kiểm thử được lưu tại [docs/bao-cao-th2.md](docs/bao-cao-th2.md); [8 ảnh minh chứng TH2](docs/Minh_chung/README.md). Ngày 08/12/2026, bốn nhóm Postman đạt tổng cộng **25/25 assertions PASS**: Normal 14/14, Provider stopped 3/3, Recovery 2/2 và Messaging 6/6.

## Nguồn tham khảo và hỗ trợ

- Đề bài thực hành của giảng viên.
- [Sports Management System – Nhóm 12](https://github.com/vunghia54/sports-management-system).

Mã nguồn được xây dựng và điều chỉnh dựa trên cấu trúc, nghiệp vụ của dự án nhóm, với sự hỗ trợ của AI trong quá trình triển khai, rà soát và hoàn thiện tài liệu.

---

## Hướng dẫn chạy các dịch vụ TH2

### 1. Mục tiêu và kiến trúc

Hệ thống quản lý thi đấu thể thao (Nhóm 12). Athlete Service được giữ nguyên từ TH1. Tournament Service (Provider) cung cấp dữ liệu giải đấu; Match Service (Consumer) gọi REST API để kiểm tra giải đấu trước khi tạo trận. Express Tournament Consumer gọi cùng Provider bằng Node.js. Khi trận đấu kết thúc, Match Service phát sự kiện MATCH_FINISHED qua RabbitMQ tới Notification Service.

```mermaid
flowchart LR
  C["Client / Postman"] --> M["Match Service :8082"]
  C --> E["Express Consumer :8095"]
  M -->|HTTP GET / JSON| T["Tournament Service :8081"]
  E -->|HTTP GET / JSON| T
  M -->|MATCH_FINISHED| R["RabbitMQ :5672"]
  R --> N["Notification Service :8084"]
  C --> A["Athlete Service :8086 - TH1"]
```

### 2. Công nghệ

Java 17, Spring Boot, Maven, Node.js 18+, Express, Postman và RabbitMQ. Dữ liệu nghiệp vụ lưu trong RAM. PostgreSQL, JWT, Eureka và Gateway chưa thuộc phạm vi TH2.

### 3. Khởi động

Mở thư mục gốc bằng VS Code; mở mỗi dịch vụ trong một Terminal riêng.

Terminal 1 (Provider):
```powershell
cd tournament-service
mvn clean package
mvn spring-boot:run
```
GET http://localhost:8081/api/tournaments/1 (giải đấu mẫu ID 1).

Terminal 2 (Consumer):
```powershell
cd match-service
mvn clean package
mvn spring-boot:run
```

Terminal 3 (Express):
```powershell
cd framework-comparison/express-tournament-consumer
npm ci
npm test
npm start
```

### 4. API

| Method | Port | Endpoint | Chức năng |
|---|---:|---|---|
| GET | 8081 | /api/tournaments | Danh sách giải |
| GET | 8081 | /api/tournaments/{id} | Chi tiết giải |
| POST | 8081 | /api/tournaments | Tạo giải |
| POST | 8082 | /api/matches | Tạo trận sau khi xác minh giải |
| GET | 8082 | /api/matches | Danh sách trận |
| GET | 8082 | /api/matches/{id} | Chi tiết trận |
| GET | 8095 | /api/info | Thông tin Express |
| GET | 8095 | /api/tournament-summaries/{id} | Tiêu thụ REST API |
| POST | 8082 | /api/matches/{id}/finish | Kết thúc trận và gửi sự kiện |
| GET | 8084 | /api/notifications | Các sự kiện nhận được |

### 5. Kiểm thử

Import `postman/TH2.postman_collection.json`. Chạy từng thư mục theo đúng điều kiện, không chạy tất cả một lượt. Hoặc dùng script Python từ thư mục gốc:

- Khi Tournament, Match và Express đang chạy: `python scripts/kiem_thu_th2.py normal` (11 ca).
- Dừng riêng Tournament bằng Ctrl+C: `python scripts/kiem_thu_th2.py down` (2 ca, kỳ vọng 503).
- Khởi động lại Tournament: `python scripts/kiem_thu_th2.py recovery` (1 ca).
- Khi broker, Match (profile messaging) và Notification đều sẵn sàng: `python scripts/kiem_thu_th2.py messaging` (3 ca).

Tham số delayMs=6000 khiến Provider chậm; Consumer cấu hình timeout 3000 ms và trả 504. Express thử tối đa ba lần khi mất kết nối hoặc nhận 502/503, sau đó trả fallback 503. Kết quả kiểm thử Postman thực tế ngày 08/12/2026: Normal 14/14, Provider stopped 3/3, Recovery 2/2, Messaging 6/6 — tổng cộng 25/25 assertions PASS, 0 FAIL. Chi tiết từng request được ghi tại [docs/bao-cao-th2.md](docs/bao-cao-th2.md); [ảnh minh chứng thực tế](docs/Minh_chung/README.md) được lưu trực tiếp trong repository.

### 6. Giao tiếp bất đồng bộ

Khởi động RabbitMQ cục bộ, hoặc nếu chưa có broker đang chạy:
```powershell
docker run -d --name th2-rabbitmq -p 127.0.0.1:5672:5672 -p 127.0.0.1:15672:15672 rabbitmq:4-management
```
Dừng Match Service và chạy lại:
```powershell
cd match-service
mvn spring-boot:run "-Dspring-boot.run.profiles=messaging"
```
Terminal mới:
```powershell
cd notification-service
mvn spring-boot:run
```
Trong Postman chạy 15 → 16 → 17 (đợi message được nhận trước ca 17). RabbitMQ dùng exchange sports.exchange, routing key match.finished và queue sports.notification.queue. Thông tin đăng nhập broker cục bộ có thể cấu hình bằng RABBITMQ_USER và RABBITMQ_PASSWORD. Không sử dụng mật khẩu mặc định trên môi trường công khai.

### 7. So sánh framework và kết luận

| Tiêu chí | Spring Boot | Node.js + Express |
|---|---|---|
| Ngôn ngữ | Java | JavaScript |
| REST | Controller và annotation | app.get / app.post |
| HTTP Client | RestClient | fetch |
| JSON | Jackson | JSON của JavaScript |
| Dependency | Maven pom.xml | npm package.json |
| Cấu hình | application.properties | Biến môi trường |
| Khởi động | Cần JVM, đo khi chạy thực tế | Cần Node.js, đo khi chạy thực tế |
| Độ phức tạp | Phân lớp, DI | Nhẹ, middleware |

REST là cơ chế giao tiếp, không phụ thuộc riêng Spring Boot. Cấu hình URL qua services.tournament.url và TOURNAMENT_PROVIDER_URL giúp thay đổi địa chỉ mà không sửa mã nguồn; retry và fallback giảm tác động của lỗi tạm thời. Chi tiết phân tích và câu hỏi cuối buổi: [docs/bao-cao-th2.md](docs/bao-cao-th2.md).

## TH7 – Eureka Service Registry and Load Balancing

[Run guide](docs/TH7-RUN.md) · [Design](docs/architecture/microservices-design.md) · [Registry](docs/service-registry/registry-design.md) · [Tests](tests/service-discovery/failure-tests.md). Results pending local runtime evidence.

## TH8 – Docker Compose deployment

[Quick start](docs/TH8-RUN.md) · [Deployment design](docs/deployment/deployment-design.md) · [Operations](docs/operation/operation-guide.md) · [Failure analysis](docs/operation/failure-analysis.md) · [Tests](docs/test/deployment-test-cases.md). Source code and test suite prepared; live results must be verified. Run from repository root. Never commit `.env` or `.th5-local`.
