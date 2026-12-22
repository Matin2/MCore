package com.github.matin2.mcore.utils.event_flows

import com.github.matin2.mcore.services.plugin.KotlinPlugin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.shareIn
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.plugin.Plugin

inline fun <reified E : Event> CoroutineScope.sharedEventFlow(
	plugin: Plugin,
	priority: EventPriority = NORMAL,
	ignoreCancelled: Boolean = false,
	start: SharingStarted = Eagerly,
	buffer: Int = BUFFERED
) = plugin.eventFlow<E>(priority, ignoreCancelled)
	.buffer(buffer, DROP_OLDEST)
	.shareIn(this, start, 1)

@Suppress("unused")
inline fun <reified E : Event> KotlinPlugin.sharedEventFlow(
	priority: EventPriority = NORMAL,
	ignoreCancelled: Boolean = false,
	start: SharingStarted = Eagerly,
	buffer: Int = BUFFERED,
) = lifecycleScope.sharedEventFlow<E>(this, priority, ignoreCancelled, start, buffer)
