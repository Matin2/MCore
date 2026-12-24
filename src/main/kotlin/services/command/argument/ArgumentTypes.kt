@file:Suppress("NOTHING_TO_INLINE", "unused", "UnusedReceiverParameter")

package com.github.matin2.mcore.services.command.argument

import com.mojang.brigadier.arguments.*
import io.papermc.paper.command.brigadier.argument.ArgumentTypes

companion inline fun ArgumentTypes.word(): ArgumentType<String> = StringArgumentType.word()
companion inline fun ArgumentTypes.string(): ArgumentType<String> = StringArgumentType.string()
companion inline fun ArgumentTypes.greedyString(): ArgumentType<String> = StringArgumentType.greedyString()

companion inline fun ArgumentTypes.bool(): ArgumentType<Boolean> = BoolArgumentType.bool()

companion inline fun ArgumentTypes.int(): ArgumentType<Int> = IntegerArgumentType.integer()
companion inline fun ArgumentTypes.int(min: Int): ArgumentType<Int> = IntegerArgumentType.integer(min)
companion inline fun ArgumentTypes.int(min: Int, max: Int): ArgumentType<Int> = IntegerArgumentType.integer(min, max)

companion inline fun ArgumentTypes.long(): ArgumentType<Long> = LongArgumentType.longArg()
companion inline fun ArgumentTypes.long(min: Long): ArgumentType<Long> = LongArgumentType.longArg(min)
companion inline fun ArgumentTypes.long(min: Long, max: Long): ArgumentType<Long> = LongArgumentType.longArg(min, max)

companion inline fun ArgumentTypes.float(): ArgumentType<Float> = FloatArgumentType.floatArg()
companion inline fun ArgumentTypes.float(min: Float): ArgumentType<Float> = FloatArgumentType.floatArg(min)
companion inline fun ArgumentTypes.float(min: Float, max: Float): ArgumentType<Float> =
	FloatArgumentType.floatArg(min, max)

companion inline fun ArgumentTypes.double(): ArgumentType<Double> = DoubleArgumentType.doubleArg()
companion inline fun ArgumentTypes.double(min: Double): ArgumentType<Double> = DoubleArgumentType.doubleArg(min)
companion inline fun ArgumentTypes.double(min: Double, max: Double): ArgumentType<Double> =
	DoubleArgumentType.doubleArg(min, max)
