@file:Suppress("unused")

package com.github.matin2.mcore.services.command.nested

import com.github.matin2.mcore.services.command.CommandArgumentBuilder
import com.github.matin2.mcore.services.command.CommandContext
import com.github.matin2.mcore.services.command.CommandCoroutineScope
import com.github.matin2.mcore.services.command.argument.ArgumentHolder
import com.github.matin2.mcore.services.command.argument.AsyncSuggestionHandler.suggest
import com.github.matin2.mcore.services.command.argument.CommandSuggestion
import com.mojang.brigadier.suggestion.Suggestions
import io.papermc.paper.command.brigadier.argument.resolvers.ArgumentResolver
import java.util.concurrent.CompletableFuture
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

open class NestedArgument<T : Any>(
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

class OptionalArgument<T : Any>(
	name: String,
	builder: CommandArgumentBuilder<*>,
	scope: CommandCoroutineScope,
) : NestedArgument<T>(name, builder, scope)

open class LiteralsArgument<T : Any>(override val name: String) : ArgumentHolder<T>
class OptionalLiteralsArgument<T : Any>(name: String) : LiteralsArgument<T>(name)

context(context: CommandContext)
inline operator fun <reified T : Any> OptionalArgument<T>.invoke(): T? = try {
	context.paperContext.getArgument(name, T::class.java)
} catch (_: IllegalArgumentException) {
	null
}

context(context: CommandContext)
inline operator fun <reified T : Any> OptionalArgument<T>.invoke(default: T): T = try {
	context.paperContext.getArgument(name, T::class.java)
} catch (_: IllegalArgumentException) {
	default
}

@JvmName("invokeAndResolve")
context(context: CommandContext)
inline operator fun <reified R : ArgumentResolver<T>, T : Any> OptionalArgument<R>.invoke(): T? = try {
	context.paperContext.getArgument(name, R::class.java).resolve(context.paperContext.source)
} catch (_: IllegalArgumentException) {
	null
}

@JvmName("invokeAndResolve")
context(context: CommandContext)
inline operator fun <reified R : ArgumentResolver<T>, T : Any> OptionalArgument<R>.invoke(default: T): T = try {
	context.paperContext.getArgument(name, R::class.java).resolve(context.paperContext.source)
} catch (_: IllegalArgumentException) {
	default
}
