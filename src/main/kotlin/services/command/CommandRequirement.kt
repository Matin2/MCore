package com.github.matin2.mcore.services.command

import com.mojang.brigadier.builder.ArgumentBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import java.util.function.Predicate

@Suppress("unused", "NOTHING_TO_INLINE")
class CommandRequirement {
	
	private typealias SourcePredicate = CommandSource.() -> Boolean
	
	@PublishedApi
	internal lateinit var requirement: Predicate<CommandSourceStack>
	
	inline operator fun invoke(crossinline predicate: SourcePredicate) {
		requirement = Predicate { predicate.invoke(CommandSource(it)) }
	}
	
	inline infix fun restricted(crossinline predicate: SourcePredicate) {
		requirement = Commands.restricted { predicate.invoke(CommandSource(it)) }
	}
	
	internal fun <Builder : ArgumentBuilder<CommandSourceStack, Builder>> addTo(builder: Builder): Builder =
		if (::requirement.isInitialized) builder.requires(requirement) else builder
}
