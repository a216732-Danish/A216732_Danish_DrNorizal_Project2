package com.example.a216732_danish_drnorizal_project2.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.a216732_danish_drnorizal_project2.data.local.FoodItem
import com.example.a216732_danish_drnorizal_project2.data.local.iconForStorage
import com.example.a216732_danish_drnorizal_project2.data.local.statusOf
import com.example.a216732_danish_drnorizal_project2.ui.theme.AppFont

/** Coloured icon for your own drawables */
@Composable
fun AppIcon(@DrawableRes icon: Int, tint: Color, size: Dp) {
    Image(
        painter = painterResource(id = icon),
        contentDescription = null,
        colorFilter = ColorFilter.tint(tint),
        modifier = Modifier.size(size)
    )
}

/** Coloured icon for Material icons */
@Composable
fun AppIcon(icon: ImageVector, tint: Color, size: Dp) {
    Image(
        imageVector = icon,
        contentDescription = null,
        colorFilter = ColorFilter.tint(tint),
        modifier = Modifier.size(size)
    )
}

/** Circle with a Material icon inside */
@Composable
fun IconCircle(icon: ImageVector, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        AppIcon(icon, MaterialTheme.colorScheme.onPrimaryContainer, size * 0.45f)
    }
}

/** Circle with one of your own drawables inside */
@Composable
fun IconCircleRes(@DrawableRes icon: Int, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        AppIcon(icon, MaterialTheme.colorScheme.onPrimaryContainer, size * 0.5f)
    }
}

/** Header with a back arrow, used by screens 2 to 5 */
@Composable
fun ScreenHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            AppIcon(Icons.AutoMirrored.Filled.ArrowBack,
                MaterialTheme.colorScheme.onBackground, 24.dp)
        }
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = AppFont,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

/** Small coloured label: Fresh / Eat soon / Urgent / Used (colours come from the theme) */
@Composable
fun StatusBadge(status: String) {
    val container = when (status) {
        "Fresh" -> MaterialTheme.colorScheme.primaryContainer
        "Eat soon" -> MaterialTheme.colorScheme.tertiaryContainer
        "Urgent" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val content = when (status) {
        "Fresh" -> MaterialTheme.colorScheme.onPrimaryContainer
        "Eat soon" -> MaterialTheme.colorScheme.onTertiaryContainer
        "Urgent" -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(container)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(status, color = content, fontSize = 12.sp,
            fontWeight = FontWeight.Medium, fontFamily = AppFont)
    }
}

/** One food item as a Card. Used by the list screen and the check screen. */
@Composable
fun FoodRow(item: FoodItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .clickable { onClick() }
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconCircleRes(iconForStorage(item.storage), 48.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                Text(item.name, color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 17.sp, fontWeight = FontWeight.Medium, fontFamily = AppFont)
                Text("Stored in ${item.storage}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp, fontFamily = AppFont)
            }
            StatusBadge(statusOf(item))
        }
    }
}

/** Dashed rounded border */
fun Modifier.dashedBorder(color: Color, radius: Dp): Modifier =
    this.drawBehind {
        drawRoundRect(
            color = color,
            cornerRadius = CornerRadius(radius.toPx()),
            style = Stroke(
                width = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 14f))
            )
        )
    }
