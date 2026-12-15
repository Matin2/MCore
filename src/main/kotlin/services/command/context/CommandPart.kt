package com.github.matin2.mcore.services.command.context

import com.github.matin2.mcore.services.command.CommandCoroutineScope
import com.github.matin2.mcore.services.command.CommandDsl
import com.github.matin2.mcore.services.command.CommandRequirement
import com.github.matin2.mcore.services.command.argument.ArgumentHolder
import com.github.matin2.mcore.services.command.argument.ArgumentHolderImp
import com.github.matin2.mcore.services.command.execution.CommandExecutor
import com.github.matin2.mcore.services.command.nested.CommandNest
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack

@CommandDsl
@Suppress("NOTHING_TO_INLINE", "unused")
sealed class CommandPart<Builder : ArgumentBuilder<CommandSourceStack, Builder>> : CommandExecutor() {
	
	private typealias LiteralBlock = CommandLiteral.() -> Unit
	private typealias ArgumentBlock<T> = CommandArgument<T>.(argument: ArgumentHolder<T>) -> Unit
	
	protected abstract val builder: Builder
	protected abstract val depth: Int
	internal abstract val scope: CommandCoroutineScope
	
	val requires = CommandRequirement()
	
	internal open fun finalize() = requires.addTo(builder).apply {
		if (executions.isNotEmpty()) executes(buildCommand(scope))
	}
	
	private fun literal(aliases: Collection<String>, block: LiteralBlock) = aliases.forEach {
		val literal = object : CommandLiteral(it) {
			override val scope = this@CommandPart.scope
			override val depth = this@CommandPart.depth + 1
		}
		literal.block()
		builder.then(literal.finalize().build())
	}
	
	fun literal(name: String, vararg aliases: String, block: LiteralBlock) =
		literal(aliases.toMutableList().apply { addFirst(name) }, block)
	
	operator fun String.invoke(block: LiteralBlock) = literal([this], block)
	
	operator fun Collection<String>.invoke(block: LiteralBlock) = literal(this, block)
	
	fun <T : Any> argument(name: String, type: ArgumentType<T>, block: ArgumentBlock<T>) {
		val context = CommandArgument(name, type, scope, depth + 1)
		context.block(ArgumentHolderImp(name))
		builder.then(context.finalize())
	}
	
	fun nested(block: CommandNest.() -> Unit) {
		val nest = CommandNest(scope, depth)
		nest.block()
		nest addTo builder
	}
}
