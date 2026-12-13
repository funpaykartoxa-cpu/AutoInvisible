package com.example.autoinvisible;

import java.util.Optional;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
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
 *
 * Кнопка включения/выключения задаётся в «Управлении» (по умолчанию не назначена).
 */
public final class AutoInvisibleClient implements ClientModInitializer {
	private static final int DRINK_THRESHOLD_TICKS = 12 * 20;
	private static final int RETRY_COOLDOWN_TICKS = 3 * 20;
	private static final int MAX_DRINK_TICKS = 3 * 20;
	private static final int USE_START_GRACE_TICKS = 5;

	private KeyMapping toggleKey;
	private boolean enabled = true;
	private int cooldown;
	private boolean drinking;
	private int drinkTicks;
	private boolean pressedUseKey;

	@Override
	public void onInitializeClient() {
		toggleKey = new KeyMapping(
				"key.autoinvisible.toggle",
				-1,
				KeyMapping.Category.MISC);
		ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
	}

	private void onEndTick(Minecraft minecraft) {
		while (toggleKey.consumeClick()) {
			enabled = !enabled;
			stopDrinking(minecraft);
			cooldown = 0;
			LocalPlayer player = minecraft.player;
			if (player != null) {
				player.sendSystemMessage(Component.translatable(
						enabled ? "message.autoinvisible.enabled" : "message.autoinvisible.disabled")
						.withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED));
			}
		}

		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.level == null || minecraft.gameMode == null
				|| minecraft.getConnection() == null) {
			stopDrinking(minecraft);
			cooldown = 0;
			return;
		}

		if (!enabled) {
			stopDrinking(minecraft);
			return;
		}

		if (drinking) {
			continueDrinking(minecraft, player);
			return;
		}

		if (cooldown > 0) {
			cooldown--;
			return;
		}

		// Не начинаем питьё, пока уже что-то используем.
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

		startDrinking(minecraft);
	}

	private void startDrinking(Minecraft minecraft) {
		drinking = true;
		drinkTicks = 0;
		pressedUseKey = !minecraft.options.keyUse.isDown();
		minecraft.options.keyUse.setDown(true);
	}

	private void continueDrinking(Minecraft minecraft, LocalPlayer player) {
		drinkTicks++;
		// Держим кнопку использования зажатой, пока зелье не будет выпито.
		minecraft.options.keyUse.setDown(true);

		if (!player.isUsingItem()) {
			if (drinkTicks < USE_START_GRACE_TICKS) {
				return;
			}
			stopDrinking(minecraft);
			cooldown = RETRY_COOLDOWN_TICKS;
			return;
		}

		if (drinkTicks >= MAX_DRINK_TICKS) {
			stopDrinking(minecraft);
			cooldown = RETRY_COOLDOWN_TICKS;
		}
	}

	private void stopDrinking(Minecraft minecraft) {
		if (drinking && pressedUseKey && minecraft.options != null) {
			minecraft.options.keyUse.setDown(false);
		}
		drinking = false;
		drinkTicks = 0;
		pressedUseKey = false;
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
