package com.example.autoinvisible;

import java.util.Optional;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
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
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import org.lwjgl.glfw.GLFW;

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

	private KeyBinding toggleKey;
	private boolean enabled = true;
	private int cooldown;
	private boolean drinking;
	private int drinkTicks;
	private boolean pressedUseKey;

	@Override
	public void onInitializeClient() {
		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.autoinvisible.toggle",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_UNKNOWN,
				"category.autoinvisible"));
		ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
	}

	private void onEndTick(MinecraftClient client) {
		while (toggleKey.wasPressed()) {
			enabled = !enabled;
			stopDrinking(client);
			cooldown = 0;
			ClientPlayerEntity player = client.player;
			if (player != null) {
				player.sendMessage(Text.translatable(
						enabled ? "message.autoinvisible.enabled" : "message.autoinvisible.disabled")
						.formatted(enabled ? Formatting.GREEN : Formatting.RED), true);
			}
		}

		ClientPlayerEntity player = client.player;
		if (player == null || client.world == null || client.interactionManager == null) {
			stopDrinking(client);
			cooldown = 0;
			return;
		}

		if (!enabled) {
			stopDrinking(client);
			return;
		}

		if (drinking) {
			continueDrinking(client, player);
			return;
		}

		if (cooldown > 0) {
			cooldown--;
			return;
		}

		// Не начинаем питьё, пока открыт инвентарь/чат или пока уже что-то используем.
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

		if (player.getInventory().selectedSlot != slot) {
			player.getInventory().selectedSlot = slot;
			client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
		}

		startDrinking(client);
	}

	private void startDrinking(MinecraftClient client) {
		drinking = true;
		drinkTicks = 0;
		pressedUseKey = !client.options.useKey.isPressed();
		client.options.useKey.setPressed(true);
	}

	private void continueDrinking(MinecraftClient client, ClientPlayerEntity player) {
		if (client.currentScreen != null) {
			stopDrinking(client);
			cooldown = RETRY_COOLDOWN_TICKS;
			return;
		}

		drinkTicks++;
		// Держим кнопку использования зажатой, пока зелье не будет выпито.
		client.options.useKey.setPressed(true);

		if (!player.isUsingItem()) {
			if (drinkTicks < USE_START_GRACE_TICKS) {
				return;
			}
			stopDrinking(client);
			cooldown = RETRY_COOLDOWN_TICKS;
			return;
		}

		if (drinkTicks >= MAX_DRINK_TICKS) {
			stopDrinking(client);
			cooldown = RETRY_COOLDOWN_TICKS;
		}
	}

	private void stopDrinking(MinecraftClient client) {
		if (drinking && pressedUseKey && client.options != null) {
			client.options.useKey.setPressed(false);
		}
		drinking = false;
		drinkTicks = 0;
		pressedUseKey = false;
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
