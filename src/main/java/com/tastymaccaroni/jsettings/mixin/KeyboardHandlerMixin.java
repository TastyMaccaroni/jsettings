package com.tastymaccaroni.jsettings.mixin;

import net.minecraft.client.GameNarrator;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 1.20.1 has no option for the Ctrl+B narrator shortcut. The key handler only offers it while a narrator is available. */
@Mixin(KeyboardHandler.class)
abstract class KeyboardHandlerMixin {
	@Redirect(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/GameNarrator;isActive()Z"))
	private boolean jsettings$noNarratorShortcut(GameNarrator narrator) {
		return false;
	}
}
