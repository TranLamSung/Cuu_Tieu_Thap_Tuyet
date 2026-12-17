# UI_DESIGN_SPEC.md — Đặc Tả Thiết Kế Giao Diện & Trải Nghiệm (UI/UX)

> **Dự án:** Cửu Tiêu Thập Tuyệt (Tu Tiên / Võ Hiệp Cổ Phong RPG)  
> **Nền tảng & Công nghệ UI thực tế:** Native Android — **Kotlin + Jetpack Compose + Material 3** (tài liệu này ánh xạ đầy đủ các token màu Hex, thang Typography, Shape, Modifier tùy chỉnh và cấu trúc Composable tương đương khái niệm Design Tokens / Components / Modals trong hệ thống thiết kế UI).  
> **Nguồn tham chiếu mã nguồn:** `ui/theme/` (`Color.kt`, `Theme.kt`, `Type.kt`), `ui/components/` (`JadeHeaderAndNav.kt`, `JadeComponents.kt`, `AncientWuxiaArt.kt`, `SettingsAndGuideDialogs.kt`, `AppUpdateDialog.kt`, `DebugTestDialog.kt`), `ui/screens/` (`HomeScreen.kt`, `HomeDialogs.kt`, `StatsScreen.kt`, `StatsDialogs.kt`, `MartialArtsScreen.kt`, `MartialArtsDialogs.kt`, `FarmScreen.kt`, `FarmDialogs.kt`, `AncientMapView.kt`, `TownScreen.kt`, `TownShopsContent.kt`, `ExpeditionDialog.kt`), và `MainActivity.kt`.

---

## 1. Hệ Thống Nhận Diện Thị Giác (Design System)

### 1.1. Nguyên Tắc Bố Cục & Responsive Tổng Thể
- **Khung hiển thị thích ứng (`CuuTieuAppRoot`):**
  - Toàn màn hình kích hoạt `enableEdgeToEdge()`, tự động xử lý `statusBarsPadding()` ở phần đầu và `navigationBarsPadding()` ở thanh điều hướng đáy.
  - Trên thiết bị màn hình rộng (`maxWidth > 520.dp`, tablet/foldable): giao diện được đóng khung ở giữa màn hình với `widthIn(max = 460.dp)` và 2 đường viền dọc hai bên (`borderSubtle`) để giữ tỷ lệ dọc chuẩn mobile-first.
  - Trên điện thoại thông thường (`<= 520.dp`): trải rộng `fillMaxSize()`.
- **Quy chuẩn 5 Tab chính không cuộn dọc:**
  - Cả 5 màn hình chính (`Tàng Kinh`, `Căn Cốt`, `Tiểu Viện`, `Linh Điền`, `Địa Đồ`) đều sử dụng `BoxWithConstraints` để co giãn mật độ/chiều cao tự động vừa khít 1 màn hình (không dùng `verticalScroll` ở cấp độ tab chính).
  - Cuộn dọc (`LazyColumn` / `verticalScroll`) chỉ được dùng bên trong **Cửa sổ bật lên (Modal/Dialog)** và **Màn hình chi tiết công trình Địa Đồ (`TownBuildingDetailScreen`)**.
- **Nền giấy Tuyên Thành & Thủy Mặc:**
  - Nền gốc ứng dụng kết hợp màu giấy (`background`), kết cấu hạt giấy `ricePaperGrain(isDark)` và lớp loang thủy mặc góc `wuxiaInkWashBackdrop(isDark)`.

---

### 1.2. Bảng Màu Chính & Phụ (Color System)

Ứng dụng hỗ trợ 2 giao diện song song thông qua `CuuTieuTheme` và `JadeTheme.colors` (`JadeExtendedColors`):
1. **Light Mode — Thủy Mặc Cổ Phong (`ThuyMacLight`)** *(Mặc định, lấy cảm hứng giấy Tuyên Thành, mực tàu, ngọc bích tùng và chu sa ấn triện)*.
2. **Dark Mode — Dạ Ngọc (`DaNgocDark`)** *(Nền ngọc lam trầm ban đêm, viền lam ngọc phát sáng nhẹ)*.

#### A. Bảng màu Nền, Bề Mặt, Viền & Chữ (`Theme.kt` & `Color.kt`)

| Nhóm Token | Vai trò sử dụng | Light Mode — Thủy Mặc Cổ Phong (Hex / Alpha) | Dark Mode — Dạ Ngọc (Hex / Alpha) |
| :--- | :--- | :--- | :--- |
| `abyss` | Nền ngoài khung khi màn hình `> 520.dp` | `#E7E0CE` (`InkPaperBackdrop`) | `#071218` |
| `background` | Nền chính toàn màn hình | `#F5F1E6` (`InkPaperBackground`) | `#0D1B22` |
| `headerSurface` | Nền thanh Header cố định | `#F1ECE0` | `#12252F` |
| `pineNavSurface` | Nền thanh điều hướng đáy (`BottomNavBar`) | `#1E4D45` (Tùng Bích đậm) | `#12252F` |
| `surface` / `cardBottom` | Nền thẻ bài, panel mặc định | `#FAF6EC` | `#162E3A` (surface) / `#12252F` (cardBottom) |
| `cardTop` | Đỉnh gradient dọc của `JadeCard` | `#FFFFFDF7` (`InkCardElevated`) | `#1D3B4A` |
| `cardElevated` | Thẻ nổi, badge cấp cao | `#FFFFFDF7` | `#1D3B4A` |
| `softSky` | Nền nhấn nhẹ / ô highlight phụ | `#E6ECE4` | `#1A4254` |
| `skyWash` | Nền rửa màu nhẹ / chip phụ | `#CEDAD3` | `#1D3B4A` |
| `progressTrack` | Rãnh nền thanh tiến trình | `#E5DFCE` | `#0A171E` |
| `borderBright` | Viền chính, khung viền nổi bật | `#9E8A64` (Vàng đồng cổ) | `#4FB3BF` (Ngọc lam) |
| `borderSubtle` | Đường kẻ mảnh, viền phụ, lưới | `#9E8A64` @ `28%` alpha | `#4FB3BF` @ `24%` alpha |
| `outlineVariant` | Đường chia tầng, viền thẻ phụ | `#1E4D45` @ `20%` alpha | `#4FB3BF` @ `24%` alpha |
| `onBackground` / `onSurface` | Chữ chính (tiêu đề, thân bài) | `#222629` (Mực tàu) | `#EBF6FA` (Trắng ngọc) |
| `onSurfaceVariant` | Chữ phụ, mô tả chi tiết | `#3E4449` (`SumiInkSecondary`) | `#A7C8D6` |
| `inkMuted` | Nhãn phụ, chú thích mờ, mục khóa | `#635B4C` | `#6B8E9E` |
| `cardShadow` | Màu đổ bóng phía dưới card | `#222629` @ `10%–22%` alpha | `#000000` @ `35%–50%` alpha |

#### B. Bảng màu Nhấn (Accent), Nút Bấm & Tiền Tệ

| Nhóm Token | Vai trò sử dụng | Light Mode (Hex) | Dark Mode (Hex) |
| :--- | :--- | :--- | :--- |
| `primary` / `glowStart` / `accentText` | Màu chủ đạo (Tùng Bích / Lam Ngọc) | `#1E4D45` | `#2B8C9E` (`glowStart`) / `#7FD1DC` (`accentText`) |
| `secondary` / `glowEnd` | Màu nhấn phụ, cuối gradient nút chính | `#2D6E62` | `#7FD1DC` |
| `onGlowText` | Chữ trên nền nút chính phát sáng | `#FFFFFF` | `#061A22` |
| `InkCeruleanSoft` | Lam thủy mặc dịu (nhấn phụ nhẹ) | `#4B8B7E` | *(dùng `accentText`)* |
| `brassGold` | Viền vàng đồng, vạch chỉ báo nav | `#C5A059` | `#D69E2E` |
| `goldBtnStart` -> `goldBtnEnd` | Gradient nút Vàng Đồng (nút chính / nâng cấp) | `#C5A059` -> `#DDC07E` | `#C87D32` -> `#E9B95B` |
| `goldBtnText` | Chữ trên nút Vàng Đồng | `#2E2311` | `#2E2311` / `#FFFFFF` |
| `cinnabar` | Đỏ Chu Sa (ấn triện, cảnh báo cao, CTA chiến đấu) | `#B83B2A` | `#D96452` |
| `coinGold` | Chữ & thỏi **Vàng (Lượng)** | `#A97822` (icon `#D69E2E`) | `#F6E05E` |
| `coinSilver` | Chữ & thỏi **Bạc (Lượng)** | `#5A626A` (icon `#94A3B8`) | `#E2E8F0` |
| `coinCopper` | Chữ & đồng **Xu Đồng (Văn)** | `#8C4E19` (icon `#C87D32`) | `#E6A563` |

#### C. Bảng màu Trạng Thái, Chỉ Số Sinh Tồn & 4 Tầng Năng Lượng

| Thành phần | Trạng thái / Tầng | Màu Fill (Start -> End) | Màu Track / Viền / Ghi chú |
| :--- | :--- | :--- | :--- |
| **Sinh Lực (HP)** | Bình thường (HUD Soft) | Light: `#B83B2A` -> `#D95B4A`<br>Dark: `#7D343C` -> `#9C4650` | Track: `#F1E5E2` (L) / `#1A2026` (D)<br>Token nút/cảnh báo: `#C53030` -> `#DC5C5C` (L) / `#E84855` -> `#FF7B7B` (D) |
| **Thể Lực (Stamina)** | Bình thường (HUD Soft) | Light: `#2D8A68` -> `#46A582`<br>Dark: `#2B6852` -> `#3F856B` | Track: `#E4EFEA` (L) / `#132422` (D)<br>Token chuẩn: `#2B7A5E` -> `#47A683` (L) / `#10B981` -> `#6EE7B7` (D) |
| **Độ No (Satiety)** | Bình thường (`> 0`) | Light: `#C87D32` -> `#E3A659`<br>Dark: `#8C5D22` -> `#B37930` | Track: `#F3ECE0` (L) / `#1E1912` (D) |
| **Độ No (`ĐÓI`)** | Cạn kiệt (`== 0`) | Rỗng (`0%`), chữ **`ĐÓI`** màu `#C53030` (L) / `#F87171` (D) | Viền nhấp nháy đỏ (`pulseRedBorder`, chu kỳ `580ms`) |
| **Năng Lượng (`LOCKED`)** | Tầng Phàm Trần (Chưa Khai Mạch) | `#7D8590` -> `#9AA3AE` | Track: `progressTrack` |
| **Năng Lượng (`QI_BLOOD`)** | Khí Huyết (100 max) | `#B83B2A` -> `#D15442` | **Vượt ngưỡng (101–999):** `#8C2519` -> `#B83B2A` |
| **Năng Lượng (`INTERNAL_FORCE`)** | Nội Kình | Light: `#C87D32` -> `#E4A759`<br>Dark: `#C87D32` -> `#E2A85D` | Nhãn trên thanh đổi màu vàng ấm |
| **Năng Lượng (`TRANSFORM_FORCE`)** | Hóa Kình | Light: `#2B6777` -> `#5299AA`<br>Dark: `#2B8C9E` -> `#7FD1DC` | Thanh màu xanh ngọc bích sâu |
| **Năng Lượng (`TRUE_QI`)** | Chân Khí | `#FAF8F5` -> `#FFFFFDF9` | Viền ngoài `#9E8A64` (L) / `#4FB3BF` (D) để tách khỏi nền sáng |
| **Trạng thái chung** | Thành công / Cảnh báo / Nguy hiểm | `statusSuccess`: `#2B7A5E` (L) / `#34D399` (D) | `statusGold`: `#B5761E` (L) / `#FBBF24` (D)<br>`statusDanger`: `#C53030` (L) / `#F87171` (D) |

#### D. Bảng màu Ngũ Đại Căn Cốt, Nông Trại, Phẩm Chất (10 Phẩm) & Nút 3D

- **5 Chỉ số Căn Cốt (`StatsScreen` — `StatPillBar`):**
  - `Lực Đạo` (Sức mạnh): `#D65344`
  - `Thân Pháp` (Tốc độ/Né): `#3996C8`
  - `Thể Phách` (Sinh lực/Thủ): `#3A9B74`
  - `Ngộ Tính` (Tốc độ tu luyện): `#D89D32`
  - `Căn Cơ` (Tư chất/Nội lực): `#9C69C8`
- **Màu Nút Tưới Nước (`FarmScreen`):** Gradient `#2882A6` -> `#1D6A8A`, gờ vát dưới `#11465C`, chữ trắng `#FFFFFF`.
- **Hệ 10 Phẩm Chất Vật Phẩm / Bí Tịch / Trang Bị (`rarityColor`):**
  - `1 Nhất Phẩm`: `#7D8590` (Xám đá)
  - `2 Nhị Phẩm`: `#2D8A68` (Lục ngọc)
  - `3 Tam Phẩm`: `#2B6CB0` (Lam thanh)
  - `4 Tứ Phẩm`: `#805AD5` (Tử sắc)
  - `5 Ngũ Phẩm`: `#D69E2E` (Kim sắc)
  - `6 Lục Phẩm`: `#DD6B20` (Cam Hổ Phách rực — tách biệt rõ với Ngũ Phẩm và tiền Vàng)
  - `7 Thất Phẩm`: `#C05621` (Đỏ Đồng Cổ)
  - `8 Bát Phẩm`: `#B83B2A` (Chu Sa)
  - `9 Cửu Phẩm`: `#822727` (Huyết Hồng Trầm)
  - `10 Thập Tuyệt`: **Huyết Kim** (`#C53030` kết hợp ánh kim `#F6E05E`) kèm hiệu ứng viền/thẻ phát sáng quét nhẹ (`thapTuyetShimmer`) trên thẻ, ấn triện, ô trang bị và huy hiệu phẩm 10.
- **4 Tông màu Nút Vát Cạnh 3D (`WuxiaBeveledButton` / `TownBeveledActionButton`):**
  - `CINNABAR` (Đỏ ấn triện): Nền `#B83B2A` -> `#982B1D`, gờ vát đáy `#6F1A10`, chữ `#FFFFFF`.
  - `BRASS_GOLD` (Vàng đồng): Nền `#C5A059` -> `#B1883E`, gờ vát đáy `#7D5D24`, chữ `#2E2311`.
  - `STONE` (Đá cổ): Light `#EDE6D6` -> `#DFD6C2` (gờ `#B9AE96`, chữ `#222629`); Dark `#1E3A48` -> `#152B36` (gờ `#0B1820`, chữ `#EBF6FA`).
  - `PINE_JADE` (Ngọc tùng): Light `#1E4D45` -> `#163B35` (gờ `#0E2622`, chữ `#FFFFFF`); Dark `#2B8C9E` -> `#1E6B7A` (gờ `#134650`, chữ `#061A22`).

---

### 1.3. Quy Chuẩn Typography (`Type.kt` & `res/font/`)

- **Font Families đã khai báo:**
  - `WuxiaDisplayFamily` (`noto_serif.ttf` — Weight Normal/Medium/Bold): Dùng cho tên nhân vật, cảnh giới, tên bí tịch, địa danh, tiêu đề dialog và nút hành động chính.
  - `WuxiaCalligraphyFamily` (`cormorant_garamond.ttf`): Dùng cho chữ thư pháp trang trí, ấn triện, bảng hiệu địa danh cổ phong.
  - `WuxiaBodyFamily` & `WuxiaMonoFamily` (`be_vietnam_pro.ttf`): Dùng cho nội dung mô tả, nhãn thông số và toàn bộ số đếm.
  - *(Lưu ý kỹ thuật: Các biến `tnum` — `fontFeatureSettings = "tnum"` — được áp dụng cho toàn bộ `body*`, `label*` và số chỉ số để đảm bảo đồng hồ đếm ngược, tốc độ `+X/s` và giá tiền không bị rung/nhảy chiều ngang khi cập nhật theo thời gian thực. Hai file `playfair_display.ttf` và `jetbrains_mono.ttf` hiện có sẵn trong `res/font/` nhưng chưa map vào `Type.kt`.)*

| Token Typography | Kích thước (`fontSize`) | Độ cao dòng (`lineHeight`) | Trọng lượng (`Weight`) | Tracking & Feature | Mục đích sử dụng chuẩn |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `displaySmall` | `25.sp` | `31.sp` | Bold (700) | `0.4.sp` | Tiêu đề lớn cảnh giới, banner đột phá |
| `headlineSmall` | `20.sp` | `26.sp` | Bold (700) | `0.3.sp` | Tiêu đề màn hình chính, tên tòa nhà |
| `titleLarge` | `18.sp` | `24.sp` | Bold (700) | `0.25.sp` | Tiêu đề Dialog, tên nhân vật trên HUD |
| `titleMedium` | `15.sp` | `21.sp` | SemiBold (600) | `0.2.sp` | Tiêu đề thẻ bài (`JadeCard`), tên vật phẩm |
| `titleSmall` | `13.5.sp` | `18.sp` | SemiBold (600) | `0.15.sp` | Tiêu đề mục phụ, nhãn cụm chỉ số |
| `bodyLarge` | `14.sp` | `21.sp` | Normal (400) | `tnum` | Đoạn văn mô tả chính, hướng dẫn |
| `bodyMedium` | `13.sp` | `19.sp` | Normal (400) | `tnum` | Mô tả công pháp, trang bị, cửa hàng |
| `bodySmall` | `11.5.sp` | `16.5.sp` | Normal (400) | `tnum` | Chú thích phụ, công thức, thời gian |
| `labelLarge` | `13.sp` | `17.sp` | SemiBold (600) | `0.15.sp`, `tnum` | Chữ trên nút bấm, tab con |
| `labelMedium` | `11.sp` | `15.sp` | Medium (500) | `0.2.sp`, `tnum` | Số liệu trên thanh tiến trình, badge phẩm |
| `labelSmall` | `10.sp` | `13.5.sp` | Medium (500) | `0.3.sp`, `tnum` | Nhãn thanh điều hướng đáy, tag nhỏ |

---

### 1.4. Phong Cách Khung Viền, Nút Bấm, Đổ Bóng, Thanh Tiến Trình & Icon

#### A. Khung Viền & Bo Góc (Corner & Frame Conventions)
- **Hệ bo góc thống nhất (`JadeCardShape` — `RoundedCornerShape(8.dp)`):**
  - **Thẻ Gameplay & Toàn Bộ Hộp Thoại (Gameplay + System Dialogs):** Chuẩn hóa đồng nhất sử dụng `RoundedCornerShape(8.dp)` (`JadeCardShape`) kết hợp viền cổ phong `ancientDoubleFrame(..., cornerRadius = 8.dp)` cho `JadeCard`, sân tu luyện `HomeScreen`, thẻ chỉ số `StatsScreen`, `AutoPedestalCard`, ô đất `FarmGridCell`, khung bản đồ `AncientWorldMapView`, toàn bộ modal gameplay (`BreakthroughDialog`, `KitchenCookingDialog`, `EstateUpgradeDialog`, `RenameCharacterDialog`, `ExpeditionDialog`, các picker/library modal) VÀ cả 4 hộp thoại hệ thống (`SettingsDialog`, `MartialChronicleDialog`, `AppUpdateDialog`, `DebugTestDialog`).
  - **Nhóm Cuộn Thư (`CoreBanMenhScrollCard`, `BreakthroughScrollBanner`):** Giữ nguyên tạo hình cuộn thư cổ điển: thân giấy cuộn `2.dp`–`3.dp` kèm 2 trục cuộn gỗ `ScrollRollerRod` nhô hai đầu.
  - **Nhóm Nút phụ / Chip / Pill:** Nút vát cạnh dùng `4.dp`–`6.dp` (`CourtyardStationCardButton` và `FarmQuickActionButton` dùng `8.dp`); thanh tiến trình dùng `999.dp` (dạng viên thuốc).
- **Kỹ thuật vẽ khung (`JadeComponents.kt`):**
  - `ancientDoubleFrame(...)`: Viền kép gồm 1 đường viền ngoài (`1.dp`–`1.2.dp`), 1 đường mảnh bên trong cách lề `3.dp`, và 4 hoa văn góc kiểu L / Hồi Văn (Meander) ở 4 góc.
  - `thapTuyetShimmer(...)`: Vệt sáng Huyết Kim (`#C53030` / `#F6E05E`) quét nhẹ dọc bề mặt & viền cho phẩm chất `10 Thập Tuyệt`.
  - `dashedAncientCellFrame(...)`: Đường viền nét đứt cổ phong dùng cho ô đất trống (`Linh Điền`) và khe đặt bí tịch trống trên Bàn Tự Động (`Tàng Kinh`).

#### B. Nút Bấm & Phản Hồi Chạm (Buttons & Touch Feedback)
- **`JadeGlowButton`:** Nút CTA chính chiều cao tối thiểu `50.dp` (`46.dp` ở `AppUpdateDialog`), nền gradient ngang (`glowStart` -> `glowEnd`), bọc `ancientDoubleFrame` (`8.dp`), có bóng đổ nhẹ và hiệu ứng gợn sóng Material Ripple.
- **`WuxiaBeveledButton` / `TownBeveledActionButton`:** Nút hành động dạng khối nổi 3D giả cổ, có viền sáng đỉnh (`0.8.dp` white specular highlight) và gờ vát tối phía đáy (`2.dp`–`2.2.dp`), hỗ trợ 4 tông màu (`CINNABAR`, `BRASS_GOLD`, `STONE`, `PINE_JADE`).
- **`pressScale(0.97f)`:** Khi người dùng nhấn giữ nút hoặc thẻ tương tác, toàn khối thu nhỏ mượt về `97%` rồi bật lại khi thả tay.
- **Đóng Modal:** Mọi hộp thoại đều bật `dismissOnClickOutside = true` (chạm vùng tối bên ngoài để đóng) và nút Back hệ thống. Theo mã nguồn thực tế, **13 dialog nội dung/danh sách** có nút `✕` thu gọn góc trên-phải (`DialogCloseXButton`, `testTag = "dialog_close_button"`), còn **12 dialog còn lại** (nhóm hệ thống `SettingsDialog`, `MartialChronicleDialog`, `AppUpdateDialog`, `DebugTestDialog`, `BreakthroughDialog`, `RenameCharacterDialog`, cùng `KitchenCookingDialog`, `ConsumablesBagDialog`, `BoNguyenTaiTaoDialog`, `ExpeditionDialog`, `BusinessDetailDialog`, `KhaiMachItemDetailDialog`) và `MilestoneSealOverlay` chỉ đóng qua chạm vùng tối bên ngoài, nút hành động/Back hệ thống.

#### C. Thanh Tiến Trình & Biểu Đồ Tròn (Progress Bars & Rings)
- **`GlowingProgressBar`:** Dạng viên thuốc (`999.dp`), hoạt ảnh chuyển dịch mượt `120ms`, vệt sáng mảnh dọc mép trên, hỗ trợ:
  - `showShimmer = true`: vệt sáng quét định kỳ `900ms` (khi đầy / sẵn sàng đột phá).
  - `pulseRedBorder = true`: viền đỏ nhấp nháy chu kỳ `580ms` (khi Độ No = 0 / Cảnh báo đói).
  - Tự động tính độ tương phản chữ (đổ bóng sáng hoặc chuyển màu chữ dựa trên tỷ lệ lấp đầy).
- **`ChuThienCircularProgressRing` (`HomeScreen`):** Vòng tròn tu luyện Chu Thiên trung tâm có bát quái xoay, vạch chia 12/24 tiết khí, cung tiến trình phát sáng và luồng khí chạy quanh viền khi đang Hành Công / Luyện Thể.
- **`StatPillBar` (`StatsScreen`):** Thanh tiến trình ngang gọn cho từng thuộc tính Căn Cốt với màu định danh riêng.

#### D. Hệ Thống Biểu Tượng & Minh Họa (Icons & Artwork)
- **Biểu tượng vẽ bằng Canvas (`JadeComponents.kt`, `AncientWuxiaArt.kt`, `AncientMapView.kt`):**
  - Tiền tệ: `GoldIngotIcon` (Kim Nguyên Bảo), `SilverIngotIcon` (Ngân Đĩnh), `CopperCoinIcon` (Đồng Tiền Khổng Phương).
  - Hệ thống: `BaguaSealIcon` (Ấn Bát Quái), `BrushPenIcon` (Bút Lông), `BreakthroughSealIcon` (Ấn Triện Đột Phá), `ActionQiIcon` (Luồng Khí).
  - 5 Tab đáy (`AncientTabIcon`): Cuộn kinh (`MARTIAL`), Hình nhân mạch lạc (`STATS`), Mái đình Tiểu Viện (`HOME`), Mầm linh thảo (`FARM`), Cuộn địa đồ (`TOWN`).
  - Màn hình Căn Cốt & Tàng Kinh: `InkWashCultivatorSilhouette` (bóng võ giả thủy mặc), `EquipmentSlotSilhouetteIcon` (7 ô trang bị: Mũ, Áo, Quần, Vũ Khí, Găng Tay, Giày, Phụ Kiện), `MedallionBookAddIcon`, `AncientBoneRelicIcon`, `OpenScriptureBookIcon`, `RarityItemIconBox` (14 loại vật phẩm theo phẩm chất).
  - Địa Đồ & Làm Thuê: `MiniatureBuildingArt` (9 công trình cổ trang), `JobWorkingAnimation` (5 hoạt ảnh nghề: Đốn củi, Gánh nước, Dược đồng, Thợ rèn, Giữ cửa + biểu tượng nghỉ).
- **Ảnh minh họa Bitmap (`res/drawable/`):** `img_cultivator_meditate_*`, `img_cultivator_ink_light_*`, `img_courtyard_backdrop_*`, `img_banner_courtyard_*`, `img_banner_pavilion_*`, `img_farm_banner_*`, `img_town_banner_*` (đặt làm nền mờ / banner không gian trong sân Tiểu Viện và các khung tiêu đề).

---

## 2. Danh Sách Toàn Bộ Màn Hình (Screens) & Cửa Sổ Bật Lên (Modals/Dialogs)

### 2.1. Khung Vỏ Ứng Dụng Cố Định (Persistent Shell — `MainActivity.kt` & `JadeHeaderAndNav.kt`)

Hiển thị xuyên suốt ở mọi tab chính (riêng khi mở `TownBuildingDetailScreen` của Địa Đồ, thanh tiêu đề tòa nhà sẽ hiển thị trong viewport hoặc giữ cấu trúc shell tùy tầng điều hướng).

1. **Header Cố Định (`FixedGameHeader`) — Tối Ưu 2 Tầng Gọn Gàng (tiết kiệm `24.dp–32.dp` chiều cao):**
   - **Tầng 1 (Gộp Danh tính, Thời gian, Thọ nguyên & Hệ thống):**
     - Trái: Dòng trên gồm `Tên nhân vật + BrushPenIcon` (chạm mở `RenameCharacterDialog`) đi kèm badge `Cảnh giới hiện tại`; dòng phụ gọn ngay dưới gồm `Năm X • Th.Y • Ng.Z | Thọ A/B` (giữ tag `(Cạn)` màu đỏ nếu gần hết thọ / đã tọa hóa).
     - Phải: Nút `BaguaSealIcon` (Cài đặt) -> mở `SettingsDialog`.
   - **Tầng 2 (Tài sản & Lưới 2x2 Thanh Sinh Tồn):**
     - Hàng trên: Cụm tiền tệ `[Vàng | Bạc | Đồng]` ở bên trái và tốc độ thu nhập thụ động `+X/s` ở bên phải.
     - Hàng dưới (Lưới `2x2` thanh cao `14.5.dp` gọn sắc nét): `Sinh Lực` (Trên-Trái), `Thể Lực` (Trên-Phải), `Độ No` (Dưới-Trái, nhãn `ĐÓI` nhấp nháy đỏ khi về `0`), và `Năng Lượng 4 tầng` (Dưới-Phải: `Chưa Khai Mạch` -> `Khí Huyết` -> `Nội Kình` -> `Hóa Kình` -> `Chân Khí`).
2. **Banner Thông Báo Nổi Duy Nhất (Floating Toast Banner):**
   - Nằm ở mép trên cùng vùng nội dung (`zIndex = 20f`), hiện/ẩn bằng `AnimatedVisibility` (fade + slide), tự đóng sau ~`2.8s` hoặc chạm để tắt ngay. Không đẩy/xô lệch layout bên dưới.
3. **Overlay "Đóng Ấn Đột Phá / Thức Tỉnh" (`MilestoneSealOverlay`):**
   - Lớp phủ toàn màn hình (`zIndex = 30f`) thời lượng ngắn `1.8s` (chạm vào bất kỳ đâu để bỏ qua ngay), kích hoạt khi **Đột Phá Cảnh Giới thành công**, **Thức Tỉnh Cửu Tiêu Thập Tuyệt Quyết** hoặc **Tiến Hóa Bậc 10 Thập Tuyệt**.
   - Gồm: nền tối mờ nhẹ, luồng khí lan tỏa dạng vòng tròn đồng tâm, bảng chữ thư pháp (`WuxiaCalligraphyFamily`) hiển thị tên Cảnh Giới / Tuyệt Học mới và hoạt ảnh **Ấn Triện Đỏ (`BreakthroughSealIcon`) đóng dấu** xuống góc dưới phải kèm sóng chấn động.
4. **Thanh Điều Hướng Đáy (`JadeBottomNavBar` — `60.dp` + `navigationBarsPadding`):**
   - Gồm 5 nút theo thứ tự: `Tàng Kinh` (`MARTIAL`) | `Căn Cốt` (`STATS`) | **`Tiểu Viện` (`HOME` — trung tâm, tỷ lệ rộng `1.06f`, icon `22.dp`)** | `Linh Điền` (`FARM`) | `Địa Đồ` (`TOWN`).
   - Tab đang chọn có vạch vàng `brassGold` dày `2.5.dp` ở cạnh trên và phóng to `1.08x`.
   - Chấm thông báo hình thoi (`Diamond Dot`) xuất hiện ở góc icon khi:
     - `Tiểu Viện`: Đã đủ điều kiện Đột Phá.
     - `Linh Điền`: Có ô đất đã chín sẵn sàng thu hoạch.
     - `Địa Đồ`: Có Sản Nghiệp tích lũy từ `>= 1` đồng chờ thu.

---

### 2.2. 5 Màn Hình Chính (Main Tabs)

#### 1. Tab `Tàng Kinh` (`MartialArtsScreen.kt`)
- **Bố cục tổng thể (từ trên xuống, co giãn không cuộn dọc):**
  1. **Phần trên — Cuộn Thư Bản Mệnh (`CoreBanMenhScrollCard`):**
     - Khung cuộn giấy cổ hai đầu có trục gỗ (`ScrollRollerRod`).
     - Hiển thị tên tuyệt học bản mệnh: `Cửu Tiêu Thập Tuyệt Quyết` (Tầng 1–10), phẩm chất & hiệu quả cộng thêm (tầng 10 mang viền Huyết Kim + shimmer).
     - Trạng thái khóa: Nút vàng `Thức Tỉnh (10 Bạc)`. Trạng thái đã thức tỉnh: Nút `Tiến Hóa` -> mở `CoreBanMenhEvolutionDialog`.
  2. **Phần giữa — Bàn Tự Động Tu Luyện (`AutoPedestalCard`):**
     - Tiêu đề + Cấp Đài (`Cấp 1..10`) + Nút `Nâng Đài` (-> `PedestalUpgradeDialog`).
     - Thanh thông tin `Quỹ Đài Đồng` + hàng 4 nút vát cạnh phân vùng an toàn: cụm nạp Bạc (`+1 Bạc`, `+10 Bạc`) tách biệt bằng vạch ngăn dọc khỏi nút **`+1 Vàng`** (trang bị cơ chế xác nhận 2 chạm `Nạp 1V?` / tự hủy sau `3.5s` chống bấm nhầm tiêu Vàng) và nút `Rút Quỹ` (hoàn 100%).
     - Hàng 3 khe bí tịch tự động (`Slot 1..3`):
       - Khe mở trống: Viền nét đứt (`dashedAncientCellFrame`), chạm để mở `PedestalManualPickerPopup`.
       - Khe đang chạy: Tên bí tịch, tiến độ chuyển hóa, nút `Tháo` (hoàn `50%` phần quỹ chia cho ô đó, giữ phần quỹ còn lại cho các ô đang chạy); bí tịch phẩm `10 Thập Tuyệt` có viền & shimmer Huyết Kim.
       - Khe khóa: Hiển thị cấp Đài yêu cầu để mở.
  3. **Phần đáy — 2 Thẻ Tiện Ích Ngang Bằng (`Row` 50/50):**
     - Trái: Thẻ **`Khắc Cốt`** (số bí tịch đã khắc vĩnh viễn / bộ chiêu thức) -> mở `MartialHeritageSetsDialog`.
     - Phải: Thẻ **`Kho Bí Tịch`** (tổng bí tịch sở hữu) -> mở `OwnedManualsLibraryPopup`.

#### 2. Tab `Căn Cốt` (`StatsScreen.kt`)
- **Bố cục tổng thể (từ trên xuống, không cuộn dọc):**
  1. **Khối trên — Thẻ `Ngũ Đại Căn Cốt`:**
     - Gồm 5 hàng `StatPillBar` có thể chạm từng hàng: `Lực Đạo`, `Thân Pháp`, `Thể Phách`, `Ngộ Tính`, `Căn Cơ`.
     - Mỗi hàng hiển thị tên, thanh màu định danh, giá trị gốc `(+cộng thêm)`, và biểu tượng chỉ dẫn `(i)` `12.dp` màu `inkMuted` ở mép phải để nhận biết có thể chạm -> mở `StatSourceDialog` giải thích nguồn cộng.
  2. **Khối giữa-trên — Cụm `Hồi Phục` & `Bổ Nguyên Tái Tạo`:**
     - Trái: `Hồi Sinh Lực` (`/s`) kèm icon `(i)` `12.dp` `inkMuted` -> chạm mở `RegenSourceDialog` (tab Sinh Lực).
     - Phải: `Hồi Thể Lực` (`/s`) kèm icon `(i)` `12.dp` `inkMuted` -> chạm mở `RegenSourceDialog` (tab Thể Lực).
     - Hàng nút **`Bổ Nguyên Tái Tạo`** (`bo_nguyen_button`, hiện khi `Minh Kình+` & `compressedQiBloodPeak < 999`) -> chạm mở `BoNguyenTaiTaoDialog`.
  3. **Khối giữa-dưới — `Trang Bị Võ Lâm` (Bố cục 3 cột đối xứng):**
     - **Cột Trái (3 ô dọc):** `Mũ`, `Áo`, `Quần`.
     - **Cột Giữa:** Thẻ trung tâm `CultivatorPaperDollCard` hiển thị bóng võ giả thủy mặc (`InkWashCultivatorSilhouette`), tổng chỉ số, và 2 nút dưới chân: `[Phụ Kiện]` (ô trang bị thứ 7) & `[Túi Đồ]` (-> `ConsumablesBagDialog`).
     - **Cột Phải (3 ô dọc):** `Vũ Khí`, `Găng Tay`, `Giày`.
     - *Tương tác & Chấm báo:* Mỗi ô trang bị chạm vào sẽ mở `EquipmentPickerDialog` lọc đúng loại ô đó; ô nào đang trống nhưng trong túi có món mặc được sẽ hiện chấm đỏ `!`.
  4. **Phần đáy — Khối `Thí Luyện & Chiến Lực` & `Kích Hoạt Bộ Trang Bị`:**
     - Thẻ **`Thí Luyện & Chiến Lực`** hiển thị tóm tắt ATK/DEF/Bạo/Né & trạng thái khu vực đang chạy -> chạm nút **`Lịch Luyện`** (`open_expedition_button`) để mở `ExpeditionDialog`.
     - Nút **`Kích Hoạt Bộ Trang Bị`** -> mở `EquipmentSetsCatalogDialog` (xem các bộ kích hoạt hiệu ứng).

#### 3. Tab `Tiểu Viện` (`HomeScreen.kt`)
- **Bố cục tổng thể (từ trên xuống, không cuộn dọc):**
  1. **Vùng trung tâm lớn — Sân Tu Luyện (`CultivatorRingStage`):**
     - Nền ảnh sân cổ trang + lá trúc thủy mặc vẽ góc.
     - **Góc trên-trái:** Dải cờ đuôi én (Swallowtail Ribbon) hiển thị trạng thái hiện tại (`Nhàn Rỗi`, `Đang Luyện Thể`, `Đang Hành Công`, `Đang Ngồi Nghỉ`, `Tọa Hóa`...), kèm badge bật/tắt nhanh **`Tự Ăn/Nghỉ`** (`toggle_auto_sustain`) và **`Buff Bếp Lửa`** (`cooking_buff_badge`) khi đang có hiệu lực `+15%..+50%` tốc độ tu luyện.
     - **Góc trên-phải:** Cụm nút **`Hành Trang`** (`consumables_bag_button` -> mở `ConsumablesBagDialog`) và nút vàng đồng **`Tiểu Viện C[X]`** (`open_estate_dialog` -> mở `EstateUpgradeDialog`).
     - **Chính giữa:** Vòng tròn Bát Quái `ChuThienCircularProgressRing` bao quanh bóng võ giả thiền định; khi đang tu luyện sẽ phát hiệu ứng `RisingFloatingGainBadge` (chữ `+Khí/+Kình` bay lên rồi mờ dần).
     - **Dưới vòng tròn:** Tên Cảnh giới lớn (`home_realm_title`) + dòng Tên Công Pháp đang vận hành (`home_technique_info`).
     - **Thao tác chính trên sân:** Chạm vào vòng tròn/sân để bật/tắt trạng thái tu luyện chính (Hành Công / Luyện Thể) tùy cảnh giới.
  2. **Hàng 3 Nút Trạm Chức Năng (`CourtyardStationCardButton`):**
     - Nút 1: **`Bếp Lửa`** (hiển thị số công thức nấu được trong **8 công thức**) -> mở `KitchenCookingDialog`.
     - Nút 2: **`Giường Nghỉ`** (chuyển sang trạng thái nghỉ ngơi hồi Sinh Lực & Thể Lực nhanh).
     - Nút 3: **Nút Hành Động Chính** (thay đổi nhãn linh hoạt theo trạng thái/cảnh giới: `Luyện Thể`, `Hành Công`, `Đang Ngồi`, hoặc `Tọa Hóa` khi đã mất).
  3. **Phần đáy — Cuộn Thư Đột Phá (`BreakthroughScrollBanner`):**
     - Cuộn thư nằm ngang kèm 2 trục gỗ `ScrollRollerRod` hai bên.
     - Hiển thị yêu cầu/tiến độ cảnh giới tiếp theo; phát sáng khi đủ điều kiện. Chạm vào -> mở `BreakthroughDialog`.

#### 4. Tab `Linh Điền` (`FarmScreen.kt`)
- **Bố cục tổng thể (từ trên xuống, không cuộn dọc):**
  1. **Thanh Tiêu Đề Tab:**
     - Hiển thị **`Linh Điền (9 Ô)`** (hoặc **`Đại Linh Nhãn`** khi đã hợp nhất 9 ô), kèm tóm tắt số ô đang trồng / đã chín / độ ẩm.
  2. **Khu Vực Canh Tác Trung Tâm (2 chế độ hiển thị):**
     - **Chế độ mặc định — Lưới `3x3` (`FarmGridCell`):**
       - *Ô bị khóa (`Ô 2..9` lúc khởi đầu; chỉ `Ô 1` mở sẵn `0 Đ`):* Hiện biểu tượng khóa + giá bạc mở khóa (chạm để mua mở ô).
       - *Ô trống đã mở:* Viền nét đứt cổ phong, chạm mở `PlotDetailDialog` (chọn hạt giống).
       - *Ô đang phát triển:* Tên thảo dược, đồng hồ đếm ngược, thanh `GlowingProgressBar`, badge `Đủ Ẩm` / `Cần Tưới` & badge `Phân Bón`.
       - *Ô đã chín:* Viền sáng thành công, nhãn **`Thu Hoạch`**, chạm thu ngay hoặc mở chi tiết.
     - **Chế độ hợp nhất — `UnifiedSpiritEyePlotCard` (Đại Linh Nhãn):**
       - Thay thế lưới 9 ô thành 1 ô Linh Nhãn lớn duy nhất: tăng **x3 tốc độ lớn**, **x9 sản lượng**, hiển thị tiến trình, bộ đếm và thông tin giống linh thảo trung tâm.
  3. **Thanh Hợp Nhất (`UnifyNinePlotsBar`):**
     - Nút **`Cửu Điền Quy Nhất`** (hiện khi mở đủ điều kiện 9 ô) để gộp thành Đại Linh Nhãn hoặc tách/xem trạng thái hợp nhất.
  4. **Hàng 3 Nút Thao Tác Nhanh (`FarmQuickActionButton`):**
     - Nút 1: **`Tưới / Đủ Ẩm`** (tông xanh nước biển `#2882A6`, tưới toàn bộ ô cần nước).
     - Nút 2: **`Gieo Nhanh`** (tự động gieo hạt giống đang chọn/ưu tiên vào các ô trống).
     - Nút 3: **`Thu / Thu Hoạch`** (thu hoạch tất cả ô đã chín một chạm).
  5. **Phần đáy — Nút Kho:**
     - Nút rộng toàn chiều ngang: **`Kho Linh Dược`** -> mở `FarmWarehouseDialog`.

#### 5. Tab `Địa Đồ` (`AncientWorldMapView.kt` & `TownScreen.kt`)
- **Màn hình chính — Bản Đồ Cổ Phong (`AncientWorldMapView`):**
  - Toàn màn hình là bản đồ giấy Tuyên Thành vẽ tay không cuộn dọc:
    - **Góc trên-trái:** Ấn triện đỏ hình vuông **`ĐỊA ĐỒ`**.
    - **Vùng nền:** Hình mờ La Bàn Bát Quái, tường thành & cổng **`THANH KHÊ MÔN`** phân chia 2 khu vực có bảng hiệu thư pháp: **`Thanh Khê Thành`** (nửa trên) và **`Thôn Thanh Khê`** (nửa dưới).
    - **10 Điểm Đánh Dấu Công Trình (`AncientMapLocationMarker` với `MiniatureBuildingArt`):**
      - Khu vực *Thanh Khê Thành* (`7` điểm): `Võ Quán`, `Tàng Thư Các`, `Đan Dược Đường`, `Thần Binh Phố`, `Sản Nghiệp`, `Tửu Quán`, `Thương Thị`.
      - Khu vực *Thôn Thanh Khê* (`3` điểm): `Tiểu Viện` (`map_marker_home`, chuyển nhanh về Tab `Tiểu Viện`), `Làm Thuê Thôn` (`VILLAGE_JOBS`), và **`Lịch Luyện`** (`map_marker_expedition`, mở trực tiếp `ExpeditionDialog` săn khoáng/phôi/đan/thịt & Danh Vọng).
      - *Badge động trên bản đồ:* Sản Nghiệp hiện badge số đồng chờ thu; Làm Thuê Thôn và Lịch Luyện hiện chỉ báo khi đang hoạt động tự động.

---

### 2.3. Màn Hình Chi Tiết Công Trình Địa Đồ (`TownBuildingDetailScreen` — `TownScreen.kt` & `TownShopsContent.kt`)

Khi chạm vào 1 trong 8 công trình dịch vụ trên Bản Đồ (`Tiểu Viện` chuyển thẳng về Tab `HOME`; `Lịch Luyện` mở thẳng `ExpeditionDialog`), màn hình chuyển sang chế độ chi tiết công trình gồm:
- **Header công trình:** Nút mũi tên quay lại (Back Arrow) + Tiêu đề tên công trình *(riêng `Làm Thuê Thôn` ẩn tiêu đề ở header để nhường chỗ cho thẻ trạng thái nghề nghiệp)*.
- **Thanh điều khiển ghim cố định (`StickyBuildingControlsBar`):** Chứa tab con, dropdown lọc, hoặc banner thu tiền tùy từng tòa nhà.
- **Thân danh sách (`LazyColumn`):** Cuộn dọc các thẻ vật phẩm / cấp bậc / công việc.

| # | Công trình (`BuildingType`) | Thanh ghim trên (`Sticky Controls`) | Nội dung thân & Thao tác người dùng |
| :--- | :--- | :--- | :--- |
| **1** | **Võ Quán** (`MARTIAL_HALL`) | Không dùng filter; mở thẳng nội dung | • Thẻ **Thanh Vân Võ Quán**: Nút `Nhập Môn (10 Bạc)`, tiến độ `Khảo Hạch (9 Bạc, 30 TL, 10s)`, công tắc lặp tự động **`Tự lặp Khảo Hạch`** (`toggle_auto_exam`) và huy hiệu 10 bậc đệ tử.<br>• Thẻ **Bộ Vật Phẩm Khai Mạch**: Hiển thị 3 vật phẩm (chạm mở `KhaiMachItemDetailDialog`) + nút `Đả Thông Kinh Mạch`.<br>• Thẻ **Học Phí / Bổng Lộc / Bậc Đàn Anh** + danh sách 10 bậc Võ Quán. |
| **2** | **Tàng Thư Các** (`MANUAL_SHOP`) | • Dải tab ngang **Tầng 1–10** (Tầng 10 nhãn `T10 Cấm Địa`).<br>• Banner Danh Vọng / điều kiện mở tầng.<br>• Dropdown **`Lọc`** (Tất cả / Chưa học / Đã học...). | • Danh sách bí tịch theo tầng đang chọn.<br>• Mỗi thẻ: Tên, phẩm chất, hệ phái, chỉ số cộng, giá Bạc/Vàng -> Nút **`Mua`** / **`Đã Sở Hữu`**. |
| **3** | **Đan Dược Đường** (`ALCHEMY_SHOP`) | • Dropdown **`Cảnh Giới`** (lọc đan dược theo tầng tu vi). | • Thẻ đan dược: Tên, tác dụng (hồi HP/Thể Lực/tăng tu vi/bảo vệ đột phá), tồn kho -> Nút **`Mua x1`** / **`Mua x5`**. |
| **4** | **Thần Binh Phố** (`EQUIPMENT_SHOP`) | • 2 Tab chuyển: **`Trang Bị`** / **`Phôi & Khoáng`**.<br>• 3 Dropdown lọc: **`Loại`**, **`Cảnh`**, **`Hệ Phái`**. | • Tab Trang Bị: Thẻ vũ khí/giáp/phụ kiện -> Nút **`Mua`**.<br>• Tab Phôi & Khoáng: Đá cường hóa, phôi dung hợp -> Nút **`Mua x1`** / **`Mua x10`**. |
| **5** | **Tửu Quán** (`INN`) | • Dropdown **`Thực Phổ`** (lọc theo món ăn hồi Độ No/Sinh Lực/Buff). | • Thẻ món ăn & rượu thuốc -> Nút **`Mua`** / **`x5`** (hoặc dùng ngay tùy loại). |
| **6** | **Sản Nghiệp** (`ESTATE`) | • Banner **`Chờ Thu`** hiển thị tổng Xu Đồng tích lũy + Nút **`Thu Hoạch`**.<br>• Dropdown **`Phạm Vi`** (lọc theo khu vực/cấp). | • Danh sách 11 cơ nghiệp (10 tầng thương mại + Thanh Vân Võ Quán) -> Chạm thẻ mở **`BusinessDetailDialog`**, nút **`Mua`** / **`Nâng Cấp`**. |
| **7** | **Thương Thị** (`MARKET`) | • 4 Tab bar: **`Hạt Giống`**, **`Bếp Lửa`**, **`Phân Bón`**, **`Bán (N)`**.<br>• Trên tab `Hạt Giống` có thêm Dropdown **`Cấp Đất`**. | • 3 Tab mua: Hạt giống linh thảo, nguyên liệu nấu bếp, phân bón -> Nút **`Mua x1`** / **`Mua x5`**.<br>• Tab **`Bán (N)`**: Hỗ trợ bán **8 nhóm vật phẩm** (Nông sản 100%, Hạt giống 50%, Trang bị 50% + hoàn 60% NL nâng cấp, Phôi/Khoáng 50%, Đan dược 50%, Thức ăn 50%, Nguyên liệu bếp 50%, Phân bón 50%), kèm nút **`Bán Tất Cả`** ở đầu và **`Bán 1` / `Bán Hết`**. |
| **8** | **Làm Thuê Thôn** (`VILLAGE_JOBS`) | • Thẻ trạng thái việc đang làm ghim cố định: Hoạt ảnh `JobWorkingAnimation` (Canvas), tên nghề, cấp độ, thanh `GlowingProgressBar`, công tắc **`Auto-Loop`**, tiền công & nút **`Nghỉ Việc`**. | • Danh sách 5 nghề thôn dã (Đốn củi, Truyền tin, Gánh nước, Chép kinh, Thủ lò).<br>• Mỗi thẻ: Tên nghề, cấp nghề, mức lương, nút chi tiết **`!`** (-> `JobDetailDialog`) & nút **`Làm Việc`** / **`Đang Làm`** / Tiến hóa bậc nghề. |

---

### 2.4. Toàn Bộ 25 Cửa Sổ Bật Lên (Modals / Dialogs) & 1 Overlay Toàn Màn Hình

Tất cả Modal đều đóng được khi chạm vùng tối bên ngoài (`dismissOnClickOutside = true`) hoặc bấm Back. Cột **Nút `✕`** ghi rõ dialog nào gắn `DialogCloseXButton` góc trên-phải (`13` dialog) và dialog nào bỏ nút `✕` dư thừa (`12` dialog + `1` overlay).

#### Nhóm A: Modal Hệ Thống & Toàn Cục (`MainActivity.kt`, `SettingsAndGuideDialogs.kt`, `AppUpdateDialog.kt`, `DebugTestDialog.kt`)

| # | Tên Dialog | Nút `✕` | Hình dáng & Chrome | Cấu trúc nội dung & Thao tác |
| :--- | :--- | :--- | :--- | :--- |
| **1** | `SettingsDialog` | Không `✕` | `JadeCardShape` (`8.dp`) + `ancientDoubleFrame` | Header tên game & phiên bản -> Đúng **5 điều khiển chính**: công tắc Theme (**Thủy Mặc Cổ Phong** / **Dạ Ngọc**, `theme_mode_switch`), công tắc **`Tự Ăn/Nghỉ (Auto-Sustain)`** (`auto_sustain_switch`), nút mở **`Biên Niên Sử Cảnh Giới`** (`open_martial_chronicle_button`), nút **`Kiểm Tra Cập Nhật`** (`check_update_button`), nút **`Chế Độ Debug`** (`open_debug_panel_button`). |
| **2** | `MartialChronicleDialog` | Không `✕` | `JadeCardShape` (`8.dp`) + `ancientDoubleFrame` | Danh sách cuộn dọc toàn bộ lịch sử 7 Đại Cảnh Giới, các mốc tu luyện và hệ thống bách khoa hướng dẫn cơ chế game. |
| **3** | `AppUpdateDialog` | Không `✕` | `JadeCardShape` (`8.dp`) + `ancientDoubleFrame` | Hiển thị phiên bản hiện tại vs phiên bản mới (`releaseNotes`), thanh tiến trình tải APK (`GlowingProgressBar`), cảnh báo cấp quyền cài đặt nguồn ngoài, nút CTA `JadeGlowButton` (`46.dp`) và `dismiss_update_button`. |
| **4** | `DebugTestDialog` | Không `✕` | `JadeCardShape` (`8.dp`) + `ancientDoubleFrame` | Công cụ kiểm thử nhanh (cộng Vàng/Bạc/Xu Đồng, chỉnh Độ No/Sinh Lực/Năng Lượng, nhảy cảnh giới, tua nhanh thời gian, và nút **`Reset toàn bộ (Chơi lại từ đầu)`**). |
| **5** | `BreakthroughDialog` | Không `✕` | `JadeCardShape` (`8.dp`) + `ancientDoubleFrame` | **2 Tab chuyển đổi:** `Đột Phá Chuẩn` vs `Thập Tuyệt (Độ Khó Cao / Phần Thưởng Cực Phẩm)`. Hiển thị điều kiện đạt/chưa đạt, cảnh báo Khí Huyết Phàm Trần (`< 999`), ô chọn **Đan Dược Hộ Pháp**, nút **`Đột Phá`** / **`Phá Hạn Thập Tuyệt`** và `dismiss_breakthrough_button`. |
| **6** | `RenameCharacterDialog` | Không `✕` | `JadeCardShape` (`8.dp`) | Ô nhập liệu `OutlinedTextField` cho tên đạo hiệu mới (giới hạn 20 ký tự) + nút **`Xác Nhận`** (lưu và cập nhật ngay lên Header). |

#### Nhóm B: Modal của Tab `Tiểu Viện` (`HomeDialogs.kt`)

| # | Tên Dialog | Nút `✕` | Cấu trúc nội dung & Thao tác |
| :--- | :--- | :--- | :--- |
| **7** | `KitchenCookingDialog` | Không `✕` | Danh sách **8 công thức nấu** (4 món cơ bản + 4 món buff Ngũ Phẩm -> Cửu Phẩm dùng nông sản Linh Điền & thịt thú quý, `+15%..+50%` tốc độ tu luyện `300s`, cộng dồn tới `600s`) -> Nút **`Nấu Ăn`**; nếu thiếu nguyên liệu có nút sang **`Thương Thị`** (`MARKET` tab `Bếp Lửa`). |
| **8** | `EstateUpgradeDialog` | Có `✕` | Hiển thị cấp Tiểu Viện hiện tại (`Cấp 1..10`), quyền lợi mở khóa (tốc độ tu luyện, hồi phục, giảm hao Độ No, hiệu suất Giường nghỉ), chi phí nâng cấp -> Nút **`Nâng Cấp Tiểu Viện`**. |

#### Nhóm C: Modal của Tab `Tàng Kinh` (`MartialArtsDialogs.kt`)

| # | Tên Dialog | Nút `✕` | Cấu trúc nội dung & Thao tác |
| :--- | :--- | :--- | :--- |
| **9** | `CoreBanMenhEvolutionDialog` | Có `✕` | Chi tiết tuyệt học bản mệnh `Cửu Tiêu Thập Tuyệt Quyết`, hiển thị Bậc hiện tại vs Bậc kế tiếp (`1..10`), điều kiện đan dược/căn cốt/viên mãn -> Nút **`Tiến Hóa Tầng Kế`**. |
| **10** | `PedestalUpgradeDialog` | Có `✕` | Hiển thị cấp Đài Tự Động (`1..10`), số khe tối đa (`1..3`), EXP/s, hao phí Đồng/s -> Nút **`Nâng Cấp Đài`**. |
| **11** | `PedestalManualPickerPopup` | Có `✕` | Danh sách bí tịch đã sở hữu phù hợp đặt vào khe Bàn Tự Động -> Chạm để **`Đặt Vào Khe`**. |
| **12** | `OwnedManualsLibraryPopup` | Có `✕` | Toàn bộ Kho Bí Tịch đang sở hữu theo phẩm chất, tiến độ thuần thục (`40M EXP` Viên Mãn), hiệu quả cộng chỉ số -> Chạm để **`Treo Lên Đài`** hoặc xem chi tiết. |
| **13** | `MartialHeritageSetsDialog` | Có `✕` | Danh sách **Khắc Cốt / Bộ Võ Học Truyền Thừa** (tiến độ Viên Mãn từng môn trong bộ và `+5%..+35%` tổng 5 chỉ số khi hoàn thành). |

#### Nhóm D: Modal của Tab `Căn Cốt` (`StatsDialogs.kt` & `ExpeditionDialog.kt`)

| # | Tên Dialog | Nút `✕` | Cấu trúc nội dung & Thao tác |
| :--- | :--- | :--- | :--- |
| **14** | `StatSourceDialog` | Có `✕` | Phân tích chi tiết 1 trong 5 chỉ số Căn Cốt đang chạm (`Gốc`, `Trang Bị`, `Bộ Trang Bị`, `Võ Học`, `% statCap`, `Bộ Võ Học %`) -> Tổng chỉ số cuối. |
| **15** | `RegenSourceDialog` | Có `✕` | Có 2 tab (`Hồi Sinh Lực` / `Hồi Thể Lực`): liệt kê từng nguồn đóng góp tốc độ hồi `/s` và hệ số khi nằm Giường Nghỉ. |
| **16** | `EquipmentSetsCatalogDialog` | Có `✕` | Danh mục toàn bộ 9 Bộ Trang Bị Võ Lâm (`2 / 4 / 6 / 7` món), hiển thị món đã mặc/chưa mặc, chỉ số phẳng và `% statCap` kích hoạt bộ. |
| **17** | `EquipmentPickerDialog` | Có `✕` | Liệt kê trang bị theo ô (Mũ/Áo/Quần/Vũ Khí/Găng/Giày/Phụ Kiện). Hỗ trợ **`Trang Bị / Tháo`**, **`Cường Hóa (+1..+10)`**, **`Dung Hợp (1..10 Phẩm)`**, **`Phân Giải`** (`dismantle_eq_`, hoàn 60% phôi/khoáng) và **`Bán`** (`sell_eq_`, trả 50% giá gốc + 60% NL nâng cấp). |
| **18** | `ConsumablesBagDialog` | Không `✕` | Túi Đồ chứa Đan Dược, Thịt Thú Quý, Thức Ăn, Nông Sản ăn được -> Nút **`Dùng 1` / `x10` / `Max`**. |
| **19** | `BoNguyenTaiTaoDialog` | Không `✕` | Nghi thức **`Bổ Nguyên Tái Tạo`** (`bo_nguyen_dialog`): liệt kê Đan Tẩy Tủy cao cấp (`5P/6P/9P`) & Linh Dược/Tiên Thảo `10P` hiện có để bù chỉ số Nén Khí Huyết (`compressedQiBloodPeak`) tới mốc `999`. |
| **20** | `ExpeditionDialog` | Không `✕` | Hệ thống **`Lịch Luyện & Thí Luyện`** (`expedition_dialog`): hiển thị 5 Chỉ số Chiến Đấu (ATK, DEF, HP, SPD, Crit/Dodge), 7 khu vực chiến đấu theo cảnh giới (`15s`/trận), báo cáo trận gần nhất (`lastReport`), bật/tắt **`Tự Lặp (Auto-Loop)`** và bắt đầu/dừng Lịch Luyện. |

#### Nhóm E: Modal của Tab `Linh Điền` (`FarmDialogs.kt`)

| # | Tên Dialog | Nút `✕` | Cấu trúc nội dung & Thao tác |
| :--- | :--- | :--- | :--- |
| **21** | `PlotDetailDialog` | Có `✕` | Chi tiết 1 ô đất hoặc Đại Linh Nhãn: tiến độ mọc, độ ẩm, phân bón -> **`Gieo Hạt`**, **`Tưới Nước`**, **`Bón Phân`**, **`Nhổ Bỏ`**, **`Thu Hoạch`**. |
| **22** | `FarmWarehouseDialog` | Có `✕` | Kho Linh Dược hiển thị toàn bộ thảo dược thu hoạch được, giá bán và nút **`Dùng 1 / x10 / Max`** hoặc nhảy sang **`Thương Thị (Tab Bán)`**. |

#### Nhóm F: Modal của Tab `Địa Đồ` (`TownShopsContent.kt`)

| # | Tên Dialog | Nút `✕` | Cấu trúc nội dung & Thao tác |
| :--- | :--- | :--- | :--- |
| **23** | `JobDetailDialog` | Có `✕` | Chi tiết 1 trong 5 nghề làm thuê tại thôn: Bậc nghề (`1..7`), Cấp (`1..10`), EXP thăng cấp, thu nhập theo Bậc/Cấp & Lực Đạo -> Nút **`Bắt Đầu Làm`** / **`Nghỉ Việc`**. |
| **24** | `BusinessDetailDialog` | Không `✕` | Chi tiết 1 trong 11 cơ nghiệp trong `Sản Nghiệp`: sản lượng `/giây` & `/phút`, cấp độ `1..10`, chi phí nâng cấp kế tiếp -> Nút **`Mua` / `Nâng Cấp`**. |
| **25** | `KhaiMachItemDetailDialog` | Không `✕` | Chi tiết từng món trong Bộ Vật Phẩm Khai Mạch tại `Võ Quán`: mô tả dược tính, giá mua `1,500 / 3,500 / 2,000 Đ`, trạng thái sở hữu -> Nút **`Mua`**. |

> **Ngoài 25 Dialog trên**, `MainActivity.kt` còn quản lý **`MilestoneSealOverlay`** (Overlay toàn màn hình `zIndex = 30f` đóng ấn khi Đột Phá / Thức Tỉnh Bản Mệnh / Tiến Hóa Bậc 10).

---

## 3. Luồng Trải Nghiệm Người Dùng (User Flow)

### 3.1. Sơ Đồ Luồng Điều Hướng Chính (Text Flow)

#### A. Vòng Lặp Tân Thủ & Đột Phá Cốt Lõi
1. **Khởi đầu (`Phàm Trần` — Chưa Khai Mạch):**
   `BottomNav: Địa Đồ` -> Chạm marker `Làm Thuê Thôn` -> Mở `TownBuildingDetailScreen (VILLAGE_JOBS)` -> Bấm `Làm Việc` trên thẻ nghề -> Cập nhật **Thẻ trạng thái ghim** (hiện hoạt ảnh Canvas + thanh tiến trình) & cộng tiền vào **Header Tầng 2**.
2. **Đả thông kinh mạch (`Khai Mạch`):**
   Khi đủ tiền -> `Địa Đồ` -> Chạm `Võ Quán` -> Bấm `Nhập Môn (10 Bạc)` -> Tích đủ 3 vật phẩm tại thẻ `Bộ Vật Phẩm Khai Mạch` -> Bấm `Đả Thông Kinh Mạch` -> Thanh Năng Lượng trên **Header Tầng 3** chuyển từ Xám (`LOCKED`) sang Đỏ **`Khí Huyết`**.
3. **Tu luyện & Đột phá tại Tiểu Viện:**
   `BottomNav: Tiểu Viện` -> Bấm nút trạm **`Luyện Thể` / `Hành Công`** -> Vòng `ChuThienCircularProgressRing` xoay + hiện `RisingFloatingGainBadge` -> Năng Lượng đầy 100% -> Cuộn thư đáy `BreakthroughScrollBanner` phát sáng + `Diamond Dot` sáng ở `BottomNav` -> Bấm `BreakthroughScrollBanner` -> Mở `BreakthroughDialog` -> Chọn tab `Đột Phá Chuẩn` hoặc `Thập Tuyệt` -> Bấm `Đột Phá` -> Cập nhật Cảnh Giới ở **Header Tầng 1** & **Sân Tiểu Viện**, chuyển màu thanh năng lượng sang tầng tiếp theo (`Nội Kình` -> `Hóa Kình` -> `Chân Khí`).

#### B. Luồng Điều Hướng Chéo (Cross-Screen & Quick Jump)
- **Từ Header -> Tiện ích:**
  - Bấm `Tên nhân vật + BrushPenIcon` (Header Tầng 2) -> Mở `RenameCharacterDialog` -> Bấm `Xác Nhận` -> Cập nhật tên trên Header.
  - Bấm `BaguaSealIcon` (Header Tầng 1) -> Mở `SettingsDialog` -> Đổi Theme (`Thủy Mặc` <-> `Dạ Ngọc`), bật/tắt `Tự Ăn/Nghỉ`, mở `Biên Niên Sử`, kiểm tra cập nhật, hoặc vào `Chế Độ Debug`.
- **Từ Tiểu Viện (`HOME`):**
  - Bấm `Tiểu Viện C[X]` (góc trên-phải sân) -> Mở `EstateUpgradeDialog` -> Bấm `Nâng Cấp` -> Cập nhật cấp Tiểu Viện và chỉ số hồi phục ở `Căn Cốt`.
  - Bấm `Hành Trang` (cạnh nút Tiểu Viện) -> Mở `ConsumablesBagDialog`; bấm `Tự Ăn/Nghỉ` -> Bật/tắt nhanh `autoSustainEnabled`.
  - Bấm `Bếp Lửa` -> Mở `KitchenCookingDialog` -> Nấu ăn (nếu là 4 món cao cấp sẽ kích hoạt `cooking_buff_badge` `+15%..+50%` tốc độ tu luyện); nếu thiếu nguyên liệu, bấm nút đi chợ -> Nhảy thẳng sang `Tab Địa Đồ -> Thương Thị (Tab Bếp Lửa)`.
- **Từ Tàng Kinh (`MARTIAL`):**
  - Bấm `Thức Tỉnh` / `Tiến Hóa` trên Cuộn Thư Bản Mệnh -> Mở `CoreBanMenhEvolutionDialog` -> Nâng tầng -> Cập nhật tầng & hiệu lực trên Cuộn Thư.
  - Bấm `Nâng Đài` -> Mở `PedestalUpgradeDialog`; Bấm ô trống nét đứt -> Mở `PedestalManualPickerPopup` -> Chọn bí tịch -> Khe chuyển sang trạng thái đang chạy; Bấm `+1 Bạc`/`+10 Bạc`/`+1 Vàng` -> Nạp vào `Quỹ Đài Đồng`.
  - Bấm `Khắc Cốt` -> `MartialHeritageSetsDialog`; Bấm `Kho Bí Tịch` -> `OwnedManualsLibraryPopup`.
- **Từ Căn Cốt (`STATS`):**
  - Bấm 1 trong 5 hàng `Ngũ Đại Căn Cốt` -> Mở `StatSourceDialog`.
  - Bấm thẻ `Hồi Sinh Lực` / `Hồi Thể Lực` -> Mở `RegenSourceDialog`; bấm **`Bổ Nguyên Tái Tạo`** (từ Minh Kình+) -> Mở `BoNguyenTaiTaoDialog`.
  - Bấm 1 trong 7 ô trang bị -> Mở `EquipmentPickerDialog` -> Bấm `Trang Bị` / `Cường Hóa` / `Dung Hợp` / `Phân Giải` / `Bán` -> Cập nhật ngay icon/chỉ số trên `CultivatorPaperDollCard` & 5 thanh Căn Cốt; nếu chưa có đồ, bấm nút cửa hàng -> Nhảy sang `Tab Địa Đồ -> Thần Binh Phố`.
  - Bấm `Túi Đồ` -> Mở `ConsumablesBagDialog` -> Dùng đan/thức ăn (`x1 / x10 / Max`) -> Cập nhật trực tiếp 4 thanh sinh tồn trên Header.
  - Bấm **`Lịch Luyện`** tại thẻ `Thí Luyện & Chiến Lực` -> Mở `ExpeditionDialog` -> Chọn khu vực & bật tự lặp chiến đấu săn khoáng/phôi/đan/thịt & Danh Vọng.
  - Bấm `Kích Hoạt Bộ Trang Bị` -> Mở `EquipmentSetsCatalogDialog`.
- **Từ Linh Điền (`FARM`):**
  - Bấm ô đất trống -> Mở `PlotDetailDialog` -> Chọn hạt giống & bấm `Gieo Hạt` (hoặc nhảy sang `Thương Thị -> Hạt Giống` nếu hết hạt) -> Ô đất chuyển sang trạng thái đang mọc kèm thanh tiến trình.
  - Bấm `Tưới` / `Gieo Nhanh` / `Thu` -> Thực thi hàng loạt cho toàn bộ lưới `3x3` (hoặc `Đại Linh Nhãn`).
  - Bấm `Kho Linh Dược` -> Mở `FarmWarehouseDialog` -> Dùng trực tiếp hoặc nhảy sang `Thương Thị -> Tab Bán` khi cần quy đổi ra Bạc/Xu Đồng.
- **Từ Địa Đồ (`TOWN`):**
  - Chạm `Tiểu Viện` trên bản đồ -> Chuyển trực tiếp sang Tab `HOME`.
  - Chạm `Lịch Luyện` trên bản đồ -> Mở trực tiếp `ExpeditionDialog`.
  - Chạm 1 trong 8 công trình dịch vụ còn lại -> Mở `TownBuildingDetailScreen` tương ứng -> Bấm mũi tên Back (hoặc Back hệ thống) -> Quay lại bản đồ `AncientWorldMapView`.
  - Trong `Sản Nghiệp`: Bấm thẻ cơ nghiệp để mở `BusinessDetailDialog`, hoặc bấm `Thu Hoạch` ở Sticky Banner -> Cộng tiền vào Header Tầng 2 & tắt chấm báo trên `BottomNav`.

---

### 3.2. Hệ Thống Trạng Thái Phản Hồi & Hoạt Ảnh (UI Feedback States)

| Nhóm trạng thái | Điều kiện kích hoạt | Biểu hiện trực quan trên UI |
| :--- | :--- | :--- |
| **Thông báo Toast Nổi (Thành công / Lỗi / Cảnh báo)** | Khi người dùng bấm nút mua, bán, nấu ăn, thu hoạch, đột phá hoặc gặp lỗi thiếu tài nguyên | 1 Banner duy nhất trượt từ mép trên màn hình (`AnimatedVisibility`), tự ẩn sau ~`2.8s` hoặc chạm để đóng. Phân biệt màu viền/icon theo mức độ (Thành công / Vàng cảnh báo / Đỏ lỗi). Không làm xô lệch bố cục bên dưới. |
| **Thiếu tài nguyên / Chưa đủ điều kiện** | Không đủ Vàng/Bạc/Xu Đồng, chưa đạt Cảnh Giới, thiếu Danh Vọng tầng Tàng Thư Các, hoặc hết ô túi | Nút hành động giảm độ nổi / chuyển trạng thái không khả dụng hoặc khi bấm sẽ hiện Toast báo rõ nguyên nhân thiếu gì (ví dụ: thiếu bạc, thiếu nguyên liệu, chưa mở khóa tầng); mục khóa hiển thị nhãn `inkMuted` + icon ổ khóa. |
| **Độ No về `0` (Trạng thái Đói)** | Chỉ số Độ No tụt xuống `0` | Thanh `Độ No` trên Header mất vạch màu, hiện chữ **`ĐÓI`** màu đỏ `statusDanger` và viền nhấp nháy đỏ liên tục (`pulseRedBorder`, chu kỳ `580ms`). |
| **Thọ nguyên cạn / Tọa hóa (`Deceased`)** | Nhân vật hết thọ nguyên hoặc sinh lực rơi vào trạng thái tọa hóa | Header hiện tag `(Cạn)` cạnh tuổi thọ; nút trạm thứ 3 trên sân `Tiểu Viện` đổi nhãn thành `Tọa Hóa`, khóa hành động tu luyện thông thường. |
| **Đang Tu Luyện / Làm Thuê / Lịch Luyện (Active Progress)** | Đang `Hành Công`, `Luyện Thể`, `Ngồi Nghỉ`, trồng cây, vận hành `Bàn Tự Động`, `Làm Thuê`, hoặc `Lịch Luyện` | • **Tiểu Viện:** Dải cờ góc trái đổi tên hoạt động, vòng `ChuThienCircularProgressRing` chạy cung sáng, chữ `+Khí/+Kình` (`RisingFloatingGainBadge`) bay lên và mờ dần.<br>• **Làm Thuê Thôn:** Thẻ ghim chạy hoạt ảnh Canvas nghề nghiệp (`JobWorkingAnimation`) + thanh `GlowingProgressBar` tăng dần.<br>• **Linh Điền:** Thanh `GlowingProgressBar` + bộ đếm giây `tnum` nhảy ổn định từng giây.<br>• **Lịch Luyện (`ExpeditionDialog`):** Thanh tiến trình trận `15s` + nhật ký chiến đấu & phần thưởng cập nhật liên tục. |
| **Sẵn sàng Đột Phá / Nâng Cấp / Thu Hoạch** | Năng lượng đạt mốc đột phá, cây chín, tiền Sản Nghiệp `>= 1`, ô trang bị trống có đồ trong túi | • Hiện `Diamond Dot` trên `BottomNav` (`HOME`, `FARM`, `TOWN`).<br>• Hiện chấm đỏ `!` trên ô trang bị trống ở `Căn Cốt`.<br>• Cuộn thư đáy `BreakthroughScrollBanner` và thanh `GlowingProgressBar` kích hoạt hiệu ứng vệt sáng quét (`showShimmer`, chu kỳ `900ms`). |
| **Thao tác Nâng Cấp / Phân Giải / Nhận Thưởng** | Khi nâng cấp Tiểu Viện, Bàn Tự Động, Cường Hóa/Dung Hợp/Phân Giải trang bị, Thu hoạch Nông Trại/Sản Nghiệp | Số liệu trên thanh Header & Căn Cốt cập nhật mượt (`120ms` ở thanh tiến trình), phát Toast phản hồi kết quả, badge nguồn lực/cấp độ tăng cấp tức thì. |
| **Cột Mốc Trọng Đại (`MilestoneSealOverlay`)** | Khi **Đột Phá Cảnh Giới thành công**, **Thức Tỉnh Cửu Tiêu Thập Tuyệt Quyết**, hoặc **Tiến Hóa Bậc 10 Thập Tuyệt** | Hiển thị Overlay ăn mừng toàn màn hình trong `1.8s` (chạm để bỏ qua ngay): nền tối mờ, vòng khí lan tỏa, bảng chữ thư pháp tên Cảnh Giới / Tuyệt Học và hoạt ảnh **Ấn Triện Đỏ (`BreakthroughSealIcon`) đóng dấu** xuống góc dưới phải kèm sóng chấn động. |
| **Cập nhật Ứng Dụng (`AppUpdateStatus`)** | Kiểm tra phiên bản mới từ `AppUpdateManager` | `AppUpdateDialog` chuyển đổi tuần tự các trạng thái: *Đang kiểm tra* -> *Có bản mới (`releaseNotes`)* -> *Đang tải APK (thanh % tiến trình)* -> *Yêu cầu quyền cài đặt gói lạ* -> *Sẵn sàng cài đặt* hoặc *Thông báo lỗi kèm nút Thử Lại*. |
