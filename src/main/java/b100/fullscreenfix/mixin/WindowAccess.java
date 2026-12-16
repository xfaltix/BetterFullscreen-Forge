package b100.fullscreenfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.mojang.blaze3d.platform.Window;

@Mixin(Window.class)
public interface WindowAccess {

	@Accessor("fullscreen")
	void fullscreenfix$setFullscreen(boolean fullscreen);

}
