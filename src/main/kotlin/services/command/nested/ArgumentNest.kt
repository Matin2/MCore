package com.github.matin2.mcore.services.command.nested

import com.github.matin2.mcore.services.command.CommandCoroutineScope
import com.github.matin2.mcore.services.command.CommandDsl
import com.github.matin2.mcore.services.command.argument.CommandSuggestion
import com.github.matin2.mcore.services.command.nested.argument.LiteralsArgument
import com.github.matin2.mcore.services.command.nested.argument.NestedArgument
import com.github.matin2.mcore.services.command.nested.argument.OptionalArgument
import com.github.matin2.mcore.services.command.nested.argument.OptionalLiteralsArgument
import com.mojang.brigadier.arguments.ArgumentType
import io.papermc.paper.command.brigadier.Commands
import kotlin.enums.enumEntries

@Suppress("unused", "NOTHING_TO_INLINE")
@CommandDsl
@MustUseReturnValues
class ArgumentNest internal constructor(
	private val scope: CommandCoroutineScope,
	private val depth: Int
) {
	
	typealias SuggestionBlock<T> = suspend CommandSuggestion.(argument: NestedArgument<T>) -> Unit
	
	internal val list: List<List<NestedBuilder>>
		field = mutableListOf()
	internal var optionalStart = -1
		private set
	
	operator fun <T : Any> invoke(name: String, type: ArgumentType<T>): NestedArgument<T> {
		val argument = Commands.argument(name, type)
		list += [NestedArgumentBuilder(argument)]
		return NestedArgument(name, argument, scope)
	}
	
	@PublishedApi
	internal fun <T : Any> optional(name: String, type: ArgumentType<T>, clazz: Class<T>): OptionalArgument<T> {
		if (optionalStart == -1) optionalStart = list.size
		val argument = Commands.argument(name, type)
		list += [NestedArgumentBuilder(argument)]
		return OptionalArgument(name, argument, scope)
	}
	
	inline fun <reified T : Any> optional(name: String, type: ArgumentType<T>): OptionalArgument<T> =
		optional(name, type, T::class.java)
	
	@PublishedApi
	internal fun <T : Any> literalsArg(name: String, vararg literals: String): LiteralsArgument<T> {
		list += literals.map { NestedLiteralBuilder(Commands.literal(it)) }
		return LiteralsArgument(name, depth + list.size)
	}
	
	inline fun literals(name: String, vararg literals: String) =
		literalsArg<String>(name, literals = literals)
	
	inline fun <reified E : Enum<E>> literals(name: String) =
		literalsArg<E>(name, literals = enumEntries<E>().map { it.name.lowercase() }.toTypedArray())
	
	@PublishedApi
	internal fun <T : Any> optionalLiteralsArg(name: String, vararg literals: String): OptionalLiteralsArgument<T> {
		if (optionalStart == -1) optionalStart = list.size
		list += literals.map { NestedLiteralBuilder(Commands.literal(it)) }
		return OptionalLiteralsArgument(name, depth + list.size)
	}
	
	inline fun optionalLiterals(name: String, vararg literals: String) =
		optionalLiteralsArg<String>(name, literals = literals)
	
	inline fun <reified E : Enum<E>> optionalLiterals(name: String) =
		optionalLiteralsArg<E>(name, literals = enumEntries<E>().map { it.name.lowercase() }.toTypedArray())
}
