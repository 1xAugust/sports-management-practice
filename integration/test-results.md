# TH6 – Test results

Chưa có kết quả Postman thực nghiệm. Các mã sau là kỳ vọng, cập nhật sau khi sinh viên chạy. CI riêng kiểm thử Provider và Consumer HTTP với stub.

| Nhóm | Request | HTTP kỳ vọng | Thực tế |
|---|---|---:|---|
| A | Login user01 | 200 | Chưa chạy |
| A | Login user02 | 200 | Chưa chạy |
| A | Login organizer01 | 200 | Chưa chạy |
| A | Create Eligible profile | 201 | Chưa chạy |
| A | Approve Eligible profile | 200 | Chưa chạy |
| A | Create Pending profile | 201 | Chưa chạy |
| A | Create Other owner profile | 201 | Chưa chạy |
| A | Create Recovery profile | 201 | Chưa chạy |
| A | Approve Recovery profile | 200 | Chưa chạy |
| A | Eligible profile provider | 200 | Chưa chạy |
| A | Pending profile provider | 200 | Chưa chạy |
| A | Guest provider rejected | 401 | Chưa chạy |
| A | Other owner provider rejected | 403 | Chưa chạy |
| A | Create open tournament | 201 | Chưa chạy |
| A | Create closed tournament | 201 | Chưa chạy |
| A | Create future registration tournament | 201 | Chưa chạy |
| B | Guest registration rejected | 401 | Chưa chạy |
| B | Missing athleteId | 400 | Chưa chạy |
| B | Missing idempotency key | 400 | Chưa chạy |
| B | Organizer cannot register as user | 403 | Chưa chạy |
| B | Successful integrated registration | 201 | Chưa chạy |
| B | Replay same key same payload | 200 | Chưa chạy |
| B | Same key different payload | 409 | Chưa chạy |
| B | Duplicate athlete with new key | 409 | Chưa chạy |
| B | Pending athlete rejected | 409 | Chưa chạy |
| B | Other owner rejected | 403 | Chưa chạy |
| B | Missing athlete | 404 | Chưa chạy |
| B | Missing tournament | 404 | Chưa chạy |
| B | Closed tournament | 409 | Chưa chạy |
| B | Registration window not started | 409 | Chưa chạy |
| B | Invalid provider response | 502 | Chưa chạy |
| B | Provider timeout | 504 | Chưa chạy |
| B | Read own integrated registration | 200 | Chưa chạy |
| B | Other user cannot read registration | 403 | Chưa chạy |
| B | Organizer confirms registration | 200 | Chưa chạy |
| C | Provider stopped; no registration written | 503 | Chưa chạy |
| D | Provider recovered eligibility | 200 | Chưa chạy |
| D | Retry same key after unavailable | 201 | Chưa chạy |
| D | Owner cancels pending registration | 204 | Chưa chạy |
| D | Read cancellation | 200 | Chưa chạy |
