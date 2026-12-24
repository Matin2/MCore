package com.github.matin2.mcore.services.command

import com.github.matin2.mcore.services.command.argument.ArgumentHolder
import com.github.matin2.mcore.services.command.nested.LiteralsArgument
import com.github.matin2.mcore.services.command.nested.OptionalArgument
import com.github.matin2.mcore.services.command.nested.OptionalLiteralsArgument
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.argument.resolvers.ArgumentResolver

@MustUseReturnValues
abstract class CommandContext internal constructor(val paperContext: CommandContext<CommandSourceStack>) {
	
	//Argument Holder invokers
	
	inline operator fun <reified T : Any> ArgumentHolder<T>.invoke(): T =
		paperContext.getArgument(name, T::class.java)
	
	@JvmName("invokeAndResolve")
	inline operator fun <reified R : ArgumentResolver<T>, T : Any> ArgumentHolder<R>.invoke(): T =
		paperContext.getArgument(name, R::class.java).resolve(paperContext.source)
	
	//Optional Nested Argument invokers
	
	inline operator fun <reified T : Any> OptionalArgument<T>.invoke(): T? = try {
		paperContext.getArgument(name, T::class.java)
	} catch (_: IllegalArgumentException) {
		null
	}
	
	inline operator fun <reified T : Any> OptionalArgument<T>.invoke(default: T): T = try {
		paperContext.getArgument(name, T::class.java)
	} catch (_: IllegalArgumentException) {
		default
	}
	
	@JvmName("invokeAndResolve")
	inline operator fun <reified R : ArgumentResolver<T>, T : Any> OptionalArgument<R>.invoke(): T? = try {
		paperContext.getArgument(name, R::class.java).resolve(paperContext.source)
	} catch (_: IllegalArgumentException) {
		null
	}
	
	@JvmName("invokeAndResolve")
	inline operator fun <reified R : ArgumentResolver<T>, T : Any> OptionalArgument<R>.invoke(default: T): T = try {
		paperContext.getArgument(name, R::class.java).resolve(paperContext.source)
	} catch (_: IllegalArgumentException) {
		default
	}
	
	//Literal Argument invokers
	
	@PublishedApi
	internal fun <T : Any> LiteralsArgument<T>.value(): String = paperContext.nodes[depth].node.name
	
	@Suppress("NOTHING_TO_INLINE")
	inline operator fun LiteralsArgument<String>.invoke(): String = value()
	
	inline operator fun <reified E : Enum<E>> LiteralsArgument<E>.invoke(): E = enumValueOf(value().uppercase())
	
	//Optional Literal Argument invokers
	
	@Suppress("NOTHING_TO_INLINE")
	inline operator fun OptionalLiteralsArgument<String>.invoke(): String? = try {
		value()
	} catch (_: IndexOutOfBoundsException) {
		null
	}
	
	@Suppress("NOTHING_TO_INLINE")
	inline operator fun OptionalLiteralsArgument<String>.invoke(default: String): String = try {
		value()
	} catch (_: IndexOutOfBoundsException) {
		default
	}
	
	inline operator fun <reified E : Enum<E>> OptionalLiteralsArgument<E>.invoke(): E? = try {
		enumValueOf(value().uppercase())
	} catch (_: IndexOutOfBoundsException) {
		null
	}
	
	inline operator fun <reified E : Enum<E>> OptionalLiteralsArgument<E>.invoke(default: E): E = try {
		enumValueOf(value().uppercase())
	} catch (_: IndexOutOfBoundsException) {
		default
	}
}
