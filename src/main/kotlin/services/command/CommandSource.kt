package com.github.matin2.mcore.services.command

import io.papermc.paper.command.brigadier.CommandSourceStack
import org.bukkit.Location
import org.bukkit.command.CommandSender

@Suppress("unused")
@JvmInline
@CommandDsl
value class CommandSource(val paperSource: CommandSourceStack) {
	
	val location: Location get() = paperSource.location
	val sender: CommandSender get() = paperSource.executor ?: paperSource.sender
	val realSender: CommandSender get() = paperSource.sender
}
