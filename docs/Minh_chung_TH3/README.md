# Minh chứng thực nghiệm TH3 – Athlete REST API nâng cao

Ngày thực nghiệm: 08/12/2026 (giờ Việt Nam). Nguồn: ảnh chụp màn hình do sinh viên cung cấp.

- Maven clean verify: BUILD SUCCESS, 16.508 giây.
- Athlete Service: Spring Boot 4.1.1, JVM Java 26 (mục tiêu biên dịch release 17), cổng 8086, khởi động 2.193 giây.
- Swagger UI: hiển thị 9 thao tác API.
- Postman Runner: bắt đầu 19:28:26, 1 iteration, 13 request, 27/27 assertions PASS, 0 failed, 0 errors, 0 skipped; thời lượng 6.276 giây, phản hồi trung bình 42 ms.

| STT | Nội dung | HTTP thực tế | Assertions PASS | Thời gian phản hồi (ms) |
|---|---|---:|---:|---:|
| 01 | GET danh sách | 200 | 3/3 | 107 |
| 02 | POST tạo vận động viên | 201 | 2/2 | 303 |
| 03 | Validation họ tên trống | 400 | 3/3 | 32 |
| 04 | Validation điện thoại sai | 400 | 2/2 | 22 |
| 05 | Tài nguyên không tồn tại | 404 | 2/2 | 11 |
| 06 | Phân trang page=0 size=2 | 200 | 3/3 | 7 |
| 07 | Lọc FEMALE | 200 | 2/2 | 7 |
| 08 | Sắp xếp fullName asc | 200 | 2/2 | 8 |
| 09 | Tìm kiếm kết hợp lọc | 200 | 2/2 | 7 |
| 10 | PUT cập nhật toàn bộ | 200 | 2/2 | 11 |
| 11 | PATCH cập nhật một phần | 200 | 2/2 | 16 |
| 12 | DELETE vận động viên | 204 | 1/1 | 8 |
| 13 | GET sau khi xóa | 404 | 1/1 | 8 |

Mã 400/404 là kết quả kỳ vọng của các ca kiểm thử âm. Bản ghi CSV là số liệu chép lại từ ảnh Runner, không phải tệp xuất tự động từ Postman. Không dùng kết quả kỳ vọng thay cho thực nghiệm.

- [Bảng kết quả CSV](ket-qua-postman.csv)
- [Báo cáo TH3](../bao-cao-th3.md)
- [Postman Collection](../../postman/TH3.postman_collection.json)

- [Báo cáo Word](../Bao_cao_TH3.docx) · [Báo cáo PDF](../Bao_cao_TH3.pdf)

## 6 ảnh minh chứng thực tế

### Hình 1. Maven BUILD SUCCESS

![Maven BUILD SUCCESS](01-build-success.jpg)

### Hình 2. Athlete Service khởi động

![Athlete Service khởi động](02-athlete-startup.jpg)

### Hình 3. Swagger UI

![Swagger UI](03-swagger.jpg)

### Hình 4. Runner: CRUD và validation

![Runner: CRUD và validation](04-postman-crud-validation.jpg)

### Hình 5. Runner: 404, phân trang, lọc, sắp xếp

![Runner: 404, phân trang, lọc, sắp xếp](05-postman-query.jpg)

### Hình 6. Runner: tìm kiếm, PUT/PATCH/DELETE

![Runner: tìm kiếm, PUT/PATCH/DELETE](06-postman-update-delete.jpg)
