package com.github.matin2.mcore.services.command.nested.argument

import com.github.matin2.mcore.services.command.argument.ArgumentHolder
import com.github.matin2.mcore.services.command.execution.CommandExecution

open class LiteralsArgument<T : Any>(override val name: String, internal val depth: Int) : ArgumentHolder<T>
class OptionalLiteralsArgument<T : Any>(name: String, depth: Int) : LiteralsArgument<T>(name, depth)

@PublishedApi
context(context: CommandExecution)
internal fun <T : Any> LiteralsArgument<T>.value(): String = context.paperContext.nodes[depth].node.name

@Suppress("NOTHING_TO_INLINE")
context(context: CommandExecution)
inline operator fun LiteralsArgument<String>.invoke(): String = value()

context(context: CommandExecution)
inline operator fun <reified E : Enum<E>> LiteralsArgument<E>.invoke(): E = enumValueOf(value().uppercase())

@Suppress("NOTHING_TO_INLINE")
context(context: CommandExecution)
inline operator fun OptionalLiteralsArgument<String>.invoke(): String? = try {
	value()
} catch (_: IndexOutOfBoundsException) {
	null
}

@Suppress("NOTHING_TO_INLINE")
context(context: CommandExecution)
inline operator fun OptionalLiteralsArgument<String>.invoke(default: String): String = try {
	value()
} catch (_: IndexOutOfBoundsException) {
	default
}

context(context: CommandExecution)
inline operator fun <reified E : Enum<E>> OptionalLiteralsArgument<E>.invoke(): E? = try {
	enumValueOf(value().uppercase())
} catch (_: IndexOutOfBoundsException) {
	null
}

context(context: CommandExecution)
inline operator fun <reified E : Enum<E>> OptionalLiteralsArgument<E>.invoke(default: E): E = try {
	enumValueOf(value().uppercase())
} catch (_: IndexOutOfBoundsException) {
	default
}
