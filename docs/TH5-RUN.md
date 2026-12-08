# Hướng dẫn chạy TH5 (Windows PowerShell)

1. Clone branch th5 vào TH5 riêng; đóng ứng dụng TH4 và dừng compose TH4 (không -v) để tránh trùng cổng.
2. Tại root TH5: `java scripts/Th5Keys.java`. Tạo RSA key pair, service key, demo password và expired fixture trong .th5-local (gitignored). Không chụp/chia sẻ secret. Script giữ key/password đã có.
3. `docker compose -p sports-th5 -f compose.th5.yml up -d`; `docker compose -p sports-th5 -f compose.th5.yml ps`. Project name riêng giữ volume TH4.
4. Mở 4 terminal ở root. Mỗi terminal chạy `. .\scripts\th5-env.ps1` rồi một lệnh tương ứng:
   - `mvn -f auth-service/pom.xml spring-boot:run` (8083)
   - `mvn -f athlete-service/pom.xml spring-boot:run` (8086)
   - `mvn -f tournament-service/pom.xml spring-boot:run` (8081)
   - `mvn -f match-service/pom.xml spring-boot:run` (8082)
5. Import postman/TH5.postman_collection.json. Trong collection Variables, điền local demoPassword từ .th5-local/demo-password.txt và expiredToken từ .th5-local/expired-token.txt. Không chụp token, password, private key hoặc export collection có giá trị thật. Chạy A–D lần lượt trong 15 phút. Nếu token hết hạn, chạy lại A rồi nhóm đang làm; không chạy lại B/C tùy tiện vì tạo row.
6. Chụp Runner, SQL kiểm tra hash (prefix/length, không in hash đầy đủ), ownership, trạng thái đăng ký, 401/403/409. Ghi kết quả thực tế vào security-design/test-results.md.
7. CI .github/workflows/th5-ci.yml chạy bốn module PostgreSQL với key tạm. TH4 collection chạy trên branch th4, không chạy không token trên th5.
8. Ctrl+C từng service; `docker compose -p sports-th5 -f compose.th5.yml down`. Không -v nếu giữ dữ liệu; không xóa .th5-local khi còn dùng DB cũ.

Tài khoản demo user01, user02, organizer01, referee01, admin01, disabled01. Mật khẩu random chung chỉ dùng local lab; disabled01 không đăng nhập được.
