package com.github.matin2.mcore

import com.github.matin2.mcore.services.dialog.DialogService
import com.github.matin2.mcore.services.plugin.BukkitDispatcher
import com.github.matin2.mcore.services.plugin.BukkitDispatcher.initBukkitDispatcher
import com.github.matin2.mcore.services.plugin.KotlinPlugin
import kotlinx.coroutines.cancel
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module

class MCore : KotlinPlugin() {
	
	val module = module {
		includes(DialogService.module, hooksModule)
	}
	
	override fun onKoinStartup() = koinConfiguration {
		modules(module)
	}
	
	override fun onEnable() {
		initBukkitDispatcher()
		super.onEnable()
		componentLogger.info("Plugin enabled successfully.")
	}
	
	override fun onDisable() {
		super.onDisable()
		BukkitDispatcher.cancel()
		componentLogger.info("Plugin got disabled.")
	}
}
