package com.github.matin2.mcore.utils.eventflow

import com.github.matin2.mcore.services.plugin.KotlinPlugin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.stateIn
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.plugin.Plugin

inline fun <reified E : Event> CoroutineScope.stateEventFlow(
	plugin: Plugin,
	initialValue: E,
	priority: EventPriority = NORMAL,
	ignoreCancelled: Boolean = false,
	start: SharingStarted = Eagerly,
	buffer: Int = BUFFERED
) = plugin.eventFlow<E>(priority, ignoreCancelled)
	.buffer(buffer, DROP_OLDEST)
	.stateIn(this, start, initialValue)

@Suppress("unused")
inline fun <reified E : Event> KotlinPlugin.stateEventFlow(
	initialValue: E,
	priority: EventPriority = NORMAL,
	ignoreCancelled: Boolean = false,
	start: SharingStarted = Eagerly,
	buffer: Int = BUFFERED,
) = lifecycleScope.stateEventFlow<E>(this, initialValue, priority, ignoreCancelled, start, buffer)
