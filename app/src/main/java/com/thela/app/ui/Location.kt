package com.thela.app.ui

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.thela.app.Fix
import com.thela.app.Spot

/** [ready] means exact location is allowed and switched on. Otherwise [fix] asks for whatever is missing. */
class LocationAccess(val ready: Boolean, val action: String, val fix: () -> Unit)

private const val UPDATE_MS = 4000L
private const val STALE_NS = 120_000_000_000L

/** Follows the phone's location while Thela is open and allowed to. It never runs in the background. */
@Composable
fun rememberLocationAccess(onFix: (Fix) -> Unit): LocationAccess {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val manager = remember { context.getSystemService(Context.LOCATION_SERVICE) as LocationManager }
    val report by rememberUpdatedState(onFix)

    var precise by remember { mutableStateOf(context.has(ACCESS_FINE_LOCATION)) }
    var rough by remember { mutableStateOf(context.has(ACCESS_COARSE_LOCATION)) }
    var switchedOn by remember { mutableStateOf(manager.on()) }
    // Android stops showing its question after two refusals. Then only its settings page helps.
    var refusedForGood by rememberSaveable { mutableStateOf(false) }

    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        precise = context.has(ACCESS_FINE_LOCATION)
        rough = context.has(ACCESS_COARSE_LOCATION)
        refusedForGood = !precise && activity?.shouldShowRequestPermissionRationale(ACCESS_FINE_LOCATION) == false
    }

    LifecycleResumeEffect(Unit) {
        // Either may have been changed in Settings while Thela was hidden.
        precise = context.has(ACCESS_FINE_LOCATION)
        rough = context.has(ACCESS_COARSE_LOCATION)
        switchedOn = manager.on()
        onPauseOrDispose {}
    }

    LifecycleResumeEffect(precise, rough, switchedOn) {
        val listener = if (switchedOn && (precise || rough)) manager.follow { report(it) } else null
        onPauseOrDispose { listener?.let(manager::removeUpdates) }
    }

    return LocationAccess(
        ready = precise && switchedOn,
        action = when {
            !precise && refusedForGood -> "Open settings"
            !precise -> "Use my location"
            else -> "Turn on location"
        },
    ) {
        when {
            !precise && refusedForGood -> context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
            )
            !precise -> ask.launch(arrayOf(ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION))
            else -> context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
        }
    }
}

@Composable
fun LocationPrompt(why: String, location: LocationAccess, modifier: Modifier = Modifier) = Row(
    modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    Text(why, Modifier.weight(1f))
    Button(onClick = location.fix) { Text(location.action) }
}

private fun Context.has(permission: String) = checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

private fun LocationManager.on() =
    if (Build.VERSION.SDK_INT >= 28) isLocationEnabled
    else isProviderEnabled(LocationManager.GPS_PROVIDER) || isProviderEnabled(LocationManager.NETWORK_PROVIDER)

@SuppressLint("MissingPermission") // Only called once a location permission is granted.
private fun LocationManager.follow(onFix: (Fix) -> Unit): LocationListener {
    var best: Location? = null
    fun consider(new: Location) {
        val old = best
        val ageNs = new.elapsedRealtimeNanos - (old?.elapsedRealtimeNanos ?: 0L)
        // Several sources report at once. Keep the sharper one unless it is getting old.
        if (old != null && new.accuracy > old.accuracy * 1.5f && ageNs < 15_000_000_000L) return
        best = new
        onFix(Fix(Spot(new.latitude, new.longitude), if (new.hasAccuracy()) new.accuracy else 1000f))
    }
    val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) = consider(location)
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
        @Deprecated("Needed on Android 9 and older")
        override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
    }
    val wanted = listOf("fused", LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
    wanted.filter { it in allProviders }.forEach { provider ->
        try {
            getLastKnownLocation(provider)
                ?.takeIf { SystemClock.elapsedRealtimeNanos() - it.elapsedRealtimeNanos < STALE_NS }
                ?.let(::consider)
            requestLocationUpdates(provider, UPDATE_MS, 3f, listener, Looper.getMainLooper())
        } catch (_: SecurityException) {
            // GPS needs exact location on older phones. The other sources still work.
        }
    }
    return listener
}
