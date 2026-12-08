# Sports Management Practice – TH1 đến TH3

Học phần **Phát triển phần mềm hướng dịch vụ** – Đề tài **Hệ thống quản lý thi đấu thể thao (Sports Management System)**.

Repository thực hành được tổ chức theo từng nhánh để theo dõi tiến độ và giữ lại kết quả của các bài trước:

| Nhánh | Bài thực hành | Nội dung |
|---|---|---|
| [th1](https://github.com/1xAugust/sports-management-practice/tree/th1) | TH1 | Athlete Service – REST API và CRUD cơ bản |
| [th2](https://github.com/1xAugust/sports-management-practice/tree/th2) | TH2 | Giao tiếp REST giữa các dịch vụ, Express Consumer, xử lý lỗi và RabbitMQ |
| [th3](https://github.com/1xAugust/sports-management-practice/tree/th3) | TH3 | RESTful API nâng cao cho Athlete Service: validation, error handling, search, filter, sort, pagination, PUT/PATCH và OpenAPI |

Nguồn tham khảo nghiệp vụ và cấu trúc: [Sports Management System của Nhóm 12](https://github.com/vunghia54/sports-management-system). Các bài thực hành được điều chỉnh theo phạm vi của đề bài, trên cùng đề tài quản lý thi đấu thể thao.

---

## TH3 – Thiết kế và xây dựng RESTful API nâng cao

### 1. Phạm vi triển khai

TH3 tiếp tục sử dụng **Athlete Service** kế thừa từ TH1, nâng cấp API theo phiên bản URI /api/v1/athletes. Dữ liệu mẫu gồm 5 vận động viên được nạp trong bộ nhớ để hỗ trợ kiểm thử tìm kiếm, lọc, sắp xếp và phân trang.

### 2. Khởi động Athlete Service

Yêu cầu: JDK 17 trở lên và Maven.

    cd athlete-service
    mvn clean package
    mvn spring-boot:run

Athlete Service chạy tại:

- Base URL: http://localhost:8086
- Swagger UI: http://localhost:8086/swagger-ui.html
- OpenAPI JSON: http://localhost:8086/v3/api-docs

### 3. API chính

| Method | Endpoint | Chức năng | HTTP thành công |
|---|---|---|---:|
| GET | /api/v1/athletes | Danh sách, tìm kiếm, lọc, sắp xếp, phân trang | 200 |
| GET | /api/v1/athletes/{id} | Chi tiết vận động viên | 200 |
| POST | /api/v1/athletes | Tạo vận động viên | 201 |
| PUT | /api/v1/athletes/{id} | Thay thế toàn bộ tài nguyên | 200 |
| PATCH | /api/v1/athletes/{id} | Cập nhật một phần tài nguyên | 200 |
| DELETE | /api/v1/athletes/{id} | Xóa vận động viên | 204 |

### 4. Tìm kiếm, lọc, sắp xếp và phân trang

Các tham số của GET /api/v1/athletes:

| Tham số | Ý nghĩa | Ví dụ |
|---|---|---|
| name | Tìm theo họ tên | name=Nguyen |
| keyword | Tìm theo họ tên, số điện thoại hoặc email | keyword=0901 |
| gender | Lọc giới tính | gender=FEMALE |
| healthStatus | Lọc trạng thái sức khỏe | healthStatus=QUALIFIED |
| page | Số trang, bắt đầu từ 0 | page=0 |
| size | Số phần tử/trang, từ 1 đến 100 | size=5 |
| sort | Trường và chiều sắp xếp | sort=fullName,asc |

Ví dụ kết hợp:

    GET http://localhost:8086/api/v1/athletes?name=Nguyen&gender=FEMALE&page=0&size=5&sort=fullName,asc

Response phân trang có các trường content, page, size, totalElements, totalPages.

### 5. Quy tắc validation

- fullName: bắt buộc, từ 3 đến 100 ký tự.
- dateOfBirth: bắt buộc, không được lớn hơn ngày hiện tại.
- gender: chỉ nhận MALE, FEMALE hoặc OTHER.
- phone: bắt buộc, đúng 10 chữ số.
- email: nếu có nhập thì phải đúng định dạng email.

Các lỗi được trả về theo cấu trúc thống nhất gồm timestamp, status, error, message, path và errors khi có lỗi validation.

### 6. Kiểm thử bằng Postman

Import file postman/TH3.postman_collection.json. Collection gồm 13 request:

1. Lấy danh sách vận động viên.
2. Tạo vận động viên hợp lệ.
3. Validation họ tên để trống.
4. Validation số điện thoại sai.
5. Tài nguyên không tồn tại.
6. Phân trang.
7. Lọc theo giới tính.
8. Sắp xếp họ tên tăng dần.
9. Tìm kiếm kết hợp lọc.
10. PUT cập nhật toàn bộ.
11. PATCH cập nhật một phần.
12. DELETE vận động viên.
13. Kiểm tra tài nguyên sau khi xóa.

Kết quả Postman thực tế ngày 08/12/2026: **13 request, 27/27 assertions PASS, 0 failed, 0 errors**. Maven BUILD SUCCESS, Swagger hoạt động. [Minh chứng và bảng kết quả](docs/Minh_chung_TH3/README.md).

### 7. Kiểm thử tự động và báo cáo

- Báo cáo TH3: [Word](docs/Bao_cao_TH3.docx) · [PDF](docs/Bao_cao_TH3.pdf) · [Markdown](docs/bao-cao-th3.md).
- [6 ảnh minh chứng thực tế và bảng kết quả](docs/Minh_chung_TH3/README.md).
- Kiểm thử tích hợp: `athlete-service/src/test/java/com/sports/management/athlete/AthleteApiIntegrationTest.java`.
- Chạy kiểm thử: `cd athlete-service` rồi `mvn clean verify`.
- GitHub Actions tự động build và kiểm thử trên nhánh `th3`. Run #1 ngày 08/12/2026 đã thành công: 1 test, 0 failures, 0 errors. [Xem kết quả workflow](https://github.com/1xAugust/sports-management-practice/actions/runs/47991638174).

### 8. Lưu ý

- Dữ liệu TH3 hiện được lưu trong bộ nhớ; khởi động lại service sẽ nạp lại 5 dữ liệu mẫu và xóa các thay đổi phát sinh trong phiên chạy trước.
- Database, JWT, Eureka và API Gateway không được bổ sung vào phạm vi TH3 này để tránh trộn nội dung của các bài thực hành khác.
- Báo cáo TH3 chỉ ghi nhận kết quả thực tế sau khi chạy kiểm thử, không dùng kết quả kỳ vọng thay cho minh chứng.

---

## TH2 – Kết quả đã xác nhận

Báo cáo TH2 và kết quả kiểm thử được lưu tại [docs/bao-cao-th2.md](docs/bao-cao-th2.md). Ngày 08/12/2026, bốn nhóm Postman đạt tổng cộng **25/25 assertions PASS**: Normal 14/14, Provider stopped 3/3, Recovery 2/2 và Messaging 6/6.

## Nguồn tham khảo và hỗ trợ

- Đề bài thực hành của giảng viên.
- [Sports Management System – Nhóm 12](https://github.com/vunghia54/sports-management-system).

Mã nguồn được xây dựng và điều chỉnh dựa trên cấu trúc, nghiệp vụ của dự án nhóm, với sự hỗ trợ của AI trong quá trình triển khai, rà soát và hoàn thiện tài liệu.
