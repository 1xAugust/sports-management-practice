# TH6 – Windows PowerShell

Dừng bốn Java service TH5 bằng Ctrl+C; từ TH5 chạy docker compose -p sports-th5 -f compose.th5.yml down (không -v). Clone/pull th6 ở thư mục TH6 riêng.

Tại root TH6:
```powershell
java scripts/Th5Keys.java
docker compose -p sports-th6 -f compose.th5.yml up -d
docker compose -p sports-th6 -f compose.th5.yml ps
```

Mỗi terminal root chạy `. .\scripts\th5-env.ps1`, rồi một lệnh:
- mvn -f auth-service/pom.xml spring-boot:run
- $env:TH6_LAB_FAULTS="true"; mvn -f athlete-service/pom.xml spring-boot:run
- $env:TH6_LAB_FAULTS="true"; mvn -f tournament-service/pom.xml spring-boot:run
- mvn -f match-service/pom.xml spring-boot:run (kế thừa, không bắt buộc cho registration)

Import postman/TH6.postman_collection.json. Đặt demoPassword local bằng Set-Clipboard -Value (Get-Content .th5-local\demo-password.txt -Raw).Trim(). Không export token/password. Chạy A rồi B. Kiểm tra SELECT registrations; dự kiến 1 row CONFIRMED. Tắt Athlete, kiểm tra cổng 8086, chạy C (503), kiểm tra vẫn 1 row. Khởi động lại Athlete với env như trên, kiểm tra ready, chạy D: retry cùng key tạo 201, hủy 204, đọc CANCELLED. SQL dự kiến 2 rows. Không chạy lại A/B tùy tiện vì tạo dữ liệu mới. JWT TTL 15 phút, nếu hết hạn chỉ chạy riêng các login requests, tránh chạy lại setup. Lưu ảnh Runner, SQL, Docker, Swagger và CI. Dừng hệ thống sau khi đủ minh chứng; không -v.

SQL:
docker compose -p sports-th6 -f compose.th5.yml exec tournament-db psql -P pager=off -U tournament_app -d tournament_db -c "SELECT id, athlete_id, tournament_id, owner_username, status FROM registrations ORDER BY id;"
