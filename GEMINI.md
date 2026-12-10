# Quy Tắc Làm Việc Bắt Buộc — Cửu Tiêu Thập Tuyệt

Tài liệu này quy định các nguyên tắc bắt buộc cho **mọi lượt làm việc** trên dự án Android **Cửu Tiêu Thập Tuyệt**.

## Quy tắc 1 — Dự đoán thời gian ở dòng đầu tiên
Ở **dòng đầu tiên** của MỌI câu trả lời có chỉnh sửa mã nguồn, luôn phải ghi rõ theo đúng định dạng:

`Dự đoán thời gian hoàn thành: khoảng [X] phút/giây (mức độ phức tạp: Thấp/Trung bình/Cao)`

## Quy tắc 2 — An toàn 1 lượt & Biên dịch sạch 100%
- Trước khi chỉnh sửa mã nguồn, luôn ước lượng khối lượng thay đổi và độ rủi ro biên dịch.
- Nếu nhận thấy không thể hoàn thành trọn vẹn 100% yêu cầu và đảm bảo biên dịch sạch lỗi trong **MỘT lần trả lời duy nhất**, phải **DỪNG LẠI NGAY**, không sửa bất kỳ file nào, đồng thời báo cáo rõ lý do và đề xuất cách tách nhỏ thành từng bước biên dịch sạch.

## Quy tắc 3 — Quy chuẩn UI/UX Cửu Tiêu Thập Tuyệt
1. **Góc cạnh vuông vức tuyệt đối (`0.dp`)**: Toàn bộ card, nút bấm, khung viền, thanh tiến trình, chip và popup phải dùng `RectangleShape` / `0.dp` — tuyệt đối không bo tròn giao diện.
2. **Không cuộn dọc trên 5 Tab chính**: Toàn bộ 5 màn hình chính (`Tàng Kinh`, `Căn Cốt`, `Tiểu Viện`, `Linh Điền`, `Địa Đồ`) phải co giãn thông minh theo `BoxWithConstraints` để vừa khít 1 màn hình, tuyệt đối không gắn `verticalScroll` ở cấp độ tab chính (chỉ cho phép cuộn dọc bên trong Popup danh sách hoặc trang chi tiết chuyên sâu).
3. **Đóng Popup bằng chạm vùng tối bên ngoài**: Mọi Popup/Dialog đều đóng khi chạm vùng tối bên ngoài (hoặc nút Back hệ thống); không đặt nút `Đóng` hoặc nút `X` dư thừa.
4. **Banner thông báo nổi (Toast) duy nhất**: Giữ đúng 1 banner thông báo nổi cố định ở mép trên màn hình, không chồng lấn thông báo hoặc làm xô lệch bố cục bên dưới.
