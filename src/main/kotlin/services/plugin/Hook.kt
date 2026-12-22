package com.github.matin2.mcore.services.plugin

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.onSuccess
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.job
import org.bukkit.Bukkit
import org.bukkit.event.HandlerList
import org.bukkit.event.Listener
import org.bukkit.event.server.PluginDisableEvent
import org.bukkit.event.server.PluginEnableEvent
import org.bukkit.plugin.EventExecutor
import org.bukkit.plugin.Plugin
import kotlin.reflect.KProperty

@Suppress("unused")
abstract class Hook(val name: String) {
	
	lateinit var owner: KotlinPlugin private set
	
	lateinit var state: StateFlow<Boolean> private set
	inline val hooked get() = state.value
	
	private val bounded: MutableList<Bound<*>> = []
	
	infix fun hookTo(plugin: KotlinPlugin) {
		owner = plugin
		state = hookStateFlow(plugin)
	}
	
	protected fun <T> bind(binder: () -> T) = Bound(binder).also { bounded += it }
	
	protected open fun CoroutineScope.onEnabled() {}
	protected open fun onDisabled() {}
	protected open fun onMissing() {}
	protected open fun withCondition(plugin: Plugin): Boolean = true
	
	private fun hookStateFlow(owner: KotlinPlugin): StateFlow<Boolean> {
		
		val pluginManager = Bukkit.getPluginManager()
		val listener = object : Listener {}
		var coroutineScope: CoroutineScope? = null
		
		fun scope(): CoroutineScope {
			val owner = owner.lifecycleScope
			val scope = CoroutineScope(owner.coroutineContext + SupervisorJob(owner.coroutineContext.job))
			coroutineScope = scope
			return scope
		}
		
		fun initialize() = Bukkit.getPluginManager().getPlugin(name).let {
			it != null && it.isEnabled && withCondition(it)
		}.also { if (it) scope().onEnabled() else onMissing() }
		
		return callbackFlow {
			val onEnableExecutor = EventExecutor { _, event ->
				val plugin = (event as PluginEnableEvent).plugin
				if (plugin.name != name) return@EventExecutor
				val available = withCondition(plugin)
				trySend(available).onSuccess {
					if (available) scope().onEnabled()
				}
			}
			val onDisableExecutor = EventExecutor { _, event ->
				if ((event as PluginDisableEvent).plugin.name != name) return@EventExecutor
				trySend(false).onSuccess {
					onDisabled()
					bounded.forEach { it.reset() }
					coroutineScope?.let {
						it.cancel("Hook got disabled")
						coroutineScope = null
					}
				}
			}
			pluginManager.registerEvent(
				PluginEnableEvent::class.java, listener, NORMAL, onEnableExecutor, owner
			)
			pluginManager.registerEvent(
				PluginDisableEvent::class.java, listener, NORMAL, onDisableExecutor, owner
			)
			awaitClose { HandlerList.unregisterAll(listener) }
		}.buffer(onBufferOverflow = DROP_OLDEST).stateIn(owner.lifecycleScope, Eagerly, initialize())
	}
	
	operator fun getValue(thisRef: Any?, property: KProperty<*>) = hooked
	
	inner class Bound<Value>(private val binder: () -> Value) {
		
		private var value: Value? = null
		
		internal fun reset() {
			value = null
		}
		
		operator fun invoke(): Value? = value ?: (if (hooked) binder() else null).also { value = it }
		
		@Suppress("NOTHING_TO_INLINE")
		inline operator fun getValue(thisRef: Any?, property: KProperty<*>) = invoke()
	}
}
