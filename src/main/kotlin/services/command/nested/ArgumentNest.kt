package com.github.matin2.mcore.services.command.nested

import com.github.matin2.mcore.services.command.CommandArgumentBuilder
import com.github.matin2.mcore.services.command.CommandCoroutineScope
import com.github.matin2.mcore.services.command.CommandDsl
import com.github.matin2.mcore.services.command.argument.CommandSuggestion
import com.mojang.brigadier.arguments.ArgumentType
import io.papermc.paper.command.brigadier.Commands
import kotlin.properties.ReadOnlyProperty

@Suppress("unused", "NOTHING_TO_INLINE")
@CommandDsl
class ArgumentNest internal constructor(private val scope: CommandCoroutineScope) {
	
	typealias SuggestionBlock<T> = suspend CommandSuggestion.(argument: NestedArgument<T>) -> Unit
	
	internal val list: List<CommandArgumentBuilder<*>>
		field = mutableListOf()
	internal var optionalStart = -1
		private set
	
	operator fun <T : Any> invoke(name: String, type: ArgumentType<T>): NestedArgument<T> {
		val argument = Commands.argument(name, type)
		list += argument
		return NestedArgument(name, argument, scope)
	}
	
	@PublishedApi
	internal fun <T : Any> optional(name: String, type: ArgumentType<T>, clazz: Class<T>): OptionalArgument<T> {
		if (optionalStart == -1) optionalStart = list.size
		val argument = Commands.argument(name, type)
		list += argument
		return OptionalArgument(name, argument, scope, clazz)
	}
	
	inline fun <reified T : Any> optional(name: String, type: ArgumentType<T>): OptionalArgument<T> =
		optional(name, type, T::class.java)
	
	inline operator fun <T : Any> invoke(type: ArgumentType<T>): ReadOnlyProperty<Any?, NestedArgument<T>> {
		var argument: NestedArgument<T>? = null
		return ReadOnlyProperty { ref, property ->
			if (argument == null) argument = invoke(property.name, type)
			argument
		}
	}
	
	inline fun <reified T : Any> optional(type: ArgumentType<T>): ReadOnlyProperty<Any?, OptionalArgument<T>> {
		var argument: OptionalArgument<T>? = null
		return ReadOnlyProperty { ref, property ->
			if (argument == null) argument = optional(property.name, type)
			argument
		}
	}
}
