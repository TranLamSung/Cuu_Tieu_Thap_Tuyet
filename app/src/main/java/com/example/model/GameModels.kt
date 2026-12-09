package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.InternalForceEnd
import com.example.ui.theme.InternalForceStart
import com.example.ui.theme.QiBloodEnd
import com.example.ui.theme.QiBloodStart
import com.example.ui.theme.RarityDia
import com.example.ui.theme.RarityHuyen
import com.example.ui.theme.RarityLinh
import com.example.ui.theme.RarityPham
import com.example.ui.theme.RarityThien
import com.example.ui.theme.ResourceLockedColor
import com.example.ui.theme.TransformForceEnd
import com.example.ui.theme.TransformForceStart
import com.example.ui.theme.TrueQiEnd
import com.example.ui.theme.TrueQiStart

enum class BottomTab(val title: String, val testTag: String) {
    MARTIAL("Tàng Kinh", "tab_martial"),
    STATS("Căn Cốt", "tab_stats"),
    HOME("Tiểu Viện", "tab_home"),
    FARM("Linh Điền", "tab_farm"),
    TOWN("Địa Đồ", "tab_town")
}

enum class RealmResourceType(
    val displayName: String,
    val startColor: Color,
    val endColor: Color
) {
    LOCKED("Đang Khóa", ResourceLockedColor, ResourceLockedColor),
    QI_BLOOD("Khí Huyết", QiBloodStart, QiBloodEnd),
    INTERNAL_FORCE("Nội Kình", InternalForceStart, InternalForceEnd),
    TRANSFORM_FORCE("Hóa Kình", TransformForceStart, TransformForceEnd),
    TRUE_QI("Chân Khí", TrueQiStart, TrueQiEnd)
}

enum class MajorRealm(
    val order: Int,
    val displayName: String,
    val resourceType: RealmResourceType,
    val baseStatCap: Int,
    val lifespanYears: Int,
    val baseMaxHp: Double,
    val baseMaxStamina: Double,
    val hasSubRealms: Boolean,
    val shortLore: String
) {
    PHAM_NHAN(
        order = 0,
        displayName = "Phàm Nhân",
        resourceType = RealmResourceType.QI_BLOOD,
        baseStatCap = 10,
        lifespanYears = 80,
        baseMaxHp = 100.0,
        baseMaxStamina = 100.0,
        hasSubRealms = false,
        shortLore = "Rèn gân cốt, tích tụ Khí Huyết mở lối vào võ đạo."
    ),
    MINH_KINH(
        order = 1,
        displayName = "Minh Kình",
        resourceType = RealmResourceType.INTERNAL_FORCE,
        baseStatCap = 30,
        lifespanYears = 100,
        baseMaxHp = 220.0,
        baseMaxStamina = 160.0,
        hasSubRealms = true,
        shortLore = "Kình lực hiển lộ ngoài da, quyền cước sinh phong."
    ),
    AM_KINH(
        order = 2,
        displayName = "Ám Kình",
        resourceType = RealmResourceType.INTERNAL_FORCE,
        baseStatCap = 60,
        lifespanYears = 130,
        baseMaxHp = 420.0,
        baseMaxStamina = 240.0,
        hasSubRealms = true,
        shortLore = "Nội kình ẩn tàng, đánh xuyên cốt tủy không lộ dấu."
    ),
    TONG_SU(
        order = 3,
        displayName = "Tông Sư",
        resourceType = RealmResourceType.TRANSFORM_FORCE,
        baseStatCap = 100,
        lifespanYears = 180,
        baseMaxHp = 780.0,
        baseMaxStamina = 360.0,
        hasSubRealms = true,
        shortLore = "Hóa kình tùy tâm, nhất cử nhất động hợp tự nhiên."
    ),
    DAI_TONG_SU(
        order = 4,
        displayName = "Đại Tông Sư",
        resourceType = RealmResourceType.TRANSFORM_FORCE,
        baseStatCap = 150,
        lifespanYears = 260,
        baseMaxHp = 1400.0,
        baseMaxStamina = 520.0,
        hasSubRealms = true,
        shortLore = "Võ đạo đại thành, khai tông lập phái chấn thiên hạ."
    ),
    HAU_THIEN(
        order = 5,
        displayName = "Hậu Thiên",
        resourceType = RealmResourceType.TRUE_QI,
        baseStatCap = 220,
        lifespanYears = 400,
        baseMaxHp = 2600.0,
        baseMaxStamina = 760.0,
        hasSubRealms = true,
        shortLore = "Luyện kình hóa khí, đan điền sinh xuất Chân Khí."
    ),
    TIEN_THIEN(
        order = 6,
        displayName = "Tiên Thiên",
        resourceType = RealmResourceType.TRUE_QI,
        baseStatCap = 320,
        lifespanYears = 800,
        baseMaxHp = 5000.0,
        baseMaxStamina = 1100.0,
        hasSubRealms = true,
        shortLore = "Phản phác quy chân — Đỉnh cao Cửu Tiêu Võ Đạo."
    );

    fun next(): MajorRealm? = entries.getOrNull(order + 1)
}

enum class SubRealm(val order: Int, val displayName: String) {
    SO_KY(0, "Sơ kỳ"),
    TRUNG_KY(1, "Trung kỳ"),
    HAU_KY(2, "Hậu kỳ"),
    VIEN_MAN(3, "Viên mãn");

    fun next(): SubRealm? = entries.getOrNull(order + 1)
}

enum class ItemRarity(
    val displayName: String,
    val color: Color,
    val multiplier: Double,
    val masteryXpScale: Double
) {
    PHAM("Phàm Phẩm", RarityPham, 1.0, 1.0),
    LINH("Linh Phẩm", RarityLinh, 1.8, 1.35),
    HUYEN("Huyền Phẩm", RarityHuyen, 3.2, 1.8),
    DIA("Địa Phẩm", RarityDia, 6.0, 2.5),
    THIEN("Thiên Phẩm", RarityThien, 11.5, 3.5)
}

enum class MartialType(val displayName: String) {
    CONG_PHAP("Công Pháp"),
    VO_KY("Võ Kỹ")
}

enum class MartialGrade(
    val displayName: String,
    val color: Color,
    val maxRealm: MajorRealm
) {
    PHAM_HA("Phàm Phẩm Hạ", RarityPham, MajorRealm.PHAM_NHAN),
    PHAM_TRUNG("Phàm Phẩm Trung", RarityPham, MajorRealm.MINH_KINH),
    PHAM_THUONG("Phàm Phẩm Thượng", RarityPham, MajorRealm.MINH_KINH),
    HOANG("Hoàng Phẩm", Color(0xFFB45309), MajorRealm.AM_KINH),
    HUYEN("Huyền Phẩm", RarityHuyen, MajorRealm.TONG_SU),
    DIA("Địa Phẩm", RarityDia, MajorRealm.HAU_THIEN),
    THIEN("Thiên Phẩm", RarityThien, MajorRealm.TIEN_THIEN)
}

data class StatBlock(
    val strength: Int = 0,     // Sức Mạnh
    val vitality: Int = 0,     // Thể Chất
    val agility: Int = 0,      // Thân Pháp
    val spirit: Int = 0,       // Tinh Thần
    val comprehension: Int = 0 // Ngộ Tính
) {
    operator fun plus(other: StatBlock) = StatBlock(
        strength = strength + other.strength,
        vitality = vitality + other.vitality,
        agility = agility + other.agility,
        spirit = spirit + other.spirit,
        comprehension = comprehension + other.comprehension
    )
}

data class MartialArtDef(
    val id: String,
    val name: String,
    val type: MartialType,
    val rarity: ItemRarity,
    val priceCopper: Long,
    val minRealm: MajorRealm,
    val baseCycleYield: Double,
    val statBonus: StatBlock,
    val hpRegenBonus: Double = 0.0,
    val staminaRegenBonus: Double = 0.0,
    val description: String,
    val isSectStarter: Boolean = false,
    val grade: MartialGrade = when (rarity) {
        ItemRarity.PHAM -> MartialGrade.PHAM_TRUNG
        ItemRarity.LINH -> MartialGrade.HOANG
        ItemRarity.HUYEN -> MartialGrade.HUYEN
        ItemRarity.DIA -> MartialGrade.DIA
        ItemRarity.THIEN -> MartialGrade.THIEN
    }
)

data class OwnedMartialArt(
    val id: String,
    val masteryXp: Double = 0.0
)

data class MartialSetDef(
    val id: String,
    val name: String,
    val martialArtIds: List<String>,
    val statBonus: StatBlock = StatBlock(),
    val hpRegenBonus: Double = 0.0,
    val staminaRegenBonus: Double = 0.0,
    val cultivationSpeedBonusPct: Double = 0.0,
    val maxHpBonusPct: Double = 0.0,
    val maxStaminaBonusPct: Double = 0.0,
    val effectSummary: String
)

data class PermanentMasterySummary(
    val masteredArtIds: Set<String> = emptySet(),
    val completedSetIds: Set<String> = emptySet(),
    val statBonus: StatBlock = StatBlock(),
    val hpRegenBonus: Double = 0.0,
    val staminaRegenBonus: Double = 0.0,
    val cultivationSpeedBonusPct: Double = 0.0,
    val maxHpBonusPct: Double = 0.0,
    val maxStaminaBonusPct: Double = 0.0
)

enum class EquipmentSlot(val displayName: String, val classicalName: String) {
    WEAPON("Vũ Khí", "Binh Khí"),
    HELMET("Mũ", "Quan Mão"),
    ARMOR("Áo", "Y Phục"),
    PANTS("Quần", "Hạ Y"),
    BOOTS("Hài", "Tý Lý"),
    ACCESSORY("Ngọc Bội", "Phối Sức")
}

data class EquipmentDef(
    val id: String,
    val name: String,
    val slot: EquipmentSlot,
    val rarity: ItemRarity,
    val priceCopper: Long,
    val minRealm: MajorRealm,
    val statBonus: StatBlock,
    val maxHpBonus: Double = 0.0,
    val maxStaminaBonus: Double = 0.0,
    val hpRegenBonus: Double = 0.0,
    val staminaRegenBonus: Double = 0.0,
    val description: String,
    val setId: String? = null
)

data class EquipmentSetTier(
    val requiredCount: Int,
    val statBonus: StatBlock = StatBlock(),
    val maxHpBonus: Double = 0.0,
    val maxStaminaBonus: Double = 0.0,
    val hpRegenBonus: Double = 0.0,
    val staminaRegenBonus: Double = 0.0,
    val description: String
)

data class EquipmentSetDef(
    val id: String,
    val name: String,
    val tiers: List<EquipmentSetTier>
)

data class ActiveEquipmentSetInfo(
    val setDef: EquipmentSetDef,
    val equippedCount: Int,
    val totalPieces: Int = 6
)

data class RegenBreakdown(
    val base: Double = 0.0,
    val fromMartialActive: Double = 0.0,
    val fromMartialPermanent: Double = 0.0,
    val fromEquipment: Double = 0.0,
    val fromEquipmentSet: Double = 0.0,
    val fromRealm: Double = 0.0
) {
    val total: Double
        get() = base + fromMartialActive + fromMartialPermanent + fromEquipment + fromEquipmentSet + fromRealm
}

data class ConsumableDef(
    val id: String,
    val name: String,
    val rarity: ItemRarity,
    val priceCopper: Long,
    val targetResource: RealmResourceType? = null,
    val resourceGain: Double = 0.0,
    val hpRestore: Double = 0.0,
    val staminaRestore: Double = 0.0,
    val statTemperAll: Int = 0,
    val masteryXpBoost: Double = 0.0,
    val description: String,
    val minRealm: MajorRealm = MajorRealm.PHAM_NHAN,
    val isPreciousMeat: Boolean = false
)

data class SectRankDef(
    val rank: Int,
    val title: String,
    val requiredContribution: Double,
    val monthlyTuitionCopper: Long,
    val monthlyStipendCopper: Long = 0L,
    val rewardConsumableIds: List<Pair<String, Int>> = emptyList(),
    val summaryNote: String = ""
)

data class FoodDef(
    val id: String,
    val name: String,
    val priceCopper: Long,
    val hpRestore: Double,
    val staminaRestore: Double,
    val description: String,
    val minRealm: MajorRealm = MajorRealm.PHAM_NHAN,
    val qiBloodGain: Double = 0.0
)

data class SeedDef(
    val id: String,
    val name: String,
    val cropId: String,
    val cropName: String,
    val requiredSoilLevel: Int,
    val rarity: ItemRarity,
    val seedPriceCopper: Long,
    val cropSellCopper: Long,
    val growSeconds: Double,
    val yieldMin: Int,
    val yieldMax: Int,
    val qiBloodEatGain: Double = 0.0,
    val isHerb: Boolean = false,
    val hpRestore: Double = 0.0,
    val staminaRestore: Double = 0.0,
    val statBoost: StatBlock = StatBlock(),
    val restoreFullVitals: Boolean = false
)

data class FarmPlot(
    val index: Int,
    val unlocked: Boolean,
    val soilLevel: Int = 1,
    val plantedSeedId: String? = null,
    val elapsedSeconds: Double = 0.0
)

data class VillageJobDef(
    val id: String,
    val name: String,
    val durationSeconds: Double,
    val staminaCost: Double,
    val rewardCopper: Long,
    val minRealm: MajorRealm = MajorRealm.PHAM_NHAN,
    val statFocus: String,
    val temperChance: Double = 0.25,
    val description: String,
    val rewardConsumableId: String? = null,
    val rewardConsumableQty: Int = 0,
    val rewardSeedId: String? = null,
    val rewardSeedQty: Int = 0
)

data class ActiveJob(
    val jobId: String,
    val elapsedSeconds: Double = 0.0
)

data class BusinessDef(
    val id: String,
    val name: String,
    val priceCopper: Long,
    val incomePerMinuteCopper: Long,
    val maxLevel: Int = 10,
    val description: String,
    val minRealm: MajorRealm = MajorRealm.PHAM_NHAN,
    val isSectEstate: Boolean = false
) {
    val incomePerSecCopper: Long
        get() = incomePerMinuteCopper / 60L
}

data class AutoCultivatePack(
    val goldCost: Long,
    val durationSec: Double,
    val label: String
) {
    val copperCost: Long
        get() = goldCost * 1_000_000L
}

enum class TownBuilding(
    val title: String,
    val subtitle: String,
    val badge: String,
    val testTag: String
) {
    MARTIAL_HALL("Võ Quán", "Bái sư nhập môn & tuế phí hàng tháng", "Cốt lõi", "town_martial_hall"),
    MANUAL_SHOP("Tàng Thư Các", "Thỉnh Công Pháp & Võ Kỹ ngũ phẩm", "Bí tịch", "town_manual_shop"),
    ALCHEMY_SHOP("Đan Dược Đường", "Đan nén Khí Huyết & linh dược", "Linh đan", "town_alchemy_shop"),
    EQUIPMENT_SHOP("Thần Binh Phố", "Binh khí, đạo bào, ngọc bội, hài", "Trang bị", "town_equipment_shop"),
    INN("Tửu Quán", "Thưởng trà dùng tiệc hồi Sinh Lực & Thể Lực", "Hồi phục", "town_inn"),
    ESTATE("Sản Nghiệp", "Chiêu thương lập phố sinh tài mỗi khắc", "Thu nhập", "town_estate"),
    MARKET("Thương Thị", "Giao dịch linh thảo & thu mua linh chủng", "Giao dịch", "town_market"),
    VILLAGE_JOBS("Làm Thuê Thôn", "Nhận sai dịch quanh thôn tích bạc & tôi cốt", "Việc làm", "town_village_jobs")
}

data class CurrencyBreakdown(
    val gold: Long,
    val silver: Long,
    val copper: Long
)

data class CalendarInfo(
    val year: Int,
    val month: Int,
    val day: Int,
    val ageYears: Int,
    val lifespanYears: Int
)

data class ComputedStats(
    val base: StatBlock,
    val flatBonus: StatBlock,
    val qiBloodPercentBonus: Double,
    val totalBonus: StatBlock,
    val total: StatBlock,
    val statCap: Int,
    val maxHp: Double,
    val maxStamina: Double,
    val hpRegenPerSec: Double,
    val staminaRegenPerSec: Double,
    val cycleYieldEstimate: Double,
    val cycleStaminaCost: Double,
    val passiveIncomePerMinCopper: Long,
    val passiveIncomePerSecCopper: Long,
    val cultivationSpeedBonusPct: Double = 0.0,
    val maxHpPercentBonus: Double = 0.0,
    val maxStaminaPercentBonus: Double = 0.0,
    val permanentMasterySummary: PermanentMasterySummary = PermanentMasterySummary(),
    val hpRegenBreakdown: RegenBreakdown = RegenBreakdown(base = GameCatalog.BASE_HP_REGEN_PER_SEC),
    val staminaRegenBreakdown: RegenBreakdown = RegenBreakdown(base = GameCatalog.BASE_STAMINA_REGEN_PER_SEC),
    val activeEquipmentSets: List<ActiveEquipmentSetInfo> = emptyList()
)

data class GameSnapshotInfo(
    val slotKey: String,
    val characterName: String,
    val realmLabel: String,
    val totalCopper: Long,
    val savedAtMillis: Long
)

data class ToastEvent(
    val id: Long,
    val message: String,
    val isPositive: Boolean = true
)

data class BreakthroughCondition(
    val label: String,
    val detail: String,
    val met: Boolean
)

data class BreakthroughPreview(
    val canBreakthrough: Boolean,
    val isPeakRealm: Boolean,
    val currentTitle: String,
    val nextTitle: String,
    val requiredAmount: Double,
    val currentAmount: Double,
    val resourceName: String,
    val conversionNote: String,
    val bonusStatNote: String,
    val conditions: List<BreakthroughCondition> = emptyList()
)

data class GameState(
    val characterName: String = "Lâm Thanh Vân",
    val isDarkMode: Boolean = false, // Mặc định Sáng (Thủy Mặc)
    val inGameElapsedDays: Double = 0.0, // Năm 1 • Tháng 1 • Ngày 1
    val startingAge: Int = 16,
    val majorRealm: MajorRealm = MajorRealm.PHAM_NHAN,
    val subRealm: SubRealm = SubRealm.SO_KY,
    val hasJoinedSect: Boolean = false,
    val sectRank: Int = 1,
    val sectContribution: Double = 0.0,
    val sectGraduatedToEstate: Boolean = false,
    val tuitionMonthsPaid: Int = 0,
    val tuitionCooldownSec: Double = 0.0,
    val tuitionDebtMonths: Int = 0,
    val totalCopper: Long = 100L, // Khởi đầu 100 đồng
    val hp: Double = 100.0,
    val stamina: Double = 100.0,
    val qiBlood: Double = 0.0,
    val lockedQiBloodBonusPct: Double = 0.0,
    val internalForce: Double = 0.0,
    val transformForce: Double = 0.0,
    val trueQi: Double = 0.0,
    val baseStats: StatBlock = StatBlock(
        strength = 5,
        vitality = 5,
        agility = 5,
        spirit = 5,
        comprehension = 5
    ),
    val isCultivating: Boolean = false,
    val autoCultivate: Boolean = false,
    val autoCultivateRemainingSec: Double = 0.0, // Thời gian treo máy mua bằng Vàng (1 Vàng = 60s)
    val cycleElapsedSec: Double = 0.0,
    val totalCyclesCompleted: Int = 0,
    val ownedMartialArts: Map<String, OwnedMartialArt> = emptyMap(),
    val equippedCongPhapIds: List<String> = emptyList(),
    val equippedVoKyIds: List<String> = emptyList(),
    val ownedEquipmentIds: Set<String> = emptySet(),
    val equippedBySlot: Map<EquipmentSlot, String> = emptyMap(),
    val consumables: Map<String, Int> = emptyMap(),
    val foods: Map<String, Int> = emptyMap(),
    val seeds: Map<String, Int> = mapOf(
        "seed_barley" to 3,
        "seed_blood_grass" to 2
    ),
    val crops: Map<String, Int> = emptyMap(),
    val plots: List<FarmPlot> = defaultFarmPlots(),
    val activeJob: ActiveJob? = null,
    val businessLevels: Map<String, Int> = emptyMap(),
    val pendingBusinessCopper: Double = 0.0,
    val totalPlaySeconds: Double = 0.0,
    val lastUpdatedEpochMs: Long = System.currentTimeMillis()
) {
    val hasLearnedCongPhap: Boolean
        get() = ownedMartialArts.keys.any { id ->
            GameCatalog.martialArtById(id)?.type == MartialType.CONG_PHAP
        }

    val isQiBloodUnlocked: Boolean
        get() = majorRealm != MajorRealm.PHAM_NHAN || hasLearnedCongPhap

    val activeResourceType: RealmResourceType
        get() = if (majorRealm == MajorRealm.PHAM_NHAN && !isQiBloodUnlocked) {
            RealmResourceType.LOCKED
        } else {
            majorRealm.resourceType
        }

    val currentResourceAmount: Double
        get() = when (activeResourceType) {
            RealmResourceType.LOCKED -> 0.0
            RealmResourceType.QI_BLOOD -> qiBlood
            RealmResourceType.INTERNAL_FORCE -> internalForce
            RealmResourceType.TRANSFORM_FORCE -> transformForce
            RealmResourceType.TRUE_QI -> trueQi
        }

    val fullRealmTitle: String
        get() = if (majorRealm.hasSubRealms) {
            "${majorRealm.displayName} ${subRealm.displayName}"
        } else {
            majorRealm.displayName
        }

    val isPeakPartOne: Boolean
        get() = majorRealm == MajorRealm.TIEN_THIEN && subRealm == SubRealm.VIEN_MAN
}

fun defaultFarmPlots(): List<FarmPlot> = List(GameCatalog.TOTAL_FARM_PLOTS) { idx ->
    FarmPlot(
        index = idx,
        unlocked = idx < 2,
        soilLevel = 1
    )
}
