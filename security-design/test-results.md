# Bảng kiểm thử TH5

Thực nghiệm ngày 08/12/2026, commit adefc68: 47 HTTP requests, 68/68 assertions PASS, Failed=0, Errors=0, Skipped=0. Kết quả từng request được đối chiếu từ mã HTTP mong đợi trong collection và kết quả tổng hợp Runner của từng nhóm (không phải mọi request đều có ảnh riêng).

| Nhóm | Requests | Assertions PASS | Thời gian | Avg response |
|---|---:|---:|---:|---:|
| A | 12 | 20/20 | 7.293 s | 271 ms |
| B | 11 | 17/17 | 5.380 s | 154 ms |
| C | 17 | 23/23 | 7.183 s | 94 ms |
| D | 7 | 8/8 | 4.322 s | 275 ms |
| Tổng | 47 | 68/68 | 24.178 s | — |


| Nhóm | Request | Tài khoản/token | Mong đợi | Thực tế | Trạng thái |
|---|---|---|---:|---|---|
| A | Login user01 | user01 | 200 | 200 | PASS |
| A | Login user02 | user02 | 200 | 200 | PASS |
| A | Login organizer01 | organizer01 | 200 | 200 | PASS |
| A | Login referee01 | referee01 | 200 | 200 | PASS |
| A | Login admin01 | admin01 | 200 | 200 | PASS |
| A | Wrong password | user01 | 401 | 401 | PASS |
| A | Unknown user | unknown01 | 401 | 401 | PASS |
| A | Disabled account | disabled01 | 401 | 401 | PASS |
| A | Invalid login input | — | 400 | 400 | PASS |
| A | Missing token | — | 401 | 401 | PASS |
| A | Invalid token | Bearer invalid.jwt.token | 401 | 401 | PASS |
| A | Expired signed token | Bearer expiredToken | 401 | 401 | PASS |
| B | Create own profile; ignore spoofed owner and health status | Bearer user01Token | 201 | 201 | PASS |
| B | Create second profile | Bearer user02Token | 201 | 201 | PASS |
| B | Owner reads own profile | Bearer user01Token | 200 | 200 | PASS |
| B | IDOR: user01 reads user02 | Bearer user01Token | 403 | 403 | PASS |
| B | User cannot list personal records | Bearer user01Token | 403 | 403 | PASS |
| B | Referee cannot read private athlete record | Bearer refereeToken | 403 | 403 | PASS |
| B | Organizer reads profile | Bearer organizerToken | 200 | 200 | PASS |
| B | User cannot alter health status | Bearer user01Token | 403 | 403 | PASS |
| B | Organizer approves health status | Bearer organizerToken | 200 | 200 | PASS |
| B | Invalid athlete payload | Bearer user01Token | 400 | 400 | PASS |
| B | Admin lists athletes | Bearer adminToken | 200 | 200 | PASS |
| C | Public tournament catalog | — | 200 | 200 | PASS |
| C | User cannot create tournament | Bearer user01Token | 403 | 403 | PASS |
| C | Organizer creates tournament | Bearer organizerToken | 201 | 201 | PASS |
| C | Guest cannot register | — | 401 | 401 | PASS |
| C | User01 registers; ignores spoofed owner | Bearer user01Token | 201 | 201 | PASS |
| C | User02 registers | Bearer user02Token | 201 | 201 | PASS |
| C | Own registration | Bearer user01Token | 200 | 200 | PASS |
| C | IDOR read other registration | Bearer user01Token | 403 | 403 | PASS |
| C | IDOR cancel other registration | Bearer user01Token | 403 | 403 | PASS |
| C | User cannot update tournament | Bearer user01Token | 403 | 403 | PASS |
| C | Organizer updates tournament | Bearer organizerToken | 200 | 200 | PASS |
| C | User cannot confirm registration | Bearer user01Token | 403 | 403 | PASS |
| C | Organizer confirms registration | Bearer organizerToken | 200 | 200 | PASS |
| C | Owner cannot cancel confirmed registration | Bearer user01Token | 409 | 409 | PASS |
| C | Owner cancels pending registration | Bearer user02Token | 204 | 204 | PASS |
| C | Verify cancellation | Bearer user02Token | 200 | 200 | PASS |
| C | Invalid registration request | Bearer user01Token | 400 | 400 | PASS |
| D | Internal API without service credential | — | 401 | 401 | PASS |
| D | User JWT not accepted as service credential | Bearer user01Token | 401 | 401 | PASS |
| D | User cannot create match | Bearer user01Token | 403 | 403 | PASS |
| D | Organizer creates match; internal service call | Bearer organizerToken | 201 | 201 | PASS |
| D | Public match schedule | — | 200 | 200 | PASS |
| D | Unassigned referee cannot finish match | Bearer refereeToken | 403 | 403 | PASS |
| D | Admin deletes match | Bearer adminToken | 204 | 204 | PASS |

## Đối chiếu PostgreSQL và CI

- users: 6 tài khoản, 5 active, 1 inactive; BCrypt prefix `$2a$10$`, hash 60 ký tự.
- athletes: id=1 user01 QUALIFIED; id=2 user02 PENDING_REVIEW.
- registrations: id=1 user01 CONFIRMED; id=2 user02 CANCELLED; cùng tournament_id=1, FK nội bộ tới tournaments.
- tournaments: TH5 Security Cup, My Dinh Stadium, OPEN.
- matches và match_audits: 0 bản ghi sau khi ADMIN xóa trận.
- 4/4 container Healthy.
- [CI run #2](https://github.com/1xAugust/sports-management-practice/actions/runs/48088868185): 4/4 jobs thành công, 48 giây, 4 artifacts, 8 cảnh báo deprecation (không phải lỗi test).
