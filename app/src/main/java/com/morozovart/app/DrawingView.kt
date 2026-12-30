package com.morozovart.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import android.view.View
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class DrawingStrokeSnapshot(
    val path: Path,
    val color: Int,
    val width: Float
)

class DrawingView(context: Context) : View(context) {

    private data class Stroke(
        val path: Path,
        val color: Int,
        val width: Float
    )

    private val strokes = mutableListOf<Stroke>()

    private var currentPath: Path? = null
    private var currentColor = 0xFF263238.toInt()
    private var currentWidth = 5f

    private var scaleFactor = 1f
    private var translateX = 0f
    private var translateY = 0f

    private var lastFocusX = 0f
    private var lastFocusY = 0f
    private var lastSpan = 0f

    private var activePointerId = MotionEvent.INVALID_POINTER_ID

    var brushWidth: Float = 5f
    var brushColor: Int = 0xFF263238.toInt()

    var template: Int = 0
        set(value) {
            field = value
            invalidate()
        }

    var showTemplate: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val guide = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFCBD8D1.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 3.2f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val detail = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE2E9E5.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 2f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    fun exportStrokes(): List<DrawingStrokeSnapshot> {
        val result = strokes.map {
            DrawingStrokeSnapshot(
                Path(it.path),
                it.color,
                it.width
            )
        }.toMutableList()

        currentPath?.let {
            result.add(
                DrawingStrokeSnapshot(
                    Path(it),
                    currentColor,
                    currentWidth
                )
            )
        }

        return result
    }

    fun importStrokes(saved: List<DrawingStrokeSnapshot>) {
        strokes.clear()

        saved.forEach {
            strokes.add(
                Stroke(
                    Path(it.path),
                    it.color,
                    it.width
                )
            )
        }

        currentPath = null
        activePointerId = MotionEvent.INVALID_POINTER_ID

        invalidate()
    }

    fun clearStrokes() {
        strokes.clear()
        currentPath = null
        activePointerId = MotionEvent.INVALID_POINTER_ID
        invalidate()
    }

    fun undoLastStroke() {
        if (currentPath != null) {
            currentPath = null
        } else if (strokes.isNotEmpty()) {
            strokes.removeAt(strokes.lastIndex)
        }

        invalidate()
    }

    fun resetViewport() {
        scaleFactor = 1f
        translateX = 0f
        translateY = 0f
        lastSpan = 0f

        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(0xFFFFFFFF.toInt())

        val viewportSave = canvas.save()

        canvas.translate(translateX, translateY)
        canvas.scale(scaleFactor, scaleFactor)

        if (showTemplate) {
            val side = min(width, height) * 0.88f

            val save = canvas.save()

            canvas.translate(
                (width - side) / 2f,
                (height - side) / 2f
            )

            canvas.scale(
                side / 320f,
                side / 320f
            )

            drawTemplate(
                canvas,
                template.coerceIn(0, 12)
            )

            canvas.restoreToCount(save)
        }

        strokes.forEach { stroke ->
            ink.color = stroke.color
            ink.strokeWidth = stroke.width

            canvas.drawPath(
                stroke.path,
                ink
            )
        }

        currentPath?.let {
            ink.color = currentColor
            ink.strokeWidth = currentWidth

            canvas.drawPath(it, ink)
        }

        canvas.restoreToCount(viewportSave)
    }

    private fun path(
        canvas: Canvas,
        paint: Paint = guide,
        build: Path.() -> Unit
    ) {
        canvas.drawPath(
            Path().apply(build),
            paint
        )
    }

    private fun drawTemplate(canvas: Canvas, index: Int) {
        when (index) {

            0 -> {
                for (i in 0 until 8) {
                    canvas.save()
                    canvas.rotate(i * 45f, 160f, 128f)

                    path(canvas) {
                        moveTo(160f, 112f)
                        cubicTo(118f, 72f, 133f, 28f, 160f, 22f)
                        cubicTo(187f, 28f, 202f, 72f, 160f, 112f)
                    }

                    canvas.restore()
                }

                canvas.drawCircle(160f, 128f, 25f, guide)

                path(canvas) {
                    moveTo(160f, 153f)
                    cubicTo(145f, 190f, 177f, 235f, 155f, 296f)
                }

                path(canvas) {
                    moveTo(160f, 220f)
                    cubicTo(112f, 174f, 74f, 204f, 91f, 245f)
                    cubicTo(118f, 260f, 144f, 242f, 160f, 220f)
                }

                path(canvas, detail) {
                    moveTo(105f, 237f)
                    cubicTo(120f, 220f, 138f, 222f, 151f, 229f)
                }
            }

            1 -> {
                path(canvas) {
                    moveTo(42f, 143f)
                    cubicTo(65f, 120f, 118f, 75f, 160f, 43f)
                    cubicTo(204f, 78f, 257f, 120f, 278f, 143f)
                    lineTo(254f, 151f)
                    lineTo(254f, 278f)
                    cubicTo(254f, 289f, 244f, 294f, 233f, 294f)
                    lineTo(87f, 294f)
                    cubicTo(75f, 294f, 66f, 287f, 66f, 275f)
                    lineTo(66f, 151f)
                    close()
                }

                canvas.drawRoundRect(
                    132f, 205f, 188f, 294f,
                    8f, 8f, guide
                )

                canvas.drawRoundRect(
                    86f, 165f, 124f, 205f,
                    5f, 5f, guide
                )

                canvas.drawRoundRect(
                    198f, 165f, 236f, 205f,
                    5f, 5f, guide
                )

                path(canvas, detail) {
                    moveTo(160f, 43f)
                    lineTo(160f, 145f)
                    moveTo(66f, 151f)
                    cubicTo(120f, 160f, 205f, 160f, 254f, 151f)
                }
            }

            2 -> {
                path(canvas) {
                    moveTo(45f, 160f)
                    cubicTo(82f, 85f, 193f, 82f, 235f, 145f)
                    cubicTo(250f, 160f, 235f, 190f, 214f, 204f)
                    cubicTo(145f, 250f, 72f, 214f, 45f, 160f)
                    close()
                }

                path(canvas) {
                    moveTo(226f, 151f)
                    cubicTo(253f, 111f, 282f, 99f, 294f, 103f)
                    cubicTo(282f, 140f, 282f, 179f, 294f, 216f)
                    cubicTo(268f, 210f, 247f, 190f, 226f, 169f)
                }

                canvas.drawCircle(91f, 145f, 8f, guide)

                path(canvas, detail) {
                    moveTo(110f, 173f)
                    cubicTo(145f, 190f, 182f, 188f, 207f, 164f)
                    moveTo(145f, 116f)
                    cubicTo(130f, 145f, 135f, 175f, 158f, 193f)
                }
            }

            3 -> {
                path(canvas) {
                    moveTo(158f, 155f)
                    cubicTo(111f, 48f, 32f, 48f, 40f, 125f)
                    cubicTo(45f, 172f, 95f, 180f, 150f, 171f)
                    cubicTo(102f, 190f, 77f, 263f, 125f, 277f)
                    cubicTo(159f, 284f, 165f, 219f, 160f, 170f)
                }

                path(canvas) {
                    moveTo(162f, 155f)
                    cubicTo(209f, 48f, 288f, 48f, 280f, 125f)
                    cubicTo(275f, 172f, 225f, 180f, 170f, 171f)
                    cubicTo(218f, 190f, 243f, 263f, 195f, 277f)
                    cubicTo(161f, 284f, 155f, 219f, 160f, 170f)
                }

                path(canvas) {
                    moveTo(160f, 92f)
                    cubicTo(145f, 133f, 147f, 203f, 160f, 230f)
                    cubicTo(173f, 203f, 175f, 133f, 160f, 92f)
                }

                path(canvas, detail) {
                    moveTo(154f, 100f)
                    cubicTo(118f, 110f, 95f, 135f, 82f, 157f)
                    moveTo(166f, 100f)
                    cubicTo(202f, 110f, 225f, 135f, 238f, 157f)
                    moveTo(151f, 195f)
                    cubicTo(128f, 215f, 119f, 237f, 120f, 254f)
                    moveTo(169f, 195f)
                    cubicTo(192f, 215f, 201f, 237f, 200f, 254f)
                }

                path(canvas) {
                    moveTo(154f, 94f)
                    cubicTo(124f, 58f, 139f, 40f, 150f, 48f)
                    moveTo(166f, 94f)
                    cubicTo(196f, 58f, 181f, 40f, 170f, 48f)
                }
            }

            4 -> {
                path(canvas) {
                    moveTo(72f, 126f)
                    lineTo(83f, 48f)
                    cubicTo(85f, 37f, 93f, 38f, 103f, 48f)
                    lineTo(133f, 78f)
                    cubicTo(151f, 72f, 170f, 72f, 188f, 78f)
                    lineTo(218f, 48f)
                    cubicTo(230f, 37f, 237f, 42f, 238f, 55f)
                    lineTo(248f, 126f)
                    cubicTo(268f, 205f, 226f, 269f, 160f, 274f)
                    cubicTo(92f, 269f, 52f, 205f, 72f, 126f)
                    close()
                }

                path(canvas, detail) {
                    moveTo(94f, 119f)
                    cubicTo(105f, 92f, 126f, 98f, 137f, 128f)
                    cubicTo(121f, 144f, 103f, 141f, 94f, 119f)
                    moveTo(183f, 128f)
                    cubicTo(194f, 98f, 215f, 92f, 226f, 119f)
                    cubicTo(217f, 141f, 199f, 144f, 183f, 128f)
                }

                canvas.drawOval(108f, 145f, 145f, 187f, guide)
                canvas.drawOval(175f, 145f, 212f, 187f, guide)

                path(canvas) {
                    moveTo(146f, 203f)
                    cubicTo(151f, 194f, 169f, 194f, 174f, 203f)
                    cubicTo(168f, 220f, 152f, 220f, 146f, 203f)
                    moveTo(160f, 218f)
                    cubicTo(145f, 238f, 126f, 226f, 120f, 218f)
                    moveTo(160f, 218f)
                    cubicTo(175f, 238f, 194f, 226f, 200f, 218f)
                }

                path(canvas, detail) {
                    moveTo(66f, 190f)
                    cubicTo(36f, 184f, 26f, 190f, 20f, 198f)
                    moveTo(66f, 205f)
                    lineTo(24f, 218f)
                    moveTo(254f, 190f)
                    cubicTo(284f, 184f, 294f, 190f, 300f, 198f)
                    moveTo(254f, 205f)
                    lineTo(296f, 218f)
                }
            }

            5 -> {
                path(canvas) {
                    moveTo(20f, 250f)
                    cubicTo(64f, 194f, 81f, 177f, 116f, 205f)
                    lineTo(181f, 91f)
                    cubicTo(188f, 78f, 198f, 78f, 207f, 94f)
                    lineTo(300f, 250f)
                    close()
                }

                path(canvas) {
                    moveTo(98f, 250f)
                    cubicTo(132f, 207f, 150f, 176f, 173f, 188f)
                    cubicTo(205f, 205f, 226f, 220f, 246f, 250f)
                }

                path(canvas, detail) {
                    moveTo(151f, 145f)
                    lineTo(181f, 91f)
                    lineTo(204f, 131f)
                    moveTo(181f, 91f)
                    lineTo(181f, 144f)
                    moveTo(20f, 265f)
                    cubicTo(100f, 250f, 215f, 275f, 300f, 258f)
                }

                canvas.drawCircle(65f, 75f, 28f, guide)

                path(canvas, detail) {
                    moveTo(65f, 31f)
                    lineTo(65f, 19f)
                    moveTo(65f, 119f)
                    lineTo(65f, 131f)
                    moveTo(21f, 75f)
                    lineTo(9f, 75f)
                    moveTo(109f, 75f)
                    lineTo(121f, 75f)
                }
            }

            6 -> {
                path(canvas) {
                    moveTo(66f, 127f)
                    cubicTo(66f, 115f, 78f, 111f, 91f, 111f)
                    lineTo(226f, 111f)
                    cubicTo(242f, 111f, 251f, 124f, 249f, 141f)
                    lineTo(233f, 239f)
                    cubicTo(229f, 266f, 211f, 280f, 185f, 280f)
                    lineTo(119f, 280f)
                    cubicTo(91f, 280f, 75f, 263f, 72f, 237f)
                    close()
                }

                path(canvas) {
                    moveTo(247f, 145f)
                    cubicTo(302f, 126f, 302f, 214f, 238f, 215f)
                }

                path(canvas, detail) {
                    moveTo(82f, 145f)
                    cubicTo(122f, 157f, 195f, 157f, 236f, 145f)
                    moveTo(99f, 246f)
                    cubicTo(133f, 260f, 190f, 260f, 221f, 244f)
                    moveTo(120f, 85f)
                    cubicTo(99f, 63f, 129f, 46f, 112f, 24f)
                    moveTo(164f, 85f)
                    cubicTo(143f, 63f, 173f, 46f, 156f, 24f)
                    moveTo(205f, 85f)
                    cubicTo(184f, 63f, 214f, 46f, 197f, 24f)
                }
            }

            7 -> {
                path(canvas) {
                    moveTo(160f, 294f)
                    cubicTo(144f, 228f, 179f, 160f, 151f, 42f)
                    moveTo(160f, 222f)
                    cubicTo(117f, 183f, 88f, 148f, 57f, 111f)
                    moveTo(165f, 183f)
                    cubicTo(205f, 151f, 231f, 112f, 260f, 73f)
                }

                val leaves = listOf(
                    floatArrayOf(57f, 111f, 25f, 73f, 44f, 42f, 84f, 60f),
                    floatArrayOf(101f, 163f, 64f, 157f, 54f, 188f, 82f, 211f),
                    floatArrayOf(151f, 91f, 119f, 64f, 131f, 28f, 164f, 47f),
                    floatArrayOf(260f, 73f, 275f, 32f, 311f, 35f, 302f, 77f),
                    floatArrayOf(218f, 137f, 239f, 101f, 276f, 105f, 267f, 146f),
                    floatArrayOf(174f, 210f, 203f, 188f, 237f, 208f, 215f, 240f)
                )

                leaves.forEach { a ->
                    path(canvas) {
                        moveTo(a[0], a[1])
                        cubicTo(a[2], a[3], a[4], a[5], a[6], a[7])
                        cubicTo(
                            a[4] - 8,
                            a[5] + 28,
                            a[2] - 12,
                            a[3] + 23,
                            a[0],
                            a[1]
                        )
                        close()
                    }
                }

                path(canvas, detail) {
                    moveTo(57f, 111f)
                    lineTo(80f, 84f)
                    moveTo(151f, 42f)
                    lineTo(151f, 82f)
                    moveTo(260f, 73f)
                    lineTo(282f, 57f)
                    moveTo(218f, 137f)
                    lineTo(250f, 127f)
                }
            }

            8 -> {
                path(canvas) {
                    moveTo(160f, 28f)
                    cubicTo(208f, 64f, 222f, 126f, 213f, 203f)
                    lineTo(107f, 203f)
                    cubicTo(98f, 126f, 112f, 64f, 160f, 28f)
                    close()
                }

                canvas.drawCircle(160f, 112f, 24f, guide)

                path(canvas) {
                    moveTo(108f, 160f)
                    cubicTo(73f, 172f, 61f, 205f, 66f, 245f)
                    cubicTo(88f, 225f, 102f, 225f, 111f, 230f)
                    moveTo(212f, 160f)
                    cubicTo(247f, 172f, 259f, 205f, 254f, 245f)
                    cubicTo(232f, 225f, 218f, 225f, 209f, 230f)
                }

                path(canvas) {
                    moveTo(132f, 205f)
                    cubicTo(120f, 238f, 133f, 270f, 160f, 298f)
                    cubicTo(187f, 270f, 200f, 238f, 188f, 205f)
                }

                path(canvas, detail) {
                    moveTo(125f, 78f)
                    cubicTo(145f, 53f, 175f, 53f, 195f, 78f)
                    moveTo(119f, 184f)
                    lineTo(201f, 184f)
                }
            }

            9 -> {
                canvas.drawCircle(75f, 225f, 53f, guide)
                canvas.drawCircle(245f, 225f, 53f, guide)

                path(canvas) {
                    moveTo(75f, 225f)
                    lineTo(130f, 140f)
                    lineTo(174f, 225f)
                    lineTo(75f, 225f)
                    lineTo(130f, 140f)
                    lineTo(207f, 140f)
                    lineTo(245f, 225f)
                    lineTo(174f, 225f)
                    lineTo(207f, 140f)
                    lineTo(192f, 111f)
                }

                path(canvas) {
                    moveTo(112f, 126f)
                    lineTo(145f, 126f)
                    moveTo(190f, 111f)
                    lineTo(218f, 111f)
                    moveTo(174f, 225f)
                    lineTo(184f, 248f)
                }

                path(canvas, detail) {
                    moveTo(75f, 172f)
                    lineTo(75f, 278f)
                    moveTo(22f, 225f)
                    lineTo(128f, 225f)
                    moveTo(245f, 172f)
                    lineTo(245f, 278f)
                    moveTo(192f, 225f)
                    lineTo(298f, 225f)
                }
            }

            10 -> {
                path(canvas) {
                    moveTo(37f, 218f)
                    cubicTo(104f, 237f, 222f, 237f, 286f, 218f)
                    lineTo(260f, 266f)
                    cubicTo(206f, 288f, 107f, 288f, 63f, 264f)
                    close()
                }

                path(canvas) {
                    moveTo(158f, 54f)
                    lineTo(158f, 215f)
                    moveTo(149f, 68f)
                    cubicTo(109f, 98f, 91f, 155f, 96f, 194f)
                    lineTo(149f, 194f)
                    close()
                }

                path(canvas) {
                    moveTo(168f, 81f)
                    cubicTo(212f, 110f, 235f, 159f, 232f, 194f)
                    lineTo(168f, 194f)
                    close()
                }

                path(canvas, detail) {
                    moveTo(22f, 300f)
                    cubicTo(63f, 281f, 91f, 315f, 132f, 298f)
                    cubicTo(169f, 281f, 202f, 313f, 244f, 297f)
                    cubicTo(270f, 286f, 291f, 293f, 307f, 300f)
                }
            }

            11 -> {
                path(canvas) {
                    moveTo(144f, 139f)
                    cubicTo(119f, 111f, 77f, 123f, 62f, 160f)
                    cubicTo(43f, 205f, 71f, 264f, 119f, 270f)
                    cubicTo(145f, 273f, 153f, 251f, 160f, 245f)
                    cubicTo(167f, 251f, 175f, 273f, 201f, 270f)
                    cubicTo(249f, 264f, 277f, 205f, 258f, 160f)
                    cubicTo(243f, 123f, 201f, 111f, 176f, 139f)
                    close()
                }

                path(canvas) {
                    moveTo(145f, 145f)
                    cubicTo(145f, 114f, 149f, 90f, 150f, 58f)
                    lineTo(170f, 58f)
                    cubicTo(171f, 90f, 175f, 114f, 175f, 145f)
                }

                canvas.drawRoundRect(
                    139f, 24f, 181f, 64f,
                    8f, 8f, guide
                )

                canvas.drawCircle(160f, 193f, 28f, guide)

                path(canvas, detail) {
                    moveTo(153f, 27f)
                    lineTo(153f, 171f)
                    moveTo(160f, 27f)
                    lineTo(160f, 165f)
                    moveTo(167f, 27f)
                    lineTo(167f, 171f)
                    moveTo(160f, 165f)
                    lineTo(160f, 222f)
                }
            }

            else -> {
                path(canvas) {
                    moveTo(104f, 279f)
                    cubicTo(88f, 240f, 89f, 205f, 102f, 174f)
                    cubicTo(74f, 147f, 83f, 85f, 128f, 57f)
                    cubicTo(173f, 28f, 235f, 60f, 244f, 118f)
                    cubicTo(250f, 155f, 230f, 172f, 218f, 185f)
                    cubicTo(224f, 212f, 212f, 230f, 194f, 235f)
                    cubicTo(191f, 259f, 205f, 270f, 225f, 279f)
                }

                path(canvas) {
                    moveTo(101f, 174f)
                    cubicTo(65f, 145f, 75f, 81f, 128f, 57f)
                    cubicTo(169f, 35f, 226f, 51f, 242f, 103f)
                    cubicTo(203f, 85f, 170f, 91f, 148f, 119f)
                    cubicTo(133f, 139f, 122f, 161f, 101f, 174f)
                }

                path(canvas, detail) {
                    moveTo(174f, 154f)
                    cubicTo(187f, 143f, 201f, 147f, 207f, 156f)
                    moveTo(185f, 184f)
                    cubicTo(198f, 193f, 209f, 188f, 215f, 181f)
                    moveTo(155f, 221f)
                    cubicTo(169f, 235f, 186f, 236f, 198f, 227f)
                    moveTo(112f, 279f)
                    cubicTo(135f, 250f, 166f, 247f, 194f, 235f)
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {

            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)

                activePointerId = event.getPointerId(0)

                currentColor = brushColor
                currentWidth = pressureWidth(event, 0)

                val x = viewToCanvasX(event.getX(0))
                val y = viewToCanvasY(event.getY(0))

                currentPath = Path().apply {
                    moveTo(x, y)
                }

                invalidate()
                return true
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                finishCurrentStroke()

                lastFocusX =
                    (event.getX(0) + event.getX(1)) / 2f

                lastFocusY =
                    (event.getY(0) + event.getY(1)) / 2f

                lastSpan = pointerSpan(event)

                activePointerId = MotionEvent.INVALID_POINTER_ID

                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount >= 2) {
                    val focusX =
                        (event.getX(0) + event.getX(1)) / 2f

                    val focusY =
                        (event.getY(0) + event.getY(1)) / 2f

                    val span = pointerSpan(event)

                    if (lastSpan > 0f && span > 0f) {
                        val factor =
                            (span / lastSpan).coerceIn(0.85f, 1.18f)

                        val newScale =
                            (scaleFactor * factor).coerceIn(1f, 5f)

                        val ratio = newScale / scaleFactor

                        translateX =
                            focusX - (focusX - translateX) * ratio

                        translateY =
                            focusY - (focusY - translateY) * ratio

                        scaleFactor = newScale
                    }

                    translateX += focusX - lastFocusX
                    translateY += focusY - lastFocusY

                    lastFocusX = focusX
                    lastFocusY = focusY
                    lastSpan = span

                    invalidate()
                    return true
                }

                val path = currentPath ?: return true

                val index =
                    event.findPointerIndex(activePointerId)

                if (index >= 0) {
                    for (h in 0 until event.historySize) {
                        path.lineTo(
                            viewToCanvasX(
                                event.getHistoricalX(index, h)
                            ),
                            viewToCanvasY(
                                event.getHistoricalY(index, h)
                            )
                        )
                    }

                    path.lineTo(
                        viewToCanvasX(event.getX(index)),
                        viewToCanvasY(event.getY(index))
                    )

                    currentWidth = pressureWidth(event, index)

                    invalidate()
                }

                return true
            }

            MotionEvent.ACTION_POINTER_UP -> {
                val liftedId =
                    event.getPointerId(event.actionIndex)

                if (liftedId == activePointerId) {
                    currentPath = null
                    activePointerId =
                        MotionEvent.INVALID_POINTER_ID
                }

                lastSpan = 0f
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (
                    currentPath != null &&
                    activePointerId == event.getPointerId(0)
                ) {
                    currentPath?.lineTo(
                        viewToCanvasX(event.getX(0)),
                        viewToCanvasY(event.getY(0))
                    )

                    finishCurrentStroke()
                }

                activePointerId =
                    MotionEvent.INVALID_POINTER_ID

                lastSpan = 0f

                parent?.requestDisallowInterceptTouchEvent(false)

                performClick()
                invalidate()

                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                currentPath = null

                activePointerId =
                    MotionEvent.INVALID_POINTER_ID

                lastSpan = 0f

                parent?.requestDisallowInterceptTouchEvent(false)

                invalidate()
                return true
            }
        }

        return true
    }

    private fun finishCurrentStroke() {
        currentPath?.let { path ->
            strokes.add(
                Stroke(
                    Path(path),
                    currentColor,
                    currentWidth
                )
            )
        }

        currentPath = null
        invalidate()
    }

    private fun viewToCanvasX(x: Float): Float {
        return (x - translateX) / scaleFactor
    }

    private fun viewToCanvasY(y: Float): Float {
        return (y - translateY) / scaleFactor
    }

    private fun pointerSpan(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f

        val dx = event.getX(0) - event.getX(1)
        val dy = event.getY(0) - event.getY(1)

        return sqrt(dx * dx + dy * dy)
    }

    private fun pressureWidth(
        event: MotionEvent,
        index: Int
    ): Float {
        val pressure =
            if (event.getToolType(index) == MotionEvent.TOOL_TYPE_STYLUS) {
                event.getPressure(index).coerceIn(0.15f, 1.5f)
            } else {
                0.65f
            }

        return max(
            0.8f,
            brushWidth * (0.55f + pressure * 0.65f)
        )
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
