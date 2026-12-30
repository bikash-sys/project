package com.thela.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thela.app.Food
import com.thela.app.R
import com.thela.app.STALL_RADIUS_M
import com.thela.app.Spot
import com.thela.app.Stall
import com.thela.app.distanceText
import com.thela.app.matching

/** Metres shown across the width of the map. */
private const val MAP_WIDTH_M = 460f

@Composable
fun MapScreen(stalls: List<Stall>, onOpen: (Stall) -> Unit, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    var food by rememberSaveable { mutableStateOf<Food?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    // The stall tapped on the map moves to the top of the list.
    val shown = stalls.matching(food, query).sortedByDescending { it.id == selectedId }

    val list = rememberLazyListState()
    var listedFor by rememberSaveable { mutableStateOf("") }
    // A new filter or selection starts from the top. Coming back from a stall keeps your place.
    LaunchedEffect(food, query, selectedId) {
        val now = "$food/$query/$selectedId"
        if (listedFor != now) list.scrollToItem(0)
        listedFor = now
    }

    Column(modifier.fillMaxSize()) {
        TextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Search for a dish or stall") },
            leadingIcon = { Glyph(R.drawable.ic_search, null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        )
        FoodChips(food, onPick = { food = it }, allowAll = true)
        StallMap(shown, selectedId, onSelect = { selectedId = it.id }, Modifier.weight(1.1f).fillMaxWidth())
        if (shown.isEmpty()) {
            EmptyMessage(
                "No stalls match nearby",
                "Try another dish, or add the first one yourself.",
                Modifier.weight(1f).fillMaxWidth(),
            ) { Button(onClick = onAdd) { Text("Add a stall") } }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = list) {
                items(shown, key = { it.id }) { stall ->
                    StallRow(stall, highlighted = stall.id == selectedId, onClick = { onOpen(stall) })
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun FoodChips(picked: Food?, onPick: (Food?) -> Unit, allowAll: Boolean, modifier: Modifier = Modifier) {
    val choices: List<Food?> = if (allowAll) listOf(null) + Food.entries else Food.entries
    LazyRow(
        modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = if (allowAll) 16.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(choices) { food ->
            FilterChip(
                selected = picked == food,
                onClick = { onPick(food) },
                label = { Text(food?.label ?: "All food") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CartBlue,
                    selectedLabelColor = Color.White,
                ),
            )
        }
    }
}

@Composable
fun StallRow(stall: Stall, onClick: () -> Unit, highlighted: Boolean = false) = Row(
    Modifier
        .fillMaxWidth()
        .background(if (highlighted) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    StallPhoto(stall, stall.latest, Modifier.size(60.dp))
    Column(Modifier.weight(1f)) {
        Text(stall.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(distanceText(stall), color = Muted, style = MaterialTheme.typography.bodyMedium)
        StatusText(stall)
    }
    PriceSign(stall.latest.price, stall.latest.quantity)
}

/** A drawn stand-in until a real map is chosen. Streets here are not real places. */
@Composable
private fun StallMap(stalls: List<Stall>, selectedId: Int?, onSelect: (Stall) -> Unit, modifier: Modifier) {
    var pan by remember { mutableStateOf(Offset.Zero) }
    val current by rememberUpdatedState(stalls)
    val select by rememberUpdatedState(onSelect)
    val measurer = rememberTextMeasurer()

    Box(modifier) {
        Canvas(
            Modifier
                .fillMaxSize()
                .semantics { contentDescription = "Sample map. Stalls shown: ${stalls.size}. They are also listed below." }
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        val limit = size.width.toFloat()
                        pan = Offset((pan.x + drag.x).coerceIn(-limit, limit), (pan.y + drag.y).coerceIn(-limit, limit))
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val scale = size.width / MAP_WIDTH_M
                        val centre = Offset(size.width / 2f, size.height / 2f) + pan
                        current
                            .map { it to (tap - it.spot.on(centre, scale)).getDistance() }
                            .filter { it.second <= STALL_RADIUS_M * scale }
                            .minByOrNull { it.second }
                            ?.let { select(it.first) }
                    }
                },
        ) {
            val scale = size.width / MAP_WIDTH_M
            val centre = center + pan
            clipped {
                drawStreets(centre, scale)
                stalls.forEach { stall ->
                    val at = stall.spot.on(centre, scale)
                    val chosen = stall.id == selectedId
                    drawCircle(stall.food.color().copy(alpha = if (chosen) 0.45f else 0.22f), STALL_RADIUS_M * scale, at)
                    drawCircle(stall.food.color(), STALL_RADIUS_M * scale, at, style = Stroke((if (chosen) 4 else 2).dp.toPx()))
                    val label = measurer.measure(
                        stall.food.label,
                        TextStyle(color = Ink, fontSize = 13.sp, fontFamily = SignFont),
                    )
                    drawText(label, topLeft = at - Offset(label.size.width / 2f, label.size.height / 2f))
                }
                drawCircle(Color.White, 9.dp.toPx(), centre)
                drawCircle(Ink, 6.dp.toPx(), centre)
            }
        }
        Text(
            "Sample map. The dot is you.",
            Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .background(Color.White, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

private fun Spot.on(centre: Offset, scale: Float) = Offset(centre.x + east * scale, centre.y - north * scale)

private inline fun DrawScope.clipped(crossinline draw: DrawScope.() -> Unit) {
    drawContext.canvas.save()
    drawContext.canvas.clipRect(0f, 0f, size.width, size.height)
    draw()
    drawContext.canvas.restore()
}

private fun DrawScope.drawStreets(centre: Offset, scale: Float) {
    drawRect(MapGround)
    val lane = 105f * scale
    val gap = 12f * scale
    for (column in -8..7) for (row in -8..7) {
        val wide = if (row % 3 == 0) gap * 2 else gap
        drawRoundRect(
            MapBlock,
            topLeft = centre + Offset(column * lane + gap / 2, row * lane + wide / 2),
            size = Size(lane - gap, lane - wide),
            cornerRadius = CornerRadius(4.dp.toPx()),
        )
    }
}
