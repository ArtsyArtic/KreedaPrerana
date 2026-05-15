package com.example.myapplication.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.Trial
import android.graphics.Paint
import androidx.compose.ui.graphics.toArgb
import java.util.Locale

@Composable
fun TalentCurveGraph(trials: List<Trial>, modifier: Modifier = Modifier) {
    // Show separate curves for different trial types
    val trialTypes = trials.map { it.trialType }.distinct()
    
    Column(modifier = modifier.padding(8.dp)) {
        Text("Talent Curve", style = MaterialTheme.typography.titleMedium)
        
        if (trials.isEmpty()) {
            Box(modifier = Modifier.height(100.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No data available yet", style = MaterialTheme.typography.bodyMedium)
            }
            return
        }

        trialTypes.forEach { type ->
            val typeTrials = trials.filter { it.trialType == type }.sortedBy { it.date }
            if (typeTrials.size >= 2) {
                Text(type, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 16.dp))
                SingleTypeGraph(typeTrials)
            }
        }
        
        if (trialTypes.all { type -> trials.filter { it.trialType == type }.size < 2 }) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Need at least 2 trials of the same type to draw a curve.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
fun SingleTypeGraph(sortedTrials: List<Trial>) {
    val maxVal = sortedTrials.maxOf { it.value }.toFloat()
    val minVal = sortedTrials.minOf { it.value }.toFloat()
    val range = if (maxVal == minVal) 1f else maxVal - minVal
    
    val yMin = minVal - (range * 0.1f)
    val yMax = maxVal + (range * 0.1f)
    val yRange = yMax - yMin

    val primaryColor = MaterialTheme.colorScheme.primary
    val labelColor = MaterialTheme.colorScheme.onSurface.toArgb()

    Canvas(modifier = Modifier.fillMaxWidth().height(150.dp).padding(top = 8.dp)) {
        val width = size.width
        val height = size.height
        val padding = 40.dp.toPx()
        
        val chartWidth = width - padding
        val chartHeight = height - padding
        val spacing = chartWidth / (sortedTrials.size - 1)

        // Grid lines and labels
        val gridLines = 3
        for (i in 0..gridLines) {
            val y = chartHeight - (i.toFloat() / gridLines * chartHeight)
            drawLine(Color.LightGray, Offset(padding, y), Offset(width, y), 1f)
            
            val labelValue = yMin + (i.toFloat() / gridLines * yRange)
            drawContext.canvas.nativeCanvas.drawText(
                String.format(Locale.getDefault(), "%.1f", labelValue),
                5f, y + 10f,
                Paint().apply {
                    color = labelColor
                    textSize = 24f
                }
            )
        }

        val path = Path()
        sortedTrials.forEachIndexed { index, trial ->
            val x = padding + (index * spacing)
            val y = chartHeight - ((trial.value.toFloat() - yMin) / yRange * chartHeight)
            
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(primaryColor, 4.dp.toPx(), Offset(x, y))
        }
        drawPath(path, primaryColor, style = Stroke(3.dp.toPx()))

        // Axes
        drawLine(Color.Black, Offset(padding, 0f), Offset(padding, chartHeight), 2f)
        drawLine(Color.Black, Offset(padding, chartHeight), Offset(width, chartHeight), 2f)
    }
}
