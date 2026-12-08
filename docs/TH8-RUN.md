# TH8 – Docker Compose và vận hành (theo nhóm)

Dừng TH7 và các lab cũ trước. Windows PowerShell, Docker Desktop, Git; dùng Java 17+ nếu build Maven ngoài container.
```powershell
git submodule update --init --recursive
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\run-th8.ps1 -KeepRunning
```
Wrapper tạo .env, xác minh compose, chạy nguyên test_th8_deployment.ps1 của nhóm với project riêng sports-practice-th8. Script nhóm build và chạy 13 container dài hạn + db-init (Exited 0), kiểm tra DEP01..DEP06 + SPORT01..SPORT04, tự dừng/khôi phục Provider, DB và Compose; giữ volume. -KeepRunning giữ stack sau test để chụp minh chứng. -SkipBuild chỉ dùng khi đã build đủ images. Kết quả mới nằm ở evidence/th8/summary.json, các JSON/log/ảnh được script tạo.

```powershell
Get-Content .\evidence\th8\summary.json
cd group-system
docker compose -p sports-practice-th8 ps -a
Start-Process "http://localhost:8761"
Start-Process "http://localhost:8080"
docker compose -p sports-practice-th8 logs --tail 60 match-service
docker compose -p sports-practice-th8 logs db-init
docker compose -p sports-practice-th8 exec postgres-db psql -U sports -d postgres -c "SELECT datname, pg_get_userbyid(datdba) AS owner FROM pg_database WHERE datname LIKE '%_db' ORDER BY datname;"
docker compose -p sports-practice-th8 down
```
Không thêm -v. Không chụp .env, docker inspect env, JWT. Tham chiếu group-system/docs/thuc-hanh/deployment và operation. Các dữ liệu nhóm cũ không tính là minh chứng thực nghiệm cá nhân.
