# GAME_LOGIC_SPEC.md — Đặc Tả Hệ Thống Logic, Công Thức & Dữ Liệu Kinh Tế

> **Dự án:** Cửu Tiêu Thập Tuyệt  
> **Nguồn trích xuất:** `GameModels.kt`, `GameFormulas.kt`, `GameCatalog.kt`, `GameViewModel.kt`, `GameRepository.kt`, `GameStateSerializer.kt`, `AppDatabase.kt`, `GameSaveEntity.kt`, `GameSaveDao.kt`, `MainActivity.kt`.  
> **Quy ước đọc tài liệu:** Toàn bộ giá trị tiền tệ gốc trong code được lưu bằng đơn vị **Xu Đồng (`Copper: Long`)** với quy ước cơ số `1,000`: **`1 Bạc = 1,000 Đồng`**; **`1 Vàng = 1,000 Bạc = 1,000,000 Đồng`**.

---

## 1. Hệ Thống Chỉ Số Nhân Vật & Tài Nguyên

### 1.1. Thời Gian Trong Game, Lịch Pháp & Thọ Nguyên
- **Hằng số quy đổi thời gian:**
  - `REAL_SECONDS_PER_GAME_DAY = 24.0` (24 giây thực tế = 1 ngày trong game).
  - `DAYS_PER_MONTH = 30` ngày/tháng; `MONTHS_PER_YEAR = 12` tháng/năm; `DAYS_PER_YEAR = 360` ngày/năm (tương đương `8,640` giây thực tế = `144` phút = `2.4` giờ thực tế).
- **Khởi đầu & Tuổi thọ:**
  - `inGameElapsedDays = 0.0` (tương ứng **Năm 1 • Tháng 1 • Ngày 1**).
  - `startingAge = 16` tuổi (`tuổi tối thiểu khi parse JSON = 10`).
  - `ageYears = min(realmDef.lifespanYears, startingAge + (totalDays / 360))`.
  - **Số ngày sống tối đa (`maxLifespanElapsedDays`):** `(realmDef.lifespanYears - startingAge).coerceAtLeast(0) * 360.0`.
  - Khi đang **Online** và `inGameElapsedDays >= maxLifespanElapsedDays`: nhân vật chuyển sang trạng thái **Tọa Hóa (`isDeceased = true`)**, tự động dừng Tu Luyện, Nghỉ Ngơi, Làm Thuê, Khảo Hạch và Lịch Luyện.
  - Khi **Offline (`applyOfflineCatchup`)**: Tốc độ trôi tuổi thọ chỉ tính bằng **`15%`** thời gian thực (`offlineAgeDays = (effectiveSec / 24.0) * 0.15`), đồng thời **khóa tuổi thọ dừng lại ở mức còn tối thiểu `1.0 năm` (`360 ngày game`) trước ngưỡng Tọa Hóa** để người chơi mở app lên luôn có cơ hội đột phá kéo dài thọ nguyên.

---

### 1.2. Danh Sách Toàn Bộ Tài Nguyên, Tiền Tệ & Kho Khởi Đầu

| Tên tài nguyên / Biến (`GameState`) | Giá trị khởi đầu | Giới hạn tối đa | Tốc độ hồi / Tự động tăng theo thời gian |
| :--- | :--- | :--- | :--- |
| **Ngân lượng (`totalCopper`)** | `100 Đồng` (`100L`) | `Long.MAX_VALUE` (không trần) | Không tự tăng nếu chưa có **Sản Nghiệp** (`pendingBusinessCopper` cộng `passiveIncomePerSecCopper * dt`) hoặc **Bổng lộc Võ Quán** (cấp 7–9 / Giáo Đầu / Khách Khanh). |
| **Lợi nhuận Sản Nghiệp chờ thu (`pendingBusinessCopper`)** | `0.0` | Không trần | `Σ(business.incomePerMinuteCopper * level) / 60.0` Đồng/giây (thu về `totalCopper` theo phần nguyên khi bấm Thu Hoạch). |
| **Sinh Lực (`hp` / `maxHp`)** | `100.0 / 100.0` | `maxHp` (tính động theo Cảnh Giới + Thể Phách + Trang Bị + Bộ Võ Học + Thập Trọng) | Nền: `0.09 HP/s` + nguồn cộng thêm (xem Mục 1.4). Nếu `Độ No == 0` (chỉ khi Online): rút HP theo ngày game. |
| **Thể Lực (`stamina` / `maxStamina`)** | `100.0 / 100.0` | `STAMINA_MAX = 100.0` (cố định) | Nền: `0.09 TL/s` + nguồn cộng thêm (xem Mục 1.4). Nhân `bedRestStaminaMultiplier` khi nằm Giường. |
| **Độ No (`satiety` / `maxSatiety`)** | `100.0 / 100.0` | `SATIETY_MAX = 100.0` (cố định) | **Tự động giảm** theo ngày game tùy Đại Cảnh Giới và cấp Tiểu Viện (xem Mục 1.4). Hỗ trợ **Auto-Sustain** tự ăn khi `< 30.0`. |
| **Tu Vi (`cultivationProgress` / `cultivationMax`)** | `0.0 / 999.0` (Khóa cho tới khi Khai Mạch) | Phàm Trần: trần nén `999.0` (đột phá tối thiểu `100.0`). Cảnh giới trên: không khóa trần cứng (`cultivationMax = effectiveBreakthroughReq`). | Tăng khi **Hành Công trên Bồ Đoàn** (`chuThienDurationSec = 9.0s -> 4.5s/vòng` theo Thân Pháp), hoặc ăn đan/dược/thức ăn/món Bếp Lửa cao cấp. |
| **Tinh Chất Dinh Dưỡng (`nutritionEssence`)** | `0.0` | Tự quy đổi ngay khi `>= 99.0`; đặt về `0.0` khi chạm `999 Khí Huyết` | Chặng 2 Phàm Trần: mỗi Chu Thiên cộng `49.5 + voQuanTrainingBuff * 20.0`; quy đổi **`99.0 Tinh Chất = 1 Khí Huyết`**. |
| **Quỹ Đài Tự Động Treo (`pedestalFundCopper`)** | `0.0` | Không trần | Tự động **trừ** `số_bí_tịch_treo * pedestalDef.costPerSecCopper` mỗi giây hiệu lực để đổi lấy EXP Thuần Thục. |
| **Cống Hiến Võ Quán (`sectContribution`)** | `0.0` | Không trần | Không tự tăng; `+10.0` mỗi lần hoàn tất Khảo Hạch (`10s`, tốn `9 Bạc` + `30 TL`), có thể bật lặp tự động `isAutoRepeatExam`. |
| **Danh Vọng (`reputation`)** | `0` | Không trần | Tăng qua Đột Phá (`+20` tiểu cảnh, `+50` Phàm->Minh Kình, `+80` đại cảnh, `+120` từ Trọng 10 lên đại cảnh mới, `+150` Thập Tuyệt) và qua **Lịch Luyện & Thí Luyện** (`+2` đến `+90`/trận). |
| **Nguyên Liệu Bếp (`rawIngredients`)** | `ing_lua_gao: 4`, `ing_rau_cu: 3`, `ing_thit_thu: 1` | Không trần | Mua tại Thương Thị hoặc thu hoạch nông sản. |
| **Hạt Giống (`seeds`)** | `seed_barley: 3`, `seed_blood_grass: 2` | Không trần | Mua tại Thương Thị. |
| **Trang Bị (`ownedEquipmentIds`)** | 7 món Bộ Mặc Định (`eq_default_*`), chưa mặc | Sở hữu duy nhất 1 bản/ID | Mua tại Thần Binh Phố; nâng cấp qua Cường Hóa & Dung Hợp; cộng thêm `% statCap` từ Phẩm 3+. |
| **Đất Linh Điền (`plots`)** | 9 ô (`Ô 1` mở sẵn `0 Đ`; `Ô 2` khóa với giá `1.5 Bạc`, `Ô 3..9` khóa) | 9 ô tối đa Đất Cấp `10`, có thể hợp nhất thành 1 **Đại Linh Nhãn** | Cây tự lớn theo giây thực tế * hệ số Đất * Linh Nhãn * Nước * Phân Bón. |
| **Buff Tốc Độ Tu Luyện Bếp Lửa (`cookingSpeedBuffPct` / `cookingSpeedBuffRemainingSec`)** | `0.0% / 0.0s` | Cộng dồn thời gian tối đa `600s` (`COOKING_SPEED_BUFF_MAX_SEC`), giữ `%` cao hơn (`max(activePct, recipePct)`) | Kích hoạt khi nấu/dùng 4 công thức cao cấp Ngũ Phẩm -> Cửu Phẩm (`+15% / +25% / +35% / +50%`, `+300s`/lần). |

---

### 1.3. Ngũ Đại Căn Cốt (`StatBlock`) & Công Thức Tổng Hợp

5 chỉ số gốc của nhân vật gồm:
1. **`lucDao` (Lực Đạo)** — quyết định chính **Công Kích (ATK)** trong Lịch Luyện, tăng **`+0.5%` tiền công Làm Thuê mỗi `1%` trần cảnh giới** (tối đa `+50%` khi chạm `statCap`), và **giảm yêu cầu Tu Vi đột phá tối đa `-20%`** (từ Minh Kình trở lên).
2. **`thanPhap` (Thân Pháp)** — rút ngắn thời gian 1 Chu Thiên từ **`9.0s` xuống tối thiểu `4.5s`** theo tỷ lệ đạt trần, đóng góp vào hồi **Thể Lực**, **Tốc Độ (SPD) & Né Tránh** trong Lịch Luyện.
3. **`thePhach` (Thể Phách)** — tăng **`+0.8% baseMaxHp` mỗi `1%` trần cảnh giới** (tối đa `+80%`), **giảm tiêu hao Thể Lực mỗi Chu Thiên tối đa `-25%`**, đồng thời tăng hồi **Sinh Lực** và **Phòng Thủ (DEF)**.
4. **`ngoTinh` (Ngộ Tính)** — khuếch đại tốc độ lĩnh ngộ EXP Đài Tự Động Treo (`+25% * ln(1 + ngoTinh)`), sản lượng Chu Thiên, **Bạo Kích** & bổ trợ **ATK**.
5. **`canCo` (Căn Cơ)** — khuếch đại sản lượng Chu Thiên, **Kháng Bạo** & bổ trợ **DEF**.

#### A. Giá trị khởi đầu & Trần chỉ số cơ bản
- **Khởi đầu (`StatBlock.randomStarter`):** Mỗi chỉ số trong 5 chỉ số được random độc lập `rng.nextInt(2, 7) / 10.0`, tức nằm trong khoảng **`0.2` đến `0.6`** (giá trị fallback mặc định của struct là `0.4`).
- **Trần chỉ số gốc (`statCapFor(major, sub)`):**
  - `Phàm Trần Chặng 1` (trước khi nhập môn): trần rèn luyện tại thôn là `PHAM_TRAN_STAGE1_STAT_CAP = 10.0`.
  - Công thức chung theo cảnh giới:
    ```text
    statCap = realmDef.baseStatCap * (if (major.hasSubRealms) sub.capMultiplier else 1.0)
    ```
  - Lưu ý: Mọi hành động tăng chỉ số gốc (`Làm Thuê`, `Ăn Linh Thảo`, `Uống Đan Tẩy Tủy`, `Đột Phá`) đều bị chặn không vượt quá `statCap` của cảnh giới hiện tại (`min(cap, base + gain)`).

#### B. Công thức tính Chỉ số Tổng (`GameFormulas.computeStats`)
> *Ghi chú kiến trúc:* Từ bản nâng cấp chống lạm phát `33x`, sức mạnh tổng hợp của nhân vật (`total`) kết hợp **chỉ số gốc (`clampedBase`)**, **chỉ số phẳng (`flatBonus`)**, **thưởng `% statCap` từ Trang Bị / Bộ Trang Bị**, và **thưởng `% tổng chỉ số` từ Bộ Võ Học (`martialSets`)**. Các chỉ số tổng này được quy đổi trực tiếp thành **5 Chỉ số Chiến Đấu (ATK, DEF, HP, Né Tránh, Bạo Kích)** phục vụ hệ thống **Lịch Luyện & Thí Luyện (Mục 2.10)**. *(Lưu ý: `QI_BLOOD_BONUS_PCT_PER_POINT = 0.0`, nên Nén Khí Huyết và Bổ Nguyên Tái Tạo chỉ quy đổi Nội Kình khởi đầu `qiBlood / 999.0` và tích lũy `compressedQiBloodPeak` mở khóa Thập Tuyệt Trọng 10, không cộng thêm `%` vào Ngũ Đại Căn Cốt.)*

```text
1. clampedBase = min(baseStats, statCap)

2. flatBonus =
     Σ EquipmentEquipped.effectiveStatBonus(tier, enhanceLevel)      // 7 ô trang bị (phần phẳng)
   + Σ EquipmentSetTier.statBonus (với các mốc 2 / 4 / 6 / 7 món đủ) // Bộ trang bị (phần phẳng)
   + Σ PermanentMastery.statBonus                                    // Bí tịch đã đạt Cấp 10 Viên Mãn (40,000,000 EXP) + Bộ Võ Học hoàn thành
   + Σ HungManualsOnPedestal(chưa Viên Mãn).statBonus * (0.8 + 0.2 * masteryStage(xp).multiplier)
   + CoreBanMenh(nếu đã kích hoạt & chưa Viên Mãn).statBonus * (0.8 + 0.2 * masteryStage(coreXp).multiplier)

3. equipmentStatCapBonus =
     Σ (statCap * EquipmentEquipped.effectiveStatCapPct(tier, enhanceLevel) / 100.0)
   + Σ (statCap * EquipmentSetTier.statCapBonusPct / 100.0)

4. qiBloodPercentBonus = 0.0%   // GameCatalog.QI_BLOOD_BONUS_PCT_PER_POINT = 0.0 (nén Khí Huyết không cộng % chỉ số)

5. preSetTotal = clampedBase + flatBonus + equipmentStatCapBonus

6. martialSetTotalPctBonus = Σ CompletedMartialSet.totalStatsBonusPct (+5% .. +35%, cộng dồn tối đa theo các bộ đã Viên Mãn)

7. total = preSetTotal * (1.0 + martialSetTotalPctBonus / 100.0)
```

---

### 1.4. Công Thức Sinh Lực, Thể Lực, Độ No, Tự Động Sinh Tồn & Hồi Phục

#### A. Sinh Lực Tối Đa (`maxHp`)
```text
subRealmBonusScale = if (realmDef.hasSubRealms) 1.0 + subRealm.order * 0.08 else 1.0
thePhachCapRatio = clamp(total.thePhach / statCap, 0.0, 1.0)
thePhachMaxHpPct = 80.0 * thePhachCapRatio   // +0.8% mỗi 1% trần cảnh giới (tối đa +80%)

baseMaxHp = (realmDef.baseMaxHp * subRealmBonusScale)
          + Σ(eqMaxHpBonus) + Σ(eqSetMaxHpBonus)
          + max(0.0, total.thePhach - 1.0) * 6.0

thapTuyetHpScale = if (subRealm == SubRealm.TRONG_10) 1.20 else 1.0

maxHp = baseMaxHp * (1.0 + (permanentMastery.maxHpBonusPct + thePhachMaxHpPct) / 100.0) * thapTuyetHpScale
```

#### B. Tốc Độ Hồi Phục (`hpRegenPerSec`, `staminaRegenPerSec`)
```text
hpRegenPerSec = 0.09 (BASE_HP_REGEN_PER_SEC)
              + activeMartialHpRegen        (các bí tịch đang treo chưa Viên Mãn + Bản Mệnh chưa Viên Mãn)
              + permMastery.hpRegenBonus    (bí tịch đã Viên Mãn + Bộ Võ Học hoàn thành)
              + Σ eqHpRegen                 (trang bị đang mặc có scale tier & cường hóa)
              + eqSetHpRegen                (kích hoạt bộ trang bị)
              + max(0.0, total.thePhach - 1.0) * 0.004
              + estate.hpRegenBonus

staminaRegenPerSec = 0.09 (BASE_STAMINA_REGEN_PER_SEC)
                   + activeMartialStamRegen
                   + permMastery.staminaRegenBonus
                   + Σ eqStamRegen
                   + eqSetStamRegen
                   + max(0.0, total.thanPhap - 1.0) * 0.005
                   + estate.staminaRegenBonus
```
- **Hệ số khi thực thi theo trạng thái (`effectiveActivityHpRegenPerSec`, `effectiveActivityStaminaRegenPerSec`):**
  - Nếu đang nằm `Giường Nghỉ Ngơi` (`RESTING_ON_BED`):
    - `bedRestHpMultiplier(estateLevel) = 2.0 + (estateLevel - 1) * 0.25` *(Cấp 1 = `2.0x`, Cấp 10 = `4.25x`)*.
    - `bedRestStaminaMultiplier(estateLevel) = 2.2 + (estateLevel - 1) * 0.25` *(Cấp 1 = `2.2x`, Cấp 10 = `4.45x`)*.
  - Ngược lại (`IDLE` / `MEDITATING_ON_MAT`): `bedMult = 1.0`.
  - **Tốc độ hồi thực tế = `regenPerSec * bedMult * effectiveRecoveryMultiplier(state)`**.

#### C. Độ No (`satiety`), Phạt Đói 5 Mốc & Rút Sinh Lực (`advanceSatietyAndStarvation`)
- **Hệ số giảm tiêu hao Độ No từ Tiểu Viện:**
  `satietyDecayMultiplier = (1.0 - estate.satietyDecayReductionPct / 100.0).coerceIn(0.2, 1.0)`
- **Tốc độ tụt Độ No gốc theo ngày game (`satietyDecayPerGameDay`) & Rút HP khi đói (`starvationHpDrainPerGameDay`):**
  - `SATIETY_DAYS_TO_ZERO = 7.0` -> Độ No tụt đồng nhất **`100.0 / 7.0 ≈ 14.2857 / ngày game`** *(~`0.5952 / giây` trước hệ số Tiểu Viện)* ở **tất cả 7 Đại Cảnh Giới** (từ 100 xuống 0 sau đúng 7 ngày game ở Tiểu Viện Cấp 1).

| Đại Cảnh Giới | Tụt Độ No / ngày game (24s thực) | Hút Sinh Lực / ngày game khi Độ No = 0 (chỉ Online, giữ tối thiểu `1.0 HP`) |
| :--- | :--- | :--- |
| **Phàm Trần** | `-14.2857` (`100 / 7`) | `-10.0 HP` |
| **Minh Kình** | `-14.2857` (`100 / 7`) | `-20.0 HP` |
| **Ám Kình** | `-14.2857` (`100 / 7`) | `-40.0 HP` |
| **Tông Sư** | `-14.2857` (`100 / 7`) | `-80.0 HP` |
| **Đại Tông Sư** | `-14.2857` (`100 / 7`) | `-150.0 HP` |
| **Hậu Thiên** | `-14.2857` (`100 / 7`) | `-300.0 HP` |
| **Tiên Thiên** | `-14.2857` (`100 / 7`) | `-600.0 HP` |

- **Hệ số hiệu suất hoạt động 5 mốc theo Độ No (`satietySpeedMultiplier` / `effectiveRecoveryMultiplier`):**
  - `satiety >= 30.0%`: **`1.00x`** (100% hiệu suất bình thường — phạt `0%`).
  - `20.0% <= satiety < 30.0%`: **`0.30x`** (giảm `70%` tốc độ hồi phục, Chu Thiên, Làm Thuê, Khảo Hạch, Đài Treo, Lịch Luyện).
  - `10.0% <= satiety < 20.0%`: **`0.15x`** (giảm `85%` tốc độ).
  - `5.0% <= satiety < 10.0%`: **`0.10x`** (giảm `90%` tốc độ).
  - `satiety < 5.0%` (bao gồm `0.0%` `ĐÓI`): **`0.01x`** (giảm `99%` tốc độ mọi hoạt động kể trên). *(Khi Offline, Độ No bị khóa tối thiểu `1.0` nếu trước đó `> 0`, không tụt về `0.0` và không bị trừ HP đói; hiệu suất tích phân chính xác qua từng dải `[30, 20, 10, 5]` bằng `effectiveActivitySecondsForInterval`.)*

#### D. Cơ Chế Tự Động Sinh Tồn & Lặp Việc (`Auto-Sustain` & `Auto-Loop`)
Mở khóa ngay từ **Tiểu Viện Cấp 1** (và áp dụng đồng nhất khi Nhập Môn Võ Quán):
1. **Tự động Ăn Uống (`autoSustainEnabled = true`):**
   - Mỗi tick kiểm tra nếu `satiety < 30.0`: hệ thống tự tìm trong túi đồ vật phẩm có `satietyRestore > 0` gồm `Món ăn (foods)`, `Nông sản ăn được (crops)` hoặc `Đan/Thịt hồi Độ No (consumables)`, **sắp xếp theo giá trị quy đổi (`priceCopper` / `cropSellCopper`) tăng dần để dùng món rẻ nhất trước**, cộng HP/TL/Độ No/Tu Vi tương ứng.
2. **Tự động Nghỉ Ngơi <-> Hành Động (`autoRestResumeActivity`):**
   - Khi đang **Hành Công Bồ Đoàn**, **Làm Thuê Thôn (`isAutoRepeatJob = true`)**, **Khảo Hạch Võ Quán (`isAutoRepeatExam = true`)**, hoặc **Lịch Luyện (`isAutoExpedition = true`)** mà Thể Lực hiện tại không đủ cho 1 lượt kế tiếp:
     - Lưu loại tác vụ đang chạy vào `suspendedActivityForRest`, tự động chuyển sang **`Giường Nghỉ Ngơi` (`RESTING_ON_BED`)**.
     - Khi Thể Lực hồi đạt **`>= 90%` (`stamina >= 90.0`)**: tự động rời Giường và khôi phục lại tác vụ đã lưu (Bồ Đoàn / Làm Thuê / Khảo Hạch / Lịch Luyện).
3. **Tự động lặp Nghề Làm Thuê & Khảo Hạch:**
   - **`isAutoRepeatJob = true`:** Tự động nhận lại nghề vừa hoàn thành ngay lập tức khi đủ Thể Lực (`>= job.staminaCost`), chỉ dừng khi hết Thể Lực (chuyển sang Giường Nghỉ nếu bật Auto-Sustain) hoặc khi nghề đạt **Cấp 10 của Bậc hiện tại** mà chưa đủ Đại Cảnh Giới để tiến hóa sang Bậc tiếp theo.
   - **`isAutoRepeatExam = true`:** Tự động đăng ký lại **Khảo Hạch Võ Quán (`10s`, `9 Bạc`, `30 TL`)** liên tục khi hoàn tất, tự động dừng khi hết tiền (`< 9 Bạc`) hoặc khi tấn thăng **Cấp 10 (`Quán Chủ`)**.

---

### 1.5. Công Thức Sản Lượng Tu Luyện Chu Thiên (`calculateCycleYield`)
- **Thời gian 1 Chu Thiên (`chuThienDurationSec`, co giãn theo Thân Pháp):**
  - Chuẩn nền `CHU_THIEN_DURATION_SEC = 9.0` giây, rút ngắn tuyến tính theo tỷ lệ đạt trần của `total.thanPhap`:
  - `chuThienDurationSec = max(4.5, 9.0 * (1.0 - 0.5 * clamp(total.thanPhap / statCap, 0.0, 1.0)))` *(tối thiểu `4.5s`/vòng khi Thân Pháp chạm trần)*.
- **Hệ số tốc độ Chu Thiên:**
  ```text
  effectiveCultivationSpeedMultiplier =
      (1.0 + (permMastery.cultivationSpeedBonusPct + estate.cultivationSpeedBonusPct + activeCookingSpeedBuffPct) / 100.0)
      * effectiveRecoveryMultiplier
  ```
  *(Trong đó `activeCookingSpeedBuffPct` nhận được khi nấu 4 món ăn Ngũ Phẩm -> Cửu Phẩm của Bếp Lửa: `300s`/lần, cộng dồn tối đa `COOKING_SPEED_BUFF_MAX_SEC = 600s` và lấy `max(activePct, recipePct)`.)*
- **Thể Lực tiêu hao mỗi Chu Thiên (`cycleStaminaCost`):**
  - Gốc theo Đại Cảnh Giới: Phàm Trần (Bồ Đoàn): `4.0` (ngoài Bồ Đoàn: `0.0`) | Minh Kình: `5.0` | Ám Kình: `7.0` | Tông Sư: `9.0` | Đại Tông Sư: `12.0` | Hậu Thiên: `15.0` | Tiên Thiên: `18.0`.
  - Giảm theo tỷ lệ đạt trần Thể Phách: `cycleStaminaDiscountPct = 25.0 * clamp(total.thePhach / statCap, 0.0, 1.0)` -> **`cycleStaminaCost = baseCost * (1.0 - cycleStaminaDiscountPct / 100.0)`** (giảm tối đa `-25%`).
- **Sản lượng mỗi Chu Thiên (`calculateCycleYield`):**
  1. **Khi chưa Khai Mạch:** `0.0`.
  2. **Khi đang ở Phàm Trần (đã Khai Mạch):**
     - `cycleYieldEstimate = 1.0 + voQuanTrainingBuff(state)`, trong đó `voQuanTrainingBuff = 0.4 * sectRank` (nếu đã nhập môn Võ Quán).
     - Thực tế trong tick Bồ Đoàn Phàm Trần cộng vào Tinh Chất: `essenceGain = 49.5 + voQuanTrainingBuff * 20.0`, sau đó quy đổi **`99.0 Tinh Chất = 1 Khí Huyết`**.
  3. **Từ Minh Kình trở đi:**
     - Lấy tập bí tịch ứng viên = `(Các môn đang treo trên Đài) ∪ (Các môn đã Viên Mãn Cấp 10)`, loại trừ Bản Mệnh:
       - **`congPhapPower`** = Tổng **Top 3 Công Pháp** cao nhất theo: `def.baseCycleYield * def.rarity.multiplier * masteryStage(xp).multiplier` **+** phần của **Bản Mệnh** (nếu đã kích hoạt): `coreDef.baseCycleYield * coreRarity.multiplier * masteryStage(coreXp).multiplier`.
       - **`voKyPower`** = Tổng **Top 4 Võ Kỹ** cao nhất theo: `def.baseCycleYield * (0.45 + 0.15 * def.rarity.multiplier) * masteryStage(xp).multiplier * 0.6`.
       - **`biThuatPower`** = Tổng **Top 2 Bí Thuật** cao nhất theo: `def.baseCycleYield * (0.50 + 0.12 * def.rarity.multiplier) * masteryStage(xp).multiplier * 0.55`.
     - `rawBase = max(2.0, congPhapPower + voKyPower + biThuatPower)`
     - `mindMultiplier = 1.0 + (totalStats.canCo * 0.013) + (totalStats.ngoTinh * 0.022)`
     - `realmScaling`: `PHAM_TRAN: 1.0`, `MINH_KINH: 0.80`, `AM_KINH: 1.12`, `TONG_SU: 0.76`, `DAI_TONG_SU: 1.02`, `HAU_THIEN: 0.80`, `TIEN_THIEN: 1.06`.
     - **Sản lượng cuối = `max(1.0, rawBase * mindMultiplier * realmScaling)`**.

---

## 2. Cơ Chế Nâng Cấp & Tiến Trình (Progression Formulas)

### 2.1. Hệ Thống 7 Đại Cảnh Giới & 10 Tiểu Cảnh Giới (Trọng)

#### A. Thông số nền 7 Đại Cảnh Giới (`MajorRealm`)

| Thứ tự | Đại Cảnh Giới | Nguồn Tu Vi | `baseStatCap` | Thọ Nguyên (`lifespanYears`) | `baseMaxHp` | `cycleStaminaCost` | `realmScaling` |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 0 | **Phàm Trần** *(không chia Trọng)* | `Khí Huyết` (khóa trước Khai Mạch) | `10.0` | `80` năm | `100.0` | `4.0` (Bồ Đoàn) | `1.0` |
| 1 | **Minh Kình** | `Nội Kình` | `10.0` | `90` năm | `220.0` | `5.0` | `0.80` |
| 2 | **Ám Kình** | `Nội Kình` | `330.0` | `105` năm | `420.0` | `7.0` | `1.12` |
| 3 | **Tông Sư** | `Hóa Kình` | `10,890.0` | `125` năm | `780.0` | `9.0` | `0.76` |
| 4 | **Đại Tông Sư** | `Hóa Kình` | `359,370.0` | `150` năm | `1,400.0` | `12.0` | `1.02` |
| 5 | **Hậu Thiên** | `Chân Khí` | `11,859,210.0` | `200` năm | `2,600.0` | `15.0` | `0.80` |
| 6 | **Tiên Thiên** | `Chân Khí` | `391,353,930.0` | `300` năm | `5,000.0` | `18.0` | `1.06` |

*(Ghi chú: `baseStatCap` tăng theo cấp số nhân `33x` từ Minh Kình `10 -> 330 -> 10,890 -> 359,370 -> 11,859,210 -> 391,353,930`.)*

#### B. Hệ số 10 Trọng (`SubRealm`) & Yêu cầu Tu Vi Đột Phá (`breakthroughRequirement`)

| Trọng (`order`) | Nhóm Giai Đoạn | `capMultiplier` | `subRealmMaxHpScale` | Minh Kình (`Nội Kình`) | Ám Kình (`Nội Kình`) | Tông Sư (`Hóa Kình`) | Đại Tông Sư (`Hóa Kình`) | Hậu Thiên (`Chân Khí`) | Tiên Thiên (`Chân Khí`) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Trọng 1** (`0`) | Sơ Kỳ | `1.0x` | `1.00x` | `36` | `520` | `240` | `2,100` | `480` | `4,500` |
| **Trọng 2** (`1`) | Sơ Kỳ | `2.0x` | `1.08x` | `60` | `660` | `360` | `2,550` | `740` | `5,500` |
| **Trọng 3** (`2`) | Sơ Kỳ | `3.0x` | `1.16x` | `88` | `820` | `510` | `3,050` | `1,050` | `6,600` |
| **Trọng 4** (`3`) | Trung Kỳ | `4.5x` | `1.24x` | `125` | `1,010` | `680` | `3,620` | `1,440` | `7,900` |
| **Trọng 5** (`4`) | Trung Kỳ | `6.0x` | `1.32x` | `175` | `1,220` | `880` | `4,250` | `1,880` | `9,400` |
| **Trọng 6** (`5`) | Trung Kỳ | `7.5x` | `1.40x` | `235` | `1,480` | `1,120` | `4,920` | `2,420` | `12,000` |
| **Trọng 7** (`6`) | Hậu Kỳ *(Cửu Cực)* | `9.5x` | `1.48x` | `300` | `1,780` | `1,420` | `5,650` | `3,050` | `15,000` |
| **Trọng 8** (`7`) | Hậu Kỳ *(Cửu Cực)* | `11.5x` | `1.56x` | `360` | `1,940` | `1,580` | `6,220` | `3,420` | `18,500` |
| **Trọng 9** (`8`) | Hậu Kỳ *(Cửu Cực)* | `13.5x` | `1.64x` | `420` | `2,100` | `1,750` | `6,800` | `3,800` | `22,000` |
| **Trọng 10** (`9`) | Đỉnh Phong *(Thập Tuyệt)* | `16.5x` | `1.72x` *(+20% HP)* | `500` | `2,500` | `2,100` | `7,800` | `4,600` | `28,000` |

*(Ví dụ `statCap` tại Minh Kình: Trọng 1 = `10`, Trọng 9 = `135`, Trọng 10 = `165`; tại Ám Kình Trọng 1 = `330`, Trọng 9 = `4,455`, Trọng 10 = `5,445`.)*

---

### 2.2. Điều Kiện Mở Khóa, Quy Đổi Đột Phá & Bổ Nguyên Tái Tạo (`executeBreakthrough`)

1. **Phàm Trần Chặng 1 -> Khai Mạch (Mở khóa Khí Huyết):**
   - **Nhập môn Thanh Vân Võ Quán:** Ngũ Đại Căn Cốt tối thiểu `10.0 / 10.0` toàn bộ 5 chỉ số (`hasAllBaseStatsStage1Max`) + `10 Bạc` (`10,000 Đồng`). Thưởng nhập môn: bí tịch `Bát Đoạn Cẩm` + `3x Tráng Cốt Khí Huyết Đan`.
   - **Khai Mạch (`completeKhaiMach`):** Đã nhập môn + `Bát Đoạn Cẩm` đạt Cấp 2 Thuần Thục (`1,000 EXP`) + sở hữu đủ 3 món trong `Bộ Vật Phẩm Khai Mạch` (`Huyết Mạch Thảo`, `Thông Khiếu Khai Mạch Đan`, `Tĩnh Tâm Ngưng Khí Hương` — tổng `7,000 Đồng`). Tiêu hao cả 3 món để mở thanh **Khí Huyết (`0..999`)**.
2. **Phàm Trần -> Minh Kình Nhất Trọng (Cảnh báo Nén Khí Huyết & Thập Tuyệt):**
   - Điều kiện: Đã Khai Mạch + Có ít nhất 1 Tâm Pháp (`CONG_PHAP`) và sở hữu bí tịch/Bản Mệnh đạt từ **Nhị Phẩm** trở lên + `Khí Huyết >= 100`.
   - **Quy tắc Cảnh Báo Trước Đột Phá (`requiresQiBloodWarning = cultivationProgress < 999.0`):** Trước khi xác nhận đột phá khỏi Phàm Trần khi Khí Huyết chưa đạt `999`, giao diện **bắt buộc hiển thị cảnh báo**:
     - Mỗi `999 Khí Huyết` quy đổi tối đa thành `1.000 Nội Kình` khởi đầu (`qiBlood / 999.0`), và giá trị `compressedQiBloodPeak` là điều kiện bắt buộc để mở **Thập Tuyệt (Trọng 10)** ở các cảnh giới sau (`150 / 300 / 500 / 700 / 850 / 999`). *(Theo `QI_BLOOD_BONUS_PCT_PER_POINT = 0.0`, Khí Huyết không cộng `%` vào 5 chỉ số Căn Cốt.)*
     - Nếu đột phá sớm, vẫn có thể bù mốc `compressedQiBloodPeak` ở cảnh giới sau thông qua cơ chế **Bổ Nguyên Tái Tạo** (Mục 2.2.6).
   - Quy đổi: Chốt `lockedQiBloodBonusPct = 0.0` và `compressedQiBloodPeak = max(compressedQiBloodPeak, floor(qiBlood))`, quy đổi `Nội Kình khởi đầu = qiBlood / 999.0` (tối đa `1.000 Nội Kình`), `+50 Danh Vọng`, hồi đầy HP/TL, tự động tiến hóa các Nghề đủ điều kiện.
3. **Đột phá Tiểu Cảnh Giới (`Trọng 1 -> Trọng 9` cùng Đại Cảnh Giới):**
   - Điều kiện: `Tu Vi >= effectiveBreakthroughReq` *(được giảm tối đa `-20%` nhờ Lực Đạo: `req * (1.0 - 0.20 * clamp(total.lucDao / statCap, 0.0, 1.0))`)* + Phẩm cấp bí tịch hỗ trợ Đại Cảnh Giới hiện tại.
   - Kết quả: Trừ `effectiveBreakthroughReq` Tu Vi (giữ phần dư), `+2.0` cả 5 chỉ số gốc (chặn trần mới), `+20 Danh Vọng`, hồi đầy HP/TL.
4. **Đột phá Đại Cảnh Giới Chuẩn (từ `Trọng 9` hoặc `Trọng 10` sang `Đại Cảnh Giới kế Trọng 1`):**
   - Điều kiện: `Tu Vi >= effectiveBreakthroughReq` + Bí tịch đạt phẩm cấp hỗ trợ Đại Cảnh Giới mục tiêu (`NHAT_PHAM->Phàm Trần`, `NHI/TAM->Minh Kình`, `TU->Ám Kình`, `NGU->Tông Sư`, `LUC->Đại Tông Sư`, `THAT/BAT->Hậu Thiên`, `CUU/THAP->Tiên Thiên`).
   - Quy đổi Tu Vi:
     - Cùng loại tài nguyên (`Minh Kình -> Ám Kình`, `Tông Sư -> Đại Tông Sư`, `Hậu Thiên -> Tiên Thiên`): `cultivationProgress - req`.
     - Chuyển tầng tài nguyên (`Ám Kình -> Tông Sư`, `Đại Tông Sư -> Hậu Thiên`): `cultivationProgress / 100.0`.
   - Thưởng: `+4.0` cả 5 chỉ số & `+80 Danh Vọng` (nếu lên từ Trọng 9); `+6.0` cả 5 chỉ số & `+120 Danh Vọng` (nếu lên từ Trọng 10).
5. **Đột phá Cửu Cực - Thập Tuyệt (`Trọng 9 -> Trọng 10` tại 6 Đại Cảnh Giới):**
   - Áp dụng khi đang ở `Trọng 9`, tiêu hao `req` Tu Vi + Đan Hộ Tâm tương ứng, thưởng `+150 Danh Vọng`, mở trần `16.5x`, `+20% MaxHP`, và cộng thẳng `bonusStatReward`:

| Đại Cảnh Giới | Ngũ Đại Căn Cốt Tối Thiểu | Bí Tịch Viên Mãn & Phẩm Tối Thiểu | Bản Mệnh Bậc Tối Thiểu | Nén Khí Huyết Phàm Trần | Đan Dược Tiêu Hao | Thưởng Cộng 5 Chỉ Số Gốc |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Minh Kình** | `135` | `2` môn • Tam Phẩm+ | Bậc `2+` | `>= 150` | `1x Ngưng Ám Phá Cảnh Đan` | `+30` |
| **Ám Kình** | `4,455` | `4` môn • Tứ Phẩm+ | Bậc `4+` | `>= 300` | `1x Tẩy Tủy Kim Đan` | `+990` |
| **Tông Sư** | `147,015` | `6` môn • Ngũ Phẩm+ | Bậc `5+` | `>= 500` | `1x Long Hổ Phá Cảnh Đan` | `+32,670` |
| **Đại Tông Sư** | `4,851,495` | `8` môn • Lục Phẩm+ | Bậc `6+` | `>= 700` | `1x Thiên Địa Tạo Hóa Tẩy Tủy Đan` | `+1,078,110` |
| **Hậu Thiên** | `160,099,335` | `10` môn • Bát Phẩm+ | Bậc `8+` | `>= 850` | `1x Cửu Tiêu Căn Cốt Thần Đan` | `+35,577,630` |
| **Tiên Thiên** | `5,283,278,055` | `12` môn • Thập Tuyệt | Bậc `9+` | `>= 999` | `2x Thái Ất Quy Chân Đan` | `+1,174,061,790` |

6. **Cơ Chế "Bổ Nguyên Tái Tạo" (Cứu vãn Nén Khí Huyết ở Cảnh Giới Sau):**
   - Áp dụng khi `majorRealm >= MINH_KINH` và `compressedQiBloodPeak < 999.0`.
   - Người chơi sử dụng **Đan Tẩy Tủy Cực Phẩm** hoặc **Linh Dược Thập Tuyệt** trực tiếp trong dialog *Bổ Nguyên Tái Tạo* (mở từ màn `Căn Cốt`) để bù đắp chỉ số Nén Khí Huyết `compressedQiBloodPeak` còn thiếu phục vụ mở khóa **Thập Tuyệt Trọng 10** (tự cắt lượng dùng đúng mức chạm trần `999.0`):
     - `compressedQiBloodPeak = min(999.0, compressedQiBloodPeak + usedQty * gainPerUnit)`
     - `lockedQiBloodBonusPct = 0.0` *(chỉ bù mốc Khí Huyết nén mở khóa Thập Tuyệt, không cộng `%` chỉ số)*.

| Vật phẩm sử dụng cho Bổ Nguyên Tái Tạo | Phân loại | Bù Nén Khí Huyết (`compressedQiBloodPeak`) | Ghi chú |
| :--- | :--- | :--- | :--- |
| `pill_tay_tuy_kim` — **Tẩy Tủy Kim Đan** | Đan Tẩy Tủy (5P) | `+30` điểm/viên | Tích hợp cắt trần tại `999.0` |
| `pill_thien_dia_tay_tuy` — **Thiên Địa Tạo Hóa Tẩy Tủy Đan** | Đan Tẩy Tủy (6P) | `+60` điểm/viên | Tích hợp cắt trần tại `999.0` |
| `pill_cuu_tieu_can_cot` — **Cửu Tiêu Căn Cốt Thần Đan** | Đan Tẩy Tủy (9P) | `+120` điểm/viên | Tích hợp cắt trần tại `999.0` |
| `crop_tu_kim_lien` — **Tử Kim Đạo Liên** | Linh Dược Thập Tuyệt (10P) | `+150` điểm/cây | Tích hợp cắt trần tại `999.0` |
| `crop_tien_thao_tu_tien` — **Tiên Thảo Tu Tiên** | Tiên Thảo Thập Tuyệt (10P) | `+300` điểm/cây | Tích hợp cắt trần tại `999.0` |

---

### 2.3. Hệ Thống Võ Học: Thuần Thục Bí Tịch, Đài Tự Động Treo & Bản Mệnh

#### A. 10 Cấp Thuần Thục Bí Tịch (`MASTERY_STAGE_THRESHOLDS` — Lũy tiến x5)
- Ngưỡng cấp `N` (`2..9`): `100 * 5^(N - 2)` (`100 -> 7,812,500 EXP`), riêng Cấp 10 Viên Mãn là **`40,000,000 EXP`** (`MASTERY_MAX_XP`).
- Hệ số sức mạnh khi ở cấp `N`: `multiplier = 1.0 + (N - 1) * 0.15` (Cấp 1 = `1.0x`, Cấp 10 Viên Mãn = `2.50x`).
- Khi đạt `40,000,000 EXP` (Cấp 10 Viên Mãn): tự tháo riêng bí tịch vừa Viên Mãn khỏi Đài (trên Đài đa ô, các ô còn lại tiếp tục chạy bình thường), **khắc vĩnh viễn 100% chỉ số** lên nhân vật dù không treo, và mở điều kiện kích hoạt **Bộ Võ Học** (thưởng thêm **`+5% .. +35%` tổng chỉ số**).

| Cấp Thuần Thục | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 (Viên Mãn) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Mốc EXP đạt cấp** | `< 100` | `100` | `500` | `2,500` | `12,500` | `62,500` | `312,500` | `1,562,500` | `7,812,500` | **`40,000,000`** |
| **Hệ số `multiplier`** | `1.00x` | `1.15x` | `1.30x` | `1.45x` | `1.60x` | `1.75x` | `1.90x` | `2.05x` | `2.20x` | **`2.50x`** |

#### B. Đài Tự Động Treo 10 Cấp (`pedestalLevels`) & Hoàn Quỹ 50%
- **Công thức EXP/giây nhận được cho mỗi bí tịch trên Đài:**
  ```text
  mindFactor = 1.0 + ln(1.0 + max(0.0, totalStats.ngoTinh)) * 0.25
  expPerSec = (pedestalDef.expPerSec * mindFactor) / manual.rarity.masteryXpScale
  ```
  *(Trong đó `masteryXpScale` từ 1->10 Phẩm lần lượt là: `1.0, 1.15, 1.35, 1.55, 1.8, 2.1, 2.5, 2.9, 3.5, 4.2` — giúp một cuốn bí tịch mất từ ~5 phút ở sơ cấp đến ~2–4 giờ ở Thập Tuyệt để đạt Viên Mãn).*
- **Chi phí Đồng mỗi giây & Cơ chế Hoàn Quỹ `50%` (Tháo / Hết Quỹ) vs `100%` (Rút Quỹ):**
  - Chi phí mỗi giây: `số_ô_đang_treo * pedestalDef.costPerSecCopper` (trừ dần từ `pedestalFundCopper`).
  - **Tháo thủ công từng bí tịch (`unmountPedestalManual`):** Chia đều phần quỹ hiện tại theo số bí tịch đang treo (`slotShare = pedestalFundCopper / hungCount`), **hoàn trả `50%` (`floor(slotShare * 0.5)`)** vào `totalCopper` và giữ lại `pedestalFundCopper - slotShare` cho các ô còn lại tiếp tục chạy.
  - **Hết quỹ tự động dừng hoặc tự tháo khi hết tiền:** Hoàn trả `50%` phần quỹ lẻ còn dư; riêng nút **`Rút Quỹ`** khi tháo hết hoàn trả **`100%`** quỹ chưa dùng.

| Cấp | Tên Đài | Số Ô | EXP Nền / giây | Hao Đồng / s / ô | Phí Nâng Cấp (từ cấp trước) | Yêu Cầu Cảnh Giới |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | Đài Treo Mộc Đàn | `1` | `15` | `5 Đồng` | `0 Đồng` | Phàm Trần |
| **2** | Đài Treo Thanh Thạch | `1` | `60` | `25 Đồng` | `8 Bạc` (`8,000`) | Phàm Trần |
| **3** | Đài Treo Minh Kình Trận | `1` | `250` | `120 Đồng` | `35 Bạc` (`35,000`) | Minh Kình |
| **4** | Đài Treo Song Mạch | `2` | `1,000` | `600 Đồng` | `120 Bạc` (`120,000`) | Minh Kình |
| **5** | Đài Treo Ám Kình Đàn | `2` | `4,500` | `3 Bạc` (`3,000`) | `450 Bạc` (`450,000`) | Ám Kình |
| **6** | Đài Treo Tông Sư Các | `2` | `20,000` | `15 Bạc` (`15,000`) | `1 Vàng 500 Bạc` | Tông Sư |
| **7** | Đài Treo Huyền Ngọc Đài | `2` | `85,000` | `80 Bạc` (`80,000`) | `4 Vàng 500 Bạc` | Đại Tông Sư |
| **8** | Đài Treo Tam Tài Đạo Đàn | `3` | `350,000` | `400 Bạc` (`400,000`) | `12 Vàng` | Hậu Thiên |
| **9** | Đài Treo Cửu Tiêu Trận | `3` | `1,000,000` | `2 Vàng` (`2,000,000`) | `25 Vàng` | Hậu Thiên |
| **10** | Đài Treo Thập Tuyệt Tiên Đàn | `3` | `2,500,000` | `10 Vàng` (`10,000,000`) | `50 Vàng` | Tiên Thiên |

#### C. Tiến Hóa Công Pháp Bản Mệnh: `Cửu Tiêu Thập Tuyệt Quyết` (`coreMartialDefForTier`, Bậc 1..10)
- **Công thức chỉ số theo Bậc `T` (`1..10`):**
  - `rarity = ItemRarity.fromTier(T)` (Phẩm `T`).
  - `baseCycleYield = 3.5 * rarity.multiplier`.
  - `statBonus`: `Lực Đạo = Thân Pháp = Thể Phách = Ngộ Tính = 1 + T²`, `Căn Cơ = 2 + T²`.
  - `hpRegenBonus = 0.03 * T`, `staminaRegenBonus = 0.03 * T`.

| Tiến Hóa | Cảnh Giới Yêu Cầu | Bí Tịch Viên Mãn | Căn Cốt Tối Thiểu | Đan Dược Tiêu Hao | Ngân Lượng |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Bậc 1 -> 2** | Minh Kình Trọng 1 | `1` môn | `10` | `1x Xích Huyết Ngưng Tủy Đan` | `5 Bạc` |
| **Bậc 2 -> 3** | Minh Kình Trọng 5 | `2` môn | `45` | `1x Tụ Kình Đan` | `25 Bạc` |
| **Bậc 3 -> 4** | Ám Kình Trọng 1 | `3` môn | `165` | `1x Ngưng Ám Phá Cảnh Đan` | `90 Bạc` |
| **Bậc 4 -> 5** | Ám Kình Trọng 5 | `5` môn | `1,485` | `1x Tẩy Tủy Kim Đan` | `280 Bạc` |
| **Bậc 5 -> 6** | Tông Sư Trọng 1 | `7` môn | `5,445` | `1x Long Hổ Phá Cảnh Đan` | `850 Bạc` |
| **Bậc 6 -> 7** | Đại Tông Sư Trọng 1 | `9` môn | `179,685` | `1x Thiên Địa Tạo Hóa Tẩy Tủy Đan` | `2 Vàng 400 Bạc` |
| **Bậc 7 -> 8** | Hậu Thiên Trọng 1 | `12` môn | `5,929,605` | `1x Cửu Tiêu Căn Cốt Thần Đan` | `6 Vàng 500 Bạc` |
| **Bậc 8 -> 9** | Tiên Thiên Trọng 1 | `15` môn | `195,676,965` | `2x Cửu Tiêu Căn Cốt Thần Đan` | `18 Vàng` |
| **Bậc 9 -> 10** | Tiên Thiên Trọng 9 | `18` môn | `5,283,278,055` | `3x Thái Ất Quy Chân Đan` | `50 Vàng` |

---

### 2.4. Thanh Vân Võ Quán (10 Cấp Bậc) & Tàng Thư Các (10 Tầng)

#### A. Võ Quán (`sectRanks` — Chu kỳ thu phí/bổng lộc: `90.0s`, Nợ tối đa `3 tháng` khi Online -> trục xuất; Offline tối đa `2 kỳ` & không trục xuất)
- **Khảo Hạch Võ Quán (`practiceMartialHall`):** Tốn `9 Bạc` (`9,000 Đồng`) + `30 Thể Lực`, chạy trong `10.0s`, thưởng `+10 Cống Hiến`. Hỗ trợ bật lặp tự động `isAutoRepeatExam` (tự dừng khi hết tiền hoặc đạt Cấp 10 Quán Chủ; tự chuyển nằm Giường nếu hết Thể Lực khi bật Auto-Sustain).

| Bậc | Danh Hiệu | Cống Hiến Yêu Cầu | Học Phí / 90s | Bổng Lộc / 90s | Phúc Lợi Vật Phẩm / 90s |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | Ký Danh Đệ Tử | `0` | `3 Bạc` | `0` | `+1 Tráng Cốt Khí Huyết Đan` |
| **2** | Ngoại Môn Đệ Tử | `60` | `5 Bạc` | `0` | `+2 Tráng Cốt Khí Huyết Đan` |
| **3** | Nội Môn Đệ Tử | `140` | `8 Bạc` | `0` | `+3 Tráng Cốt Khí Huyết Đan` |
| **4** | Chân Truyền Đệ Tử | `260` | `12 Bạc` | `0` | `+1 Xích Huyết Ngưng Tủy Đan` |
| **5** | Chấp Sự | `420` | `18 Bạc` | `0` | `+1 Tụ Kình Đan` |
| **6** | Giáo Tập | `650` | `26 Bạc` | `0` | `+2 Tụ Kình Đan` |
| **7** | Đường Chủ | `950` | `Miễn phí` | `18 Bạc` | `+3 Tụ Kình Đan`, `+1 Thịt Hổ Cốt Quý` |
| **8** | Trưởng Lão | `1,350` | `Miễn phí` | `55 Bạc` | `+2 Ngọc Lộ Hóa Kình Đan`, `+1 Thịt Huyền Giao Long` |
| **9** | Phó Quán Chủ | `1,900` | `Miễn phí` | `140 Bạc` | `+2 Cửu Chuyển Chân Khí Đan`, `+1 Thịt Kỳ Lân Thượng Cổ` |
| **10** | Quán Chủ | `2,600` | `Miễn phí` | *(Sáp nhập)* | Tự động mở `Thanh Vân Võ Quán` tại **Sản Nghiệp** ở Cấp 1 (`20 Bạc/s`) |

- **Đãi Ngộ Đặc Biệt khi đạt Cảnh Giới Hậu Thiên+ (miễn toàn bộ học phí phàm trần):**
  - **Giáo Đầu (`HAU_THIEN`):** Mỗi `90s`: `+2 Vàng`, `+2 Cửu Chuyển Chân Khí Đan`, `+2 Thịt Huyền Giao Long`. Mỗi `1 Năm Game` (`360 ngày`): `+25 Vàng`, `+1 Cửu Tiêu Căn Cốt Thần Đan`, `+3 Thịt Kỳ Lân`.
  - **Khách Khanh Tôn Sư (`TIEN_THIEN`):** Mỗi `90s`: `+8 Vàng`, `+2 Thái Ất Quy Chân Đan`, `+2 Thịt Kỳ Lân`. Mỗi `1 Năm Game`: `+100 Vàng`, `+2 Hỗn Nguyên Ngộ Đạo Đan`, `+2 Cửu Tiêu Căn Cốt Thần Đan`.

#### B. Tàng Thư Các 10 Tầng (`libraryFloors`)

| Tầng | Tên Tầng | Cảnh Giới Tối Thiểu | Danh Vọng Yêu Cầu | Phẩm Bí Tịch |
| :--- | :--- | :--- | :--- | :--- |
| **1** | Nhập Môn Phàm Tục | Phàm Trần | `0` | Nhất Phẩm |
| **2** | Khai Mạch Tráng Cốt | Phàm Trần | `0` | Nhị Phẩm |
| **3** | Minh Kình Ngoại Lộ | Minh Kình | `40` | Tam Phẩm |
| **4** | Ám Kình Ẩn Tàng | Minh Kình Trọng 9 | `120` | Tứ Phẩm |
| **5** | Tông Sư Hóa Kình | Ám Kình | `250` | Ngũ Phẩm |
| **6** | Đại Tông Sư Điện | Tông Sư | `450` | Lục Phẩm |
| **7** | Thiên Cương Hộ Thể | Đại Tông Sư | `750` | Thất Phẩm |
| **8** | Thái Cổ Huyền Đàn | Hậu Thiên | `1,100` | Bát Phẩm |
| **9** | Tiên Thiên Đạo Các | Hậu Thiên Trọng 9 | `1,600` | Cửu Phẩm |
| **10** | Cấm Địa Truyền Thừa | Tiên Thiên Trọng 9 | `2,400` | Thập Tuyệt (Tối thượng & Tu Tiên Nhập Đạo) |

---

### 2.5. Tiểu Viện 10 Cấp (`estateLevels`)

| Cấp | Tên Tiểu Viện | Chi Phí Nâng (từ cấp trước) | Hồi HP/s | Hồi TL/s | Tăng Tốc Chu Thiên | Giảm Hao Độ No | Giường Nghỉ (HP / TL) | Điều Kiện Mở |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | Lều Tranh Sơ Khai | `0` | `+0.00` | `+0.00` | `+0%` | `-0%` | `2.00x / 2.20x` | Mặc định *(mở sẵn Auto-Sustain)* |
| **2** | Lều Tranh Kiên Cố | `2 Bạc 500 Đồng` | `+0.02` | `+0.02` | `+3%` | `-5%` | `2.25x / 2.45x` | Phàm Trần |
| **3** | Lều Tranh Tĩnh Tâm | `8 Bạc` | `+0.05` | `+0.04` | `+6%` | `-10%` | `2.50x / 2.70x` | Phàm Trần |
| **4** | Nhà Gỗ Thanh Trúc | `28 Bạc` | `+0.10` | `+0.09` | `+10%` | `-15%` | `2.75x / 2.95x` | Phàm Trần |
| **5** | Nhà Gỗ Song Hiên | `85 Bạc` | `+0.18` | `+0.16` | `+15%` | `-20%` | `3.00x / 3.20x` | Phàm Trần |
| **6** | Mộc Các Tĩnh Tu | `240 Bạc` | `+0.30` | `+0.26` | `+22%` | `-25%` | `3.25x / 3.45x` | Phàm Trần |
| **7** | Thanh Thạch Tĩnh Viện | `750 Bạc` | `+0.48` | `+0.40` | `+30%` | `-30%` | `3.50x / 3.70x` | Phàm Trần |
| **8** | Ngọc Thạch Biệt Viện | `2 Vàng 200 Bạc` | `+0.75` | `+0.60` | `+40%` | `-35%` | `3.75x / 3.95x` | Ám Kình + `200` DV |
| **9** | Huyền Thạch Đạo Viện | `6 Vàng 500 Bạc` | `+1.15` | `+0.90` | `+52%` | `-42%` | `4.00x / 4.20x` | Tông Sư + `500` DV |
| **10** | Cửu Tiêu Trạch Viện | `20 Vàng` | `+1.80` | `+1.40` | `+70%` | `-50%` | `4.25x / 4.45x` | Tông Sư + `1,000` DV |

---

### 2.6. Trang Bị: Hệ Số 10 Phẩm, Scale `% statCap`, Cường Hóa (`+1..+10`) & Dung Hợp (`1..10 Phẩm`)

#### A. Công thức Scale Chỉ Số Trang Bị (`effectiveEquipmentStatBonus`, `effectiveEquipmentStatCapPct`, `equipmentVitalScale`)
- **Hệ số Phẩm chất `ItemRarity.multiplier`:** Phẩm 1 (`1.0`), 2 (`1.35`), 3 (`1.8`), 4 (`2.4`), 5 (`3.2`), 6 (`4.4`), 7 (`6.0`), 8 (`8.2`), 9 (`11.5`), 10 (`16.0`).
- **Số dòng chỉ số theo Phẩm (`requiredStatLinesForTier`):**
  - Phẩm `1..3`: `1 dòng` | Phẩm `4..6`: `2 dòng` | Phẩm `7..9`: `3 dòng` | Phẩm `10`: `4 dòng` *(riêng `Phụ Kiện` hoặc đồ `Bộ Mặc Định` mở đủ **`5 dòng`**)*.
- **Công thức tính chỉ số phẳng khi đã Dung Hợp / Cường Hóa:**
  ```text
  tierRatio = ItemRarity.fromTier(safeTier).multiplier / eq.rarity.multiplier
  scaledPrimary = round(max(eq.statBonus_maxLine, 1.0) * tierRatio * (1.0 + enhance * 0.12))
  // Các dòng phụ thứ i (i = 1..4) theo statPriority nhân với tỷ lệ [1.0, 0.72, 0.55, 0.42, 0.35]:
  line[i] = max(1.0, round(scaledPrimary * ratios[i]))
  ```
- **Công thức thưởng `%` của `statCap` cảnh giới hiện tại (`effectiveEquipmentStatCapPct`) — Chống lạm phát `33x`:**
  - Áp dụng từ **Phẩm 3 trở lên** (`safeTier >= 3`), tăng đều theo Phẩm `safeTier` và Cường hóa `+0..+10`:
  ```text
  primaryCapPct = if (safeTier < 3) 0.0 else (safeTier - 2) * 0.25 * (1.0 + enhance * 0.12)
  // Áp dụng theo số dòng reqLines và mảng ratios [1.0, 0.72, 0.55, 0.42, 0.35]:
  capPctLine[i] = primaryCapPct * ratios[i]
  // Ví dụ món Phẩm 10 +10: dòng chính = +4.40% statCap; bộ 7 món Phẩm 10 +10 cộng tổng ~30.8% statCap dòng chính + các dòng phụ + thưởng Bộ!
  ```
- **Công thức Scale HP/Thể Lực/Hồi phục của Trang Bị (`equipmentVitalScale`):**
  ```text
  vitalScale = tierRatio * (1.0 + enhance * 0.10)
  ```

#### B. Công thức Chi Phí Cường Hóa (`+1` -> `+10`) & Ví Dụ (`Thanh Phong Thiết Kiếm` 1 Phẩm)
- **Khoáng thạch yêu cầu:** Phẩm `1..3` dùng `Huyền Thiết Khoáng Thô (400đ)`; Phẩm `4..6` dùng `Bách Luyện Tinh Thiết Khoáng (3.5 Bạc)`; Phẩm `7..9` dùng `Tử Kim Linh Khoáng (28 Bạc)`; Phẩm `10` dùng `Thập Tuyệt Thần Thạch (180 Bạc)`.
- **Số lượng Khoáng & Phí Đồng cho mức `+next` (`1..10`):**
  `reqCount = 1 + (next - 1) / 3` | `copperCost = mat.priceCopper * reqCount * 2L`

| Cấp Cường Hóa | `+1` | `+2` | `+3` | `+4` | `+5` | `+6` | `+7` | `+8` | `+9` | `+10` |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Số Khoáng Thạch** | `1` | `1` | `1` | `2` | `2` | `2` | `3` | `3` | `3` | `4` |
| **Phí (trang bị Phẩm 1–3)** | `800 Đ` | `800 Đ` | `800 Đ` | `1.6 Bạc` | `1.6 Bạc` | `1.6 Bạc` | `2.4 Bạc` | `2.4 Bạc` | `2.4 Bạc` | `3.2 Bạc` |
| **Lực Đạo `Thanh Phong Thiết Kiếm` (Phẩm 1)** | `2` | `2` | `3` | `3` | `3` | `3` | `4` | `4` | `4` | `4` |

#### C. Công thức Dung Hợp Thăng Phẩm (`Phẩm 2` -> `Phẩm 10`) & Bảng Toàn Bộ 9 Mốc
- **Nguyên liệu & Phí cho Phẩm đích `nextTier` (`2..10`):**
  - `reqBlank = 1` (`Phàm Thiết Phôi` cho 2–4; `Tông Sư Linh Phôi` cho 5–7; `Hậu Thiên Tiên Phôi` cho 8–9; `Thập Tuyệt Nguyên Phôi` cho 10).
  - `reqMineral = 1 + (nextTier / 3)` | `copperCost = (blankDef.priceCopper + mineralDef.priceCopper * reqMineral) * 2L`.

| Phẩm Đích | Cảnh Giới Yêu Cầu | Phôi Yêu Cầu (1 cái) | Khoáng Yêu Cầu | Tổng Phí Đồng | Số Dòng (`Default/PK`) | Lực Đạo Chính + `% statCap` (`Thanh Phong Thiết Kiếm +0`) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **2 Phẩm** | Minh Kình | `Phàm Thiết Phôi` | `1x Khoáng Thô` | `4 Bạc 400 Đ` | `1` | `3` (`+0% statCap`) |
| **3 Phẩm** | Minh Kình | `Phàm Thiết Phôi` | `2x Khoáng Thô` | `5 Bạc 200 Đ` | `1` | `4` (`+0.25% statCap`) |
| **4 Phẩm** | Ám Kình | `Phàm Thiết Phôi` | `2x Tinh Thiết Khoáng` | `17 Bạc 600 Đ` | `2` | `5` *(+4 TP)* (`+0.50% / +0.36% statCap`) |
| **5 Phẩm** | Tông Sư | `Tông Sư Linh Phôi` | `2x Tinh Thiết Khoáng` | `46 Bạc` | `2` | `6` *(+4 TP)* (`+0.75% / +0.54% statCap`) |
| **6 Phẩm** | Đại Tông Sư | `Tông Sư Linh Phôi` | `3x Tinh Thiết Khoáng` | `53 Bạc` | `2` | `9` *(+6 TP)* (`+1.00% / +0.72% statCap`) |
| **7 Phẩm** | Hậu Thiên | `Tông Sư Linh Phôi` | `3x Tử Kim Khoáng` | `200 Bạc` | `3` | `12` *(+9 TP, +7 TP)* (`+1.25% / +0.90% / +0.69% statCap`) |
| **8 Phẩm** | Hậu Thiên | `Hậu Thiên Tiên Phôi` | `3x Tử Kim Khoáng` | `358 Bạc` | `3` | `16` *(+12, +9)* (`+1.50% / +1.08% / +0.83% statCap`) |
| **9 Phẩm** | Tiên Thiên | `Hậu Thiên Tiên Phôi` | `4x Tử Kim Khoáng` | `414 Bạc` | `3` | `23` *(+17, +13)* (`+1.75% / +1.26% / +0.96% statCap`) |
| **10 Phẩm** | Tiên Thiên | `Thập Tuyệt Nguyên Phôi` | `4x Thập Tuyệt Thần Thạch` | `2 Vàng 340 Bạc` | `5` *(4 cho đồ khác)* | `32` *(+23, +18, +13, +11)* (`+2.00%..+0.70% statCap`) |

#### D. Phân Giải & Bán Trang Bị (`dismantleEquipment` & `sellEquipment`)
- **Phân Giải (`dismantleEquipmentPreview`):** Áp dụng cho mọi trang bị thuộc sở hữu đã nâng vượt phẩm gốc (`curTier > eq.rarity.tier`) hoặc đã cường hóa (`curEnhance > 0`). Cộng dồn toàn bộ **Phôi Rèn** (`1` cái/bậc dung hợp) và **Khoáng Thạch** (dung hợp + cường hóa `+1..+curEnhance` tại `curTier`), hoàn trả **`60%` (`floor(qty * 0.6)`)** mỗi loại nguyên liệu vào túi đồ (yêu cầu tổng hoàn `>= 1` vật liệu) và đưa trang bị về phẩm gốc `+0` (vẫn giữ trang bị).
- **Bán Trang Bị (`sellEquipment`):** Không áp dụng cho đồ Bộ Mặc Định (`isDefaultEvolving`). Xóa trang bị khỏi sở hữu (tự tháo nếu đang mặc), trả **`def.sellPriceCopper`** (`50%` giá mua gốc) **kèm toàn bộ nguyên liệu hoàn `60%`** từ `dismantleEquipmentPreview` nếu món đồ đã được Cường Hóa / Dung Hợp.

---

### 2.7. Linh Điền 9 Ô, Nâng Cấp Đất 1..10 & Cửu Điền Quy Nhất

- **Mở khóa 9 ô đất (`plotUnlockCosts`):** Ô 1 (`plot_0`): `0 Đ` (mở sẵn) | Ô 2: `1.5 Bạc` (`1,500 Đ`) | Ô 3: `4.2 Bạc` | Ô 4: `12.5 Bạc` | Ô 5: `38 Bạc` | Ô 6: `110 Bạc` | Ô 7: `260 Bạc` | Ô 8: `620 Bạc` | Ô 9: `1 Vàng 400 Bạc`.
- **Nâng cấp Đất Cấp `1..10` (`soilUpgradeCost`, `soilSpeedMultiplier`, `soilYieldBonus`):**
  - Tốc độ Đất: `soilSpeedMultiplier = 1.0 + (soilLevel - 1) * 0.15` (mỗi cấp `+15%`).
  - Sản lượng cộng thêm: Cấp `1..3`: `+0` | Cấp `4..6`: `+1` | Cấp `7..9`: `+2` | Cấp `10`: `+3`.

| Cấp Đất Đích | `Cấp 2` | `Cấp 3` | `Cấp 4` | `Cấp 5` | `Cấp 6` | `Cấp 7` | `Cấp 8` | `Cấp 9` | `Cấp 10` |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Phí Nâng Cấp** | `4.5 Bạc` | `18 Bạc` | `60 Bạc` | `220 Bạc` | `520 Bạc` | `1.15 Vàng` | `2.6 Vàng` | `5.8 Vàng` | `13 Vàng` |
| **Tốc độ & Thưởng** | `+15%`, `+0` | `+30%`, `+0` | `+45%`, `+1` | `+60%`, `+1` | `+75%`, `+1` | `+90%`, `+2` | `+105%`, `+2` | `+120%`, `+2` | `+135%`, `+3` |

- **Công thức Sinh trưởng & Thu hoạch Linh Điền:**
  - **Tưới nước:** Tốn `2.0 Thể Lực`, hiệu lực `120.0s`, tăng tốc **`+25%` (`1.25x`)**.
  - **Tốc độ tổng:** `soilSpeedMultiplier * (isSpiritEye ? 3.0 : 1.0) * (isWatered ? 1.25 : 1.0) * (1.0 + fertSpeedPct / 100.0)`.
  - **Sản lượng thu hoạch (`calculateFarmHarvestQty`):**
    `(random(yieldMin..yieldMax) + soilYieldBonus + fertYieldBonus) * (isSpiritEye ? 9 : 1)`.
  - **Điều kiện Cửu Điền Quy Nhất (`canUnifyNinePlots`):** Đạt **Tiên Thiên Thập Trọng (`TRONG_10`)** + đã mở đủ 9 ô và nâng cả 9 ô lên **Đất Cấp 10**. Khi hợp nhất: hoàn trả hạt giống ở ô 1..8, kích hoạt **Đại Linh Nhãn Duy Nhất (`x3.0 tốc độ`, `x9 sản lượng`)**, mở khóa trồng `Tiên Thảo Tu Tiên`.

---

### 2.8. Hệ Thống 5 Nghề Làm Thuê Thôn (7 Bậc x 10 Cấp — Tái Cân Bằng Kinh Tế)

Mỗi nghề gắn 1-1 với 1 chỉ số Căn Cốt (`PROFESSION_MAX_TIER = 7`, `PROFESSION_MAX_LEVEL = 10`). Với cờ **`isAutoRepeatJob = true`**, nhân vật tự động làm liên hoàn và chỉ dừng khi đạt Cấp 10 của Bậc hiện tại mà chưa đủ Cảnh giới để tiến hóa (hoặc tạm chuyển nằm Giường nếu hết Thể Lực khi bật Auto-Sustain):
- **Tiến hóa Bậc (`canEvolveProfession`):** Tự động (hoặc bấm tiến hóa) khi đạt **Cấp 10** của Bậc hiện tại **và** `majorRealm.order >= progress.tier` (tức Minh Kình mở Bậc 2, Ám Kình mở Bậc 3, Tông Sư mở Bậc 4, Đại Tông Sư mở Bậc 5, Hậu Thiên mở Bậc 6, Tiên Thiên mở Bậc 7). Khi tiến hóa: `tier + 1`, đặt về `level = 1`, `xp = 0`.
- **Công thức EXP & Chỉ Số & Tiền Công mỗi lượt hoàn thành:**
  - `tierMult(tier) = 10^(tier - 1)`
  - `xpGain(tier, level) = level * 10^(tier - 1)`
  - `requiredXp(tier, level) = 5 * level * (level + 1) * 10^(tier - 1)` *(Cấp 1->2 cần 10 lượt làm, Cấp 2->3 cần 15 lượt, ..., Cấp 9->10 cần 50 lượt; tổng từ Cấp 1 lên 10 = **270 lượt làm** mỗi Bậc)*.
  - `statGain(tier, level) = (statCapFor(MajorRealm[tier - 1], TRONG_10) / 100.0) * level`.
  - `rewardCopper(job, tier, level) = round(job.rewardCopper * tierBase[tier] * levelMult[level] * durationBonus * lucDaoWageMult)`:
    - `tierBase` *(tập trung vai trò cày Căn Cốt, tránh lấn át Sản Nghiệp ở trung-hậu kỳ)*: Bậc 1=`1`, Bậc 2=`35`, Bậc 3=`1,200`, **Bậc 4=`25,000`**, **Bậc 5=`300,000`**, **Bậc 6=`4,000,000`**, **Bậc 7=`50,000,000`**.
    - `levelMult`: Cấp 1=`1`, Cấp 2=`2`, Cấp 3=`4`, Cấp 4=`6`, Cấp 5=`9`, Cấp 6=`12`, Cấp 7=`16`, Cấp 8=`20`, Cấp 9=`25`, Cấp 10=`30`.
    - `durationBonus`: Nếu `tier == 1 && level == 1` thì `1.0`, ngược lại `max(1.0, job.durationSeconds / 5.0)` *(Đốn Củi / Truyền Tin = `1.0x`, Gánh Nước / Chép Kinh = `1.2x`, Thủ Lò = `1.4x`)*.
    - `lucDaoWageMult`: `1.0 + 0.50 * clamp(total.lucDao / statCap, 0.0, 1.0)` *(tối đa `+50%` tiền công khi Lực Đạo chạm trần cảnh giới)*.

| Cấp / Bậc Ví Dụ (Nghề Đốn Củi, 5.0s) | Cấp 1 | Cấp 2 | Cấp 3 | Cấp 4 | Cấp 5 | Cấp 6 | Cấp 7 | Cấp 8 | Cấp 9 | Cấp 10 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Bậc 1 (Phàm Trần) — EXP nhận / lượt** | `+1` | `+2` | `+3` | `+4` | `+5` | `+6` | `+7` | `+8` | `+9` | `+10` |
| **Bậc 1 (Phàm Trần) — EXP cần lên cấp** | `10` | `30` | `60` | `100` | `150` | `210` | `280` | `360` | `450` | *(Max)* |
| **Bậc 1 — Tiền công (Đồng)** | `1 Đ` | `2 Đ` | `4 Đ` | `6 Đ` | `9 Đ` | `12 Đ` | `16 Đ` | `20 Đ` | `25 Đ` | `30 Đ` |
| **Bậc 1 — Tăng Lực Đạo (`statCap = 10`)** | `+0.10` | `+0.20` | `+0.30` | `+0.40` | `+0.50` | `+0.60` | `+0.70` | `+0.80` | `+0.90` | `+1.00` |
| **Bậc 2 (Minh Kình) — EXP nhận / lượt** | `+10` | `+20` | `+30` | `+40` | `+50` | `+60` | `+70` | `+80` | `+90` | `+100` |
| **Bậc 2 (Minh Kình) — EXP cần lên cấp** | `100` | `300` | `600` | `1,000` | `1,500` | `2,100` | `2,800` | `3,600` | `4,500` | *(Max)* |
| **Bậc 2 — Tiền công** | `35 Đ` | `70 Đ` | `140 Đ` | `210 Đ` | `315 Đ` | `420 Đ` | `560 Đ` | `700 Đ` | `875 Đ` | `1.05 Bạc` |
| **Bậc 2 — Tăng Lực Đạo (`Trọng 10 cap=165`)** | `+1.65` | `+3.30` | `+4.95` | `+6.60` | `+8.25` | `+9.90` | `+11.55` | `+13.20` | `+14.85` | `+16.50` |
| **Bậc 3 (Ám Kình) — EXP nhận / lượt** | `+100` | `+200` | `+300` | `+400` | `+500` | `+600` | `+700` | `+800` | `+900` | `+1,000` |
| **Bậc 3 (Ám Kình) — EXP cần lên cấp** | `1,000` | `3,000` | `6,000` | `10,000` | `15,000` | `21,000` | `28,000` | `36,000` | `45,000` | *(Max)* |
| **Bậc 3 — Tiền công** | `1.2 Bạc` | `2.4 Bạc` | `4.8 Bạc` | `7.2 Bạc` | `10.8 Bạc` | `14.4 Bạc` | `19.2 Bạc` | `24 Bạc` | `30 Bạc` | `36 Bạc` |
| **Bậc 3 — Tăng Lực Đạo (`Trọng 10 cap=5,445`)** | `+54.45` | `+108.90` | `+163.35` | `+217.80` | `+272.25` | `+326.70` | `+381.15` | `+435.60` | `+490.05` | `+544.50` |
| **Bậc 4 (Tông Sư) — EXP nhận / lượt** | `+1K` | `+2K` | `+3K` | `+4K` | `+5K` | `+6K` | `+7K` | `+8K` | `+9K` | `+10K` |
| **Bậc 4 (Tông Sư) — EXP cần lên cấp** | `10K` | `30K` | `60K` | `100K` | `150K` | `210K` | `280K` | `360K` | `450K` | *(Max)* |
| **Bậc 4 — Tiền công** | `25 Bạc` | `50 Bạc` | `100 Bạc` | `150 Bạc` | `225 Bạc` | `300 Bạc` | `400 Bạc` | `500 Bạc` | `625 Bạc` | `750 Bạc` |
| **Bậc 4 — Tăng Lực Đạo (`Trọng 10 cap=179,685`)** | `+1,796.85` | `+3,593.70` | `+5,390.55` | `+7,187.40` | `+8,984.25` | `+10,781.10` | `+12,577.95` | `+14,374.80` | `+16,171.65` | `+17,968.50` |
| **Bậc 5 (Đại Tông Sư) — EXP nhận / lượt** | `+10K` | `+20K` | `+30K` | `+40K` | `+50K` | `+60K` | `+70K` | `+80K` | `+90K` | `+100K` |
| **Bậc 5 (Đại Tông Sư) — EXP cần lên cấp** | `100K` | `300K` | `600K` | `1Tr` | `1.5Tr` | `2.1Tr` | `2.8Tr` | `3.6Tr` | `4.5Tr` | *(Max)* |
| **Bậc 5 — Tiền công** | `300 Bạc` | `600 Bạc` | `1.2 Vàng` | `1.8 Vàng` | `2.7 Vàng` | `3.6 Vàng` | `4.8 Vàng` | `6 Vàng` | `7.5 Vàng` | `9 Vàng` |
| **Bậc 5 — Tăng Lực Đạo (`Trọng 10 cap=5,929,605`)** | `+59,296.05` | `+118,592.10` | `+177,888.15` | `+237,184.20` | `+296,480.25` | `+355,776.30` | `+415,072.35` | `+474,368.40` | `+533,664.45` | `+592,960.50` |
| **Bậc 6 (Hậu Thiên) — EXP nhận / lượt** | `+100K` | `+200K` | `+300K` | `+400K` | `+500K` | `+600K` | `+700K` | `+800K` | `+900K` | `+1Tr` |
| **Bậc 6 (Hậu Thiên) — EXP cần lên cấp** | `1Tr` | `3Tr` | `6Tr` | `10Tr` | `15Tr` | `21Tr` | `28Tr` | `36Tr` | `45Tr` | *(Max)* |
| **Bậc 6 — Tiền công** | `4 Vàng` | `8 Vàng` | `16 Vàng` | `24 Vàng` | `36 Vàng` | `48 Vàng` | `64 Vàng` | `80 Vàng` | `100 Vàng` | `120 Vàng` |
| **Bậc 6 — Tăng Lực Đạo (`Trọng 10 cap=195,676,965`)** | `+1,956,769.65` | `+3,913,539.30` | `+5,870,308.95` | `+7,827,078.60` | `+9,783,848.25` | `+11,740,617.90` | `+13,697,387.55` | `+15,654,157.20` | `+17,610,926.85` | `+19,567,696.50` |
| **Bậc 7 (Tiên Thiên) — EXP nhận / lượt** | `+1Tr` | `+2Tr` | `+3Tr` | `+4Tr` | `+5Tr` | `+6Tr` | `+7Tr` | `+8Tr` | `+9Tr` | `+10Tr` |
| **Bậc 7 (Tiên Thiên) — EXP cần lên cấp** | `10Tr` | `30Tr` | `60Tr` | `100Tr` | `150Tr` | `210Tr` | `280Tr` | `360Tr` | `450Tr` | *(Max)* |
| **Bậc 7 — Tiền công** | `50 Vàng` | `100 Vàng` | `200 Vàng` | `300 Vàng` | `450 Vàng` | `600 Vàng` | `800 Vàng` | `1,000 Vàng` | `1,250 Vàng` | `1,500 Vàng` |
| **Bậc 7 — Tăng Lực Đạo (`Trọng 10 cap=6,457,339,845`)** | `+64,573,398.45` | `+129,146,796.90` | `+193,720,195.35` | `+258,293,593.80` | `+322,866,992.25` | `+387,440,390.70` | `+452,013,789.15` | `+516,587,187.60` | `+581,160,586.05` | `+645,733,984.50` |

---

### 2.9. Công Thức Nâng Cấp Sản Nghiệp (`businessUpgradeCost`)
- **Công thức chi phí:**
  - Mua mới (`currentLevel == 0`): `def.priceCopper`.
  - Nâng cấp lên `currentLevel + 1` (`maxLevel = 10`): `floor(def.priceCopper * (1.56 ^ currentLevel))`.
- **Thu nhập thụ động:** `def.incomePerMinuteCopper * level` (tương đương `(def.incomePerMinuteCopper / 60) * level` Đồng/giây). Các Sản Nghiệp Bậc `5 -> 10` được tăng thu nhập nền **8x – 15x** để giữ vai trò nguồn thu chủ lực ở Trung – Hậu kỳ (xem bảng đầy đủ tại Mục 3.10).
- **Bảng ví dụ 10 cấp cho cơ nghiệp đầu tiên (`biz_tea_stall` — Giá gốc `5,000 Đồng`, `+15 Đồng/s` mỗi cấp):**

| Cấp Đích | Cấp 1 (Mua) | Cấp 2 | Cấp 3 | Cấp 4 | Cấp 5 | Cấp 6 | Cấp 7 | Cấp 8 | Cấp 9 | Cấp 10 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Chi Phí** | `5,000 Đ` | `7,800 Đ` | `12,168 Đ` | `18,982 Đ` | `29,612 Đ` | `46,194 Đ` | `72,064 Đ` | `112,420 Đ` | `175,375 Đ` | `273,585 Đ` |
| **Thu Nhập/phút** | `900 Đ` | `1,800 Đ` | `2,700 Đ` | `3,600 Đ` | `4,500 Đ` | `5,400 Đ` | `6,300 Đ` | `7,200 Đ` | `8,100 Đ` | `9,000 Đ` |

---

### 2.10. Hệ Thống Lịch Luyện & Thí Luyện (Đầu Ra Cho Ngũ Đại Căn Cốt)

#### A. Công Thức Quy Đổi 5 Chỉ Số Chiến Đấu Từ `totalStats`
```text
- Công Kích (ATK)        = total.lucDao * 2.5 + total.ngoTinh * 0.5
- Phòng Thủ (DEF)        = total.thePhach * 1.8 + total.canCo * 0.6
- Sinh Lực (HP)          = maxHp
- Tốc Độ (SPD)           = total.thanPhap (quyết định thứ tự ra đòn mỗi lượt)
- Tỷ Lệ Né Tránh (Dodge) = min(0.45, (total.thanPhap / (total.thanPhap + enemySpd * 1.5)) * 0.55)
                           (Trần tối đa 45%)
- Tỷ Lệ Bạo Kích (Crit)  = min(0.50, 0.05 + (total.ngoTinh / (total.ngoTinh + enemyAntiCrit * 1.8)) * 0.45)
                           (Sát thương Bạo Kích = 1.75x)
- Kháng Bạo (Anti-Crit)  = total.canCo (giảm tỷ lệ bạo kích của địch theo mẫu số trên
                           và giảm sát thương bạo kích nhận vào tới tối đa 35%:
                           critDmgTakenMult = max(1.15, 1.75 - min(0.35, total.canCo / (total.canCo + enemyNgoTinh * 2.0) * 0.35)))
```

#### B. Cơ Chế Chạy Tự Động `15s/Trận` & Tự Hồi Phục
- **Chu kỳ chiến đấu:** `EXPEDITION_DURATION_SEC = 15.0` giây/trận (chịu ảnh hưởng `effectiveRecoveryMultiplier`).
- **Tính toán giao tranh mỗi trận:**
  - Người chơi và Quái/Yêu Thú khu vực luân phiên trao đổi đòn theo `SPD` (tối đa `8` hiệp/trận):
    - Sát thương gây ra mỗi đòn đánh trúng: `rawDmg = max(1.0, ATK - targetDEF * 0.55)` (nhân `1.75x` nếu Bạo Kích; `0` nếu mục tiêu Né Tránh thành công).
  - Nếu thắng (`enemyHp <= 0`): nhận ngay **Khoáng Thạch, Phôi Rèn, Thịt Thú Quý, Đan Dược và Danh Vọng** theo bảng rơi của khu vực.
  - Nếu mất HP trong trận:
    - Khi `hp < maxHp * 0.35` và đang bật **Auto-Sustain**, tự động uống thuốc trị thương rẻ nhất trong túi (`Kim Sang Dược`, `Tiểu Hoàn Đan`, `Đại Hoàn Đan`, `Sinh Sinh Tạo Hóa Đan`).
    - Nếu không đủ Thể Lực cho trận kế tiếp hoặc `hp <= maxHp * 0.15` mà hết thuốc: tạm dừng Lịch Luyện và chuyển về **Giường Nghỉ Ngơi** (tự quay lại khi Thể Lực `>= 90%` và HP `>= 80%`).

#### C. Bảng 7 Khu Vực Lịch Luyện Tự Động (Tương Ứng 7 Đại Cảnh Giới)

| ID / Khu Vực | Cảnh Giới Mở | Hao TL / Trận (`15s`) | Chỉ Số Quái Chuẩn (`HP / ATK / DEF / SPD`) | Bảng Rơi Vật Phẩm (Tự Săn Tài Nguyên) | Thưởng Danh Vọng / Trận |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `exp_thanh_khe` — **Thanh Khê Ngoại Sơn** | Phàm Trần | `5.0 TL` | `120 HP • 18 ATK • 8 DEF • 8 SPD` | `1–2x Huyền Thiết Khoáng Thô`, `1x Phàm Thiết Phôi` (25%), `1x Thịt Thú Rừng` (60%), `1x Kim Sang Dược` (35%) | `+2 DV` |
| `exp_hac_phong` — **Hắc Phong Hạp Cốc** | Minh Kình | `8.0 TL` | `420 HP • 65 ATK • 32 DEF • 28 SPD` | `2–3x Huyền Thiết Khoáng Thô`, `1x Phàm Thiết Phôi` (45%), `1x Thịt Hổ Cốt Quý` (40%), `1x Tiểu Hoàn Đan` (30%), `1x Tụ Kình Đan` (20%) | `+5 DV` |
| `exp_u_minh` — **U Minh Cổ Lâm** | Ám Kình | `10.0 TL` | `2,800 HP • 1,200 ATK • 680 DEF • 520 SPD` | `1–2x Bách Luyện Tinh Thiết Khoáng`, `1x Phàm Thiết Phôi` (55%), `1x Thịt Huyền Giao Long` (35%), `1x Ngưng Ám Phá Cảnh Đan` (15%) | `+10 DV` |
| `exp_van_kiem` — **Vạn Kiếm Tàn Tích** | Tông Sư | `12.0 TL` | `35,000 HP • 38,000 ATK • 22,000 DEF • 16,000 SPD` | `2–3x Bách Luyện Tinh Thiết Khoáng`, `1x Tông Sư Linh Phôi` (45%), `1x Thịt Huyền Giao Long` (50%), `1x Đại Hoàn Đan` (35%), `1x Ngọc Lộ Hóa Kình Đan` (20%) | `+18 DV` |
| `exp_huyen_bang` — **Huyền Băng Thánh Sơn** | Đại Tông Sư | `15.0 TL` | `420,000 HP • 1.25M ATK • 750K DEF • 540K SPD` | `3–4x Bách Luyện Tinh Thiết Khoáng`, `1x Tông Sư Linh Phôi` (65%), `1x Thịt Kỳ Lân Thượng Cổ` (30%), `1x Long Hổ Phá Cảnh Đan` (15%), `1x Thiên Địa Tạo Hóa Tẩy Tủy Đan` (8%) | `+30 DV` |
| `exp_thai_hu` — **Thái Hư Cổ Chiến Trường** | Hậu Thiên | `18.0 TL` | `6.5M HP • 42M ATK • 25M DEF • 18M SPD` | `1–2x Tử Kim Linh Khoáng`, `1x Hậu Thiên Tiên Phôi` (40%), `1x Thịt Kỳ Lân Thượng Cổ` (50%), `1x Sinh Sinh Tạo Hóa Đan` (35%), `1x Cửu Chuyển Chân Khí Đan` (20%) | `+50 DV` |
| `exp_cuu_tieu` — **Cửu Tiêu Thần Khư** | Tiên Thiên | `22.0 TL` | `120M HP • 1.4B ATK • 850M DEF • 600M SPD` | `1–2x Thập Tuyệt Thần Thạch`, `1x Thập Tuyệt Nguyên Phôi` (35%), `2x Thịt Kỳ Lân Thượng Cổ` (60%), `1x Thái Ất Quy Chân Đan` (18%), `1x Cửu Tiêu Căn Cốt Thần Đan` (12%) | `+90 DV` |

---

## 3. Danh Mục Toàn Bộ Vật Phẩm / Trang Bị / Kỹ Năng (Database Dump)

### 3.1. Bộ Vật Phẩm Khai Mạch (`khaiMachItems`)

| ID / Tên | Phân loại / Phẩm chất | Chỉ số cộng thêm / Tác dụng | Giá mua / Giá bán | Điều kiện sở hữu / Nâng cấp |
| :--- | :--- | :--- | :--- | :--- |
| `km_huyet_mach_thao` — **Huyết Mạch Thảo** | Khai Mạch / Nhất Phẩm | Đủ bộ 3 món để Khai Mạch mở khóa Khí Huyết | Mua: `1,500 Đ` / Bán: Không bán | Mua tại Võ Quán (mỗi món sở hữu 1 lần, tiêu hao khi Khai Mạch) |
| `km_thong_khieu_dan` — **Thông Khiếu Khai Mạch Đan** | Khai Mạch / Nhị Phẩm | Đủ bộ 3 món để Khai Mạch mở khóa Khí Huyết | Mua: `3,500 Đ` / Bán: Không bán | Mua tại Võ Quán |
| `km_tinh_tam_huong` — **Tĩnh Tâm Ngưng Khí Hương** | Khai Mạch / Nhị Phẩm | Đủ bộ 3 món để Khai Mạch mở khóa Khí Huyết | Mua: `2,000 Đ` / Bán: Không bán | Mua tại Võ Quán |

---

### 3.2. Công Pháp, Võ Kỹ & Bí Thuật (`martialArts` + Bản Mệnh)

> *Ghi chú giá bán:* Bí tịch không bán lại. Điều kiện mở khóa mua gắn với **Tầng Tàng Thư Các (`libraryFloor`)** và **Cảnh giới (`minRealm`)**. Đã đồng bộ cả `vk_thien_loi_cuu_phap` và `bt_thap_tuyet_vo_hinh` về **Tầng 10 Cấm Địa Truyền Thừa**.

| ID / Tên | Phân loại / Phẩm chất | Chỉ số cộng thêm / Tác dụng | Giá mua / Giá bán | Điều kiện sở hữu / Nâng cấp |
| :--- | :--- | :--- | :--- | :--- |
| `cp_cuu_tieu_thap_tuyet_quyet` — **Cửu Tiêu Thập Tuyệt Quyết** *(Bậc T=1..10)* | Công Pháp Bản Mệnh / Phẩm `T` | Cycle gốc `3.5 * RarityMult(T)`; 5 chỉ số `+(1+T²)` (Căn Cơ `+(2+T²)`); Hồi HP/TL `+0.03*T/s` | Miễn phí / Không bán | Thức tỉnh khi Nhập Môn Võ Quán; tiến hóa 9 mốc tới Bậc 10 (xem Mục 2.3.C) |
| `vk_bat_doan_cam` — **Bát Đoạn Cẩm** | Công Pháp / Nhất Phẩm | Cycle: `2.0`; `+3 Thể Phách`; Hồi HP `+0.02/s` | Truyền thụ miễn phí / Không bán | Tặng khi Nhập Môn Võ Quán; đạt 1,000 EXP để Khai Mạch |
| `cp_dan_khi_tho_nap` — **Thổ Nạp Dẫn Khí Quyết** | Công Pháp / Nhất Phẩm | Cycle: `3.8`; `+3 Căn Cơ`; Hồi TL `+0.02/s` | Mua: `600 Đ` / Không bán | Tầng 1 • Phàm Trần |
| `cp_tinh_tam_quyet` — **Tĩnh Tâm Tụ Huyết Quyết** | Công Pháp / Nhất Phẩm | Cycle: `4.4`; `+4 Thể Phách`; Hồi HP `+0.02/s` | Mua: `1,100 Đ` / Không bán | Tầng 1 • Phàm Trần |
| `vk_thiet_quyen_co` — **Thôn Trang Thiết Quyền** | Võ Kỹ / Nhất Phẩm | Cycle: `2.4`; `+3 Lực Đạo` | Mua: `850 Đ` / Không bán | Tầng 1 • Phàm Trần |
| `cp_duong_sinh_quyet` — **Thanh Phong Thổ Nạp Quyết** | Công Pháp / Nhị Phẩm | Cycle: `5.5`; `+4 Căn Cơ`; Hồi TL `+0.03/s` | Mua: `2,000 Đ` / Không bán | Tầng 2 • Phàm Trần |
| `cp_xich_huyet_tam_phap` — **Xích Huyết Dưỡng Nguyên Pháp** | Công Pháp / Nhị Phẩm | Cycle: `6.2`; `+7 Thể Phách`; Hồi HP `+0.03/s` | Mua: `3,200 Đ` / Không bán | Tầng 2 • Phàm Trần |
| `vk_thai_to_quyen` — **Thái Tổ Trường Quyền** | Võ Kỹ / Nhị Phẩm | Cycle: `3.2`; `+5 Lực Đạo` | Mua: `3,500 Đ` / Không bán | Tầng 2 • Phàm Trần |
| `vk_thanh_phong_cuoc` — **Thanh Phong Liên Hoàn Cước** | Võ Kỹ / Nhị Phẩm | Cycle: `3.5`; `+6 Thân Pháp`; Hồi TL `+0.02/s` | Mua: `4,100 Đ` / Không bán | Tầng 2 • Phàm Trần |
| `bt_tuc_tinh_phap` — **Tức Tĩnh Quy Nguyên Bí Thuật** | Bí Thuật / Nhị Phẩm | Cycle: `2.6`; `+5 Căn Cơ`; Hồi HP/TL `+0.04/s` | Mua: `3,800 Đ` / Không bán | Tầng 2 • Phàm Trần |
| `cp_cuong_thach_cong` — **Cương Thạch Luyện Kình Công** | Công Pháp / Tam Phẩm | Cycle: `7.4`; `+9 Thể Phách`; Hồi HP `+0.04/s` | Mua: `6,500 Đ` / Không bán | Tầng 3 • Phàm Trần (+40 Danh Vọng mở Tầng 3) |
| `cp_bach_luyen_kinh` — **Bách Luyện Minh Kình Quyết** | Công Pháp / Tam Phẩm | Cycle: `8.4`; `+11 Căn Cơ`; Hồi HP/TL `+0.04/s` | Mua: `8,200 Đ` / Không bán | Tầng 3 • Minh Kình (+40 DV) |
| `vk_toai_thach_chuong` — **Toái Thạch Chưởng** | Võ Kỹ / Tam Phẩm | Cycle: `4.2`; `+8 Lực Đạo` | Mua: `7,500 Đ` / Không bán | Tầng 3 • Minh Kình (+40 DV) |
| `vk_ho_hinh_quyen` — **Mãnh Hổ Phá Sơn Quyền** | Võ Kỹ / Tam Phẩm | Cycle: `4.8`; `+10 Lực Đạo` | Mua: `9,500 Đ` / Không bán | Tầng 3 • Minh Kình (+40 DV) |
| `cp_huyen_ngoc_cong` — **Huyền Ngọc Dưỡng Khí Công** | Công Pháp / Tứ Phẩm | Cycle: `10.0`; `+6 Căn Cơ`, `+4 Ngộ Tính`; Hồi HP/TL `+0.06/s` | Mua: `15,000 Đ` / Không bán | Tầng 4 • Minh Kình Trọng 9 (+120 DV) |
| `cp_liet_hoa_hoang_kinh` — **Liệt Hỏa Phần Kình Quyết** | Công Pháp / Tứ Phẩm | Cycle: `12.2`; `+10 Lực Đạo`, `+8 Căn Cơ`; Hồi TL `+0.08/s` | Mua: `26,000 Đ` / Không bán | Tầng 4 • Minh Kình Trọng 9 (+120 DV) |
| `cp_hoang_sa_am_kinh` — **Hoàng Sa Ám Kình Quyết** | Công Pháp / Tứ Phẩm | Cycle: `13.5`; `+11 Thể Phách`, `+12 Căn Cơ`; Hồi HP/TL `+0.09/s` | Mua: `32,000 Đ` / Không bán | Tầng 4 • Minh Kình Trọng 9 (+120 DV) |
| `vk_thanh_van_kiem` — **Thanh Vân Tam Kiếm** | Võ Kỹ / Tứ Phẩm | Cycle: `5.8`; `+8 Thân Pháp`, `+6 Ngộ Tính` | Mua: `18,000 Đ` / Không bán | Tầng 4 • Minh Kình Trọng 9 (+120 DV) |
| `vk_thiet_bo_sam` — **Thiết Bố Sam** | Võ Kỹ / Tứ Phẩm | Cycle: `4.6`; `+9 Thể Phách`, `+4 Căn Cơ`; Hồi HP `+0.08/s` | Mua: `22,000 Đ` / Không bán | Tầng 4 • Minh Kình Trọng 9 (+120 DV) |
| `vk_toai_phong_kiem` — **Toái Phong Đoạt Mệnh Kiếm** | Võ Kỹ / Tứ Phẩm | Cycle: `7.4`; `+11 Lực Đạo`, `+11 Thân Pháp` | Mua: `34,000 Đ` / Không bán | Tầng 4 • Ám Kình (+120 DV) |
| `bt_huyen_linh_cam_ngoc` — **Huyền Linh Cảm Ngọc Thuật** | Bí Thuật / Tứ Phẩm | Cycle: `6.2`; `+9 Ngộ Tính`, `+8 Căn Cơ`; Hồi TL `+0.09/s` | Mua: `24,000 Đ` / Không bán | Tầng 4 • Minh Kình Trọng 9 (+120 DV) |
| `cp_bich_hai_trieu_sinh` — **Bích Hải Triều Sinh Quyết** | Công Pháp / Ngũ Phẩm | Cycle: `19.0`; `+14 Căn Cơ`, `+10 Ngộ Tính`; Hồi HP `+0.14/s`, TL `+0.16/s` | Mua: `65,000 Đ` / Không bán | Tầng 5 • Ám Kình (+250 DV) |
| `cp_tu_ha_huyen_cong` — **Tử Hà Huyền Chân Công** | Công Pháp / Ngũ Phẩm | Cycle: `23.0`; `+16 Thể Phách`, `+19 Căn Cơ`; Hồi HP/TL `+0.18/s` | Mua: `88,000 Đ` / Không bán | Tầng 5 • Ám Kình (+250 DV) |
| `cp_van_kiem_quy_tong` — **Vạn Kiếm Quy Tông Tâm Pháp** | Công Pháp / Ngũ Phẩm | Cycle: `27.5`; `+28 Căn Cơ`, `+24 Ngộ Tính`; Hồi HP `+0.20/s`, TL `+0.22/s` | Mua: `125,000 Đ` / Không bán | Tầng 5 • Tông Sư (+250 DV) |
| `vk_du_van_bo` — **Du Vân Đạp Tuyết Bộ** | Võ Kỹ / Ngũ Phẩm | Cycle: `9.5`; `+16 Thân Pháp`, `+7 Ngộ Tính`; Hồi TL `+0.12/s` | Mua: `58,000 Đ` / Không bán | Tầng 5 • Ám Kình (+250 DV) |
| `vk_huyen_am_chi` — **Huyền Âm Thấu Cốt Chỉ** | Võ Kỹ / Ngũ Phẩm | Cycle: `12.0`; `+18 Lực Đạo`, `+16 Ngộ Tính` | Mua: `92,000 Đ` / Không bán | Tầng 5 • Ám Kình (+250 DV) |
| `vk_huyen_thiet_thuong` — **Huyền Thiết Bát Quái Thương** | Võ Kỹ / Ngũ Phẩm | Cycle: `14.5`; `+24 Lực Đạo`, `+18 Thể Phách`; Hồi HP `+0.10/s` | Mua: `115,000 Đ` / Không bán | Tầng 5 • Tông Sư (+250 DV) |
| `cp_thai_cuc_hoa_kinh` — **Thái Cực Hóa Kình Kinh** | Công Pháp / Lục Phẩm | Cycle: `38.0`; `+42 Căn Cơ`, `+38 Ngộ Tính`; Hồi HP/TL `+0.30/s` | Mua: `260,000 Đ` / Không bán | Tầng 6 • Tông Sư (+450 DV) |
| `cp_dia_sat_chan_kinh` — **Địa Sát Hỗn Nguyên Công** | Công Pháp / Lục Phẩm | Cycle: `48.0`; `+50 Thể Phách`, `+42 Căn Cơ`; Hồi HP `+0.40/s`, TL `+0.35/s` | Mua: `420,000 Đ` / Không bán | Tầng 6 • Đại Tông Sư (+450 DV) |
| `vk_pha_khong_chuong` — **Phá Không Thập Bát Chưởng** | Võ Kỹ / Lục Phẩm | Cycle: `18.0`; `+38 Lực Đạo`, `+18 Thể Phách` | Mua: `220,000 Đ` / Không bán | Tầng 6 • Tông Sư (+450 DV) |
| `vk_thap_phuong_tram` — **Thập Phương Phá Quân Trảm** | Võ Kỹ / Lục Phẩm | Cycle: `24.0`; `+44 Lực Đạo`, `+32 Thân Pháp` | Mua: `380,000 Đ` / Không bán | Tầng 6 • Đại Tông Sư (+450 DV) |
| `bt_cuu_chuyen_thoi_huyet` — **Cửu Chuyển Thôi Huyết Bí Pháp** | Bí Thuật / Lục Phẩm | Cycle: `18.0`; `+24 Thể Phách`, `+18 Lực Đạo`; Hồi HP `+0.25/s` | Mua: `145,000 Đ` / Không bán | Tầng 6 • Tông Sư (+450 DV) |
| `cp_thien_canh_dia_sat` — **Thiên Cương Địa Sát Quyết** | Công Pháp / Thất Phẩm | Cycle: `56.0`; `+45 Lực Đạo`, `+48 Thể Phách`, `+38 Căn Cơ`; Hồi HP `+0.46/s`, TL `+0.42/s` | Mua: `580,000 Đ` / Không bán | Tầng 7 • Đại Tông Sư (+750 DV) |
| `vk_dia_long_chuan_quyen` — **Địa Long Phiên Thiên Quyền** | Võ Kỹ / Thất Phẩm | Cycle: `30.0`; `+36 Lực Đạo`, `+32 Thể Phách`, `+24 Thân Pháp`; Hồi HP `+0.25/s` | Mua: `490,000 Đ` / Không bán | Tầng 7 • Hậu Thiên (+750 DV) |
| `cp_thai_co_hon_don` — **Thái Cổ Hỗn Độn Kinh** | Công Pháp / Bát Phẩm | Cycle: `68.0`; `+64 Căn Cơ`, `+58 Ngộ Tính`, `+48 Thể Phách`; Hồi HP/TL `+0.62/s` | Mua: `920,000 Đ` / Không bán | Tầng 8 • Hậu Thiên (+1,100 DV) |
| `vk_thien_ngoai_phi_tien` — **Thiên Ngoại Thanh Ngọc Kiếm** | Võ Kỹ / Bát Phẩm | Cycle: `40.0`; `+58 Thân Pháp`, `+44 Ngộ Tính`, `+38 Lực Đạo` | Mua: `950,000 Đ` / Không bán | Tầng 8 • Hậu Thiên (+1,100 DV) |
| `bt_thai_huyen_an_khieu` — **Thái Huyền Ẩn Khiếu Bí Thuật** | Bí Thuật / Bát Phẩm | Cycle: `38.0`; `+34 Thân Pháp`, `+32 Ngộ Tính`, `+28 Căn Cơ`; Hồi TL `+0.45/s` | Mua: `640,000 Đ` / Không bán | Tầng 8 • Hậu Thiên (+1,100 DV) |
| `cp_cuu_tieu_thap_tuyet` — **Cửu Tiêu Thập Tuyệt Chân Kinh** | Công Pháp / Cửu Phẩm | Cycle: `82.0`; `+78 Căn Cơ`, `+72 Ngộ Tính`, `+56 Thể Phách`; Hồi HP/TL `+0.75/s` | Mua: `1,200,000 Đ` / Không bán | Tầng 9 • Hậu Thiên Trọng 9 (+1,600 DV) |
| `cp_van_co_thanh_thanh` — **Vạn Cổ Trường Thanh Đạo Quyết** | Công Pháp / Cửu Phẩm | Cycle: `98.0`; `+92 Thể Phách`, `+82 Căn Cơ`, `+68 Ngộ Tính`; Hồi HP/TL `+0.95/s` | Mua: `1,650,000 Đ` / Không bán | Tầng 9 • Tiên Thiên (+1,600 DV) |
| `vk_cuu_tieu_kiem_quyet` — **Cửu Tiêu Vô Cực Kiếm Pháp** | Võ Kỹ / Cửu Phẩm | Cycle: `52.0`; `+66 Lực Đạo`, `+60 Thân Pháp`, `+46 Ngộ Tính`; Hồi HP `+0.45/s` | Mua: `1,500,000 Đ` / Không bán | Tầng 9 • Hậu Thiên Trọng 9 (+1,600 DV) |
| `vk_thien_loi_cuu_phap` — **Cửu Tiêu Thần Lôi Chỉ** | Võ Kỹ / Thập Tuyệt | Cycle: `62.0`; `+68 Lực Đạo`, `+62 Thân Pháp`, `+44 Thể Phách`, `+36 Ngộ Tính`; Hồi TL `+0.55/s` | Mua: `1,850,000 Đ` / Không bán | **Tầng 10 Cấm Địa • Tiên Thiên Trọng 9 (+2,400 DV)** |
| `bt_thap_tuyet_vo_hinh` — **Thập Tuyệt Vô Hình Đạo Thuật** | Bí Thuật / Thập Tuyệt | Cycle: `85.0`; `+38 LĐ`, `+44 TP`, `+40 TPh`, `+52 NT`, `+52 CC`; Hồi HP/TL `+0.85/s` | Mua: `2,200,000 Đ` / Không bán | **Tầng 10 Cấm Địa • Tiên Thiên Trọng 9 (+2,400 DV)** |
| `cp_tu_tien_luyen_khi` — **Thanh Huyền Dẫn Khí Tiên Quyết** | Công Pháp (Tu Tiên) / Thập Tuyệt | Cycle: `145.0`; `+54 LĐ`, `+52 TP`, `+64 TPh`, `+74 NT`, `+78 CC`; Hồi HP/TL `+1.25/s` | Mua: `8,500,000 Đ` / Không bán | Tầng 10 Cấm Địa • Tiên Thiên Trọng 9 (+2,400 DV) |
| `cp_tu_tien_truc_co` — **Cửu Tiêu Trúc Cơ Đạo Kinh** | Công Pháp (Tu Tiên) / Thập Tuyệt | Cycle: `210.0`; `+66 LĐ`, `+64 TP`, `+88 TPh`, `+76 NT`, `+90 CC`; Hồi HP `+1.85/s`, TL `+1.65/s` | Mua: `18,000,000 Đ` / Không bán | Tầng 10 Cấm Địa • Tiên Thiên Trọng 10 (+2,400 DV) |
| `bt_tu_tien_linh_hai` — **Thái Hư Tụ Linh Đạo Thuật** | Bí Thuật (Tu Tiên) / Thập Tuyệt | Cycle: `160.0`; `+78 TP`, `+62 TPh`, `+84 NT`, `+80 CC`; Hồi HP `+1.40/s`, TL `+1.55/s` | Mua: `12,000,000 Đ` / Không bán | Tầng 10 Cấm Địa • Tiên Thiên Trọng 9 (+2,400 DV) |

---

### 3.3. Bộ Võ Học / Khắc Cốt (`martialSets` — Kích hoạt khi đủ tất cả môn trong bộ đạt Cấp 10 Viên Mãn)

> *Nâng cấp chống lạm phát `33x`:* Mỗi Bộ Võ Học hoàn thành nay cộng thêm **`totalStatsBonusPct` (`+5%` -> `+35%` tổng 5 chỉ số `totalStats`)** bên cạnh các chỉ số phẳng và tốc độ Chu Thiên.

| ID / Tên | Phân loại | Chỉ số cộng thêm / Tác dụng | Giá | Điều kiện kích hoạt |
| :--- | :--- | :--- | :--- | :--- |
| `set_thanh_phong` — **Bộ Thanh Phong Nhập Môn** | Bộ Võ Học (3 môn) | **`+5%` Tổng 5 chỉ số**; `+2 LĐ, TPh, CC`; `+10%` tốc độ vận công; `+10% MaxHP` | — | Viên Mãn: `vk_bat_doan_cam`, `cp_duong_sinh_quyet`, `vk_thai_to_quyen` |
| `set_tho_nap_co` — **Bộ Tĩnh Tâm Thổ Nạp** | Bộ Võ Học (3 môn) | **`+6%` Tổng 5 chỉ số**; `+3 LĐ, CC`, `+4 TPh`; Hồi HP `+0.05/s`; `+10%` tốc độ; `+8% MaxTL` | — | Viên Mãn: `cp_dan_khi_tho_nap`, `cp_tinh_tam_quyet`, `vk_thiet_quyen_co` |
| `set_khai_son_pham` — **Bộ Cương Thạch Khai Sơn** | Bộ Võ Học (4 môn) | **`+8%` Tổng 5 chỉ số**; `+6 LĐ, TPh`, `+4 TP`; Hồi HP `+0.08/s`; `+12%` tốc độ; `+10% MaxHP` | — | Viên Mãn: `cp_xich_huyet_tam_phap`, `vk_thanh_phong_cuoc`, `cp_cuong_thach_cong`, `vk_toai_thach_chuong` |
| `set_thanh_van` — **Bộ Thanh Vân Hoàng Ngọc** | Bộ Võ Học (4 môn) | **`+11%` Tổng 5 chỉ số**; `+6 TPh`, `+5 CC, NT`; Hồi TL `+0.12/s`; `+14%` tốc độ; `+12% MaxTL` | — | Viên Mãn: `cp_huyen_ngoc_cong`, `vk_thiet_bo_sam`, `vk_thanh_van_kiem`, `cp_hoang_sa_am_kinh` |
| `set_liet_hoa_hoang` — **Bộ Liệt Hỏa Toái Phong** | Bộ Võ Học (4 môn) | **`+14%` Tổng 5 chỉ số**; `+10 LĐ`, `+8 TPh, TP`; Hồi HP `+0.12/s`; `+15%` tốc độ; `+14% MaxHP` | — | Viên Mãn: `cp_bach_luyen_kinh`, `vk_ho_hinh_quyen`, `cp_liet_hoa_hoang_kinh`, `vk_toai_phong_kiem` |
| `set_bich_hai` — **Bộ Bích Hải Du Vân** | Bộ Võ Học (3 môn) | **`+17%` Tổng 5 chỉ số**; `+10 TP, CC`, `+8 NT`; Hồi HP `+0.15/s`; `+16%` tốc độ; `+15% MaxHP` | — | Viên Mãn: `cp_bich_hai_trieu_sinh`, `vk_du_van_bo`, `vk_huyen_am_chi` |
| `set_tu_ha_huyen` — **Bộ Tử Hà Vạn Kiếm** | Bộ Võ Học (3 môn) | **`+21%` Tổng 5 chỉ số**; `+14 LĐ, TPh`, `+16 CC`, `+12 NT`; Hồi HP/TL `+0.22/s`; `+18%` tốc độ; `+16% MaxTL` | — | Viên Mãn: `cp_tu_ha_huyen_cong`, `cp_van_kiem_quy_tong`, `vk_huyen_thiet_thuong` |
| `set_thai_cuc` — **Bộ Thái Cực Địa Sát** | Bộ Võ Học (4 môn) | **`+25%` Tổng 5 chỉ số**; `+18 LĐ, TPh`, `+14 NT`; Hồi HP/TL `+0.30/s`; `+20%` tốc độ; `+20% MaxHP` | — | Viên Mãn: `cp_thai_cuc_hoa_kinh`, `vk_pha_khong_chuong`, `cp_dia_sat_chan_kinh`, `vk_thap_phuong_tram` |
| `set_thien_cuong_long` — **Bộ Thiên Cương Địa Long** | Bộ Võ Học (3 môn) | **`+30%` Tổng 5 chỉ số**; `+26 LĐ, TPh, CC`, `+22 NT`; Hồi HP/TL `+0.45/s`; `+24%` tốc độ; `+22% MaxHP` | — | Viên Mãn: `cp_thien_canh_dia_sat`, `vk_dia_long_chuan_quyen`, `cp_thai_co_hon_don` |
| `set_cuu_tieu` — **Bộ Cửu Tiêu Thập Tuyệt** | Bộ Võ Học (5 môn) | **`+35%` Tổng 5 chỉ số**; `+36` cả 5 chỉ số; Hồi HP/TL `+0.70/s`; `+30%` tốc độ; `+28% MaxHP`; `+24% MaxTL` | — | Viên Mãn: `cp_cuu_tieu_thap_tuyet`, `cp_van_co_thanh_thanh`, `vk_thien_ngoai_phi_tien`, `vk_cuu_tieu_kiem_quyet`, `vk_thien_loi_cuu_phap` |

---

### 3.4. Trang Bị Võ Lâm (`equipments` — 57 món & 9 Bộ Trang Bị `equipmentSets`)

#### A. Toàn bộ 57 Trang Bị đơn lẻ (`equipments`)

> *Ghi chú scale chống lạm phát `33x`:* Ngoài chỉ số phẳng nền liệt kê bên dưới, mọi trang bị từ **Phẩm 3 trở lên** (bao gồm đồ Phẩm 1–2 sau khi Dung Hợp lên Phẩm 3+) đều tự động cộng thêm **`% statCap` cảnh giới hiện tại** theo công thức `primaryCapPct = (tier - 2) * 0.25% * (1 + enhance * 0.12)` phân bổ theo `statPriority` (xem Mục 2.6.A).

| ID / Tên | Phân loại / Phẩm chất | Chỉ số cộng thêm / Tác dụng | Giá mua / Giá bán | Điều kiện sở hữu / Nâng cấp |
| :--- | :--- | :--- | :--- | :--- |
| `eq_default_vu_khi` — **Thanh Phong Thiết Kiếm** | Vũ Khí / Nhất Phẩm *(Bộ Mặc Định)* | `+2 Lực Đạo` *(+`% statCap` khi lên 3P+)* | Sở hữu sẵn / Không bán | Khởi đầu • Có thể Dung Hợp 1–10 Phẩm, Cường Hóa +1..+10 |
| `eq_default_mu` — **Bố Y Quan Mão** | Mũ / Nhất Phẩm *(Bộ Mặc Định)* | `+2 Ngộ Tính`; `+12 MaxHP` *(+`% statCap` khi lên 3P+)* | Sở hữu sẵn / Không bán | Khởi đầu • Dung Hợp 1–10P |
| `eq_default_ao` — **Bố Y Võ Phục** | Áo / Nhất Phẩm *(Bộ Mặc Định)* | `+2 Thể Phách`; `+20 MaxHP`; Hồi HP `+0.02/s` *(+`% statCap` khi lên 3P+)* | Sở hữu sẵn / Không bán | Khởi đầu • Dung Hợp 1–10P |
| `eq_default_quan` — **Bố Y Hạ Y** | Quần / Nhất Phẩm *(Bộ Mặc Định)* | `+2 Thể Phách`; `+12 MaxTL` *(+`% statCap` khi lên 3P+)* | Sở hữu sẵn / Không bán | Khởi đầu • Dung Hợp 1–10P |
| `eq_default_giay` — **Thảo Biên Lý** | Giày / Nhất Phẩm *(Bộ Mặc Định)* | `+2 Thân Pháp`; `+12 MaxTL`; Hồi TL `+0.02/s` *(+`% statCap` khi lên 3P+)* | Sở hữu sẵn / Không bán | Khởi đầu • Dung Hợp 1–10P |
| `eq_default_gang_tay` — **Ma Bố Hộ Uyển** | Găng Tay / Nhất Phẩm *(Bộ Mặc Định)* | `+2 Lực Đạo`; Hồi TL `+0.02/s` *(+`% statCap` khi lên 3P+)* | Sở hữu sẵn / Không bán | Khởi đầu • Dung Hợp 1–10P |
| `eq_default_phu_kien` — **Thanh Ngọc Tín Vật** | Phụ Kiện / Nhất Phẩm *(Bộ Mặc Định)* | `+2 Căn Cơ`; Hồi HP `+0.01/s`, TL `+0.02/s` *(+`% statCap` khi lên 3P+)* | Sở hữu sẵn / Không bán | Khởi đầu • Dung Hợp 1–10P |
| `eq_wp_bamboo` — **Thanh Trúc Kiếm** | Vũ Khí / Nhất Phẩm *(Bộ Thanh Phong)* | `+3 Lực Đạo` | Mua: `1,500 Đ` / Bán: `750 Đ` | Phàm Trần • Dung Hợp & Cường Hóa |
| `eq_hm_cloth` — **Thanh Phong Quan Mão** | Mũ / Nhất Phẩm *(Bộ Thanh Phong)* | `+3 Ngộ Tính`; `+15 MaxHP` | Mua: `1,100 Đ` / Bán: `550 Đ` | Phàm Trần |
| `eq_ar_cloth` — **Võ Phục Vải Thô** | Áo / Nhất Phẩm *(Bộ Thanh Phong)* | `+2 Thể Phách`; `+25 MaxHP`; Hồi HP `+0.02/s` | Mua: `1,200 Đ` / Bán: `600 Đ` | Phàm Trần |
| `eq_pt_cloth` — **Thanh Phong Hạ Y** | Quần / Nhất Phẩm *(Bộ Thanh Phong)* | `+3 Thân Pháp`; `+15 MaxTL` | Mua: `1,450 Đ` / Bán: `725 Đ` | Phàm Trần |
| `eq_bt_straw` — **Thanh Sơn Thảo Lý** | Giày / Nhất Phẩm *(Bộ Thanh Phong)* | `+2 Thân Pháp`; `+15 MaxTL`; Hồi TL `+0.02/s` | Mua: `1,300 Đ` / Bán: `650 Đ` | Phàm Trần |
| `eq_gt_thanh_phong` — **Thanh Phong Hộ Uyển** | Găng Tay / Nhất Phẩm *(Bộ Thanh Phong)* | `+3 Lực Đạo`; Hồi TL `+0.02/s` | Mua: `1,250 Đ` / Bán: `625 Đ` | Phàm Trần |
| `eq_ac_wood` — **Trầm Hương Mộc Bội** | Phụ Kiện / Nhất Phẩm *(Bộ Thanh Phong)* | `+3 Căn Cơ`; Hồi TL `+0.03/s` | Mua: `3,400 Đ` / Bán: `1,700 Đ` | Phàm Trần |
| `eq_wp_iron` — **Hàn Thiết Trường Đao** | Vũ Khí / Nhị Phẩm *(Bộ Hàn Thiết)* | `+9 Lực Đạo` | Mua: `14,000 Đ` / Bán: `7,000 Đ` | Minh Kình |
| `eq_hm_iron` — **Hàn Thiết Khôi Mão** | Mũ / Nhị Phẩm *(Bộ Hàn Thiết)* | `+8 Căn Cơ`; `+65 MaxHP`; Hồi HP `+0.03/s` | Mua: `13,500 Đ` / Bán: `6,750 Đ` | Minh Kình |
| `eq_ar_silk` — **Thanh Lam Tằm Giáp** | Áo / Nhị Phẩm *(Bộ Hàn Thiết)* | `+8 Thể Phách`; `+95 MaxHP`; Hồi HP `+0.06/s` | Mua: `16,000 Đ` / Bán: `8,000 Đ` | Minh Kình |
| `eq_pt_iron` — **Huyền Thiết Hộ Thoái** | Quần / Nhị Phẩm *(Bộ Hàn Thiết)* | `+8 Thể Phách`; `+55 MaxHP`; `+45 MaxTL`; Hồi TL `+0.04/s` | Mua: `13,000 Đ` / Bán: `6,500 Đ` | Minh Kình |
| `eq_bt_wind` — **Truy Phong Hài** | Giày / Nhị Phẩm *(Bộ Hàn Thiết)* | `+9 Thân Pháp`; `+50 MaxTL`; Hồi TL `+0.07/s` | Mua: `12,000 Đ` / Bán: `6,000 Đ` | Minh Kình |
| `eq_gt_han_thiet` — **Hàn Thiết Quyền Sáo** | Găng Tay / Nhị Phẩm *(Bộ Hàn Thiết)* | `+8 Lực Đạo`; `+40 MaxTL`; Hồi TL `+0.05/s` | Mua: `13,800 Đ` / Bán: `6,900 Đ` | Minh Kình |
| `eq_ac_han_thiet` — **Hàn Thiết Hộ Tâm Ngọc** | Phụ Kiện / Nhị Phẩm *(Bộ Hàn Thiết)* | `+9 Căn Cơ`; Hồi HP `+0.05/s`, TL `+0.06/s` | Mua: `15,500 Đ` / Bán: `7,750 Đ` | Minh Kình |
| `eq_wp_liet_hoa` — **Liệt Hỏa Trọng Kiếm** | Vũ Khí / Tam Phẩm *(Bộ Liệt Hỏa)* | `+14 Lực Đạo`, **`+0.25% statCap` LĐ** | Mua: `32,000 Đ` / Bán: `16,000 Đ` | Minh Kình |
| `eq_hm_liet_hoa` — **Xích Viêm Khôi Quán** | Mũ / Tam Phẩm *(Bộ Liệt Hỏa)* | `+13 Ngộ Tính`, **`+0.25% statCap` NT**; `+95 MaxHP`; Hồi HP `+0.05/s` | Mua: `28,000 Đ` / Bán: `14,000 Đ` | Minh Kình |
| `eq_ar_liet_hoa` — **Liệt Hỏa Lân Giáp** | Áo / Tam Phẩm *(Bộ Liệt Hỏa)* | `+14 Thể Phách`, **`+0.25% statCap` TPh**; `+140 MaxHP`; Hồi HP `+0.09/s` | Mua: `36,000 Đ` / Bán: `18,000 Đ` | Minh Kình |
| `eq_pt_liet_hoa` — **Xích Đồng Hộ Thoái** | Quần / Tam Phẩm *(Bộ Liệt Hỏa)* | `+13 Thể Phách`, **`+0.25% statCap` TPh**; `+90 MaxHP`; `+65 MaxTL`; Hồi TL `+0.06/s` | Mua: `30,000 Đ` / Bán: `15,000 Đ` | Minh Kình |
| `eq_bt_liet_hoa` — **Viêm Long Chiến Ngoa** | Giày / Tam Phẩm *(Bộ Liệt Hỏa)* | `+13 Thân Pháp`, **`+0.25% statCap` TP**; `+70 MaxTL`; Hồi TL `+0.08/s` | Mua: `29,000 Đ` / Bán: `14,500 Đ` | Minh Kình |
| `eq_gt_liet_hoa` — **Liệt Hỏa Thiết Thủ** | Găng Tay / Tam Phẩm *(Bộ Liệt Hỏa)* | `+14 Lực Đạo`, **`+0.25% statCap` LĐ**; `+60 MaxTL`; Hồi TL `+0.07/s` | Mua: `31,000 Đ` / Bán: `15,500 Đ` | Minh Kình |
| `eq_ac_liet_hoa` — **Xích Dương Ngọc Bội** | Phụ Kiện / Tam Phẩm *(Bộ Liệt Hỏa)* | `+14 Căn Cơ`, **`+0.25% statCap` CC**; Hồi HP `+0.07/s`, TL `+0.08/s` | Mua: `38,000 Đ` / Bán: `19,000 Đ` | Minh Kình |
| `eq_ac_skyjade` — **Thiên Thanh Ngọc Bội** | Phụ Kiện / Tam Phẩm *(Đơn lẻ)* | `+16 Căn Cơ`, **`+0.25% statCap` CC**; Hồi HP `+0.09/s`, TL `+0.11/s` | Mua: `52,000 Đ` / Bán: `26,000 Đ` | Ám Kình |
| `eq_wp_am_kinh` — **Thanh Sương Đoản Kiếm** | Vũ Khí / Tứ Phẩm *(Bộ Huyền Âm)* | `+14 Lực Đạo`, `+11 Thân Pháp` + **`+0.50%/+0.36% statCap`** | Mua: `42,000 Đ` / Bán: `21,000 Đ` | Ám Kình |
| `eq_hm_am_kinh` — **Huyền Âm Nguyệt Quán** | Mũ / Tứ Phẩm *(Bộ Huyền Âm)* | `+12 Căn Cơ`, `+10 Ngộ Tính` + **`+0.50%/+0.36% statCap`**; `+130 MaxHP`; Hồi HP `+0.08/s` | Mua: `38,000 Đ` / Bán: `19,000 Đ` | Ám Kình |
| `eq_ar_am_kinh` — **Huyền Âm Kình Y** | Áo / Tứ Phẩm *(Bộ Huyền Âm)* | `+15 Thể Phách`, `+10 Thân Pháp` + **`+0.50%/+0.36% statCap`**; `+190 MaxHP`; Hồi HP `+0.12/s` | Mua: `48,000 Đ` / Bán: `24,000 Đ` | Ám Kình |
| `eq_pt_am_kinh` — **Huyền Âm Tật Bộ Hạ Y** | Quần / Tứ Phẩm *(Bộ Huyền Âm)* | `+12 Thân Pháp`, `+9 Thể Phách` + **`+0.50%/+0.36% statCap`**; `+85 MaxTL`; Hồi TL `+0.09/s` | Mua: `46,000 Đ` / Bán: `23,000 Đ` | Ám Kình |
| `eq_bt_am_kinh` — **Vô Ảnh Vân Lý** | Giày / Tứ Phẩm *(Bộ Huyền Âm)* | `+14 Thân Pháp`, `+6 Ngộ Tính` + **`+0.50%/+0.36% statCap`**; `+90 MaxTL`; Hồi TL `+0.11/s` | Mua: `44,000 Đ` / Không bán | Ám Kình |
| `eq_gt_huyen_am` — **Huyền Âm Tơ Thủ Sáo** | Găng Tay / Tứ Phẩm *(Bộ Huyền Âm)* | `+12 Lực Đạo`, `+10 Thân Pháp` + **`+0.50%/+0.36% statCap`**; `+75 MaxTL`; Hồi TL `+0.10/s` | Mua: `45,000 Đ` / Bán: `22,500 Đ` | Ám Kình |
| `eq_ac_am_kinh` — **Huyền Âm Lệnh Bài** | Phụ Kiện / Tứ Phẩm *(Bộ Huyền Âm)* | `+14 Căn Cơ`, `+13 Ngộ Tính` + **`+0.50%/+0.36% statCap`**; Hồi HP/TL `+0.10/s` | Mua: `55,000 Đ` / Bán: `27,500 Đ` | Ám Kình |
| `eq_wp_jade` — **Bích Tiêu Ngọc Kiếm** | Vũ Khí / Ngũ Phẩm *(Bộ Lưu Vân)* | `+22 Lực Đạo`, `+14 Căn Cơ` + **`+0.75%/+0.54% statCap`** | Mua: `78,000 Đ` / Bán: `39,000 Đ` | Tông Sư |
| `eq_hm_luu_van` — **Lưu Vân Thanh Ngọc Quán** | Mũ / Ngũ Phẩm *(Bộ Lưu Vân)* | `+19 Căn Cơ`, `+17 Ngộ Tính` + **`+0.75%/+0.54% statCap`**; `+240 MaxHP`; Hồi HP `+0.13/s` | Mua: `70,000 Đ` / Bán: `35,000 Đ` | Tông Sư |
| `eq_ar_luu_van` — **Lưu Vân Bạch Lân Giáp** | Áo / Ngũ Phẩm *(Bộ Lưu Vân)* | `+22 Thể Phách`, `+16 Căn Cơ` + **`+0.75%/+0.54% statCap`**; `+340 MaxHP`; Hồi HP `+0.18/s` | Mua: `88,000 Đ` / Bán: `44,000 Đ` | Tông Sư |
| `eq_pt_cloud` — **Lưu Vân Hộ Tĩnh Quần** | Quần / Ngũ Phẩm *(Bộ Lưu Vân)* | `+19 Thân Pháp`, `+15 Thể Phách` + **`+0.75%/+0.54% statCap`**; `+220 MaxHP`; `+110 MaxTL`; Hồi TL `+0.14/s` | Mua: `72,000 Đ` / Bán: `36,000 Đ` | Tông Sư |
| `eq_bt_mist` — **Đạp Vụ Ngọc Hài** | Giày / Ngũ Phẩm *(Bộ Lưu Vân)* | `+20 Thân Pháp`, `+8 Ngộ Tính` + **`+0.75%/+0.54% statCap`**; `+120 MaxTL`; Hồi TL `+0.16/s` | Mua: `68,000 Đ` / Bán: `34,000 Đ` | Tông Sư |
| `eq_gt_luu_van` — **Lưu Vân Linh Thủ** | Găng Tay / Ngũ Phẩm *(Bộ Lưu Vân)* | `+19 Lực Đạo`, `+15 Ngộ Tính` + **`+0.75%/+0.54% statCap`**; `+180 MaxHP`; Hồi TL `+0.15/s` | Mua: `74,000 Đ` / Bán: `37,000 Đ` | Tông Sư |
| `eq_ac_luu_van` — **Lưu Vân Tông Sư Ngọc** | Phụ Kiện / Ngũ Phẩm *(Bộ Lưu Vân)* | `+21 Căn Cơ`, `+20 Ngộ Tính` + **`+0.75%/+0.54% statCap`**; Hồi HP `+0.15/s`, TL `+0.16/s` | Mua: `95,000 Đ` / Bán: `47,500 Đ` | Tông Sư |
| `eq_wp_dai_tong_su` — **Long Tuyền Hóa Kình Thương** | Vũ Khí / Lục Phẩm *(Bộ Long Tuyền)* | `+34 Lực Đạo`, `+24 Thể Phách` + **`+1.00%/+0.72% statCap`**; Hồi HP `+0.18/s` | Mua: `260,000 Đ` / Bán: `130,000 Đ` | Đại Tông Sư |
| `eq_hm_cloud` — **Lưu Vân Tử Kim Quán** | Mũ / Lục Phẩm *(Bộ Long Tuyền)* | `+26 Căn Cơ`, `+22 Ngộ Tính` + **`+1.00%/+0.72% statCap`**; `+360 MaxHP`; Hồi HP `+0.16/s` | Mua: `195,000 Đ` / Bán: `97,500 Đ` | Đại Tông Sư |
| `eq_ar_cloud` — **Lưu Vân Huyền Bào** | Áo / Lục Phẩm *(Bộ Long Tuyền)* | `+30 Thể Phách`, `+22 Lực Đạo` + **`+1.00%/+0.72% statCap`**; `+520 MaxHP`; Hồi HP `+0.25/s` | Mua: `240,000 Đ` / Bán: `120,000 Đ` | Đại Tông Sư |
| `eq_pt_dai_tong_su` — **Long Tuyền Hộ Tĩnh Quần** | Quần / Lục Phẩm *(Bộ Long Tuyền)* | `+28 Thân Pháp`, `+26 Thể Phách` + **`+1.00%/+0.72% statCap`**; `+400 MaxHP`; `+180 MaxTL`; Hồi TL `+0.22/s` | Mua: `210,000 Đ` / Bán: `105,000 Đ` | Đại Tông Sư |
| `eq_bt_dai_tong_su` — **Long Tuyền Đạp Vân Ngoa** | Giày / Lục Phẩm *(Bộ Long Tuyền)* | `+28 Thân Pháp`, `+14 Ngộ Tính` + **`+1.00%/+0.72% statCap`**; `+200 MaxTL`; Hồi TL `+0.26/s` | Mua: `198,000 Đ` / Bán: `99,000 Đ` | Đại Tông Sư |
| `eq_gt_dai_tong_su` — **Long Tuyền Kim Ti Thủ Sáo** | Găng Tay / Lục Phẩm *(Bộ Long Tuyền)* | `+30 Lực Đạo`, `+24 Thể Phách` + **`+1.00%/+0.72% statCap`**; `+340 MaxHP`; Hồi TL `+0.24/s` | Mua: `225,000 Đ` / Bán: `112,500 Đ` | Đại Tông Sư |
| `eq_ac_dai_tong_su` — **Long Tuyền Phá Cảnh Ấn** | Phụ Kiện / Lục Phẩm *(Bộ Long Tuyền)* | `+30 Căn Cơ`, `+28 Ngộ Tính` + **`+1.00%/+0.72% statCap`**; Hồi HP `+0.22/s`, TL `+0.24/s` | Mua: `285,000 Đ` / Bán: `142,500 Đ` | Đại Tông Sư |
| `eq_wp_hau_thien` — **Thái Hư Chân Khí Kiếm** | Vũ Khí / Thất Phẩm *(Bộ Thái Hư)* | `+42 Lực Đạo`, `+32 Thân Pháp`, `+28 Căn Cơ` + **`+1.25%/+0.90%/+0.69% statCap`**; Hồi HP `+0.28/s` | Mua: `520,000 Đ` / Bán: `260,000 Đ` | Hậu Thiên |
| `eq_hm_hau_thien` — **Thái Hư Linh Ngọc Quán** | Mũ / Thất Phẩm *(Bộ Thái Hư)* | `+34 Căn Cơ`, `+30 Ngộ Tính`, `+20 Thể Phách` + **`+1.25%/+0.90%/+0.69% statCap`**; `+750 MaxHP`; Hồi HP `+0.30/s` | Mua: `460,000 Đ` / Bán: `230,000 Đ` | Hậu Thiên |
| `eq_ar_hau_thien` — **Hậu Thiên Hỗn Nguyên Giáp** | Áo / Thất Phẩm *(Bộ Thái Hư)* | `+38 Thể Phách`, `+28 Căn Cơ`, `+18 Lực Đạo` + **`+1.25%/+0.90%/+0.69% statCap`**; `+1,100 MaxHP`; Hồi HP `+0.42/s` | Mua: `580,000 Đ` / Bán: `290,000 Đ` | Hậu Thiên |
| `eq_pt_hau_thien` — **Thái Hư Ngự Khí Quần** | Quần / Thất Phẩm *(Bộ Thái Hư)* | `+32 Thân Pháp`, `+28 Thể Phách`, `+20 Lực Đạo` + **`+1.25%/+0.90%/+0.69% statCap`**; `+720 MaxHP`; `+290 MaxTL`; Hồi TL `+0.34/s` | Mua: `480,000 Đ` / Bán: `240,000 Đ` | Hậu Thiên |
| `eq_bt_hau_thien` — **Thái Hư Bộ Hư Hài** | Giày / Thất Phẩm *(Bộ Thái Hư)* | `+36 Thân Pháp`, `+22 Ngộ Tính`, `+18 Căn Cơ` + **`+1.25%/+0.90%/+0.69% statCap`**; `+320 MaxTL`; Hồi TL `+0.38/s` | Mua: `450,000 Đ` / Bán: `225,000 Đ` | Hậu Thiên |
| `eq_gt_hau_thien` — **Thái Hư Hỗn Nguyên Thủ Sáo** | Găng Tay / Bát Phẩm *(Bộ Thái Hư)* | `+36 Lực Đạo`, `+28 Thể Phách`, `+24 Căn Cơ` + **`+1.50%/+1.08%/+0.83% statCap`**; `+680 MaxHP`; Hồi HP `+0.32/s`, TL `+0.36/s` | Mua: `540,000 Đ` / Bán: `270,000 Đ` | Hậu Thiên |
| `eq_ac_nineheavens` — **Cửu Tiêu Linh Ấn** | Phụ Kiện / Bát Phẩm *(Bộ Thái Hư)* | `+40 Căn Cơ`, `+38 Ngộ Tính`, `+26 Thể Phách` + **`+1.50%/+1.08%/+0.83% statCap`**; `+800 MaxHP`; `+240 MaxTL`; Hồi HP/TL `+0.45/s` | Mua: `880,000 Đ` / Bán: `440,000 Đ` | Hậu Thiên |
| `eq_wp_tien_thien` — **Cửu Tiêu Phá Kiếp Thần Kiếm** | Vũ Khí / Thập Tuyệt *(Bộ Thần Trang)* | `+54 LĐ`, `+44 TP`, `+40 CC`, `+34 NT` + **`+2.00%/+1.44%/+1.10%/+0.84% statCap`**; `+1,200 MaxHP`; Hồi HP `+0.65/s` | Mua: `1,450,000 Đ` / Bán: `725,000 Đ` | Tiên Thiên |
| `eq_hm_tien_thien` — **Cửu Tiêu Đế Ngọc Quán** | Mũ / Cửu Phẩm *(Bộ Thần Trang)* | `+48 Căn Cơ`, `+42 Ngộ Tính`, `+26 Thể Phách` + **`+1.75%/+1.26%/+0.96% statCap`**; `+1,400 MaxHP`; Hồi HP `+0.55/s` | Mua: `1,150,000 Đ` / Bán: `575,000 Đ` | Tiên Thiên |
| `eq_ar_tien_thien` — **Thập Tuyệt Tiên Thiên Thần Bào** | Áo / Cửu Phẩm *(Bộ Thần Trang)* | `+56 Thể Phách`, `+44 Căn Cơ`, `+32 Lực Đạo` + **`+1.75%/+1.26%/+0.96% statCap`**; `+2,200 MaxHP`; Hồi HP `+0.90/s` | Mua: `1,580,000 Đ` / Bán: `790,000 Đ` | Tiên Thiên |
| `eq_pt_tien_thien` — **Tiên Thiên Tinh Vân Hộ Thoái** | Quần / Cửu Phẩm *(Bộ Thần Trang)* | `+44 Thân Pháp`, `+36 Thể Phách`, `+28 Lực Đạo` + **`+1.75%/+1.26%/+0.96% statCap`**; `+1,200 MaxHP`; `+460 MaxTL`; Hồi TL `+0.58/s` | Mua: `1,050,000 Đ` / Bán: `525,000 Đ` | Tiên Thiên |
| `eq_bt_tien_thien` — **Lăng Tiêu Ngự Phong Hài** | Giày / Cửu Phẩm *(Bộ Thần Trang)* | `+50 Thân Pháp`, `+30 Ngộ Tính`, `+26 Căn Cơ` + **`+1.75%/+1.26%/+0.96% statCap`**; `+520 MaxTL`; Hồi TL `+0.65/s` | Mua: `980,000 Đ` / Bán: `490,000 Đ` | Tiên Thiên |
| `eq_gt_tien_thien` — **Cửu Tiêu Lôi Đình Hộ Uyển** | Găng Tay / Cửu Phẩm *(Bộ Thần Trang)* | `+48 Lực Đạo`, `+40 Thân Pháp`, `+36 Ngộ Tính` + **`+1.75%/+1.26%/+0.96% statCap`**; `+1,350 MaxHP`; `+440 MaxTL`; Hồi HP `+0.60/s`, TL `+0.65/s` | Mua: `1,280,000 Đ` / Bán: `640,000 Đ` | Tiên Thiên |
| `eq_ac_tien_thien` — **Thập Tuyệt Tạo Hóa Ngọc Bội** | Phụ Kiện / Thập Tuyệt *(Bộ Thần Trang)* | `+36 LĐ, TPh, TP`, `+52 CC, NT` + **`+2.00%..+0.70% statCap`** (5 dòng); `+1,800 MaxHP`; `+600 MaxTL`; Hồi HP/TL `+0.85/s` | Mua: `1,650,000 Đ` / Bán: `825,000 Đ` | Tiên Thiên |

#### B. Hiệu ứng Bộ Trang Bị (`equipmentSets` — Cộng dồn các mốc 2 / 4 / 6 / 7 món đang mặc)

> *Nâng cấp chống lạm phát `33x`:* Các bộ từ **3 Phẩm trở lên** cộng thêm **`statCapBonusPct`** vào cả 5 chỉ số theo trần cảnh giới hiện tại (`statCap`), giúp việc sưu tầm đủ bộ luôn giữ nguyên giá trị tới Tiên Thiên.

| ID / Tên Bộ | Hệ Phái | Mốc 2 Món | Mốc 4 Món | Mốc 6 Món | Mốc 7 Món |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `eq_set_default` — **Bộ Mặc Định** | Mặc Định | `+1 LĐ, TPh` | `+25 HP`, `+0.03 HP/s` | `+2` cả 5 chỉ số, `+20 TL`, `+0.04 TL/s` | `+3` cả 5 chỉ số, `+40 HP`, `+0.05 HP/TL/s` |
| `eq_set_thanh_phong` — **Bộ Thanh Phong (1P)** | Tu Luyện | `+2 LĐ, TPh` | `+35 HP`, `+0.04 HP/s` | `+4` cả 5 chỉ số, `+25 TL`, `+0.05 TL/s` | `+3` cả 5 chỉ số, `+30 HP`, `+0.04 HP/s` |
| `eq_set_han_thiet` — **Bộ Hàn Thiết (2P)** | Cương Mãnh | `+6 LĐ, TP` | `+140 HP`, `+0.12 HP/s` | `+10` cả 5 chỉ số, `+80 TL`, `+0.15 TL/s` | `+8` cả 5 chỉ số, `+120 HP`, `+0.10 HP/s` |
| `eq_set_liet_hoa` — **Bộ Liệt Hỏa (3P)** | Cương Mãnh | `+9 LĐ, TPh`; **`+0.5% statCap` 5 chỉ số** | `+200 HP`, `+0.16 HP/s`; **`+0.5% statCap`** | `+13` cả 5 chỉ số, `+110 TL`, `+0.20 TL/s`; **`+1.0% statCap`** | `+10` cả 5 chỉ số, `+180 HP`, `+0.14 HP/s`; **`+1.0% statCap`** *(Tổng `+3.0%`)* |
| `eq_set_huyen_am` — **Bộ Huyền Âm (4P)** | Thân Pháp | `+10 TP, CC`; **`+0.8% statCap` 5 chỉ số** | `+260 HP`, `+0.22 HP/s`; **`+0.8% statCap`** | `+16` cả 5 chỉ số, `+140 TL`, `+0.26 TL/s`; **`+1.2% statCap`** | `+12` cả 5 chỉ số, `+220 HP`, `+0.18 HP/s`; **`+1.2% statCap`** *(Tổng `+4.0%`)* |
| `eq_set_cuu_tieu` — **Bộ Lưu Vân (5P)** | Tu Luyện | `+15 CC, NT`; **`+1.0% statCap` 5 chỉ số** | `+450 HP`, `+0.35 HP/s`; **`+1.0% statCap`** | `+22` cả 5 chỉ số, `+200 TL`, `+0.40 TL/s`; **`+1.5% statCap`** | `+16` cả 5 chỉ số, `+360 HP`, `+0.25 TL/s`; **`+2.0% statCap`** *(Tổng `+5.5%`)* |
| `eq_set_long_tuyen` — **Bộ Long Tuyền (6P)** | Cương Mãnh | `+20 LĐ, TPh`; **`+1.2% statCap` 5 chỉ số** | `+680 HP`, `+0.48 HP/s`; **`+1.3% statCap`** | `+28` cả 5 chỉ số, `+280 TL`, `+0.52 TL/s`; **`+2.0% statCap`** | `+22` cả 5 chỉ số, `+520 HP`, `+0.35 HP/s`; **`+2.5% statCap`** *(Tổng `+7.0%`)* |
| `eq_set_thai_hu` — **Bộ Thái Hư (7–8P)** | Thân Pháp | `+26 CC, NT`; **`+1.5% statCap` 5 chỉ số** | `+1,050 HP`, `+0.65 HP/s`; **`+2.0% statCap`** | `+36` cả 5 chỉ số, `+360 TL`, `+0.68 TL/s`; **`+2.5% statCap`** | `+28` cả 5 chỉ số, `+850 HP`, `+0.45 HP/TL/s`; **`+3.5% statCap`** *(Tổng `+9.5%`)* |
| `eq_set_tien_thien` — **Bộ Cửu Tiêu Thần Trang (9–10P)** | Tu Luyện | `+34 LĐ, CC`; **`+2.0% statCap` 5 chỉ số** | `+1,600 HP`, `+0.85 HP/s`; **`+2.5% statCap`** | `+48` cả 5 chỉ số, `+500 TL`, `+0.90 TL/s`; **`+3.0% statCap`** | `+40` cả 5 chỉ số, `+1,400 HP`, `+360 TL`, `+0.70 HP/TL/s`; **`+4.5% statCap`** *(Tổng `+12.0%`)* |

---

### 3.5. Phôi & Khoáng Thạch Rèn Luyện (`equipmentMaterials`)

> *Tiện ích QoL:* Hỗ trợ mua nhanh **`x1 / x10`** tại Thần Binh Phố và **Cường Hóa Nhanh / Dung Hợp** dùng trực tiếp vật liệu từ túi (bao gồm vật liệu săn được từ **Lịch Luyện**).

| ID / Tên | Phân loại / Phẩm chất | Chỉ số cộng thêm / Tác dụng | Giá mua / Giá bán | Điều kiện sở hữu / Nâng cấp |
| :--- | :--- | :--- | :--- | :--- |
| `mat_khoang_tho` — **Huyền Thiết Khoáng Thô** | Khoáng Thạch / Nhất Phẩm | Cường hóa & Dung hợp trang bị Phẩm `1–3` | Mua: `400 Đ` / Bán: `200 Đ` | Phàm Trần *(Rơi tại Thanh Khê, Hắc Phong)* |
| `mat_tinh_thiet_khoang` — **Bách Luyện Tinh Thiết Khoáng** | Khoáng Thạch / Tứ Phẩm | Cường hóa & Dung hợp trang bị Phẩm `4–6` | Mua: `3,500 Đ` / Bán: `1,750 Đ` | Ám Kình *(Rơi tại U Minh, Vạn Kiếm, Huyền Băng)* |
| `mat_tu_kim_khoang` — **Tử Kim Linh Khoáng** | Khoáng Thạch / Thất Phẩm | Cường hóa & Dung hợp trang bị Phẩm `7–9` | Mua: `28,000 Đ` / Bán: `14,000 Đ` | Hậu Thiên *(Rơi tại Thái Hư)* |
| `mat_thap_tuyet_than_thach` — **Thập Tuyệt Thần Thạch** | Khoáng Thạch / Thập Tuyệt | Cường hóa & Dung hợp trang bị Phẩm `10` | Mua: `180,000 Đ` / Bán: `90,000 Đ` | Tiên Thiên *(Rơi tại Cửu Tiêu Thần Khư)* |
| `mat_phoi_pham` — **Phàm Thiết Phôi** | Phôi / Nhị Phẩm | Dung hợp thăng phẩm trang bị lên Phẩm `2–4` | Mua: `1,800 Đ` / Bán: `900 Đ` | Phàm Trần *(Rơi tại Thanh Khê, Hắc Phong, U Minh)* |
| `mat_linh_phoi` — **Tông Sư Linh Phôi** | Phôi / Ngũ Phẩm | Dung hợp thăng phẩm trang bị lên Phẩm `5–7` | Mua: `16,000 Đ` / Bán: `8,000 Đ` | Tông Sư *(Rơi tại Vạn Kiếm, Huyền Băng)* |
| `mat_tien_phoi` — **Hậu Thiên Tiên Phôi** | Phôi / Bát Phẩm | Dung hợp thăng phẩm trang bị lên Phẩm `8–9` | Mua: `95,000 Đ` / Bán: `47,500 Đ` | Hậu Thiên *(Rơi tại Thái Hư)* |
| `mat_thap_tuyet_phoi` — **Thập Tuyệt Nguyên Phôi** | Phôi / Thập Tuyệt | Dung hợp thăng phẩm trang bị lên Phẩm `10` | Mua: `450,000 Đ` / Bán: `225,000 Đ` | Tiên Thiên *(Rơi tại Cửu Tiêu Thần Khư)* |

---

### 3.6. Đan Dược, Thuốc & Thịt Thú Quý (`consumables`)

> *Tiện ích QoL (`Use x10 / Use Max`):* Toàn bộ Đan Dược và Thịt Thú Quý hỗ trợ dùng **`x1`**, **`x10`**, **`Tối Đa (Use Max)`** (tự dừng đúng mức chạm trần `statCap`, `maxHp`, `maxStamina` hoặc `999 KH`), và **bán lại 50% giá gốc** (`floor(priceCopper * 0.5)`). Đan Tẩy Tủy chuyển từ cộng số phẳng sang cộng **`%` của `statCap` cảnh giới hiện tại** (tối thiểu `0.5` ở Phàm Trần).

| ID / Tên | Phân loại / Phẩm chất | Chỉ số cộng thêm / Tác dụng | Giá mua / Giá bán | Điều kiện sở hữu / Nâng cấp |
| :--- | :--- | :--- | :--- | :--- |
| `pill_kim_sang` — **Kim Sang Dược** | Trị Thương / Nhất Phẩm | Hồi `+55 HP` | Mua: `320 Đ` / Bán: `160 Đ` | Phàm Trần *(Dùng x1/x10/Max)* |
| `pill_hoi_luc` — **Hồi Lực Hoàn** | Hồi Thể Lực / Nhất Phẩm | Hồi `+60 TL` | Mua: `380 Đ` / Bán: `190 Đ` | Phàm Trần *(Dùng x1/x10/Max)* |
| `pill_tieu_hoan_dan` — **Tiểu Hoàn Đan** | Trị Thương / Nhị Phẩm | Hồi `+240 HP`, `+140 TL` | Mua: `2,100 Đ` / Bán: `1,050 Đ` | Minh Kình *(Dùng x1/x10/Max)* |
| `pill_dai_hoan_dan` — **Đại Hoàn Đan** | Trị Thương / Ngũ Phẩm | Hồi `+850 HP`, `+320 TL` | Mua: `12,500 Đ` / Bán: `6,250 Đ` | Tông Sư *(Dùng x1/x10/Max)* |
| `pill_sinh_sinh_tao_hoa` — **Sinh Sinh Tạo Hóa Đan** | Trị Thương / Thất Phẩm | Hồi `+2,800 HP`, `+800 TL` | Mua: `68,000 Đ` / Bán: `34,000 Đ` | Hậu Thiên *(Dùng x1/x10/Max)* |
| `pill_khi_huyet_so` — **Tráng Cốt Khí Huyết Đan** | Đan Tu Vi / Nhất Phẩm | `+12 Khí Huyết` (chỉ dùng khi đang ở Phàm Trần đã Khai Mạch) | Mua: `1,800 Đ` / Bán: `900 Đ` | Phàm Trần (cũng phát qua bổng lộc Võ Quán) |
| `pill_long_huyet` — **Xích Huyết Ngưng Tủy Đan** | Đan Tu Vi / Nhị Phẩm | `+35 Khí Huyết`, `+60 HP` | Mua: `7,200 Đ` / Bán: `3,600 Đ` | Phàm Trần (nguyên liệu tiến hóa Bản Mệnh Bậc 2) |
| `pill_pha_minh_dan` — **Trúc Cơ Phá Kình Đan** | Đan Tu Vi / Tam Phẩm | `+80 Khí Huyết`, `+100 HP`, `+80 TL` | Mua: `14,000 Đ` / Bán: `7,000 Đ` | Phàm Trần |
| `pill_tu_kinh` — **Tụ Kình Đan** | Đan Tu Vi / Nhị Phẩm | `+10 Nội Kình` (chỉ dùng khi đang tích `Nội Kình`) | Mua: `6,500 Đ` / Bán: `3,250 Đ` | Minh Kình |
| `pill_ngung_am_pha_canh` — **Ngưng Ám Phá Cảnh Đan** | Phá Cảnh / Tứ Phẩm | `+45 Nội Kình`, `+250 HP`, `+150 TL` | Mua: `22,000 Đ` / Bán: `11,000 Đ` | Ám Kình (hộ tâm Minh Kình Thập Tuyệt & Bản Mệnh Bậc 4) |
| `pill_hoa_kinh` — **Ngọc Lộ Hóa Kình Đan** | Đan Tu Vi / Tứ Phẩm | `+45 Hóa Kình` | Mua: `35,000 Đ` / Bán: `17,500 Đ` | Tông Sư |
| `pill_tong_su_pha_canh` — **Long Hổ Phá Cảnh Đan** | Phá Cảnh / Lục Phẩm | `+140 Hóa Kình`, `+600 HP`, `+250 TL` | Mua: `95,000 Đ` / Bán: `47,500 Đ` | Đại Tông Sư (hộ tâm Tông Sư Thập Tuyệt & Bản Mệnh Bậc 6) |
| `pill_chan_khi` — **Cửu Chuyển Chân Khí Đan** | Đan Tu Vi / Thất Phẩm | `+120 Chân Khí`, `+800 HP`, `+300 TL` | Mua: `160,000 Đ` / Bán: `80,000 Đ` | Hậu Thiên |
| `pill_thai_at_chan_khi` — **Thái Ất Quy Chân Đan** | Phá Cảnh / Cửu Phẩm | `+400 Chân Khí`, `+2,200 HP`, `+650 TL` | Mua: `420,000 Đ` / Bán: `210,000 Đ` | Tiên Thiên (hộ tâm Tiên Thiên Thập Tuyệt & Bản Mệnh Bậc 10) |
| `pill_tay_tuy` — **Dịch Cân Tẩy Tủy Tán** | Tẩy Tủy / Nhị Phẩm | **`+1.5% statCap`** vĩnh viễn cả 5 chỉ số gốc (chặn theo trần) | Mua: `3,200 Đ` / Bán: `1,600 Đ` | Phàm Trần *(Dùng x1/x10/Max)* |
| `pill_tay_tuy_kim` — **Tẩy Tủy Kim Đan** | Tẩy Tủy / Ngũ Phẩm | **`+3.0% statCap`** vĩnh viễn cả 5 chỉ số gốc; `+200 HP` *(hỗ trợ Bổ Nguyên Tái Tạo +30 KH bù)* | Mua: `18,000 Đ` / Bán: `9,000 Đ` | Ám Kình (hộ tâm Ám Kình Thập Tuyệt & Bản Mệnh Bậc 5) |
| `pill_thien_dia_tay_tuy` — **Thiên Địa Tạo Hóa Tẩy Tủy Đan** | Tẩy Tủy / Lục Phẩm | **`+5.0% statCap`** vĩnh viễn cả 5 chỉ số gốc; `+600 HP`, `+250 TL` *(Bổ Nguyên Tái Tạo +60 KH bù)* | Mua: `75,000 Đ` / Bán: `37,500 Đ` | Đại Tông Sư (hộ tâm Đại Tông Sư Thập Tuyệt & Bản Mệnh Bậc 7) |
| `pill_cuu_tieu_can_cot` — **Cửu Tiêu Căn Cốt Thần Đan** | Tẩy Tủy / Cửu Phẩm | **`+8.0% statCap`** vĩnh viễn cả 5 chỉ số gốc; `+1,500 HP`, `+500 TL` *(Bổ Nguyên Tái Tạo +120 KH bù)* | Mua: `240,000 Đ` / Bán: `120,000 Đ` | Hậu Thiên (hộ tâm Hậu Thiên Thập Tuyệt & Bản Mệnh Bậc 8–9) |
| `pill_ngo_dao` — **Thanh Tâm Ngộ Võ Trà** | Ngộ Đạo / Tứ Phẩm | `+1,000 EXP` cho tất cả bí tịch đang treo & Bản Mệnh; `+40 TL` | Mua: `9,000 Đ` / Bán: `4,500 Đ` | Minh Kình (cần có bí tịch treo hoặc Bản Mệnh chưa Viên Mãn) |
| `pill_hon_nguyen_ngo_dao` — **Hỗn Nguyên Ngộ Đạo Đan** | Ngộ Đạo / Bát Phẩm | `+5,000,000 EXP` cho bí tịch đang treo & Bản Mệnh; `+200 TL` | Mua: `85,000 Đ` / Bán: `42,500 Đ` | Tông Sư |
| `meat_ho_cot` — **Thịt Hổ Cốt Quý** | Thịt Thú Quý / Tam Phẩm | `+320 HP`, `+180 TL`, `+45 Độ No`; `+48 KH` (`x0.30 NK`, `x0.25 HK`, `x0.20 CK`) | Mua: `9,500 Đ` / Bán: `4,750 Đ` | Phàm Trần *(cũng làm nguyên liệu Bếp Lửa 5P)* |
| `meat_huyen_giao` — **Thịt Huyền Giao Long** | Thịt Thú Quý / Tứ Phẩm | `+950 HP`, `+380 TL`, `+45 Độ No`; `+145 KH` (`x0.30 NK`, `x0.25 HK`, `x0.20 CK`) | Mua: `38,000 Đ` / Bán: `19,000 Đ` | Minh Kình *(cũng làm nguyên liệu Bếp Lửa 6–8P)* |
| `meat_ky_lan` — **Thịt Kỳ Lân Thượng Cổ** | Thịt Thú Quý / Lục Phẩm | `+2,600 HP`, `+820 TL`, `+45 Độ No`; `+420 KH` (`x0.30 NK`, `x0.25 HK`, `x0.20 CK`) | Mua: `140,000 Đ` / Bán: `70,000 Đ` | Tông Sư *(cũng làm nguyên liệu Bếp Lửa 9P)* |

---

### 3.7. Món Ăn & Mỹ Tửu Tửu Quán (`foods`)

> *Công thức hồi Độ No khi chưa khai báo riêng:* `clamp(staminaRestore * 0.55, 15.0, 100.0)`.  
> *Quy đổi `qiBloodGain` khi dùng ở tầng cao:* Khí Huyết `x1.0` | Nội Kình `x0.10` | Hóa Kình `x0.06` | Chân Khí `x0.04`.  
> *Tiện ích QoL (`Use x10 / Use Max`):* Hỗ trợ ăn nhanh `x1 / x10 / Tối Đa` trong túi đồ và tự ưu tiên món rẻ nhất trong `Auto-Sustain`.

| ID / Tên | Phân loại | Hồi HP / TL / Độ No | Cộng Tu Vi (`qiBloodGain`) | Giá mua / Giá bán | Cảnh giới tối thiểu |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `food_tea` — **Thanh Khê Lục Trà** | Tửu Quán | `+8 HP`, `+22 TL`, `+15 Độ No` | `0` | Mua: `40 Đ` / Bán: `20 Đ` | Phàm Trần |
| `food_mantou` — **Bạch Ngọc Màn Thầu** | Tửu Quán | `+18 HP`, `+42 TL`, `+23.1 Độ No` | `0` | Mua: `95 Đ` / Bán: `47 Đ` | Phàm Trần |
| `food_noodle` — **Dương Xuân Miến Phủ Thành** | Tửu Quán | `+45 HP`, `+75 TL`, `+41.25 Độ No` | `+2.0` | Mua: `220 Đ` / Bán: `110 Đ` | Phàm Trần |
| `food_rice_wine` — **Thanh Khê Mễ Tửu** | Tửu Quán | `+60 HP`, `+95 TL`, `+52.25 Độ No` | `+5.0` | Mua: `420 Đ` / Bán: `210 Đ` | Phàm Trần |
| `food_chicken` — **Kỷ Tử Tần Kê Thang** | Tửu Quán | `+120 HP`, `+140 TL`, `+77 Độ No` | `+10.0` | Mua: `640 Đ` / Bán: `320 Đ` | Minh Kình |
| `food_boar_stew` — **Sơn Trư Khương Chưng Nhục** | Tửu Quán | `+175 HP`, `+170 TL`, `+93.5 Độ No` | `+14.0` | Mua: `980 Đ` / Bán: `490 Đ` | Minh Kình |
| `food_tiger_wine` — **Hổ Cốt Tráng Kình Tửu** | Tửu Quán | `+210 HP`, `+200 TL`, `+100 Độ No` | `+18.0` | Mua: `1,450 Đ` / Bán: `725 Đ` | Minh Kình |
| `food_deer` — **Lộc Nhung Dược Thiện Đỉnh** | Tửu Quán | `+450 HP`, `+320 TL`, `+100 Độ No` | `+28.0` | Mua: `2,250 Đ` / Bán: `1,125 Đ` | Ám Kình |
| `food_snake_soup` — **Bạch Xà Linh Chi Thang** | Tửu Quán | `+540 HP`, `+360 TL`, `+100 Độ No` | `+34.0` | Mua: `3,150 Đ` / Bán: `1,575 Đ` | Ám Kình |
| `food_orchid_wine` — **Túy Nguyệt Ngọc Lộ Tửu** | Tửu Quán | `+620 HP`, `+420 TL`, `+100 Độ No` | `+42.0` | Mua: `4,200 Đ` / Bán: `2,100 Đ` | Ám Kình |
| `food_feast` — **Ngọc Lộ Tiên Yến** | Tửu Quán | `+1,100 HP`, `+560 TL`, `+100 Độ No` | `+70.0` | Mua: `8,200 Đ` / Bán: `4,100 Đ` | Tông Sư |
| `food_sturgeon` — **Nhân Sâm Chưng Ngư Yến** | Tửu Quán | `+1,280 HP`, `+640 TL`, `+100 Độ No` | `+88.0` | Mua: `10,800 Đ` / Bán: `5,400 Đ` | Tông Sư |
| `food_bamboo_wine` — **Trúc Diệp Thanh Bách Niên** | Tửu Quán | `+1,450 HP`, `+720 TL`, `+100 Độ No` | `+105.0` | Mua: `13,500 Đ` / Bán: `6,750 Đ` | Tông Sư |
| `food_bear_paw` — **Bát Trân Linh Thảo Yến** | Tửu Quán | `+2,200 HP`, `+880 TL`, `+100 Độ No` | `+160.0` | Mua: `26,000 Đ` / Bán: `13,000 Đ` | Đại Tông Sư |
| `food_phoenix_soup` — **Thượng Cổ Dược Thiện Thang** | Tửu Quán | `+2,650 HP`, `+960 TL`, `+100 Độ No` | `+195.0` | Mua: `35,000 Đ` / Bán: `17,500 Đ` | Đại Tông Sư |
| `food_snow_wine` — **Thiên Sơn Băng Liên Tửu** | Tửu Quán | `+3,000 HP`, `+1,050 TL`, `+100 Độ No` | `+220.0` | Mua: `44,000 Đ` / Bán: `22,000 Đ` | Đại Tông Sư |
| `food_dragon_broth` — **Long Tủy Ngọc Dịch Thang** | Tửu Quán | `+3,600 HP`, `+1,150 TL`, `+100 Độ No` | `+250.0` | Mua: `62,000 Đ` / Bán: `31,000 Đ` | Hậu Thiên |
| `food_spirit_banquet` — **Hậu Thiên Linh Quả Yến** | Tửu Quán | `+4,200 HP`, `+1,280 TL`, `+100 Độ No` | `+310.0` | Mua: `82,000 Đ` / Bán: `41,000 Đ` | Hậu Thiên |
| `food_amber_wine` — **Hổ Phách Chân Khí Tửu** | Tửu Quán | `+4,700 HP`, `+1,360 TL`, `+100 Độ No` | `+360.0` | Mua: `98,000 Đ` / Bán: `49,000 Đ` | Hậu Thiên |
| `food_immortal_feast` — **Tiên Thiên Tạo Hóa Ngự Thiện** | Tửu Quán | `+5,400 HP`, `+1,440 TL`, `+100 Độ No` | `+390.0` | Mua: `120,000 Đ` / Bán: `60,000 Đ` | Tiên Thiên |
| `food_immortal_wine` — **Cửu Tiêu Quỳnh Tương Tửu** | Tửu Quán | `+6,000 HP`, `+1,500 TL`, `+100 Độ No` | `+420.0` | Mua: `145,000 Đ` / Bán: `72,500 Đ` | Tiên Thiên |

---

### 3.8. Nguyên Liệu & Công Thức Bếp Lửa (`cookingIngredients` & `cookingRecipes`)

> *Nâng cấp Bếp Lửa & Linh Điền:* Bổ sung **4 công thức cao cấp (Ngũ Phẩm -> Cửu Phẩm)** sử dụng trực tiếp nông sản thu hoạch từ Linh Điền (`Nhân Sâm`, `Linh Chi`, `Chu Quả`, `Tuyết Liên`, `Cửu Tiêu Linh Quả`) và Thịt Thú Quý, cho **Tu Vi trực tiếp** cùng **Buff `+15%..+50%` tốc độ tu luyện trong `300s`**. Nguyên liệu bếp bán lại `50%` giá gốc (`floor(priceCopper * 0.5)`).

| ID / Tên | Phân loại / Phẩm chất | Chỉ số cộng thêm / Tác dụng | Giá mua / Giá bán / Nguyên liệu nấu | Điều kiện sở hữu / Nâng cấp |
| :--- | :--- | :--- | :--- | :--- |
| `ing_lua_gao` — **Lúa Gạo Thơm** | Nguyên liệu / Nhất Phẩm | Nguyên liệu nấu bếp *(liên kết `crop_barley`)* | Mua: `25 Đ` / Bán: `12 Đ` | Khởi đầu `4` cái • Mua tại Thương Thị |
| `ing_rau_cu` — **Rau Củ Xanh** | Nguyên liệu / Nhất Phẩm | Nguyên liệu nấu bếp *(liên kết `crop_barley`)* | Mua: `20 Đ` / Bán: `10 Đ` | Khởi đầu `3` cái • Mua tại Thương Thị |
| `ing_thit_thu` — **Thịt Thú Rừng** | Nguyên liệu / Nhị Phẩm | Nguyên liệu nấu bếp | Mua: `85 Đ` / Bán: `42 Đ` | Khởi đầu `1` cái • Mua tại Thương Thị |
| `ing_linh_moc_nhi` — **Linh Mộc Nhĩ** | Nguyên liệu / Tam Phẩm | Nguyên liệu nấu bếp *(liên kết `crop_thanh_tam`)* | Mua: `240 Đ` / Bán: `120 Đ` | Mua tại Thương Thị |
| `ing_thit_linh_thu` — **Thịt Linh Thú** | Nguyên liệu / Tứ Phẩm | Nguyên liệu nấu bếp | Mua: `650 Đ` / Bán: `325 Đ` | Mua tại Thương Thị |
| `recipe_com_thao_moc` — **Cơm Nắm Thảo Mộc** | Công thức / Nhất Phẩm | `+32 Độ No`, `+18 HP`, `+24 TL`, `+45 Tinh Chất` | `2x Gạo` + `1x Rau Củ` | Tiểu Viện Cấp `1` |
| `recipe_chao_duong_huyet` — **Cháo Gạo Thịt Bồi Bổ** | Công thức / Nhị Phẩm | `+48 Độ No`, `+42 HP`, `+38 TL`, `+99 Tinh Chất` (`1 KH`) | `2x Gạo` + `1x Thịt Thú` | Tiểu Viện Cấp `1` |
| `recipe_canh_rau_thit_linh` — **Canh Thảo Dược Hầm Thú** | Công thức / Tam Phẩm | `+65 Độ No`, `+95 HP`, `+60 TL`, `+198 Tinh Chất` (`2 KH`) | `2x Rau` + `1x Thịt` + `1x Mộc Nhĩ` | Tiểu Viện Cấp `2` |
| `recipe_linh_thu_ham_sam` — **Thịt Linh Thú Hầm Bổ** | Công thức / Tứ Phẩm | `+95 Độ No`, `+220 HP`, `+100 TL`, `+495 Tinh Chất` (`5 KH`) | `2x Gạo` + `2x Mộc Nhĩ` + `1x Thịt Linh Thú` | Tiểu Viện Cấp `3` |
| `recipe_sam_ho_canh` — **Nhân Sâm Hổ Cốt Canh** | Công thức / **Ngũ Phẩm** | `+100 Độ No`, `+450 HP`, `+250 TL`; **`+35 Nội Kình`** (`+150 KH` / `+12 HK` / `+6 CK`); **`+15%` tốc độ tu luyện (`300s`)** | `2x Nhân Sâm Mười Năm` (`crop_ginseng`) + `1x Thịt Hổ Cốt Quý` (`meat_ho_cot`) | Tiểu Viện Cấp `5` • Ám Kình+ |
| `recipe_linh_chi_giao_thang` — **Linh Chi Giao Long Thang** | Công thức / **Lục Phẩm** | `+100 Độ No`, `+1,200 HP`, `+500 TL`; **`+90 Nội Kình` / `+45 Hóa Kình`** (`+18 CK`); **`+25%` tốc độ tu luyện (`300s`)** | `2x Linh Chi Lam Ngọc` (`crop_lingzhi`) + `1x Thịt Huyền Giao Long` (`meat_huyen_giao`) | Tiểu Viện Cấp `6` • Tông Sư+ |
| `recipe_chu_qua_tuyet_lien` — **Chu Quả Tuyết Liên Đan Thiện** | Công thức / **Bát Phẩm** | `+100 Độ No`, `+3,000 HP`, `+900 TL`; **`+160 Hóa Kình` / `+90 Chân Khí`**; **`+35%` tốc độ tu luyện (`300s`)** | `2x Xích Diễm Chu Quả` (`crop_chu_qua`) + `1x Thiên Sơn Tuyết Liên` (`crop_snow_lotus`) + `1x Thịt Huyền Giao Long` | Tiểu Viện Cấp `8` • Hậu Thiên+ |
| `recipe_cuu_tieu_ky_lan_yen` — **Cửu Tiêu Kỳ Lân Tiên Yến** | Công thức / **Cửu Phẩm** | `+100 Độ No`, `+6,000 HP`, `+1,500 TL`; **`+380 Chân Khí`**; **`+50%` tốc độ tu luyện (`300s`)** | `2x Cửu Tiêu Linh Quả` (`crop_sky_fruit`) + `1x Thiên Sơn Tuyết Liên` (`crop_snow_lotus`) + `1x Thịt Kỳ Lân Thượng Cổ` (`meat_ky_lan`) | Tiểu Viện Cấp `9` • Tiên Thiên |

---

### 3.9. Hạt Giống, Linh Dược & Phân Bón Linh Điền (`seeds` & `fertilizers`)

> *Quy đổi ăn trực tiếp nông sản ở tầng cao (`qiBloodEatGain`):* Khí Huyết `x1.0` | Nội Kình `x0.12` | Hóa Kình `x0.06` | Chân Khí `x0.04`.  
> *Giá bán lại hạt giống:* `max(1, seedPriceCopper / 2)`.  
> *Tiện ích QoL:* Nông sản ăn được hỗ trợ **`Dùng x1 / x10 / Max`**; `Tử Kim Đạo Liên` và `Tiên Thảo Tu Tiên` cũng dùng được cho nghi thức **Bổ Nguyên Tái Tạo** (Mục 2.2.6).

| ID / Tên | Phân loại / Phẩm chất | Thời gian / Sản lượng / Tác dụng khi ăn | Giá mua Hạt / Giá bán Nông Sản | Điều kiện sở hữu / Trồng |
| :--- | :--- | :--- | :--- | :--- |
| `seed_barley` — **Hạt Lúa Mạch Linh** -> `Lúa Mạch Vàng` | Hạt & Thảo dược / Nhất Phẩm | `12s` • Thu `2–3` • Ăn: `+12 HP, +18 TL, +35 Độ No, +3 KH` | Mua: `30 Đ` / Bán hạt `15 Đ`, Nông sản `95 Đ` | Đất Cấp `1+` |
| `seed_blood_grass` — **Hạt Cỏ Huyết Nhung** -> `Cỏ Huyết Nhung` | Hạt & Thảo dược / Nhị Phẩm | `20s` • Thu `2–3` • Ăn: `+20 HP, +8 TL, +14 Độ No, +8 KH` | Mua: `75 Đ` / Bán hạt `37 Đ`, Nông sản `190 Đ` | Đất Cấp `2+` |
| `seed_thanh_tam` — **Hạt Thanh Tâm Thảo** -> `Thanh Tâm Thảo` | Hạt & Thảo dược / Tam Phẩm | `28s` • Thu `2–4` • Ăn: `+24 HP, +28 TL, +18 Độ No, +14 KH` | Mua: `180 Đ` / Bán hạt `90 Đ`, Nông sản `460 Đ` | Đất Cấp `3+` |
| `seed_jade_tea` — **Hạt Trà Bích Ngọc** -> `Lá Trà Bích Ngọc` | Hạt & Thảo dược / Tứ Phẩm | `36s` • Thu `2–4` • Ăn: `+32 HP, +40 TL, +32 Độ No, +24 KH` | Mua: `420 Đ` / Bán hạt `210 Đ`, Nông sản `1,100 Đ` | Đất Cấp `4+` |
| `seed_ginseng` — **Hạt Nhân Sâm Núi** -> `Nhân Sâm Mười Năm` | Hạt & Thảo dược / Ngũ Phẩm | `48s` • Thu `2–3` • Ăn: `+65 HP, +25 TL, +20 Độ No, +40 KH` *(nguyên liệu nấu 5P)* | Mua: `950 Đ` / Bán hạt `475 Đ`, Nông sản `2,500 Đ` | Đất Cấp `5+` |
| `seed_lingzhi` — **Bào Tử Linh Chi Lam** -> `Linh Chi Lam Ngọc` | Hạt & Thảo dược / Lục Phẩm | `62s` • Thu `2–4` • Ăn: `+95 HP, +45 TL, +24 Độ No, +68 KH, +1 Căn Cơ` *(nấu 6P)* | Mua: `2,400 Đ` / Bán hạt `1,200 Đ`, Nông sản `6,400 Đ` | Đất Cấp `6+` |
| `seed_chu_qua` — **Hạt Xích Diễm Chu Quả** -> `Xích Diễm Chu Quả` | Hạt & Thảo dược / Thất Phẩm | `80s` • Thu `2–3` • Ăn: `+140 HP, +60 TL, +35 Độ No, +115 KH, +1 Lực Đạo` *(nấu 8P)* | Mua: `6,500 Đ` / Bán hạt `3,250 Đ`, Nông sản `17,500 Đ` | Đất Cấp `7+` |
| `seed_snow_lotus` — **Hạt Tuyết Liên Cổ** -> `Thiên Sơn Tuyết Liên` | Hạt & Thảo dược / Bát Phẩm | `100s` • Thu `2–3` • Ăn: `+220 HP, +90 TL, +30 Độ No, +185 KH, +1 TPh & CC` *(nấu 8–9P)* | Mua: `18,000 Đ` / Bán hạt `9,000 Đ`, Nông sản `48,000 Đ` | Đất Cấp `8+` |
| `seed_sky_fruit` — **Hạt Cửu Tiêu Linh Quả** -> `Cửu Tiêu Linh Quả` | Hạt & Thảo dược / Cửu Phẩm | `130s` • Thu `2–4` • Ăn: `+340 HP, +140 TL, +45 Độ No, +300 KH, +1 TP & NT` *(nấu 9P)* | Mua: `52,000 Đ` / Bán hạt `26,000 Đ`, Nông sản `140,000 Đ` | Đất Cấp `9+` |
| `seed_tu_kim_lien` — **Hạt Tử Kim Đạo Liên** -> `Tử Kim Đạo Liên` | Hạt & Thảo dược / Thập Tuyệt | `170s` • Thu `2–4` • Ăn: Hồi đầy HP/TL/Độ No, `+520 KH, +2 cả 5 chỉ số` *(Bổ Nguyên +150 KH)* | Mua: `150,000 Đ` / Bán hạt `75,000 Đ`, Nông sản `420,000 Đ` | Đất Cấp `10` |
| `seed_tien_thao_tu_tien` — **Hạt Tiên Thảo Tu Tiên** -> `Tiên Thảo Tu Tiên` | Tiên Thảo / Thập Tuyệt | `180s` • Thu `2–4` • Ăn: Hồi đầy HP/TL/Độ No, `+1,500 KH, +5 cả 5 chỉ số` *(Bổ Nguyên +300 KH)* | Mua: `850,000 Đ` / Bán hạt `425,000 Đ`, Nông sản `2,400,000 Đ` | **Chỉ trồng trên Đại Linh Nhãn** (sau Cửu Điền Quy Nhất) |
| `fert_tro_thao_moc` — **Phân Tro Thảo Mộc** | Phân Bón / Nhất Phẩm | `+30%` tốc độ, `+1` sản lượng trong `120s` | Mua: `90 Đ` / Bán: `45 Đ` | Phàm Trần |
| `fert_linh_dam_tu_nhien` — **Phân Linh Đạm Tự Nhiên** | Phân Bón / Tam Phẩm | `+55%` tốc độ, `+2` sản lượng trong `240s` | Mua: `450 Đ` / Bán: `225 Đ` | Minh Kình |
| `fert_linh_nhuong_cao_cap` — **Linh Nhưỡng Tinh Hoa** | Phân Bón / Ngũ Phẩm | `+85%` tốc độ, `+3` sản lượng trong `360s` | Mua: `2,400 Đ` / Bán: `1,200 Đ` | Tông Sư |
| `fert_tien_thien_linh_dich` — **Tiên Thiên Linh Tuyền Dịch** | Phân Bón / Bát Phẩm | `+130%` tốc độ, `+5` sản lượng trong `600s` | Mua: `15,000 Đ` / Bán: `7,500 Đ` | Hậu Thiên |

---

### 3.10. Hệ Thống 5 Nghề Thôn (`villageJobs`) & 11 Khu Sản Nghiệp (`businesses`)

| ID / Tên | Phân loại | Thông số Thời gian / Tiêu hao / Thu nhập nền | Giá mua / Lương nền | Điều kiện sở hữu / Nâng cấp |
| :--- | :--- | :--- | :--- | :--- |
| `job_luc_dao` — **Đốn Củi Rèn Cánh Tay** | Nghề Thôn (`Lực Đạo`) | `5.0s` • Tốn `8.0 TL`, `1.5 Độ No` | Thưởng nền `1 Đ` *(scale theo Bậc/Cấp mới — xem Mục 2.8)* | Sẵn có • Tiến hóa 7 Bậc x 10 Cấp • Hỗ trợ Auto-Loop |
| `job_than_phap` — **Truyền Tin & Tuần Đêm** | Nghề Thôn (`Thân Pháp`) | `5.0s` • Tốn `8.0 TL`, `1.5 Độ No` | Thưởng nền `1 Đ` | Sẵn có • Tiến hóa 7 Bậc x 10 Cấp • Hỗ trợ Auto-Loop |
| `job_the_phach` — **Gánh Nước & Đắp Đê** | Nghề Thôn (`Thể Phách`) | `6.0s` • Tốn `9.0 TL`, `1.8 Độ No` | Thưởng nền `1 Đ` | Sẵn có • Tiến hóa 7 Bậc x 10 Cấp • Hỗ trợ Auto-Loop |
| `job_ngo_tinh` — **Chép Kinh & Biện Dược** | Nghề Thôn (`Ngộ Tính`) | `6.0s` • Tốn `8.0 TL`, `1.5 Độ No` | Thưởng nền `1 Đ` | Sẵn có • Tiến hóa 7 Bậc x 10 Cấp • Hỗ trợ Auto-Loop |
| `job_can_co` — **Thủ Lò & Điều Tức** | Nghề Thôn (`Căn Cơ`) | `7.0s` • Tốn `10.0 TL`, `1.8 Độ No` | Thưởng nền `1 Đ` | Sẵn có • Tiến hóa 7 Bậc x 10 Cấp • Hỗ trợ Auto-Loop |
| `biz_vo_quan` — **Thanh Vân Võ Quán** | Sản Nghiệp Tông Môn | `+1,200,000 Đ/phút` (`20 Bạc/s`) mỗi cấp | Tự sáp nhập Cấp 1 / Nâng: `12 Vàng * 1.56^Lv` | Đạt **Quán Chủ** (Cấp 10 Võ Quán) • Tối đa Cấp 10 |
| `biz_tea_stall` — **Thanh Khê Trà Quán** | Sản Nghiệp Bậc 1 | `+900 Đ/phút` (`15 Đ/s`) mỗi cấp | Mua: `5,000 Đ` / Nâng `x1.56^Lv` | Phàm Trần • Tối đa Cấp 10 |
| `biz_rice_mill` — **Thủy Xa Thung Mễ Phường** | Sản Nghiệp Bậc 2 | `+4,200 Đ/phút` (`70 Đ/s`) mỗi cấp | Mua: `24,000 Đ` / Nâng `x1.56^Lv` | Phàm Trần • Tối đa Cấp 10 |
| `biz_herb_shop` — **Thanh Tâm Dược Đường** | Sản Nghiệp Bậc 3 | `+18,000 Đ/phút` (`300 Đ/s`) mỗi cấp | Mua: `95,000 Đ` / Nâng `x1.56^Lv` | Minh Kình • Tối đa Cấp 10 |
| `biz_forge` — **Hàn Thiết Chú Kiếm Lò** | Sản Nghiệp Bậc 4 | `+75,000 Đ/phút` (`1.25 Bạc/s`) mỗi cấp | Mua: `360,000 Đ` / Nâng `x1.56^Lv` | Minh Kình • Tối đa Cấp 10 |
| `biz_guild` — **Cửu Tiêu Long Môn Tiêu Cục** | Sản Nghiệp Bậc 5 | **`+4,800,000 Đ/phút`** (`80 Bạc/s` — **8x**) mỗi cấp | Mua: `2,800,000 Đ` / Nâng `x1.56^Lv` | Ám Kình • Tối đa Cấp 10 |
| `biz_jade_mine` — **Bích Ngọc Khoáng Mạch** | Sản Nghiệp Bậc 6 | **`+48,000,000 Đ/phút`** (`800 Bạc/s` — **10x**) mỗi cấp | Mua: `20,000,000 Đ` / Nâng `x1.56^Lv` | Tông Sư • Tối đa Cấp 10 |
| `biz_treasure_pavilion` — **Tụ Bảo Hoàng Các** | Sản Nghiệp Bậc 7 | **`+360,000,000 Đ/phút`** (`6 Vàng/s` — **12x**) mỗi cấp | Mua: `110,000,000 Đ` / Nâng `x1.56^Lv` | Đại Tông Sư • Tối đa Cấp 10 |
| `biz_sky_bank` — **Cửu Tiêu Thông Bảo Tiền Trang** | Sản Nghiệp Bậc 8 | **`+2,160,000,000 Đ/phút`** (`36 Vàng/s` — **12x**) mỗi cấp | Mua: `550,000,000 Đ` / Nâng `x1.56^Lv` | Hậu Thiên • Tối đa Cấp 10 |
| `biz_immortal_auction` — **Tiên Thiên Đấu Giá Hội** | Sản Nghiệp Bậc 9 | **`+18,000,000,000 Đ/phút`** (`300 Vàng/s` — **15x**) mỗi cấp | Mua: `2,400,000,000 Đ` / Nâng `x1.56^Lv` | Tiên Thiên • Tối đa Cấp 10 |
| `biz_cuu_tieu_thuong_minh` — **Cửu Tiêu Thương Minh Tổng Bộ** | Sản Nghiệp Bậc 10 | **`+180,000,000,000 Đ/phút`** (`3,000 Vàng/s` — **15x**) mỗi cấp | Mua: `12,000,000,000 Đ` / Nâng `x1.56^Lv` | Tiên Thiên • Tối đa Cấp 10 |

---

## 4. Cơ Chế Vòng Lặp Tự Động (Idle / Offline / Timer Loop)

### 4.1. Vòng Lặp Thời Gian Thực (`GameViewModel.startGameLoop`)
- **Tick Rate:** `delay(100L)` — cập nhật **10 lần mỗi giây (`0.1s/tick`)**.
- **Delta Time (`dt`):** `((SystemClock.elapsedRealtime() - lastRealtime) / 1000.0).coerceIn(0.0, 1.0)` (tối đa `1.0s` mỗi bước nhảy khi bị lag nhẹ).
- **Thứ tự xử lý trong `advanceTick(dt)`:**
  1. **Kiểm tra Tọa Hóa:** Nếu `isDeceased` hoặc `inGameElapsedDays >= maxLifespanElapsedDays` -> dừng mọi hoạt động và đóng băng vòng lặp.
  2. **Cập nhật Lịch, Buff & Sinh Tồn (`Auto-Sustain`):**
     - Cộng `dt / 24.0` vào `inGameElapsedDays`; giảm `cookingSpeedBuffRemainingSec` theo `dt` (đặt `cookingSpeedBuffPct = 0.0` khi hết giờ).
     - Tính `advanceSatietyAndStarvation` (tụt Độ No theo mức mới, trừ HP nếu `satiety == 0`).
     - Nếu `autoSustainEnabled == true` và `satiety < 30.0`: tự động gọi `GameFormulas.tryAutoEatCheapestFood(...)` dùng vật phẩm hồi Độ No rẻ nhất hiện có trong túi (`foods` / `crops` non-immortal / `consumables` không phải đan tẩy tủy).
     - Cộng `effHpRegen * dt` và `effStamRegen * dt`. Nếu đang `RESTING_ON_BED` vì `suspendedActivityForRest != null` và `stamina >= 90.0` (và `hp >= maxHp * 0.8` nếu là Lịch Luyện): tự động quay lại tác vụ trước đó.
  3. **Kỳ Võ Quán (`90s/lần`):**
     - Nếu `majorRealm >= HAU_THIEN`: phát bổng lộc `Giáo Đầu` / `Khách Khanh` mỗi `90s` và đại lễ năm mỗi `360 ngày game`.
     - Nếu `sectRank in 7..9`: phát bổng lộc & đan dược mỗi `90s`.
     - Nếu `sectRank in 1..6`: khấu trừ học phí; nếu thiếu tiền sẽ tăng `tuitionDebtMonths` (quá `3` tháng khi Online bị trục xuất về Chưa Nhập Môn).
  4. **Hành Công Bồ Đoàn (`chuThienDurationSec = 9.0s -> 4.5s/Chu Thiên`):** Cộng `dt * effectiveCultivationSpeedMultiplier`. Đủ `chuThienDurationSec` kiểm tra đủ `cycleStaminaCost`: nếu đủ thì trừ Thể Lực, cộng Tinh Chất/Tu Vi và phát `FloatingGain`; nếu không đủ Thể Lực và bật `Auto-Sustain`, tự chuyển sang `RESTING_ON_BED` và đặt `suspendedActivityForRest = "MAT"`.
  5. **Linh Điền:** Giảm `waterRemainingSec` & `fertilizerRemainingSec` theo `dt`; tăng `elapsedSeconds` của ô đang trồng theo `dt * effectivePlotSpeedMultiplier`.
  6. **Nghề Làm Thuê (`isAutoRepeatJob`) & Khảo Hạch Võ Quán (`isAutoRepeatExam`):**
     - Tiến triển theo `dt * effectiveRecoveryMultiplier`. Đủ thời lượng thì trả thưởng, tăng chỉ số, kiểm tra thăng cấp / tiến hóa bậc nghề hoặc tăng Cống Hiến & thăng bậc Võ Quán.
     - Nếu bật `isAutoRepeatJob = true`: tự nhận lại lượt kế tiếp khi chưa kẹt Cấp 10 chưa đủ cảnh giới tiến hóa; nếu thiếu Thể Lực & bật `Auto-Sustain`, tự chuyển sang Giường Nghỉ.
     - Nếu bật `isAutoRepeatExam = true`: tự nhận lại Khảo Hạch `10s` nếu đủ `9 Bạc` và chưa đạt Cấp 10 `Quán Chủ`; nếu thiếu Thể Lực & bật `Auto-Sustain`, tự chuyển sang Giường Nghỉ.
  7. **Lịch Luyện & Thí Luyện (`isAutoExpedition`, `15.0s/trận`):**
     - Tiến triển theo `dt * effectiveRecoveryMultiplier`. Hoàn tất trận tính kết quả chiến đấu (Mục 2.10), cộng vật phẩm rơi & Danh Vọng. Nếu HP `< 35%` tự dùng thuốc trị thương; nếu thiếu TL hoặc HP quá thấp mà hết thuốc -> chuyển về Giường Nghỉ (tự quay lại khi TL `>= 90%` & HP `>= 80%`).
  8. **Đài Tự Động Treo:** Tính `effectivePedestalSec` (chịu ảnh hưởng Độ No), trừ `pedestalFundCopper` tương ứng số ô đang treo, cộng EXP thuần thục. Tự động tháo từng bí tịch khi chạm `40,000,000 EXP` (Viên Mãn) và hoàn `50%` quỹ dư nếu dừng hết quỹ.
  9. **Sản Nghiệp:** Cộng `passiveIncomePerSecCopper * dt` vào `pendingBusinessCopper`.
- **Đồng bộ Nền -> Nổi (`MainActivity.onStart()` -> `catchUpOnResume()`):**
  - Khi đưa app xuống nền (`onStop()`), lưu thời điểm `lastForegroundActiveEpochMs` và `triggerAutoSave()`.
  - Khi người chơi quay lại app (`onStart()`), `GameViewModel.catchUpOnResume()` đo thời gian trôi qua giữa `lastForegroundActiveEpochMs` và hiện tại (`>= 2.0s`), áp dụng `applyOfflineCatchupWithReport` và hiển thị Toast tổng hợp nếu `>= 15.0s` (tránh tình trạng vòng lặp `dt` kẹp trần `1.0s` làm mất tiến độ chạy nền).

---

### 4.2. Cơ Chế Tính Thưởng Treo Máy / Ngoại Tuyến (`GameRepository.applyOfflineCatchupWithReport`)
Kích hoạt tự động cả khi **mở app (Cold Boot)** và **quay lại từ nền (`MainActivity.onStart() -> catchUpOnResume()`)** nếu `rawElapsedSec >= 2.0s`, đồng thời trả về `OfflineCatchupReport` để hiện Toast tổng hợp chi tiết nếu `>= 15.0s`:
- **Trần thời gian treo máy & An toàn Thọ Nguyên:**
  - `effectiveSec = rawElapsedSec.coerceIn(0.0, MAX_OFFLINE_CATCHUP_SEC)` (`MAX_OFFLINE_CATCHUP_SEC = 604,800.0 giây` = **7 ngày thực tế**).
  - **Không Tọa Hóa khi Offline:** Tuổi thọ trôi với tốc độ **`15%`**: `offlineAgeDays = (effectiveSec / 24.0) * 0.15`, và **khóa tối đa tại `max(parsed.inGameElapsedDays, maxLifespanElapsedDays - 360.0)`** (giữ lại ít nhất **`1.0 năm`** trước ngưỡng Tọa Hóa; không đặt `isDeceased = true` trong offline catchup).
- **Offline Auto-Eat (`Auto-Sustain`), Tích Phân Độ No 5 Mốc & Khóa Sàn `>= 1.0`:**
  - Nếu `autoSustainEnabled == true`: mô phỏng từng bước giảm Độ No tới ngưỡng `< 30.0`, tự động gọi `tryAutoEatCheapestFood` tiêu thụ vật phẩm hồi Độ No rẻ nhất trong túi (đếm vào `autoAteCount`), sau đó dùng `effectiveActivitySecondsForInterval` tích phân chính xác thời gian hoạt động hiệu dụng qua 4 dải ngưỡng (`>= 30%: 1.0x`, `20–30%: 0.30x`, `10–20%: 0.15x`, `5–10%: 0.10x`, `< 5%: 0.01x`).
  - Nếu trước đó `parsed.satiety > 0.0`, khóa `newSatiety = max(1.0, newSatiety)` (không để tụt về `0.0`, không trừ HP đói, không tăng `starvingDays` khi đang đóng app).
- **Quy trình bù tiến độ khi ngoại tuyến:**
  1. **Hồi HP & Thể Lực (không cộng trùng):** Chỉ cộng hồi phục nhàn rỗi cho HP khi **không** chạy Lịch Luyện Offline, và chỉ cộng hồi phục Thể Lực nhàn rỗi khi **không** tự quản Thể Lực bởi Bồ Đoàn / Làm Thuê / Khảo Hạch / Lịch Luyện (`managesOwnStamina`).
  2. **Đài Tự Động Treo Multi-Slot (`advancePedestal` theo từng mốc sự kiện):**
     - Khi treo `2–3` bí tịch cùng lúc, thuật toán chia bước tới thời điểm bí tịch gần `40,000,000 EXP` nhất (`earliestCompletionSec`), tự động tháo môn đã Viên Mãn ngay giữa chừng và tính tiếp phần thời gian + quỹ còn lại cho các môn chưa Viên Mãn (tiết kiệm chi phí Đồng/s cho các ô đã tháo). Khi hết quỹ giữa chừng (`< 1s`), hoàn **`50%`** phần quỹ dư vào `totalCopper`.
  3. **Bồ Đoàn Hành Công — Toán Học `O(1)` Không Giới Hạn 200 Vòng:**
     - Tính chính xác cả khi **tắt** lẫn **bật Auto-Sustain**, hoàn thành chu kỳ đang dở `cycleElapsed`, rồi tính số Chu Thiên theo công thức toán học `O(1)`:
       - Nếu hồi Thể Lực đủ bù chi phí (`netCycleCost <= 0.0`): chạy liên tục vô hạn không cần nghỉ theo `floor(remTime / matCycleSec)`.
       - Nếu hao hụt ròng (`netCycleCost > 0.0`): tính số vòng liên hoàn từ Thể Lực hiện có, rồi nếu bật `Auto-Sustain` tiếp tục chạy theo chu kỳ luân phiên kín `closedPeriod = matCycleSec + (netCycleCost / bedStamPerSec)` (tới trọn 7 ngày).
  4. **Linh Điền (Tích phân giao nhau):** Với từng ô đang trồng, tách `effectiveSec` thành 3 khoảng thời gian: *(có cả Nước & Phân)* -> *(chỉ còn Nước hoặc chỉ còn Phân)* -> *(hết cả hai)* để cộng chính xác `elapsedSeconds`.
  5. **Sản Nghiệp:** Cộng `(passiveIncomePerMinCopper / 60.0) * effectiveSec` vào `pendingBusinessCopper`.
  6. **Đồng bộ Thu Học Phí & Phát Bổng Lộc Võ Quán (`90s/kỳ`):**
     - **Giáo Đầu / Khách Khanh (Hậu Thiên+) & Đệ tử Bậc `7..9`:** Tính đủ số chu kỳ `90s` (và số năm `360 ngày game` cho Hậu Thiên+) đã trôi qua để cộng thẳng tiền và đan dược/thịt quý vào túi.
     - **Đệ tử Bậc `1..6`:** Tính đủ số chu kỳ `90s` đã qua; mỗi kỳ nếu đủ tiền sẽ trừ học phí và phát phúc lợi đan dược; **nếu hết tiền sẽ tự động dừng thu phí, ghi nhận nợ tối đa `2 kỳ` (`tuitionDebtMonths <= 2`) và tuyệt đối không tự động trục xuất khi đang offline**.
  7. **Nghề Làm Thuê Tự Động Lặp (`isAutoRepeatJob`) & Tự Động Ăn Giữa Giờ:**
     - Chạy vòng lặp kín `(Làm Thuê <-> Giường Nghỉ)` theo số lượng lớn (`guard = 150,000`), tự kích hoạt `tryAutoEatCheapestFood` nếu Độ No `< 30.0` khi bật Auto-Sustain; **tự động dừng ngay khi đạt Cấp 10 của Bậc hiện tại mà chưa đủ Cảnh giới để tiến hóa Bậc tiếp theo**.
  8. **Khảo Hạch Võ Quán Tự Động Lặp (`isAutoRepeatExam`):**
     - Mô phỏng hoàn chỉnh vòng lặp Khảo Hạch (`10s`, tốn `9 Bạc` + `30 TL`, `+10 Cống Hiến`) kết hợp Giường Nghỉ khi bật Auto-Sustain, tự động thăng bậc `1..10`, sáp nhập `Thanh Vân Võ Quán` (`biz_vo_quan`) khi đạt **Quán Chủ**, và dừng sạch khi hết Bạc hoặc đạt Cấp 10.
  9. **Lịch Luyện & Thí Luyện Offline (`applyOfflineExpedition`, trần `100,000` trận):**
     - Chạy vòng lặp chiến đấu `15s/trận` + tự uống thuốc trị thương (`HP < 35%`) + tự lui về Giường Nghỉ (`HP <= 15%` hoặc thiếu Thể Lực -> hồi đủ `80% HP & 90% TL` rồi quay lại), sử dụng `hpBeforeRegen` & `stamBeforeRegen` và giới hạn `100,000` bước (đủ bao phủ trọn **7 ngày** treo máy ở `15s/trận` = `40,320` trận).
  10. **Buff Bếp Lửa (`cookingSpeedBuffRemainingSec`):** Tính bình quân gia quyền hiệu suất buff trong khoảng `effectiveSec` và giảm dần về tối thiểu `0.0`.

---

### 4.3. Cơ Chế Lưu Trữ Dữ Liệu Cục Bộ (`Room Database` + `JSON Serializer`)
- **Công nghệ lưu trữ:** **Android Room (`SQLite`)** kết hợp chuỗi JSON chuẩn hóa (`GameStateSerializer`, nâng cấp lên schema `"version": 10`, giữ tương thích ngược với save v2–v9).
- **Cấu trúc DB (`AppDatabase`):**
  - File DB: `"cuu_tieu_thap_tuyet.db"`, Bảng: `game_saves` (`GameSaveEntity` gồm `slotKey` PrimaryKey, `characterName`, `realmLabel`, `totalCopper`, `payloadJson`, `savedAtMillis`).
  - 2 Slot chính: `"autosave"` (tự động) và `"manual_1"` (lưu thủ công), kèm tính năng Xuất / Nhập trực tiếp chuỗi JSON (`exportSaveJson` / `importSaveJson`).
- **Tần suất tự động lưu (`autosave`):**
  - Mỗi **`15.0 giây`** tích lũy trong `startGameLoop()`.
  - Ngay lập tức sau các sự kiện quan trọng (đột phá, nâng cấp, đổi giao diện, mua/bán, phân giải, dùng vật phẩm hàng loạt, thao tác debug...).
  - Khi ứng dụng đi vào nền hoặc đóng (`MainActivity.onStop()` -> `gameViewModel.onAppBackgrounded()`), và tự động bù tiến độ ngay khi quay lại (`MainActivity.onStart()` -> `gameViewModel.catchUpOnResume()`).
