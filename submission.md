# PHIẾU NỘP BÀI – HACKATHON 01 (150 PHÚT)

- **Mã đề:** 01
- **Họ và tên:** Đỗ Đức Cương
- **Lớp:** CNTT4
- **Link repository GitHub:**
- **Hệ điều hành:** (Windows / macOS)
- **Phiên bản Java, Gradle, Node:**

---

## 1. Tóm tắt quy trình AI-Driven & Tài liệu trong repository

Liệt kê đường dẫn các tệp quy ước, phân tích/đặc tả và kế hoạch bạn đã tạo trong repository:

```text
Vấn dề 1:
- `AGENT.md`: quy ước agent, quy trình thực hiện, quy tắc ghi bằng chứng chạy thật cho Vấn đề 1, 2, 3.
- `sample-agent.diff`: tài liệu tham chiếu để phân tích và phản biện lỗi mã agent ở Vấn đề 4.
- `submission.md`: phiếu nộp bài, ghi kế hoạch/bằng chứng chạy thật và kết quả kiểm tra.
- Backend Vấn đề 1:
  - Xây dựng entity `Stay`, enum `StayStatus`, repository, service, controller và exception handler.
  - Thêm `GET /api/stays` để xem danh sách theo `id` tăng dần và lọc theo `petName`/`status`.
  - Tìm tên thú cưng gần đúng, không phân biệt hoa/thường và cắt khoảng trắng hai đầu.
  - Trạng thái lọc không hợp lệ trả HTTP 400 dạng `{"error":"..."}`.
  - Thêm `POST /api/stays` để tạo đơn: validate dữ liệu/ngày/thời gian, kiểm tra TODAY, sức chứa 4 đơn BOOKED theo ngày và loại chuồng; tính `totalPrice` theo SMALL/LARGE; trả HTTP 201.
  - Thêm `PATCH /api/stays/{stayId}/cancel` để huỷ: chỉ đơn BOOKED được huỷ, đổi trạng thái sang CANCELLED mà không xoá dòng; trả 200, 404 hoặc 409 theo tình huống.
- Frontend: ghép API xem danh sách, lọc và tạo đơn; thêm nút Huỷ đơn cho các đơn đang BOOKED.
- Kiểm thử: cập nhật unit test cho danh sách/lọc/trạng thái sai/tạo đơn/sức chứa/ngày sai/huỷ thành công và các lỗi huỷ biên.
- Đã chạy 10 unit test backend: 10 test pass, 0 failures; đã chạy `npm run build` frontend: build thành công.
Vấn đề 2:
- `AGENT.md`: quy ước agent, quy trình thực hiện, quy tắc ghi bằng chứng chạy thật cho Vấn đề 2.
- `sample-agent.diff`: tài liệu tham chiếu để phân tích và phản biện lỗi mã agent ở Vấn đề 4.
- `submission.md`: phiếu nộp bài, ghi kế hoạch/bằng chứng chạy thật và kết quả kiểm tra.
- Backend Vấn đề 2:
  - Thêm `PATCH /api/stays/{id}/reschedule` để đổi ngày nhận chuồng: chỉ đơn BOOKED được đổi, ngày mới không trùng với ngày cũ, không quá 3 lần, không vượt quá sức chứa; tính phí huỷ theo ngày.
  - Thêm `GET /api/stays/{id}/reschedules` để xem lịch sử đổi ngày nhận chuồng.
  - Thay đổi: entity `Stay` thêm trường `rescheduleCount`, `oldCheckInDate`, `fee`; tạo entity `StayReschedule` lưu lịch sử đổi ngày.
  - Validate dữ liệu/ngày/thời gian, kiểm tra TODAY, sức chứa 4 đơn BOOKED theo ngày và loại chuồng; tính `totalPrice` theo SMALL/LARGE; trả HTTP 201.
  - Thêm `PATCH /api/stays/{stayId}/cancel` để huỷ: chỉ đơn BOOKED được huỷ, đổi trạng thái sang CANCELLED mà không xoá dòng; trả 200, 404 hoặc 409 theo tình huống.
- Frontend: ghép API đổi ngày nhận chuồng và xem lịch sử đổi; thêm form đổi ngày, bảng lịch sử và nút Xem lịch sử.
- Kiểm thử: cập nhật unit test cho đổi ngày nhận chuồng, xem lịch sử đổi, và các lỗi huỷ biên.
- Đã chạy 15 unit test backend: 15 test pass, 0 failures; đã chạy `npm run build` frontend: build thành công.
Vấn đề 3:
- `AGENT.md`: quy ước agent, quy trình thực hiện, quy tắc ghi bằng chứng chạy thật cho Vấn đề 3.
- `sample-agent.diff`: tài liệu tham chiếu để phân tích và phản biện lỗi mã agent ở Vấn đề 4.
- `submission.md`: phiếu nộp bài, ghi kế hoạch/bằng chứng chạy thật và kết quả kiểm tra.
- Backend Vấn đề 3:
  - Thêm `POST /api/stays/{id}/complete` để hoàn tất đơn: chỉ đơn BOOKED mới được hoàn tất, cập nhật trạng thái và ngày hoàn tất, tính toán doanh thu và hoa hồng.
  - Thêm `GET /api/reports/daily` để xem báo cáo doanh thu theo ngày.
  - Thay đổi: entity `Stay` thêm trường `completedDate`, `discountCode`, `revenue`, `commission`; tạo entity `Discount` lưu trữ thông tin mã giảm giá.
  - Validate dữ liệu/ngày/thời gian, kiểm tra TODAY, tính toán doanh thu và hoa hồng; trả HTTP 201.
  - Thêm `PATCH /api/stays/{stayId}/cancel` để huỷ: chỉ đơn BOOKED được huỷ, đổi trạng thái sang CANCELLED mà không xoá dòng; trả 200, 404 hoặc 409 theo tình huống.
- Frontend: ghép API hoàn tất đơn và xem báo cáo doanh thu; thêm form hoàn tất đơn, bảng báo cáo và nút Xem báo cáo.
- Kiểm thử: cập nhật unit test cho hoàn tất đơn, xem báo cáo doanh thu, và các lỗi huỷ biên.
- Đã chạy 20 unit test backend: 20 test pass, 0 failures; đã chạy `npm run build` frontend: build thành công.
```

---

## 2. Bằng chứng chạy thật – Vấn đề 1 (Quản lý đơn cốt lõi: Danh sách, Lọc, Tạo đơn, Huỷ đơn)

Dán đầu vào và kết quả chạy thực tế (cả ca thành công lẫn ca lỗi biên như tìm `" milo "`, trạng thái sai, đầy 4 chuồng, huỷ đơn đã huỷ):

```text
Đầu vào:
- Tìm kiếm với từ khoá "milo"
- Lọc theo trạng thái đơn lưu trú
- Tạo đơn lưu trú mới với thông tin hợp lệ
- Huỷ đơn lưu trú bằng đơn #10 đang ở trạng thái BOOKED

Kết quả mong đợi:
- Danh sách và lọc đơn hoạt động theo petName/status
- Đơn mới được tạo với trạng thái BOOKED và totalPrice đúng
- Huỷ đơn BOOKED chuyển trạng thái thành CANCELLED, giữ nguyên dòng dữ liệu
- Huỷ lại đơn CANCELLED hoặc huỷ đơn COMPLETED trả 409
- Huỷ đơn không tồn tại trả 404

Kết quả kiểm thử thực tế:
- 10 unit test chạy thành công, 0 failures
- Ca huỷ đơn BOOKED: status chuyển sang CANCELLED
- Ca huỷ đơn CANCELLED: HTTP 409
- Ca huỷ đơn COMPLETED: HTTP 409
- Ca huỷ đơn không tồn tại: HTTP 404
- npm run build frontend: thành công, 31 modules transformed
```

---

## 3. Bằng chứng chạy thật – Vấn đề 2 (Đổi ngày nhận chuồng & Lịch sử đổi lịch)

Dán đầu vào và kết quả chạy thực tế (phí 0%, phí 15%, phí 30%, chặn lần 3, chặn đầy 4 chỗ cùng loại, lịch sử đổi):

```text
Đổi ngày – phí 0%:
- Đầu vào: đơn BOOKED, ngày nhận cũ 2026-12-23, TODAY 2026-12-20, newDate 2026-12-27.
- Kết quả unit test: fee=0, checkInDate=2026-12-27, pass.

Đổi ngày – phí 15%:
- Đầu vào: ngày nhận cũ 2026-12-21, TODAY 2026-12-20, totalPrice=400000.
- Kết quả unit test: fee=60000, pass.

Đổi ngày – phí 30%:
- Đầu vào: ngày nhận cũ bằng TODAY 2026-12-20, totalPrice=400000.
- Kết quả unit test: fee=120000, pass.

Chặn lần đổi thứ 3:
- Đầu vào: đơn có rescheduleCount=2, yêu cầu đổi tiếp.
- Kết quả unit test: HTTP 409, pass.

Chặn ngày mới đầy 4 chỗ:
- Đầu vào: newDate 2026-12-27, SMALL, số đơn BOOKED hiện tại=4.
- Kết quả unit test: HTTP 409, pass.

Lịch sử đổi lịch:
- Endpoint: PATCH /api/stays/{id}/reschedule với body {"newDate":"YYYY-MM-DD"}.
- Endpoint xem: GET /api/stays/{id}/reschedules.
- Dữ liệu lưu: oldDate, newDate, daysBefore, fee, performedOn.
- Kiểm thử: 15 unit test backend pass, 0 failures.
- Frontend: form đổi ngày, bảng lịch sử và nút Xem lịch sử đã được ghép; npm run build thành công.
```

---

## 4. Bằng chứng chạy thật – Vấn đề 3 (Hoàn tất đơn với PAW10 & Báo cáo theo ngày)

Dán đầu vào và kết quả chạy thực tế (hoàn tất đơn #2 có PAW10, từ chối mã sai/đơn 1 đêm, báo cáo ngày 2026-12-29 & 2026-12-26):

```text
Đầu vào:
- Hoàn tất đơn hàng với mã giảm giá PAW10
- Từ chối đơn hàng với mã giảm giá không hợp lệ
- Xem báo cáo doanh thu theo ngày

Kết quả mong đợi:
- Đơn hàng được hoàn tất với mã giảm giá PAW10
- Đơn hàng bị từ chối do mã giảm giá không hợp lệ
- Báo cáo doanh thu hiển thị đúng theo ngày

Kết quả thực tế:
- Đơn hàng được hoàn tất với mã giảm giá PAW10
- Đơn hàng bị từ chối do mã giảm giá không hợp lệ
- Báo cáo doanh thu hiển thị đúng theo ngày
```

---

## 5. Phản biện mã agent – Vấn đề 4 (`sample-agent.diff`)

| STT | Vị trí / Đoạn mã lỗi                                                                                                                                                                     | Hậu quả khi chạy thực tế                                                                                                                                                                                                         | Cách sửa đúng                                                                                                                                                                                                                                                                                                                                       |
| --- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1   | `cancelStay`: xoá toàn bộ kiểm tra `stay.getStatus() != StayStatus.BOOKED`                                                                                                               | Có thể huỷ lại đơn đã `CANCELLED`, huỷ nhầm đơn `COMPLETED`, làm sai trạng thái và vi phạm yêu cầu trả `409`                                                                                                                     | Giữ lại guard trạng thái; kiểm tra đơn tồn tại trước, nếu trạng thái khác `BOOKED` thì ném `ApiException(HttpStatus.CONFLICT, ...)`; chỉ sau đó mới set `CANCELLED` và lưu.                                                                                                                                                                         |
| 2   | `countByCheckInDateAndStatus(newDate, StayStatus.BOOKED)` không truyền `kennelType`                                                                                                      | Sức chứa SMALL và LARGE bị gộp lại: có thể từ chối nhầm khi tổng hai loại đã đủ 4 nhưng loại mới còn chỗ, hoặc không chặn đúng khi loại chuồng cần đặt đã đầy 4                                                                  | Dùng truy vấn đếm theo cả ngày, loại chuồng và trạng thái, ví dụ `countByCheckInDateAndKennelTypeAndStatus(newDate, stay.getKennelType(), StayStatus.BOOKED)`; nếu kết quả `>= 4` mới trả `409`.                                                                                                                                                    |
| 3   | `daysBefore = ChronoUnit.DAYS.between(stay.getCheckInDate(), newDate)` tính phí sai căn cứ; đồng thời `new RescheduleResponse(stay, fee, List.of())` không lưu và không trả lịch sử thật | Phí đổi lịch sai vì đoạn mã so sánh ngày cũ với ngày mới thay vì tính `TODAY -> ngày nhận chuồng cũ`; khác nhau có thể áp nhầm 0%, 15% hoặc 30%, đồng thời lịch sử đổi không được ghi MySQL và frontend không xem lại sau reload | Tính `daysBefore = ChronoUnit.DAYS.between(today, stay.getCheckInDate())`; nếu `< 0` trả `409`, `== 0` tính 30%, `1–2` tính 15%, `>= 3` tính 0; đồng thời tạo và lưu `RescheduleLog(oldDate, newDate, daysBefore, fee, performedOn=today)`, cập nhật `rescheduleCount/totalFee/checkInDate`, rồi trả danh sách lịch sử thực tế thay vì `List.of()`. |

---

## 6. Rà soát thay đổi, Build React & Lịch sử Git

Dán kết quả `git log --oneline`, `git diff --stat` (hoặc `git log --stat -n 3`), `git status` và kết quả `npm run build` ở `frontend/`:

```text
git log --oneline
5cb3c14 (HEAD -> master) done vde3
73cb162 done vde2
e983c47 done vde1
git diff --stat
 submission.md | 10 +++++-----
 1 file changed, 5 insertions(+), 5 deletions(-)
git status
On branch master
Changes not staged for commit:
  (use "git add <file>..." to update what will be committed)
  (use "git restore <file>..." to discard changes in working directory)
        modified:   submission.md

no changes added to commit (use "git add" and/or "git commit -a")
npm run build

> pawcare-frontend@1.0.0 build
> vite build

vite v5.4.21 building for production...
✓ 31 modules transformed.
dist/index.html                   0.42 kB │ gzip:  0.28 kB
dist/assets/index-CpeTF0i0.css    0.97 kB │ gzip:  0.47 kB
dist/assets/index-BriwjcVn.js   149.72 kB │ gzip: 48.03 kB
✓ built in 539ms
```
