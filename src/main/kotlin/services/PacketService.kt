package com.github.matin2.mcore.services

import com.github.matin2.mcore.MCore
import com.github.matin2.mcore.PacketEventsHook
import com.github.retrooper.packetevents.wrapper.PacketWrapper
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityStatus
import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.CustomModelData
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

@Suppress("unused", "NOTHING_TO_INLINE")
object PacketService : KoinComponent {
	
	private val packetEvents: PacketEventsHook by inject()
	
	infix fun Player.sendPacket(packet: PacketWrapper<*>) =
		packetEvents.api?.value?.playerManager?.sendPacket(this, packet)
	
	/**
	 * Shows totem animation to the selected player.
	 *
	 * @param model (Optional) CustomModelData for the totem. default to `null`
	 * @receiver Selected [Player].
	 */
	fun Player.showTotem(model: CustomModelData? = null) {
		model ?: return sendTotemPacket()
		val item = inventory.itemInOffHand
		val totem = ItemStack.of(TOTEM_OF_UNDYING).apply {
			setData(DataComponentTypes.CUSTOM_MODEL_DATA, model)
		}
		inventory.setItem(40, totem)
		sendTotemPacket()
		inventory.setItem(40, item)
	}
	
	private inline fun Player.sendTotemPacket(): Unit =
		sendPacket(WrapperPlayServerEntityStatus(entityId, 35)) ?: return
	
	override fun getKoin() = koinOf<MCore>()
}
