package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.HapticFeedbackConstants
import android.view.Surface
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.sound.RetroSfx
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalSalahColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    cityName: String,
    qiblaBearing: Double,
    distanceKm: Double,
    onPlaySfx: (RetroSfx) -> Unit,
    onOpenLocationPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val salahColors = LocalSalahColors.current

    var rawAzimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) }
    var manualHeading by remember { mutableFloatStateOf(0f) }
    var showCalibrationDialog by remember { mutableStateOf(false) }
    var wasAligned by remember { mutableStateOf(false) }

    DisposableEffect(context, view) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationVector == null && (accel == null || magnet == null)) {
            hasSensor = false
            return@DisposableEffect onDispose {}
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMagnet = false
        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val ok = when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        true
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                        if (hasMagnet) {
                            SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
                        } else false
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMagnet = true
                        if (hasGravity) {
                            SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
                        } else false
                    }
                    else -> false
                }
                if (!ok) return

                val displayRotation = view.display?.rotation ?: Surface.ROTATION_0
                val (axisX, axisY) = when (displayRotation) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
                SensorManager.getOrientation(remappedMatrix, orientation)
                val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                rawAzimuth = deg
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                sensorAccuracy = accuracy
            }
        }

        if (rotationVector != null) {
            sensorManager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
        } else {
            sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose { sensorManager.unregisterListener(listener) }
    }

    val effectiveHeading = if (hasSensor) rawAzimuth else manualHeading
    val angleDiff = remember(effectiveHeading, qiblaBearing) {
        val diff = ((qiblaBearing - effectiveHeading + 540.0) % 360.0) - 180.0
        diff.toFloat()
    }
    val isAligned = abs(angleDiff) <= 5.5f

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            onPlaySfx(RetroSfx.QIBLA_LOCK)
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
        wasAligned = isAligned
    }

    val smoothDialRotation by animateFloatAsState(
        targetValue = -effectiveHeading,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "dial_rotation",
    )
    val ringGlowColor by animateColorAsState(
        targetValue = if (isAligned) salahColors.qiblaGlow else salahColors.goldAccent.copy(alpha = 0.45f),
        label = "qibla_glow",
    )

    val compassCd = stringResource(R.string.cd_qibla_compass)
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val surfaceCard = MaterialTheme.colorScheme.surfaceContainer

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SectionHeader(
            title = "Qibla Finder",
            subtitle = "Face the Kaaba in Makkah",
            trailing = {
                TextButton(
                    onClick = {
                        onPlaySfx(RetroSfx.TAP)
                        showCalibrationDialog = true
                    },
                    modifier = Modifier.testTag("qibla_calibrate_button"),
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tips")
                }
            },
            modifier = Modifier.widthIn(max = 600.dp),
        )

        // Status Banner
        Surface(
            shape = RoundedCornerShape(50),
            color = if (isAligned) salahColors.qiblaGlow.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(
                1.dp,
                if (isAligned) salahColors.qiblaGlow else MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (isAligned) Icons.Rounded.Verified else Icons.Rounded.NearMe,
                    contentDescription = null,
                    tint = if (isAligned) salahColors.qiblaGlow else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isAligned -> "Aligned with Qibla!"
                        angleDiff > 0 -> "Turn ${angleDiff.roundToInt()}° right"
                        else -> "Turn ${abs(angleDiff).roundToInt()}° left"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isAligned) salahColors.qiblaGlow else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Compass Rose Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .aspectRatio(1f)
                .padding(8.dp)
                .semantics { contentDescription = "$compassCd bearing ${qiblaBearing.roundToInt()} degrees" },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f

                // Outer glow when aligned
                if (isAligned) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(ringGlowColor.copy(alpha = 0.35f), Color.Transparent),
                            center = center,
                            radius = radius,
                        ),
                        radius = radius,
                        center = center,
                    )
                }

                // Dial body
                drawCircle(color = surfaceCard, radius = radius * 0.90f, center = center)
                drawCircle(
                    color = ringGlowColor,
                    radius = radius * 0.90f,
                    center = center,
                    style = Stroke(width = if (isAligned) 8f else 4f),
                )
                drawCircle(
                    color = surfaceHigh,
                    radius = radius * 0.72f,
                    center = center,
                    style = Stroke(width = 2f),
                )

                // Top stationary alignment notch
                val notchPath = Path().apply {
                    moveTo(center.x, center.y - radius * 0.99f)
                    lineTo(center.x - 14f, center.y - radius * 0.87f)
                    lineTo(center.x + 14f, center.y - radius * 0.87f)
                    close()
                }
                drawPath(path = notchPath, color = if (isAligned) salahColors.qiblaGlow else primaryColor)

                // Rotate dial with heading
                rotate(degrees = smoothDialRotation, pivot = center) {
                    // Subtle 8-point Islamic geometric star
                    val starRadius = radius * 0.42f
                    val innerR = radius * 0.24f
                    val starPath = Path().apply {
                        for (i in 0 until 16) {
                            val r = if (i % 2 == 0) starRadius else innerR
                            val a = (i * PI / 8.0) - PI / 2.0
                            val px = center.x + (cos(a) * r).toFloat()
                            val py = center.y + (sin(a) * r).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(starPath, color = salahColors.goldAccent.copy(alpha = 0.14f))
                    drawPath(starPath, color = salahColors.goldAccent.copy(alpha = 0.38f), style = Stroke(width = 2f))

                    // Degree tick marks
                    for (deg in 0 until 360 step 10) {
                        val isMajor = deg % 90 == 0
                        val isMid = deg % 30 == 0
                        val a = Math.toRadians(deg - 90.0)
                        val rOut = radius * 0.86f
                        val rIn = radius * when {
                            isMajor -> 0.74f
                            isMid -> 0.78f
                            else -> 0.82f
                        }
                        drawLine(
                            color = if (deg == 0) salahColors.missedCoral else onSurfaceColor.copy(alpha = if (isMajor) 0.7f else 0.28f),
                            start = Offset(center.x + (cos(a) * rIn).toFloat(), center.y + (sin(a) * rIn).toFloat()),
                            end = Offset(center.x + (cos(a) * rOut).toFloat(), center.y + (sin(a) * rOut).toFloat()),
                            strokeWidth = if (isMajor) 5f else 2f,
                            cap = StrokeCap.Round,
                        )
                    }

                    // Cardinal letters
                    val paint = android.graphics.Paint().apply {
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = radius * 0.125f
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }
                    val cardinals = listOf(0 to "N", 90 to "E", 180 to "S", 270 to "W")
                    for ((deg, txt) in cardinals) {
                        val a = Math.toRadians(deg - 90.0)
                        val tx = center.x + (cos(a) * radius * 0.62f).toFloat()
                        val ty = center.y + (sin(a) * radius * 0.62f).toFloat() + radius * 0.045f
                        paint.color = if (txt == "N") 0xFFB83D32.toInt() else android.graphics.Color.argb(
                            200,
                            (onSurfaceColor.red * 255).toInt(),
                            (onSurfaceColor.green * 255).toInt(),
                            (onSurfaceColor.blue * 255).toInt(),
                        )
                        drawContext.canvas.nativeCanvas.drawText(txt, tx, ty, paint)
                    }

                    // Qibla needle pointing to Kaaba bearing!
                    rotate(degrees = qiblaBearing.toFloat(), pivot = center) {
                        val needlePath = Path().apply {
                            moveTo(center.x, center.y - radius * 0.80f)
                            lineTo(center.x - 16f, center.y - radius * 0.16f)
                            lineTo(center.x, center.y)
                            lineTo(center.x + 16f, center.y - radius * 0.16f)
                            close()
                        }
                        drawPath(needlePath, color = if (isAligned) salahColors.qiblaGlow else salahColors.goldAccent)

                        // Golden Kaaba marker square near tip
                        val markerCenter = Offset(center.x, center.y - radius * 0.80f)
                        drawCircle(color = if (isAligned) salahColors.qiblaGlow else primaryColor, radius = 20f, center = markerCenter)
                        drawRect(
                            color = Color(0xFF1A1612),
                            topLeft = Offset(markerCenter.x - 9f, markerCenter.y - 9f),
                            size = androidx.compose.ui.geometry.Size(18f, 18f),
                        )
                        drawLine(
                            color = salahColors.goldAccent,
                            start = Offset(markerCenter.x - 9f, markerCenter.y - 3f),
                            end = Offset(markerCenter.x + 9f, markerCenter.y - 3f),
                            strokeWidth = 3f,
                        )
                    }
                }

                // Center pin
                drawCircle(color = salahColors.goldAccent, radius = 14f, center = center)
                drawCircle(color = primaryColor, radius = 7f, center = center)
            }
        }

        // Info Metric Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            QiblaInfoTile(
                label = "Qibla Angle",
                value = "${qiblaBearing.roundToInt()}°",
                sub = "From True North",
                modifier = Modifier.weight(1f),
            )
            QiblaInfoTile(
                label = "Distance",
                value = "%,d km".format(distanceKm.roundToInt()),
                sub = "To Kaaba, Makkah",
                modifier = Modifier.weight(1f),
            )
        }

        // Location & sensor state card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(cityName, style = MaterialTheme.typography.titleSmall)
                    }
                    TextButton(onClick = onOpenLocationPicker) {
                        Text("Change")
                    }
                }

                if (!hasSensor) {
                    Text(
                        text = "No compass sensor detected on this device. Rotate manually below to inspect your exact ${qiblaBearing.roundToInt()}° Qibla direction.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Slider(
                        value = manualHeading,
                        onValueChange = { manualHeading = it },
                        valueRange = 0f..360f,
                        modifier = Modifier.testTag("qibla_manual_slider"),
                    )
                } else {
                    val accLabel = when (sensorAccuracy) {
                        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "Compass accuracy: High"
                        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Compass accuracy: Medium"
                        else -> "Compass needs calibration (move in figure-8)"
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (sensorAccuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM)
                                        salahColors.onTimeGreen
                                    else
                                        salahColors.lateAmber,
                                ),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$accLabel • Heading ${effectiveHeading.roundToInt()}°",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            icon = { Icon(Icons.Rounded.Explore, contentDescription = null) },
            title = { Text("Compass Calibration") },
            text = {
                Text(
                    "Hold your phone flat and away from magnets or metal cases. Slowly wave it in a figure-8 motion a few times to sharpen magnetic accuracy. When you line up within 5° of the Kaaba, Noor Salah plays a gentle chime.",
                    textAlign = TextAlign.Start,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onPlaySfx(RetroSfx.TAP)
                        showCalibrationDialog = false
                    },
                ) { Text("Got it") }
            },
        )
    }
}

@Composable
private fun QiblaInfoTile(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
