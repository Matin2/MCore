@file:MustUseReturnValues

package com.github.matin2.mcore.services.command.nested.argument

import com.github.matin2.mcore.services.command.CommandArgumentBuilder
import com.github.matin2.mcore.services.command.CommandContext
import com.github.matin2.mcore.services.command.CommandCoroutineScope
import io.papermc.paper.command.brigadier.argument.resolvers.ArgumentResolver

class OptionalArgument<T : Any> internal constructor(
	name: String,
	builder: CommandArgumentBuilder<*>,
	scope: CommandCoroutineScope,
) : NestedArgument<T>(name, builder, scope)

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
