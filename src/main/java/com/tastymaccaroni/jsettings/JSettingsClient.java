package com.tastymaccaroni.jsettings;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public final class JSettingsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		if (SelfTest.ENABLED) SelfTest.register();
		ClientLifecycleEvents.CLIENT_STARTED.register(JSettingsClient::bindLateKeys);
	}

	/** Some mods add their keys after options.txt was read; give those the right key too. */
	private static void bindLateKeys(MinecraftClient client) {
		boolean changed = false;
		for (Applier.Setting s : PreLaunch.appliedNow) {
			if (!s.key().startsWith("key_")) continue;
			for (KeyBinding key : client.options.allKeys) {
				if (key.getTranslationKey().equals(s.key().substring(4)) && !key.getBoundKeyTranslationKey().equals(s.value())) {
					key.setBoundKey(InputUtil.fromTranslationKey(s.value()));
					changed = true;
				}
			}
		}
		if (changed) {
			KeyBinding.updateKeysByCode();
			client.options.write();
		}
	}
}
