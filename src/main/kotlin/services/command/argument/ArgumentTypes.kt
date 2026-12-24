@file:Suppress("NOTHING_TO_INLINE", "unused", "UnusedReceiverParameter")

package com.github.matin2.mcore.services.command.argument

import com.mojang.brigadier.arguments.*
import io.papermc.paper.command.brigadier.argument.ArgumentTypes

companion inline fun ArgumentTypes.word(): StringArgumentType = StringArgumentType.word()
companion inline fun ArgumentTypes.string(): StringArgumentType = StringArgumentType.string()
companion inline fun ArgumentTypes.greedyString(): StringArgumentType = StringArgumentType.greedyString()

companion inline fun ArgumentTypes.bool(): BoolArgumentType = BoolArgumentType.bool()

companion inline fun ArgumentTypes.int(): IntegerArgumentType = IntegerArgumentType.integer()
companion inline fun ArgumentTypes.int(min: Int): IntegerArgumentType = IntegerArgumentType.integer(min)
companion inline fun ArgumentTypes.int(min: Int, max: Int): IntegerArgumentType = IntegerArgumentType.integer(min, max)

companion inline fun ArgumentTypes.long(): LongArgumentType = LongArgumentType.longArg()
companion inline fun ArgumentTypes.long(min: Int): LongArgumentType = LongArgumentType.longArg(min)
companion inline fun ArgumentTypes.long(min: Int, max: Int): LongArgumentType = LongArgumentType.longArg(min, max)

companion inline fun ArgumentTypes.float(): FloatArgumentType = FloatArgumentType.floatArg()
companion inline fun ArgumentTypes.float(min: Int): FloatArgumentType = FloatArgumentType.floatArg(min)
companion inline fun ArgumentTypes.float(min: Int, max: Int): FloatArgumentType = FloatArgumentType.floatArg(min, max)

companion inline fun ArgumentTypes.double(): DoubleArgumentType = DoubleArgumentType.doubleArg()
companion inline fun ArgumentTypes.double(min: Int): DoubleArgumentType = DoubleArgumentType.doubleArg(min)
companion inline fun ArgumentTypes.double(min: Int, max: Int): DoubleArgumentType =
	DoubleArgumentType.doubleArg(min, max)
