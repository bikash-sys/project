package com.thela.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.thela.app.Spot
import com.thela.app.Stall

@Composable
fun DiaryScreen(
    user: String?,
    stalls: List<Stall>,
    here: Spot?,
    onOpen: (Stall) -> Unit,
    onSignIn: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) = Column(modifier) {
    TopBar("Food diary")
    val mine = stalls.filter { stall -> stall.reviews.any { it.author == user } }.asReversed()
    when {
        user == null -> EmptyMessage("Remember what you ate and where", "Sign in to keep a diary of the stalls you add.") {
            Button(onClick = onSignIn) { Text("Sign in") }
        }
        mine.isEmpty() -> EmptyMessage("Nothing here yet", "Add a stall next time you eat something good. It will show up here.") {
            Button(onClick = onAdd) { Text("Add a stall") }
        }
        else -> LazyColumn {
            items(mine, key = { it.id }) { stall ->
                // The diary shows your own latest visit, not someone else's.
                val visit = stall.copy(reviews = stall.reviews.filter { it.author == user })
                StallRow(visit, here, onClick = { onOpen(stall) })
                Text(visit.latest.text, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp))
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun SignInScreen(onBack: () -> Unit, onSignIn: (String) -> Unit, modifier: Modifier = Modifier) = Column(modifier) {
    var name by rememberSaveable { mutableStateOf("") }
    TopBar("Sign in", onBack)
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("You can look around without an account. Adding a stall, commenting and your diary need one.")
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Your name") }, singleLine = true)
        Text("This is a test version. Your name and posts are gone when you close the app.", color = Muted)
        Button(onClick = { onSignIn(name) }, Modifier.fillMaxWidth(), enabled = name.isNotBlank()) { Text("Sign in") }
    }
}
