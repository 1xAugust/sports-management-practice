# Hướng dẫn chạy TH4 (Windows / PowerShell)

1. Checkout nhánh th4. Yêu cầu JDK 17+, Maven, Docker Desktop.
2. Chạy `docker compose -f compose.th4.yml up -d` rồi `docker compose -f compose.th4.yml ps`.
3. Mở ba terminal riêng ở thư mục repository. Chạy `mvn -f athlete-service/pom.xml spring-boot:run`, `mvn -f tournament-service/pom.xml spring-boot:run`, `mvn -f match-service/pom.xml spring-boot:run`.
4. Database ban đầu rỗng. Tạo dữ liệu bằng API (không giả định ID cố định), kiểm tra qua GET và PostgreSQL:
   - `docker compose -f compose.th4.yml exec athlete-db psql -U athlete_app -d athlete_db -c "SELECT * FROM athletes;"`
   - `docker compose -f compose.th4.yml exec tournament-db psql -U tournament_app -d tournament_db -c "SELECT * FROM tournaments;"`
   - `docker compose -f compose.th4.yml exec match-db psql -U match_app -d match_db -c "SELECT * FROM matches; SELECT * FROM match_audits;"`
5. Khởi động lại các Spring Boot service, dùng GET để xác nhận dữ liệu còn tồn tại.
6. Dừng Tournament Service, thử POST match để xác nhận 503 và không phát sinh row; bật lại và kiểm tra recovery.

Mật khẩu mặc định chỉ dành cho local lab; thay bằng biến môi trường tương ứng khi cần. Các database chỉ bind localhost. Không chạy `docker compose down -v` nếu cần giữ dữ liệu. Các nhánh th1, th2, th3 giữ nguyên fixtures và test riêng; trên th4 tạo dữ liệu mới qua API.
