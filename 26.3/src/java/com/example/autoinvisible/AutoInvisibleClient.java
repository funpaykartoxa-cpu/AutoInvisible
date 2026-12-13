package com.example.autoinvisible;

import java.util.Optional;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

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

	private void onEndTick(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.level == null || minecraft.gameMode == null
				|| minecraft.getConnection() == null) {
			cooldown = 0;
			return;
		}

		if (cooldown > 0) {
			cooldown--;
			return;
		}

		// Не начинаем новое питьё, пока уже что-то используем.
		if (player.isUsingItem()) {
			return;
		}

		MobEffectInstance effect = player.getEffect(MobEffects.INVISIBILITY);
		if (effect != null && effect.getDuration() > DRINK_THRESHOLD_TICKS) {
			return;
		}

		int slot = findInvisibilityPotion(player);
		if (slot < 0) {
			return;
		}

		if (player.getInventory().getSelectedSlot() != slot) {
			player.getInventory().setSelectedSlot(slot);
			minecraft.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
		}

		minecraft.gameMode.useItem(player, InteractionHand.MAIN_HAND);
		cooldown = RETRY_COOLDOWN_TICKS;
	}

	private static int findInvisibilityPotion(LocalPlayer player) {
		for (int slot = 0; slot < 9; slot++) {
			if (isInvisibilityPotion(player.getInventory().getItem(slot))) {
				return slot;
			}
		}
		return -1;
	}

	private static boolean isInvisibilityPotion(ItemStack stack) {
		if (!stack.is(Items.POTION)) {
			return false;
		}

		PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
		if (contents == null) {
			return false;
		}

		Optional<Holder<Potion>> potion = contents.potion();
		if (potion.isEmpty()) {
			return false;
		}

		Potion value = potion.get().value();
		return value == Potions.INVISIBILITY.value() || value == Potions.LONG_INVISIBILITY.value();
	}
}
