# Báo cáo thực hành 2 – Giao tiếp giữa các dịch vụ

## Bài 1. Khảo sát giao tiếp

Đề tài nhóm là quản lý thi đấu thể thao. Các dịch vụ nghiệp vụ gồm Athlete, Team, Tournament, Match, Result, Ranking, Auth và Notification. Trong TH2, tập trung vào Match (Consumer) và Tournament (Provider). Khi nhận POST /api/matches, Match gửi GET /api/tournaments/{id} với Accept: application/json qua HTTP, nhận JSON và kiểm tra mã trạng thái. Nếu Provider không hoạt động, Consumer từ chối tạo trận và trả lỗi phù hợp.

## Bài 2. Spring Boot gọi Spring Boot

TournamentController cung cấp danh sách và chi tiết giải đấu; TournamentService quản lý List<Tournament>. MatchController nhận yêu cầu và chuyển MatchService kiểm tra tournamentId bằng TournamentClient (RestClient). Dữ liệu hợp lệ được cấp ID và lưu trong danh sách trận. Không đọc trực tiếp dữ liệu nội bộ của Tournament. Khi Provider trả 404, Match không lưu trận mới; khi lỗi kết nối trả 503. Đây là phiên bản trước cơ sở dữ liệu, JWT và Eureka.

## Bài 3. Framework khác

Express Consumer tại 8095 cung cấp API /api/tournament-summaries/{id}; sử dụng fetch để gọi Spring Boot Provider tại 8081. Cả hai dùng HTTP và JSON. Java sử dụng annotation, Maven và DI; Express sử dụng route, middleware, npm và async/await. Chưa đo thời gian khởi động; không suy ra framework nào nhanh hơn từ thiết kế.

## Bài 4. Xử lý lỗi và bất đồng bộ

Consumer kiểm tra đầu vào (400), tài nguyên không tồn tại (404), lỗi kết nối (503), phản hồi không hợp lệ (502) và timeout (504). Kịch bản delayMs=6000 vượt quá giới hạn 3000 ms. RabbitMQ chuyển sự kiện MATCH_FINISHED (matchId, tournamentId và thông tin người tham gia) từ Match Service tới Notification Service qua exchange sports.exchange, routing key match.finished, queue sports.notification.queue. Notification ghi log và lưu sự kiện trong bộ nhớ. Producer không đợi Consumer xử lý nghiệp vụ xong. Đây là demo cơ bản, chưa bảo đảm exactly-once, chưa có outbox hoặc lưu trữ bền vững.

## Bài 5. Mở rộng

Địa chỉ Provider lấy từ cấu hình, không cố định trong đoạn gọi HTTP. Express retry tối đa 3 lần khi mất kết nối hoặc nhận 502/503; không retry 404 hay timeout. Sau khi hết lượt thử trả 503 với code TEMPORARILY_UNAVAILABLE.

## Kiểm thử

| Ca | Nội dung | Kỳ vọng | Thực tế |
|---|---|---|---|
| 01 | Provider danh sach | 200 | Chưa chạy |
| 02 | Provider chi tiet | 200 | Chưa chạy |
| 03 | Tao tran dau | 201 | Chưa chạy |
| 04 | Chi tiet tran | 200 | Chưa chạy |
| 05 | Giai dau khong ton tai | 404 | Chưa chạy |
| 06 | Du lieu loi | 400 | Chưa chạy |
| 07 | Timeout Spring | 504 | Chưa chạy |
| 08 | Express thong tin | 200 | Chưa chạy |
| 09 | Express goi Provider | 200 | Chưa chạy |
| 10 | Express 404 | 404 | Chưa chạy |
| 11 | Express timeout | 504 | Chưa chạy |
| 12 | Spring Provider tat | 503 | Chưa chạy |
| 13 | Express Provider tat | 503 | Chưa chạy |
| 14 | Provider phuc hoi | 201 | Chưa chạy |
| 15 | Tao tran dau messaging | 201 | Chưa chạy |
| 16 | Phat su kien | 200 | Chưa chạy |
| 17 | Nhan su kien | 200 | Chưa chạy |

Chạy Postman theo bốn giai đoạn trong README; minh chứng cần có response JSON, mã HTTP, log Published/Received và kết quả sau khi khởi động lại Provider. Không sử dụng kết quả TH6–TH8 để thay cho TH2.

## Exit ticket

1. REST API là giao diện giao tiếp dựa trên nguyên tắc REST; Spring Boot là framework triển khai, không phải cùng một khái niệm.
2. Match là Consumer, Tournament là Provider trong luồng xác minh giải đấu.
3. Nếu Tournament ngừng hoạt động, Match không xác minh được ID giải, không tạo trận và trả 503; Express retry và fallback.
4. Giao tiếp đồng bộ: Consumer chờ phản hồi của Provider. Giao tiếp bất đồng bộ: Producer gửi message vào broker, Consumer xử lý độc lập.
5. Dùng giao tiếp bất đồng bộ với tác vụ không cần kết quả ngay, ví dụ tạo thông báo sau khi trận đấu kết thúc.

## Nguồn tham khảo

Đề TH2 của giảng viên và [mã nguồn Nhóm 12](https://github.com/vunghia54/sports-management-system) tại phiên bản đối chiếu 9048ea1. Nội dung được xây dựng theo nghiệp vụ của nhóm với sự hỗ trợ của AI.
