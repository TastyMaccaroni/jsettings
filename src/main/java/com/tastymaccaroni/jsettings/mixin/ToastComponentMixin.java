package com.tastymaccaroni.jsettings.mixin;

import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tutorial popups and "Chat messages can't be verified" have no full off switch in the game's options. */
@Mixin(ToastComponent.class)
abstract class ToastComponentMixin {
	@Inject(method = "addToast", at = @At("HEAD"), cancellable = true)
	private void jsettings$skip(Toast toast, CallbackInfo ci) {
		if (toast instanceof TutorialToast
				|| (toast instanceof SystemToast system && system.getToken() == SystemToast.SystemToastIds.UNSECURE_SERVER_WARNING)) {
			ci.cancel();
		}
	}
}
