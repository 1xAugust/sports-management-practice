# Bài thực hành 1 – Athlete Service

Dịch vụ RESTful quản lý vận động viên, sử dụng Java 17, Spring Boot, Maven và dữ liệu trong bộ nhớ (List<Athlete>). Dữ liệu mất khi khởi động lại ứng dụng.

## Chạy chương trình

```powershell
cd athlete-service
mvn clean package
mvn spring-boot:run
```

Địa chỉ: http://localhost:8086.

## API

| Method | Endpoint | Chức năng |
|---|---|---|
| GET | /api/athletes/hello | Kiểm tra dịch vụ |
| GET | /api/athletes/info | Thông tin dịch vụ |
| GET | /api/athletes | Danh sách |
| GET | /api/athletes/{id} | Chi tiết |
| POST | /api/athletes | Thêm vận động viên |
| PUT | /api/athletes/{id} | Cập nhật |
| DELETE | /api/athletes/{id} | Xóa |
| GET | /api/athletes/statistics | Thống kê |

## Kiểm thử

Import postman/TH1.postman_collection.json vào Postman và chạy theo thứ tự; hoặc chạy python scripts/kiem_thu.py từ thư mục gốc khi dịch vụ đang hoạt động. Hồ sơ kiểm thử trước đó ghi nhận 11/11 ca khớp mã HTTP mong đợi. Báo cáo và ảnh chứa thông tin cá nhân được nộp riêng, không đăng công khai.

## Nguồn tham khảo

Đề TH1 và [Sports Management System của nhóm](https://github.com/vunghia54/sports-management-system). Phiên bản TH1 được tái dựng theo phạm vi bài thực hành với hỗ trợ AI, không phải commit lịch sử gốc.
