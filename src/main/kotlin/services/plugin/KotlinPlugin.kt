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
	val lifecycleScope get() = _lifecycleScope ?: error("Plugin $name is not currently enabled")
	
	private var koin: Koin? = null
	open fun onKoinStartup(): KoinConfiguration = koinConfiguration {}
	override fun getKoin() = koin ?: error("Plugin $name is not currently enabled")
	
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
		koin?.let {
			KoinService.close(this::class)
			it.close()
			koin = null
		}
		_lifecycleScope?.cancel("Plugin $name has been disabled.")
		_lifecycleScope = null
	}
}
