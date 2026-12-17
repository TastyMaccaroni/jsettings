package com.tastymaccaroni.jsettings.mixin;

import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.toast.ToastManager;
import net.minecraft.client.toast.TutorialToast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tutorial popups and "Chat messages can't be verified" have no full off switch in the game's options. */
@Mixin(ToastManager.class)
abstract class ToastManagerMixin {
	@Inject(method = "add", at = @At("HEAD"), cancellable = true)
	private void jsettings$skip(Toast toast, CallbackInfo ci) {
		if (toast instanceof TutorialToast
				|| (toast instanceof SystemToast system && system.getType() == SystemToast.Type.UNSECURE_SERVER_WARNING)) {
			ci.cancel();
		}
	}
}
