package com.github.matin2.mcore.services.command.nested

import com.github.matin2.mcore.services.command.CommandCoroutineScope
import com.github.matin2.mcore.services.command.CommandDsl
import com.github.matin2.mcore.services.command.execution.CommandExecutor
import com.github.matin2.mcore.services.command.nested.argument.LiteralsArgument
import com.github.matin2.mcore.services.command.nested.argument.NestedArgument
import com.github.matin2.mcore.services.command.nested.argument.OptionalArgument
import com.github.matin2.mcore.services.command.nested.argument.OptionalLiteralsArgument
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import kotlin.enums.enumEntries

@Suppress("unused", "NOTHING_TO_INLINE")
@CommandDsl
@MustUseReturnValues
class CommandNest internal constructor(
	private val scope: CommandCoroutineScope,
	private val depth: Int
) : CommandExecutor() {
	
	private val arguments: MutableList<List<NestedBuilder>> = []
	private var optionalStart = -1
	
	fun <T : Any> argument(name: String, type: ArgumentType<T>): NestedArgument<T> {
		val argument = Commands.argument(name, type)
		arguments += [NestedArgumentBuilder(argument)]
		return NestedArgument(name, argument, scope)
	}
	
	@PublishedApi
	internal fun <T : Any> optionalArgument(name: String, type: ArgumentType<T>, clazz: Class<T>): OptionalArgument<T> {
		if (optionalStart == -1) optionalStart = arguments.size
		val argument = Commands.argument(name, type)
		arguments += [NestedArgumentBuilder(argument)]
		return OptionalArgument(name, argument, scope)
	}
	
	inline fun <reified T : Any> optionalArgument(name: String, type: ArgumentType<T>): OptionalArgument<T> =
		optionalArgument(name, type, T::class.java)
	
	@PublishedApi
	internal fun <T : Any> literalsArg(name: String, vararg literals: String): LiteralsArgument<T> {
		arguments += literals.map { NestedLiteralBuilder(Commands.literal(it)) }
		return LiteralsArgument(name, depth + arguments.size)
	}
	
	inline fun literalsArgument(name: String, vararg literals: String) =
		literalsArg<String>(name, literals = literals)
	
	inline fun <reified E : Enum<E>> literalsArgument(name: String) =
		literalsArg<E>(name, literals = enumEntries<E>().map { it.name.lowercase() }.toTypedArray())
	
	@PublishedApi
	internal fun <T : Any> optionalLiteralsArg(name: String, vararg literals: String): OptionalLiteralsArgument<T> {
		if (optionalStart == -1) optionalStart = arguments.size
		arguments += literals.map { NestedLiteralBuilder(Commands.literal(it)) }
		return OptionalLiteralsArgument(name, depth + arguments.size)
	}
	
	inline fun optionalLiteralsArgument(name: String, vararg literals: String) =
		optionalLiteralsArg<String>(name, literals = literals)
	
	inline fun <reified E : Enum<E>> optionalLiteralsArgument(name: String) =
		optionalLiteralsArg<E>(name, literals = enumEntries<E>().map { it.name.lowercase() }.toTypedArray())
	
	internal infix fun addTo(builder: ArgumentBuilder<CommandSourceStack, *>) {
		val execution = buildCommand(scope)
		val topArgument = arguments.ifEmpty { builder.executes(execution); return }.apply {
			for (alias in last()) alias.builder.executes(execution)
		}.reduceRightIndexed { index, current, next ->
			for (currentAlias in current) for (nextAlias in next) currentAlias.then(nextAlias.builder)
			if (optionalStart != -1 && index + 1 >= optionalStart) current.forEach { it.builder.executes(execution) }
			current
		}
		for (alias in topArgument) builder.then(alias.builder)
		if (optionalStart == 0) builder.executes(execution)
	}
}
