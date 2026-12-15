@file:MustUseReturnValues

package com.github.matin2.mcore.services.command

import com.github.matin2.mcore.services.command.context.CommandRoot
import com.github.matin2.mcore.services.plugin.Bukkit
import com.github.matin2.mcore.services.plugin.KotlinPlugin
import com.mojang.brigadier.tree.LiteralCommandNode
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.job

class CommandRegistrar internal constructor(
	internal val root: CommandRoot,
	internal val node: LiteralCommandNode<CommandSourceStack>
) {
	
	fun register(lifecycleManager: LifecycleEventManager<*>) {
		lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { commands ->
			commands.registrar().register(node, root.getDescription(), root.aliases)
		}
	}
	
	fun enable(plugin: KotlinPlugin) {
		root._scope = CoroutineScope(
			plugin.coroutineContext + SupervisorJob(plugin.coroutineContext.job) + Dispatchers.Bukkit
		)
	}
	
	@Suppress("unused")
	fun registerEnabled(plugin: KotlinPlugin) {
		enable(plugin)
		register(plugin.lifecycleManager)
	}
}

fun command(
	name: String,
	aliases: Collection<String>,
	block: CommandRoot.() -> Unit
): CommandRegistrar = CommandRoot(name, aliases).run {
	block()
	CommandRegistrar(this, finalize().build())
}

@Suppress("NOTHING_TO_INLINE")
inline fun command(
	name: String,
	vararg aliases: String,
	noinline block: CommandRoot.() -> Unit
): CommandRegistrar = command(name, aliases.toList(), block)
