package com.github.matin2.mcore.services.command.execution

import com.github.matin2.mcore.services.command.CommandContext
import com.github.matin2.mcore.services.command.CommandDsl
import com.github.matin2.mcore.services.command.PaperCommandContext
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.MessageComponentSerializer
import net.kyori.adventure.text.Component


@JvmInline
@CommandDsl
@Suppress("unused", "NOTHING_TO_INLINE")
value class CommandExecution internal constructor(override val paperContext: PaperCommandContext) : CommandContext {
	
	inline val source: CommandSourceStack get() = paperContext.source
	inline val input: String get() = paperContext.input
	
	inline fun fail(message: Component): Nothing =
		throw SimpleCommandExceptionType(MessageComponentSerializer.message().serialize(message)).create()
	
	inline fun fail(message: String): Nothing = throw SimpleCommandExceptionType { message }.create()
}
