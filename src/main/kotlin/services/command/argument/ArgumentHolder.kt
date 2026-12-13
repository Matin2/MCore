package com.github.matin2.mcore.services.command.argument

import com.github.matin2.mcore.services.command.CommandContext

interface ArgumentHolder<@Suppress("unused") T : Any> {
	
	val name: String
}

internal class ArgumentHolderImp<T : Any>(override val name: String) : ArgumentHolder<T>

context(context: CommandContext)
inline operator fun <reified T : Any> ArgumentHolder<T>.invoke(): T =
	context.paperContext.getArgument(name, T::class.java)
