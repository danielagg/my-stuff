package com.tracker2027.core.designsystem.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tracker2027.core.designsystem.theme.TrackerColors

@Composable
fun PlusIcon(
    modifier: Modifier = Modifier,
    color: Color = TrackerColors.OnPeach,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 2.dp.toPx()
        val pad = this.size.minDimension * 0.18f
        val mid = this.size.minDimension / 2f
        drawLine(color, Offset(mid, pad), Offset(mid, this.size.height - pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(pad, mid), Offset(this.size.width - pad, mid), stroke, StrokeCap.Round)
    }
}

@Composable
fun MinusIcon(
    modifier: Modifier = Modifier,
    color: Color = TrackerColors.TextPrimary,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 2.dp.toPx()
        val pad = this.size.minDimension * 0.2f
        val mid = this.size.height / 2f
        drawLine(color, Offset(pad, mid), Offset(this.size.width - pad, mid), stroke, StrokeCap.Round)
    }
}

@Composable
fun DragHandleIcon(
    modifier: Modifier = Modifier,
    color: Color = TrackerColors.TextMuted,
    size: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.6.dp.toPx()
        val padX = this.size.width * 0.2f
        val y1 = this.size.height * 0.36f
        val y2 = this.size.height * 0.64f
        drawLine(color, Offset(padX, y1), Offset(this.size.width - padX, y1), stroke, StrokeCap.Round)
        drawLine(color, Offset(padX, y2), Offset(this.size.width - padX, y2), stroke, StrokeCap.Round)
    }
}

@Composable
fun CloseIcon(
    modifier: Modifier = Modifier,
    color: Color = TrackerColors.TextSecondary,
    size: Dp = 16.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = 1.8.dp.toPx()
        val pad = this.size.minDimension * 0.22f
        drawLine(color, Offset(pad, pad), Offset(this.size.width - pad, this.size.height - pad), stroke, StrokeCap.Round)
        drawLine(color, Offset(this.size.width - pad, pad), Offset(pad, this.size.height - pad), stroke, StrokeCap.Round)
    }
}
