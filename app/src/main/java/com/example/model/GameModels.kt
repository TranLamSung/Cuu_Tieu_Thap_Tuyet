package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.InternalForceEnd
import com.example.ui.theme.InternalForceStart
import com.example.ui.theme.QiBloodEnd
import com.example.ui.theme.QiBloodStart
import com.example.ui.theme.RarityBatPham
import com.example.ui.theme.RarityCuuPham
import com.example.ui.theme.RarityLucPham
import com.example.ui.theme.RarityNguPham
import com.example.ui.theme.RarityNhatPham
import com.example.ui.theme.RarityNhiPham
import com.example.ui.theme.RarityTamPham
import com.example.ui.theme.RarityThapTuyet
import com.example.ui.theme.RarityThatPham
import com.example.ui.theme.RarityTuPham
import com.example.ui.theme.ResourceLockedColor
import com.example.ui.theme.TransformForceEnd
import com.example.ui.theme.TransformForceStart
import com.example.ui.theme.TrueQiEnd
import com.example.ui.theme.TrueQiStart
import kotlin.math.floor
import kotlin.random.Random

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

enum class RealmSystemCategory(val displayName: String) {
    VO_DAO("Võ Đạo Giới"),
    TU_TIEN("Tu Tiên Giới")
}

data class RealmDefinition(
    val id: String,
    val category: RealmSystemCategory,
    val order: Int,
    val displayName: String,
    val resourceType: RealmResourceType,
    val baseStatCap: Double,
    val lifespanYears: Int,
    val baseMaxHp: Double,
    val baseMaxStamina: Double,
    val hasSubRealms: Boolean,
    val shortLore: String,
    val majorRealm: MajorRealm? = null
)

enum class MajorRealm(
    val order: Int,
    val displayName: String,
    val resourceType: RealmResourceType,
    val baseStatCap: Double,
    val lifespanYears: Int,
    val baseMaxHp: Double,
    val baseMaxStamina: Double,
    val hasSubRealms: Boolean,
    val shortLore: String
) {
    PHAM_TRAN(
        order = 0,
        displayName = "Phàm Trần",
        resourceType = RealmResourceType.QI_BLOOD,
        baseStatCap = 10.0,
        lifespanYears = 80,
        baseMaxHp = 100.0,
        baseMaxStamina = 100.0,
        hasSubRealms = false,
        shortLore = "Rèn Ngũ Đại Căn Cốt, khai mạch tích tụ Khí Huyết bước vào võ đạo."
    ),
    MINH_KINH(
        order = 1,
        displayName = "Minh Kình",
        resourceType = RealmResourceType.INTERNAL_FORCE,
        baseStatCap = 10.0,
        lifespanYears = 90,
        baseMaxHp = 220.0,
        baseMaxStamina = 100.0,
        hasSubRealms = true,
        shortLore = "Kình lực hiển lộ ngoài da, quyền cước sinh phong."
    ),
    AM_KINH(
        order = 2,
        displayName = "Ám Kình",
        resourceType = RealmResourceType.INTERNAL_FORCE,
        baseStatCap = 330.0,
        lifespanYears = 105,
        baseMaxHp = 420.0,
        baseMaxStamina = 100.0,
        hasSubRealms = true,
        shortLore = "Nội kình ẩn tàng, đánh xuyên cốt tủy không lộ dấu."
    ),
    TONG_SU(
        order = 3,
        displayName = "Tông Sư",
        resourceType = RealmResourceType.TRANSFORM_FORCE,
        baseStatCap = 10_890.0,
        lifespanYears = 125,
        baseMaxHp = 780.0,
        baseMaxStamina = 100.0,
        hasSubRealms = true,
        shortLore = "Hóa kình tùy tâm, nhất cử nhất động hợp tự nhiên."
    ),
    DAI_TONG_SU(
        order = 4,
        displayName = "Đại Tông Sư",
        resourceType = RealmResourceType.TRANSFORM_FORCE,
        baseStatCap = 359_370.0,
        lifespanYears = 150,
        baseMaxHp = 1400.0,
        baseMaxStamina = 100.0,
        hasSubRealms = true,
        shortLore = "Võ đạo đại thành, khai tông lập phái chấn thiên hạ."
    ),
    HAU_THIEN(
        order = 5,
        displayName = "Hậu Thiên",
        resourceType = RealmResourceType.TRUE_QI,
        baseStatCap = 11_859_210.0,
        lifespanYears = 200,
        baseMaxHp = 2600.0,
        baseMaxStamina = 100.0,
        hasSubRealms = true,
        shortLore = "Luyện kình hóa khí, đan điền sinh xuất Chân Khí."
    ),
    TIEN_THIEN(
        order = 6,
        displayName = "Tiên Thiên",
        resourceType = RealmResourceType.TRUE_QI,
        baseStatCap = 391_353_930.0,
        lifespanYears = 300,
        baseMaxHp = 5000.0,
        baseMaxStamina = 100.0,
        hasSubRealms = true,
        shortLore = "Phản phác quy chân — Đỉnh cao Cửu Tiêu Võ Đạo."
    );

    fun next(): MajorRealm? = entries.getOrNull(order + 1)

    fun toDefinition(): RealmDefinition = RealmDefinition(
        id = name,
        category = RealmSystemCategory.VO_DAO,
        order = order,
        displayName = displayName,
        resourceType = resourceType,
        baseStatCap = baseStatCap,
        lifespanYears = lifespanYears,
        baseMaxHp = baseMaxHp,
        baseMaxStamina = baseMaxStamina,
        hasSubRealms = hasSubRealms,
        shortLore = shortLore,
        majorRealm = this
    )
}

/**
 * Extensible registry wrapping Vo Dao realms and allowing seamless chaining of
 * future Tu Tien realms (Luyen Khi, Truc Co, Kim Dan...) without changing UI contracts.
 */
object RealmRegistry {
    val voDaoRealms: List<RealmDefinition> = MajorRealm.entries.map { it.toDefinition() }

    private val extraRealms = mutableListOf<RealmDefinition>()

    val allRealms: List<RealmDefinition>
        get() = voDaoRealms + extraRealms

    fun registerTuTienRealms(realms: List<RealmDefinition>) {
        extraRealms.clear()
        extraRealms.addAll(realms.sortedBy { it.order })
    }

    fun fromMajorRealm(majorRealm: MajorRealm): RealmDefinition =
        voDaoRealms.firstOrNull { it.majorRealm == majorRealm } ?: majorRealm.toDefinition()

    fun byId(id: String): RealmDefinition? = allRealms.firstOrNull { it.id == id }

    fun nextRealm(currentId: String): RealmDefinition? {
        val list = allRealms
        val idx = list.indexOfFirst { it.id == currentId }
        return if (idx >= 0) list.getOrNull(idx + 1) else null
    }

    fun resourceLabelFor(majorRealm: MajorRealm): String = majorRealm.resourceType.displayName
}

enum class SubRealm(
    val order: Int,
    val displayName: String,
    val stageGroup: String,
    val capMultiplier: Double,
    val isCuuCuc: Boolean = false,
    val isHiddenExtreme: Boolean = false
) {
    TRONG_1(0, "Nhất Trọng", "Sơ Kỳ", 1.0),
    TRONG_2(1, "Nhị Trọng", "Sơ Kỳ", 2.0),
    TRONG_3(2, "Tam Trọng", "Sơ Kỳ", 3.0),
    TRONG_4(3, "Tứ Trọng", "Trung Kỳ", 4.5),
    TRONG_5(4, "Ngũ Trọng", "Trung Kỳ", 6.0),
    TRONG_6(5, "Lục Trọng", "Trung Kỳ", 7.5),
    TRONG_7(6, "Thất Trọng", "Hậu Kỳ", 9.5, isCuuCuc = true),
    TRONG_8(7, "Bát Trọng", "Hậu Kỳ", 11.5, isCuuCuc = true),
    TRONG_9(8, "Cửu Trọng", "Hậu Kỳ", 13.5, isCuuCuc = true),
    TRONG_10(9, "Thập Trọng", "Đỉnh Phong", 16.5, isHiddenExtreme = true);

    val shortLabel: String
        get() = "Trọng ${order + 1}"

    fun next(includeHidden: Boolean = false): SubRealm? = when (this) {
        TRONG_1 -> TRONG_2
        TRONG_2 -> TRONG_3
        TRONG_3 -> TRONG_4
        TRONG_4 -> TRONG_5
        TRONG_5 -> TRONG_6
        TRONG_6 -> TRONG_7
        TRONG_7 -> TRONG_8
        TRONG_8 -> TRONG_9
        TRONG_9 -> if (includeHidden) TRONG_10 else null
        TRONG_10 -> null
    }
}

enum class ItemRarity(
    val displayName: String,
    val color: Color,
    val tier: Int,
    val multiplier: Double,
    val masteryXpScale: Double
) {
    NHAT_PHAM("Nhất Phẩm", RarityNhatPham, 1, 1.0, 1.0),
    NHI_PHAM("Nhị Phẩm", RarityNhiPham, 2, 1.35, 1.15),
    TAM_PHAM("Tam Phẩm", RarityTamPham, 3, 1.8, 1.35),
    TU_PHAM("Tứ Phẩm", RarityTuPham, 4, 2.4, 1.55),
    NGU_PHAM("Ngũ Phẩm", RarityNguPham, 5, 3.2, 1.8),
    LUC_PHAM("Lục Phẩm", RarityLucPham, 6, 4.4, 2.1),
    THAT_PHAM("Thất Phẩm", RarityThatPham, 7, 6.0, 2.5),
    BAT_PHAM("Bát Phẩm", RarityBatPham, 8, 8.2, 2.9),
    CUU_PHAM("Cửu Phẩm", RarityCuuPham, 9, 11.5, 3.5),
    THAP_TUYET("Thập Tuyệt", RarityThapTuyet, 10, 16.0, 4.2);

    val isUltimate: Boolean
        get() = tier == 10

    companion object {
        fun fromTier(tier: Int): ItemRarity = entries.firstOrNull { it.tier == tier } ?: NHAT_PHAM
    }
}

enum class MartialType(val displayName: String) {
    CONG_PHAP("Công Pháp"),
    VO_KY("Võ Kỹ"),
    BI_THUAT("Bí Thuật")
}

enum class MartialGrade(
    val displayName: String,
    val color: Color,
    val tier: Int,
    val maxRealm: MajorRealm
) {
    NHAT_PHAM("Nhất Phẩm", RarityNhatPham, 1, MajorRealm.PHAM_TRAN),
    NHI_PHAM("Nhị Phẩm", RarityNhiPham, 2, MajorRealm.MINH_KINH),
    TAM_PHAM("Tam Phẩm", RarityTamPham, 3, MajorRealm.MINH_KINH),
    TU_PHAM("Tứ Phẩm", RarityTuPham, 4, MajorRealm.AM_KINH),
    NGU_PHAM("Ngũ Phẩm", RarityNguPham, 5, MajorRealm.TONG_SU),
    LUC_PHAM("Lục Phẩm", RarityLucPham, 6, MajorRealm.DAI_TONG_SU),
    THAT_PHAM("Thất Phẩm", RarityThatPham, 7, MajorRealm.HAU_THIEN),
    BAT_PHAM("Bát Phẩm", RarityBatPham, 8, MajorRealm.HAU_THIEN),
    CUU_PHAM("Cửu Phẩm", RarityCuuPham, 9, MajorRealm.TIEN_THIEN),
    THAP_TUYET("Thập Tuyệt", RarityThapTuyet, 10, MajorRealm.TIEN_THIEN);

    companion object {
        fun fromRarity(rarity: ItemRarity): MartialGrade = entries.firstOrNull { it.tier == rarity.tier } ?: NHAT_PHAM
    }
}

enum class RootStatType(val displayName: String) {
    LUC_DAO("Lực Đạo"),
    THAN_PHAP("Thân Pháp"),
    THE_PHACH("Thể Phách"),
    NGO_TINH("Ngộ Tính"),
    CAN_CO("Căn Cơ")
}

data class StatBlock(
    val lucDao: Double = 0.0,   // Lực Đạo
    val thanPhap: Double = 0.0, // Thân Pháp
    val thePhach: Double = 0.0, // Thể Phách
    val ngoTinh: Double = 0.0,  // Ngộ Tính
    val canCo: Double = 0.0     // Căn Cơ
) {
    operator fun plus(other: StatBlock) = StatBlock(
        lucDao = lucDao + other.lucDao,
        thanPhap = thanPhap + other.thanPhap,
        thePhach = thePhach + other.thePhach,
        ngoTinh = ngoTinh + other.ngoTinh,
        canCo = canCo + other.canCo
    )

    fun minStat(): Double = minOf(lucDao, thanPhap, thePhach, ngoTinh, canCo)

    companion object {
        fun randomStarter(rng: Random = Random): StatBlock = StatBlock(
            lucDao = rng.nextInt(2, 7) / 10.0,
            thanPhap = rng.nextInt(2, 7) / 10.0,
            thePhach = rng.nextInt(2, 7) / 10.0,
            ngoTinh = rng.nextInt(2, 7) / 10.0,
            canCo = rng.nextInt(2, 7) / 10.0
        )
    }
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
    val maxHpBonus: Double = 0.0,
    val maxStaminaBonus: Double = 0.0,
    val description: String,
    val isSectStarter: Boolean = false,
    val grade: MartialGrade = MartialGrade.fromRarity(rarity),
    val isCoreBanMenh: Boolean = false,
    val libraryFloor: Int = rarity.tier.coerceIn(1, 10),
    val isTuTienManual: Boolean = false,
    val requiredSubRealm: SubRealm? = null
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
    val totalStatsBonusPct: Double = 0.0,
    val effectSummary: String
)

data class PermanentMasterySummary(
    val masteredArtIds: Set<String> = emptySet(),
    val completedSetIds: Set<String> = emptySet(),
    val statBonus: StatBlock = StatBlock(),
    val hpRegenBonus: Double = 0.0,
    val staminaRegenBonus: Double = 0.0,
    val maxHpBonus: Double = 0.0,
    val maxStaminaBonus: Double = 0.0,
    val cultivationSpeedBonusPct: Double = 0.0,
    val maxHpBonusPct: Double = 0.0,
    val maxStaminaBonusPct: Double = 0.0,
    val totalStatsBonusPct: Double = 0.0
)

enum class EquipmentSlot(val displayName: String, val classicalName: String) {
    MU("Mũ", "Quan Mão"),
    AO("Áo", "Y Phục"),
    QUAN("Quần", "Hạ Y"),
    GIAY("Giày", "Tý Lý"),
    GANG_TAY("Găng Tay", "Hộ Uyển"),
    VU_KHI("Vũ Khí", "Binh Khí"),
    PHU_KIEN("Phụ Kiện", "Phối Sức")
}

enum class EquipmentSetStyle(val displayName: String) {
    DEFAULT("Mặc Định"),
    CUONG_MANH("Cương Mãnh"),
    THAN_PHAP("Thân Pháp"),
    TU_LUYEN("Tu Luyện")
}

data class EquipmentMaterialDef(
    val id: String,
    val name: String,
    val rarity: ItemRarity,
    val priceCopper: Long,
    val minRealm: MajorRealm,
    val minTier: Int,
    val maxTier: Int,
    val isBlank: Boolean,
    val description: String
) {
    val sellPriceCopper: Long
        get() = floor(priceCopper * 0.5).toLong()
}

data class EquipmentEnhancePreview(
    val canEnhance: Boolean,
    val isMaxEnhance: Boolean,
    val currentEnhance: Int,
    val nextEnhance: Int,
    val tier: Int,
    val requiredMaterialDef: EquipmentMaterialDef?,
    val requiredMaterialCount: Int,
    val ownedMaterialCount: Int,
    val copperCost: Long,
    val reason: String = ""
)

data class EquipmentFusePreview(
    val canFuse: Boolean,
    val isMaxTier: Boolean,
    val currentTier: Int,
    val nextTier: Int,
    val requiredBlankDef: EquipmentMaterialDef?,
    val requiredBlankCount: Int,
    val ownedBlankCount: Int,
    val requiredMineralDef: EquipmentMaterialDef?,
    val requiredMineralCount: Int,
    val ownedMineralCount: Int,
    val requiredRealm: MajorRealm,
    val copperCost: Long,
    val reason: String = ""
)

data class EquipmentDismantlePreview(
    val canDismantle: Boolean,
    val isUpgraded: Boolean,
    val currentTier: Int,
    val currentEnhance: Int,
    val consumedMaterials: Map<String, Int>,
    val refundedMaterials: Map<String, Int>,
    val reason: String = ""
)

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
    val setId: String? = null,
    val style: EquipmentSetStyle = EquipmentSetStyle.DEFAULT,
    val statPriority: List<RootStatType> = emptyList(),
    val isDefaultEvolving: Boolean = false
) {
    val sellPriceCopper: Long
        get() = if (isDefaultEvolving) 0L else floor(priceCopper * 0.5).toLong()
}

data class EquipmentSetTier(
    val requiredCount: Int,
    val statBonus: StatBlock = StatBlock(),
    val maxHpBonus: Double = 0.0,
    val maxStaminaBonus: Double = 0.0,
    val hpRegenBonus: Double = 0.0,
    val staminaRegenBonus: Double = 0.0,
    val statCapBonusPct: Double = 0.0,
    val description: String
)

data class EquipmentSetDef(
    val id: String,
    val name: String,
    val tiers: List<EquipmentSetTier>,
    val style: EquipmentSetStyle = EquipmentSetStyle.DEFAULT
)

data class ActiveEquipmentSetInfo(
    val setDef: EquipmentSetDef,
    val equippedCount: Int,
    val totalPieces: Int = 7
)

data class KhaiMachItemDef(
    val id: String,
    val name: String,
    val rarity: ItemRarity,
    val priceCopper: Long,
    val description: String
)

data class EstateLevelDef(
    val level: Int,
    val name: String,
    val tierGroup: String,
    val upgradeCostCopper: Long,
    val hpRegenBonus: Double,
    val staminaRegenBonus: Double,
    val cultivationSpeedBonusPct: Double,
    val satietyDecayReductionPct: Double,
    val description: String,
    val requiredRealm: MajorRealm = MajorRealm.PHAM_TRAN,
    val requiredReputation: Int = 0
)

enum class CourtyardActivity(
    val displayName: String,
    val description: String
) {
    IDLE("Đang Rảnh", "Tự do điều tức hoặc chuẩn bị hành tẩu."),
    RESTING_ON_BED("Giường Nghỉ Ngơi", "Nghỉ ngơi hồi phục Sinh Lực và Thể Lực tăng tốc theo cấp Tiểu Viện."),
    MEDITATING_ON_MAT("Bồ Đoàn Hành Công", "Tĩnh tọa vận chuyển Chu Thiên, tích lũy Tu Vi và điều hòa kinh mạch.")
}

enum class SectPrivilegeMode(val title: String) {
    DISCIPLE("Đệ Tử Võ Quán"),
    GIAO_DAU("Giáo Đầu Võ Quán"),
    KHACH_KHANH("Khách Khanh Tôn Sư")
}

data class CookingIngredientDef(
    val id: String,
    val name: String,
    val rarity: ItemRarity,
    val priceCopper: Long,
    val description: String,
    val linkedCropId: String? = null
) {
    val sellPriceCopper: Long
        get() = floor(priceCopper * 0.5).toLong()
}

data class CookingRecipeDef(
    val id: String,
    val name: String,
    val rarity: ItemRarity,
    val ingredients: Map<String, Int>,
    val satietyRestore: Double,
    val nutritionEssenceGain: Double,
    val hpRestore: Double = 0.0,
    val staminaRestore: Double = 0.0,
    val minEstateLevel: Int = 1,
    val description: String,
    val minRealm: MajorRealm = MajorRealm.PHAM_TRAN,
    val cultivationGainByResource: Map<RealmResourceType, Double> = emptyMap(),
    val cultivationSpeedBuffPct: Double = 0.0,
    val cultivationSpeedBuffDurationSec: Double = 0.0
)

data class FertilizerDef(
    val id: String,
    val name: String,
    val rarity: ItemRarity,
    val priceCopper: Long,
    val speedBonusPct: Double,
    val yieldBonus: Int,
    val durationSec: Double,
    val minRealm: MajorRealm = MajorRealm.PHAM_TRAN,
    val description: String
) {
    val sellPriceCopper: Long
        get() = floor(priceCopper * 0.5).toLong()
}

data class LibraryFloorDef(
    val floor: Int,
    val name: String,
    val subtitle: String,
    val minRealm: MajorRealm,
    val minSubRealm: SubRealm? = null,
    val requiredReputation: Int = 0,
    val allowedRarities: Set<ItemRarity>,
    val isForbiddenTuTienFloor: Boolean = false,
    val description: String
)

data class SectPatronStipendDef(
    val mode: SectPrivilegeMode,
    val title: String,
    val minRealm: MajorRealm,
    val monthlyGold: Long,
    val yearlyGold: Long,
    val monthlyRewards: Map<String, Int> = emptyMap(),
    val yearlyRewards: Map<String, Int> = emptyMap(),
    val description: String
)

data class ThapTuyetRequirementDef(
    val majorRealm: MajorRealm,
    val requiredMinBaseStat: Double,
    val requiredManualGrade: MartialGrade,
    val requiredMasteredManualsCount: Int,
    val requiredCoreMartialTier: Int,
    val requiredPillId: String,
    val requiredPillCount: Int = 1,
    val requiredKhaiMachCompressedQi: Double = 0.0,
    val bonusStatReward: Double = 6.0,
    val description: String
)

data class PedestalLevelDef(
    val level: Int,
    val name: String,
    val maxSlots: Int,
    val expPerSec: Double,
    val costPerSecCopper: Double,
    val upgradeCostCopper: Long,
    val requiredRealm: MajorRealm = MajorRealm.PHAM_TRAN,
    val description: String = ""
)

data class CoreMartialEvolutionReq(
    val fromTier: Int,
    val toTier: Int,
    val requiredMajorRealm: MajorRealm,
    val requiredSubRealm: SubRealm,
    val requiredMasteredManualsCount: Int,
    val requiredMinBaseStat: Double,
    val requiredItemId: String,
    val requiredItemCount: Int,
    val copperCost: Long,
    val description: String
)

data class CoreMartialUpgradePreview(
    val canUpgrade: Boolean,
    val isMaxTier: Boolean,
    val currentTier: Int,
    val nextTier: Int,
    val requiredItemName: String,
    val requiredItemCount: Int,
    val ownedItemCount: Int,
    val copperCost: Long,
    val conditions: List<BreakthroughCondition> = emptyList()
)

data class PedestalTickResult(
    val nextState: GameState,
    val spentCopper: Double = 0.0,
    val gainedXpTotal: Double = 0.0,
    val newlyMasteredNames: List<String> = emptyList(),
    val newlyCompletedSetNames: List<String> = emptyList(),
    val ranOutOfFund: Boolean = false,
    val refundedCopper: Long = 0L
)

data class PedestalUnmountResult(
    val nextState: GameState,
    val unmountedName: String = "",
    val refundedCopper: Long = 0L,
    val wasMounted: Boolean = false
)

data class RegenBreakdown(
    val base: Double = 0.0,
    val fromMartialActive: Double = 0.0,
    val fromMartialPermanent: Double = 0.0,
    val fromEquipment: Double = 0.0,
    val fromEquipmentSet: Double = 0.0,
    val fromRealm: Double = 0.0,
    val fromEstate: Double = 0.0
) {
    val total: Double
        get() = base + fromMartialActive + fromMartialPermanent + fromEquipment + fromEquipmentSet + fromRealm + fromEstate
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
    val satietyRestore: Double = 0.0,
    val statTemperAll: Double = 0.0,
    val statTemperCapPct: Double = 0.0,
    val boNguyenQiRestore: Double = 0.0,
    val masteryXpBoost: Double = 0.0,
    val description: String,
    val minRealm: MajorRealm = MajorRealm.PHAM_TRAN,
    val isPreciousMeat: Boolean = false
) {
    val sellPriceCopper: Long
        get() = floor(priceCopper * 0.5).toLong()
}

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
    val minRealm: MajorRealm = MajorRealm.PHAM_TRAN,
    val qiBloodGain: Double = 0.0,
    val satietyRestore: Double = 0.0
) {
    val sellPriceCopper: Long
        get() = floor(priceCopper * 0.5).toLong()
}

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
    val satietyRestore: Double = 0.0,
    val statBoost: StatBlock = StatBlock(),
    val restoreFullVitals: Boolean = false,
    val isImmortalHerb: Boolean = false,
    val boNguyenQiRestore: Double = 0.0
)

data class FarmPlot(
    val index: Int,
    val unlocked: Boolean,
    val soilLevel: Int = 1,
    val plantedSeedId: String? = null,
    val elapsedSeconds: Double = 0.0,
    val isSpiritEye: Boolean = false,
    val waterRemainingSec: Double = 0.0,
    val fertilizerId: String? = null,
    val fertilizerRemainingSec: Double = 0.0
) {
    val isWatered: Boolean
        get() = waterRemainingSec > 0.0

    val isFertilized: Boolean
        get() = fertilizerId != null && fertilizerRemainingSec > 0.0
}

data class VillageJobDef(
    val id: String,
    val name: String,
    val statType: RootStatType,
    val durationSeconds: Double,
    val staminaCost: Double,
    val rewardCopper: Long,
    val description: String,
    val satietyCost: Double = 2.0
) {
    val statFocus: String
        get() = statType.displayName
}

data class ProfessionProgress(
    val tier: Int = 1,
    val level: Int = 1,
    val xp: Double = 0.0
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
    val minRealm: MajorRealm = MajorRealm.PHAM_TRAN,
    val isSectEstate: Boolean = false,
    val tier: Int = 1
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
    INN("Tửu Quán", "Thưởng trà dùng tiệc hồi Sinh Mệnh & Độ No", "Hồi phục", "town_inn"),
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

enum class ExpeditionDropKind {
    MATERIAL,
    CONSUMABLE,
    RAW_INGREDIENT
}

data class ExpeditionDropDef(
    val itemId: String,
    val itemKind: ExpeditionDropKind,
    val minQty: Int = 1,
    val maxQty: Int = 1,
    val dropChance: Double = 1.0
)

data class ExpeditionAreaDef(
    val id: String,
    val name: String,
    val minRealm: MajorRealm,
    val staminaCost: Double,
    val enemyName: String,
    val enemyHp: Double,
    val enemyAtk: Double,
    val enemyDef: Double,
    val enemySpd: Double,
    val enemyAntiCrit: Double = 0.0,
    val enemyNgoTinh: Double = 0.0,
    val reputationReward: Int,
    val drops: List<ExpeditionDropDef>,
    val description: String
)

data class ActiveExpedition(
    val areaId: String,
    val elapsedSeconds: Double = 0.0,
    val battlesCompleted: Int = 0,
    val battlesWon: Int = 0
)

data class CombatStats(
    val atk: Double = 0.0,
    val def: Double = 0.0,
    val maxHp: Double = 100.0,
    val spd: Double = 0.4,
    val dodgeVsEqualPct: Double = 0.0,
    val critVsZeroAntiCritPct: Double = 5.0,
    val antiCritScore: Double = 0.0
)

data class ComputedStats(
    val base: StatBlock,
    val flatBonus: StatBlock,
    val qiBloodPercentBonus: Double,
    val totalBonus: StatBlock,
    val total: StatBlock,
    val statCap: Double,
    val maxHp: Double,
    val maxStamina: Double,
    val maxSatiety: Double = 100.0,
    val hpRegenPerSec: Double,
    val staminaRegenPerSec: Double,
    val cycleYieldEstimate: Double,
    val cycleStaminaCost: Double,
    val passiveIncomePerMinCopper: Long,
    val passiveIncomePerSecCopper: Long,
    val cultivationSpeedBonusPct: Double = 0.0,
    val maxHpPercentBonus: Double = 0.0,
    val maxStaminaPercentBonus: Double = 0.0,
    val satietyDecayMultiplier: Double = 1.0,
    val estateLevel: Int = 1,
    val coreMartialTier: Int = 1,
    val pedestalMaxSlots: Int = 1,
    val pedestalExpPerSec: Double = 15.0,
    val pedestalCostPerSec: Double = 5.0,
    val permanentMasterySummary: PermanentMasterySummary = PermanentMasterySummary(),
    val hpRegenBreakdown: RegenBreakdown = RegenBreakdown(base = GameCatalog.BASE_HP_REGEN_PER_SEC),
    val staminaRegenBreakdown: RegenBreakdown = RegenBreakdown(base = GameCatalog.BASE_STAMINA_REGEN_PER_SEC),
    val activeEquipmentSets: List<ActiveEquipmentSetInfo> = emptyList(),
    val equipmentStatCapBonus: StatBlock = StatBlock(),
    val martialSetTotalStatsBonusPct: Double = 0.0,
    val chuThienDurationSec: Double = GameCatalog.CHU_THIEN_DURATION_SEC,
    val effectiveBreakthroughReq: Double = GameCatalog.PHAM_TRAN_BREAKTHROUGH_MIN,
    val breakthroughDiscountPct: Double = 0.0,
    val cycleStaminaDiscountPct: Double = 0.0,
    val jobWageBonusPct: Double = 0.0,
    val thePhachMaxHpPercentBonus: Double = 0.0,
    val combatStats: CombatStats = CombatStats()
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
    val conditions: List<BreakthroughCondition> = emptyList(),
    val requiresQiBloodWarning: Boolean = false
)

data class GameState(
    val characterName: String = "Lâm Thanh Vân",
    val isDarkMode: Boolean = false, // Mặc định Sáng (Thủy Mặc)
    val inGameElapsedDays: Double = 0.0, // Năm 1 • Tháng 1 • Ngày 1
    val startingAge: Int = 16,
    val isDeceased: Boolean = false, // Tọa Hóa khi cạn Thọ Nguyên
    val majorRealm: MajorRealm = MajorRealm.PHAM_TRAN,
    val subRealm: SubRealm = SubRealm.TRONG_1,
    val hasJoinedSect: Boolean = false,
    val sectRank: Int = 1,
    val sectContribution: Double = 0.0,
    val sectGraduatedToEstate: Boolean = false,
    val tuitionMonthsPaid: Int = 0,
    val tuitionCooldownSec: Double = 0.0,
    val tuitionDebtMonths: Int = 0,
    val totalCopper: Long = 30L, // Khởi đầu 30 đồng
    // 4 thanh chỉ số độc lập
    val hp: Double = 100.0,
    val maxHp: Double = 100.0,
    val stamina: Double = 100.0,
    val maxStamina: Double = 100.0,
    val satiety: Double = 100.0,
    val maxSatiety: Double = 100.0,
    val cultivationProgress: Double = 0.0,
    val cultivationMax: Double = GameCatalog.PHAM_TRAN_MAX_QI_BLOOD,
    val lockedQiBloodBonusPct: Double = 0.0,
    val nutritionEssence: Double = 0.0,
    val compressedQiBloodPeak: Double = 0.0,
    val baseStats: StatBlock = StatBlock(
        lucDao = 0.4,
        thanPhap = 0.4,
        thePhach = 0.4,
        ngoTinh = 0.4,
        canCo = 0.4
    ),
    val isCultivating: Boolean = false,
    val courtyardActivity: CourtyardActivity = CourtyardActivity.IDLE,
    val autoCultivate: Boolean = false,
    val autoCultivateRemainingSec: Double = 0.0, // Thời gian treo máy mua bằng Vàng (1 Vàng = 60s)
    val cycleElapsedSec: Double = 0.0,
    val totalCyclesCompleted: Int = 0,
    val starvingDays: Int = 0,
    val starvingElapsedSec: Double = 0.0,
    val reputation: Int = 0,
    val monthlyStipendCooldownSec: Double = GameCatalog.SECT_MONTH_COOLDOWN_SEC,
    val yearlyStipendDaysAccumulated: Double = 0.0,
    val ownedMartialArts: Map<String, OwnedMartialArt> = emptyMap(),
    val coreMartialTier: Int = 1, // Cửu Tiêu Thập Tuyệt Quyết (tiến hóa 1..10 bậc)
    val coreMartialMasteryXp: Double = 0.0,
    val pedestalLevel: Int = 1, // Đài Tự Động Treo Cấp 1..10
    val pedestalFundCopper: Double = 0.0, // Ngân quỹ nạp vào Đài để trừ dần theo thời gian thực
    val pedestalHungManualIds: List<String> = emptyList(), // Các bí tịch đang treo trên Đài Tự Động
    val ownedKhaiMachItemIds: Set<String> = emptySet(),
    val hasCompletedKhaiMach: Boolean = false,
    val estateLevel: Int = 1,
    val ownedEquipmentIds: Set<String> = DEFAULT_STARTER_EQUIPMENT_IDS,
    val equippedBySlot: Map<EquipmentSlot, String> = emptyMap(),
    val equipmentMaterials: Map<String, Int> = emptyMap(),
    val equipmentEnhanceLevels: Map<String, Int> = emptyMap(),
    val equipmentTiers: Map<String, Int> = emptyMap(),
    val consumables: Map<String, Int> = emptyMap(),
    val foods: Map<String, Int> = emptyMap(),
    val rawIngredients: Map<String, Int> = mapOf(
        "ing_lua_gao" to 4,
        "ing_rau_cu" to 3,
        "ing_thit_thu" to 1
    ),
    val seeds: Map<String, Int> = emptyMap(),
    val crops: Map<String, Int> = emptyMap(),
    val plots: List<FarmPlot> = defaultFarmPlots(),
    val isFarmUnifiedSpiritEye: Boolean = false,
    val activeJob: ActiveJob? = null,
    val autoJobId: String? = null,
    val professions: Map<String, ProfessionProgress> = emptyMap(),
    val sectExamElapsedSec: Double? = null,
    val businessLevels: Map<String, Int> = emptyMap(),
    val pendingBusinessCopper: Double = 0.0,
    val totalPlaySeconds: Double = 0.0,
    val lastUpdatedEpochMs: Long = System.currentTimeMillis(),
    val isAutoRepeatJob: Boolean = true,
    val isAutoRepeatExam: Boolean = true,
    val autoSustainEnabled: Boolean = true,
    val suspendedActivityForRest: String? = null,
    val cookingSpeedBuffPct: Double = 0.0,
    val cookingSpeedBuffRemainingSec: Double = 0.0,
    val isAutoExpedition: Boolean = false,
    val activeExpedition: ActiveExpedition? = null
) {
    val realmDefinition: RealmDefinition
        get() = RealmRegistry.fromMajorRealm(majorRealm)

    val isSeverelyInjured: Boolean
        get() = hp <= 0.0

    val isStarving: Boolean
        get() = satiety <= 0.0

    val isLowSatiety: Boolean
        get() = !isStarving && satiety < GameCatalog.SATIETY_SLOW_THRESHOLD

    val isDoingSectExam: Boolean
        get() = sectExamElapsedSec != null

    val sectPrivilegeMode: SectPrivilegeMode
        get() = when {
            hasJoinedSect && majorRealm.order >= MajorRealm.TIEN_THIEN.order -> SectPrivilegeMode.KHACH_KHANH
            hasJoinedSect && majorRealm.order >= MajorRealm.HAU_THIEN.order -> SectPrivilegeMode.GIAO_DAU
            else -> SectPrivilegeMode.DISCIPLE
        }

    val hasLearnedCongPhap: Boolean
        get() = ownedMartialArts.keys.any { id ->
            GameCatalog.martialArtById(id)?.type == MartialType.CONG_PHAP
        }

    val hasFullKhaiMachSet: Boolean
        get() = GameCatalog.khaiMachItems.all { it.id in ownedKhaiMachItemIds }

    val isQiBloodUnlocked: Boolean
        get() = majorRealm != MajorRealm.PHAM_TRAN || hasCompletedKhaiMach

    val activeResourceType: RealmResourceType
        get() = if (majorRealm == MajorRealm.PHAM_TRAN && !isQiBloodUnlocked) {
            RealmResourceType.LOCKED
        } else {
            realmDefinition.resourceType
        }

    val currentResourceAmount: Double
        get() = if (activeResourceType == RealmResourceType.LOCKED) 0.0 else cultivationProgress

    val fullRealmTitle: String
        get() = if (realmDefinition.hasSubRealms) {
            "${realmDefinition.displayName} ${subRealm.displayName}"
        } else {
            realmDefinition.displayName
        }

    val isPeakPartOne: Boolean
        get() = majorRealm == MajorRealm.TIEN_THIEN &&
            (subRealm == SubRealm.TRONG_9 || subRealm == SubRealm.TRONG_10)

    companion object {
        val DEFAULT_STARTER_EQUIPMENT_IDS: Set<String> = setOf(
            "eq_default_mu",
            "eq_default_ao",
            "eq_default_quan",
            "eq_default_giay",
            "eq_default_gang_tay",
            "eq_default_vu_khi",
            "eq_default_phu_kien"
        )

        fun newGame(isDarkMode: Boolean = false, rng: Random = Random): GameState = GameState(
            isDarkMode = isDarkMode,
            hp = 100.0,
            maxHp = 100.0,
            stamina = 100.0,
            maxStamina = 100.0,
            satiety = 100.0,
            maxSatiety = 100.0,
            baseStats = StatBlock.randomStarter(rng)
        )
    }
}

fun defaultFarmPlots(): List<FarmPlot> = List(GameCatalog.TOTAL_FARM_PLOTS) { idx ->
    FarmPlot(
        index = idx,
        unlocked = idx == 0,
        soilLevel = 1,
        isSpiritEye = false
    )
}
