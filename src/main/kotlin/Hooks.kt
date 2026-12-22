package com.github.matin2.mcore

import com.github.matin2.mcore.services.hook
import com.github.matin2.mcore.services.plugin.Hook
import com.github.matin2.mcore.services.search.SearchMenuService
import com.github.matin2.mcore.utils.component.component
import com.github.retrooper.packetevents.PacketEvents
import com.github.retrooper.packetevents.PacketEventsAPI
import kotlinx.coroutines.CoroutineScope
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.Style
import net.kyori.adventure.text.logger.slf4j.ComponentLogger
import net.skinsrestorer.api.SkinsRestorer
import net.skinsrestorer.api.SkinsRestorerProvider
import org.koin.core.module.Module
import org.koin.dsl.module

val hooksModule = module {
	hook { PacketEventsHook() }
	hook { SkinsRestorerHook() }
}

private val greenColor = Style.style(NamedTextColor.GREEN)
private val redColor = Style.style(NamedTextColor.RED)

private fun ComponentLogger.logHookEnabled(name: String) = info(component("Hooked into $name", greenColor))
private fun ComponentLogger.logHookDisabled(name: String) = info(component("UnHooked from $name", redColor))
private fun ComponentLogger.logHookNotFound(name: String) = info(component("Didn't find $name to hook", redColor))

class PacketEventsHook : Hook("packetevents") {
	
	val api by bind { API() }
	
	private var module: Module? = null
	
	override fun CoroutineScope.onEnabled() {
		owner.getKoin().loadModules([module { single { SearchMenuService(api!!.value) } }.also { module = it }])
		owner.componentLogger.logHookEnabled(name)
		
	}
	
	override fun onDisabled() {
		module?.let {
			owner.getKoin().unloadModules([it])
			module = null
		}
		owner.componentLogger.logHookDisabled(name)
	}
	
	override fun onMissing() = owner.componentLogger.logHookNotFound(name)
	
	class API {
		val value: PacketEventsAPI<*> = PacketEvents.getAPI()
	}
}

class SkinsRestorerHook : Hook("SkinsRestorer") {
	
	val api by bind { API() }
	
	override fun CoroutineScope.onEnabled() = owner.componentLogger.logHookEnabled(name)
	override fun onDisabled() = owner.componentLogger.logHookDisabled(name)
	override fun onMissing() = owner.componentLogger.logHookNotFound(name)
	
	class API {
		val value: SkinsRestorer = SkinsRestorerProvider.get()
	}
}
