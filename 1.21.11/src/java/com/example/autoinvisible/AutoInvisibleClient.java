package com.example.autoinvisible;

import java.util.Optional;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;

/**
 * Ищет зелье невидимости в хотбаре и выпивает его, когда эффект
 * заканчивается (осталось меньше 12 секунд) или отсутствует.
 */
public final class AutoInvisibleClient implements ClientModInitializer {
	private static final int DRINK_THRESHOLD_TICKS = 12 * 20;
	private static final int RETRY_COOLDOWN_TICKS = 3 * 20;

	private int cooldown;

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
	}

	private void onEndTick(MinecraftClient client) {
		ClientPlayerEntity player = client.player;
		if (player == null || client.world == null || client.interactionManager == null) {
			cooldown = 0;
			return;
		}

		if (cooldown > 0) {
			cooldown--;
			return;
		}

		// Не пьём, пока открыт инвентарь/чат и пока уже что-то используем.
		if (client.currentScreen != null || player.isUsingItem()) {
			return;
		}

		StatusEffectInstance effect = player.getStatusEffect(StatusEffects.INVISIBILITY);
		if (effect != null && effect.getDuration() > DRINK_THRESHOLD_TICKS) {
			return;
		}

		int slot = findInvisibilityPotion(player);
		if (slot < 0) {
			return;
		}

		if (player.getInventory().getSelectedSlot() != slot) {
			player.getInventory().setSelectedSlot(slot);
			client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
		}

		client.interactionManager.interactItem(player, Hand.MAIN_HAND);
		cooldown = RETRY_COOLDOWN_TICKS;
	}

	private static int findInvisibilityPotion(ClientPlayerEntity player) {
		for (int slot = 0; slot < 9; slot++) {
			if (isInvisibilityPotion(player.getInventory().getStack(slot))) {
				return slot;
			}
		}
		return -1;
	}

	private static boolean isInvisibilityPotion(ItemStack stack) {
		if (!stack.isOf(Items.POTION)) {
			return false;
		}

		PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
		if (contents == null) {
			return false;
		}

		Optional<RegistryEntry<Potion>> potion = contents.potion();
		if (potion.isEmpty()) {
			return false;
		}

		Potion value = potion.get().value();
		return value == Potions.INVISIBILITY.value() || value == Potions.LONG_INVISIBILITY.value();
	}
}
