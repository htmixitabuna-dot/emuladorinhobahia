package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LiteEmuTheme
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PhosphorEmerald
import com.example.ui.theme.PreloaderNavy
import kotlin.math.roundToInt

@Composable
fun PreloaderScreen(
  isDataLoaded: Boolean,
  onScanHardware: () -> Unit,
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val progress = remember { Animatable(0.08f) }
  var stageIndex by remember { mutableIntStateOf(0) }

  LaunchedEffect(Unit) {
    stageIndex = 0
    progress.animateTo(0.40f, animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing))
    stageIndex = 1
    onScanHardware()
    progress.animateTo(0.82f, animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing))
    stageIndex = 2
    progress.animateTo(1.0f, animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing))
  }

  LaunchedEffect(progress.value, isDataLoaded) {
    if (progress.value >= 0.99f && isDataLoaded) {
      onFinished()
    }
  }

  val statusLabel = when (stageIndex) {
    0 -> "Carregando perfil 4 GB…"
    1 -> "Verificando controles e GPU…"
    else -> stringResource(R.string.preloader_status_ready)
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(PreloaderNavy),
  ) {
    val isHorizontal = maxWidth > maxHeight
    val drawableRes = if (isHorizontal) {
      R.drawable.img_preloader_horizontal
    } else {
      R.drawable.img_preloader_vertical
    }

    Image(
      painter = painterResource(id = drawableRes),
      contentDescription = stringResource(R.string.hero_title),
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize(),
    )

    Box(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(16.dp),
    ) {
      FilledTonalButton(
        onClick = onFinished,
        colors = ButtonDefaults.filledTonalButtonColors(
          containerColor = PreloaderNavy.copy(alpha = 0.84f),
          contentColor = PhosphorEmerald,
        ),
        border = BorderStroke(1.dp, PhosphorEmerald.copy(alpha = 0.55f)),
        modifier = Modifier
          .align(Alignment.TopEnd)
          .testTag("preloader_skip_button"),
      ) {
        Text(
          text = stringResource(R.string.preloader_skip),
          style = MaterialTheme.typography.labelLarge,
        )
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = null,
          modifier = Modifier
            .padding(start = 6.dp)
            .size(16.dp),
        )
      }

      Surface(
        color = PreloaderNavy.copy(alpha = 0.88f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, PhosphorEmerald.copy(alpha = 0.45f)),
        modifier = Modifier
          .align(if (isHorizontal) Alignment.BottomStart else Alignment.BottomCenter)
          .padding(bottom = if (isHorizontal) 4.dp else 12.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = statusLabel,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          LinearProgressIndicator(
            progress = { progress.value },
            modifier = Modifier
              .width(72.dp)
              .height(6.dp)
              .clip(RoundedCornerShape(3.dp)),
            color = PhosphorEmerald,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
          )
          Text(
            text = "${(progress.value * 100).roundToInt()}%",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            color = PhosphorEmerald,
          )
        }
      }
    }
  }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Preloader Vertical")
@Composable
fun PreloaderVerticalPreview() {
  LiteEmuTheme {
    PreloaderScreen(isDataLoaded = true, onScanHardware = {}, onFinished = {})
  }
}

@Preview(showBackground = true, widthDp = 915, heightDp = 412, name = "Preloader Horizontal")
@Composable
fun PreloaderHorizontalPreview() {
  LiteEmuTheme {
    PreloaderScreen(isDataLoaded = true, onScanHardware = {}, onFinished = {})
  }
}
