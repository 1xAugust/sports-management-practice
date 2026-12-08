# Sports Management Practice

Học phần Phát triển phần mềm hướng dịch vụ – Hệ thống quản lý thi đấu thể thao.

| Bài thực hành | Nội dung | Mã nguồn |
|---|---|---|
| TH1 | Athlete Service – REST API, CRUD và kiểm thử | [Nhánh th1](https://github.com/1xAugust/sports-management-practice/tree/th1) |
| TH2 | Giao tiếp REST, Express, xử lý lỗi và RabbitMQ | [Nhánh th2](https://github.com/1xAugust/sports-management-practice/tree/th2) |
| TH3 | RESTful API nâng cao cho Athlete Service: validation, xử lý lỗi, tìm kiếm, lọc, sắp xếp, phân trang, PUT/PATCH và Swagger | [Nhánh th3](https://github.com/1xAugust/sports-management-practice/tree/th3) |

## Tiến độ và phiên bản tích hợp

Nhánh `main` tích hợp mã nguồn TH1 và TH2 đã hoàn thành; các nhánh `th1`, `th2` và `th3` được giữ riêng để tra cứu, chạy lại và chấm từng bài.

- TH1: [Mã nguồn và kết quả kiểm thử](https://github.com/1xAugust/sports-management-practice/tree/th1).
- TH2: 17 request, 25/25 assertions PASS trong bốn nhóm chạy riêng. [Báo cáo](docs/bao-cao-th2.md) · [Ảnh minh chứng và bảng kết quả](docs/Minh_chung/README.md).
- TH3: có mã nguồn và Postman Collection trên nhánh riêng; [CI đã thành công](https://github.com/1xAugust/sports-management-practice/actions/runs/47991638174). Chưa xác nhận kiểm thử Postman thực tế, chưa hợp nhất vào main.

## Hướng dẫn chạy phiên bản tích hợp TH1–TH2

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

## Nguồn tham khảo

- Đề bài thực hành số 2 của giảng viên.
- [Mã nguồn hệ thống quản lý thi đấu thể thao – Nhóm 12](https://github.com/vunghia54/sports-management-system).

Các dịch vụ được xây dựng dựa trên cấu trúc và nghiệp vụ của dự án nhóm với sự hỗ trợ của AI, phù hợp với phạm vi và yêu cầu của bài thực hành số 2.
