package com.github.matin2.mcore.services.plugin

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.awaitClose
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
	
	/** Represents the current hook state and any changes to it. */
	lateinit var state: StateFlow<Boolean> private set
	
	/** Whether this hook is currently enabled. */
	inline val hooked get() = state.value
	
	private val bounded: MutableList<Bound<*>> = []
	
	/**
	 * Declares that this hook belongs to [plugin].
	 *
	 * @param plugin Owner of this hook.
	 */
	infix fun hookTo(plugin: KotlinPlugin) {
		owner = plugin
		state = hookStateFlow(plugin)
	}
	
	/** Binds the availability of the value of [binder] to the hook's lifecycle. */
	protected fun <T> bind(binder: () -> T) = Bound(binder).also { bounded += it }
	
	/**
	 * Called when this hook is hooked to its owner.
	 *
	 * @receiver A [CoroutineScope] bound to the lifecycle of the hook and its
	 *    owner.
	 */
	protected open fun CoroutineScope.onEnabled() {}
	
	/** Called when this hook is unhooked from its owner. */
	protected open fun onDisabled() {}
	
	/** Called during startup when this hook is not available. */
	protected open fun onMissing() {}
	
	/**
	 * Used to add additional condition for the hook to be considered hooked.
	 *
	 * @param plugin Hook's plugin representation.
	 * @return Additional condition.
	 */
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
				if (hooked) return@EventExecutor
				val plugin = (event as PluginEnableEvent).plugin
				if (plugin.name != name) return@EventExecutor
				val available = withCondition(plugin)
				trySend(available)
				if (available) scope().onEnabled()
			}
			val onDisableExecutor = EventExecutor { _, event ->
				if (!hooked || (event as PluginDisableEvent).plugin.name != name) return@EventExecutor
				trySend(false)
				onDisabled()
				coroutineScope?.let {
					it.cancel("Hook got disabled")
					coroutineScope = null
				}
				bounded.forEach { it.reset() }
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
	
	/** Whether this hook is currently enabled. */
	operator fun getValue(thisRef: Any?, property: KProperty<*>) = hooked
	
	/**
	 * Holder of the value bounded to hook's lifecycle.
	 *
	 * @param Value Type of the bounded value
	 */
	inner class Bound<Value> internal constructor(private val binder: () -> Value) {
		
		private var value: Value? = null
		
		internal fun reset() {
			value = null
		}
		
		/** @return The bounded value if the hook is hooked, null otherwise. */
		operator fun invoke(): Value? = value ?: (if (hooked) binder() else null).also { value = it }
		
		/** @return The bounded value if the hook is hooked, null otherwise. */
		@Suppress("NOTHING_TO_INLINE")
		inline operator fun getValue(thisRef: Any?, property: KProperty<*>) = invoke()
	}
}
