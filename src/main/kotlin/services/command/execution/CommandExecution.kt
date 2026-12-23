package com.github.matin2.mcore.services.command.execution

import com.github.matin2.mcore.services.command.CommandContext
import com.github.matin2.mcore.services.command.CommandDsl
import com.github.matin2.mcore.services.command.CommandSource
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.MessageComponentSerializer
import kotlinx.coroutines.CoroutineScope
import net.kyori.adventure.text.Component
import com.mojang.brigadier.context.CommandContext as PaperContext

@CommandDsl
@Suppress("unused", "NOTHING_TO_INLINE")
class CommandExecution internal constructor(
	override val paperContext: PaperContext<CommandSourceStack>,
	parentScope: CoroutineScope,
) : CommandContext, CoroutineScope by parentScope {
	
	val source: CommandSource = CommandSource(paperContext.source)
	inline val input: String get() = paperContext.input
	
	private val messageSerializer by lazy { MessageComponentSerializer.message() }
	
	fun fail(message: Component): Nothing =
		throw SimpleCommandExceptionType(messageSerializer.serialize(message)).create()
	
	inline fun fail(message: String): Nothing = throw SimpleCommandExceptionType { message }.create()
}
