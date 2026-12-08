# TH5 – Yêu cầu bảo mật

Áp dụng tài liệu TH5 của giảng viên vào Sports Management System, Nhóm 12. Hai mô hình mẫu phòng khám và đặt vé được chuyển thành bảo vệ hồ sơ Athlete và đăng ký thi đấu; không xây lại hai hệ thống mẫu.

Tài sản cần bảo vệ: (1) tài khoản, password hash, JWT, khóa ký; (2) hồ sơ vận động viên, định danh, điện thoại và sức khỏe; (3) lịch giải/trận và thao tác kết thúc trận; (4) quyền sở hữu đăng ký thi đấu và trạng thái xác nhận/hủy.

Vai trò theo dự án nhóm: ADMIN, ORGANIZER, REFEREE, USER. User chỉ đọc hồ sơ và đăng ký thuộc mình; owner lấy từ subject đã xác thực, không tin trường owner từ client. Organizer quản lý giải/trận và hồ sơ; referee chỉ được kết thúc trận được phân công, không đọc hồ sơ cá nhân; admin có quyền quản trị theo ma trận. GET giải/trận công khai. Không có đăng ký tài khoản công khai.

Auth Service 8083 quản lý auth_db 5437. Bốn DB riêng; BCrypt, RS256 2048 bit, exp 900s, issuer sports-auth, audience sports-api; inactive không nhận token. Private key chỉ Auth cần khi chạy; local fixture được ký offline. Không commit key/credential. HTTPS/mTLS cần cho production, HTTP localhost chỉ phục vụ lab. Không triển khai refresh token hay thu hồi JWT tức thời.

So sánh: Athlete có dữ liệu nhạy cảm như hồ sơ phòng khám; Registration tương tự booking, phải kiểm tra owner và trạng thái. Dùng dữ liệu giả lập. Nguồn: TH5.pdf và repo nhóm https://github.com/vunghia54/sports-management-system.
