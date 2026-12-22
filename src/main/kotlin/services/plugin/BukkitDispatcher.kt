@file:Suppress("unused")

package com.github.matin2.mcore.services.plugin

import kotlinx.coroutines.*
import org.bukkit.Bukkit
import org.bukkit.plugin.Plugin
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.resume

/**
 * A [CoroutineDispatcher] that is confined to bukkit/paper main server
 * thread.
 *
 * Usages of [delay] and [withTimeout]/[withTimeoutOrNull] will have their
 * duration converted to server ticks.
 */
@Suppress("UnusedReceiverParameter")
val Dispatchers.Bukkit: CoroutineDispatcher get() = BukkitDispatcher

@OptIn(InternalCoroutinesApi::class)
internal object BukkitDispatcher : CoroutineDispatcher(), Delay {
	
	private val scheduler = Bukkit.getScheduler()
	private lateinit var plugin: Plugin
	
	override fun isDispatchNeeded(context: CoroutineContext) = !Bukkit.isPrimaryThread()
	
	override fun dispatch(context: CoroutineContext, block: Runnable) {
		val task = scheduler.runTask(plugin, block)
		context.job.invokeOnCompletion { if (it != null) task.cancel() }
	}
	
	override fun scheduleResumeAfterDelay(timeMillis: Long, continuation: CancellableContinuation<Unit>) {
		val task = scheduler.runTaskLater(plugin, Runnable { continuation.resume(Unit) }, timeMillis / 50)
		continuation.invokeOnCancellation { task.cancel() }
	}
	
	override fun invokeOnTimeout(
		timeMillis: Long,
		block: Runnable,
		context: CoroutineContext
	): DisposableHandle {
		val task = scheduler.runTaskLater(plugin, block, timeMillis / 50)
		return DisposableHandle { task.cancel() }
	}
	
	fun Plugin.initBukkitDispatcher() {
		plugin = this
	}
}
