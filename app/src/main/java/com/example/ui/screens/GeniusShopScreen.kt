package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ArabicNumberFormatter
import com.example.data.model.ShopCatalog
import com.example.data.model.ShopCategory
import com.example.data.model.ShopEquipResult
import com.example.data.model.ShopItem
import com.example.data.model.ShopPurchaseResult
import com.example.data.repository.JourneyOverviewUi
import com.example.ui.components.GoldCoinVectorIcon
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentAvatarIllustration
import com.example.ui.components.ThemeSwatchIllustration
import com.example.ui.components.TitleRibbonIllustration
import com.example.ui.theme.MeadowSuccess
import com.example.ui.theme.MeadowSuccessContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldSoft

@Composable
fun GeniusShopScreen(
    overview: JourneyOverviewUi,
    onBack: () -> Unit,
    onPurchaseItem: (itemId: String, onResult: (ShopPurchaseResult) -> Unit) -> Unit,
    onEquipItem: (itemId: String, onResult: (ShopEquipResult) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedCategoryName by rememberSaveable { mutableStateOf(ShopCategory.AVATAR.name) }
    val selectedCategory = ShopCategory.entries.find { it.name == selectedCategoryName } ?: ShopCategory.AVATAR

    var pendingPurchaseItem by remember { mutableStateOf<ShopItem?>(null) }
    var insufficientCoinsNotice by remember { mutableStateOf<Pair<ShopItem, Int>?>(null) }
    var inlineFeedbackMessage by remember { mutableStateOf<String?>(null) }
    var inlineFeedbackIsPositive by remember { mutableStateOf(true) }

    // Purchase Confirmation Dialog
    pendingPurchaseItem?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingPurchaseItem = null },
            modifier = Modifier.testTag("shop_purchase_confirm_dialog"),
            icon = {
                ShopItemArtwork(
                    item = item,
                    modifier = Modifier.size(64.dp)
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.shop_confirm_purchase_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.shop_confirm_purchase_message_format,
                        item.title,
                        ArabicNumberFormatter.format(item.priceCoins)
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetId = item.id
                        pendingPurchaseItem = null
                        onPurchaseItem(targetId) { result ->
                            when (result) {
                                is ShopPurchaseResult.Success -> {
                                    inlineFeedbackIsPositive = true
                                    inlineFeedbackMessage =
                                        "مبارك! اشتريت «${result.item.title}» بنجاح، يمكنك تفعيله الآن!"
                                }
                                is ShopPurchaseResult.InsufficientCoins -> {
                                    inlineFeedbackIsPositive = false
                                    val missingText = ArabicNumberFormatter.format(result.missingCoins)
                                    inlineFeedbackMessage =
                                        "تحتاج إلى $missingText عملة إضافية! واصل التدريب لتجمعها"
                                    insufficientCoinsNotice = result.item to result.missingCoins
                                }
                                is ShopPurchaseResult.AlreadyOwned -> {
                                    inlineFeedbackIsPositive = true
                                    inlineFeedbackMessage = "أنت تملك «${result.item.title}» بالفعل!"
                                }
                                ShopPurchaseResult.ItemNotFound -> Unit
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("shop_purchase_confirm_button")
                ) {
                    Text(
                        text = stringResource(R.string.shop_confirm_purchase_button),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingPurchaseItem = null },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("shop_purchase_cancel_button")
                ) {
                    Text(text = stringResource(R.string.shop_cancel_button))
                }
            }
        )
    }

    // Encouraging Insufficient Coins Dialog
    insufficientCoinsNotice?.let { (item, missingCoins) ->
        AlertDialog(
            onDismissRequest = { insufficientCoinsNotice = null },
            modifier = Modifier.testTag("shop_insufficient_coins_dialog"),
            icon = {
                GoldCoinVectorIcon(modifier = Modifier.size(48.dp))
            },
            title = {
                Text(
                    text = stringResource(R.string.shop_insufficient_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(
                            R.string.shop_insufficient_message_format,
                            ArabicNumberFormatter.format(missingCoins)
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("shop_insufficient_message_text")
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { insufficientCoinsNotice = null },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("shop_insufficient_ok_button")
                ) {
                    Text(
                        text = stringResource(R.string.shop_insufficient_ok),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    val categoryItems = remember(selectedCategory) {
        ShopCatalog.itemsForCategory(selectedCategory)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("genius_shop_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("shop_items_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar + Gold Coins Balance
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("shop_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.practice_back_description),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(R.string.shop_screen_title),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.shop_screen_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Prominent Gold Coins Balance Pill
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = StarGoldSoft,
                            border = BorderStroke(1.5.dp, StarGold),
                            modifier = Modifier.testTag("shop_gold_coins_balance")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GoldCoinVectorIcon(modifier = Modifier.size(22.dp))
                                Text(
                                    text = ArabicNumberFormatter.format(overview.goldCoins),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF6B3E00)
                                )
                            }
                        }
                    }

                    // Helpful earning hint strip
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.shop_how_to_earn_hint),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Inline Feedback Banner (purchase success / equip confirmation / insufficient coins)
            inlineFeedbackMessage?.let { feedback ->
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (inlineFeedbackIsPositive) MeadowSuccessContainer else StarGoldSoft,
                        border = BorderStroke(
                            1.2.dp,
                            if (inlineFeedbackIsPositive) MeadowSuccess.copy(alpha = 0.5f)
                            else StarGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shop_feedback_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (inlineFeedbackIsPositive) Icons.Rounded.CheckCircle
                                else Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = if (inlineFeedbackIsPositive) MeadowSuccess else Color(0xFFB26A00),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = feedback,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (inlineFeedbackIsPositive) Color(0xFF0A472A) else Color(0xFF5C3A00)
                            )
                        }
                    }
                }
            }

            // 3 Shop Category Tabs («الشخصيات» / «الألوان والخلفيات» / «الألقاب والأوسمة»)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShopCategoryTab(
                        label = stringResource(R.string.shop_tab_avatars),
                        selected = selectedCategory == ShopCategory.AVATAR,
                        onClick = { selectedCategoryName = ShopCategory.AVATAR.name },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shop_tab_avatars")
                    )
                    ShopCategoryTab(
                        label = stringResource(R.string.shop_tab_themes),
                        selected = selectedCategory == ShopCategory.THEME,
                        onClick = { selectedCategoryName = ShopCategory.THEME.name },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shop_tab_themes")
                    )
                    ShopCategoryTab(
                        label = stringResource(R.string.shop_tab_titles),
                        selected = selectedCategory == ShopCategory.TITLE,
                        onClick = { selectedCategoryName = ShopCategory.TITLE.name },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shop_tab_titles")
                    )
                }
            }

            // Shop Item Cards
            items(categoryItems, key = { it.id }) { item ->
                val isOwned = item.id in overview.ownedShopItemIds
                val isEquipped = when (item.category) {
                    ShopCategory.AVATAR -> overview.selectedAvatarId == item.id
                    ShopCategory.THEME -> overview.selectedThemeId == item.id
                    ShopCategory.TITLE -> overview.selectedTitleId == item.id
                }

                ShopItemCard(
                    item = item,
                    isOwned = isOwned,
                    isEquipped = isEquipped,
                    onBuyClick = {
                        if (overview.goldCoins < item.priceCoins) {
                            val missing = item.priceCoins - overview.goldCoins
                            val missingFormatted = ArabicNumberFormatter.format(missing)
                            inlineFeedbackIsPositive = false
                            inlineFeedbackMessage =
                                "تحتاج إلى $missingFormatted عملة إضافية! واصل التدريب لتجمعها"
                            insufficientCoinsNotice = item to missing
                        } else {
                            pendingPurchaseItem = item
                        }
                    },
                    onEquipClick = {
                        onEquipItem(item.id) { result ->
                            if (result is ShopEquipResult.Success) {
                                inlineFeedbackIsPositive = true
                                inlineFeedbackMessage = "تم تفعيل «${result.item.title}» بنجاح!"
                            }
                        }
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ShopCategoryTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 0.dp else 1.2.dp,
            color = if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant
        ),
        tonalElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun ShopItemCard(
    item: ShopItem,
    isOwned: Boolean,
    isEquipped: Boolean,
    onBuyClick: () -> Unit,
    onEquipClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (isEquipped) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isEquipped) 2.dp else 1.2.dp,
            color = if (isEquipped) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        tonalElevation = if (isEquipped) 2.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_item_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ShopItemArtwork(
                        item = item,
                        modifier = Modifier.size(64.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        when {
                            isEquipped -> StatusPill(
                                text = stringResource(R.string.shop_equipped_badge),
                                containerColor = MeadowSuccessContainer,
                                contentColor = Color(0xFF0A472A)
                            )
                            isOwned -> StatusPill(
                                text = stringResource(R.string.shop_owned_badge),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            else -> Surface(
                                shape = RoundedCornerShape(50),
                                color = StarGoldSoft,
                                border = BorderStroke(1.dp, StarGold.copy(alpha = 0.7f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    GoldCoinVectorIcon(modifier = Modifier.size(16.dp))
                                    Text(
                                        text = if (item.priceCoins == 0) {
                                            stringResource(R.string.shop_free_badge)
                                        } else {
                                            ArabicNumberFormatter.format(item.priceCoins)
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF6B3E00)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Bottom Action Row (full 48dp touch target)
            when {
                isEquipped -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MeadowSuccessContainer,
                        border = BorderStroke(1.dp, MeadowSuccess.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("shop_item_equipped_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MeadowSuccess,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.shop_equipped_badge),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0A472A)
                            )
                        }
                    }
                }

                isOwned -> {
                    OutlinedButton(
                        onClick = onEquipClick,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("shop_item_equip_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.shop_equip_button),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                else -> {
                    Button(
                        onClick = onBuyClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("shop_item_buy_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${stringResource(R.string.shop_buy_button)} • ${
                                stringResource(
                                    R.string.shop_price_coins_format,
                                    ArabicNumberFormatter.format(item.priceCoins)
                                )
                            }",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopItemArtwork(
    item: ShopItem,
    modifier: Modifier = Modifier
) {
    when (item.category) {
        ShopCategory.AVATAR -> StudentAvatarIllustration(
            avatarId = item.id,
            modifier = modifier,
            showLetterBadge = false
        )
        ShopCategory.THEME -> ThemeSwatchIllustration(
            themeId = item.id,
            modifier = modifier
        )
        ShopCategory.TITLE -> TitleRibbonIllustration(
            titleId = item.id,
            modifier = modifier
        )
    }
}
