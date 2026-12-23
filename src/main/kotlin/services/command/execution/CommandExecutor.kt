package com.github.matin2.mcore.services.command.execution

import com.github.matin2.mcore.services.command.CommandCoroutineScope
import com.github.matin2.mcore.utils.component.component
import com.mojang.brigadier.Command
import com.mojang.brigadier.exceptions.CommandSyntaxException
import io.papermc.paper.command.brigadier.CommandSourceStack
import kotlinx.coroutines.*
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.command.CommandSender
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.reflect.KClass
import kotlin.reflect.full.isSubclassOf

@Suppress("unused")
abstract class CommandExecutor internal constructor() {
	
	@PublishedApi
	internal val executions = HashMap<KClass<out CommandSender>, Execution>()
	
	fun executes(context: CoroutineContext = EmptyCoroutineContext, block: CommandExecution.() -> Unit) {
		executions[CommandSender::class] = Execution(context, block)
	}
	
	inline fun <reified Sender : CommandSender> executes(
		context: CoroutineContext = EmptyCoroutineContext,
		crossinline block: CommandExecution.(Sender) -> Unit
	) {
		executions[Sender::class] = Execution(context) { block(source.sender as Sender) }
	}
	
	protected fun buildCommand(scope: CommandCoroutineScope) = Command<CommandSourceStack> { context ->
		val sender = context.source.executor ?: context.source.sender
		val executor = executions.filterKeys {
			sender::class.isSubclassOf(it)
		}.values.firstOrNull() ?: return@Command 0
		scope()?.let {
			@OptIn(ExperimentalCoroutinesApi::class)
			CoroutineScope(it.coroutineContext + Job(it.coroutineContext.job.parent!!))
		}?.launch(executor.context) {
			try {
				executor.block(CommandExecution(context, this))
			} catch (e: CancellationException) {
				throw e
			} catch (e: CommandSyntaxException) {
				context.source.sendFailure(
					e.componentMessage()?.colorIfAbsent(NamedTextColor.RED)
						?: component(e.rawMessage.string, NamedTextColor.RED)
				)
			}
		} ?: return@Command 0
		1
	}
	
	@PublishedApi
	internal data class Execution(val context: CoroutineContext, val block: suspend CommandExecution.() -> Unit)
}
