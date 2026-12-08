# BÁO CÁO BÀI THỰC HÀNH SỐ 3
## Thiết kế và xây dựng RESTful API nâng cao – Athlete Service

**Học phần:** Phát triển phần mềm hướng dịch vụ  
**Đề tài:** Hệ thống quản lý thi đấu thể thao (Sports Management System)  
**Phạm vi:** Nâng cấp Athlete Service kế thừa từ Bài thực hành 1 và 2  
**Repository:** [sports-management-practice](https://github.com/1xAugust/sports-management-practice/tree/th3)

---

## 1. Mục tiêu thực hiện

Bài thực hành số 3 tập trung nâng cấp REST API của Athlete Service từ mức CRUD cơ bản lên mức RESTful API nâng cao. Các chức năng được triển khai gồm:

- Kiểm tra dữ liệu đầu vào bằng Bean Validation.
- Chuẩn hóa phản hồi lỗi và mã trạng thái HTTP.
- Tìm kiếm, lọc, sắp xếp và phân trang danh sách vận động viên.
- Phân biệt thao tác cập nhật toàn bộ bằng PUT và cập nhật một phần bằng PATCH.
- Quản lý phiên bản API bằng tiền tố `/api/v1`.
- Công bố tài liệu API bằng OpenAPI/Swagger.
- Kiểm thử các luồng chính và các trường hợp dữ liệu không hợp lệ.

## 2. Kế thừa từ các bài thực hành trước

Dự án tiếp tục sử dụng đề tài Hệ thống quản lý thi đấu thể thao của Nhóm 12, không tạo một hệ thống độc lập khác.

| Bài thực hành | Nội dung được kế thừa |
|---|---|
| TH1 | Athlete Service và các thao tác quản lý hồ sơ vận động viên |
| TH2 | Mô hình các dịch vụ trong hệ thống, gồm Tournament Service, Match Service, Express Consumer và Notification Service; giữ nguyên phạm vi giao tiếp đã triển khai |
| TH3 | Nâng cấp REST API của Athlete Service, không thay đổi nghiệp vụ giao tiếp của các service thuộc TH2 |

Athlete Service tiếp tục quản lý các thuộc tính nghiệp vụ của vận động viên: mã định danh, họ tên, ngày sinh, giới tính, số giấy tờ, số điện thoại, email, quốc tịch, ảnh đại diện và tình trạng sức khỏe.

## 3. Kiến trúc xử lý API

Trong phạm vi TH3, dữ liệu vận động viên được lưu trong danh sách ở bộ nhớ để tập trung vào thiết kế REST API. Luồng xử lý:

```text
Postman / HTTP Client
        |
        | HTTP + JSON
        v
AthleteController
        |
        | gọi nghiệp vụ
        v
AthleteService
        |
        | thao tác danh sách Athlete
        v
PageResponse / Athlete
        |
        | JSON Response + HTTP Status
        v
Postman / HTTP Client
```

Controller tiếp nhận request và trả response; Service xử lý nghiệp vụ; Model mô tả dữ liệu; PageResponse đóng gói danh sách và thông tin phân trang. GlobalExceptionHandler chịu trách nhiệm chuyển các ngoại lệ thành phản hồi lỗi thống nhất.

## 4. Thiết kế REST API

Các endpoint sử dụng tài nguyên số nhiều và phiên bản URI `/api/v1`.

| HTTP Method | Endpoint | Chức năng | Kết quả thành công |
|---|---|---|---:|
| GET | `/api/v1/athletes` | Lấy danh sách, tìm kiếm, lọc, sắp xếp và phân trang | 200 |
| GET | `/api/v1/athletes/{id}` | Lấy chi tiết vận động viên | 200 |
| POST | `/api/v1/athletes` | Tạo vận động viên mới | 201 |
| PUT | `/api/v1/athletes/{id}` | Thay thế toàn bộ thông tin | 200 |
| PATCH | `/api/v1/athletes/{id}` | Cập nhật một phần thông tin | 200 |
| DELETE | `/api/v1/athletes/{id}` | Xóa vận động viên | 204 |

### 4.1. Tìm kiếm và lọc

API danh sách hỗ trợ các tham số:

| Tham số | Ý nghĩa |
|---|---|
| `name` | Tìm theo họ tên |
| `keyword` | Tìm theo họ tên, số điện thoại hoặc email |
| `gender` | Lọc theo giới tính |
| `healthStatus` | Lọc theo tình trạng sức khỏe |

Các điều kiện có thể kết hợp trong cùng một request. Việc so sánh chuỗi tìm kiếm không phân biệt chữ hoa và chữ thường.

Ví dụ:

```http
GET /api/v1/athletes?name=Nguyen&gender=FEMALE
```

### 4.2. Sắp xếp

Tham số `sort` có dạng `field,direction`, trong đó direction nhận `asc` hoặc `desc`.

Các trường được cho phép gồm: `id`, `fullName`, `dateOfBirth`, `gender`, `phone`, `nationality`, `healthStatus`. Trường ngoài danh sách cho phép bị từ chối với HTTP 400. Cách làm này tránh việc client tùy ý truyền tên thuộc tính không được hỗ trợ.

Ví dụ:

```http
GET /api/v1/athletes?sort=fullName,asc
```

### 4.3. Phân trang

- `page`: chỉ số trang bắt đầu từ 0.
- `size`: số phần tử mỗi trang, giới hạn từ 1 đến 100.
- Response gồm `content`, `page`, `size`, `totalElements` và `totalPages`.

Ví dụ:

```http
GET /api/v1/athletes?page=0&size=5&sort=fullName,asc
```

## 5. Kiểm tra dữ liệu đầu vào (Validation)

Athlete Model sử dụng các annotation thuộc Jakarta Bean Validation:

| Trường | Quy tắc |
|---|---|
| `fullName` | Bắt buộc, độ dài từ 3 đến 100 ký tự |
| `dateOfBirth` | Bắt buộc, không được lớn hơn ngày hiện tại |
| `gender` | Bắt buộc, chỉ nhận MALE, FEMALE hoặc OTHER |
| `phone` | Bắt buộc, gồm đúng 10 chữ số |
| `email` | Nếu có nhập thì phải đúng định dạng email |

Controller sử dụng `@Valid` trước khi chuyển dữ liệu vào tầng Service. Khi dữ liệu vi phạm ràng buộc, hệ thống trả HTTP 400 và liệt kê lỗi theo từng trường.

## 6. Xử lý ngoại lệ và mã trạng thái HTTP

GlobalExceptionHandler tập trung xử lý lỗi thay vì để mỗi endpoint tự xây dựng response riêng.

| Mã HTTP | Trường hợp áp dụng |
|---|---|
| 200 OK | Truy vấn hoặc cập nhật thành công |
| 201 Created | Tạo vận động viên thành công |
| 204 No Content | Xóa vận động viên thành công |
| 400 Bad Request | Dữ liệu đầu vào, tham số tìm kiếm hoặc PATCH không hợp lệ |
| 404 Not Found | Không tìm thấy vận động viên theo ID |
| 500 Internal Server Error | Lỗi nội bộ không dự kiến |

Cấu trúc phản hồi lỗi gồm các trường:

```json
{
  "timestamp": "thời điểm phát sinh lỗi",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/athletes",
  "errors": {
    "fullName": "Họ tên vận động viên không được để trống"
  }
}
```

Ví dụ trên minh họa cấu trúc; nội dung và thời điểm cụ thể phụ thuộc request thực tế.

## 7. Phân biệt PUT và PATCH

| Tiêu chí | PUT | PATCH |
|---|---|---|
| Mục đích | Thay thế toàn bộ thông tin tài nguyên | Cập nhật một phần tài nguyên |
| Dữ liệu gửi lên | Cần gửi các trường bắt buộc của tài nguyên | Chỉ gửi các trường muốn thay đổi |
| Trường không gửi | Không được xem là giá trị cần giữ nguyên; biểu diễn tài nguyên được thay thế | Giữ nguyên giá trị hiện tại |
| Ví dụ | Thay toàn bộ hồ sơ vận động viên | Chỉ đổi số điện thoại hoặc tình trạng sức khỏe |

Với PATCH, hệ thống tạo bản sao dữ liệu hiện tại, áp dụng các trường được gửi lên, kiểm tra dữ liệu sau cập nhật và chỉ ghi lại khi toàn bộ dữ liệu hợp lệ. Vì vậy, request PATCH không hợp lệ không làm thay đổi hồ sơ hiện có.

## 8. Quản lý phiên bản API

Các endpoint được đặt dưới tiền tố `/api/v1`. Việc quản lý phiên bản trong URI giúp client nhận biết rõ phiên bản hợp đồng API đang sử dụng và tạo cơ sở để bổ sung phiên bản mới khi có thay đổi phá vỡ tương thích.

Ví dụ:

- Phiên bản hiện tại: `/api/v1/athletes`.
- Nếu sau này thay đổi lớn về cấu trúc request/response, có thể thiết kế phiên bản mới `/api/v2/athletes` mà không cần đổi hợp đồng v1 ngay lập tức.

## 9. Tài liệu hóa API bằng OpenAPI/Swagger

Dự án sử dụng Springdoc OpenAPI và cấu hình thông tin API trong OpenApiConfig.

Sau khi khởi động Athlete Service:

- Swagger UI: `http://localhost:8086/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8086/v3/api-docs`

Swagger UI hỗ trợ quan sát các endpoint, HTTP method, tham số và cấu trúc request/response. Có thể sử dụng giao diện này để thử request trực tiếp.

## 10. Kiểm thử

### 10.1. Build và kiểm thử tự động

Từ thư mục gốc repository:

```powershell
cd athlete-service
mvn clean verify
```

Bộ kiểm thử tích hợp được đặt tại:

`athlete-service/src/test/java/com/sports/management/athlete/AthleteApiIntegrationTest.java`

Các nhóm tình huống được kiểm tra:

1. Lấy danh sách và metadata phân trang.
2. Tìm kiếm kết hợp lọc, sắp xếp và phân trang.
3. Tham số page, size, sort không hợp lệ.
4. Validation nhiều trường trong request.
5. Lỗi 404 và cấu trúc phản hồi lỗi.
6. Tạo mới, truy vấn chi tiết, PUT và PATCH.
7. PATCH không hợp lệ không làm thay đổi dữ liệu.
8. Xóa tài nguyên và truy vấn lại sau khi xóa.
9. Endpoint OpenAPI JSON.

Repository có workflow GitHub Actions tại `.github/workflows/th3-ci.yml` để tự động chạy lệnh `mvn clean verify` khi có thay đổi trên nhánh th3. Trạng thái đạt/không đạt cần căn cứ vào kết quả chạy thực tế của workflow.

### 10.2. Kiểm thử bằng Postman

Import collection:

`postman/TH3.postman_collection.json`

Base URL mặc định:

`http://localhost:8086`

Collection gồm 13 request, bao gồm CRUD, validation, 404, tìm kiếm, lọc, sắp xếp, phân trang và kiểm tra PUT/PATCH. Kết quả thực nghiệm ngày 08/12/2026 lúc 19:28:26: **13 request, 27/27 assertions PASS, 0 failed, 0 errors, 0 skipped**; thời lượng 6.276 giây, phản hồi trung bình 42 ms. Maven clean verify BUILD SUCCESS (16.508 giây), Athlete Service khởi động cổng 8086 trong 2.193 giây và Swagger hiển thị 9 thao tác API. [Chi tiết kết quả thực tế và 6 ảnh minh chứng](Minh_chung_TH3/README.md). Bản báo cáo đầy đủ: [Word](Bao_cao_TH3.docx) · [PDF](Bao_cao_TH3.pdf).

## 11. Hướng dẫn chạy chương trình

Yêu cầu: JDK 17 trở lên và Maven.

Mở terminal tại thư mục gốc repository:

```powershell
cd athlete-service
mvn clean package
mvn spring-boot:run
```

Athlete Service lắng nghe tại cổng 8086. Có thể kiểm tra nhanh:

```http
GET http://localhost:8086/api/v1/athletes
```

## 12. Giới hạn phạm vi

Trong TH3, dữ liệu được lưu trong bộ nhớ để tập trung vào REST API nâng cao. Khi khởi động lại ứng dụng, danh sách sẽ được khởi tạo lại từ dữ liệu mẫu. Kết nối cơ sở dữ liệu, JWT, API Gateway và Service Registry được để dành cho các bài thực hành tương ứng tiếp theo, không đưa vào phạm vi triển khai TH3.

## 13. Kết luận

Athlete Service đã được tổ chức theo hướng RESTful API có phiên bản, có kiểm tra dữ liệu đầu vào, phản hồi lỗi thống nhất và hỗ trợ các thao tác tìm kiếm, lọc, sắp xếp, phân trang. Việc bổ sung Swagger/OpenAPI giúp việc tra cứu và thử nghiệm API thuận tiện hơn. Các chức năng được xây dựng trên cùng đề tài Sports Management System của nhóm, bảo đảm tính kế thừa từ các bài thực hành trước.

**Nguồn tham khảo:** Đề bài thực hành của giảng viên và [mã nguồn Sports Management System của Nhóm 12](https://github.com/vunghia54/sports-management-system).

**Ghi nhận hỗ trợ:** Mã nguồn và tài liệu được rà soát, chỉnh sửa và hoàn thiện với sự hỗ trợ của AI; các kết quả kiểm thử chỉ được xác nhận khi có log hoặc báo cáo chạy thực tế.
