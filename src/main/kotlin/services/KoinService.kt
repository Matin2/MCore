package com.github.matin2.mcore.services

import com.github.matin2.mcore.services.plugin.Hook
import com.github.matin2.mcore.services.plugin.KotlinPlugin
import org.koin.core.Koin
import org.koin.core.module.Module
import org.koin.core.parameter.ParametersHolder
import org.koin.core.qualifier.Qualifier
import org.koin.core.scope.Scope
import org.koin.dsl.KoinConfiguration
import org.koin.dsl.binds
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.reflect.KClass

const val INVALID_CLASS = "The provided plugin class is invalid"

internal object KoinService {
	
	val koins: Map<String, Koin>
		field = mutableMapOf()
	
	fun new(plugin: KotlinPlugin, clazz: KClass<out KotlinPlugin>, config: KoinConfiguration): Koin = koinApplication {
		modules(module { single(createdAtStart = true) { plugin } binds [KotlinPlugin::class, clazz] })
		config()()
	}.koin.also { koins[requireNotNull(clazz.qualifiedName) { INVALID_CLASS }] = it }
	
	fun close(clazz: KClass<out KotlinPlugin>): Unit = koins.remove(clazz.qualifiedName ?: return)?.close() ?: return
}

fun koinOfOrNull(pluginMainClassReference: String): Koin? = KoinService.koins[pluginMainClassReference]

inline fun <reified Plugin : KotlinPlugin> koinOfOrNull(): Koin? =
	koinOfOrNull(requireNotNull(Plugin::class.qualifiedName) { INVALID_CLASS })

@Suppress("NOTHING_TO_INLINE")
inline fun koinOf(pluginMainClassReference: String): Koin = requireNotNull(koinOfOrNull(pluginMainClassReference)) {
	"There is no koin registered for plugin with '$pluginMainClassReference' as it's main class"
}

inline fun <reified Plugin : KotlinPlugin> koinOf(): Koin =
	koinOf(requireNotNull(Plugin::class.qualifiedName) { INVALID_CLASS })

inline fun <reified H : Hook> Module.hook(
	qualifier: Qualifier? = null,
	crossinline definition: Scope.(ParametersHolder) -> H
) = single(qualifier, true) { definition(it).apply { hookTo(get()) } }
