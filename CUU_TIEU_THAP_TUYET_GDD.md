# CỬU TIÊU THẬP TUYỆT — TÀI LIỆU THIẾT KẾ GỐC (GDD v2.0)

> **Vai trò tài liệu:** Đây là **tài liệu gốc duy nhất (Single Source of Truth)** cho mọi bước thiết kế dữ liệu, cân bằng công thức, kiến trúc trạng thái và giao diện của dự án **Cửu Tiêu Thập Tuyệt** từ phiên bản **v2.0** trở đi. Mọi thay đổi mã nguồn ở các bước lập trình tiếp theo phải tuân thủ nghiêm ngặt tài liệu này và `GEMINI.md`.

---

## 0. Quy Chuẩn Kỹ Thuật & UI/UX Bắt Buộc (`GEMINI.md`)

1. **Góc cạnh vuông vức tuyệt đối (`0.dp`)**: Toàn bộ card, nút bấm, khung viền, thanh tiến trình, chip, ô lưới và popup phải sử dụng `RectangleShape` / `0.dp` — tuyệt đối không bo tròn giao diện.
2. **Không cuộn dọc trên 5 Tab chính**: Toàn bộ 5 màn hình chính (`Tàng Kinh`, `Căn Cốt`, `Tiểu Viện`, `Linh Điền`, `Địa Đồ`) phải tự co giãn thông minh theo `BoxWithConstraints` để vừa khít 1 khung hình, tuyệt đối không gắn `verticalScroll` ở cấp độ tab chính (chỉ cho phép cuộn dọc bên trong Popup danh sách hoặc trang chi tiết chuyên sâu).
3. **Đóng Popup bằng chạm vùng tối bên ngoài**: Mọi Popup/Dialog đều đóng khi chạm vùng tối bên ngoài hoặc nhấn nút Back hệ thống; không đặt nút `Đóng` hoặc nút `X` dư thừa.
4. **Banner thông báo nổi (Toast) duy nhất**: Giữ đúng 1 banner thông báo nổi cố định ở mép trên màn hình, không chồng lấn thông báo hoặc làm xô lệch bố cục bên dưới.
5. **Độ chính xác kiểu dữ liệu**: Ngũ Đại Căn Cốt và Độ No sử dụng số thực `Double`, hiển thị chuẩn **1 chữ số thập phân** (hoặc rút gọn đơn vị lớn `Triệu` / `Tỷ` ở hậu kỳ theo quy chuẩn hiển thị).

---

## 1. Cảnh Giới & Ngũ Đại Căn Cốt

### 1.1. Thất Đại Cảnh Giới & Phân Trọng
Trò chơi có **7 Đại Cảnh Giới** tuần tự:
1. **Phàm Trần** (không chia 10 trọng; ngưỡng người bình thường = `1.0`, cực hạn Phàm Trần = `10.0`).
2. **Minh Kình** (Trọng 1 – Trọng 10)
3. **Ám Kình** (Trọng 1 – Trọng 10)
4. **Tông Sư** (Trọng 1 – Trọng 10)
5. **Đại Tông Sư** (Trọng 1 – Trọng 10)
6. **Hậu Thiên** (Trọng 1 – Trọng 10)
7. **Tiên Thiên** (Trọng 1 – Trọng 10)

Từ **Minh Kình** trở đi, mỗi đại cảnh giới chia thành **Thập Trọng**:
- **Trọng 1 – 3:** Sơ Kỳ
- **Trọng 4 – 6:** Trung Kỳ
- **Trọng 7 – 9:** Hậu Kỳ (**Cửu Cực** — mở điều kiện đột phá chuẩn lên đại cảnh giới kế tiếp)
- **Trọng 10:** Đỉnh Phong (**Thập Tuyệt**)

### 1.2. Ngũ Đại Căn Cốt & Khởi Tạo New Game
Ngũ Đại Căn Cốt gồm 5 chỉ số kiểu `Double`:
1. **Lực Đạo**
2. **Thể Phách**
3. **Thân Pháp**
4. **Ngộ Tính**
5. **Căn Cơ**

- **Khởi đầu New Game:** Random thẳng **1 lần duy nhất** cho cả 5 chỉ số trong khoảng `0.2 – 0.6` (làm tròn 1 chữ số thập phân hoặc lưu `Double` hiển thị 1 chữ số thập phân).
- **Mốc chuẩn Phàm Trần:**
  - Người bình thường: `1.0`
  - Cực hạn Phàm Trần: `10.0`

### 1.3. Bảng Trần Căn Cốt Từ Trọng 1 → Trọng 10
- **Quy luật bước nhảy theo Trọng (1 → 10):**
  `1x, 2x, 3x, 4.5x, 6x, 7.5x, 9.5x, 11.5x, 13.5x, 16.5x`
- **Quy luật chuyển tiếp Đại Cảnh Giới:**
  `Trọng 1 cảnh giới mới = 2 × Trọng 10 cảnh giới trước`

| Đại Cảnh Giới | Trọng 1 | Trọng 2 | Trọng 3 | Trọng 4 | Trọng 5 | Trọng 6 | Trọng 7 | Trọng 8 | Trọng 9 | Trọng 10 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| **Phàm Trần** | — | — | — | — | — | — | — | — | — | **10.0** (Cực hạn) |
| **Minh Kình** | 10 | 20 | 30 | 45 | 60 | 75 | 95 | 115 | 135 | 165 |
| **Ám Kình** | 330 | 660 | 990 | 1.485 | 1.980 | 2.475 | 3.135 | 3.795 | 4.455 | 5.445 |
| **Tông Sư** | 10.890 | 21.780 | 32.670 | 49.005 | 65.340 | 81.675 | 103.455 | 125.235 | 147.015 | 179.685 |
| **Đại Tông Sư** | 359.370 | 718.740 | 1.078.110 | 1.617.165 | 2.156.220 | 2.695.275 | 3.414.015 | 4.132.755 | 4.851.495 | 5.929.605 |
| **Hậu Thiên** | 11.859.210 (~11,86 Triệu) | 23.718.420 | 35.577.630 | 53.366.445 | 71.155.260 | 88.944.075 | 112.662.495 | 136.380.915 | 160.099.335 | 195.676.965 (~195,68 Triệu) |
| **Tiên Thiên** | 391.353.930 (~391,35 Triệu) | 782.707.860 | 1.174.061.790 | 1.761.092.685 | 2.348.123.580 | 2.935.154.475 | 3.717.862.335 | 4.500.570.195 | 5.283.278.055 | 6.457.339.845 (~6,46 Tỷ) |

---

## 2. Hệ Thống 5 Nghề Tại Thôn

- **Cơ cấu:** Có đúng **5 nghề** tương ứng 1-1 với **Ngũ Đại Căn Cốt**:
  - Nghề 1 ↔ **Lực Đạo**
  - Nghề 2 ↔ **Thân Pháp**
  - Nghề 3 ↔ **Thể Phách**
  - Nghề 4 ↔ **Ngộ Tính**
  - Nghề 5 ↔ **Căn Cơ**
- **Phần thưởng hoàn thành:** Chỉ thưởng duy nhất **3 thứ**:
  1. Tiền công
  2. Điểm Căn Cốt tương ứng
  3. EXP nghề
  - **Tuyệt đối không** rơi vật phẩm, hạt giống hay điểm danh vọng từ 5 nghề tại Thôn.
- **Tiến trình cấp nghề & tiến hóa theo Bậc Cảnh Giới:**
  - Mỗi **Bậc cảnh giới** có **10 cấp nghề** (Cấp 1 → Cấp 10).
  - **Ở Bậc Phàm Trần:**
    - Mốc EXP từng cấp: `10, 20, 30, 40, 50, 60, 70, 80, 90, 100 EXP`
    - Mỗi lần làm nhận `+1 EXP`
    - Chỉ số cộng thêm mỗi lần tăng tuyến tính theo cấp nghề: `+0.01` (Cấp 1) → `+0.10` (Cấp 10).
  - **Tiến hóa lên Bậc nghề tiếp theo:**
    - Điều kiện bắt buộc (đủ cả 2): Đạt **Cấp 10 nghề** của bậc hiện tại **VÀ** đã **Đột phá lên Đại Cảnh Giới mới**.
    - Khi tiến hóa sang bậc mới:
      - Mốc EXP cần thiết nhân **`x10`** so với bậc trước (ví dụ bậc 2: `100, 200, ..., 1.000 EXP`).
      - Lượng EXP nhận mỗi lần nhân **`x10`** tương ứng (`+10 EXP/lần` ở bậc 2, `+100 EXP/lần` ở bậc 3, v.v.).
      - Điểm Căn Cốt thưởng thêm được **scale theo trần cảnh giới mới** để đảm bảo tốc độ tăng trưởng đồng bộ với bảng trần Căn Cốt.

---

## 3. Độ No & Sinh Tồn

- **Chỉ số Độ No:** Giá trị `Double`, tối đa **`100.0`**, tối thiểu **`0.0`**.
- **Đơn vị thời gian:** `1 ngày game = 24 giây` thời gian thực.
- **Tốc độ hao hụt Độ No theo Đại Cảnh Giới:**
  - **Phàm Trần:** `-10.0 / ngày`
  - **Minh Kình:** `-9.0 / ngày` (-10% so với Phàm Trần)
  - **Ám Kình:** `-8.0 / ngày` (-20% so với Phàm Trần)
  - **Tông Sư:** `-6.0 / ngày`
  - **Đại Tông Sư:** `-4.0 / ngày`
  - **Hậu Thiên:** `-2.0 / ngày`
  - **Tiên Thiên:** `-0.1 / ngày`
- **Ngưỡng trạng thái & hình phạt:**
  - `85.0 – 100.0`: Trạng thái bình thường, không bị giảm tốc.
  - **Dưới `85%` (`< 85.0`):** Làm chậm mọi hoạt động (tu luyện, làm nghề, khảo hạch, chế tạo, v.v.).
  - **Chạm `0%` (`0.0`):**
    - Giảm **`99%`** tốc độ mọi hoạt động (chỉ còn `1%` hiệu suất).
    - Trừ **Sinh Lực (HP)** mỗi ngày game (từ **`-10 HP/ngày`** ở Phàm Trần và tăng dần theo cảnh giới).
    - **Luôn giữ tối thiểu `1 HP`** (không chết do đói).

---

## 4. Tiểu Viện (Bồ Đoàn, Giường, Bếp Lửa / Đan Lô, Trang Bị 7 Ô)

### 4.1. Bồ Đoàn (10 Cấp)
- **Mốc nâng cấp (10 cấp):** `10, 20, 35, 50, 75, 100, 140, 180, 240, 300`
- **Công dụng:** Tăng hiệu suất tụ khí khi tu luyện và giảm tiêu hao Thể Lực.

### 4.2. Giường Ngủ (10 Cấp)
- **Mốc nâng cấp:** 10 cấp tương ứng lộ trình Tiểu Viện.
- **Công dụng:** Chuyên hồi phục **Sinh Lực** và **Thể Lực** khi nghỉ ngơi.
- **Đặc tính cảnh giới:** Từ **Ám Kình** trở đi, khi nghỉ trên giường sẽ kích hoạt **tự dưỡng kinh mạch**.

### 4.3. Bếp Lửa & Lò Luyện Đan
- **Luồng tương tác chung:** Chọn nguyên liệu → Bấm nút thực hiện.
- **Bếp Lửa:**
  - Chuyên dùng để **nấu thức ăn hồi Độ No**.
  - *(Phân biệt với **Tửu Quán** tại Địa Đồ: Tửu Quán là ăn liền hồi Độ No trực tiếp bằng tiền, không qua bước nấu).*
- **Lò Luyện Đan:**
  - Chuyên dùng để **chế tạo đan dược**.
  - **Tuyệt đối không** có công dụng hồi Độ No; đan dược chỉ phục vụ **tăng tu vi nhẹ / hồi phục / hỗ trợ đột phá**.

### 4.4. Trang Bị 7 Ô (10 Phẩm)
- **Cấu trúc trang bị:** Nhân vật sở hữu **7 ô trang bị**, phân theo **10 Phẩm** (Nhất Phẩm → Thập Phẩm).
- **Nguồn trang bị:**
  - Có **1 bộ Mặc Định** có thể tiến hóa xuyên suốt từ **1 Phẩm → 10 Phẩm**.
  - Các bộ trang bị rời khác được bán tại **Thần Binh Phố** (Địa Đồ).
- **Cơ chế bồi dưỡng:**
  - **Cường Hóa:** `+1` đến `+10`.
  - **Dung Hợp thăng phẩm:** Dùng phôi / khoáng thạch để thăng phẩm trang bị.
- **Quy chuẩn số dòng chỉ số theo Phẩm:**
  - **1 – 3 Phẩm:** `1 dòng` chỉ số
  - **4 – 6 Phẩm:** `2 dòng` chỉ số
  - **7 – 9 Phẩm:** `3 dòng` chỉ số
  - **10 Phẩm:** `4 – 5 dòng` chỉ số

---

## 5. Thanh Vân Võ Quán

- **Điều kiện Nhập Môn:**
  - Cả 5 Căn Cốt đạt **`10.0`**.
  - Phí nhập môn: **`10 Bạc`**.
  - **Bộ vật phẩm Khai Mạch** phải tự mua ở ngoài (tuyệt đối không tặng sẵn khi nhập môn).
- **Khảo Hạch Võ Quán:**
  - Chi phí mỗi lần: **`9 Bạc` + `30 Thể Lực`**.
  - Có **thời gian thực hiện** tương tự cơ chế làm thuê tại Thôn (chạy tiến trình).
  - Phần thưởng duy nhất: **`+10 Cống Hiến`** (tuyệt đối không cộng điểm Căn Cốt).
- **Chu kỳ Học Phí / Phát Đan Dược:**
  - Chu kỳ: **`90 giây`** thời gian thực / kỳ.
  - Số lượng/phẩm cấp đan dược tăng theo **cấp bậc tại Võ Quán**; đan dược chỉ tăng lượng **tu vi ít**.
  - **Buff Phàm Trần:** Giữ nguyên cơ chế vận hành hiện tại nhưng **giảm nhẹ chỉ số buff** để đảm bảo cân bằng tiến độ đầu game.

---

## 6. Tàng Kinh (1 Công Pháp Bản Mệnh + Đài Treo Tự Động)

- **Công Pháp Bản Mệnh duy nhất:**
  - Chỉ giữ **1 Công Pháp Bản Mệnh** là ***Cửu Tiêu Thập Tuyệt Quyết***.
  - Tiến hóa **10 bậc cực khó**, mỗi bậc đòi hỏi đồng thời:
    - Đủ **Cảnh giới / Trọng** yêu cầu
    - Đủ số lượng **Bí Tịch đạt Cấp 10 Viên Mãn**
    - Đủ ngưỡng **Căn Cốt**
    - Đủ **tài nguyên hiếm**
- **Đài Tự Động Treo (thay thế hoàn toàn 9 ô gắn cũ & nút Tham Ngộ tay):**
  - Loại bỏ 9 ô trang bị công pháp cũ và bỏ nút bấm Tham Ngộ thủ công.
  - Thay bằng **Đài Tự Động Treo**:
    - Người chơi gắn bí tịch lên đài và **nạp tiền**; đài **trừ tiền dần theo thời gian thực** để tự động cày EXP cho bí tịch đang treo.
    - Cho phép **nâng cấp Đài** để tăng tốc độ cày EXP và **mở khóa thêm 1 – 2 ô treo** theo cấp bậc đài.
- **Bí Tịch (10 Phẩm & 10 Cấp Thuần Thục):**
  - Mỗi bí tịch có **10 cấp thuần thục** (Cấp 1 → Cấp 10 Viên Mãn).
  - Mốc EXP mỗi cấp nhân **10 lần** so với cấp trước:
    - Cấp 1: `100`
    - Cấp 2: `1.000`
    - Cấp 3: `10.000`
    - Cấp 4: `100.000`
    - Cấp 5: `1.000.000`
    - Cấp 6: `10.000.000`
    - Cấp 7: `100.000.000`
    - Cấp 8: `1.000.000.000`
    - Cấp 9: `10.000.000.000`
    - Cấp 10 (Viên Mãn): `100.000.000.000` (**100 Tỷ**)
  - **Phân dòng chỉ số theo 10 Phẩm:**
    - **1 – 3 Phẩm:** `1 dòng` chỉ số
    - **4 – 6 Phẩm:** `2 dòng` chỉ số
    - **7 – 9 Phẩm:** `3 dòng` chỉ số
    - **10 Phẩm:** `4 – 5 dòng` chỉ số
  - **Thưởng Viên Mãn:** Khi bí tịch đạt **Cấp 10 Viên Mãn**, toàn bộ chỉ số của bí tịch được **cộng vĩnh viễn** vào nhân vật.

---

## 7. Linh Điền 9 Ô & Kinh Tế Địa Đồ

### 7.1. Linh Điền (Lưới 3x3 — 9 Ô)
- **Cấu trúc:** Đúng **9 ô** sắp xếp dạng **lưới 3×3**.
- **Hệ thống đất & hạt giống:** **10 loại hạt giống** tương ứng với **Đất Cấp 1 → Cấp 10**.
- **Dung hợp tối thượng (*"Cửu Điền Quy Nhất"*):**
  - Điều kiện kích hoạt: Cả **9 ô Linh Điền đạt Cấp 10** **VÀ** nhân vật đạt **Tiên Thiên Đỉnh Phong (Trọng 10)**.
  - Hiệu ứng: 9 ô dung hợp thành **1 Đại Linh Nhãn duy nhất**, mở khóa khả năng trồng **Tiên Thảo Tu Tiên**.

### 7.2. Sản Nghiệp & Kinh Tế Địa Đồ
- **Sản Nghiệp:** Có **10 cấp**, tương ứng **10 loại cơ nghiệp** tiến hóa theo bậc cảnh giới, tạo nguồn **sinh tiền thụ động lớn ở hậu kỳ** để đáp ứng chi phí Đài Treo Tự Động, cường hóa/dung hợp trang bị và tu luyện bậc cao.
- **Tửu Quán (Địa Đồ):** Cung cấp dịch vụ **ăn liền hồi Độ No ngay lập tức** (khác với Bếp Lửa tại Tiểu Viện cần chọn nguyên liệu để nấu).
- **Thần Binh Phố (Địa Đồ):** Bán các bộ trang bị rời (7 ô, phân phẩm), phôi/khoáng thạch phục vụ Cường Hóa và Dung Hợp.
