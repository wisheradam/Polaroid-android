package com.instantroom.ui

import android.animation.ValueAnimator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.instantroom.R
import com.instantroom.core.*
import com.instantroom.data.CartridgeEntity
import com.instantroom.data.Settings
import kotlinx.coroutines.delay

private val FilmSurface = Color(0xFF18201D)
private val FilmStage = Color(0xFF242B27)
private val FilmInk = Color(0xFFF6F1E6)
private val FilmAction = Color(0xFFC5D8C7)

private val ManualStage.instruction: String
    get() = when (this) {
        ManualStage.LOCKED -> "Slide the film door release"
        ManualStage.UNLOCKED -> "Open film door"
        ManualStage.OPEN -> "Pull the old cartridge"
        ManualStage.EXTRACTING -> "Remove the old cartridge"
        ManualStage.SELECT -> "Choose your film"
        ManualStage.CARTON_CLOSED -> "Open the vintage carton"
        ManualStage.OPENING -> "Lift the flap"
        ManualStage.REVEAL -> "Pull the cartridge tab"
        ManualStage.PARTIAL_EXTRACTION -> "Continue extraction"
        ManualStage.EXTRACTED -> "Prepare cartridge"
        ManualStage.READY_TO_INSERT -> "Align cartridge with guides"
        ManualStage.ALIGNED -> "Slide cartridge in"
        ManualStage.PARTIAL_INSERTION -> "Seat cartridge fully"
        ManualStage.SEATED -> "Close film door"
        ManualStage.CLOSING -> "Retry locking film door"
    }

@Composable
internal fun ManualFilmScreen(
    vm: RoomViewModel,
    load: ManualLoad,
    cartridge: CartridgeEntity?,
    settings: Settings,
    resumed: Boolean
) {
    var confirmRelease by rememberSaveable(load.operationId) { mutableStateOf(false) }
    var confirmCancel by rememberSaveable(load.operationId) { mutableStateOf(false) }
    var committing by remember(load, resumed) { mutableStateOf(load.stage == ManualStage.CLOSING && resumed) }
    val motionMillis = if (ValueAnimator.areAnimatorsEnabled()) 200 else 0
    val stage = load.stage
    val oldStock = cartridge?.let { FilmStock(FilmFormat.valueOf(it.format), Appearance.valueOf(it.appearance)) }
    val film = load.stock ?: oldStock
    val cancel = {
        if (stage == ManualStage.LOCKED) vm.cancelManualLoad(load)
        else if (stage != ManualStage.CLOSING) confirmCancel = true
    }
    val advance = advance@{
        if (!resumed) return@advance
        if (stage == ManualStage.LOCKED && (cartridge?.remaining ?: 0) > 0) confirmRelease = true
        else vm.advanceManualLoad(load)
    }

    BackHandler { cancel() }
    LaunchedEffect(load, resumed) {
        if (stage == ManualStage.CLOSING && resumed) {
            delay(motionMillis.toLong())
            vm.completeManualLoad(load)
            committing = false
        }
    }
    val scroll = key(stage == ManualStage.SELECT) { rememberScrollState() }
    Column(
        Modifier.fillMaxSize().background(FilmSurface).verticalScroll(scroll)
            .padding(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            when {
                stage.isUnboxing -> "Unbox film"
                stage == ManualStage.SELECT -> "Choose your film"
                else -> "Load film"
            },
            color = FilmInk, style = MaterialTheme.typography.headlineMedium
        )
        Text("${finishName(settings.cameraColor)} · ${cartridge?.remaining ?: 0} shots remaining", color = FilmAction,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        if (stage == ManualStage.SELECT) {
            Text("Choose a carton to open · 10 exposures", color = FilmInk)
            FilmStock.catalog.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { stock ->
                        FilmChoice(stock, Modifier.weight(1f)) { vm.selectManualFilm(load, stock) }
                    }
                }
            }
        }
        if (stage != ManualStage.SELECT) {
            Text(stage.instruction, color = FilmInk, style = MaterialTheme.typography.titleMedium)
            if (stage.isUnboxing) {
                Text("${film?.format?.label} / ${film?.appearance?.label}", color = FilmAction)
                UnboxingStage(requireNotNull(film), stage, motionMillis)
                Text("${stage.ordinal - ManualStage.CARTON_CLOSED.ordinal + 1} / 6", color = FilmAction)
            } else {
                FilmMechanism(stage, film, settings, motionMillis, advance)
            }
            Button(
                onClick = {
                    if (stage == ManualStage.CLOSING) vm.completeManualLoad(load)
                    else advance()
                },
                enabled = resumed && !committing,
                colors = ButtonDefaults.buttonColors(containerColor = FilmAction, contentColor = FilmSurface),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("advance-film")
            ) {
                Text(if (committing) "Securing the compartment…" else stage.instruction)
            }
        }
        if (stage.isUnboxing || stage == ManualStage.PARTIAL_INSERTION) {
            TextButton(onClick = { vm.reviseManualLoad(load) }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (stage.isUnboxing) "Return to film selection" else "Realign cartridge", color = FilmAction)
            }
        }
        if (stage != ManualStage.CLOSING) {
            TextButton(onClick = cancel, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancel loading", color = FilmAction)
            }
        }
    }
    if (confirmRelease) {
        AlertDialog(
            onDismissRequest = { confirmRelease = false },
            title = { Text("Replace this cartridge?") },
            text = { Text("Replacing it will discard ${cartridge?.remaining} remaining exposures. Saved photos stay in the archive.") },
            confirmButton = { TextButton(onClick = {
                confirmRelease = false
                vm.advanceManualLoad(load)
            }) { Text("Release film door") } },
            dismissButton = { TextButton(onClick = { confirmRelease = false }) { Text("Keep film") } }
        )
    }
    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text("Cancel film loading?") },
            text = { Text("Return the previous cartridge to the compartment and close the door. The remaining exposures will be kept.") },
            confirmButton = { TextButton(onClick = {
                confirmCancel = false
                vm.cancelManualLoad(load)
            }) { Text("Close and keep previous film") } },
            dismissButton = { TextButton(onClick = { confirmCancel = false }) { Text("Continue loading") } }
        )
    }
}

private fun finishName(color: CameraColor) = when (color) {
    CameraColor.RED -> "Blush"
    CameraColor.BLACK -> "Graphite"
    CameraColor.SPECTRUM -> "Ivory"
    else -> "White"
}

@Composable
private fun FilmChoice(stock: FilmStock, modifier: Modifier, select: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(FilmStage)
            .clickable(role = Role.Button, onClick = select)
            .testTag("film-${stock.assetKey}").padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
            StockArtwork(stock, "carton", Modifier.fillMaxSize())
        }
        Text(stock.format.label, style = MaterialTheme.typography.titleSmall, color = FilmInk)
        Text(stock.appearance.label, style = MaterialTheme.typography.bodySmall, color = FilmInk)
        Text("10 exposures", style = MaterialTheme.typography.labelSmall, color = FilmAction)
    }
}

@Composable
private fun StockArtwork(stock: FilmStock, kind: String, modifier: Modifier) {
    val context = LocalContext.current
    val id = remember(context, stock, kind) {
        context.resources.getIdentifier("film_${kind}_${stock.assetKey}", "drawable", context.packageName)
    }
    if (id != 0) {
        Image(painterResource(id), null, modifier, contentScale = ContentScale.Fit)
    } else if (kind == "carton") {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text("Artwork unavailable", color = FilmInk, style = MaterialTheme.typography.labelSmall)
        }
    } else if (kind == "pack") {
        Box(modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF363936)))
    }
}

@Composable
private fun UnboxingStage(stock: FilmStock, stage: ManualStage, duration: Int) {
    val index = stage.ordinal - ManualStage.CARTON_CLOSED.ordinal
    val cassetteTop = listOf(240f, 240f, 185f, 110f, 5f, 120f)
    val cassette = remember(stock) { androidx.compose.animation.core.Animatable(cassetteTop[index]) }
    val carton = remember(stock) { androidx.compose.animation.core.Animatable(if (index == 5) 400f else 230f) }
    val hinge by animateFloatAsState(if (index == 0) 0f else 112f, tween(duration), label = "Carton flap")
    LaunchedEffect(index) { cassette.animateTo(cassetteTop[index], tween(duration)) }
    LaunchedEffect(index) { carton.animateTo(if (index == 5) 400f else 230f, tween(duration)) }
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(353f / 500).clip(RoundedCornerShape(14.dp)).background(FilmStage)) {
        val unit = maxWidth / 353
        if (index > 0) StockArtwork(stock, "pack", Modifier.offset(unit * 86.644f, unit * cassette.value)
            .size(unit * 179.712f, unit * 201.6f))
        StockArtwork(stock, "carton", Modifier.offset(unit * 76.66f, unit * carton.value)
            .size(unit * 199.68f, unit * 224))
        val flapHeight = 26.88f
        StockArtwork(stock, "flap", Modifier.offset(unit * 100.66f, unit * (carton.value - flapHeight))
            .size(unit * 160f, unit * flapHeight)
            .graphicsLayer { rotationX = hinge; transformOrigin = TransformOrigin(.5f, 1f) })
    }
}

@Composable
internal fun FilmReleaseControl(modifier: Modifier, enabled: Boolean, release: () -> Unit) {
    val onRelease by rememberUpdatedState(release)
    var travel by remember { mutableFloatStateOf(0f) }
    Box(modifier.size(64.dp, 48.dp)
        .semantics { contentDescription = "Film door release" }
        .clickable(enabled = enabled, role = Role.Button, onClick = release)
        .pointerInput(enabled) {
            if (enabled) detectDragGestures(
                onDragStart = { travel = 0f },
                onDragCancel = { travel = 0f },
                onDragEnd = {
                    if (travel > 20.dp.toPx()) onRelease()
                    travel = 0f
                },
                onDrag = { change, delta ->
                    change.consume()
                    travel = (travel + delta.x).coerceIn(0f, 20.dp.toPx() * 1.3f)
                }
            )
        }, contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.film_slider), null, Modifier.width(52.dp).graphicsLayer {
            translationX = travel * .25f
        })
    }
}

@Composable
private fun FilmMechanism(
    stage: ManualStage,
    stock: FilmStock?,
    settings: Settings,
    duration: Int,
    advance: () -> Unit
) {
    val finish = cameraFinish(CameraStyle.ONE_AND_ONLY, settings.cameraColor)
    val doorOpen = stage in ManualStage.OPEN..ManualStage.SEATED
    val door by animateFloatAsState(if (doorOpen) 0f else -78f, tween(duration), label = "Door hinge")
    val insertion = when (stage) {
        ManualStage.ALIGNED -> 105f
        ManualStage.PARTIAL_INSERTION, ManualStage.EXTRACTING -> 52f
        else -> 5f
    }
    val y by animateFloatAsState(insertion, tween(duration), label = "Cassette guide position")
    val direction = when (stage) {
        ManualStage.LOCKED -> 1
        ManualStage.OPEN, ManualStage.EXTRACTING -> 2
        ManualStage.ALIGNED, ManualStage.PARTIAL_INSERTION -> -2
        else -> 0
    }
    val drag = Modifier.pointerInput(stage) {
        var travel = 0f
        detectDragGestures(
            onDragStart = { travel = 0f },
            onDragEnd = { if (direction != 0 && travel * direction.compareTo(0) > 36.dp.toPx()) advance() },
            onDrag = { change, amount ->
                if (direction != 0) {
                    change.consume()
                    travel += if (direction == 1) amount.x else amount.y
                }
            }
        )
    }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(finish.body).padding(12.dp)) {
        Box(Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(9.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF464746), Color(0xFF161717))))
            .then(if (stage == ManualStage.LOCKED) drag.clickable(role = Role.Button, onClick = advance) else Modifier),
            contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.film_slider), "Film door release slider", Modifier.width(112.dp))
        }
        Spacer(Modifier.height(8.dp))
        BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(333f / 240)
            .clip(RoundedCornerShape(8.dp)).background(Color(0xFF111312))
            .then(if (direction != 1) drag else Modifier)) {
            val u = maxWidth / 333
            if (doorOpen || stage == ManualStage.CLOSING) {
                Image(painterResource(R.drawable.film_bay), null, Modifier.fillMaxWidth().height(u * 155), contentScale = ContentScale.FillBounds)
            }
            if (stock != null && stage in listOf(ManualStage.OPEN, ManualStage.EXTRACTING, ManualStage.ALIGNED,
                    ManualStage.PARTIAL_INSERTION, ManualStage.SEATED, ManualStage.CLOSING)) {
                Box(Modifier.offset(u * 25.6f, u * y).size(u * 280.8f, u * 133.125f).clip(RoundedCornerShape(3.dp))) {
                    Box(Modifier.requiredSize(u * 280.8f, u * 315).align(Alignment.Center)
                        .graphicsLayer { scaleY = 133.125f / 315f }) {
                        if (stage == ManualStage.OPEN || stage == ManualStage.EXTRACTING) {
                            Box(Modifier.fillMaxSize().background(Color(0xFF343836)).padding(12.dp)
                                .background(Brush.verticalGradient(listOf(Color(0xFF777A72), Color(0xFF333733)))))
                        } else {
                            StockArtwork(stock, "pack", Modifier.fillMaxSize())
                        }
                    }
                }
            }
            Box(Modifier.offset(y = u * 145).fillMaxWidth().height(u * 70).graphicsLayer {
                rotationX = door
                transformOrigin = TransformOrigin(.5f, 0f)
            }.clip(RoundedCornerShape(6.dp)).background(Color(0xFF292B2A)), contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.film_rollers), null, Modifier.fillMaxWidth().padding(horizontal = 5.dp))
            }
            if (!doorOpen && stage != ManualStage.CLOSING) {
                Canvas(Modifier.fillMaxWidth().height(46.dp).align(Alignment.Center)) {
                    drawRoundRect(Color(0xFF30322F))
                    drawRect(Color(0xFF101211), Offset(size.width * .08f, size.height * .27f),
                        Size(size.width * .84f, size.height * .4f))
                }
            }
        }
    }
}
