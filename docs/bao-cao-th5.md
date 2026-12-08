# Báo cáo bài thực hành 5 – Dịch vụ xác thực và bảo mật

Đề tài: Hệ thống quản lý thi đấu thể thao, nhóm 12. Thực nghiệm 08/12/2026 trên nhánh th5 (commit adefc68). Áp dụng TH5 của giảng viên vào đề tài nhóm, không xây riêng hệ thống phòng khám/đặt vé.

## Thiết kế

- Auth Service 8083/auth_db 5437: đăng nhập, BCrypt, JWT RS256 (RSA 2048 bit), TTL 900s, issuer sports-auth, audience sports-api. Private key sinh local và không commit.
- Athlete 8086/athlete_db 5433: bảo vệ hồ sơ, RBAC, owner từ subject JWT, USER không tự duyệt sức khỏe.
- Tournament 8081/tournament_db 5434: tra cứu công khai, tổ chức giải và đăng ký. Owner từ JWT, trạng thái PENDING → CONFIRMED hoặc CANCELLED, FK nội bộ và optimistic locking.
- Match 8082/match_db 5435: phân quyền tạo/xóa/kết thúc trận, xác minh giải qua REST nội bộ với X-Service-Key riêng; không dùng JWT người dùng thay cho credential máy.
- Ma trận quyền và sơ đồ tại [security-design](../security-design).

## Thực nghiệm

| Nhóm | Requests | Assertions | Thời gian |
|---|---:|---:|---:|
| A Authentication | 12 | 20/20 PASS | 7.293 s |
| B Athlete privacy | 11 | 17/17 PASS | 5.380 s |
| C Tournament and registration | 17 | 23/23 PASS | 7.183 s |
| D Service integration | 7 | 8/8 PASS | 4.322 s |
| Tổng | 47 | 68/68 PASS | 24.178 s |

0 failures/errors/skipped. Các HTTP 400, 401, 403, 409 là kết quả mong đợi của ca âm. Kết quả theo từng request được đối chiếu từ assertion HTTP và tổng kết Runner; không phải mọi request có ảnh riêng. Xem [bảng kết quả đầy đủ](../security-design/test-results.md).

SQL: 6 tài khoản (5 active, 1 inactive), hash BCrypt 60 ký tự, prefix $2a$10$; Athlete id1 user01 QUALIFIED, id2 user02 PENDING_REVIEW; Registration id1 user01 CONFIRMED, id2 user02 CANCELLED. Giải TH5 Security Cup tại My Dinh Stadium, OPEN. Hai bảng matches và match_audits đều 0 row sau xóa. Bốn database Healthy.

[CI run 48088868185](https://github.com/1xAugust/sports-management-practice/actions/runs/48088868185): 4/4 jobs thành công trong 48s, 4 artifacts; 8 cảnh báo deprecation.

## Đánh giá

Đáp ứng phạm vi bài tập lớn TH5: phân tích tài sản, ma trận quyền, đăng nhập BCrypt/JWT, bảo vệ API, RBAC + ownership, kiểm thử truy cập trái phép, giải thích bảo mật liên dịch vụ. Không tự chấm điểm thay giảng viên.

Giới hạn: demo localhost, chưa có OAuth2/OIDC đầy đủ, TLS/mTLS, refresh/revoke JWT, rate limit, rotation, kiểm thử tải, chống đăng ký trùng hoặc kiểm tra cửa sổ đăng ký. Chưa kiểm thử ca thành công riêng của trọng tài được phân công kết thúc trận. Không coi bộ test PASS là bảo đảm an toàn tuyệt đối.

[Word](Bao_cao_TH5.docx), [PDF](Bao_cao_TH5.pdf) và [26 ảnh minh chứng](Minh_chung_TH5/README.md) đã được lưu trên nhánh th5. Không đưa mật khẩu, khóa hoặc token vào Git.
