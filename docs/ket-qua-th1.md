# Kết quả kiểm thử TH1

Bảng tổng hợp từ hồ sơ thực nghiệm đã có (không phải lượt chạy mới trên GitHub).

| Ca kiểm thử | HTTP mong đợi | HTTP ghi nhận |
|---|---:|---:|
| 01 Hello | 200 | 200 |
| 02 Info | 200 | 200 |
| 03 Danh sách | 200 | 200 |
| 04 Tạo VĐV | 201 | 201 |
| 05 Chi tiết | 200 | 200 |
| 06 Cập nhật | 200 | 200 |
| 07 Thống kê | 200 | 200 |
| 08 Dữ liệu lỗi | 400 | 400 |
| 09 Xóa | 204 | 204 |
| 10 GET sau khi xóa | 404 | 404 |
| 11 DELETE không tồn tại | 404 | 404 |

11/11 ca phù hợp mã HTTP mong đợi. Ca 08 và 09 được chạy lại để kiểm tra đúng tiền điều kiện. [Báo cáo Word](Bao_cao_TH1.docx) · [PDF](Bao_cao_TH1.pdf) · [Ảnh minh chứng](Minh_chung_TH1/README.md).
