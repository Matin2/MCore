@file:Suppress("unused")
@file:MustUseReturnValues

package com.github.matin2.mcore.services.command.nested.argument

import com.github.matin2.mcore.services.command.CommandArgumentBuilder
import com.github.matin2.mcore.services.command.CommandContext
import com.github.matin2.mcore.services.command.CommandCoroutineScope
import com.github.matin2.mcore.services.command.argument.AsyncSuggestionHandler.suggest
import com.github.matin2.mcore.services.command.argument.CommandSuggestion
import com.mojang.brigadier.suggestion.Suggestions
import io.papermc.paper.command.brigadier.argument.resolvers.ArgumentResolver
import java.util.concurrent.CompletableFuture
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

open class NestedArgument<T : Any> internal constructor(
	val name: String,
	private val builder: CommandArgumentBuilder<*>,
	private val scope: CommandCoroutineScope
) {
	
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
inline operator fun <reified T : Any> NestedArgument<T>.invoke(): T =
	context.paperContext.getArgument(name, T::class.java)

@JvmName("invokeAndResolve")
context(context: CommandContext)
inline operator fun <reified R : ArgumentResolver<T>, T : Any> NestedArgument<R>.invoke(): T =
	context.paperContext.getArgument(name, R::class.java).resolve(context.paperContext.source)
