package io.github.theramu.servershout.common.config.settings

import io.github.theramu.servershout.common.config.settings.ServerListSettings.Mode
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ServerListSettingsTest {
    @Test
    fun mixedNamesAndPrefixes() {
        val whitelist = ServerListSettings(Mode.WHITELIST, listOf("lobby", "+bedwars", "+sky."))
        val blacklist = whitelist.copy(mode = Mode.BLACKLIST)
        for (name in listOf("lobby", "bedwars", "bedwars-01", "bedwars_2", "sky.1", "+bedwars")) {
            assertTrue(whitelist.isAllowed(name), name)
            assertFalse(blacklist.isAllowed(name), name)
        }
        for (name in listOf("lobby-01", "not-bedwars", "Bedwars-01", "skyX1")) {
            assertFalse(whitelist.isAllowed(name), name)
            assertTrue(blacklist.isAllowed(name), name)
        }
    }

    @Test
    fun emptyListsAndEmptyPrefix() {
        for (mode in Mode.entries) {
            assertTrue(ServerListSettings(mode, emptyList()).isAllowed("any-server"))
        }
        assertTrue(ServerListSettings(Mode.WHITELIST, listOf("+")).isAllowed("any-server"))
        assertFalse(ServerListSettings(Mode.BLACKLIST, listOf("+")).isAllowed("any-server"))
    }

    @Test
    fun nonStringYamlEntriesDoNotMatch() {
        val settings = ServerListSettings.deserialize(mapOf("mode" to "whitelist", "servers" to listOf(1, null, "+bw")))
        assertFalse(settings.isAllowed("1"))
        assertTrue(settings.isAllowed("bw-01"))

        val invalidOnly = ServerListSettings.deserialize(mapOf("mode" to "whitelist", "servers" to listOf(null, 1)))
        assertFalse(invalidOnly.isAllowed("lobby"))
        assertTrue(invalidOnly.copy(mode = Mode.BLACKLIST).isAllowed("lobby"))
    }
}
