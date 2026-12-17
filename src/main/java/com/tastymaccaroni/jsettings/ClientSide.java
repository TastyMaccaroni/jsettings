package com.tastymaccaroni.jsettings;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

final class ClientSide {
	private ClientSide() {}

	private static boolean keysChecked;

	static void register() {
		MinecraftForge.EVENT_BUS.addListener(ClientSide::tick);
	}

	private static void tick(TickEvent.ClientTickEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if (event.phase != TickEvent.Phase.END || mc.getOverlay() != null) return;
		if (!keysChecked) {
			keysChecked = true;
			bindLateKeys(mc);
		}
		if (SelfTest.ENABLED) SelfTest.tick(mc);
	}

	/** Some mods add their keys after options.txt was read; give those the right key too. */
	private static void bindLateKeys(Minecraft mc) {
		boolean changed = false;
		for (Applier.Setting s : EarlyStart.appliedNow) {
			if (!s.key().startsWith("key_")) continue;
			for (KeyMapping key : mc.options.keyMappings) {
				if (key.getName().equals(s.key().substring(4)) && !key.saveString().equals(s.value())) {
					key.setKey(InputConstants.getKey(s.value()));
					changed = true;
				}
			}
		}
		if (changed) {
			KeyMapping.resetMapping();
			mc.options.save();
		}
	}
}
