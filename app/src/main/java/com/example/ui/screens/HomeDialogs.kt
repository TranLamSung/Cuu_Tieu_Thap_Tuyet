package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.ui.components.InlineCurrencyWithIcons
import com.example.ui.components.RarityItemIconBox
import com.example.ui.components.RichCurrencyText
import com.example.ui.components.WuxiaItemCategory
import com.example.ui.components.ancientDoubleFrame
import com.example.ui.components.ricePaperGrain
import com.example.ui.theme.JadeCardCornerRadius
import com.example.ui.theme.JadeCardShape
import com.example.ui.theme.JadeTheme
import com.example.ui.theme.WuxiaDisplayFamily
import com.example.ui.theme.WuxiaMonoFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KitchenCookingDialog(
    state: GameState,
    onCookRecipe: (String) -> Unit,
    onGoToMarket: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 16.dp, vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            val listMaxH = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.60f).coerceIn(250.dp, 450.dp)
            } else {
                380.dp
            }

            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 450.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.brassGold.copy(alpha = 0.90f),
                        innerColor = jade.borderBright.copy(alpha = 0.25f),
                        cornerAccentColor = jade.brassGold,
                        outerWidth = 1.25.dp,
                        inset = 3.dp,
                        cornerLength = 9.dp,
                        cornerRadius = JadeCardCornerRadius
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header with fire emblem & serif title (dismiss via outside tap / Back)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val fireTint = if (jade.isDark) Color(0xFFF59E0B) else Color(0xFFC87D32)
                        val iconShape = RoundedCornerShape(6.dp)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(iconShape)
                                .background(fireTint.copy(alpha = 0.14f))
                                .border(0.85.dp, fireTint.copy(alpha = 0.45f), iconShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = fireTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "Bếp Lửa Tiểu Viện",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = WuxiaDisplayFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Recipes scroll list
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = listMaxH)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (state.cookingSpeedBuffRemainingSec > 0.0 && state.cookingSpeedBuffPct > 0.0) {
                            Surface(
                                color = jade.brassGold.copy(alpha = if (jade.isDark) 0.18f else 0.12f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(0.9.dp, jade.brassGold.copy(alpha = 0.72f))
                            ) {
                                Text(
                                    text = "+${state.cookingSpeedBuffPct.toInt()}% Tốc Độ Tu Luyện • còn ${GameFormulas.formatDuration(state.cookingSpeedBuffRemainingSec)}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = WuxiaMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = jade.coinGold,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }

                        if (state.majorRealm == MajorRealm.PHAM_TRAN && state.isQiBloodUnlocked) {
                            Surface(
                                color = jade.cardElevated,
                                shape = RectangleShape,
                                border = BorderStroke(0.85.dp, jade.borderBright.copy(alpha = 0.50f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Tinh chất dinh dưỡng: ${state.nutritionEssence.toInt()} / ${GameCatalog.ESSENCE_PER_QI_BLOOD.toInt()}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = jade.accentText
                                    )
                                    Text(
                                        text = "Mỗi ${GameCatalog.ESSENCE_PER_QI_BLOOD.toInt()} tinh chất nấu ăn chuyển hóa +1 Khí Huyết (tối đa ${GameCatalog.PHAM_TRAN_MAX_QI_BLOOD.toInt()}).",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = jade.inkMuted
                                    )
                                }
                            }
                        }

                        GameCatalog.cookingRecipes.forEach { recipe ->
                            val estateOk = state.estateLevel >= recipe.minEstateLevel
                            val realmOk = state.majorRealm.order >= recipe.minRealm.order
                            val hasAllIngredients = recipe.ingredients.all { (ingId, reqQty) ->
                                ((state.rawIngredients[ingId] ?: 0) +
                                    (state.crops[ingId] ?: 0) +
                                    (state.consumables[ingId] ?: 0)) >= reqQty
                            }
                            val canCook = !state.isDeceased && estateOk && realmOk && hasAllIngredients

                            Surface(
                                color = if (canCook) jade.cardElevated else jade.cardBottom,
                                shape = JadeCardShape,
                                border = BorderStroke(
                                    0.9.dp,
                                    if (canCook) recipe.rarity.color.copy(alpha = 0.72f) else jade.borderSubtle
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("recipe_card_${recipe.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        RarityItemIconBox(
                                            category = WuxiaItemCategory.FOOD,
                                            rarityColor = recipe.rarity.color,
                                            isLocked = !estateOk || !realmOk,
                                            size = 40.dp
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = recipe.name,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = WuxiaDisplayFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = recipe.rarity.color,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = recipe.description,
                                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 15.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        val reqChipShape = RoundedCornerShape(4.dp)
                                        when {
                                            !estateOk -> {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(reqChipShape)
                                                        .background(jade.cinnabar.copy(alpha = 0.12f))
                                                        .border(0.75.dp, jade.cinnabar.copy(alpha = 0.55f), reqChipShape)
                                                        .padding(horizontal = 7.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "Cần Tiểu Viện C${recipe.minEstateLevel}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = jade.cinnabar
                                                    )
                                                }
                                            }
                                            !realmOk -> {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(reqChipShape)
                                                        .background(jade.cinnabar.copy(alpha = 0.12f))
                                                        .border(0.75.dp, jade.cinnabar.copy(alpha = 0.55f), reqChipShape)
                                                        .padding(horizontal = 7.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "Cần ${recipe.minRealm.displayName}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = jade.cinnabar
                                                    )
                                                }
                                            }
                                            else -> {
                                                WuxiaBeveledButton(
                                                    text = "Nấu",
                                                    tone = if (canCook) WuxiaBevelTone.PINE_JADE else WuxiaBevelTone.STONE,
                                                    enabled = canCook,
                                                    dimmedWhenDisabled = true,
                                                    leadingIcon = { tint ->
                                                        Icon(Icons.Filled.Restaurant, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
                                                    },
                                                    fontSize = 11f,
                                                    contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
                                                    onClick = { onCookRecipe(recipe.id) },
                                                    modifier = Modifier.testTag("cook_${recipe.id}")
                                                )
                                            }
                                        }
                                    }

                                    val directGain = recipe.cultivationGainByResource[state.activeResourceType] ?: 0.0
                                    val statParts = buildList {
                                        add("+${recipe.satietyRestore.toInt()} Độ No")
                                        if (recipe.nutritionEssenceGain > 0.0) add("+${GameFormulas.formatCompactInt(recipe.nutritionEssenceGain)} Tinh Chất")
                                        if (directGain > 0.0) {
                                            add("+${GameFormulas.formatResourceAmount(state.activeResourceType, directGain)} ${state.activeResourceType.displayName}")
                                        }
                                        if (recipe.cultivationSpeedBuffPct > 0.0 && recipe.cultivationSpeedBuffDurationSec > 0.0) {
                                            add("+${recipe.cultivationSpeedBuffPct.toInt()}% Tốc Tu (${recipe.cultivationSpeedBuffDurationSec.toInt()}s)")
                                        }
                                        if (recipe.hpRestore > 0.0) add("+${GameFormulas.formatCompactInt(recipe.hpRestore)} HP")
                                        if (recipe.staminaRestore > 0.0) add("+${GameFormulas.formatCompactInt(recipe.staminaRestore)} TL")
                                    }
                                    Text(
                                        text = statParts.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = WuxiaMonoFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = jade.statusSuccess
                                    )

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        recipe.ingredients.forEach { (ingId, reqQty) ->
                                            val owned = (state.rawIngredients[ingId] ?: 0) +
                                                (state.crops[ingId] ?: 0) +
                                                (state.consumables[ingId] ?: 0)
                                            val ok = owned >= reqQty
                                            val name = GameCatalog.cookingIngredientDisplayName(ingId)
                                            val ingChipShape = RoundedCornerShape(4.dp)
                                            Box(
                                                modifier = Modifier
                                                    .clip(ingChipShape)
                                                    .background(
                                                        if (ok) jade.statusSuccess.copy(alpha = 0.12f)
                                                        else jade.cinnabar.copy(alpha = 0.10f)
                                                    )
                                                    .border(
                                                        0.65.dp,
                                                        if (ok) jade.statusSuccess.copy(alpha = 0.45f)
                                                        else jade.cinnabar.copy(alpha = 0.45f),
                                                        ingChipShape
                                                    )
                                                    .padding(horizontal = 7.dp, vertical = 2.5.dp)
                                            ) {
                                                Text(
                                                    text = "$name: $owned/$reqQty",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                                    color = if (ok) jade.statusSuccess else jade.cinnabar
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom antique brass-gold CTA
                    WuxiaBeveledButton(
                        text = "Mua Nguyên Liệu",
                        tone = WuxiaBevelTone.BRASS_GOLD,
                        leadingIcon = { tint ->
                            Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
                        },
                        fontSize = 11.5f,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                        onClick = {
                            onDismiss()
                            onGoToMarket()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kitchen_go_market_button")
                    )
                }
            }
        }
    }
}

@Composable
fun EstateUpgradeDialog(
    state: GameState,
    onUpgrade: () -> Unit,
    onDismiss: () -> Unit
) {
    val jade = JadeTheme.colors
    val currentDef = GameCatalog.estateLevelDef(state.estateLevel)
    val isMax = state.estateLevel >= GameCatalog.MAX_ESTATE_LEVEL
    val nextDef = if (!isMax) GameCatalog.estateLevelDef(state.estateLevel + 1) else null
    val cost = GameCatalog.estateUpgradeCost(state.estateLevel)
    val (canUpgrade, upgradeReason) = GameFormulas.estateUpgradeCheck(state)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 16.dp, vertical = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            val bodyMaxH = if (maxHeight != Dp.Infinity) {
                (maxHeight * 0.58f).coerceIn(240.dp, 420.dp)
            } else {
                360.dp
            }

            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = JadeCardShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .shadow(10.dp, JadeCardShape)
                    .clip(JadeCardShape)
                    .ricePaperGrain(jade.isDark)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .ancientDoubleFrame(
                        outerColor = jade.brassGold.copy(alpha = 0.90f),
                        innerColor = jade.borderBright.copy(alpha = 0.25f),
                        cornerAccentColor = jade.coinGold,
                        outerWidth = 1.25.dp,
                        inset = 3.dp,
                        cornerLength = 9.dp,
                        cornerRadius = 8.dp
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header with Estate emblem, serif title, and top-right ✕ button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(jade.brassGold.copy(alpha = 0.16f))
                                    .border(0.85.dp, jade.brassGold.copy(alpha = 0.55f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HomeWork,
                                    contentDescription = null,
                                    tint = jade.coinGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Tiểu Viện Cấp ${currentDef.level}/10",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = WuxiaDisplayFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (jade.isDark) jade.coinGold else Color(0xFF7B5718),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DialogCloseXButton(onClick = onDismiss)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = bodyMaxH)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = jade.cardElevated,
                            shape = JadeCardShape,
                            border = BorderStroke(0.95.dp, jade.brassGold.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${currentDef.name} (${currentDef.tierGroup})",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = WuxiaDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = currentDef.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = jade.inkMuted
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Hồi HP +${GameFormulas.formatRegenRate(currentDef.hpRegenBonus)}/s • Hồi TL +${GameFormulas.formatRegenRate(currentDef.staminaRegenBonus)}/s",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                    color = jade.accentText
                                )
                                Text(
                                    text = "Tu luyện +${currentDef.cultivationSpeedBonusPct.toInt()}% • Giảm hao Độ No -${currentDef.satietyDecayReductionPct.toInt()}% • Giường x${GameFormulas.formatDecimal(GameFormulas.bedRestHpMultiplier(currentDef.level), 2)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                    color = jade.statusSuccess
                                )
                            }
                        }

                        if (nextDef != null) {
                            val realmMet = state.majorRealm.order >= nextDef.requiredRealm.order
                            val repMet = state.reputation >= nextDef.requiredReputation
                            val copperMet = state.totalCopper >= cost
                            Surface(
                                color = jade.cardBottom,
                                shape = JadeCardShape,
                                border = BorderStroke(0.85.dp, jade.borderSubtle)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Kế tiếp (Cấp ${nextDef.level}): ${nextDef.name}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = WuxiaDisplayFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (jade.isDark) jade.coinGold else Color(0xFF8C6219)
                                    )
                                    Text(
                                        text = "HP +${GameFormulas.formatRegenRate(nextDef.hpRegenBonus)}/s • TL +${GameFormulas.formatRegenRate(nextDef.staminaRegenBonus)}/s • Tu +${nextDef.cultivationSpeedBonusPct.toInt()}% • No -${nextDef.satietyDecayReductionPct.toInt()}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (nextDef.requiredRealm != MajorRealm.PHAM_TRAN) {
                                        Text(
                                            text = "Yêu cầu cảnh giới: ${nextDef.requiredRealm.displayName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (realmMet) jade.statusSuccess else jade.cinnabar
                                        )
                                    }
                                    if (nextDef.requiredReputation > 0) {
                                        Text(
                                            text = "Yêu cầu Danh Vọng: ${GameFormulas.formatCompactInt(state.reputation.toDouble())}/${GameFormulas.formatCompactInt(nextDef.requiredReputation.toDouble())}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                            color = if (repMet) jade.statusSuccess else jade.cinnabar
                                        )
                                    }
                                    InlineCurrencyWithIcons(
                                        totalCopper = cost,
                                        textColor = if (copperMet) jade.coinGold else jade.cinnabar,
                                        iconSize = 11.5.dp,
                                        fontSize = 11f,
                                        prefix = "Chi phí: "
                                    )
                                    if (!canUpgrade) {
                                        RichCurrencyText(
                                            text = upgradeReason,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = jade.cinnabar,
                                            iconSize = 11.dp
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Đã đạt đỉnh cao Cửu Tiêu Trạch Viện (Cấp 10).",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = jade.coinGold
                            )
                        }

                        HorizontalDivider(color = jade.borderSubtle, thickness = 0.7.dp)
                        Text(
                            text = "Lộ trình 10 cấp: 1–3 Lều Tranh • 4–6 Nhà Gỗ • 7–9 Tĩnh Viện Đá Xanh • 10 Cửu Tiêu Trạch Viện",
                            style = MaterialTheme.typography.labelSmall,
                            color = jade.inkMuted
                        )
                    }

                    if (!isMax) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            WuxiaBeveledButton(
                                text = "Nâng Cấp",
                                tone = if (canUpgrade && !state.isDeceased) {
                                    WuxiaBevelTone.BRASS_GOLD
                                } else {
                                    WuxiaBevelTone.STONE
                                },
                                enabled = !state.isDeceased && canUpgrade,
                                dimmedWhenDisabled = true,
                                leadingIcon = { tint ->
                                    Icon(Icons.Filled.Upgrade, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
                                },
                                fontSize = 11.2f,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                onClick = onUpgrade,
                                modifier = Modifier.testTag("upgrade_estate_button")
                            )
                        }
                    }
                }
            }
        }
    }
}
