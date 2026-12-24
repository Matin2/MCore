package com.github.matin2.mcore.services.command.nested

import com.github.matin2.mcore.services.command.CommandArgumentBuilder
import com.github.matin2.mcore.services.command.CommandCoroutineScope
import com.github.matin2.mcore.services.command.argument.ArgumentHolder
import com.github.matin2.mcore.services.command.argument.AsyncSuggestionHandler.suggest
import com.github.matin2.mcore.services.command.argument.CommandSuggestion
import com.mojang.brigadier.suggestion.Suggestions
import java.util.concurrent.CompletableFuture
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

@Suppress("unused")
open class NestedArgument<T : Any> internal constructor(
	name: String,
	private val builder: CommandArgumentBuilder<*>,
	private val scope: CommandCoroutineScope
) : ArgumentHolder<T>(name) {
	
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

class OptionalArgument<T : Any> internal constructor(
	name: String,
	builder: CommandArgumentBuilder<*>,
	scope: CommandCoroutineScope,
) : NestedArgument<T>(name, builder, scope)

open class LiteralsArgument<T : Any> internal constructor(name: String, internal val depth: Int) :
	ArgumentHolder<T>(name)

class OptionalLiteralsArgument<T : Any> internal constructor(name: String, depth: Int) :
	LiteralsArgument<T>(name, depth)
