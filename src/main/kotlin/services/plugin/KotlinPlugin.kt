package com.github.matin2.mcore.services.plugin

import com.github.matin2.mcore.services.KoinService
import kotlinx.coroutines.*
import org.bukkit.plugin.java.JavaPlugin
import org.koin.core.Koin
import org.koin.core.component.KoinComponent
import org.koin.dsl.KoinConfiguration

abstract class KotlinPlugin : JavaPlugin(), KoinComponent {
	
	private var _lifecycleScope: CoroutineScope? = null
	val lifecycleScope = _lifecycleScope ?: error("Plugin $name is not currently enabled")
	
	open val koinConfig: KoinConfiguration? = null
	private lateinit var koin: Koin
	
	override fun getKoin() = koin
	
	override fun onEnable() {
		_lifecycleScope = CoroutineScope(
			CoroutineName("Plugin #$name") +
					SupervisorJob() +
					Dispatchers.Bukkit +
					CoroutineExceptionHandler { _, throwable -> throwable.printStackTrace() }
		)
		koin = KoinService.new(this, this::class, koinConfig ?: return)
	}
	
	override fun onDisable() {
		if (::koin.isInitialized) KoinService.close(this::class)
		_lifecycleScope?.cancel("Plugin $name has been disabled.")
		_lifecycleScope = null
	}
}
