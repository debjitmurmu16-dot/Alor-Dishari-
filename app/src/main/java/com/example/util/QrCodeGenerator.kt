package com.example.util

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Pure-Kotlin QR Code encoder (Versions 1..5, Byte mode, ECC Level L) for certificate verification QR codes.
 */
object QrCodeGenerator {

    private data class VersionSpec(
        val version: Int,
        val size: Int,
        val dataCodewords: Int,
        val eccCodewords: Int,
        val alignmentCenters: IntArray
    )

    private val versions = listOf(
        VersionSpec(1, 21, 19, 7, intArrayOf()),
        VersionSpec(2, 25, 34, 10, intArrayOf(6, 18)),
        VersionSpec(3, 29, 55, 15, intArrayOf(6, 22)),
        VersionSpec(4, 33, 80, 20, intArrayOf(6, 26)),
        VersionSpec(5, 37, 108, 26, intArrayOf(6, 30))
    )

    fun encode(text: String): Array<BooleanArray> {
        val bytes = text.toByteArray(Charsets.UTF_8)
        val spec = versions.firstOrNull { bytes.size + 2 <= it.dataCodewords } ?: versions.last()
        val maxBytes = spec.dataCodewords - 2
        val payload = if (bytes.size > maxBytes) bytes.copyOf(maxBytes) else bytes

        val bits = mutableListOf<Int>()
        fun pushBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) bits.add((value ushr i) and 1)
        }
        pushBits(0b0100, 4) // Byte mode
        pushBits(payload.size, 8)
        for (b in payload) pushBits(b.toInt() and 0xFF, 8)
        val totalDataBits = spec.dataCodewords * 8
        val termLen = minOf(4, totalDataBits - bits.size)
        pushBits(0, termLen)
        while (bits.size % 8 != 0) bits.add(0)
        var padToggle = 0
        while (bits.size < totalDataBits) {
            pushBits(if (padToggle % 2 == 0) 0xEC else 0x11, 8)
            padToggle++
        }

        val dataBytes = IntArray(spec.dataCodewords) { idx ->
            var v = 0
            for (b in 0 until 8) v = (v shl 1) or bits[idx * 8 + b]
            v
        }
        val eccBytes = reedSolomon(dataBytes, spec.eccCodewords)
        val allCodewords = dataBytes + eccBytes

        val n = spec.size
        val grid = Array(n) { BooleanArray(n) }
        val isFunction = Array(n) { BooleanArray(n) }

        fun setFunc(x: Int, y: Int, black: Boolean) {
            if (x in 0 until n && y in 0 until n) {
                grid[y][x] = black
                isFunction[y][x] = true
            }
        }

        fun drawFinder(cx: Int, cy: Int) {
            for (dy in -4..4) {
                for (dx in -4..4) {
                    val dist = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
                    val x = cx + dx
                    val y = cy + dy
                    if (x in 0 until n && y in 0 until n) {
                        setFunc(x, y, dist != 2 && dist != 4)
                    }
                }
            }
        }

        drawFinder(3, 3)
        drawFinder(n - 4, 3)
        drawFinder(3, n - 4)

        for (i in 8 until n - 8) {
            val b = i % 2 == 0
            setFunc(i, 6, b)
            setFunc(6, i, b)
        }

        for (ay in spec.alignmentCenters) {
            for (ax in spec.alignmentCenters) {
                if (isFunction[ay][ax]) continue
                for (dy in -2..2) {
                    for (dx in -2..2) {
                        val dist = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
                        setFunc(ax + dx, ay + dy, dist != 1)
                    }
                }
            }
        }

        // Reserve format info + dark module
        for (i in 0..8) {
            if (i != 6) {
                isFunction[8][i] = true
                isFunction[i][8] = true
            }
        }
        for (i in n - 8 until n) {
            isFunction[8][i] = true
            isFunction[i][8] = true
        }
        setFunc(8, n - 8, true)

        // Place data bits in zig-zag
        var bitIdx = 0
        val totalBits = allCodewords.size * 8
        var right = n - 1
        while (right >= 1) {
            if (right == 6) right--
            for (vert in 0 until n) {
                val upward = ((right + 1) and 2) == 0
                val y = if (upward) n - 1 - vert else vert
                for (j in 0..1) {
                    val x = right - j
                    if (!isFunction[y][x]) {
                        val bit = if (bitIdx < totalBits) {
                            (allCodewords[bitIdx ushr 3] ushr (7 - (bitIdx and 7))) and 1
                        } else 0
                        bitIdx++
                        val mask = ((x + y) % 2 == 0) // Mask 0
                        grid[y][x] = (bit == 1) xor mask
                    }
                }
            }
            right -= 2
        }

        // Format info for ECC Level L (01) + Mask 0 (000) -> 0x77C4 (15 bits)
        val formatBits = 0x77C4
        for (i in 0..5) setFunc(8, i, ((formatBits ushr i) and 1) == 1)
        setFunc(8, 7, ((formatBits ushr 6) and 1) == 1)
        setFunc(8, 8, ((formatBits ushr 7) and 1) == 1)
        setFunc(7, 8, ((formatBits ushr 8) and 1) == 1)
        for (i in 9..14) setFunc(14 - i, 8, ((formatBits ushr i) and 1) == 1)
        for (i in 0..7) setFunc(n - 1 - i, 8, ((formatBits ushr i) and 1) == 1)
        for (i in 8..14) setFunc(8, n - 15 + i, ((formatBits ushr i) and 1) == 1)

        return grid
    }

    private fun reedSolomon(data: IntArray, eccCount: Int): IntArray {
        val gen = IntArray(eccCount)
        gen[eccCount - 1] = 1
        var root = 1
        for (i in 0 until eccCount) {
            for (j in 0 until eccCount) {
                gen[j] = gfMul(gen[j], root)
                if (j + 1 < eccCount) gen[j] = gen[j] xor gen[j + 1]
            }
            root = gfMul(root, 0x02)
        }
        val rem = IntArray(eccCount)
        for (b in data) {
            val factor = b xor rem[0]
            System.arraycopy(rem, 1, rem, 0, eccCount - 1)
            rem[eccCount - 1] = 0
            for (j in 0 until eccCount) {
                rem[j] = rem[j] xor gfMul(gen[j], factor)
            }
        }
        return rem
    }

    private fun gfMul(x: Int, y: Int): Int {
        var a = x
        var b = y
        var r = 0
        for (i in 0 until 8) {
            if ((b and 1) != 0) r = r xor a
            val hi = a and 0x80
            a = (a shl 1) and 0xFF
            if (hi != 0) a = a xor 0x1D
            b = b ushr 1
        }
        return r
    }
}

@Composable
fun QrCodeMatrixView(
    payload: String,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    foreground: Color = Color(0xFF0B1D3A),
    background: Color = Color.White
) {
    val matrix = remember(payload) { QrCodeGenerator.encode(payload) }
    Canvas(
        modifier = modifier
            .size(size)
            .background(background)
            .padding(6.dp)
    ) {
        val count = matrix.size
        val cell = this.size.width / count
        for (y in 0 until count) {
            for (x in 0 until count) {
                if (matrix[y][x]) {
                    drawRect(
                        color = foreground,
                        topLeft = Offset(x * cell, y * cell),
                        size = Size(cell + 0.5f, cell + 0.5f)
                    )
                }
            }
        }
    }
}
