@file:Suppress("unused")

package com.github.matin2.mcore.services.command.nested

import com.github.matin2.mcore.services.command.CommandArgumentBuilder
import com.github.matin2.mcore.services.command.CommandContext
import com.github.matin2.mcore.services.command.CommandCoroutineScope
import com.github.matin2.mcore.services.command.argument.ArgumentHolder
import com.github.matin2.mcore.services.command.argument.AsyncSuggestionHandler.suggest
import com.github.matin2.mcore.services.command.argument.CommandSuggestion
import com.mojang.brigadier.suggestion.Suggestions
import java.util.concurrent.CompletableFuture
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

class NestedArgument<T>(
	override val name: String,
	private val builder: CommandArgumentBuilder<*>,
	private val scope: CommandCoroutineScope
) : ArgumentHolder<T> {
	
	fun suggests(
		context: CoroutineContext = EmptyCoroutineContext,
		block: suspend CommandSuggestion.() -> Unit
	): NestedArgument<T> {
		builder.suggests { commandContext, builder ->
			val future = CompletableFuture<Suggestions>()
			scope()?.suggest(future, commandContext, builder, context, block) ?: error("Scope is unavailable")
			future
		}
		return this
	}
	
	fun suggestsNothing(): NestedArgument<T> {
		builder.suggests { _, _ -> Suggestions.empty() }
		return this
	}
}

context(context: CommandContext)
inline operator fun <reified T : Any> NestedArgument<T?>.invoke() = try {
	context.paperContext.getArgument(name, T::class.java)
} catch (_: IllegalArgumentException) {
	null
}

context(context: CommandContext)
inline operator fun <reified T : Any> NestedArgument<T?>.invoke(default: T): T = try {
	context.paperContext.getArgument(name, T::class.java)
} catch (_: IllegalArgumentException) {
	default
}

context(context: CommandContext)
inline fun <reified T : Any> NestedArgument<T?>.orElse(block: () -> T): T = try {
	context.paperContext.getArgument(name, T::class.java)
} catch (_: IllegalArgumentException) {
	block()
}
