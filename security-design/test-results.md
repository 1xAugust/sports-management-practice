# Bảng kiểm thử TH5

Chưa có kết quả Postman thực nghiệm; HTTP dưới đây là kỳ vọng. Cập nhật kết quả sau khi chạy.

| Nhóm | Request | Tài khoản/token | Mong đợi | Thực tế | Trạng thái |
|---|---|---|---:|---|---|
| A | Login user01 | user01 | 200 | — | Chưa chạy |
| A | Login user02 | user02 | 200 | — | Chưa chạy |
| A | Login organizer01 | organizer01 | 200 | — | Chưa chạy |
| A | Login referee01 | referee01 | 200 | — | Chưa chạy |
| A | Login admin01 | admin01 | 200 | — | Chưa chạy |
| A | Wrong password | — | 401 | — | Chưa chạy |
| A | Unknown user | — | 401 | — | Chưa chạy |
| A | Disabled account | — | 401 | — | Chưa chạy |
| A | Invalid login input | — | 400 | — | Chưa chạy |
| A | Missing token | — | 401 | — | Chưa chạy |
| A | Invalid token | Bearer invalid.jwt.token | 401 | — | Chưa chạy |
| A | Expired signed token | Bearer expiredToken | 401 | — | Chưa chạy |
| B | Create own profile; ignore spoofed owner and health status | Bearer user01Token | 201 | — | Chưa chạy |
| B | Create second profile | Bearer user02Token | 201 | — | Chưa chạy |
| B | Owner reads own profile | Bearer user01Token | 200 | — | Chưa chạy |
| B | IDOR: user01 reads user02 | Bearer user01Token | 403 | — | Chưa chạy |
| B | User cannot list personal records | Bearer user01Token | 403 | — | Chưa chạy |
| B | Referee cannot read private athlete record | Bearer refereeToken | 403 | — | Chưa chạy |
| B | Organizer reads profile | Bearer organizerToken | 200 | — | Chưa chạy |
| B | User cannot alter health status | Bearer user01Token | 403 | — | Chưa chạy |
| B | Organizer approves health status | Bearer organizerToken | 200 | — | Chưa chạy |
| B | Invalid athlete payload | Bearer user01Token | 400 | — | Chưa chạy |
| B | Admin lists athletes | Bearer adminToken | 200 | — | Chưa chạy |
| C | Public tournament catalog | — | 200 | — | Chưa chạy |
| C | User cannot create tournament | Bearer user01Token | 403 | — | Chưa chạy |
| C | Organizer creates tournament | Bearer organizerToken | 201 | — | Chưa chạy |
| C | Guest cannot register | — | 401 | — | Chưa chạy |
| C | User01 registers; ignores spoofed owner | Bearer user01Token | 201 | — | Chưa chạy |
| C | User02 registers | Bearer user02Token | 201 | — | Chưa chạy |
| C | Own registration | Bearer user01Token | 200 | — | Chưa chạy |
| C | IDOR read other registration | Bearer user01Token | 403 | — | Chưa chạy |
| C | IDOR cancel other registration | Bearer user01Token | 403 | — | Chưa chạy |
| C | User cannot update tournament | Bearer user01Token | 403 | — | Chưa chạy |
| C | Organizer updates tournament | Bearer organizerToken | 200 | — | Chưa chạy |
| C | User cannot confirm registration | Bearer user01Token | 403 | — | Chưa chạy |
| C | Organizer confirms registration | Bearer organizerToken | 200 | — | Chưa chạy |
| C | Owner cannot cancel confirmed registration | Bearer user01Token | 409 | — | Chưa chạy |
| C | Owner cancels pending registration | Bearer user02Token | 204 | — | Chưa chạy |
| C | Verify cancellation | Bearer user02Token | 200 | — | Chưa chạy |
| C | Invalid registration request | Bearer user01Token | 400 | — | Chưa chạy |
| D | Internal API without service credential | — | 401 | — | Chưa chạy |
| D | User JWT not accepted as service credential | Bearer user01Token | 401 | — | Chưa chạy |
| D | User cannot create match | Bearer user01Token | 403 | — | Chưa chạy |
| D | Organizer creates match; internal service call | Bearer organizerToken | 201 | — | Chưa chạy |
| D | Public match schedule | — | 200 | — | Chưa chạy |
| D | Unassigned referee cannot finish match | Bearer refereeToken | 403 | — | Chưa chạy |
| D | Admin deletes match | Bearer adminToken | 204 | — | Chưa chạy |
