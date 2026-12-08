# BÁO CÁO BÀI THỰC HÀNH SỐ 2 – GIAO TIẾP GIỮA CÁC DỊCH VỤ

**Học phần:** Phát triển phần mềm hướng dịch vụ  
**Đề tài:** Hệ thống quản lý thi đấu thể thao (Sports Management System)  
**Sinh viên:** Bùi Hữu Hoạt  
**Mã sinh viên:** 2024604834  
**Mã lớp độc lập:** 20261IT6151005  
**Lớp ưu tiên:** IT6151.4  
**Giảng viên:** ThS. Hoàng Quang Huy  
**Ngày kiểm thử:** 08/12/2026

---

## 1. Mục tiêu và phạm vi thực hiện

Bài thực hành số 2 tập trung vào giao tiếp giữa các dịch vụ thông qua HTTP/REST và JSON, xử lý các tình huống lỗi trong hệ thống phân tán, đồng thời minh họa giao tiếp bất đồng bộ thông qua Message Broker.

Trong hệ thống quản lý thi đấu thể thao, Athlete Service được kế thừa từ TH1. TH2 bổ sung Tournament Service làm Provider, Match Service làm Consumer, Express Tournament Consumer để đối chiếu một nền tảng khác và Notification Service để nhận sự kiện từ RabbitMQ.

Phạm vi triển khai của phiên bản TH2 sử dụng dữ liệu lưu trong bộ nhớ. Database, JWT, Eureka và API Gateway chưa thuộc phạm vi bài thực hành này.

## 2. Kiến trúc và vai trò các dịch vụ

| Dịch vụ | Cổng | Vai trò | Trách nhiệm |
|---|---:|---|---|
| Athlete Service | 8086 | Dịch vụ kế thừa TH1 | Quản lý thông tin vận động viên |
| Tournament Service | 8081 | Provider | Cung cấp danh sách và thông tin giải đấu |
| Match Service | 8082 | Consumer / Producer | Kiểm tra giải đấu qua REST, tạo trận và phát sự kiện |
| Express Tournament Consumer | 8095 | Consumer thay thế | Dùng Node.js/Express và fetch để gọi Tournament Service |
| Notification Service | 8084 | Async Consumer | Nhận sự kiện MATCH_FINISHED và cung cấp API xem sự kiện |
| RabbitMQ | 5672 | Message Broker | Chuyển tiếp sự kiện từ Match Service tới Notification Service |

### 2.1. Giao tiếp đồng bộ

Luồng xử lý:

1. Client gửi yêu cầu tạo trận đấu tới `POST /api/matches` của Match Service.
2. Match Service đọc `tournamentId` và gọi `GET /api/tournaments/{id}` tại Tournament Service bằng `RestClient`.
3. Tournament Service trả dữ liệu giải đấu dưới dạng JSON.
4. Nếu giải đấu tồn tại và phản hồi hợp lệ, Match Service tạo trận đấu và trả `201 Created`.
5. Nếu Provider trả `404`, Match Service không tạo trận đấu. Nếu Provider không kết nối được, Consumer trả `503`; nếu quá thời gian chờ, trả `504`.

Match Service không truy cập trực tiếp danh sách dữ liệu nội bộ của Tournament Service. Việc giao tiếp được thực hiện qua hợp đồng HTTP/JSON.

### 2.2. Giao tiếp bất đồng bộ

Khi trận đấu kết thúc, Match Service phát sự kiện `MATCH_FINISHED` qua RabbitMQ:

- Exchange: `sports.exchange` (Topic Exchange)
- Routing key: `match.finished`
- Queue: `sports.notification.queue`
- Producer: `MatchEventProducer` thuộc Match Service
- Consumer: `NotificationConsumer` thuộc Notification Service

Notification Service nhận sự kiện, ghi log và lưu sự kiện trong danh sách bộ nhớ để API `GET /api/notifications` có thể trả về. Việc xử lý thông báo được tách khỏi request tạo/kết thúc trận đấu.

## 3. Triển khai các thành phần

### 3.1. Tournament Service – Provider

Tournament Service được xây dựng bằng Spring Boot, cung cấp các API:

| Method | Endpoint | Chức năng |
|---|---|---|
| GET | `/api/tournaments` | Lấy danh sách giải đấu |
| GET | `/api/tournaments/{id}` | Lấy thông tin giải đấu theo ID |
| POST | `/api/tournaments` | Tạo giải đấu |

Dữ liệu mẫu được khởi tạo trong `TournamentService`. Danh sách giải đấu được quản lý bằng `List<Tournament>`; giải đấu mẫu có ID = 1 được dùng trong các kịch bản kiểm thử.

### 3.2. Match Service – Consumer REST

Match Service nhận yêu cầu tạo trận tại `POST /api/matches`. Lớp `TournamentClient` sử dụng Spring `RestClient` để gọi Provider. URL Provider được đọc từ cấu hình `services.tournament.url`, thời gian chờ được cấu hình là 3000 ms.

Chỉ sau khi nhận được thông tin giải đấu hợp lệ, Match Service mới gán ID và lưu trận đấu vào danh sách trong bộ nhớ. Các lỗi HTTP được xử lý tập trung thông qua `GlobalExceptionHandler`.

### 3.3. Express Tournament Consumer

Express Consumer chạy độc lập tại cổng 8095. API `GET /api/tournament-summaries/{id}` sử dụng hàm `fetch` để gọi cùng Provider Spring Boot.

Địa chỉ Provider, timeout và số lần thử lại được lấy từ biến môi trường. Timeout mặc định là 3000 ms; số lần thử tối đa là 3. Express không retry khi nhận 404 hoặc timeout. Khi mất kết nối hoặc nhận 502/503, ứng dụng thử lại theo giới hạn cấu hình và trả fallback 503 với mã `TEMPORARILY_UNAVAILABLE` nếu hết số lần thử.

### 3.4. RabbitMQ và Notification Service

Match Service được khởi động với profile `messaging` để kích hoạt cấu hình RabbitMQ và Producer. Notification Service đăng ký Consumer lắng nghe queue `sports.notification.queue`.

Sự kiện gồm các thông tin chính: `event`, `matchId`, `tournamentId`, `participant1` và `participant2`. Notification Service cung cấp `GET /api/notifications` để kiểm tra danh sách sự kiện đã nhận.

## 4. Kiểm thử và kết quả thực nghiệm

Kiểm thử được thực hiện bằng Postman Collection **TH2 - Service Communication**, gồm 17 request được chia thành bốn nhóm. Các nhóm được chạy theo đúng điều kiện môi trường: Provider hoạt động, Provider dừng, Provider phục hồi và RabbitMQ Messaging.

### 4.1. Tổng hợp kết quả

| Nhóm kiểm thử | Nội dung | Assertions đạt | Assertions lỗi | Kết quả |
|---|---|---:|---:|---|
| 01 – Normal | REST thành công, 404, 400, timeout và Express Consumer | 14 | 0 | PASS |
| 02 – Provider stopped | Spring Consumer và Express Consumer khi Provider dừng; retry/fallback | 3 | 0 | PASS |
| 03 – Recovery | Kiểm tra tạo trận sau khi Provider hoạt động lại | 2 | 0 | PASS |
| 04 – Messaging | Tạo trận, phát sự kiện và nhận sự kiện qua RabbitMQ | 6 | 0 | PASS |
| **Tổng cộng** | **17 request** | **25** | **0** | **25/25 PASS** |

Postman ghi nhận thời gian phản hồi trung bình theo từng lần chạy: Normal 790 ms; Provider stopped 273 ms; Recovery 576 ms; Messaging 703 ms. Đây là số liệu hiển thị riêng của từng lần chạy, không phải phép đo hiệu năng tổng thể của hệ thống.

### 4.2. Kết quả từng request

| STT | Request | HTTP thực tế | Kết quả kiểm tra |
|---:|---|---:|---|
| 01 | Provider danh sách | 200 | PASS |
| 02 | Provider chi tiết | 200 | PASS |
| 03 | Tạo trận đấu | 201 | PASS |
| 04 | Chi tiết trận | 200 | PASS |
| 05 | Giải đấu không tồn tại | 404 | PASS |
| 06 | Dữ liệu không hợp lệ | 400 | PASS |
| 07 | Timeout Spring (delayMs=6000) | 504 | PASS |
| 08 | Express thông tin | 200 | PASS |
| 09 | Express gọi Provider | 200 | PASS |
| 10 | Express không tìm thấy tài nguyên | 404 | PASS |
| 11 | Express timeout | 504 | PASS |
| 12 | Spring Provider tắt | 503 | PASS |
| 13 | Express Provider tắt | 503 | PASS |
| 14 | Provider phục hồi | 201 | PASS |
| 15 | Tạo trận đấu Messaging | 201 | PASS |
| 16 | Phát sự kiện kết thúc trận | 200 | PASS |
| 17 | Nhận sự kiện | 200 | PASS |

**Nhận xét:** Các mã HTTP thực tế phù hợp với mục tiêu của từng tình huống. Khi giải đấu không tồn tại, trận đấu không được tạo. Khi Provider dừng, hai Consumer trả 503; Express thực hiện retry/fallback. Sau khi Provider khởi động lại, Match Service tiếp tục tạo trận thành công. Ở nhóm Messaging, Notification Service trả về sự kiện đã nhận với trạng thái kiểm thử PASS.

### 4.3. Minh chứng

[Báo cáo Word](Bao_cao_TH2.docx) và [PDF](Bao_cao_TH2.pdf) chứa ảnh chụp màn hình thực tế về:

- Khởi động Tournament Service, Match Service và Express Consumer.
- Kết quả nhóm Normal 14/14.
- Kết quả Provider stopped 3/3.
- Kết quả Recovery 2/2.
- Kết quả Messaging 6/6.

## 5. Đối chiếu Spring Boot và Node.js + Express

| Tiêu chí | Spring Boot | Node.js + Express |
|---|---|---|
| Ngôn ngữ | Java | JavaScript |
| Khai báo REST API | Annotation như `@RestController`, `@GetMapping` | Khai báo route như `app.get()` |
| HTTP Client | `RestClient` | `fetch` |
| Xử lý JSON | Jackson ánh xạ JSON với đối tượng Java | `response.json()`, `res.json()` |
| Quản lý phụ thuộc | Maven, `pom.xml` | npm, `package.json` |
| Cấu hình | `application.properties` | Biến môi trường |
| Đặc điểm | Cấu trúc phân lớp, kiểu dữ liệu tĩnh, phù hợp service nghiệp vụ | Gọn nhẹ, route và middleware đơn giản, phù hợp consumer nhỏ |

Kết quả thực hành cho thấy REST/HTTP/JSON là hợp đồng giao tiếp độc lập tương đối với framework. Express có thể tiêu thụ API do Spring Boot cung cấp mà không cần thay đổi Provider. Việc lựa chọn framework cần căn cứ vào yêu cầu nghiệp vụ, hệ sinh thái và khả năng vận hành, không chỉ dựa trên ngôn ngữ lập trình.

## 6. Đánh giá, hạn chế và hướng cải tiến

### 6.1. Kết quả đạt được

- Triển khai được giao tiếp đồng bộ giữa Match Service và Tournament Service bằng HTTP/REST.
- Xử lý được các trường hợp tài nguyên không tồn tại, dữ liệu không hợp lệ, Provider dừng và timeout.
- Xây dựng được Express Consumer để gọi cùng Provider.
- Minh họa được giao tiếp bất đồng bộ qua RabbitMQ.
- Hoàn thành 25/25 assertions trong bốn nhóm kiểm thử Postman.

### 6.2. Hạn chế

- Dữ liệu giải đấu, trận đấu và sự kiện nhận được đang lưu trong bộ nhớ; dữ liệu có thể mất khi tiến trình khởi động lại.
- Bản thực hành chưa triển khai lưu trữ bền vững cho Notification Service.
- Cơ chế Messaging hiện ở mức minh họa; chưa triển khai Outbox, Dead Letter Queue hoặc bảo đảm xử lý exactly-once.
- Chưa tích hợp Database, JWT, Eureka và API Gateway trong phạm vi TH2.

### 6.3. Hướng cải tiến

Ở các bài thực hành tiếp theo, có thể bổ sung cơ sở dữ liệu cho từng dịch vụ, chuẩn hóa API, tài liệu hóa bằng OpenAPI/Swagger, triển khai xác thực và phân quyền, đồng thời bổ sung cơ chế giám sát và khả năng phục hồi.

## 7. Kết luận

Bài thực hành số 2 đã giúp chuyển từ việc xây dựng REST API đơn lẻ sang tổ chức giao tiếp giữa nhiều dịch vụ. Match Service có thể tiêu thụ API của Tournament Service, xử lý lỗi khi dịch vụ phụ thuộc không sẵn sàng và sử dụng RabbitMQ để phát sự kiện kết thúc trận đấu tới Notification Service. Việc bổ sung Express Consumer cũng cho thấy các dịch vụ có thể giao tiếp với nhau thông qua hợp đồng HTTP/JSON mà không phụ thuộc vào cùng một framework.

Kết quả kiểm thử Postman đạt 25/25 assertions, không có assertion thất bại. Đây là cơ sở để tiếp tục phát triển hệ thống trong bài thực hành số 3.

## 8. Tài liệu tham khảo

1. Đề bài thực hành số 2 – Giao tiếp giữa các dịch vụ.
2. Báo cáo bài thực hành số 1 – Athlete Service.
3. [Repository thực hành cá nhân – nhánh th2](https://github.com/1xAugust/sports-management-practice/tree/th2).
4. [Repository Sports Management System của nhóm](https://github.com/vunghia54/sports-management-system).

**Ghi chú:** Mã nguồn được xây dựng và điều chỉnh dựa trên cấu trúc, nghiệp vụ của dự án Sports Management System của nhóm, với sự hỗ trợ của AI trong quá trình triển khai, rà soát và hoàn thiện tài liệu.
