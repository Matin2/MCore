package com.github.matin2.mcore.services.command.nested

import com.github.matin2.mcore.services.command.CommandCoroutineScope
import com.github.matin2.mcore.services.command.CommandDsl
import com.github.matin2.mcore.services.command.execution.CommandExecutor
import com.mojang.brigadier.builder.ArgumentBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack

@Suppress("unused")
@CommandDsl
class CommandNest internal constructor(private val scope: CommandCoroutineScope, depth: Int) : CommandExecutor() {
	
	val argument = ArgumentNest(scope, depth)
	
	internal infix fun addTo(builder: ArgumentBuilder<CommandSourceStack, *>) {
		val execution = buildCommand(scope)
		val optionalStart = argument.optionalStart
		val topArgument = argument.list.ifEmpty {
			builder.executes(execution)
			return
		}.apply {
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
