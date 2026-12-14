package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DueAmber
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCosmicColors
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.NovaVioletBright
import com.example.ui.theme.PaidEmerald
import com.example.ui.util.CurrencyFormatter
import com.example.ui.viewmodel.SummaryMetrics
import kotlin.math.roundToInt

@Composable
fun SummaryHeroCard(
    summary: SummaryMetrics,
    modifier: Modifier = Modifier
) {
    val cosmicColors = LocalCosmicColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = summary.collectionProgress,
        animationSpec = spring(stiffness = 280f),
        label = "collection_progress"
    )
    val percentText = "${(animatedProgress * 100f).roundToInt()}%"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("summary_hero_card")
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(cosmicColors.heroStart, cosmicColors.heroEnd)
                )
            )
            .border(
                width = 1.dp,
                color = NovaViolet.copy(alpha = 0.45f),
                shape = RoundedCornerShape(24.dp)
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NovaViolet.copy(alpha = 0.30f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.14f),
                        radius = size.width * 0.58f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.14f),
                    radius = size.width * 0.58f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.12f, size.height * 0.92f),
                        radius = size.width * 0.42f
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.92f),
                    radius = size.width * 0.42f
                )
            }
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HourglassTop,
                            contentDescription = null,
                            tint = DueAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.summary_remaining_due)} · ${stringResource(R.string.summary_remaining_due_en)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFE7DAFF)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = CurrencyFormatter.formatTaka(summary.remainingDue),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 34.sp
                        ),
                        color = if (summary.remainingDue > 0.009) DueAmber else PaidEmerald,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("summary_remaining_due_amount")
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(
                        1.dp,
                        NovaVioletBright.copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = "$percentText আদায়",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = NovaVioletBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Progress track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceAtLeast(if (summary.totalReceivable > 0) 0.02f else 0f))
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(NovaViolet, PaidEmerald)
                            )
                        )
                )
            }

            // Two metric tiles: মোট পাবো & মোট পেয়েছি
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroMetricTile(
                    titleBn = stringResource(R.string.summary_total_receivable),
                    titleEn = stringResource(R.string.summary_total_receivable_en),
                    amountText = CurrencyFormatter.formatTaka(summary.totalReceivable),
                    accentColor = Color.White,
                    iconTint = NovaVioletBright,
                    icon = Icons.Rounded.AccountBalanceWallet,
                    testTag = "summary_total_receivable_amount",
                    modifier = Modifier.weight(1f)
                )
                HeroMetricTile(
                    titleBn = stringResource(R.string.summary_total_received),
                    titleEn = stringResource(R.string.summary_total_received_en),
                    amountText = CurrencyFormatter.formatTaka(summary.totalReceived),
                    accentColor = PaidEmerald,
                    iconTint = PaidEmerald,
                    icon = Icons.Rounded.ArrowDownward,
                    testTag = "summary_total_received_amount",
                    modifier = Modifier.weight(1f)
                )
            }

            // Footer status strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "বাকি আছে: ${summary.dueCount}টি স্কোয়াড",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFFD48A)
                )
                Text(
                    text = "পরিশোধিত: ${summary.paidCount}টি · মোট ${summary.totalCount}টি",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFD5C7F2)
                )
            }
        }
    }
}

@Composable
private fun HeroMetricTile(
    titleBn: String,
    titleEn: String,
    amountText: String,
    accentColor: Color,
    iconTint: Color,
    icon: ImageVector,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(
            width = 1.dp,
            color = NovaVioletBright.copy(alpha = 0.22f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = titleBn,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = titleEn,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBB8EE),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}
