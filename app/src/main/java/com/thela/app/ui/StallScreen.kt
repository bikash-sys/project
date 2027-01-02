package com.thela.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thela.app.Spot
import com.thela.app.Stall
import com.thela.app.distanceText
import com.thela.app.priceText

@Composable
fun StallScreen(
    stall: Stall,
    here: Spot?,
    signedIn: Boolean,
    onBack: () -> Unit,
    onSignIn: () -> Unit,
    onComment: (String) -> Unit,
    onRequestRemoval: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var comment by rememberSaveable { mutableStateOf("") }
    var askRemoval by rememberSaveable { mutableStateOf(false) }

    Column(modifier) {
        TopBar(stall.name, onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StallPhoto(stall, stall.latest, Modifier.fillMaxWidth().height(200.dp))
            PriceSign(stall.latest.price, stall.latest.quantity, size = 34.sp)
            Column {
                Text("${stall.food.label}. ${distanceText(stall, here)}.")
                StatusText(stall, detailed = true)
            }

            HorizontalDivider()
            Text("Reviews", style = MaterialTheme.typography.titleLarge)
            stall.reviews.asReversed().forEach { review ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (review.photo != null) StallPhoto(stall, review, Modifier.size(52.dp))
                    Column {
                        Text(review.author, fontWeight = FontWeight.SemiBold)
                        Text(review.text)
                        Text("Paid ${priceText(review.price, review.quantity)}", color = Muted, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            HorizontalDivider()
            Text("Comments", style = MaterialTheme.typography.titleLarge)
            if (stall.comments.isEmpty()) Text("No comments yet. Is the price still right?", color = Muted)
            stall.comments.forEach {
                Column {
                    Text(it.author, fontWeight = FontWeight.SemiBold)
                    Text(it.text)
                }
            }
            if (signedIn) {
                OutlinedTextField(comment, { comment = it }, Modifier.fillMaxWidth(), label = { Text("Add a comment") })
                Button(onClick = { onComment(comment); comment = "" }, enabled = comment.isNotBlank()) { Text("Post comment") }
            } else {
                OutlinedButton(onClick = onSignIn) { Text("Sign in to comment") }
            }

            HorizontalDivider()
            if (stall.removalRequested) {
                Text("Removal requested. An admin will check it.", Modifier.padding(vertical = 12.dp), color = Muted)
            } else {
                TextButton(
                    onClick = { if (signedIn) askRemoval = true else onSignIn() },
                    modifier = Modifier.padding(bottom = 12.dp),
                ) { Text(if (signedIn) "Request removal" else "Is this your stall? Sign in to request removal") }
            }
        }
    }

    if (askRemoval) {
        AlertDialog(
            onDismissRequest = { askRemoval = false },
            title = { Text("Request removal?") },
            text = { Text("An admin will check your request. The stall stays on the map until then.") },
            confirmButton = { Button(onClick = { onRequestRemoval(); askRemoval = false }) { Text("Request removal") } },
            dismissButton = { TextButton(onClick = { askRemoval = false }) { Text("Cancel") } },
        )
    }
}
