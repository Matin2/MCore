package com.github.matin2.mcore.services.plugin

import com.github.matin2.mcore.services.KoinService
import kotlinx.coroutines.*
import org.bukkit.plugin.java.JavaPlugin
import org.koin.core.Koin
import org.koin.core.component.KoinComponent
import org.koin.dsl.KoinConfiguration
import org.koin.dsl.koinConfiguration

abstract class KotlinPlugin : JavaPlugin(), KoinComponent {
	
	private var _lifecycleScope: CoroutineScope? = null
	private var koin: Koin? = null
	
	val lifecycleScope
		get() = _lifecycleScope ?: error("$name's lifecycleScope can only be accessed while it is enabled")
	
	open fun onKoinStartup(): KoinConfiguration = koinConfiguration {}
	
	override fun onEnable() {
		_lifecycleScope = CoroutineScope(
			CoroutineName("Plugin #$name") +
					SupervisorJob() +
					Dispatchers.Bukkit +
					CoroutineExceptionHandler { _, throwable -> throwable.printStackTrace() }
		)
		koin = KoinService.new(this, this::class, onKoinStartup())
	}
	
	override fun onDisable() {
		_lifecycleScope?.cancel("$name has been disabled.")
		_lifecycleScope = null
		KoinService.close(this::class)
		koin = null
	}
	
	override fun getKoin() = koin ?: error("$name's koin can only be accessed while it is enabled")
}
