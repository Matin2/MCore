package com.github.matin2.mcore.services.command.nested

import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack

internal interface NestedBuilder {
	
	val builder: ArgumentBuilder<CommandSourceStack, *>
	
	fun then(next: ArgumentBuilder<CommandSourceStack, *>)
}

internal class NestedArgumentBuilder(
	override val builder: RequiredArgumentBuilder<CommandSourceStack, *>
) : NestedBuilder {
	
	override fun then(next: ArgumentBuilder<CommandSourceStack, *>) {
		builder.then(next)
	}
}

internal class NestedLiteralBuilder(override val builder: LiteralArgumentBuilder<CommandSourceStack>) : NestedBuilder {
	
	override fun then(next: ArgumentBuilder<CommandSourceStack, *>) {
		builder.then(next)
	}
}
