package com.thela.app.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thela.app.PHOTOS_NEEDED
import com.thela.app.R
import com.thela.app.Review
import com.thela.app.Stall
import com.thela.app.Status
import com.thela.app.priceText

@Composable
fun Glyph(@DrawableRes id: Int, description: String?, modifier: Modifier = Modifier) =
    Icon(painterResource(id), description, modifier)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(title: String, onBack: (() -> Unit)? = null) = TopAppBar(
    title = { Text(title, style = MaterialTheme.typography.titleLarge) },
    navigationIcon = {
        if (onBack != null) IconButton(onClick = onBack) { Glyph(R.drawable.ic_back, "Back") }
    },
)

/** The painted price board: price and quantity always appear together. */
@Composable
fun PriceSign(price: Int, quantity: Int, modifier: Modifier = Modifier, size: TextUnit = 18.sp) = Text(
    priceText(price, quantity),
    modifier = modifier
        .background(Marigold, RoundedCornerShape(4.dp))
        .padding(horizontal = 8.dp, vertical = 3.dp),
    color = Ink,
    fontFamily = SignFont,
    fontSize = size,
    lineHeight = size * 1.2f,
    maxLines = 1,
)

@Composable
fun StatusText(stall: Stall, detailed: Boolean = false) {
    val color = when (stall.status) {
        Status.Verified -> Leaf
        Status.Occasional -> Tamarind
        Status.Unverified -> Muted
    }
    val extra = when {
        !detailed || stall.status != Status.Unverified -> ""
        stall.confirmations >= PHOTOS_NEEDED -> ". Waiting for an admin to check it."
        else -> ". ${stall.confirmations} of $PHOTOS_NEEDED photos from other people."
    }
    Text(stall.status.label + extra, color = color, style = MaterialTheme.typography.labelLarge)
}

@Composable
fun StallPhoto(stall: Stall, review: Review, modifier: Modifier = Modifier) {
    val photo = review.photo
    if (photo != null) {
        val image = remember(photo) { photo.asImageBitmap() }
        Image(image, "Photo of ${stall.name}", modifier.clip(RoundedCornerShape(6.dp)), contentScale = ContentScale.Crop)
    } else {
        Box(modifier.clip(RoundedCornerShape(6.dp)).background(stall.food.color()), Alignment.Center) {
            Text(
                stall.food.label,
                Modifier.padding(2.dp),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun EmptyMessage(title: String, body: String, modifier: Modifier = Modifier, action: @Composable () -> Unit = {}) =
    Column(modifier.padding(24.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(body, Modifier.padding(top = 4.dp, bottom = 16.dp), color = Muted)
        action()
    }
