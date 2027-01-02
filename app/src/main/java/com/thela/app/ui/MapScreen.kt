package com.thela.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.thela.app.Bengaluru
import com.thela.app.Food
import com.thela.app.MapView
import com.thela.app.R
import com.thela.app.Spot
import com.thela.app.Stall
import com.thela.app.distanceText
import com.thela.app.matching

@Composable
fun MapScreen(
    stalls: List<Stall>,
    here: Spot?,
    location: LocationAccess,
    mapView: MapView,
    onMapMoved: (MapView) -> Unit,
    onOpen: (Stall) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var food by rememberSaveable { mutableStateOf<Food?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    // The stall tapped on the map moves to the top of the list.
    val shown = stalls.matching(food, query, near = here ?: Bengaluru).sortedByDescending { it.id == selectedId }

    val list = rememberLazyListState()
    var listedFor by rememberSaveable { mutableStateOf("") }
    // Moving around reorders the list. If you are at the top, stay there so the nearest stall is visible.
    val order = shown.map { it.id }
    val lastOrder = remember { mutableListOf<Int>() }
    SideEffect {
        if (order != lastOrder) {
            if (list.firstVisibleItemIndex == 0 && list.firstVisibleItemScrollOffset == 0) list.requestScrollToItem(0)
            lastOrder.clear()
            lastOrder.addAll(order)
        }
    }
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
        StallMap(shown, selectedId, here, mapView, onMapMoved, onSelect = { selectedId = it.id }, Modifier.weight(1.1f).fillMaxWidth())
        if (!location.ready) {
            LocationPrompt("See which stalls are near you.", location, Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            HorizontalDivider()
        }
        if (shown.isEmpty()) {
            EmptyMessage(
                "No stalls match nearby",
                "Try another dish, or add the first one yourself.",
                Modifier.weight(1f).fillMaxWidth(),
            ) { Button(onClick = onAdd) { Text("Add a stall") } }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = list) {
                items(shown, key = { it.id }) { stall ->
                    StallRow(stall, here, highlighted = stall.id == selectedId, onClick = { onOpen(stall) })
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
fun StallRow(stall: Stall, here: Spot?, onClick: () -> Unit, highlighted: Boolean = false) = Row(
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
        Text(distanceText(stall, here), color = Muted, style = MaterialTheme.typography.bodyMedium)
        StatusText(stall)
    }
    PriceSign(stall.latest.price, stall.latest.quantity)
}
