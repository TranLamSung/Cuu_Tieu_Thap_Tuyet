# Kiến trúc File & Chức năng — Cửu Tiêu Thập Tuyệt

Tài liệu tra cứu cấu trúc mã nguồn phục vụ quản lý, tìm kiếm nhanh (`Ctrl + F`) và mở rộng dự án trên **VS Code**.

> **Nền tảng công nghệ:** Android Native — **Kotlin + Jetpack Compose + Material 3 + Room + Coroutines / StateFlow** (toàn bộ mã nguồn ứng dụng nằm trong `app/src/main/java/com/example/`).

---

## 1. Cây thư mục (Directory Tree)

```text
Cuu_Tieu_Thap_Tuyet/
├── .github/workflows/
│   └── build-apk.yml                    # CI/CD tự động build Debug APK & phát hành release "latest"
├── .env.example                         # Khai báo biến môi trường mẫu cho Secrets Gradle Plugin
├── ARCHITECTURE.md                      # Tài liệu kiến trúc & bản đồ file dự án (file này)
├── CUU_TIEU_THAP_TUYET_GDD.md           # Tài liệu thiết kế game (Game Design Document)
├── Cuu_Tieu_Thap_Tuyet_Actual_Spec.xlsx # Bảng thông số cân bằng thực tế
├── GEMINI.md                            # Quy ước phát triển & chuẩn UI/UX nội bộ
├── build.gradle.kts                     # Gradle cấp root (cấu hình plugins toàn dự án)
├── settings.gradle.kts                  # Khai báo tên project & repositories
├── gradle.properties                    # Cấu hình JVM/Gradle/AndroidX
├── metadata.json                        # Định danh dự án trên AI Studio
├── gradle/
│   ├── libs.versions.toml               # Version Catalog quản lý toàn bộ phiên bản thư viện & plugin
│   └── wrapper/                         # Gradle Wrapper (gradlew, gradle-wrapper.properties/jar)
└── app/
    ├── build.gradle.kts                 # Cấu hình build module app, dependencies, signing, BUILD_TIME_MILLIS
    ├── proguard-rules.pro               # Quy tắc ProGuard/R8 cho bản release
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml      # Quyền (INTERNET, REQUEST_INSTALL_PACKAGES), MainActivity, FileProvider
        │   ├── java/com/example/
        │   │   ├── MainActivity.kt      # Điểm vào ứng dụng, Root Scaffold, điều hướng 5 tab & dialog toàn cục
        │   │   ├── data/                # Tầng lưu trữ Room + JSON Serializer + Offline Catch-up
        │   │   │   ├── AppDatabase.kt
        │   │   │   ├── GameSaveEntity.kt
        │   │   │   ├── GameSaveDao.kt
        │   │   │   ├── GameStateSerializer.kt
        │   │   │   └── GameRepository.kt
        │   │   ├── model/               # Tầng Domain: Data models, Catalog dữ liệu tĩnh & Công thức game
        │   │   │   ├── GameModels.kt
        │   │   │   ├── GameCatalog.kt
        │   │   │   └── GameFormulas.kt
        │   │   ├── update/              # Dịch vụ kiểm tra, tải và cài đặt bản cập nhật từ GitHub Release
        │   │   │   └── AppUpdateManager.kt
        │   │   ├── viewmodel/           # Trung tâm quản lý StateFlow, Game Loop 100ms & toàn bộ hành động
        │   │   │   └── GameViewModel.kt
        │   │   └── ui/
        │   │       ├── theme/           # Hệ màu Thủy Mặc / Dạ Ngọc, Shape & Typography
        │   │       │   ├── Color.kt
        │   │       │   ├── Theme.kt
        │   │       │   └── Type.kt
        │   │       ├── components/      # Header, BottomNav, Card/Button/Dialog dùng chung & đồ họa Canvas
        │   │       │   ├── AncientWuxiaArt.kt
        │   │       │   ├── JadeComponents.kt
        │   │       │   ├── JadeHeaderAndNav.kt
        │   │       │   ├── SettingsAndGuideDialogs.kt
        │   │       │   ├── AppUpdateDialog.kt
        │   │       │   └── DebugTestDialog.kt
        │   │       └── screens/         # 5 Tab màn hình chính + các Dialog chuyên sâu & Bản đồ
        │   │           ├── HomeScreen.kt
        │   │           ├── HomeDialogs.kt
        │   │           ├── MartialArtsScreen.kt
        │   │           ├── MartialArtsDialogs.kt
        │   │           ├── StatsScreen.kt
        │   │           ├── StatsDialogs.kt
        │   │           ├── FarmScreen.kt
        │   │           ├── FarmDialogs.kt
        │   │           ├── AncientMapView.kt
        │   │           ├── TownScreen.kt
        │   │           └── TownShopsContent.kt
        │   └── res/
        │       ├── drawable/            # Banner cổ phong, tranh nhân vật tĩnh tọa & icon drawable
        │       ├── font/                # Font local (.ttf): noto_serif, cormorant_garamond, be_vietnam_pro...
        │       ├── mipmap-*/            # Adaptive launcher icon các mật độ
        │       ├── values/              # strings.xml, colors.xml, themes.xml
        │       └── xml/                 # file_paths.xml (FileProvider), backup_rules.xml, data_extraction_rules.xml
        └── test/java/com/example/       # Unit test & Robolectric test cho logic, serializer và updater
            ├── GameFormulasTest.kt
            ├── GameStateSerializerTest.kt
            ├── AppUpdateManagerTest.kt
            ├── ExampleRobolectricTest.kt
            └── ExampleUnitTest.kt
```

---

## 2. Bảng phân rã chức năng từng file

### Nhóm A: UI / Screens (Màn hình chính & Dialog theo tab)

#### 1. Root & Điều hướng ứng dụng
- **Đường dẫn file:** `app/src/main/java/com/example/MainActivity.kt`
- **Vai trò chính:** Điểm khởi chạy Android (`MainActivity`), áp dụng `enableEdgeToEdge()`, đồng bộ màu Status/Navigation Bar theo Light/Dark theme, dựng `CuuTieuAppRoot` gồm `FixedGameHeader`, vùng nội dung `AnimatedContent` chuyển đổi 5 tab (`BottomTab`), `JadeBottomNavBar`, banner Toast nổi duy nhất ở mép trên và các Dialog toàn cục (Cài đặt, Võ Đạo Chí, Đột Phá, Đổi Tên, Debug, Cập Nhật). Xử lý `onStop()` để lưu tự động và `BackHandler` khi mở công trình ở Thành Trấn.
- **State & Dữ liệu sử dụng:** Đọc `viewModel.state`, `computedStats`, `selectedTab`, `activeTownBuilding`, `showBreakthroughDialog`, `showRenameDialog`, `showSettingsDialog`, `showChronicleDialog`, `showDebugDialog`, `updateUiState`, `toast`, `floatingGains`, `saveSnapshots`. Kết nối trực tiếp tới `GameViewModel`, `HomeScreen`, `MartialArtsScreen`, `StatsScreen`, `FarmScreen`, `TownScreen`.
- **Từ khóa tìm kiếm nhanh:** `MainActivity`, `CuuTieuAppRoot`, `applySystemBarStyle`, `CuuTieuTheme`, `BackHandler`

#### 2. Tab Tiểu Viện (Màn hình chính giữa)
- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/HomeScreen.kt`
- **Vai trò chính:** Giao diện Tab 3 (`Tiểu Viện`) co giãn vừa khít 1 màn hình với `BoxWithConstraints`: khu vực Vòng Chu Thiên & tranh thủy mặc nhân vật (`CultivatorRingStage` + `ChuThienCircularProgressRing`), banner Đột Phá (`BreakthroughScrollBanner`), 4 trạm tương tác ở Tiểu Viện (`CourtyardStationCardButton`: Giường Nghỉ Ngơi, Đệm Ngồi Thiền, Bếp Lửa, Nâng Cấp Tiểu Viện) và hiệu ứng số tu vi bay lên (`RisingFloatingGainBadge`).
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`courtyardActivity`, `estateLevel`, `majorRealm`, `subRealm`, `cultivationProgress`, `cycleElapsedSeconds`, `hasCompletedKhaiMach`, `isCultivating`), `ComputedStats` (`maxHp`, `maxStamina`, `cycleYield`, `effectiveCultivationCycleSeconds`), `List<FloatingGain>`. Gọi callbacks tới `GameViewModel` (`toggleBedRest`, `toggleMeditationMat`, `cookRecipe`, `upgradeEstate`, `openBreakthroughDialog`).
- **Từ khóa tìm kiếm nhanh:** `HomeScreen`, `CourtyardStationCardButton`, `BreakthroughScrollBanner`, `CultivatorRingStage`, `ChuThienCircularProgressRing`, `RisingFloatingGainBadge`, `btn_cultivate_toggle`, `btn_bed_rest`, `btn_courtyard_kitchen`, `btn_courtyard_upgrade`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/HomeDialogs.kt`
- **Vai trò chính:** Chứa 2 popup của Tiểu Viện: `KitchenCookingDialog` (chọn công thức, kiểm tra nguyên liệu thô trong `rawIngredients`, nấu ăn hồi Độ No/Sinh Lực/Thể Lực/tinh chất Khí Huyết) và `EstateUpgradeDialog` (xem thông số cấp Tiểu Viện hiện tại/tiếp theo, điều kiện cảnh giới + ngân lượng và nâng cấp).
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`rawIngredients`, `estateLevel`, `totalCopper`, `majorRealm`), dữ liệu từ `GameCatalog.cookingRecipes`, `GameCatalog.estateLevels`, kiểm tra điều kiện qua `GameFormulas.estateUpgradeCheck`.
- **Từ khóa tìm kiếm nhanh:** `KitchenCookingDialog`, `EstateUpgradeDialog`, `kitchen_cooking_dialog`, `estate_upgrade_dialog`, `cook_recipe_`

#### 3. Tab Tàng Kinh (Công pháp Bản Mệnh & Đài Treo)
- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/MartialArtsScreen.kt`
- **Vai trò chính:** Giao diện Tab 1 (`Tàng Kinh`) vừa khít 1 màn hình: Thẻ Công Pháp Bản Mệnh (`CoreBanMenhScrollCard` — Cửu Tiêu Thập Tuyệt Quyết), Thẻ Đài Tự Động Treo Võ Công (`AutoPedestalCard` + tối đa 3 ô `PedestalHangingSlotCard` hiển thị tốc độ EXP/s, quỹ ngân lượng nạp/rút, nút nâng cấp Đài), thanh tổng hợp thuộc tính vĩnh viễn (`PermanentAttributesSummaryBar`) và thẻ mở Kho Bí Tịch (`OwnedLibraryActionCard`).
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`coreMartialTier`, `coreMartialMasteryXp`, `pedestalLevel`, `pedestalFundCopper`, `pedestalHungManualIds`, `ownedMartialArts`), `ComputedStats` (`permanentMastery`, `total`). Gọi các hàm `GameViewModel` về Đài treo & Bản Mệnh, mở popup trong `MartialArtsDialogs.kt`.
- **Từ khóa tìm kiếm nhanh:** `MartialArtsScreen`, `CoreBanMenhScrollCard`, `AutoPedestalCard`, `PedestalHangingSlotCard`, `PermanentAttributesSummaryBar`, `OwnedLibraryActionCard`, `WuxiaBeveledButton`, `CinnabarSealStamp`, `buildStatSummary`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/MartialArtsDialogs.kt`
- **Vai trò chính:** Chứa 4 popup của Tab Tàng Kinh + thanh tiến trình dùng chung: `CoreBanMenhEvolutionDialog` (4 điều kiện tiến hóa Bậc 1–10), `PedestalUpgradeDialog` (nâng cấp Đài 1–10 để mở ô & tăng tốc EXP), `PedestalManualPickerPopup` (chọn bí tịch treo lên ô Đài), `OwnedManualsLibraryPopup` (lọc & quản lý toàn bộ bí tịch đã sở hữu) và `MartialHeritageSetsDialog` (xem các Bộ Võ Học truyền thừa Viên Mãn).
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `ComputedStats`, `PermanentMasterySummary`, `GameCatalog.martialArts`, `GameCatalog.martialSets`, `GameCatalog.pedestalLevels`, `GameCatalog.coreMartialEvolutionReqs`, `GameFormulas.coreMartialUpgradePreview`, `GameFormulas.pedestalUpgradeCheck`.
- **Từ khóa tìm kiếm nhanh:** `MasteryStageProgressBar`, `sharpVerticalScrollbar`, `CoreBanMenhEvolutionDialog`, `PedestalUpgradeDialog`, `PedestalManualPickerPopup`, `OwnedManualsLibraryPopup`, `MartialHeritageSetsDialog`, `DialogCloseXButton`

#### 4. Tab Căn Cốt (Thuộc tính, Nhân vật & 7 Ô Trang Bị)
- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/StatsScreen.kt`
- **Vai trò chính:** Giao diện Tab 2 (`Căn Cốt`) vừa khít 1 màn hình: 5 thanh Ngũ Đại Căn Cốt (`Lực Đạo`, `Thể Phách`, `Thân Pháp`, `Căn Cơ`, `Ngộ Tính` — bấm để xem nguồn cộng), thẻ hồi phục Sinh Lực / Thể Lực (`ParchmentRegenCard`), sơ đồ nhân vật 7 ô trang bị (`CultivatorPaperDollCard` + `EquipmentSlotCard`: Vũ Khí, Mũ, Áo, Quần, Găng Tay, Giày, Phụ Kiện), nút Hành Trang và thanh tổng hợp Kích Hoạt Bộ Trang Bị (`EquipmentSetSummaryBar`).
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`equipped`, `ownedEquipmentIds`, `equipmentTiers`, `equipmentEnhanceLevels`, `consumables`, `foods`), `ComputedStats` (`total`, `statCap`, `baseStats`, `equipStats`, `martialStats`, `regenBreakdown`, `activeEquipmentSets`, `maxHp`, `maxStamina`).
- **Từ khóa tìm kiếm nhanh:** `StatsScreen`, `StatPillBar`, `ParchmentRegenCard`, `CultivatorPaperDollCard`, `EquipmentSlotCard`, `EquipmentSetSummaryBar`, `stats_bag_button`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/StatsDialogs.kt`
- **Vai trò chính:** Chứa 5 popup của Tab Căn Cốt: `StatSourceDialog` (phân rã chi tiết nguồn chỉ số), `RegenSourceDialog` (nguồn hồi HP/Thể Lực), `EquipmentSetsCatalogDialog` (xem hiệu ứng cộng hưởng 2/4/6/7 món), `EquipmentPickerDialog` (mặc/tháo, Cường Hóa `+1..+10` và Dung Hợp `1P..10P` trang bị) và `ConsumablesBagDialog` (dùng đan dược & thức ăn từ hành trang).
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `ComputedStats`, `GameCatalog.equipments`, `GameCatalog.equipmentSets`, `GameCatalog.consumables`, `GameCatalog.foods`, gọi `GameFormulas.enhanceEquipmentPreview`, `GameFormulas.fuseEquipmentPreview`, `computeStatSourceBreakdown`.
- **Từ khóa tìm kiếm nhanh:** `StatSourceDialog`, `RegenSourceDialog`, `EquipmentSetsCatalogDialog`, `EquipmentPickerDialog`, `ConsumablesBagDialog`, `computeStatSourceBreakdown`, `equipment_picker_dialog`, `enhance_eq_`, `fuse_eq_`

#### 5. Tab Linh Điền (Nông trại 9 ô & Cửu Điền Quy Nhất)
- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/FarmScreen.kt`
- **Vai trò chính:** Giao diện Tab 4 (`Linh Điền`) vừa khít 1 màn hình: Lưới `3×3` 9 ô đất (`FarmGridCell`) với viền phân bậc theo cấp đất (1–10) hoặc thẻ đơn `UnifiedSpiritEyePlotCard` (Đại Linh Nhãn Duy Nhất khi đã hợp nhất), thanh `UnifyNinePlotsBar` (Cửu Điền Quy Nhất), 3 nút thao tác nhanh (`Tưới`, `Gieo Nhanh`, `Thu Hoạch`) và thanh mở Kho Linh Dược (`FarmWarehouseSummaryCard`).
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`plots`, `isFarmUnifiedSpiritEye`, `seeds`, `crops`, `consumables`, `foods`, `rawIngredients`, `stamina`, `majorRealm`, `subRealm`). Gọi `GameViewModel` (`unlockPlot`, `upgradeSoil`, `plantSeed`, `quickPlantAll`, `harvestPlot`, `harvestAllReady`, `waterPlot`, `waterAllPlots`, `fertilizePlot`, `unifyNinePlots`).
- **Từ khóa tìm kiếm nhanh:** `FarmScreen`, `FarmGridCell`, `UnifiedSpiritEyePlotCard`, `UnifyNinePlotsBar`, `FarmQuickActionButton`, `FarmWarehouseSummaryCard`, `farm_grid_3x3`, `unify_nine_plots_button`, `water_all_plots_button`, `quick_plant_all_button`, `harvest_all_button`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/FarmDialogs.kt`
- **Vai trò chính:** Chứa 2 popup của Tab Linh Điền: `PlotDetailDialog` (khai hoang ô đất, nâng cấp đất 1–10 kèm nút `!` xem trước quyền lợi, tưới nước, bón phân, chọn hạt giống để gieo/thu hoạch) và `FarmWarehouseDialog` (kho đa tab: Tất cả / Linh Thảo / Hạt Giống / Đan Dược / Thực Phẩm / Bí Tịch cho phép ăn thảo dược, dùng vật phẩm hoặc sang Thương Thị).
- **State & Dữ liệu sử dụng:** Đọc `FarmPlot`, `GameState`, `GameCatalog.seeds`, `GameCatalog.fertilizers`, `GameCatalog.soilUpgradeCost`, `GameFormulas.effectivePlotSpeedMultiplier`, `GameFormulas.effectivePlotHarvestYieldBonus`.
- **Từ khóa tìm kiếm nhanh:** `PlotDetailDialog`, `FarmWarehouseDialog`, `soilTierVisual`, `CompactCurrencyCostRow`, `buildSeedEffectSummary`, `plot_detail_dialog`, `upgrade_soil_`, `water_plot_`

#### 6. Tab Địa Đồ (Bản đồ cổ phong & Hệ thống công trình Thành Trấn)
- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/AncientMapView.kt`
- **Vai trò chính:** Giao diện Bản đồ Thủy Mặc (`AncientWorldMapView`) trên giấy tuyên chỉ: vẽ nền núi non, sông uốn lượn, tường thành `THANH KHÊ MÔN`, la bàn Bát Quái, ấn triện đỏ và 9 điểm đánh dấu tương tác chia 2 vùng (`Thanh Khê Thành`: Võ Quán, Tàng Thư Các, Đan Dược Đường, Thần Binh Phố, Sản Nghiệp, Tửu Quán, Thương Thị; `Thôn Thanh Khê`: Tiểu Viện, Làm Thuê Thôn) kèm chấm thông báo động.
- **State & Dữ liệu sử dụng:** Đọc `GameState` (`hasJoinedSect`, `tuitionDebtMonths`, `pendingBusinessCopper`, `crops`, `activeJob`), `ComputedStats` (`passiveIncomePerSecCopper`). Kích hoạt `onOpenBuilding(TownBuilding)` hoặc `onGoToHome()`.
- **Từ khóa tìm kiếm nhanh:** `AncientWorldMapView`, `AncientMapLocationMarker`, `MiniatureBuildingArt`, `FractionalMapOverlay`, `RegionNamePlaque`, `ancient_world_map`, `map_marker_home`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/TownScreen.kt`
- **Vai trò chính:** Bộ điều phối Tab 5 (`Địa Đồ`): khi `activeBuilding == null` hiển thị `AncientWorldMapView`; khi chọn công trình hiển thị `TownBuildingDetailScreen` với nút Back, `StickyBuildingControlsBar` (thanh lọc dropdown/tab/thanh tiến trình làm thuê `JobWorkingAnimation` ghim trên cùng) và nội dung `LazyColumn` cho 8 công trình (`MARTIAL_HALL` gồm nhập môn, khảo hạch, 3 bảo vật Khai Mạch, học phí/bổng lộc, 10 cấp bậc; `INN` Tửu Quán; `ESTATE` Sản Nghiệp; `MARKET` Thương Thị bán nông sản/hạt giống).
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `ComputedStats`, `activeBuilding: TownBuilding?`, state bộ lọc cục bộ từng shop. Gọi các hàm mua/bán/làm thuê/tông môn của `GameViewModel`.
- **Từ khóa tìm kiếm nhanh:** `TownScreen`, `TownBuildingDetailScreen`, `StickyBuildingControlsBar`, `JobWorkingAnimation`, `martialHallItems`, `town_detail_back`, `join_martial_hall_button`, `complete_khai_mach_button`, `collect_estate_income`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/screens/TownShopsContent.kt`
- **Vai trò chính:** Tách phần hiển thị item & filter cho các cửa hàng trong Thành Trấn để giảm tải `TownScreen.kt`: `manualShopItems` (Tàng Thư Các theo tầng 1–10 & loại bí tịch), `alchemyShopItems` (Đan Dược Đường), `equipmentShopItems` & `equipmentMaterialShopItems` (Thần Binh Phố: Trang Bị + Phôi/Khoáng), `villageJobItems` + `JobDetailDialog` (5 nghề làm thuê thôn + tiến hóa bậc), `marketIngredientsItems` & `marketFertilizersItems` (nguyên liệu nấu ăn & phân bón).
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `GameCatalog` (`martialArts`, `consumables`, `shopEquipments`, `equipmentMaterials`, `villageJobs`, `cookingIngredients`, `fertilizers`), `GameFormulas.canUnlockLibraryFloor`, `GameFormulas.professionRewardCopper`.
- **Từ khóa tìm kiếm nhanh:** `TownBeveledActionButton`, `AncientDropdownSelector`, `manualShopItems`, `alchemyShopItems`, `equipmentShopItems`, `equipmentMaterialShopItems`, `villageJobItems`, `JobDetailDialog`, `marketIngredientsItems`, `marketFertilizersItems`

---

### Nhóm B: UI / Components & Theme (Thành phần dùng chung & Giao diện)

#### 1. Hệ thống Theme
- **Đường dẫn file:** `app/src/main/java/com/example/ui/theme/Color.kt`
- **Vai trò chính:** Định nghĩa toàn bộ bảng màu cho 2 giao diện: Sáng (**Thủy Mặc / Giấy Tuyên Chỉ** `#F5F1E6`, xanh tùng `#1E4D45`, vàng đồng `#C5A059`, chu sa `#B83B2A`) và Tối (**Dạ Ngọc**), màu thanh Sinh Lực/Thể Lực/Khí Huyết/Nội Kình/Chân Khí, màu Tiền Tệ (Vàng/Bạc/Đồng) và màu 10 bậc Phẩm Chất (`Rarity1Color`..`Rarity10Color`).
- **State & Dữ liệu sử dụng:** Tĩnh (`val`), được `Theme.kt` và `GameModels.kt` (`ItemRarity`, `MartialGrade`) tham chiếu.
- **Từ khóa tìm kiếm nhanh:** `JadeInkColors`, `JadeLightColors`, `Rarity1Color`, `Rarity10Color`, `BrassGold`, `CinnabarRed`, `PineJade`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/theme/Theme.kt`
- **Vai trò chính:** Định nghĩa `JadeExtendedColors`, `CompositionLocalProvider` (`LocalJadeColors`), `JadeTheme` helper, `JadeCardShape`, `LightColorScheme` / `DarkColorScheme` của Material 3 và Composable bọc gốc `CuuTieuTheme(darkTheme = ...)`.
- **State & Dữ liệu sử dụng:** Nhận `darkTheme: Boolean` từ `GameState.isDarkMode`, cung cấp `JadeTheme.colors` cho toàn bộ màn hình/component.
- **Từ khóa tìm kiếm nhanh:** `JadeExtendedColors`, `LocalJadeColors`, `JadeTheme`, `CuuTieuTheme`, `JadeCardShape`, `JadeCardCornerRadius`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/theme/Type.kt`
- **Vai trò chính:** Khai báo 4 `FontFamily` từ file `.ttf` local trong `res/font/` (`WuxiaDisplayFamily` = Noto Serif, `WuxiaCalligraphyFamily` = Cormorant Garamond, `WuxiaBodyFamily` & `WuxiaMonoFamily` = Be Vietnam Pro với `tnum` cho số liệu thẳng cột) và bảng `Typography` chuẩn Material 3.
- **State & Dữ liệu sử dụng:** Đọc tài nguyên `R.font.*`, dùng trong `CuuTieuTheme` và các text Composable.
- **Từ khóa tìm kiếm nhanh:** `WuxiaDisplayFamily`, `WuxiaCalligraphyFamily`, `WuxiaBodyFamily`, `WuxiaMonoFamily`, `Typography`

#### 2. Components đồ họa & điều hướng dùng chung
- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/AncientWuxiaArt.kt`
- **Vai trò chính:** Kho vẽ Vector/Canvas cổ phong thuần Jetpack Compose: tạo hạt giấy tuyên chỉ (`Modifier.ricePaperGrain`), khung viền đôi hồi văn (`Modifier.ancientDoubleFrame`), nền thủy mặc (`Modifier.wuxiaInkWashBackdrop`), icon Bát Quái, bút lông, 5 icon tab cổ (`AncientTabIcon`), icon Vận Kình/Bế Quan/Đột Phá, hình bóng tu sĩ (`InkWashCultivatorSilhouette`), icon 7 loại trang bị (`EquipmentSlotSilhouetteIcon`), và helper định dạng danh hiệu cảnh giới (`formatClassicalRealmTitle`, `primaryCultivationActionLabel`).
- **State & Dữ liệu sử dụng:** Nhận `MajorRealm`, `SubRealm`, `BottomTab`, `EquipmentSlot`, màu từ `JadeTheme`.
- **Từ khóa tìm kiếm nhanh:** `ricePaperGrain`, `ancientDoubleFrame`, `AncientTabIcon`, `InkWashCultivatorSilhouette`, `EquipmentSlotSilhouetteIcon`, `formatClassicalRealmTitle`, `primaryCultivationActionLabel`, `MedallionBookAddIcon`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/JadeComponents.kt`
- **Vai trò chính:** Bộ UI Kit dùng chung toàn game: hiệu ứng nhấn (`Modifier.pressScale`), icon Tiền Tệ Vàng/Bạc/Đồng (`GoldIngotIcon`, `SilverIngotIcon`, `CopperCoinIcon`, `CurrencyIconRow`, `PassiveIncomePerSecRow`), thẻ chuẩn (`JadeCard`), nút phát sáng (`JadeGlowButton`), thanh tiến trình có shimmer (`GlowingProgressBar`), huy hiệu & hộp icon theo phẩm chất (`RarityBadge`, `RarityItemIconBox`, `WuxiaItemCategory`), tiêu đề mục (`SectionHeader`), hào quang tĩnh tọa (`FloatingQiAuraCanvas`), và 2 dialog dùng chung (`BreakthroughDialog` hỗ trợ cả đột phá chuẩn & Cực Hạn Thập Tuyệt, `RenameCharacterDialog`).
- **State & Dữ liệu sử dụng:** Đọc `BreakthroughPreview`, `ItemRarity`, `GameFormulas.splitCurrency`, `JadeTheme.colors`.
- **Từ khóa tìm kiếm nhanh:** `JadeCard`, `JadeGlowButton`, `GlowingProgressBar`, `RarityBadge`, `RarityItemIconBox`, `CurrencyIconRow`, `FloatingQiAuraCanvas`, `BreakthroughDialog`, `RenameCharacterDialog`, `confirm_breakthrough_button`, `confirm_thap_tuyet_button`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/JadeHeaderAndNav.kt`
- **Vai trò chính:** Dựng 2 thanh cố định trên & dưới của app: `FixedGameHeader` (Lịch âm/dương lịch game, Tuổi/Thọ nguyên, Cảnh giới hiện tại, nút Cài đặt Bát Quái, Tên nhân vật + nút sửa tên, Ngân lượng + thu nhập `/s`, lưới 2×2 hiển thị Sinh Lực, Thể Lực, Độ No và Tài nguyên cảnh giới đang luyện) và `JadeBottomNavBar` (5 tab dưới cùng kèm badge đếm nông sản chín, chấm đột phá, chấm thu nhập chờ).
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `ComputedStats`, `CalendarInfo` (từ `GameFormulas.calendarInfo`), `selectedTab: BottomTab`, số badge từ `MainActivity`.
- **Từ khóa tìm kiếm nhanh:** `FixedGameHeader`, `HudVitalGridCell`, `JadeBottomNavBar`, `resolveEnergyBarPalette`, `settings_button`, `rename_character_button`, `nav_tab_`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/SettingsAndGuideDialogs.kt`
- **Vai trò chính:** Chứa `SettingsDialog` (chuyển giao diện Sáng Thủy Mặc / Tối Dạ Ngọc, lưu/tải thủ công, hiển thị danh sách `saveSnapshots`, Export/Import JSON clipboard, nút Kiểm tra cập nhật, nút mở Võ Đạo Chí & Debug Panel, nút Khởi đầu lại) và `MartialChronicleDialog` (bảng tra cứu "Võ Đạo Chí" hướng dẫn toàn bộ cơ chế 7 cảnh giới, Khai Mạch, Thập Tuyệt, Cửu Điền, 5 nghề).
- **State & Dữ liệu sử dụng:** Đọc `isDarkMode`, `List<GameSnapshotInfo>`, `AppUpdateUiState`, `BuildConfig.VERSION_NAME`, gọi các hàm save/load/import/export/reset/update trên `GameViewModel`.
- **Từ khóa tìm kiếm nhanh:** `SettingsDialog`, `MartialChronicleDialog`, `formatSaveTime`, `settings_dialog`, `btn_save_manual`, `btn_load_manual`, `btn_export_json`, `btn_import_json`, `btn_check_update`, `btn_open_debug_test`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/AppUpdateDialog.kt`
- **Vai trò chính:** Hộp thoại OTA (`AppUpdateDialog`) hiển thị trạng thái kiểm tra/tải APK từ GitHub Release (chờ, có bản mới, đang tải % + MB, sẵn sàng cài đặt, cần cấp quyền cài từ nguồn không xác định, hoặc lỗi), kèm ghi chú phát hành.
- **State & Dữ liệu sử dụng:** Đọc `AppUpdateUiState` (`AppUpdateStatus`, `remoteRelease`, `downloadProgress`, `errorMessage`, `installedVersionLabel`). Gọi `checkForAppUpdate`, `downloadAndInstallUpdate`, `retryInstallDownloadedApk`, `buildManageUnknownSourcesIntent`.
- **Từ khóa tìm kiếm nhanh:** `AppUpdateDialog`, `UpdateMetaRow`, `app_update_dialog`, `btn_update_download`, `btn_update_install`

- **Đường dẫn file:** `app/src/main/java/com/example/ui/components/DebugTestDialog.kt`
- **Vai trò chính:** Bảng công cụ Test / Debug toàn năng cho phép nhảy nhanh thời gian (+1 phút, +1 giờ, +1 ngày, +30 ngày), chỉnh Cảnh giới & Trọng (`MajorRealm`/`SubRealm`), chỉnh Tiền tệ/Cống Hiến/Danh Vọng, điền đầy Căn Cốt/Tu Vi/Sinh Lực/Độ No, mở Khai Mạch, max 9 ô Linh Điền cấp 10 hoặc Cửu Điền Quy Nhất, tặng +10 mọi vật phẩm, Viên Mãn bí tịch đang treo và Reset toàn bộ dữ liệu (xác nhận 2 chạm).
- **State & Dữ liệu sử dụng:** Đọc `GameState`, `ComputedStats`, gọi toàn bộ nhóm hàm `debug*` trong `GameViewModel`.
- **Từ khóa tìm kiếm nhanh:** `DebugTestDialog`, `DebugNumberField`, `DebugSectionBlock`, `DebugActionButton`, `DebugSelectorChip`, `debug_test_dialog`, `debug_reset_all_data_button`

---

### Nhóm C: Game Logic / State (Mô hình, Công thức, Catalog & ViewModel)

#### 1. StateFlow & Vòng lặp game trung tâm
- **Đường dẫn file:** `app/src/main/java/com/example/viewmodel/GameViewModel.kt`
- **Vai trò chính:** Bộ não điều phối toàn bộ trò chơi (kế thừa `AndroidViewModel`). Vận hành game loop mỗi `100ms` (`startGameLoop` -> `advanceTick`), tự động lưu mỗi `15s` vào Room (`SLOT_AUTOSAVE`), quản lý toàn bộ tương tác người chơi (vận kình, nghỉ ngơi, nấu ăn, đột phá, treo/nâng cấp Đài, rèn/dung hợp trang bị, trồng trọt 9 ô & Quy Nhất, làm thuê 5 nghề, võ quán/tông môn, mua bán ở 8 công trình, OTA update và debug).
- **State & Dữ liệu sử dụng:** Nắm giữ `_state: MutableStateFlow<GameState>`, tự suy dẫn `computedStats: StateFlow<ComputedStats>` (qua `GameFormulas.computeStats`), `saveSnapshots` từ `GameRepository`, `updateUiState` từ `AppUpdateManager`, và các UI state (`selectedTab`, `activeTownBuilding`, các dialog `StateFlow`, `toast`, `floatingGains`).
- **Từ khóa tìm kiếm nhanh:** `GameViewModel`, `FloatingGain`, `startGameLoop`, `advanceTick`, `confirmBreakthrough`, `mountManualOnPedestal`, `enhanceEquipment`, `fuseEquipment`, `unifyNinePlots`, `practiceMartialHall`, `buyMartialArt`, `debugAdvanceTime`

#### 2. Cấu trúc dữ liệu cốt lõi
- **Đường dẫn file:** `app/src/main/java/com/example/model/GameModels.kt`
- **Vai trò chính:** Định nghĩa toàn bộ immutable models, enum và hằng cấu trúc của game: `BottomTab`, `MajorRealm` (7 cảnh giới từ Phàm Trần đến Tiên Thiên), `SubRealm` (Trọng 1–10), `RealmRegistry`, `ItemRarity` (1–10 Phẩm), `StatBlock`, `MartialArtDef`, `OwnedMartialArt`, `MartialSetDef`, `EquipmentSlot` (7 vị trí), `EquipmentDef`, `EquipmentSetDef`, `FarmPlot`, `TownBuilding` (8 địa điểm), `VillageJobDef`, `ProfessionProgress`, `BusinessDef`, `ComputedStats`, `BreakthroughPreview` và gốc state `GameState` (cùng factory `GameState.newGame()`, `defaultFarmPlots()`).
- **State & Dữ liệu sử dụng:** Là file định nghĩa schema dữ liệu trung tâm được toàn bộ `model/`, `data/`, `viewmodel/` và `ui/` import.
- **Từ khóa tìm kiếm nhanh:** `GameState`, `ComputedStats`, `MajorRealm`, `SubRealm`, `RealmRegistry`, `ItemRarity`, `StatBlock`, `EquipmentSlot`, `MartialArtDef`, `FarmPlot`, `TownBuilding`, `BreakthroughPreview`, `defaultFarmPlots`

#### 3. Từ điển nội dung tĩnh (Catalog)
- **Đường dẫn file:** `app/src/main/java/com/example/model/GameCatalog.kt`
- **Vai trò chính:** Kho dữ liệu cân bằng và danh mục toàn bộ vật phẩm trong game (`object GameCatalog`): các hằng số tốc độ/chi phí/số ngày, 10 cấp Võ Quán (`sectRanks`), 3 bảo vật Khai Mạch (`khaiMachItems`), 10 cấp Tiểu Viện (`estateLevels`), 10 cấp Đài Treo (`pedestalLevels`), Công Pháp Bản Mệnh 10 tầng (`coreMartialDefForTier`, `coreMartialEvolutionReqs`), 10 tầng Tàng Thư Các (`libraryFloors`), yêu cầu Thập Tuyệt (`thapTuyetRequirements`), nguyên liệu & công thức nấu ăn (`cookingIngredients`, `cookingRecipes`), phân bón (`fertilizers`), toàn bộ Bí Tịch (`martialArts`), Bộ Võ Học (`martialSets`), Đan Dược (`consumables`), Phôi/Khoáng (`equipmentMaterials`), Bộ & Món Trang Bị (`equipmentSets`, `equipments`, `shopEquipments`), Thực Phẩm (`foods`), Hạt Giống (`seeds`), 5 Nghề Làm Thuê (`villageJobs`), Sản Nghiệp (`businesses`), cùng các hàm tra cứu `*ById`.
- **State & Dữ liệu sử dụng:** Chỉ đọc từ `GameModels.kt` và `Color.kt`; cung cấp dữ liệu gốc cho `GameFormulas`, `GameViewModel`, `GameStateSerializer` và mọi màn hình shop/kho.
- **Từ khóa tìm kiếm nhanh:** `object GameCatalog`, `martialArts`, `martialSets`, `equipments`, `equipmentSets`, `equipmentMaterials`, `consumables`, `foods`, `seeds`, `villageJobs`, `businesses`, `sectRanks`, `thapTuyetRequirements`, `coreMartialEvolutionReqs`

#### 4. Bộ máy tính toán & quy tắc game
- **Đường dẫn file:** `app/src/main/java/com/example/model/GameFormulas.kt`
- **Vai trò chính:** Chứa toàn bộ công thức thuần (pure functions, dễ unit test) của `object GameFormulas`: quy đổi & định dạng tiền tệ hệ `1.000` (`splitCurrency`, `formatCurrencyCompact`), lịch ngày/tháng/năm & Thọ nguyên (`calendarInfo`, `maxLifespanElapsedDays`), kiểm tra Khai Mạch & chuyển hóa tinh chất/Khí Huyết (`applyNutritionEssence`, `convertQiBloodToInternalForce`), tính 10 tầng Thuần Thục (`masteryStage`, `computePermanentMastery`), tiến trình Đài Treo (`advancePedestal`), tiến hóa Bản Mệnh (`coreMartialUpgradePreview`), Cường Hóa/Dung Hợp trang bị (`enhanceEquipmentPreview`, `fuseEquipmentPreview`), tổng hợp toàn bộ chỉ số (`computeStats`), Độ No/đói/hồi phục (`advanceSatietyAndStarvation`, `effectiveActivitySeconds`), sản lượng Linh Điền & Quy Nhất (`effectivePlotSpeedMultiplier`, `calculateFarmHarvestQty`), sản lượng Chu Thiên (`calculateCycleYield`), kiểm tra & thực thi Đột Phá thường / Thập Tuyệt (`breakthroughPreview`, `thapTuyetBreakthroughPreview`, `executeBreakthrough`) và tiến hóa nghề (`applyProfessionCompletion`).
- **State & Dữ liệu sử dụng:** Đọc `GameState` + `GameCatalog`, trả về `ComputedStats`, `BreakthroughPreview`, `PedestalTickResult` hoặc `GameState` mới.
- **Từ khóa tìm kiếm nhanh:** `object GameFormulas`, `computeStats`, `advancePedestal`, `breakthroughPreview`, `thapTuyetBreakthroughPreview`, `executeBreakthrough`, `calculateCycleYield`, `enhanceEquipmentPreview`, `fuseEquipmentPreview`, `applyProfessionCompletion`, `advanceSatietyAndStarvation`

---

### Nhóm D: Data / Config (Lưu trữ Room, Serialization & Cấu hình dự án)

#### 1. Tầng Lưu trữ dữ liệu (Room + JSON)
- **Đường dẫn file:** `app/src/main/java/com/example/data/AppDatabase.kt`
- **Vai trò chính:** Định nghĩa Room Database (`AppDatabase`, version 1) với bảng `GameSaveEntity` và singleton thread-safe `getInstance(context)` tạo file DB `"cuu_tieu_thap_tuyet.db"`.
- **State & Dữ liệu sử dụng:** Cung cấp `gameSaveDao(): GameSaveDao` cho `GameRepository`.
- **Từ khóa tìm kiếm nhanh:** `AppDatabase`, `getInstance`, `cuu_tieu_thap_tuyet.db`

- **Đường dẫn file:** `app/src/main/java/com/example/data/GameSaveEntity.kt`
- **Vai trò chính:** Định nghĩa bảng SQLite `game_saves` lưu từng slot save (`slot`, `characterName`, `realmSummary`, `stateJson`, `updatedAtMillis`).
- **State & Dữ liệu sử dụng:** Entity cho `GameSaveDao` và `AppDatabase`.
- **Từ khóa tìm kiếm nhanh:** `GameSaveEntity`, `game_saves`, `stateJson`

- **Đường dẫn file:** `app/src/main/java/com/example/data/GameSaveDao.kt`
- **Vai trò chính:** Giao diện truy vấn Room (`@Dao`): quan sát danh sách save realtime (`Flow<List<GameSaveEntity>>`), đọc theo slot, `upsert`, xóa 1 slot hoặc xóa sạch toàn bộ save.
- **State & Dữ liệu sử dụng:** Thao tác trên `GameSaveEntity`.
- **Từ khóa tìm kiếm nhanh:** `GameSaveDao`, `observeAllSaves`, `getSaveBySlot`, `upsertSave`, `clearAllSaves`

- **Đường dẫn file:** `app/src/main/java/com/example/data/GameStateSerializer.kt`
- **Vai trò chính:** Chuyển đổi hai chiều `GameState <-> JSON` bằng `org.json` (`SCHEMA_VERSION = 9`). Đảm bảo tương thích ngược & tự động migrate dữ liệu cũ (từ v2..v8, gồm chuyển `nineSlots` sang `pedestalHungManualIds`, chuẩn hóa `ownedEquipmentIds`, `plots`, `professions`).
- **State & Dữ liệu sử dụng:** Đọc/ghi toàn bộ trường của `GameState`, tham chiếu `GameCatalog` để lọc/chuẩn hóa ID hợp lệ.
- **Từ khóa tìm kiếm nhanh:** `GameStateSerializer`, `SCHEMA_VERSION`, `toJson`, `fromJson`

- **Đường dẫn file:** `app/src/main/java/com/example/data/GameRepository.kt`
- **Vai trò chính:** Cầu nối giữa `GameSaveDao`, `GameStateSerializer` và `GameViewModel`. Quản lý 2 slot chính (`autosave`, `manual`), phát `saveSnapshots: Flow<List<GameSnapshotInfo>>`, và thực thi logic **tính bù tiến trình offline** (`applyOfflineCatchup`, tối đa 7 ngày) bao gồm: sinh trưởng/tưới/phân bón 9 ô Linh Điền, thu nhập Sản Nghiệp, bổng lộc/học phí Võ Quán, làm thuê/khảo hạch đang chạy, Đài Treo Bí Tịch, Độ No & giới hạn Thọ nguyên.
- **State & Dữ liệu sử dụng:** Gọi `GameSaveDao`, `GameStateSerializer`, `GameFormulas`, `GameCatalog`.
- **Từ khóa tìm kiếm nhanh:** `GameRepository`, `SLOT_AUTOSAVE`, `SLOT_MANUAL`, `applyOfflineCatchup`, `MAX_OFFLINE_CATCHUP_SEC`, `saveGame`, `loadGame`, `clearAll`

#### 2. Cấu hình Gradle, Manifest, Tài nguyên & CI/CD
- **Đường dẫn file:** `build.gradle.kts`
- **Vai trò chính:** Khai báo plugins cấp root (Android Application, Kotlin Compose, KSP, Secrets Gradle Plugin, Google Services) với `apply false`.
- **State & Dữ liệu sử dụng:** Tham chiếu alias từ `gradle/libs.versions.toml`.
- **Từ khóa tìm kiếm nhanh:** `plugins`, `libs.plugins`

- **Đường dẫn file:** `settings.gradle.kts`
- **Vai trò chính:** Khai báo `pluginManagement`, `dependencyResolutionManagement` (`google()`, `mavenCentral()`), `rootProject.name = "CuuTieuThapTuyet"` và `include(":app")`.
- **State & Dữ liệu sử dụng:** Cấu trúc module Gradle.
- **Từ khóa tìm kiếm nhanh:** `rootProject.name`, `include(":app")`

- **Đường dẫn file:** `gradle/libs.versions.toml`
- **Vai trò chính:** Version Catalog tập trung phiên bản AGP (`9.1.1`), Kotlin (`2.4.21`), Compose BOM, Room (`2.7.0`), KSP (`2.3.14`), Coroutines, Robolectric, Secrets Plugin.
- **State & Dữ liệu sử dụng:** Được `build.gradle.kts` và `app/build.gradle.kts` gọi qua `libs.*`.
- **Từ khóa tìm kiếm nhanh:** `[versions]`, `[libraries]`, `[plugins]`

- **Đường dẫn file:** `app/build.gradle.kts`
- **Vai trò chính:** Cấu hình build ứng dụng (`namespace = "com.example"`, `applicationId = "com.aistudio.cuutieuthaptuyet.vjqkzm"`, `compileSdk = 36`, `minSdk = 24`, `targetSdk = 36`), inject `BuildConfig.BUILD_TIME_MILLIS`, cấu hình `signingConfigs`, `secrets` (`.env` / `.env.example`) và `dependencies` (Compose M3, Material Icons Extended, Lifecycle ViewModel Compose, Room + KSP, Robolectric/JUnit).
- **State & Dữ liệu sử dụng:** Sinh lớp `BuildConfig` dùng trong `AppUpdateManager` và `SettingsAndGuideDialogs`.
- **Từ khóa tìm kiếm nhanh:** `applicationId`, `BUILD_TIME_MILLIS`, `signingConfigs`, `secrets`, `dependencies`

- **Đường dẫn file:** `app/src/main/AndroidManifest.xml`
- **Vai trò chính:** Khai báo quyền `INTERNET` (tải update GitHub), `REQUEST_INSTALL_PACKAGES` (cài APK update), launcher activity `.MainActivity`, icon adaptive và `FileProvider` (`${applicationId}.fileprovider`).
- **State & Dữ liệu sử dụng:** Trỏ tới `@xml/file_paths`, `@string/app_name`, `@style/Theme.MyApplication`.
- **Từ khóa tìm kiếm nhanh:** `REQUEST_INSTALL_PACKAGES`, `FileProvider`, `MainActivity`

- **Đường dẫn file:** `app/src/main/res/xml/file_paths.xml`
- **Vai trò chính:** Cấp quyền chia sẻ URI thư mục `updates/` trong `cacheDir` và `filesDir` cho `FileProvider` khi gọi trình cài đặt APK Android.
- **State & Dữ liệu sử dụng:** Dùng bởi `AndroidManifest.xml` và `AppUpdateManager.kt`.
- **Từ khóa tìm kiếm nhanh:** `apk_updates_cache`, `apk_updates_files`

- **Đường dẫn file:** `app/src/main/res/values/strings.xml`
- **Vai trò chính:** Chứa tên app (`Cửu Tiêu Thập Tuyệt`), tên mặc định nhân vật (`Lâm Thanh Vân`), nhãn 5 tab, tên tài nguyên cảnh giới, nhãn nút hành động và `contentDescription` cho Accessibility.
- **State & Dữ liệu sử dụng:** Truy cập qua `stringResource(R.string.*)` trong Compose và Manifest.
- **Từ khóa tìm kiếm nhanh:** `app_name`, `default_character_name`, `tab_martial`, `tab_town`

- **Đường dẫn file:** `.env.example`, `metadata.json`, `.github/workflows/build-apk.yml`
- **Vai trò chính:** `.env.example` làm file mặc định cho Secrets Gradle Plugin; `metadata.json` đồng bộ tên/mô tả applet trên AI Studio; `build-apk.yml` tự động build Debug APK và đẩy lên GitHub Release tag `latest` mỗi khi push lên nhánh `main`.
- **State & Dữ liệu sử dụng:** `AppUpdateManager` tải APK đúng từ release `latest` mà `build-apk.yml` phát hành.
- **Từ khóa tìm kiếm nhanh:** `TranLamSung/Cuu_Tieu_Thap_Tuyet`, `tag_name: latest`, `app-debug.apk`

---

### Nhóm E: Utils / Services & Tests (Dịch vụ cập nhật & Kiểm thử)

- **Đường dẫn file:** `app/src/main/java/com/example/update/AppUpdateManager.kt`
- **Vai trò chính:** Dịch vụ tự cập nhật OTA trong app: gọi GitHub Releases API (`releases/tags/latest`), phân tích JSON lấy asset `.apk`, kích thước, timestamp (`parseReleaseJson`), so sánh mốc thời gian build (`BuildConfig.BUILD_TIME_MILLIS` + `SharedPreferences`) bằng `isRemoteNewerThanInstalled`, tải APK theo stream có báo `%` tiến trình vào `cacheDir/updates`, và kích hoạt `Intent.ACTION_VIEW` cài đặt qua `FileProvider` (xử lý quyền `canRequestPackageInstalls()`). Kèm formatter ngày giờ & dung lượng MB.
- **State & Dữ liệu sử dụng:** Được `GameViewModel` gọi qua `checkForAppUpdate()`, `downloadAndInstallUpdate()`, `retryInstallDownloadedApk()`, xuất `AppUpdateUiState`.
- **Từ khóa tìm kiếm nhanh:** `AppUpdateManager`, `GitHubReleaseInfo`, `AppUpdateUiState`, `AppUpdateStatus`, `parseReleaseJson`, `isRemoteNewerThanInstalled`, `downloadApk`, `installDownloadedApk`, `formatLocalDateTime`, `formatFileSizeMb`

- **Đường dẫn file:** `app/src/test/java/com/example/GameFormulasTest.kt`
- **Vai trò chính:** Bộ Unit Test toàn diện kiểm chứng cân bằng và logic game: tiền tệ hệ 1.000, 7 cảnh giới, 2 chặng Phàm Trần & Khai Mạch, Thập Tuyệt, Viên Mãn & Bộ Võ Học, 2/4/6/7 món trang bị + Cường Hóa/Dung Hợp, 9 ô Linh Điền & Quy Nhất, 10 cấp Võ Quán, 5 nghề làm thuê & tiến hóa, Đài Treo, và Offline Catch-up.
- **State & Dữ liệu sử dụng:** Kiểm thử trực tiếp `GameCatalog`, `GameFormulas`, `GameRepository.applyOfflineCatchup`, `GameState`.
- **Từ khóa tìm kiếm nhanh:** `GameFormulasTest`, `thapTuyetBreakthrough`, `offlineCatchup`, `pedestalAutoHanging`

- **Đường dẫn file:** `app/src/test/java/com/example/GameStateSerializerTest.kt`
- **Vai trò chính:** Kiểm thử vòng đời `toJson`/`fromJson` của `GameStateSerializer` và kiểm tra migration dữ liệu save từ schema v2/v5/v7 cũ lên v9 hiện tại.
- **State & Dữ liệu sử dụng:** `GameStateSerializer`, `GameState`.
- **Từ khóa tìm kiếm nhanh:** `GameStateSerializerTest`, `migratesLegacyV2AndRoundTripsV5`, `migratesLegacyV7NineSlotsToV8PedestalHungManuals`

- **Đường dẫn file:** `app/src/test/java/com/example/AppUpdateManagerTest.kt`
- **Vai trò chính:** Kiểm thử Robolectric cho `AppUpdateManager`: parse JSON GitHub Release, logic so sánh bản mới với `SharedPreferences` và kiểm tra `FileProvider` resolve URI APK cache không lỗi.
- **State & Dữ liệu sử dụng:** `AppUpdateManager`, `FileProvider`.
- **Từ khóa tìm kiếm nhanh:** `AppUpdateManagerTest`, `parseReleaseJson`, `isRemoteNewerThanInstalled`

- **Đường dẫn file:** `app/src/test/java/com/example/ExampleRobolectricTest.kt`, `app/src/test/java/com/example/ExampleUnitTest.kt`
- **Vai trò chính:** Test mẫu kiểm tra đọc resource Android qua Robolectric và JUnit cơ bản.
- **Từ khóa tìm kiếm nhanh:** `ExampleRobolectricTest`, `ExampleUnitTest`

---

## 3. Luồng phụ thuộc (Dependency Flow)

Khi cần sửa một màn hình hoặc tính năng trên VS Code, hãy mở các file theo đúng thứ tự từ **Model / Logic → ViewModel → UI**:

### 1. Sửa Tab Tiểu Viện (Vận Kình, Nghỉ Ngơi, Bếp Lửa, Nâng Cấp Viện, Đột Phá)
1. `model/GameModels.kt` & `model/GameCatalog.kt` *(nếu đổi thông số công thức nấu ăn, cấp Tiểu Viện, điều kiện đột phá / Thập Tuyệt)*
2. `model/GameFormulas.kt` *(`calculateCycleYield`, `breakthroughPreview`, `thapTuyetBreakthroughPreview`, `executeBreakthrough`, `estateUpgradeCheck`)*
3. `viewmodel/GameViewModel.kt` *(tick vận kình trong `advanceTick`, `toggleBedRest`, `toggleMeditationMat`, `cookRecipe`, `upgradeEstate`, `confirmBreakthrough`)*
4. `ui/screens/HomeScreen.kt` & `ui/screens/HomeDialogs.kt`
5. `ui/components/JadeComponents.kt` *(nếu sửa `BreakthroughDialog`)*

### 2. Sửa Tab Tàng Kinh (Công Pháp Bản Mệnh, Đài Treo, Bộ Võ Học)
1. `model/GameModels.kt` & `model/GameCatalog.kt` *(`martialArts`, `martialSets`, `pedestalLevels`, `coreMartialEvolutionReqs`)*
2. `model/GameFormulas.kt` *(`advancePedestal`, `masteryStage`, `computePermanentMastery`, `coreMartialUpgradePreview`, `pedestalUpgradeCheck`)*
3. `viewmodel/GameViewModel.kt` *(`mountManualOnPedestal`, `unmountManualFromPedestal`, `depositPedestalFund`, `withdrawPedestalFund`, `upgradePedestal`, `upgradeCoreMartialArt`)*
4. `ui/screens/MartialArtsScreen.kt` & `ui/screens/MartialArtsDialogs.kt`

### 3. Sửa Tab Căn Cốt (Ngũ Đại Căn Cốt, Trang Bị, Cường Hóa, Dung Hợp, Hành Trang)
1. `model/GameCatalog.kt` *(`equipments`, `equipmentSets`, `equipmentMaterials`, `consumables`, `foods`)*
2. `model/GameFormulas.kt` *(`computeStats`, `enhanceEquipmentPreview`, `fuseEquipmentPreview`, `effectiveEquipmentStatBonus`)*
3. `viewmodel/GameViewModel.kt` *(`equipOrUnequipItem`, `enhanceEquipment`, `fuseEquipment`, `useConsumable`, `useFood`)*
4. `ui/screens/StatsScreen.kt` & `ui/screens/StatsDialogs.kt`
5. `ui/components/AncientWuxiaArt.kt` *(nếu sửa `EquipmentSlotSilhouetteIcon`)*

### 4. Sửa Tab Linh Điền (9 Ô Đất, Phân Bón, Cửu Điền Quy Nhất, Kho)
1. `model/GameCatalog.kt` *(`seeds`, `fertilizers`, `plotUnlockCosts`, `soilUpgradeCost`)*
2. `model/GameFormulas.kt` *(`canUnifyNinePlots`, `effectivePlotSpeedMultiplier`, `calculateFarmHarvestQty`)*
3. `viewmodel/GameViewModel.kt` *(tick cây trồng trong `advanceTick`, `unlockPlot`, `upgradeSoil`, `unifyNinePlots`, `plantSeed`, `waterPlot`, `fertilizePlot`, `harvestPlot`, `consumeHerbCrop`)*
4. `ui/screens/FarmScreen.kt` & `ui/screens/FarmDialogs.kt`

### 5. Sửa Tab Địa Đồ & Các Công Trình Thành Trấn (Võ Quán, Shop, Làm Thuê, Sản Nghiệp)
1. `model/GameModels.kt` (`TownBuilding`) & `model/GameCatalog.kt` *(`sectRanks`, `khaiMachItems`, `libraryFloors`, `villageJobs`, `businesses`)*
2. `model/GameFormulas.kt` *(`canJoinMartialHall`, `canActivateKhaiMach`, `voQuanTrainingBuff`, `applyProfessionCompletion`)*
3. `viewmodel/GameViewModel.kt` *(`joinMartialHall`, `practiceMartialHall`, `completeKhaiMach`, `buy*`, `sell*`, `startVillageJob`, `evolveVillageProfession`, `buyOrUpgradeBusiness`, `collectBusinessIncome`)*
4. `ui/screens/AncientMapView.kt` *(nếu đổi vị trí/marker/hình vẽ trên bản đồ)*
5. `ui/screens/TownScreen.kt` & `ui/screens/TownShopsContent.kt`

### 6. Thêm dữ liệu mới hoặc thêm trường vào `GameState`
1. `model/GameModels.kt` *(thêm field vào `GameState` nếu cần lưu trữ mới)*
2. `model/GameCatalog.kt` *(khai báo item mới vào catalog tương ứng)*
3. `data/GameStateSerializer.kt` *(cập nhật `toJson` & `fromJson` + tăng `SCHEMA_VERSION` nếu thêm trường vào `GameState`)*
4. `data/GameRepository.kt` *(cập nhật `applyOfflineCatchup` nếu tính năng chạy theo thời gian offline)*
5. `app/src/test/java/com/example/GameStateSerializerTest.kt` & `GameFormulasTest.kt` *(bổ sung test kiểm tra tương thích ngược)*

### 7. Sửa Header, Bottom Nav, Theme, Dialog Toàn Cục hoặc Cơ Chế Auto-Update
- **Header / Bottom Nav / Toast:** `MainActivity.kt` → `ui/components/JadeHeaderAndNav.kt` → `ui/theme/Color.kt` & `Theme.kt`
- **Cài đặt / Võ Đạo Chí / Debug Panel:** `MainActivity.kt` → `ui/components/SettingsAndGuideDialogs.kt` / `DebugTestDialog.kt` → `viewmodel/GameViewModel.kt`
- **Kiểm tra & Tải cập nhật GitHub Release:** `.github/workflows/build-apk.yml` → `app/build.gradle.kts` (`BUILD_TIME_MILLIS`) → `app/src/main/AndroidManifest.xml` & `res/xml/file_paths.xml` → `update/AppUpdateManager.kt` → `ui/components/AppUpdateDialog.kt` → `viewmodel/GameViewModel.kt`
