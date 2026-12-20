@file:MustUseReturnValues

package com.github.matin2.mcore.services.command

import com.github.matin2.mcore.services.command.context.CommandRoot
import com.github.matin2.mcore.services.plugin.KotlinPlugin
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import org.bukkit.entity.Player

@Suppress("unused")
class CommandRegistrar internal constructor(private val root: CommandRoot) {
	
	fun register(lifecycleManager: LifecycleEventManager<*>) {
		lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { commands ->
			commands.registrar().register(root.finalize().build(), root.getDescription(), root.aliases)
		}
	}
	
	fun enable(plugin: KotlinPlugin) {
		val pluginScope = plugin.lifecycleScope
		root._scope = CoroutineScope(pluginScope.coroutineContext + SupervisorJob(pluginScope.coroutineContext.job))
		plugin.server.onlinePlayers.forEach(Player::updateCommands)
	}
	
	fun registerEnabled(plugin: KotlinPlugin) {
		register(plugin.lifecycleManager)
		enable(plugin)
	}
	
	fun unregister(plugin: KotlinPlugin) {
		root._scope?.cancel("Command ${root.name} has been unregistered")
		root._scope = null
		
		val commandMap = plugin.server.commandMap
		val namespace = plugin.namespace()
		
		buildSet {
			add(root.name)
			add("$namespace:${root.name}")
			root.aliases.forEach { alias ->
				add(alias)
				add("$namespace:$alias")
			}
		}.forEach { label ->
			commandMap.getCommand(label)?.unregister(commandMap)
			commandMap.knownCommands.remove(label)
		}
		
		plugin.server.onlinePlayers.forEach(Player::updateCommands)
	}
}

fun command(
	name: String,
	aliases: Collection<String>,
	block: CommandRoot.() -> Unit
): CommandRegistrar = CommandRegistrar(CommandRoot(name, aliases).apply(block))

@Suppress("NOTHING_TO_INLINE")
inline fun command(
	name: String,
	vararg aliases: String,
	noinline block: CommandRoot.() -> Unit
): CommandRegistrar = command(name, aliases.toList(), block)
