# TH7 – Microservices và Service Registry (theo nhóm)

Chạy tại root repository cá nhân, Windows PowerShell, Docker Desktop, Java 17+, Git.
```powershell
git submodule update --init --recursive
git submodule status
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\run-th7.ps1
```
Wrapper kiểm tra snapshot, tạo .env local, kiểm tra port, chạy RabbitMQ, build Maven 10 module và chạy source-code/test_th7_service_discovery.ps1 của nhóm. Không cần mở 11 terminal. Script dùng H2 khi không có Postgres tại 5432; TH8 dùng PostgreSQL 17. Mặc định dọn tiến trình do script tạo, không xóa volume. Nếu cần giữ tiến trình để chụp dashboard, thêm -KeepRunning, sau đó tự dừng các Java process của TH7 và RabbitMQ; lưu ý sau TC06 chỉ có một Tournament được khởi động lại theo script nhóm.

Minh chứng: TC01 Eureka 9 service IDs, 10 registered instances (không tính registry); TC02 luồng Auth→Tournament→Athlete→Team→Match→Result→Ranking→Notification qua Gateway; TC03 20 GET qua Match, actual instance count; TC04 dừng 8081, 8091 tiếp tục; TC05 dừng cả hai, HTTP503; TC06 khôi phục 8081. Chụp Eureka http://localhost:8761 trong lúc chạy và terminal TC01–TC06. Log mới evidence/th7/th7-run.txt. Nếu lỗi thì không ghi PASS. Postman gốc group-system/postman/service-discovery-tests.json (xem thứ tự/điều kiện trong collection). Sơ đồ và thiết kế tham chiếu group-system/docs/thuc-hanh/architecture và service-registry.
