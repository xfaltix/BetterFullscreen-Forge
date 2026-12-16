package b100.fullscreenfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import b100.fullscreenfix.FullscreenFix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.VideoSettingsScreen;

@Mixin(VideoSettingsScreen.class)
public class VideoSettingsScreenMixin {

	// require = 0: mods like OptiFine replace this screen, that must not crash the game
	@ModifyArg(method = "init", require = 0, index = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/OptionsList;addSmall([Lnet/minecraft/client/OptionInstance;)V"))
	private OptionInstance<?>[] fullscreenfix$replaceFullscreenOption(OptionInstance<?>[] options) {
		if(FullscreenFix.replaceVideoSettingsButton) {
			OptionInstance<?> vanilla = Minecraft.getInstance().options.fullscreen();
			for(int i = 0; i < options.length; i++) {
				if(options[i] == vanilla) {
					options[i] = FullscreenFix.createFullscreenOption();
				}
			}
		}
		return options;
	}

}
