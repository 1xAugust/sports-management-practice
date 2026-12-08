# Minh chứng thực nghiệm TH2

**Đề tài:** Hệ thống quản lý thi đấu thể thao – Nhóm 12  
**Ngày thực nghiệm:** 08/12/2026 (giờ Việt Nam)  
**Bộ kiểm thử:** [TH2 – Service Communication](../../postman/TH2.postman_collection.json)

## Kết quả Postman thực tế

| Nhóm | Request | Assertions PASS | FAIL | Thời điểm bắt đầu | Thời lượng | Phản hồi trung bình |
|---|---:|---:|---:|---|---|---:|
| Normal | 11 | 14/14 | 0 | 10:12:38 | 15.718 s | 790 ms |
| Provider stopped | 2 | 3/3 | 0 | 10:17:33 | 1.038 s | 273 ms |
| Recovery | 1 | 2/2 | 0 | 10:20:12 | 0.985 s | 576 ms |
| Messaging | 3 | 6/6 | 0 | 10:56:17 | 3.332 s | 703 ms |
| **Tổng cộng** | **17** | **25/25** | **0** | | | |

Nguồn: ảnh Postman Runner do sinh viên cung cấp và phụ lục ảnh của báo cáo Word TH2. Bảng này là bản chép lại kết quả quan sát, không phải tệp xuất tự động từ Postman. Bốn lần chạy được thực hiện riêng theo điều kiện từng kịch bản. HTTP 503 và 504 là kết quả kỳ vọng của các bài kiểm tra lỗi, không phải assertion thất bại.

- [Bảng kết quả CSV](ket-qua-postman.csv)
- [Báo cáo TH2 và chi tiết 17 request](../bao-cao-th2.md)

## Ảnh minh chứng

Ảnh thực nghiệm đã được lưu trong phụ lục báo cáo Word. Các ảnh được tách ra thành tám tệp JPG để bổ sung vào thư mục này; tại thời điểm cập nhật README, các tệp ảnh chưa được đẩy lên GitHub.

| Tệp ảnh | Nội dung |
|---|---|
| 01-khoi-dong-tournament.jpg | Tournament Service khởi động cổng 8081 |
| 02-khoi-dong-match.jpg | Match Service khởi động cổng 8082 |
| 03-khoi-dong-express.jpg | Express Consumer cổng 8095 |
| 04-normal-14-pass.jpg | Tổng hợp 14/14 assertions |
| 05-normal-chi-tiet.jpg | Kiểm tra lỗi và giao tiếp REST |
| 06-provider-stopped-3-pass.jpg | Hai consumer trả 503; retry/fallback |
| 07-recovery-2-pass.jpg | Tạo trận thành công sau khi khởi động lại Provider |
| 08-messaging-6-pass.jpg | Tạo trận, phát và nhận sự kiện thành công |

Không sử dụng ảnh minh họa thay cho kết quả thực nghiệm.
