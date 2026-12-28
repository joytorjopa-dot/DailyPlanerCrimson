package com.example.planner.notifications

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.example.planner.data.CategoryEntity
import com.example.planner.ui.CategoryIcons
import com.example.planner.ui.theme.CategoryColors
import kotlin.math.roundToInt

/**
 * Рисует иконку категории (Material ImageVector) в обычный Bitmap — для крупной иконки уведомления.
 * Работает вне Compose-композиции (из BroadcastReceiver).
 */
object CategoryIconRenderer {

    fun render(context: Context, category: CategoryEntity?, sizeDp: Int = 64): Bitmap {
        val density = Density(context)
        val sizePx = (sizeDp * context.resources.displayMetrics.density).roundToInt()
        val colors = CategoryColors.get(category?.colorIndex)
        val icon = CategoryIcons.get(category?.iconKey)

        val image = ImageBitmap(sizePx, sizePx)
        val canvas = Canvas(image)

        CanvasDrawScope().draw(
            density,
            LayoutDirection.Ltr,
            canvas,
            Size(sizePx.toFloat(), sizePx.toFloat())
        ) {
            drawCircle(color = colors.background)
            val iconPx = sizePx * 0.55f
            val shift = (sizePx - iconPx) / 2f
            withTransform({
                translate(shift, shift)
                scale(iconPx / icon.viewportWidth, iconPx / icon.viewportHeight, Offset.Zero)
            }) {
                drawGroup(icon.root, colors.foreground)
            }
        }
        return image.asAndroidBitmap()
    }

    private fun DrawScope.drawGroup(group: VectorGroup, color: Color) {
        for (node in group) {
            when (node) {
                is VectorPath -> {
                    val path = PathParser().addPathNodes(node.pathData).toPath()
                    path.fillType = node.pathFillType
                    drawPath(path, color)
                }
                is VectorGroup -> drawGroup(node, color)
                else -> Unit
            }
        }
    }
}
