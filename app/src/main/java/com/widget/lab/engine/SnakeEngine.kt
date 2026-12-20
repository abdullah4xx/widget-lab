package com.widget.lab.engine

import kotlin.math.floor

/**
 * Deterministic boustrophedon (zigzag) snake solver for contribution grids (Section 8.6).
 *
 * Properties guaranteed:
 * - Visits every cell in the grid exactly once (never crosses itself).
 * - Eats every non-empty cell when the head reaches or passes it.
 * - Interpolates sub-cell positions smoothly along the path so motion glides seamlessly.
 */
object SnakeEngine {
    data class GridCellCoord(val col: Int, val row: Int)

    data class InterpolatedSegment(
        val segmentIndex: Int, // 0 = head
        val col: Float,
        val row: Float,
    )

    data class SnakeFrameState(
        val headStep: Int,
        val headStepFloat: Float,
        val totalCells: Int,
        val stepsPerCycle: Int,
        val path: List<GridCellCoord>,
        val segmentCoords: List<Pair<Int, GridCellCoord>>,
        val interpolatedSegments: List<InterpolatedSegment>,
        val eatenSet: Set<GridCellCoord>,
    )

    fun buildBoustrophedonPath(cols: Int, rows: Int = 7): List<GridCellCoord> {
        val path = ArrayList<GridCellCoord>(cols * rows)
        for (col in 0 until cols) {
            if (col % 2 == 0) {
                for (row in 0 until rows) {
                    path.add(GridCellCoord(col, row))
                }
            } else {
                for (row in rows - 1 downTo 0) {
                    path.add(GridCellCoord(col, row))
                }
            }
        }
        return path
    }

    fun evaluate(
        cols: Int,
        rows: Int = 7,
        segmentCount: Int,
        progress: Float,
        speed: Float = 1f,
    ): SnakeFrameState {
        val safeCols = cols.coerceAtLeast(1)
        val safeRows = rows.coerceAtLeast(1)
        val safeSegments = segmentCount.coerceIn(1, 12)
        val path = buildBoustrophedonPath(safeCols, safeRows)
        val totalCells = path.size
        val pauseSteps = (totalCells * 0.08f).toInt().coerceIn(4, 18)
        val stepsPerCycle = totalCells + safeSegments + pauseSteps

        val wrapped = ((progress * speed) % 1f).let { if (it < 0f) it + 1f else it }
        val headStepFloat = (wrapped * stepsPerCycle).coerceIn(0f, (stepsPerCycle - 0.001f))
        val headStep = floor(headStepFloat).toInt().coerceIn(0, stepsPerCycle - 1)

        val segments = mutableListOf<Pair<Int, GridCellCoord>>()
        val interpolated = mutableListOf<InterpolatedSegment>()

        for (seg in 0 until safeSegments) {
            val pos = headStepFloat - seg
            val discreteIdx = headStep - seg
            if (discreteIdx in 0 until totalCells) {
                segments.add(seg to path[discreteIdx])
            }
            if (pos >= 0f && pos <= (totalCells - 1).toFloat()) {
                val i0 = floor(pos).toInt().coerceIn(0, totalCells - 1)
                val i1 = (i0 + 1).coerceIn(0, totalCells - 1)
                val frac = (pos - i0).coerceIn(0f, 1f)
                val c0 = path[i0]
                val c1 = path[i1]
                interpolated.add(
                    InterpolatedSegment(
                        segmentIndex = seg,
                        col = c0.col + (c1.col - c0.col) * frac,
                        row = c0.row + (c1.row - c0.row) * frac,
                    )
                )
            }
        }

        val eaten = HashSet<GridCellCoord>()
        val eatenLimit = minOf(headStep, totalCells - 1)
        for (i in 0..eatenLimit) {
            eaten.add(path[i])
        }

        return SnakeFrameState(
            headStep = headStep,
            headStepFloat = headStepFloat,
            totalCells = totalCells,
            stepsPerCycle = stepsPerCycle,
            path = path,
            segmentCoords = segments,
            interpolatedSegments = interpolated,
            eatenSet = eaten,
        )
    }
}
