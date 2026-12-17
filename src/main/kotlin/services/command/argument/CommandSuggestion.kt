@file:Suppress("NOTHING_TO_INLINE", "unused")

package com.github.matin2.mcore.services.command.argument

import com.github.matin2.mcore.services.command.CommandContext
import com.github.matin2.mcore.services.command.CommandDsl
import com.github.matin2.mcore.services.command.CommandSource
import com.mojang.brigadier.context.StringRange
import com.mojang.brigadier.suggestion.Suggestion
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.MessageComponentSerializer
import kotlinx.coroutines.channels.Channel
import net.kyori.adventure.text.Component
import com.mojang.brigadier.context.CommandContext as PaperContext

@CommandDsl
class CommandSuggestion internal constructor(
	private val channel: Channel<Suggestion>,
	override val paperContext: PaperContext<CommandSourceStack>,
	builder: SuggestionsBuilder
) : CommandContext {
	
	val source: CommandSource = CommandSource(paperContext.source)
	inline val input: String get() = paperContext.input
	val remaining: String = builder.remaining
	val start: Int = builder.start
	private val range = StringRange.between(start, builder.input.length)
	
	private val serializer by lazy { MessageComponentSerializer.message() }
	
	fun suggest(suggestion: String) {
		if (suggestion != remaining && suggestion.startsWith(remaining, ignoreCase = true))
			channel.trySend(Suggestion(range, suggestion))
	}
	
	fun suggest(suggestion: String, tooltip: Component) {
		if (suggestion != remaining && suggestion.startsWith(remaining, ignoreCase = true))
			channel.trySend(Suggestion(range, suggestion, serializer.serialize(tooltip)))
	}
	
	inline fun suggestAll(suggestions: Iterable<String>) = suggestions.forEach { suggest(it) }
	
	inline fun suggestAll(suggestions: Iterable<String>, tooltip: (String) -> Component) =
		suggestions.forEach { suggest(it, tooltip(it)) }
}
