package b100.fullscreenfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mojang.blaze3d.platform.Window;

import b100.fullscreenfix.FullscreenFix;
import b100.fullscreenfix.gui.ConfigScreen;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {

	@Redirect(method = "keyPress", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;toggleFullScreen()V"))
	private void fullscreenfix$openMenuInsteadOfToggling(Window window) {
		if(Screen.hasControlDown() && FullscreenFix.configScreenHotkeyEnabled) {
			Minecraft minecraft = Minecraft.getInstance();
			if(!(minecraft.screen instanceof ConfigScreen)) {
				minecraft.setScreen(new ConfigScreen(minecraft.screen));
			}
			return;
		}
		window.toggleFullScreen();
	}

}
