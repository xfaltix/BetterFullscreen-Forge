package b100.fullscreenfix;

import b100.fullscreenfix.gui.ConfigScreen;
import net.minecraft.client.gui.screens.VideoSettingsScreen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;

/** Must not touch FullscreenFix directly, mods are constructed off the render thread */
class ClientSetup {

	static void init() {
		ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
				() -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ConfigScreen(parent)));

		MinecraftForge.EVENT_BUS.addListener((ScreenEvent.Closing event) -> {
			if(!(event.getScreen() instanceof VideoSettingsScreen)) {
				return;
			}
			if(FullscreenFix.resolutionWasChanged) {
				FullscreenFix.resolutionWasChanged = false;
				FullscreenFix.updateWindow();
			}
			if(FullscreenFix.fullscreenModeWasChanged) {
				FullscreenFix.fullscreenModeWasChanged = false;
				FullscreenFix.saveConfig();
			}
		});
	}

}
