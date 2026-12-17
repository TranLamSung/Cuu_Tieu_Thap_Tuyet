# Kiến trúc File & Chức năng — Cửu Tiêu Thập Tuyệt

Tài liệu tra cứu cấu trúc mã nguồn phục vụ quản lý, tìm kiếm nhanh (`Ctrl + F`) và mở rộng dự án trên **VS Code**.

> **Nền tảng công nghệ:** Android Native — **Kotlin + Jetpack Compose + Material 3 + Room + Coroutines / StateFlow** (toàn bộ mã nguồn ứng dụng nằm trong `app/src/main/java/com/example/`).

---

## 1. Cây thư mục (Directory Tree)

```text
Cuu_Tieu_Thap_Tuyet/
├── .clinerules                                # Quy ước ngữ cảnh workspace
├── .env.example                               # Khai báo biến môi trường mẫu cho Secrets Gradle Plugin
├── .github/workflows/
│   └── build-apk.yml                          # CI/CD tự động build Debug APK & phát hành release "latest"
├── ARCHITECTURE.md                            # Tài liệu kiến trúc & bản đồ file dự án (file này)
├── CUU_TIEU_THAP_TUYET_GDD.md                 # Tài liệu thiết kế gốc (Game Design Document)
├── Cuu_Tieu_Thap_Tuyet_Actual_Spec.xlsx       # Bảng thông số cân bằng & đặc tả thực tế (11 sheet)
├── GAME_LOGIC_SPEC.md                         # Đặc tả công thức, logic game, vòng lặp & catalog vật phẩm
├── GEMINI.md                                  # Quy tắc phát triển & chuẩn UI/UX nội bộ
├── UI_DESIGN_SPEC.md                          # Đặc tả giao diện, hệ màu, typography & modal/luồng UI
├── build.gradle.kts                           # Gradle cấp root (cấu hình plugins toàn dự án)
├── settings.gradle.kts                        # Khai báo tên project ("CuuTieuThapTuyet") & repositories
├── gradle.properties                          # Cấu hình JVM/Gradle/AndroidX
├── metadata.json                              # Định danh dự án trên AI Studio
├── public/assets/aistudio/                    # Tài nguyên ảnh tĩnh tham khảo AI Studio
├── gradle/
│   ├── libs.versions.toml                     # Version Catalog quản lý toàn bộ phiên bản thư viện & plugin
│   └── wrapper/                               # Gradle Wrapper (gradlew, gradle-wrapper.properties/jar)
└── app/
    ├── build.gradle.kts                       # Cấu hình build module app, dependencies, signing, BUILD_TIME_MILLIS
    ├── proguard-rules.pro                     # Quy tắc ProGuard/R8 cho bản release
    └── src/
        ├── androidTest/java/com/example/
        │   └── ExampleInstrumentedTest.kt     # Instrumented test mẫu
        ├── main/
        │   ├── AndroidManifest.xml            # Quyền (INTERNET, REQUEST_INSTALL_PACKAGES), MainActivity, FileProvider
        │   ├── java/com/example/
        │   │   ├── MainActivity.kt            # Điểm vào ứng dụng, Root Scaffold, 5 tab, onStart/onStop & dialog toàn cục
        │   │   ├── data/                      # Tầng lưu trữ Room + JSON Serializer v10 + Offline Catch-up
        │   │   │   ├── AppDatabase.kt
        │   │   │   ├── GameSaveEntity.kt
        │   │   │   ├── GameSaveDao.kt
        │   │   │   ├── GameStateSerializer.kt
        │   │   │   └── GameRepository.kt
        │   │   ├── model/                     # Tầng Domain: Data models, Catalog dữ liệu tĩnh & Công thức game
        │   │   │   ├── GameModels.kt
        │   │   │   ├── GameCatalog.kt
        │   │   │   └── GameFormulas.kt
        │   │   ├── update/                    # Dịch vụ kiểm tra, tải và cài đặt bản cập nhật từ GitHub Release
        │   │   │   └── AppUpdateManager.kt
        │   │   ├── viewmodel/                 # Trung tâm quản lý StateFlow, Game Loop 100ms & toàn bộ hành động
        │   │   │   └── GameViewModel.kt
        │   │   └── ui/
        │   │       ├── theme/                 # Hệ màu Thủy Mặc / Dạ Ngọc, Shape & Typography
        │   │       │   ├── Color.kt
        │   │       │   ├── Theme.kt
        │   │       │   └── Type.kt
        │   │       ├── components/            # Header, BottomNav, Card/Button/Dialog dùng chung & đồ họa Canvas
        │   │       │   ├── AncientWuxiaArt.kt
        │   │       │   ├── JadeComponents.kt
        │   │       │   ├── JadeHeaderAndNav.kt
        │   │       │   ├── SettingsAndGuideDialogs.kt
        │   │       │   ├── AppUpdateDialog.kt
        │   │       │   └── DebugTestDialog.kt
        │   │       └── screens/               # 5 Tab màn hình chính, Popup chuyên sâu, Lịch Luyện & Bản đồ
        │   │           ├── HomeScreen.kt
        │   │           ├── HomeDialogs.kt
        │   │           ├── MartialArtsScreen.kt
        │   │           ├── MartialArtsDialogs.kt
        │   │           ├── StatsScreen.kt
        │   │           ├── StatsDialogs.kt
        │   │           ├── FarmScreen.kt
        │   │           ├── FarmDialogs.kt
        │   │           ├── AncientMapView.kt
        │   │           ├── ExpeditionDialog.kt
        │   │           ├── TownScreen.kt
        │   │           └── TownShopsContent.kt
        │   └── res/
        │       ├── drawable/                  # Banner cổ phong, tranh nhân vật tĩnh tọa & icon drawable
        │       ├── font/                      # Font local (.ttf): noto_serif, cormorant_garamond, be_vietnam_pro...
        │       ├── mipmap-*/                  # Adaptive launcher icon các mật độ
        │       ├── values/                    # strings.xml, colors.xml, themes.xml
        │       └── xml/                       # file_paths.xml (FileProvider), backup_rules.xml, data_extraction_rules.xml
        └── test/java/com/example/             # Unit test & Robolectric test cho logic, UI, Lịch Luyện, serializer & updater
            ├── GameFormulasTest.kt
            ├── GameStateSerializerTest.kt
            ├── AppUpdateManagerTest.kt
            ├── ExpeditionFlowRobolectricTest.kt
            ├── UiUpgradeRobolectricTest.kt
            ├── ExampleRobolectricTest.kt
            └── ExampleUnitTest.kt
```

---

## 2. Bảng phân rã chức năng từng file

### Nhóm A: UI / Screens (Màn hình chính & Dialog theo tab)

#### 1. Root & Điều hướng ứng dụng
- **Đường dẫn file:** `app/src/main/java/com/example/MainActivity.kt`
- **Vai trò chính:** Điểm khởi chạy Android (`MainActivity`), áp dụng `enableEdgeToEdge()`, đồng bộ màu Status/Navigation Bar theo Light/Dark theme (`applySystemBarStyle`), dựng `CuuTieuAppRoot` gồm `FixedGameHeader`, vùng nội dung `AnimatedContent` chuyển đổi 5 tab (`BottomTab`), `JadeBottomNavBar`, banner Toast nổi duy nhất ở mép trên (`zIndex = 20f`), lớp phủ `MilestoneSealOverlay` (`zIndex = 30f`) và 8 Dialog toàn cục (`ExpeditionDialog`, `AppUpdateDialog`, `DebugTestDialog`, `SettingsDialog`, `MartialChronicleDialog`, `BreakthroughDialog`, `RenameCharacterDialog`). Kết nối vòng đời `onStart()` -> `gameViewModel.catchUpOnResume()` (tính bù chạy nền) và `onStop()` -> `gameViewModel.onAppBackgrounded()` (lưu thời điểm & autosave), cùng `BackHandler` quay về tab `HOME`.
- **State & Dữ liệu sử dụng:** Đọc `viewModel.state`, `computedStats`, `selectedTab`, `activeTownBuilding`, `showBreakthroughDialog`, `showRenameDialog`, `showSettingsDialog`, `showChronicleDialog`, `showDebugDialog`, `showExpeditionDialog`, `lastExpeditionReport`, `updateUiState`, `toast`, `floatingGains`, `milestoneCelebration`. Kết nối trực tiếp tới `GameViewModel` và tất cả các screen/dialog toàn cục.
- **Từ khóa tìm kiếm nhanh:** `MainActivity`, `CuuTieuAppRoot`, `applySystemBarStyle`, `CuuTieuTheme`, `BackHandler`, `catchUpOnResume`, `onAppBackgrounded`, `MilestoneSealOverlay`

#### 2. Tab Tiểu Viện (Màn hình chính giữa)
- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/HomeScreen.kt`
- **Vai trò chính:** Giao diện Tab 3 (`Tiểu Viện`) co giãn vừa khít 1 màn hình với `BoxWithConstraints`: khu vực Vòng Chu Thiên & tranh thủy mặc nhân vật (`CultivatorRingStage` + `ChuThienCircularProgressRing`), nút `Hành Trang` (`consumables_bag_button`), badge nâng cấp `Tiểu Viện C[X]` (`estate_level_badge`), nút bật/tắt nhanh `Tự Ăn/Nghỉ` (`toggle_auto_sustain`), badge đếm ngược `cooking_buff_badge` (+% tốc độ tu luyện từ Bếp Lửa), nhãn cảnh giới & công pháp đang luyện (`home_realm_title`, `home_technique_info`), banner Đột Phá (`BreakthroughScrollBanner`), 3 nút trạm dưới sân (`CourtyardStationCardButton`: Bếp Lửa, Giường Nghỉ, Hành Công / Luyện Thể / Ngồi Thiền) và hiệu ứng số tu vi bay lên (`RisingFloatingGainBadge`).
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`courtyardActivity`, `estateLevel`, `autoSustainEnabled`, `cookingSpeedBuffPct`, `cookingSpeedBuffRemainingSec`, `majorRealm`, `subRealm`, `cultivationProgress`, `cycleElapsedSec`, `hasCompletedKhaiMach`, `isCultivating`), `ComputedStats` (`maxHp`, `maxStamina`, `cycleYield`, `effectiveCultivationCycleSeconds`), `List<FloatingGain>`. Gọi callbacks tới `GameViewModel` (`toggleBedRest`, `toggleMeditationMat`, `cookRecipe`, `upgradeEstate`, `setAutoSustainEnabled`, `useConsumable`, `useFood`, `openBreakthroughDialog`).
- **Từ khóa tìm kiếm nhanh:** `HomeScreen`, `CourtyardStationCardButton`, `BreakthroughScrollBanner`, `CultivatorRingStage`, `ChuThienCircularProgressRing`, `RisingFloatingGainBadge`, `cultivate_button`, `bed_rest_button`, `kitchen_fire_button`, `toggle_auto_sustain`, `cooking_buff_badge`, `consumables_bag_button`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/HomeDialogs.kt`
- **Vai trò chính:** Chứa 2 popup của Tiểu Viện: `KitchenCookingDialog` (chọn trong **8 công thức** — 4 món Phàm Trần dùng `rawIngredients` hồi Độ No/HP/TL/Tinh Chất & 4 món cao cấp Ngũ–Cửu Phẩm dùng Linh Thảo + Thịt Thú Quý cho Tu Vi trực tiếp và `+15%..+50%` tốc độ tu luyện trong `300s`, kèm nút sang `Thương Thị`) và `EstateUpgradeDialog` (xem thông số cấp Tiểu Viện 1–10 hiện tại/tiếp theo, điều kiện cảnh giới + Danh Vọng + ngân lượng và nâng cấp).
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`rawIngredients`, `crops`, `consumables`, `estateLevel`, `totalCopper`, `majorRealm`, `reputation`), dữ liệu từ `GameCatalog.cookingRecipes`, `GameCatalog.estateLevels`, kiểm tra điều kiện qua `GameFormulas.estateUpgradeCheck`.
- **Từ khóa tìm kiếm nhanh:** `KitchenCookingDialog`, `EstateUpgradeDialog`, `recipe_card_`, `cook_`, `kitchen_go_market_button`, `upgrade_estate_button`, `DialogCloseXButton`

#### 3. Tab Tàng Kinh (Công pháp Bản Mệnh & Đài Treo)
- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/MartialArtsScreen.kt`
- **Vai trò chính:** Giao diện Tab 1 (`Tàng Kinh`) vừa khít 1 màn hình: Thẻ Công Pháp Bản Mệnh (`CoreBanMenhScrollCard` — Cửu Tiêu Thập Tuyệt Quyết), Thẻ Đài Tự Động Treo Võ Công (`AutoPedestalCard` + tối đa 3 ô `PedestalHangingSlotCard` hiển thị tốc độ EXP/s, quỹ ngân lượng nạp `+1 Bạc` / `+10 Bạc` / `+1 Vàng` xác nhận 2 chạm & `Rút Quỹ` hoàn 100%, nút `Tháo` từng ô hoàn 50% phần quỹ dư của ô đó, nút nâng cấp Đài), thanh tổng hợp thuộc tính vĩnh viễn (`PermanentAttributesSummaryBar`) và 2 thẻ dưới đáy mở `Bộ Võ Học / Khắc Cốt` và `Kho Bí Tịch` (`OwnedLibraryActionCard`).
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`coreMartialTier`, `coreMartialMasteryXp`, `pedestalLevel`, `pedestalFundCopper`, `pedestalHungManualIds`, `ownedMartialArts`), `ComputedStats` (`permanentMastery`, `total`). Gọi các hàm `GameViewModel` về Đài treo & Bản Mệnh, mở popup trong `MartialArtsDialogs.kt`.
- **Từ khóa tìm kiếm nhanh:** `MartialArtsScreen`, `CoreBanMenhScrollCard`, `AutoPedestalCard`, `PedestalHangingSlotCard`, `PermanentAttributesSummaryBar`, `OwnedLibraryActionCard`, `WuxiaBeveledButton`, `CinnabarSealStamp`, `awaken_core_martial_button`, `upgrade_core_martial_button`, `pedestal_slot_`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/MartialArtsDialogs.kt`
- **Vai trò chính:** Chứa 5 popup của Tab Tàng Kinh + thanh tiến trình dùng chung: `CoreBanMenhEvolutionDialog` (4 điều kiện tiến hóa Bậc 1–10), `PedestalUpgradeDialog` (nâng cấp Đài 1–10 để mở 1→3 ô & tăng tốc EXP), `PedestalManualPickerPopup` (chọn bí tịch treo lên ô Đài), `OwnedManualsLibraryPopup` (lọc & quản lý toàn bộ bí tịch đã sở hữu) và `MartialHeritageSetsDialog` (xem 10 Bộ Võ Học truyền thừa Viên Mãn). Tất cả 5 popup đều có `DialogCloseXButton` và đóng khi chạm vùng tối.
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `ComputedStats`, `PermanentMasterySummary`, `GameCatalog.martialArts`, `GameCatalog.martialSets`, `GameCatalog.pedestalLevels`, `GameCatalog.coreMartialEvolutionReqs`, `GameFormulas.coreMartialUpgradePreview`, `GameFormulas.pedestalUpgradeCheck`.
- **Từ khóa tìm kiếm nhanh:** `MasteryStageProgressBar`, `sharpVerticalScrollbar`, `CoreBanMenhEvolutionDialog`, `PedestalUpgradeDialog`, `PedestalManualPickerPopup`, `OwnedManualsLibraryPopup`, `MartialHeritageSetsDialog`, `DialogCloseXButton`

#### 4. Tab Căn Cốt (Thuộc tính, Chiến Lực, Nhân vật & 7 Ô Trang Bị)
- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/StatsScreen.kt`
- **Vai trò chính:** Giao diện Tab 2 (`Căn Cốt`) vừa khít 1 màn hình: 5 thanh Ngũ Đại Căn Cốt (`Lực Đạo`, `Thể Phách`, `Thân Pháp`, `Căn Cơ`, `Ngộ Tính` — chạm mở nguồn cộng), khối **`Thí Luyện & Chiến Lực`** (`open_expedition_button` + tóm tắt ATK/DEF/SPD/Né/Bạo Kích), thẻ hồi phục Sinh Lực / Thể Lực + nút **`Bổ Nguyên Tái Tạo`** (`bo_nguyen_button` hiện từ Minh Kình trở lên khi `compressedQiBloodPeak < 999`), sơ đồ nhân vật 7 ô trang bị (`CultivatorPaperDollCard` + `EquipmentSlotCard`: Mũ, Áo, Quần, Phụ Kiện, Vũ Khí, Găng Tay, Giày), và thanh tổng hợp `Kích Hoạt Bộ Trang Bị` (`EquipmentSetSummaryBar`).
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`equippedBySlot`, `ownedEquipmentIds`, `equipmentTiers`, `equipmentEnhanceLevels`, `consumables`, `foods`, `crops`, `compressedQiBloodPeak`, `majorRealm`), `ComputedStats` (`total`, `statCap`, `baseStats`, `regenBreakdown`, `activeEquipmentSets`, `maxHp`, `maxStamina`), `GameFormulas.computeCombatStats`.
- **Từ khóa tìm kiếm nhanh:** `StatsScreen`, `StatPillBar`, `ParchmentRegenCard`, `CultivatorPaperDollCard`, `EquipmentSlotCard`, `EquipmentSetSummaryBar`, `open_expedition_button`, `bo_nguyen_button`, `equip_slot_`, `equipment_set_panel`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/StatsDialogs.kt`
- **Vai trò chính:** Chứa 6 popup của Tab Căn Cốt: `StatSourceDialog`, `RegenSourceDialog`, `EquipmentSetsCatalogDialog`, `EquipmentPickerDialog` (mặc/tháo, Cường Hóa `+1..+10`, Dung Hợp `1P..10P`, **Phân Giải hoàn 60% Phôi/Khoáng** `dismantle_eq_`, **Bán 50% + 60% nguyên liệu** `sell_eq_`), `ConsumablesBagDialog` (dùng đan dược/thức ăn từ túi với `x1 / x10 / Max`) và **`BoNguyenTaiTaoDialog`** (dùng 5 loại Đan Tẩy Tủy/Linh Thảo Thập Tuyệt để bù mốc `compressedQiBloodPeak` tới `999` cho điều kiện Thập Tuyệt).
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `ComputedStats`, `GameCatalog.equipments`, `GameCatalog.equipmentSets`, `GameCatalog.consumables`, `GameCatalog.foods`, gọi `GameFormulas.enhanceEquipmentPreview`, `GameFormulas.fuseEquipmentPreview`, `GameFormulas.dismantleEquipmentPreview`, `GameFormulas.equipmentSellValueCopper`, `GameFormulas.boNguyenTaiTaoGainPoints`, `computeStatSourceBreakdown`.
- **Từ khóa tìm kiếm nhanh:** `StatSourceDialog`, `RegenSourceDialog`, `EquipmentSetsCatalogDialog`, `EquipmentPickerDialog`, `ConsumablesBagDialog`, `BoNguyenTaiTaoDialog`, `enhance_eq_`, `fuse_eq_`, `dismantle_eq_`, `sell_eq_`, `bo_nguyen_dialog`

#### 5. Tab Linh Điền (Nông trại 9 ô & Cửu Điền Quy Nhất)
- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/FarmScreen.kt`
- **Vai trò chính:** Giao diện Tab 4 (`Linh Điền`) vừa khít 1 màn hình: Lưới `3×3` 9 ô đất (`FarmGridCell` — chỉ Ô 1 mở sẵn, Ô 2..9 khóa ban đầu) với viền phân bậc theo cấp đất (1–10) hoặc thẻ đơn `UnifiedSpiritEyePlotCard` (Đại Linh Nhãn Duy Nhất khi đã hợp nhất), thanh `UnifyNinePlotsBar` (Cửu Điền Quy Nhất), 3 nút thao tác nhanh (`Tưới`, `Gieo Nhanh`, `Thu Hoạch`) và thanh mở Kho Linh Dược (`FarmWarehouseSummaryCard`).
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`plots`, `isFarmUnifiedSpiritEye`, `seeds`, `crops`, `consumables`, `foods`, `rawIngredients`, `stamina`, `majorRealm`, `subRealm`). Gọi `GameViewModel` (`unlockPlot`, `upgradeSoil`, `plantSeed`, `quickPlantAll`, `harvestPlot`, `harvestAllReady`, `waterPlot`, `waterAllPlots`, `fertilizePlot`, `unifyNinePlots`).
- **Từ khóa tìm kiếm nhanh:** `FarmScreen`, `FarmGridCell`, `UnifiedSpiritEyePlotCard`, `UnifyNinePlotsBar`, `FarmQuickActionButton`, `FarmWarehouseSummaryCard`, `farm_grid_3x3`, `unify_nine_plots_button`, `water_all_plots_button`, `quick_plant_all_button`, `harvest_all_button`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/FarmDialogs.kt`
- **Vai trò chính:** Chứa 2 popup của Tab Linh Điền: `PlotDetailDialog` (khai hoang ô đất, nâng cấp đất 1–10 kèm nút `!` xem trước quyền lợi, tưới nước, bón phân, chọn hạt giống để gieo/thu hoạch) và `FarmWarehouseDialog` (kho đa tab: Tất cả / Linh Thảo / Hạt Giống / Đan Dược / Thực Phẩm / Bí Tịch cho phép ăn thảo dược, dùng vật phẩm `x1/x10/Max` hoặc sang Thương Thị).
- **State & Dữ liệu sử dụng:** Đọc `FarmPlot`, `GameState`, `GameCatalog.seeds`, `GameCatalog.fertilizers`, `GameCatalog.soilUpgradeCost`, `GameFormulas.effectivePlotSpeedMultiplier`, `GameFormulas.effectivePlotHarvestYieldBonus`.
- **Từ khóa tìm kiếm nhanh:** `PlotDetailDialog`, `FarmWarehouseDialog`, `soilTierVisual`, `CompactCurrencyCostRow`, `buildSeedEffectSummary`, `plot_detail_dialog`, `upgrade_soil_`, `water_plot_`

#### 6. Tab Địa Đồ (Bản đồ cổ phong, Lịch Luyện & Công trình Thành Trấn)
- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/AncientMapView.kt`
- **Vai trò chính:** Giao diện Bản đồ Thủy Mặc (`AncientWorldMapView`) trên giấy tuyên chỉ: vẽ nền núi non, sông uốn lượn, tường thành `THANH KHÊ MÔN`, la bàn Bát Quái, ấn triện đỏ `ĐỊA ĐỒ` và **10 điểm đánh dấu tương tác** chia 2 vùng:
  - *Thanh Khê Thành (7 điểm):* `Võ Quán`, `Tàng Thư Các`, `Đan Dược Đường`, `Thần Binh Phố`, `Sản Nghiệp`, `Tửu Quán`, `Thương Thị`.
  - *Thôn Thanh Khê (3 điểm):* `Tiểu Viện` (`map_marker_home`), `Làm Thuê Thôn`, và **`Lịch Luyện`** (`map_marker_expedition`).
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`hasJoinedSect`, `tuitionDebtMonths`, `pendingBusinessCopper`, `crops`, `activeJob`, `activeExpedition`, `courtyardActivity`, `suspendedActivityForRest`), `ComputedStats` (`passiveIncomePerSecCopper`). Kích hoạt `onOpenBuilding(TownBuilding)`, `onGoToHome()`, hoặc `onOpenExpedition()`.
- **Từ khóa tìm kiếm nhanh:** `AncientWorldMapView`, `AncientMapLocationMarker`, `MiniatureBuildingArt`, `FractionalMapOverlay`, `RegionNamePlaque`, `ancient_world_map`, `map_marker_home`, `map_marker_expedition`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/ExpeditionDialog.kt`
- **Vai trò chính:** Popup **`Lịch Luyện & Thí Luyện`** (`ExpeditionDialog`) mở được từ cả Bản đồ (`map_marker_expedition`) lẫn Tab Căn Cốt (`open_expedition_button`). Hiển thị Danh Vọng hiện có, tóm tắt 5 Chỉ số Chiến đấu (`CombatStats`: ATK, DEF, HP, SPD, Né Tránh, Bạo Kích), thẻ trận đang diễn ra + nút gạt `Tự Động Lặp` (`expedition_auto_toggle`) / `Dừng Lịch Luyện` (`expedition_stop_button`), báo cáo kết quả trận gần nhất (`expedition_last_report_card`), và danh sách **7 khu vực Lịch Luyện** với 2 nút `Đánh 1 Trận` (`expedition_btn_once_*`) & `Treo Tự Động` (`expedition_btn_auto_*`).
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `ComputedStats`, `ExpeditionReport`, `GameCatalog.expeditionAreas`, `GameFormulas.computeCombatStats`, `GameFormulas.effectiveRecoveryMultiplier`. Gọi `startExpedition`, `stopExpedition`, `toggleAutoExpedition` trên `GameViewModel`.
- **Từ khóa tìm kiếm nhanh:** `ExpeditionDialog`, `expedition_dialog_card`, `expedition_combat_stats_card`, `expedition_active_card`, `expedition_last_report_card`, `expedition_area_`, `expedition_btn_once_`, `expedition_btn_auto_`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/TownScreen.kt`
- **Vai trò chính:** Bộ điều phối Tab 5 (`Địa Đồ`): khi `activeBuilding == null` hiển thị `AncientWorldMapView`; khi chọn công trình hiển thị `TownBuildingDetailScreen` với nút Back, `StickyBuildingControlsBar` và nội dung `LazyColumn` cho 8 công trình (`MARTIAL_HALL` gồm nhập môn, khảo hạch & lặp tự động `toggle_auto_exam`, 3 bảo vật Khai Mạch + dialog chi tiết, học phí/bổng lộc/Giáo Đầu/Khách Khanh, 10 cấp bậc; `INN` Tửu Quán; `ESTATE` Sản Nghiệp; `MARKET` Thương Thị gồm 4 tab mua Hạt Giống / Bếp Lửa / Phân Bón & tab **`Bán`** hỗ trợ bán tất cả 8 nhóm vật phẩm: Nông Sản, Hạt Giống, Trang Bị, Phôi/Khoáng, Đan Dược, Thức Ăn, Nguyên Liệu, Phân Bón).
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `ComputedStats`, `activeBuilding: TownBuilding?`, state bộ lọc cục bộ từng shop. Gọi các hàm mua/bán/làm thuê/tông môn của `GameViewModel`.
- **Từ khóa tìm kiếm nhanh:** `TownScreen`, `TownBuildingDetailScreen`, `StickyBuildingControlsBar`, `JobWorkingAnimation`, `martialHallItems`, `town_detail_back`, `join_martial_hall_button`, `toggle_auto_exam`, `complete_khai_mach_button`, `collect_estate_income`, `market_sell_eq_`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/TownShopsContent.kt`
- **Vai trò chính:** Chứa phần hiển thị item, filter & popup chi tiết cho các cửa hàng trong Thành Trấn: `manualShopItems`, `alchemyShopItems`, `equipmentShopItems` & `equipmentMaterialShopItems` (hỗ trợ mua `x1`/`x10`), `villageJobItems` + `JobDetailDialog` (5 nghề làm thuê + tiến hóa 7 bậc + `toggle_auto_repeat_job`), `BusinessDetailDialog` (chi tiết Sản Nghiệp), `KhaiMachItemDetailDialog` (chi tiết 3 bảo vật Khai Mạch), `marketIngredientsItems` & `marketFertilizersItems`.
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `GameCatalog` (`martialArts`, `consumables`, `shopEquipments`, `equipmentMaterials`, `villageJobs`, `businesses`, `khaiMachItems`, `cookingIngredients`, `fertilizers`), `GameFormulas.canUnlockLibraryFloor`, `GameFormulas.professionRewardCopper`.
- **Từ khóa tìm kiếm nhanh:** `TownBeveledActionButton`, `AncientDropdownSelector`, `manualShopItems`, `alchemyShopItems`, `equipmentShopItems`, `equipmentMaterialShopItems`, `villageJobItems`, `JobDetailDialog`, `BusinessDetailDialog`, `KhaiMachItemDetailDialog`

---

### Nhóm B: UI / Components & Theme (Thành phần dùng chung & Giao diện)

#### 1. Hệ thống Theme
- **Đường dẫn file:** `app/src/main/java/com/example/ui/theme/Color.kt`
- **Vai trò chính:** Định nghĩa toàn bộ bảng màu cho 2 giao diện: Sáng (**Thủy Mặc / Giấy Tuyên Chỉ** `#F5F1E6`, xanh tùng `#1E4D45`, vàng đồng `#C5A059`, chu sa `#B83B2A`) và Tối (**Dạ Ngọc** `#0D1B22`), màu thanh Sinh Lực/Thể Lực/Khí Huyết/Nội Kình/Hóa Kình/Chân Khí, màu Tiền Tệ (`CoinGold`, `CoinSilver`, `CoinCopper`) và màu 10 bậc Phẩm Chất (`RarityNhatPham`..`RarityThapTuyet`, `RarityThapTuyetGold`).
- **State & Dữ liệu sử dụng:** Tĩnh (`val`), được `Theme.kt` và `GameModels.kt` (`ItemRarity`, `RealmResourceType`) tham chiếu.
- **Từ khóa tìm kiếm nhanh:** `InkPaperBackground`, `InkCerulean`, `SkyJadeBackground`, `SkyJadeGlowStart`, `RarityNhatPham`, `RarityThapTuyet`, `GoldLightAccent`, `CinnabarDeep`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/theme/Theme.kt`
- **Vai trò chính:** Định nghĩa `JadeExtendedColors`, `CompositionLocalProvider` (`LocalJadeColors`), `JadeTheme` helper, `JadeCardShape` (`RoundedCornerShape(8.dp)`), `ThuyMacLightExtended` / `DaNgocDarkExtended`, `LightColorScheme` / `DarkColorScheme` của Material 3 và Composable bọc gốc `CuuTieuTheme(darkTheme = ...)`.
- **State & Dữ liệu sử dụng:** Nhận `darkTheme: Boolean` từ `GameState.isDarkMode`, cung cấp `JadeTheme.colors` cho toàn bộ màn hình/component.
- **Từ khóa tìm kiếm nhanh:** `JadeExtendedColors`, `LocalJadeColors`, `JadeTheme`, `CuuTieuTheme`, `JadeCardShape`, `JadeCardCornerRadius`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/theme/Type.kt`
- **Vai trò chính:** Khai báo 4 `FontFamily` từ file `.ttf` local trong `res/font/` (`WuxiaDisplayFamily` = `noto_serif.ttf`, `WuxiaCalligraphyFamily` = `cormorant_garamond.ttf`, `WuxiaBodyFamily` & `WuxiaMonoFamily` = `be_vietnam_pro.ttf` với `tnum` cho số liệu thẳng cột) và bảng `Typography` chuẩn Material 3.
- **State & Dữ liệu sử dụng:** Đọc tài nguyên `R.font.*`, dùng trong `CuuTieuTheme` và các text Composable.
- **Từ khóa tìm kiếm nhanh:** `WuxiaDisplayFamily`, `WuxiaCalligraphyFamily`, `WuxiaBodyFamily`, `WuxiaMonoFamily`, `Typography`

#### 2. Components đồ họa & điều hướng dùng chung
- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/AncientWuxiaArt.kt`
- **Vai trò chính:** Kho vẽ Vector/Canvas cổ phong thuần Jetpack Compose: tạo hạt giấy tuyên chỉ (`Modifier.ricePaperGrain`), khung viền đôi hồi văn (`Modifier.ancientDoubleFrame`), nền thủy mặc (`Modifier.wuxiaInkWashBackdrop`), icon Bát Quái, bút lông, 5 icon tab cổ (`AncientTabIcon`), icon Vận Kình/Bế Quan/Đột Phá, hình bóng tu sĩ (`InkWashCultivatorSilhouette`), icon 7 loại trang bị (`EquipmentSlotSilhouetteIcon`), và helper định dạng danh hiệu cảnh giới (`formatClassicalRealmTitle`, `primaryCultivationActionLabel`).
- **State & Dữ liệu sử dụng:** Nhận `MajorRealm`, `SubRealm`, `BottomTab`, `EquipmentSlot`, màu từ `JadeTheme`.
- **Từ khóa tìm kiếm nhanh:** `ricePaperGrain`, `ancientDoubleFrame`, `AncientTabIcon`, `InkWashCultivatorSilhouette`, `EquipmentSlotSilhouetteIcon`, `formatClassicalRealmTitle`, `primaryCultivationActionLabel`, `MedallionBookAddIcon`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/JadeComponents.kt`
- **Vai trò chính:** Bộ UI Kit dùng chung toàn game: hiệu ứng nhấn (`Modifier.pressScale`), icon Tiền Tệ Vàng/Bạc/Đồng (`GoldIngotIcon`, `SilverIngotIcon`, `CopperCoinIcon`, `InlineCurrencyWithIcons`, `PassiveIncomePerSecRow`), thẻ chuẩn (`JadeCard`), nút phát sáng (`JadeGlowButton`), thanh tiến trình có shimmer (`GlowingProgressBar`), huy hiệu & hộp icon theo phẩm chất (`RarityBadge`, `RarityItemIconBox`, `WuxiaItemCategory`), tiêu đề mục (`SectionHeader`), hào quang tĩnh tọa (`FloatingQiAuraCanvas`), **lớp phủ ăn mừng cột mốc `MilestoneSealOverlay`**, và 2 dialog dùng chung (`BreakthroughDialog` gồm cảnh báo Khí Huyết thấp `low_qi_breakthrough_warning` & 2 tab Thường / Thập Tuyệt, `RenameCharacterDialog`).
- **State & Dữ liệu sử dụng:** Đọc `BreakthroughPreview`, `MilestoneCelebration`, `ItemRarity`, `GameFormulas.splitCurrency`, `JadeTheme.colors`.
- **Từ khóa tìm kiếm nhanh:** `JadeCard`, `JadeGlowButton`, `GlowingProgressBar`, `RarityBadge`, `RarityItemIconBox`, `BreakthroughDialog`, `RenameCharacterDialog`, `MilestoneSealOverlay`, `low_qi_breakthrough_warning`, `confirm_breakthrough_button`, `confirm_thap_tuyet_button`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/JadeHeaderAndNav.kt`
- **Vai trò chính:** Dựng 2 thanh cố định trên & dưới của app: `FixedGameHeader` 2 tầng gọn nhẹ (Tầng 1: Tên nhân vật + bút sửa tên, Badge cảnh giới, Lịch năm/tháng/ngày & Tuổi/Thọ nguyên, nút Cài đặt Bát Quái; Tầng 2: Ngân lượng + thu nhập `/s`, lưới 2×2 hiển thị Sinh Lực, Thể Lực, Độ No và Tài nguyên cảnh giới) và `JadeBottomNavBar` (5 tab dưới cùng kèm badge đếm nông sản chín, chấm đột phá, chấm thu nhập chờ).
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `ComputedStats`, `CalendarInfo` (từ `GameFormulas.calendarInfo`), `selectedTab: BottomTab`, số badge từ `MainActivity`.
- **Từ khóa tìm kiếm nhanh:** `FixedGameHeader`, `HudVitalGridCell`, `JadeBottomNavBar`, `resolveEnergyBarPalette`, `header_settings_button`, `character_name_button`, `tab_martial`, `tab_home`, `tab_town`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/SettingsAndGuideDialogs.kt`
- **Vai trò chính:** Chứa `SettingsDialog` gồm **5 mục gọn** (1. Công tắc `Sắc Thái Giao Diện` Sáng Thủy Mặc / Tối Dạ Ngọc, 2. Công tắc `Tự Động Ăn Uống & Nghỉ Ngơi` `auto_sustain_switch`, 3. Nút mở `Võ Đạo Chí`, 4. Nút `Cập Nhật Phiên Bản`, 5. Nút mở `Bảng Điều Khiển Thử Nghiệm` — đóng bằng chạm vùng tối hoặc Back, không đặt nút Lưu/Tải/Reset thủ công) và `MartialChronicleDialog` (bảng tra cứu "Võ Đạo Chí" hướng dẫn toàn bộ cơ chế 7 cảnh giới, Nén Khí Huyết, Khai Mạch, Thập Tuyệt, Cửu Điền, 5 nghề).
- **State & Dữ liệu sử dụng:** Đọc `isDarkMode`, `autoSustainEnabled`, `AppUpdateUiState`, `MajorRealm`, gọi callbacks tới `GameViewModel`.
- **Từ khóa tìm kiếm nhanh:** `SettingsDialog`, `MartialChronicleDialog`, `settings_dialog`, `theme_mode_switch`, `auto_sustain_switch`, `open_martial_chronicle_button`, `check_update_button`, `open_debug_panel_button`, `chronicle_dialog`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/AppUpdateDialog.kt`
- **Vai trò chính:** Hộp thoại OTA (`AppUpdateDialog`) hiển thị trạng thái kiểm tra/tải APK từ GitHub Release (chờ, có bản mới, đang tải % + MB, sẵn sàng cài đặt, cần cấp quyền cài từ nguồn không xác định, hoặc lỗi), kèm ghi chú phát hành.
- **State & Dữ liệu sử dụng:** Đọc `AppUpdateUiState` (`AppUpdateStatus`, `remoteRelease`, `installedVersionName`, `installedStampDisplay`). Gọi `checkForAppUpdate`, `downloadAndInstallUpdate`, `retryInstallDownloadedApk`, `buildManageUnknownSourcesIntent`.
- **Từ khóa tìm kiếm nhanh:** `AppUpdateDialog`, `UpdateMetaRow`, `app_update_dialog`, `dismiss_update_button`, `download_install_button`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/DebugTestDialog.kt`
- **Vai trò chính:** Bảng công cụ Test / Debug toàn năng cho phép nhảy nhanh thời gian (`+1 ngày`, `+1 tháng`, `+1 năm`, `+1 kỳ 90s`), chỉnh Cảnh giới & Trọng (`MajorRealm`/`SubRealm`), chỉnh Tiền tệ (Vàng/Bạc/Đồng), điền đầy hoặc đặt `%` Căn Cốt / Tu Vi / Khí Huyết / Sinh Lực / Độ No, mở Khai Mạch, max 9 ô Linh Điền cấp 10 hoặc Cửu Điền Quy Nhất, tặng +10 mọi vật phẩm, Viên Mãn bí tịch đang treo và Reset toàn bộ dữ liệu (`debug_reset_all_data_button`).
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `ComputedStats`, gọi toàn bộ nhóm hàm `debug*` trong `GameViewModel`.
- **Từ khóa tìm kiếm nhanh:** `DebugTestDialog`, `DebugNumberField`, `DebugSectionBlock`, `DebugActionButton`, `DebugSelectorChip`, `debug_test_dialog`, `debug_reset_all_data_button`

---

### Nhóm C: Game Logic / State (Mô hình, Công thức, Catalog & ViewModel)

#### 1. StateFlow & Vòng lặp game trung tâm
- **Đường dẫn file:** `app/src/main/java/com/example/viewmodel/GameViewModel.kt`
- **Vai trò chính:** Bộ não điều phối toàn bộ trò chơi (kế thừa `AndroidViewModel`). Vận hành game loop mỗi `100ms` (`startGameLoop` -> `advanceTick`), tự động lưu mỗi `15s` vào Room (`SLOT_AUTOSAVE`), xử lý đồng bộ chạy nền khi chuyển Activity (`catchUpOnResume` / `onAppBackgrounded` + hiện Toast tổng hợp `OfflineCatchupReport`), quản lý toàn bộ tương tác người chơi: vận kình, Auto-Sustain (tự ăn khi đói `< 30%`, tự nghỉ giường & tự quay lại ở `>= 90%` Thể Lực), nấu ăn & buff bếp lửa, đột phá + ăn mừng `MilestoneCelebration`, treo/tháo/nâng cấp Đài, tiến hóa Bản Mệnh, Bổ Nguyên Tái Tạo, rèn/dung hợp/phân giải/bán trang bị, trồng trọt 9 ô & Quy Nhất, làm thuê 5 nghề (auto-repeat), Lịch Luyện tự động 7 khu vực, võ quán/tông môn (auto-exam, Giáo Đầu/Khách Khanh), mua/bán ở 8 công trình, OTA update và debug.
- **State & Dữ liệu sử dụng:** Nắm giữ `_state: MutableStateFlow<GameState>`, tự suy dẫn `computedStats: StateFlow<ComputedStats>` (qua `GameFormulas.computeStats`), `saveSnapshots` từ `GameRepository`, `updateUiState` từ `AppUpdateManager`, và các UI state (`selectedTab`, `activeTownBuilding`, các dialog `StateFlow`, `showExpeditionDialog`, `lastExpeditionReport`, `milestoneCelebration`, `toast`, `floatingGains`).
- **Từ khóa tìm kiếm nhanh:** `GameViewModel`, `FloatingGain`, `MilestoneCelebration`, `startGameLoop`, `advanceTick`, `catchUpOnResume`, `onAppBackgrounded`, `confirmBreakthrough`, `useBoNguyenTaiTao`, `mountManualOnPedestal`, `unmountManualFromPedestal`, `enhanceEquipment`, `fuseEquipment`, `dismantleEquipment`, `sellEquipment`, `unifyNinePlots`, `startExpedition`, `practiceMartialHall`, `buyMartialArt`, `debugAdvanceTime`

#### 2. Cấu trúc dữ liệu cốt lõi
- **Đường dẫn file:** `app/src/main/java/com/example/model/GameModels.kt`
- **Vai trò chính:** Định nghĩa toàn bộ immutable models, enum và hằng cấu trúc của game: `BottomTab`, `MajorRealm` (7 cảnh giới từ Phàm Trần đến Tiên Thiên), `SubRealm` (Trọng 1–10), `RealmRegistry`, `ItemRarity` (1–10 Phẩm), `StatBlock`, `MartialArtDef`, `OwnedMartialArt`, `MartialSetDef`, `EquipmentSlot` (7 vị trí), `EquipmentDef`, `EquipmentSetDef`, `FarmPlot`, `TownBuilding` (8 địa điểm), `VillageJobDef`, `ProfessionProgress`, `BusinessDef`, `ExpeditionAreaDef`, `ActiveExpedition`, `ExpeditionReport`, `CombatStats`, `ComputedStats`, `BreakthroughPreview`, `MilestoneCelebration` và gốc state `GameState` (cùng factory `GameState.newGame()`, `defaultFarmPlots()` — chỉ Ô 1 mở sẵn).
- **State & Dữ liệu sử dụng:** Là file định nghĩa schema dữ liệu trung tâm được toàn bộ `model/`, `data/`, `viewmodel/` và `ui/` import.
- **Từ khóa tìm kiếm nhanh:** `GameState`, `ComputedStats`, `CombatStats`, `ExpeditionAreaDef`, `ActiveExpedition`, `ExpeditionReport`, `MilestoneCelebration`, `MajorRealm`, `SubRealm`, `RealmRegistry`, `ItemRarity`, `StatBlock`, `EquipmentSlot`, `MartialArtDef`, `FarmPlot`, `TownBuilding`, `BreakthroughPreview`, `defaultFarmPlots`

#### 3. Từ điển nội dung tĩnh (Catalog)
- **Đường dẫn file:** `app/src/main/java/com/example/model/GameCatalog.kt`
- **Vai trò chính:** Kho dữ liệu cân bằng và danh mục toàn bộ vật phẩm trong game (`object GameCatalog`): các hằng số tốc độ/chi phí/số ngày/Auto-Sustain/Lịch Luyện/Khí Huyết (`QI_BLOOD_BONUS_PCT_PER_POINT = 0.0`, `SATIETY_DECAY_PER_GAME_DAY = 100.0/7.0`, `OFFLINE_AGE_SPEED_MULTIPLIER = 0.15`), `plotUnlockCosts` (Ô 1 = `0`, Ô 2 = `1,500` .. Ô 9 = `1,400,000`), 10 cấp Võ Quán (`sectRanks`), 3 bảo vật Khai Mạch (`khaiMachItems`), 10 cấp Tiểu Viện (`estateLevels`), 10 cấp Đài Treo (`pedestalLevels`), Công Pháp Bản Mệnh 10 tầng (`coreMartialDefForTier`, `coreMartialEvolutionReqs`), 10 tầng Tàng Thư Các (`libraryFloors`), yêu cầu Thập Tuyệt (`thapTuyetRequirements`), nguyên liệu & **8 công thức nấu ăn** (`cookingIngredients`, `cookingRecipes`), phân bón (`fertilizers`), 45 Bí Tịch (`martialArts`), 10 Bộ Võ Học (`martialSets`), 23 Đan Dược/Thịt Thú Quý (`consumables`), 8 Phôi/Khoáng (`equipmentMaterials`), 9 Bộ & 57 Món Trang Bị (`equipmentSets`, `equipments`, `shopEquipments`), 21 Thực Phẩm (`foods`), 11 Hạt Giống (`seeds`), 5 Nghề Làm Thuê (`villageJobs`), 11 Sản Nghiệp (`businesses`), **7 Khu Vực Lịch Luyện (`expeditionAreas`)**, cùng các hàm tra cứu `*ById`.
- **State & Dữ liệu sử dụng:** Chỉ đọc từ `GameModels.kt` và `Color.kt`; cung cấp dữ liệu gốc cho `GameFormulas`, `GameViewModel`, `GameStateSerializer` và mọi màn hình shop/kho.
- **Từ khóa tìm kiếm nhanh:** `object GameCatalog`, `satietyDecayPerGameDay`, `satietySpeedMultiplier`, `starvationHpDrainPerGameDay`, `expeditionAreas`, `cookingRecipes`, `martialArts`, `martialSets`, `equipments`, `equipmentSets`, `equipmentMaterials`, `consumables`, `foods`, `seeds`, `villageJobs`, `businesses`, `sectRanks`, `thapTuyetRequirements`, `coreMartialEvolutionReqs`

#### 4. Bộ máy tính toán & quy tắc game
- **Đường dẫn file:** `app/src/main/java/com/example/model/GameFormulas.kt`
- **Vai trò chính:** Chứa toàn bộ công thức thuần (pure functions) của `object GameFormulas`: tiền tệ hệ `1.000` (`splitCurrency`, `formatCurrencyCompact`), lịch & Thọ nguyên (`calendarInfo`, `maxLifespanElapsedDays`), Khai Mạch & tinh chất/Khí Huyết (`applyNutritionEssence`, `convertQiBloodToInternalForce`), 10 tầng Thuần Thục (`masteryStage`, `computePermanentMastery`), Đài Treo & tháo từng ô hoàn 50% (`advancePedestal`, `unmountPedestalManual`), Bản Mệnh (`coreMartialUpgradePreview`), Cường Hóa/Dung Hợp/Phân Giải/Bán trang bị (`enhanceEquipmentPreview`, `fuseEquipmentPreview`, `dismantleEquipmentPreview`, `equipmentSellValueCopper`), tổng hợp chỉ số (`computeStats`) & **Chiến Lực / Mô phỏng trận Lịch Luyện (`computeCombatStats`, `simulateExpeditionBattle`, `resolveSingleExpeditionBattle`)**, Độ No 5 ngưỡng/Auto-Eat (`advanceSatietyAndStarvation`, `integrateSatietyRecoveryWeightedTime`, `tryAutoEatCheapestFood`), Bổ Nguyên Tái Tạo (`applyBoNguyenTaiTao`), Linh Điền & Quy Nhất (`effectivePlotSpeedMultiplier`, `calculateFarmHarvestQty`), Chu Thiên (`calculateCycleYield`), Đột Phá thường / Thập Tuyệt (`breakthroughPreview`, `thapTuyetBreakthroughPreview`, `executeBreakthrough`) và tiến hóa nghề (`applyProfessionCompletion`).
- **State & Dữ liệu sử dụng:** Đọc `GameState` + `GameCatalog`, trả về `ComputedStats`, `CombatStats`, `BreakthroughPreview`, `PedestalTickResult`, `PedestalUnmountResult`, `BoNguyenResult` hoặc `GameState` mới.
- **Từ khóa tìm kiếm nhanh:** `object GameFormulas`, `computeStats`, `computeCombatStats`, `simulateExpeditionBattle`, `advancePedestal`, `unmountPedestalManual`, `applyBoNguyenTaiTao`, `tryAutoEatCheapestFood`, `breakthroughPreview`, `thapTuyetBreakthroughPreview`, `executeBreakthrough`, `calculateCycleYield`, `enhanceEquipmentPreview`, `fuseEquipmentPreview`, `dismantleEquipmentPreview`, `applyProfessionCompletion`, `advanceSatietyAndStarvation`

---

### Nhóm D: Data / Config (Lưu trữ Room, Serialization & Cấu hình dự án)

#### 1. Tầng Lưu trữ dữ liệu (Room + JSON)
- **Đường dẫn file:** `app/src/main/java/com/example/data/AppDatabase.kt`
- **Vai trò chính:** Định nghĩa Room Database (`AppDatabase`, version 1) với bảng `GameSaveEntity` và singleton thread-safe `getInstance(context)` tạo file DB `"cuu_tieu_thap_tuyet.db"`.
- **State & Dữ liệu sử dụng:** Cung cấp `gameSaveDao(): GameSaveDao` cho `GameRepository`.
- **Từ khóa tìm kiếm nhanh:** `AppDatabase`, `getInstance`, `cuu_tieu_thap_tuyet.db`

- **Đường dẫn file:** `app/src/main/java/com/example/data/GameSaveEntity.kt`
- **Vai trò chính:** Định nghĩa bảng SQLite `game_saves` lưu từng slot save gồm 6 cột: `slotKey` (`@PrimaryKey`), `characterName`, `realmLabel`, `totalCopper`, `payloadJson`, `savedAtMillis`.
- **State & Dữ liệu sử dụng:** Entity cho `GameSaveDao` và `AppDatabase`.
- **Từ khóa tìm kiếm nhanh:** `GameSaveEntity`, `game_saves`, `slotKey`, `payloadJson`, `savedAtMillis`

- **Đường dẫn file:** `app/src/main/java/com/example/data/GameSaveDao.kt`
- **Vai trò chính:** Giao diện truy vấn Room (`@Dao`): quan sát danh sách save realtime (`Flow<List<GameSaveEntity>>`), đọc theo slot (`getBySlot`), `upsert`, xóa 1 slot (`deleteSlot`) hoặc xóa sạch toàn bộ save (`clearAll`).
- **State & Dữ liệu sử dụng:** Thao tác trên `GameSaveEntity`.
- **Từ khóa tìm kiếm nhanh:** `GameSaveDao`, `observeAll`, `getBySlot`, `upsert`, `clearAll`

- **Đường dẫn file:** `app/src/main/java/com/example/data/GameStateSerializer.kt`
- **Vai trò chính:** Chuyển đổi hai chiều `GameState <-> JSON` bằng `org.json` (**`version = 10`**). Đảm bảo tương thích ngược & tự động migrate dữ liệu cũ (từ v1–v9 lên v10: chuyển `nineSlots` sang `pedestalHungManualIds`, chuẩn hóa `ownedEquipmentIds`, `equipmentMaterials`, `equipmentTiers`, `equipmentEnhanceLevels`, `rawIngredients`, `cookingSpeedBuffPct`/`RemainingSec`, `autoSustainEnabled`, `isAutoRepeatJob`, `isAutoRepeatExam`, `isAutoExpedition`, `activeExpedition`, `compressedQiBloodPeak`, `monthlyStipendCooldownSec`, `yearlyStipendDaysAccumulated`, `plots`, `professions`).
- **State & Dữ liệu sử dụng:** Đọc/ghi toàn bộ trường của `GameState`, tham chiếu `GameCatalog` để lọc/chuẩn hóa ID hợp lệ.
- **Từ khóa tìm kiếm nhanh:** `GameStateSerializer`, `version`, `toJson`, `fromJson`

- **Đường dẫn file:** `app/src/main/java/com/example/data/GameRepository.kt`
- **Vai trò chính:** Cầu nối giữa `GameSaveDao`, `GameStateSerializer` và `GameViewModel`. Quản lý 2 slot chính (`autosave`, `manual_1`), phát `saveSnapshots: Flow<List<GameSnapshotInfo>>`, cung cấp `loadGameWithReport` trả về `LoadedGameResult(state, catchupReport)` và thực thi logic **tính bù tiến trình offline** (`applyOfflineCatchupWithReport`, tối đa **7 ngày** / `604,800s`): tốc độ tuổi thọ 15% kèm vùng an toàn 1 năm, Auto-Eat khi `< 30%` và giữ Độ No `>= 1.0`, Đài Treo Multi-Slot, Chu Thiên `O(1)` khép kín, Linh Điền 9 ô, Sản Nghiệp, bổng lộc/học phí Võ Quán (nợ tối đa 2 kỳ, không trục xuất offline), Làm Thuê tự lặp, Khảo Hạch tự lặp, và Lịch Luyện offline (trần `100,000` trận).
- **State & Dữ liệu sử dụng:** Gọi `GameSaveDao`, `GameStateSerializer`, `GameFormulas`, `GameCatalog`.
- **Từ khóa tìm kiếm nhanh:** `GameRepository`, `SLOT_AUTOSAVE`, `SLOT_MANUAL`, `OfflineCatchupReport`, `LoadedGameResult`, `loadGameWithReport`, `applyOfflineCatchupWithReport`, `applyOfflineCatchup`, `MAX_OFFLINE_CATCHUP_SEC`, `saveGame`, `loadGame`, `clearAll`

#### 2. Cấu hình Gradle, Manifest, Tài nguyên & CI/CD
- **Đường dẫn file:** `build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`
- **Vai trò chính:** Cấu hình Gradle root, `rootProject.name = "CuuTieuThapTuyet"`, module `:app` và Version Catalog tập trung phiên bản AGP, Kotlin, Compose BOM, Room, KSP, Coroutines, Robolectric, Secrets Plugin.
- **Đường dẫn file:** `app/build.gradle.kts`
- **Vai trò chính:** Cấu hình build ứng dụng (`namespace = "com.example"`, `applicationId = "com.aistudio.cuutieuthaptuyet.vjqkzm"`, `compileSdk = 36`, `minSdk = 24`, `targetSdk = 36`), inject `BuildConfig.BUILD_TIME_MILLIS`, cấu hình `signingConfigs`, `secrets` (`.env` / `.env.example`) và `dependencies`.
- **Đường dẫn file:** `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/file_paths.xml`, `app/src/main/res/values/strings.xml`
- **Vai trò chính:** Khai báo quyền `INTERNET`, `REQUEST_INSTALL_PACKAGES`, launcher `.MainActivity`, `FileProvider` chia sẻ URI `updates/` khi cài đặt APK OTA, và các chuỗi tài nguyên Việt hóa (`Cửu Tiêu Thập Tuyệt`, `Lâm Thanh Vân`...).
- **Đường dẫn file:** `.env.example`, `metadata.json`, `.github/workflows/build-apk.yml`
- **Vai trò chính:** `.env.example` mẫu cho Secrets Gradle Plugin; `metadata.json` đồng bộ tên/mô tả applet trên AI Studio; `build-apk.yml` tự động build Debug APK và phát hành lên GitHub Release tag `latest` mỗi khi push lên nhánh `main`.

---

### Nhóm E: Utils / Services & Tests (Dịch vụ cập nhật & Kiểm thử)

- **Đường dẫn file:** `app/src/main/java/com/example/update/AppUpdateManager.kt`
- **Vai trò chính:** Dịch vụ tự cập nhật OTA trong app: gọi GitHub Releases API (`releases/tags/latest`), phân tích JSON lấy asset `.apk`, kích thước, timestamp (`parseReleaseJson`), so sánh mốc thời gian build (`BuildConfig.BUILD_TIME_MILLIS` + `SharedPreferences`) bằng `isRemoteNewerThanInstalled`, tải APK theo stream có báo `%` tiến trình vào `cacheDir/updates`, và kích hoạt `Intent.ACTION_VIEW` cài đặt qua `FileProvider` (xử lý quyền `canRequestPackageInstalls()`). Kèm formatter ngày giờ & dung lượng MB.
- **State & Dữ liệu sử dụng:** Được `GameViewModel` gọi qua `checkForAppUpdate()`, `downloadAndInstallUpdate()`, `retryInstallDownloadedApk()`, xuất `AppUpdateUiState`.
- **Từ khóa tìm kiếm nhanh:** `AppUpdateManager`, `GitHubReleaseInfo`, `AppUpdateUiState`, `AppUpdateStatus`, `parseReleaseJson`, `isRemoteNewerThanInstalled`, `downloadApk`, `installDownloadedApk`

- **Đường dẫn file:** `app/src/test/java/com/example/GameFormulasTest.kt`
- **Vai trò chính:** Bộ Unit Test toàn diện kiểm chứng cân bằng và logic game: tiền tệ hệ 1.000, 7 cảnh giới, 2 chặng Phàm Trần & Khai Mạch, Khí Huyết & Bổ Nguyên Tái Tạo, Thập Tuyệt, Viên Mãn & Bộ Võ Học, 2/4/6/7 món trang bị + Cường Hóa/Dung Hợp/Phân Giải/Bán, 9 ô Linh Điền & Quy Nhất, 10 cấp Võ Quán, 5 nghề làm thuê & tiến hóa, Đài Treo (kể cả hoàn 50% khi tháo ô), Lịch Luyện, và Offline Catch-up.

- **Đường dẫn file:** `app/src/test/java/com/example/GameStateSerializerTest.kt`
- **Vai trò chính:** Kiểm thử vòng đời `toJson`/`fromJson` của `GameStateSerializer` (v10) và kiểm tra migration dữ liệu save từ schema v2/v5/v7/v9 cũ lên v10 hiện tại.

- **Đường dẫn file:** `app/src/test/java/com/example/AppUpdateManagerTest.kt`
- **Vai trò chính:** Kiểm thử Robolectric cho `AppUpdateManager`: parse JSON GitHub Release, so sánh bản mới với `SharedPreferences` và kiểm tra `FileProvider` resolve URI APK cache.

- **Đường dẫn file:** `app/src/test/java/com/example/UiUpgradeRobolectricTest.kt`
- **Vai trò chính:** Kiểm thử giao diện Robolectric + Compose UI Test: header 2 tầng, các nút tab chính, popup Võ Quán/Linh Điền/Trang Bị/Đài Treo/Settings 5 mục, Bếp Lửa, Bổ Nguyên Tái Tạo và các cờ `testTag`.

- **Đường dẫn file:** `app/src/test/java/com/example/ExpeditionFlowRobolectricTest.kt`
- **Vai trò chính:** Kiểm thử Robolectric luồng Lịch Luyện & Thí Luyện (`AncientMapView` marker `map_marker_expedition`, `StatsScreen` `open_expedition_button`, `ExpeditionDialog`, giao tranh tự động, rơi đồ, hồi phục và tạm dừng khi yếu).

- **Đường dẫn file:** `app/src/test/java/com/example/ExampleRobolectricTest.kt`, `app/src/test/java/com/example/ExampleUnitTest.kt`, `app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt`
- **Vai trò chính:** Test mẫu kiểm tra đọc resource Android qua Robolectric, JUnit cơ bản và Instrumented test mẫu.

---

## 3. Luồng phụ thuộc (Dependency Flow)

Khi cần sửa một màn hình hoặc tính năng trên VS Code, hãy mở các file theo đúng thứ tự từ **Model / Logic → ViewModel → UI**:

### 1. Sửa Tab Tiểu Viện (Vận Kình, Nghỉ Ngơi, Bếp Lửa, Auto-Sustain, Nâng Cấp Viện, Đột Phá)
1. `model/GameModels.kt` & `model/GameCatalog.kt` *(nếu đổi 8 công thức nấu ăn, cấp Tiểu Viện, điều kiện đột phá / Thập Tuyệt)*
2. `model/GameFormulas.kt` *(`calculateCycleYield`, `tryAutoEatCheapestFood`, `breakthroughPreview`, `thapTuyetBreakthroughPreview`, `executeBreakthrough`, `estateUpgradeCheck`)*
3. `viewmodel/GameViewModel.kt` *(tick vận kình & Auto-Sustain trong `advanceTick`, `setAutoSustainEnabled`, `toggleBedRest`, `toggleMeditationMat`, `cookRecipe`, `upgradeEstate`, `confirmBreakthrough`)*
4. `ui/screens/HomeScreen.kt` & `ui/screens/HomeDialogs.kt`
5. `ui/components/JadeComponents.kt` *(nếu sửa `BreakthroughDialog` hoặc `MilestoneSealOverlay`)*

### 2. Sửa Tab Tàng Kinh (Công Pháp Bản Mệnh, Đài Treo, Bộ Võ Học)
1. `model/GameModels.kt` & `model/GameCatalog.kt` *(`martialArts`, `martialSets`, `pedestalLevels`, `coreMartialEvolutionReqs`)*
2. `model/GameFormulas.kt` *(`advancePedestal`, `unmountPedestalManual`, `masteryStage`, `computePermanentMastery`, `coreMartialUpgradePreview`, `pedestalUpgradeCheck`)*
3. `viewmodel/GameViewModel.kt` *(`mountManualOnPedestal`, `unmountManualFromPedestal`, `depositPedestalFund`, `withdrawPedestalFund`, `upgradePedestal`, `upgradeCoreMartialArt`)*
4. `ui/screens/MartialArtsScreen.kt` & `ui/screens/MartialArtsDialogs.kt`

### 3. Sửa Tab Căn Cốt (Ngũ Đại Căn Cốt, Trang Bị, Cường Hóa, Dung Hợp, Phân Giải, Bổ Nguyên, Lịch Luyện)
1. `model/GameCatalog.kt` *(`equipments`, `equipmentSets`, `equipmentMaterials`, `consumables`, `foods`, `expeditionAreas`)*
2. `model/GameFormulas.kt` *(`computeStats`, `computeCombatStats`, `enhanceEquipmentPreview`, `fuseEquipmentPreview`, `dismantleEquipmentPreview`, `applyBoNguyenTaiTao`, `effectiveEquipmentStatBonus`)*
3. `viewmodel/GameViewModel.kt` *(`equipOrUnequipItem`, `enhanceEquipment`, `fuseEquipment`, `dismantleEquipment`, `sellEquipment`, `useBoNguyenTaiTao`, `useConsumable`, `useFood`, `startExpedition`)*
4. `ui/screens/StatsScreen.kt`, `ui/screens/StatsDialogs.kt` & `ui/screens/ExpeditionDialog.kt`
5. `ui/components/AncientWuxiaArt.kt` *(nếu sửa `EquipmentSlotSilhouetteIcon`)*

### 4. Sửa Tab Linh Điền (9 Ô Đất, Phân Bón, Cửu Điền Quy Nhất, Kho)
1. `model/GameCatalog.kt` *(`seeds`, `fertilizers`, `plotUnlockCosts`, `soilUpgradeCost`)*
2. `model/GameFormulas.kt` *(`canUnifyNinePlots`, `effectivePlotSpeedMultiplier`, `calculateFarmHarvestQty`)*
3. `viewmodel/GameViewModel.kt` *(tick cây trồng trong `advanceTick`, `unlockPlot`, `upgradeSoil`, `unifyNinePlots`, `plantSeed`, `waterPlot`, `fertilizePlot`, `harvestPlot`, `consumeHerbCrop`)*
4. `ui/screens/FarmScreen.kt` & `ui/screens/FarmDialogs.kt`

### 5. Sửa Tab Địa Đồ, Lịch Luyện & Các Công Trình Thành Trấn
1. `model/GameModels.kt` (`TownBuilding`, `ExpeditionAreaDef`) & `model/GameCatalog.kt` *(`sectRanks`, `khaiMachItems`, `libraryFloors`, `villageJobs`, `businesses`, `expeditionAreas`)*
2. `model/GameFormulas.kt` *(`canJoinMartialHall`, `canActivateKhaiMach`, `voQuanTrainingBuff`, `applyProfessionCompletion`, `computeCombatStats`, `simulateExpeditionBattle`)*
3. `viewmodel/GameViewModel.kt` *(`joinMartialHall`, `practiceMartialHall`, `completeKhaiMach`, `buy*`, `sell*`, `startVillageJob`, `evolveVillageProfession`, `buyOrUpgradeBusiness`, `collectBusinessIncome`, `startExpedition`, `stopExpedition`)*
4. `ui/screens/AncientMapView.kt` *(10 điểm đánh dấu trên bản đồ)* & `ui/screens/ExpeditionDialog.kt`
5. `ui/screens/TownScreen.kt` & `ui/screens/TownShopsContent.kt`

### 6. Thêm dữ liệu mới hoặc thêm trường vào `GameState`
1. `model/GameModels.kt` *(thêm field vào `GameState`)*
2. `model/GameCatalog.kt` *(khai báo item mới vào catalog tương ứng)*
3. `data/GameStateSerializer.kt` *(cập nhật `toJson` & `fromJson` lên phiên bản schema mới)*
4. `data/GameRepository.kt` *(cập nhật `applyOfflineCatchupWithReport` nếu tính năng chạy theo thời gian offline)*
5. `app/src/test/java/com/example/GameStateSerializerTest.kt` & `GameFormulasTest.kt` *(bổ sung test kiểm tra tương thích ngược)*

### 7. Sửa Header, Bottom Nav, Theme, Dialog Toàn Cục hoặc Cơ Chế Auto-Update
- **Header / Bottom Nav / Toast:** `MainActivity.kt` → `ui/components/JadeHeaderAndNav.kt` → `ui/theme/Color.kt` & `Theme.kt`
- **Cài đặt / Võ Đạo Chí / Debug Panel:** `MainActivity.kt` → `ui/components/SettingsAndGuideDialogs.kt` / `DebugTestDialog.kt` → `viewmodel/GameViewModel.kt`
- **Kiểm tra & Tải cập nhật GitHub Release:** `.github/workflows/build-apk.yml` → `app/build.gradle.kts` (`BUILD_TIME_MILLIS`) → `app/src/main/AndroidManifest.xml` & `res/xml/file_paths.xml` → `update/AppUpdateManager.kt` → `ui/components/AppUpdateDialog.kt` → `viewmodel/GameViewModel.kt`
