package com.github.matin2.mcore.services.command

import com.github.matin2.mcore.services.command.execution.CommandExecution
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import kotlinx.coroutines.CoroutineScope

internal typealias CommandLiteralBuilder = LiteralArgumentBuilder<CommandSourceStack>
internal typealias CommandArgumentBuilder<T> = RequiredArgumentBuilder<CommandSourceStack, T>

internal typealias CommandCoroutineScope = () -> CoroutineScope?

internal typealias PaperCommandContext = CommandContext<CommandSourceStack>
internal typealias ExecutionBlock<Sender> = suspend CommandExecution.(Sender) -> Unit
internal typealias CommandSourcePredicate = @CommandDsl CommandSourceStack.() -> Boolean
