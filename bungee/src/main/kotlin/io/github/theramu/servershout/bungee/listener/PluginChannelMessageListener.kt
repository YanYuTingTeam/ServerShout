package io.github.theramu.servershout.bungee.listener

import io.github.theramu.servershout.common.HornProtocol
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
import java.util.*

/**
 * @author TheRamU
 * @since 2024/8/28 23:45
 */
class PluginChannelMessageListener : Listener {

    companion object {
        const val HORN = HornProtocol.CHANNEL
    }

    private fun submit(event: PluginMessageEvent) {
        val origin = event.sender as? Server ?: return
        val player = event.receiver as? ProxiedPlayer ?: return
        val current = { player.isConnected && player.server === origin }
        if (!current()) return
        val request = HornProtocol.read(event.data) ?: return
        if (!current()) return
        val service = (api as ServerShoutProxyApi).shoutChannelService
        service.submitHorn(BungeePlatformPlayer(player), request.text, current) { result ->
            if (current()) origin.sendData(HORN, HornProtocol.reply(request.id, result))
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
