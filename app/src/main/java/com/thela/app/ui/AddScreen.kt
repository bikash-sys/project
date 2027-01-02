package com.thela.app.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.thela.app.Draft
import com.thela.app.Fix
import com.thela.app.R
import com.thela.app.Stall

@Composable
fun AddScreen(
    draft: Draft,
    here: Fix?,
    location: LocationAccess,
    showMissing: Boolean,
    onChange: (Draft) -> Unit,
    onPost: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestDraft by rememberUpdatedState(draft)
    var noCamera by rememberSaveable { mutableStateOf(false) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { photo ->
        if (photo != null) onChange(latestDraft.copy(photo = photo))
    }
    fun wrong(field: String) = showMissing && field in draft.missing

    Column(modifier) {
        TopBar("Add a stall")
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClickLabel = "Take a photo") {
                        try {
                            camera.launch(null)
                        } catch (_: ActivityNotFoundException) {
                            noCamera = true
                        }
                    },
                Alignment.Center,
            ) {
                val photo = draft.photo
                if (photo == null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Glyph(R.drawable.ic_camera, null)
                        Text("Take a photo")
                    }
                } else {
                    val image = remember(photo) { photo.asImageBitmap() }
                    Image(image, "Your photo. Tap to take another.", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
            if (noCamera) Problem("This phone has no camera app to take the photo with.")
            if (wrong("photo")) Problem("Take a photo of the food or the stall.")

            Text("What did you eat?", style = MaterialTheme.typography.titleLarge)
            FoodChips(draft.food, onPick = { onChange(draft.copy(food = it)) }, allowAll = false)
            if (wrong("food")) Problem("Choose the food.")

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberField("Price in ₹", draft.price, wrong("price"), Modifier.weight(1f)) { onChange(draft.copy(price = it)) }
                NumberField("For how many", draft.quantity, wrong("quantity"), Modifier.weight(1f)) { onChange(draft.copy(quantity = it)) }
            }
            OutlinedTextField(
                draft.review,
                { onChange(draft.copy(review = it)) },
                Modifier.fillMaxWidth(),
                label = { Text("How was it?") },
                isError = wrong("review"),
                supportingText = if (wrong("review")) ({ Text("Write a few words.") }) else null,
            )
            OutlinedTextField(
                draft.name,
                { onChange(draft.copy(name = it)) },
                Modifier.fillMaxWidth(),
                label = { Text("Stall name (optional)") },
                singleLine = true,
            )
            when {
                here?.exact == true ->
                    Text("Location found. The stall will show as a 100 m circle.", color = Muted, style = MaterialTheme.typography.bodyMedium)
                location.ready ->
                    Text("Finding exactly where you are. This is faster outdoors.", color = Muted, style = MaterialTheme.typography.bodyMedium)
                else -> LocationPrompt("Thela needs your exact location to put the stall on the map.", location)
            }
            if (showMissing && here?.exact != true) Problem("Your exact location is still missing.")
            Button(onClick = onPost, Modifier.fillMaxWidth().padding(bottom = 16.dp)) { Text("Add stall") }
        }
    }
}

@Composable
private fun Problem(text: String) =
    Text(text, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)

@Composable
private fun NumberField(label: String, value: String, wrong: Boolean, modifier: Modifier, onChange: (String) -> Unit) =
    OutlinedTextField(
        value,
        { text -> onChange(text.filter { it in '0'..'9' }.take(5)) },
        modifier,
        label = { Text(label) },
        isError = wrong,
        supportingText = if (wrong) ({ Text("Enter a number.") }) else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )

/** Shown when a stall with the same food is already in this area (D08). */
@Composable
fun RepeatDialog(stall: Stall, onAnswer: (Boolean) -> Unit, onDismiss: () -> Unit) = AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Is it this one?") },
    text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StallPhoto(stall, stall.latest, Modifier.fillMaxWidth().height(130.dp))
            Text(stall.name, style = MaterialTheme.typography.titleLarge)
            PriceSign(stall.latest.price, stall.latest.quantity)
            Text("If it is, your review will be added to this stall.", color = Muted)
        }
    },
    confirmButton = { Button(onClick = { onAnswer(true) }) { Text("Yes, this one") } },
    dismissButton = { TextButton(onClick = { onAnswer(false) }) { Text("No, a different stall") } },
)
