package com.ulrezaj.ozm_ai.data.encoder

import com.ulrezaj.ozm_ai.domain.model.GrayImage
import java.io.ByteArrayOutputStream
import java.io.OutputStream

class BmpEncoder {

    fun encode(image: GrayImage, outputStream: OutputStream) {
        val width = image.width
        val height = image.height

        val rowSize = ((width * 3 + 3) / 4) * 4
        val pixelDataSize = rowSize * height
        val fileSize = 54 + pixelDataSize

        val header = ByteArray(54)

        header[0] = 'B'.code.toByte()
        header[1] = 'M'.code.toByte()

        writeInt32(header, 2, fileSize)

        header[6] = 0
        header[7] = 0
        header[8] = 0
        header[9] = 0

        writeInt32(header, 10, 54)
        writeInt32(header, 14, 40)
        writeInt32(header, 18, width)
        writeInt32(header, 22, height)

        header[26] = 1
        header[27] = 0
        header[28] = 24
        header[29] = 0

        writeInt32(header, 30, 0)
        writeInt32(header, 34, pixelDataSize)
        writeInt32(header, 38, 2835)
        writeInt32(header, 42, 2835)
        writeInt32(header, 46, 0)
        writeInt32(header, 50, 0)

        outputStream.write(header)

        val rowPadding = rowSize - width * 3
        val paddingBytes = ByteArray(rowPadding)

        for (y in height - 1 downTo 0) {
            for (x in 0 until width) {
                val pixelVal = (image[x, y].coerceIn(0f, 1f) * 255f).toInt()
                outputStream.write(pixelVal)
                outputStream.write(pixelVal)
                outputStream.write(pixelVal)
            }
            if (rowPadding > 0) {
                outputStream.write(paddingBytes, 0, rowPadding)
            }
        }
        outputStream.flush()
    }

    fun encodeToBytes(image: GrayImage): ByteArray {
        val baos = ByteArrayOutputStream()
        encode(image, baos)
        return baos.toByteArray()
    }

    private fun writeInt32(buffer: ByteArray, offset: Int, value: Int) {
        buffer[offset] = (value and 0xFF).toByte()
        buffer[offset + 1] = ((value ushr 8) and 0xFF).toByte()
        buffer[offset + 2] = ((value ushr 16) and 0xFF).toByte()
        buffer[offset + 3] = ((value ushr 24) and 0xFF).toByte()
    }
}
