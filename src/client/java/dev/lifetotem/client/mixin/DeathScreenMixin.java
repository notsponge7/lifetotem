package dev.lifetotem.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DeathScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// swaps da red death screen for a soul blue one
@Mixin(DeathScreen.class)
public class DeathScreenMixin {
	@Inject(method = "fillBackgroundGradient", at = @At("HEAD"), cancellable = true)
	private static void lifetotem$blueDeathBackground(DrawContext context, int width, int height, CallbackInfo ci) {
		// same gradient shape as vanilla, just blue instead of red
		context.fillGradient(0, 0, width, height, 0x60001018, 0xA02A6070);
		ci.cancel();
	}
}
