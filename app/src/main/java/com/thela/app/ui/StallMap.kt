package com.thela.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.thela.app.MapView
import com.thela.app.R
import com.thela.app.STALL_RADIUS_M
import com.thela.app.Spot
import com.thela.app.Stall
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression.get
import org.maplibre.android.style.expressions.Expression.literal
import org.maplibre.android.style.expressions.Expression.switchCase
import org.maplibre.android.style.expressions.Expression.toColor
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonOptions
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon

/** Free street map from OpenFreeMap, using OpenStreetMap data. No key needed. */
private const val STYLE_URL = "https://tiles.openfreemap.org/styles/positron"

private const val CIRCLES = "stall-circles"
private const val LABELS = "stall-labels"
private const val ME = "me"

@Composable
fun StallMap(
    stalls: List<Stall>,
    selectedId: Int?,
    here: Spot?,
    view: MapView,
    onMoved: (MapView) -> Unit,
    onSelect: (Stall) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val shown by rememberUpdatedState(stalls)
    val select by rememberUpdatedState(onSelect)
    val moved by rememberUpdatedState(onMoved)

    var map by remember { mutableStateOf<MapLibreMap?>(null) }
    var style by remember { mutableStateOf<Style?>(null) }
    var failed by remember { mutableStateOf(false) }

    val native = remember {
        MapLibre.getInstance(context)
        val options = MapLibreMapOptions.createFromAttributes(context)
            .textureMode(true)
            .rotateGesturesEnabled(false)
            .tiltGesturesEnabled(false)
            .camera(view.camera())
        org.maplibre.android.maps.MapView(context, options)
    }

    DisposableEffect(native) {
        var open = true
        native.addOnDidFailLoadingMapListener { if (open) failed = true }
        native.getMapAsync { ready ->
            if (!open) return@getMapAsync
            map = ready
            ready.addOnCameraIdleListener {
                val at = ready.cameraPosition
                at.target?.let { moved(MapView(Spot(it.latitude, it.longitude), at.zoom)) }
            }
            ready.addOnMapClickListener { tap ->
                val spot = Spot(tap.latitude, tap.longitude)
                // Zoomed out, a circle is tiny, so also accept taps close to it on the screen.
                val finger = 24 * context.resources.displayMetrics.density * ready.projection.getMetersPerPixelAtLatitude(tap.latitude)
                val reach = maxOf(STALL_RADIUS_M, finger)
                shown.minByOrNull { it.spot.distanceTo(spot) }
                    ?.takeIf { it.spot.distanceTo(spot) <= reach }
                    ?.let(select)
                true
            }
        }
        // Joining late replays the earlier events, so the map always gets create, start and resume.
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> native.onCreate(null)
                Lifecycle.Event.ON_START -> native.onStart()
                Lifecycle.Event.ON_RESUME -> native.onResume()
                Lifecycle.Event.ON_PAUSE -> native.onPause()
                Lifecycle.Event.ON_STOP -> native.onStop()
                else -> {}
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            open = false
            lifecycle.removeObserver(observer)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) native.onPause()
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) native.onStop()
            native.onDestroy()
        }
    }

    fun load() {
        failed = false
        map?.setStyle(Style.Builder().fromUri(STYLE_URL)) {
            it.addStallLayers()
            style = it
        }
    }
    LaunchedEffect(map) { load() }

    LaunchedEffect(style, stalls, selectedId) {
        style?.getSourceAs<GeoJsonSource>(CIRCLES)?.setGeoJson(FeatureCollection.fromFeatures(stalls.map { it.area(selectedId) }))
        style?.getSourceAs<GeoJsonSource>(LABELS)?.setGeoJson(FeatureCollection.fromFeatures(stalls.map { it.label() }))
    }
    LaunchedEffect(style, here) {
        val dot = listOfNotNull(here).map { Feature.fromGeometry(it.point()) }
        style?.getSourceAs<GeoJsonSource>(ME)?.setGeoJson(FeatureCollection.fromFeatures(dot))
    }
    // The app moves the map when the first location arrives.
    LaunchedEffect(map, view) {
        val now = map?.cameraPosition?.target ?: return@LaunchedEffect
        if (Spot(now.latitude, now.longitude).distanceTo(view.centre) > 5) {
            map?.animateCamera(CameraUpdateFactory.newCameraPosition(view.camera()))
        }
    }

    Box(modifier) {
        AndroidView({ native }, Modifier.fillMaxSize()) {
            it.contentDescription = "Map. Stalls shown: ${stalls.size}. They are also listed below."
        }
        Text(
            "Sample stalls, not real ones",
            Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .background(Color.White, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelMedium,
        )
        if (here != null) {
            SmallFloatingActionButton(
                onClick = { map?.animateCamera(CameraUpdateFactory.newCameraPosition(MapView(here, 15.5).camera())) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                containerColor = Color.White,
                contentColor = CartBlue,
            ) { Glyph(R.drawable.ic_locate, "Show where I am") }
        }
        if (failed) {
            Column(
                Modifier.align(Alignment.Center).background(Color.White, RoundedCornerShape(8.dp)).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("The map could not load. Check your internet.")
                Button(onClick = ::load, Modifier.padding(top = 8.dp)) { Text("Try again") }
            }
        }
    }
}

private fun MapView.camera() =
    CameraPosition.Builder().target(LatLng(centre.lat, centre.lon)).zoom(zoom).build()

private fun Spot.point() = Point.fromLngLat(lon, lat)

private fun Stall.area(selectedId: Int?) =
    Feature.fromGeometry(Polygon.fromLngLats(listOf(spot.circle(STALL_RADIUS_M).map { it.point() }))).apply {
        addStringProperty("color", "#%06X".format(food.color().toArgb() and 0xFFFFFF))
        addBooleanProperty("chosen", id == selectedId)
    }

private fun Stall.label() = Feature.fromGeometry(spot.point()).apply { addStringProperty("food", food.label) }

private fun Style.addStallLayers() {
    // Zero tolerance stops the map from cutting corners off the circles.
    val smooth = GeoJsonOptions().withTolerance(0f)
    listOf(CIRCLES, LABELS, ME).forEach { addSource(GeoJsonSource(it, smooth)) }
    val color = toColor(get("color"))
    addLayer(
        FillLayer("$CIRCLES-fill", CIRCLES).withProperties(
            fillColor(color),
            fillOpacity(switchCase(get("chosen"), literal(0.45f), literal(0.22f))),
        ),
    )
    addLayer(
        LineLayer("$CIRCLES-edge", CIRCLES).withProperties(
            lineColor(color),
            lineWidth(switchCase(get("chosen"), literal(4f), literal(2f))),
        ),
    )
    addLayer(
        CircleLayer("$ME-dot", ME).withProperties(
            circleRadius(6f),
            circleColor(Ink.toArgb()),
            circleStrokeColor(Color.White.toArgb()),
            circleStrokeWidth(3f),
        ),
    )
    addLayer(
        SymbolLayer("$LABELS-text", LABELS).withProperties(
            textField(get("food")),
            textFont(arrayOf("Noto Sans Bold")),
            textSize(13f),
            textColor(Ink.toArgb()),
            textHaloColor(Color.White.toArgb()),
            textHaloWidth(1.5f),
            textAllowOverlap(true),
        ),
    )
}
