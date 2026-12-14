package com.github.matin2.mcore.services.command.argument

import com.github.matin2.mcore.services.command.CommandContext
import io.papermc.paper.command.brigadier.argument.resolvers.ArgumentResolver

interface ArgumentHolder<@Suppress("unused") T : Any> {
	
	val name: String
}

internal class ArgumentHolderImp<T : Any>(override val name: String) : ArgumentHolder<T>

context(context: CommandContext)
inline operator fun <reified T : Any> ArgumentHolder<T>.invoke(): T =
	context.paperContext.getArgument(name, T::class.java)

@JvmName("invokeAndResolve")
context(context: CommandContext)
inline operator fun <reified R : ArgumentResolver<T>, T : Any> ArgumentHolder<R>.invoke(): T =
	context.paperContext.getArgument(name, R::class.java).resolve(context.paperContext.source)
