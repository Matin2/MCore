package com.github.matin2.mcore.services.command

import io.papermc.paper.command.brigadier.CommandSourceStack
import org.bukkit.Location
import org.bukkit.command.CommandSender

@Suppress("unused")
@JvmInline
@CommandDsl
value class CommandSource(val paperSource: CommandSourceStack) {
	
	inline val location: Location get() = paperSource.location
	inline val sender: CommandSender get() = paperSource.executor ?: paperSource.sender
	inline val realSender: CommandSender get() = paperSource.sender
}
