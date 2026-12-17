package com.github.matin2.mcore.services.command

import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack

interface CommandContext {
	
	val paperContext: CommandContext<CommandSourceStack>
}
