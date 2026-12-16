package io.github.theramu.servershout.bungee.listener

import io.github.theramu.servershout.common.ServerShoutApi
import io.github.theramu.servershout.common.ServerShoutProxyApi
import io.github.theramu.servershout.bungee.platform.player.BungeePlatformPlayer
import net.md_5.bungee.api.connection.ProxiedPlayer
import net.md_5.bungee.api.connection.Server
import net.md_5.bungee.api.event.PluginMessageEvent
import net.md_5.bungee.api.plugin.Listener
import net.md_5.bungee.event.EventHandler
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.IOException
import java.util.*

/**
 * @author TheRamU
 * @since 2024/8/28 23:45
 */
class PluginChannelMessageListener : Listener {

    companion object {
        const val HORN = "servershout:horn"
    }

    private fun submit(event: PluginMessageEvent) {
        val origin = event.sender as? Server ?: return
        val player = event.receiver as? ProxiedPlayer ?: return
        val current = { player.isConnected && player.server === origin }
        if (!current() || event.data.size !in 19..169) return
        try {
            DataInputStream(ByteArrayInputStream(event.data)).use { input ->
                if (input.readUnsignedByte() != 1) return
                val request = UUID(input.readLong(), input.readLong())
                val text = input.readUTF()
                if (input.available() != 0 || !current()) return
                val service = (api as ServerShoutProxyApi).shoutChannelService
                service.submitHorn(BungeePlatformPlayer(player), text, current) { result ->
                    if (current()) {
                        val bytes = ByteArrayOutputStream()
                        DataOutputStream(bytes).use { out ->
                            out.writeByte(2)
                            out.writeLong(request.mostSignificantBits)
                            out.writeLong(request.leastSignificantBits)
                            out.writeUTF(result.name)
                        }
                        origin.sendData(HORN, bytes.toByteArray())
                    }
                }
            }
        } catch (_: IOException) {
            // Ignore incomplete plugin messages.
        }
    }

    private val api get() = ServerShoutApi.api
    private val balanceService get() = api.balanceService

    @EventHandler
    fun onPluginMessage(event: PluginMessageEvent) {
        if (event.tag == HORN) {
            if (event.isCancelled) return
            event.isCancelled = true
            submit(event)
            return
        }
        if (event.tag == ServerShoutProxyApi.SHOUT_MESSAGE_CHANNEL) {
            event.isCancelled = true
            return
        }
        if (event.tag != "servershout:main") return
        DataInputStream(ByteArrayInputStream(event.data)).use { input ->
            val type = input.readUTF()
            if (type == "UPDATE_BALANCE") {
                val uuid = input.readUTF()
                balanceService.removeCache(UUID.fromString(uuid))
            }
        }
    }
}
