package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GameCatalog
import com.example.model.GameFormulas
import com.example.model.GameState
import com.example.model.MajorRealm
import com.example.ui.theme.JadeTheme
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
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RectangleShape,
        icon = {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = Color(0xFFD97706),
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Bếp Lửa Tiểu Viện",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.majorRealm == MajorRealm.PHAM_TRAN && state.isQiBloodUnlocked) {
                    Surface(
                        color = jade.softSky,
                        shape = RectangleShape,
                        border = BorderStroke(0.8.dp, jade.borderBright.copy(alpha = 0.55f))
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
                                text = "Mỗi 99 tinh chất nấu ăn chuyển hóa +1 Khí Huyết (tối đa 999).",
                                style = MaterialTheme.typography.labelSmall,
                                color = jade.inkMuted
                            )
                        }
                    }
                }

                GameCatalog.cookingRecipes.forEach { recipe ->
                    val estateOk = state.estateLevel >= recipe.minEstateLevel
                    val hasAllIngredients = recipe.ingredients.all { (ingId, reqQty) ->
                        (state.rawIngredients[ingId] ?: 0) >= reqQty
                    }
                    val canCook = !state.isDeceased && estateOk && hasAllIngredients

                    Surface(
                        color = if (canCook) jade.cardElevated else jade.progressTrack.copy(alpha = 0.7f),
                        shape = RectangleShape,
                        border = BorderStroke(
                            0.9.dp,
                            if (canCook) recipe.rarity.color.copy(alpha = 0.75f) else jade.borderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recipe_card_${recipe.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = recipe.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = recipe.rarity.color,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!estateOk) {
                                    Text(
                                        text = "Cần Tiểu Viện C${recipe.minEstateLevel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = jade.statusDanger
                                    )
                                } else {
                                    Button(
                                        onClick = { onCookRecipe(recipe.id) },
                                        enabled = canCook,
                                        shape = RectangleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = jade.glowStart,
                                            contentColor = jade.onGlowText,
                                            disabledContainerColor = jade.progressTrack,
                                            disabledContentColor = jade.inkMuted
                                        ),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("cook_${recipe.id}")
                                    ) {
                                        Icon(Icons.Filled.Restaurant, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Nấu", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                    }
                                }
                            }

                            Text(
                                text = recipe.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            val statParts = buildList {
                                add("+${recipe.satietyRestore.toInt()} Độ No")
                                if (recipe.nutritionEssenceGain > 0.0) add("+${recipe.nutritionEssenceGain.toInt()} Tinh Chất")
                                if (recipe.hpRestore > 0.0) add("+${recipe.hpRestore.toInt()} HP")
                                if (recipe.staminaRestore > 0.0) add("+${recipe.staminaRestore.toInt()} TL")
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
                                    val owned = state.rawIngredients[ingId] ?: 0
                                    val ok = owned >= reqQty
                                    val name = GameCatalog.cookingIngredientById(ingId)?.name ?: ingId
                                    Surface(
                                        color = if (ok) jade.statusSuccess.copy(alpha = 0.12f) else jade.statusDanger.copy(alpha = 0.12f),
                                        shape = RectangleShape,
                                        border = BorderStroke(
                                            0.6.dp,
                                            if (ok) jade.statusSuccess.copy(alpha = 0.45f) else jade.statusDanger.copy(alpha = 0.45f)
                                        )
                                    ) {
                                        Text(
                                            text = "$name: $owned/$reqQty",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                            color = if (ok) jade.statusSuccess else jade.statusDanger,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onGoToMarket()
                },
                shape = RectangleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = jade.goldBtnStart,
                    contentColor = jade.goldBtnText
                ),
                modifier = Modifier.testTag("kitchen_go_market_button")
            ) {
                Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Mua Nguyên Liệu", fontWeight = FontWeight.Bold)
            }
        }
    )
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

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RectangleShape,
        icon = {
            Icon(
                imageVector = Icons.Filled.HomeWork,
                contentDescription = null,
                tint = jade.coinGold,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Tiểu Viện Cấp ${currentDef.level}/10",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = jade.coinGold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = jade.cardElevated,
                    shape = RectangleShape,
                    border = BorderStroke(0.9.dp, jade.coinGold.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "${currentDef.name} (${currentDef.tierGroup})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentDef.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = jade.inkMuted
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Hồi HP +${GameFormulas.formatDecimal(currentDef.hpRegenBonus, 2)}/s • Hồi TL +${GameFormulas.formatDecimal(currentDef.staminaRegenBonus, 2)}/s",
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
                        color = jade.progressTrack,
                        shape = RectangleShape,
                        border = BorderStroke(0.8.dp, jade.borderSubtle)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Kế tiếp (Cấp ${nextDef.level}): ${nextDef.name}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = jade.coinGold
                            )
                            Text(
                                text = "HP +${GameFormulas.formatDecimal(nextDef.hpRegenBonus, 2)}/s • TL +${GameFormulas.formatDecimal(nextDef.staminaRegenBonus, 2)}/s • Tu +${nextDef.cultivationSpeedBonusPct.toInt()}% • No -${nextDef.satietyDecayReductionPct.toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (nextDef.requiredRealm != MajorRealm.PHAM_TRAN) {
                                Text(
                                    text = "Yêu cầu cảnh giới: ${nextDef.requiredRealm.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (realmMet) jade.statusSuccess else jade.statusDanger
                                )
                            }
                            if (nextDef.requiredReputation > 0) {
                                Text(
                                    text = "Yêu cầu Danh Vọng: ${state.reputation}/${nextDef.requiredReputation}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = WuxiaMonoFamily),
                                    color = if (repMet) jade.statusSuccess else jade.statusDanger
                                )
                            }
                            Text(
                                text = "Chi phí: ${GameFormulas.formatCurrencyCompact(cost)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = WuxiaMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (copperMet) jade.coinGold else jade.statusDanger
                            )
                            if (!canUpgrade) {
                                Text(
                                    text = upgradeReason,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = jade.statusDanger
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
        },
        confirmButton = {
            if (!isMax) {
                Button(
                    onClick = onUpgrade,
                    enabled = !state.isDeceased && canUpgrade,
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = jade.coinGold,
                        contentColor = Color(0xFF1E1B18),
                        disabledContainerColor = jade.cardElevated,
                        disabledContentColor = jade.inkMuted
                    ),
                    modifier = Modifier.testTag("upgrade_estate_button")
                ) {
                    Icon(Icons.Filled.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nâng Cấp", fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}
