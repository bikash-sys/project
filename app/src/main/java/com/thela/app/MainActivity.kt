package com.thela.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.thela.app.ui.AddScreen
import com.thela.app.ui.DiaryScreen
import com.thela.app.ui.Glyph
import com.thela.app.ui.MapScreen
import com.thela.app.ui.RepeatDialog
import com.thela.app.ui.SignInScreen
import com.thela.app.ui.StallScreen
import com.thela.app.ui.ThelaTheme
import com.thela.app.ui.rememberLocationAccess

class MainActivity : ComponentActivity() {
    private val app: ThelaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Thela is always light, so the status bar icons must stay dark even in dark mode.
        val light = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = light, navigationBarStyle = light)
        setContent { ThelaTheme { ThelaApp(app) } }
    }
}

@Composable
fun ThelaApp(app: ThelaViewModel) {
    val screen = app.screen
    val here = app.here?.spot
    val location = rememberLocationAccess(app::located)
    BackHandler(enabled = screen != Screen.Map) { app.back() }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(screen == Screen.Map, { app.go(Screen.Map) }, { Glyph(R.drawable.ic_map, null) }, label = { Text("Map") })
                NavigationBarItem(screen == Screen.Add, { app.goSignedIn(Screen.Add) }, { Glyph(R.drawable.ic_add, null) }, label = { Text("Add") })
                NavigationBarItem(screen == Screen.Diary, { app.go(Screen.Diary) }, { Glyph(R.drawable.ic_diary, null) }, label = { Text("Diary") })
            }
        },
    ) { inner ->
        val fill = Modifier.fillMaxSize().padding(inner).consumeWindowInsets(inner)
        when (screen) {
            Screen.Map -> MapScreen(
                app.stalls,
                here,
                location,
                app.mapView,
                onMapMoved = { app.mapView = it },
                onOpen = { app.go(Screen.Detail(it.id, from = Screen.Map)) },
                onAdd = { app.goSignedIn(Screen.Add) },
                modifier = fill.statusBarsPadding(),
            )
            Screen.Diary -> DiaryScreen(
                app.user,
                app.stalls,
                here,
                onOpen = { app.go(Screen.Detail(it.id, from = Screen.Diary)) },
                onSignIn = { app.goSignedIn(Screen.Diary) },
                onAdd = { app.goSignedIn(Screen.Add) },
                modifier = fill,
            )
            Screen.Add -> {
                AddScreen(app.draft, app.here, location, app.showMissing, { app.draft = it }, app::post, fill.imePadding())
                app.repeats.firstOrNull()?.let { RepeatDialog(it, app::answerRepeat, app::cancelRepeat) }
            }
            is Screen.SignIn -> SignInScreen(app::back, app::signIn, fill.imePadding())
            is Screen.Detail -> app.stalls.find { it.id == screen.stallId }?.let { stall ->
                key(stall.id) {
                    StallScreen(
                        stall,
                        here,
                        signedIn = app.user != null,
                        onBack = app::back,
                        onSignIn = { app.goSignedIn(screen) },
                        onComment = { app.comment(stall.id, it) },
                        onRequestRemoval = { app.requestRemoval(stall.id) },
                        modifier = fill.imePadding(),
                    )
                }
            }
        }
    }
}
