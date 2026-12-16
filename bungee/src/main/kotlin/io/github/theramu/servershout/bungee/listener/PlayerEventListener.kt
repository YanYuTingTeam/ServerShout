package io.github.theramu.servershout.bungee.listener

import io.github.theramu.servershout.bungee.platform.player.BungeePlatformPlayer
import io.github.theramu.servershout.common.ServerShoutApi
import io.github.theramu.servershout.common.ServerShoutProxyApi
import net.md_5.bungee.api.connection.ProxiedPlayer
import net.md_5.bungee.api.event.PlayerDisconnectEvent
import net.md_5.bungee.api.event.ChatEvent
import net.md_5.bungee.api.event.PostLoginEvent
import net.md_5.bungee.api.plugin.Listener
import net.md_5.bungee.event.EventHandler
import net.md_5.bungee.event.EventPriority

/**
 * @author TheRamU
 * @since 2024/8/28 21:36
 */
class PlayerEventListener : Listener {

    private val api get() = ServerShoutApi.api as ServerShoutProxyApi
    private val shoutChannelService get() = api.shoutChannelService

    // 普通聊天在 NORMAL 阶段会被替换成星号, 大喇叭需要先检查原文.
    @EventHandler(priority = EventPriority.LOW)
    fun onHorn(event: ChatEvent) {
        if (!event.isCancelled && shoutChannelService.matchesHorn(event.message)) onChat(event)
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    fun onChat(event: ChatEvent) {
        val sender = event.sender
        if (event.isCancelled || sender !is ProxiedPlayer || sender.server == null) return
        val valid = shoutChannelService.shout(BungeePlatformPlayer(sender), event.message)
        if (valid) event.isCancelled = true
    }

    @EventHandler
    fun onPostLogin(event: PostLoginEvent) {
        api.removeCache(event.player.uniqueId)
    }

    @EventHandler
    fun onPlayerDisconnect(event: PlayerDisconnectEvent) {
        api.removeCache(event.player.uniqueId)
    }
}