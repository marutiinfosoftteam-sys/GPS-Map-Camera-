package com.example.gpsmapcamera.data.media

/**
 * Small standard-conformant QR encoder (byte mode, error correction level M, versions 3-5), so the
 * code on Scan Location stamps opens the photo's position in any scanner without extra libraries.
 */
object QrCodeGenerator {

    private class Version(val number: Int, val dataPerBlock: Int, val blocks: Int, val ecPerBlock: Int) {
        val size = 17 + number * 4
        val dataCodewords = dataPerBlock * blocks
        val maxBytes = dataCodewords - 2
        val alignment = size - 7
    }

    private val versions = listOf(
        Version(number = 3, dataPerBlock = 44, blocks = 1, ecPerBlock = 26),
        Version(number = 4, dataPerBlock = 32, blocks = 2, ecPerBlock = 18),
        Version(number = 5, dataPerBlock = 43, blocks = 2, ecPerBlock = 24)
    )

    /** Payloads longer than 84 bytes are cut; map links are at most about 50. */
    fun generateMatrix(payload: String): Array<BooleanArray> {
        val bytes = payload.toByteArray(Charsets.UTF_8).let { it.copyOf(minOf(it.size, versions.last().maxBytes)) }
        val version = versions.first { bytes.size <= it.maxBytes }
        val size = version.size
        val grid = Array(size) { BooleanArray(size) }
        val reserved = Array(size) { BooleanArray(size) }

        fun set(x: Int, y: Int, dark: Boolean) {
            grid[y][x] = dark
            reserved[y][x] = true
        }

        for ((cx, cy) in listOf(3 to 3, size - 4 to 3, 3 to size - 4)) {
            for (dy in -4..4) for (dx in -4..4) {
                val x = cx + dx
                val y = cy + dy
                if (x !in 0 until size || y !in 0 until size) continue
                val ring = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
                set(x, y, ring != 2 && ring != 4)
            }
        }
        for (i in 8 until size - 8) {
            set(i, 6, i % 2 == 0)
            set(6, i, i % 2 == 0)
        }
        for (dy in -2..2) for (dx in -2..2) {
            set(version.alignment + dx, version.alignment + dy, maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy)) != 1)
        }
        drawFormatInfo(size, ::set)

        // Data modules, zig-zagging upwards from the bottom right corner, with mask pattern 0.
        val codewords = encodeCodewords(bytes, version)
        var bit = 0
        var right = size - 1
        while (right >= 1) {
            if (right == 6) right = 5
            for (step in 0 until size) {
                val upward = ((right + 1) and 2) == 0
                val y = if (upward) size - 1 - step else step
                for (x in intArrayOf(right, right - 1)) {
                    if (reserved[y][x]) continue
                    val value = bit < codewords.size * 8 && ((codewords[bit ushr 3] ushr (7 - (bit and 7))) and 1) == 1
                    grid[y][x] = value xor ((x + y) % 2 == 0)
                    bit++
                }
            }
            right -= 2
        }
        return grid
    }

    private fun drawFormatInfo(size: Int, set: (Int, Int, Boolean) -> Unit) {
        // Level M (00) with mask 0 (000), BCH remainder 0, XOR mask 0x5412.
        val format = 0x5412
        fun bit(i: Int) = ((format ushr i) and 1) == 1
        for (i in 0..5) set(8, i, bit(i))
        set(8, 7, bit(6))
        set(8, 8, bit(7))
        set(7, 8, bit(8))
        for (i in 9..14) set(14 - i, 8, bit(i))
        for (i in 0..7) set(size - 1 - i, 8, bit(i))
        for (i in 8..14) set(8, size - 15 + i, bit(i))
        set(8, size - 8, true)
    }

    private fun encodeCodewords(bytes: ByteArray, version: Version): IntArray {
        val data = IntArray(version.dataCodewords)
        var pos = 0
        fun append(value: Int, length: Int) {
            for (i in length - 1 downTo 0) {
                if (((value ushr i) and 1) == 1) data[pos ushr 3] = data[pos ushr 3] or (1 shl (7 - (pos and 7)))
                pos++
            }
        }
        append(0b0100, 4)
        append(bytes.size, 8)
        bytes.forEach { append(it.toInt() and 0xFF, 8) }
        // The 4-bit terminator is already zero; fill the rest with the standard pad bytes.
        var pad = 0xEC
        for (i in bytes.size + 2 until data.size) {
            data[i] = pad
            pad = pad xor 0xEC xor 0x11
        }

        val blocks = List(version.blocks) { b ->
            data.copyOfRange(b * version.dataPerBlock, (b + 1) * version.dataPerBlock)
        }
        val generator = reedSolomonGenerator(version.ecPerBlock)
        val corrections = blocks.map { reedSolomonRemainder(it, generator) }
        val out = ArrayList<Int>()
        for (i in 0 until version.dataPerBlock) blocks.forEach { out.add(it[i]) }
        for (i in 0 until version.ecPerBlock) corrections.forEach { out.add(it[i]) }
        return out.toIntArray()
    }

    private fun multiply(x: Int, y: Int): Int {
        var z = 0
        for (i in 7 downTo 0) {
            z = (z shl 1) xor ((z ushr 7) * 0x11D)
            z = z xor (((y ushr i) and 1) * x)
        }
        return z and 0xFF
    }

    private fun reedSolomonGenerator(degree: Int): IntArray {
        val result = IntArray(degree)
        result[degree - 1] = 1
        var root = 1
        repeat(degree) {
            for (j in 0 until degree) {
                result[j] = multiply(result[j], root)
                if (j + 1 < degree) result[j] = result[j] xor result[j + 1]
            }
            root = multiply(root, 2)
        }
        return result
    }

    private fun reedSolomonRemainder(data: IntArray, generator: IntArray): IntArray {
        val result = IntArray(generator.size)
        for (b in data) {
            val factor = b xor result[0]
            System.arraycopy(result, 1, result, 0, result.size - 1)
            result[result.size - 1] = 0
            for (i in result.indices) result[i] = result[i] xor multiply(generator[i], factor)
        }
        return result
    }
}
