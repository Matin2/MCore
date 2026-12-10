package com.github.matin2.mcore.services.command.argument

interface ArgumentHolder<@Suppress("unused") T> {
	
	val name: String
}

internal class ArgumentHolderImp<T>(override val name: String) : ArgumentHolder<T>
