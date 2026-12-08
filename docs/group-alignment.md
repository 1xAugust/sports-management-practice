# Đồng bộ với nhóm 12

Nguồn chính thức: https://github.com/vunghia54/sports-management-system/tree/6b6680de8f2e76286382b563066aa8e593a3d07e
Git submodule group-system ghim đúng commit trên. Không sửa repository nhóm. Không dùng git submodule update --remote khi chưa đối chiếu. Clone với --recurse-submodules. Phiên bản nhóm là bản cuối có cả chức năng TH9–10; bài cá nhân TH7/TH8 chỉ kiểm thử và báo cáo đúng phạm vi tương ứng, không tuyên bố đây là snapshot lịch sử trước TH9.

| Module | Cổng | Database |
|---|---:|---|
| service-registry | 8761 | — |
| api-gateway | 8080 | — |
| tournament-service | 8081, 8091 | tournament_db |
| match-service | 8082 | match_db |
| auth-service | 8083 | auth_db |
| notification-service | 8084 | notification_db |
| team-service | 8085 | team_db |
| athlete-service | 8086 | athlete_db |
| result-service | 8087 | result_db |
| ranking-service | 8088 | ranking_db |

- JWT HS256, BCrypt, 5 vai trò theo nhóm; không dùng lại token RS256, tài khoản user01 hay script Th5Keys của phiên bản cá nhân.
- Match là Consumer trọng tâm gọi Tournament bằng Service ID; hai Tournament instance dùng chung DB. Luồng nhóm đặt đăng ký/Participant trong Match Service, không dùng /api/v1/registrations của bản cá nhân.
- TH7 chạy script JAR nhóm (H2 khi cổng PostgreSQL 5432 trống; RabbitMQ thật); TH8 dùng nguyên Dockerfile và Compose nhóm: PostgreSQL 17, 8 DB/8 user, 11 Java container, 1 PostgreSQL, 1 RabbitMQ, db-init one-shot. Monitoring tùy chọn.
- Bản cá nhân TH1–TH6 không bị sửa. TH7/TH8 rút gọn được bảo toàn tại backup/th7-reduced và backup/th8-reduced. Đổi baseline là quyết định có chủ đích, không tự di chuyển dữ liệu DB/API cũ sang hệ thống nhóm.
- Báo cáo/kết quả/ảnh có sẵn trong group-system/docs là minh chứng nhóm, không phải minh chứng cá nhân. Chỉ lấy kết quả mới từ evidence/th7 hoặc evidence/th8, ghi đúng ngày/commit và môi trường. Không sao chép báo cáo nhóm làm báo cáo cá nhân.
- Các wrapper chỉ chuẩn bị môi trường và gọi script kiểm thử gốc; không thay đổi nghiệp vụ. Không chạy đồng thời TH7/TH8 hoặc project nhóm vì trùng port. Demo localhost/trusted lab only; Compose gốc publish cổng host, không mở ra Internet. Không commit .env, JWT, mật khẩu hay dữ liệu thật.
