package io.github.theramu.servershout.common

import io.github.theramu.servershout.common.service.ShoutChannelService.Result
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.util.UUID

/** AerVexHorn translates RainX events on Bukkit. The proxy never loads the UI plugin's classes. */
object HornProtocol {
    const val CHANNEL = "servershout:horn"
    const val MAX_TEXT_LENGTH = 50
    // Version, request UUID and writeUTF length. Each UTF-16 unit takes at most three bytes.
    private const val HEADER = 1 + 16 + 2

    data class Request(val id: UUID, val text: String)

    fun read(data: ByteArray): Request? {
        if (data.size !in HEADER..(HEADER + 3 * MAX_TEXT_LENGTH)) return null
        return try {
            DataInputStream(ByteArrayInputStream(data)).use { input ->
                if (input.readUnsignedByte() != 1) return null
                val request = Request(UUID(input.readLong(), input.readLong()), input.readUTF())
                request.takeIf { input.available() == 0 }
            }
        } catch (_: IOException) {
            null
        }
    }

    fun reply(id: UUID, result: Result): ByteArray {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { out ->
            out.writeByte(2)
            out.writeLong(id.mostSignificantBits)
            out.writeLong(id.leastSignificantBits)
            out.writeUTF(result.name)
        }
        return bytes.toByteArray()
    }
}
