package com.github.matin2.mcore.services.command.execution

import com.github.matin2.mcore.services.command.CommandCoroutineScope
import com.github.matin2.mcore.services.command.ExecutionBlock
import com.github.matin2.mcore.utils.component.component
import com.mojang.brigadier.Command
import com.mojang.brigadier.exceptions.CommandSyntaxException
import io.papermc.paper.command.brigadier.CommandSourceStack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import org.bukkit.command.CommandSender
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.reflect.KClass
import kotlin.reflect.full.isSubclassOf

@Suppress("unused")
abstract class CommandExecutor {
	
	@PublishedApi
	internal val executions = HashMap<KClass<out CommandSender>, Execution>()
	
	inline fun executes(
		context: CoroutineContext = EmptyCoroutineContext,
		crossinline block: ExecutionBlock<CommandSender>
	) {
		executions[CommandSender::class] = Execution(context) { block(source.executor ?: source.sender) }
	}
	
	inline fun <reified Sender : CommandSender> executes(
		context: CoroutineContext = EmptyCoroutineContext,
		crossinline block: ExecutionBlock<Sender>
	) {
		executions[Sender::class] = Execution(context) {
			val sender = source.executor ?: source.sender
			block(sender as Sender)
		}
	}
	
	protected fun buildCommand(scope: CommandCoroutineScope) = Command<CommandSourceStack> { context ->
		val executor = executions.firstNotNullOfOrNull { [senderType, execution] ->
			val sender = context.source.executor ?: context.source.sender
			execution.takeIf { sender::class.isSubclassOf(senderType) }
		} ?: return@Command 0
		scope()?.launch(executor.context) {
			try {
				executor.block(CommandExecution(context))
			} catch (_: CancellationException) {
				ensureActive()
			} catch (e: CommandSyntaxException) {
				context.source.sendFailure(e.componentMessage() ?: component(e.rawMessage.string))
			} catch (e: Exception) {
				context.source.sendFailure(component("Failed to execute command."))
				e.printStackTrace()
			}
		}
		1
	}
	
	@PublishedApi
	internal data class Execution(val context: CoroutineContext, val block: suspend CommandExecution.() -> Unit)
}
