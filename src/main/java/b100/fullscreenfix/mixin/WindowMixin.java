package b100.fullscreenfix.mixin;

import static org.lwjgl.glfw.GLFW.*;

import java.util.Optional;

import org.lwjgl.glfw.GLFWVidMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.platform.Window;

import b100.fullscreenfix.FullscreenFix;
import b100.fullscreenfix.Global;
import b100.fullscreenfix.MonitorInfo;
import b100.fullscreenfix.VideoMode;
import b100.fullscreenfix.util.GLFWUtil;
import b100.fullscreenfix.util.Win32Util;

/**
 * Unlike on Fabric, the window already exists (and is visible) here, because Forge creates it for its
 * early loading screen. So the window hints of the original mod are replaced by window attributes.
 */
@Mixin(Window.class)
public abstract class WindowMixin {

	@Shadow
	private boolean fullscreen;

	@Unique private boolean fullscreenfix$initialized;
	@Unique private boolean fullscreenfix$wasFullscreen;
	@Unique private boolean fullscreenfix$firstUpdateDone;

	@Unique private boolean fullscreenfix$videoModeChanged;
	@Unique private com.mojang.blaze3d.platform.VideoMode fullscreenfix$newVideoMode;

	@Unique private int fullscreenfix$x;
	@Unique private int fullscreenfix$y;
	@Unique private int fullscreenfix$width = 854;
	@Unique private int fullscreenfix$height = 480;
	@Unique private boolean fullscreenfix$maximized;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void fullscreenfix$postInit(CallbackInfo ci) {
		Window window = (Window) (Object) this;
		FullscreenFix.setWindow(window);

		// Fallback position in case the game was started in exclusive fullscreen
		MonitorInfo monitor = new MonitorInfo(glfwGetPrimaryMonitor());
		fullscreenfix$x = monitor.posX + (monitor.width - fullscreenfix$width) / 2;
		fullscreenfix$y = monitor.posY + (monitor.height - fullscreenfix$height) / 2;

		glfwSetWindowAttrib(window.getWindow(), GLFW_RESIZABLE, GLFW_TRUE);
		fullscreenfix$initialized = true;
	}

	@Inject(method = "updateDisplay", at = @At("TAIL"))
	private void fullscreenfix$onUpdateDisplay(CallbackInfo ci) {
		if(FullscreenFix.windowNeedsUpdate) {
			fullscreenfix$updateWindowState();
		}
	}

	@Inject(method = "setMode", at = @At("HEAD"), cancellable = true)
	private void fullscreenfix$onSetMode(CallbackInfo ci) {
		ci.cancel();
		if(fullscreenfix$initialized) {
			fullscreenfix$updateWindowState();
		}
	}

	@Inject(method = "setPreferredFullscreenVideoMode", at = @At("HEAD"), cancellable = true)
	private void fullscreenfix$onSetVideoMode(Optional<com.mojang.blaze3d.platform.VideoMode> optional, CallbackInfo ci) {
		// Called when the resolution slider is moved. Applied when the video settings are closed.
		fullscreenfix$newVideoMode = optional.orElse(null);
		fullscreenfix$videoModeChanged = true;
		FullscreenFix.resolutionWasChanged = true;
		ci.cancel();
	}

	@Unique
	private void fullscreenfix$updateWindowState() {
		Window window = (Window) (Object) this;
		long handle = window.getWindow();
		boolean firstUpdate = !fullscreenfix$firstUpdateDone;
		fullscreenfix$firstUpdateDone = true;

		// Remember the windowed position and size
		if(!fullscreenfix$wasFullscreen && !GLFWUtil.isFullscreen(window)) {
			fullscreenfix$maximized = glfwGetWindowAttrib(handle, GLFW_MAXIMIZED) == GLFW_TRUE;
			if(!fullscreenfix$maximized) {
				int[] a = new int[1];
				int[] b = new int[1];
				glfwGetWindowPos(handle, a, b);
				fullscreenfix$x = a[0];
				fullscreenfix$y = b[0];
				glfwGetWindowSize(handle, a, b);
				fullscreenfix$width = a[0];
				fullscreenfix$height = b[0];
			}
		}

		if(firstUpdate && fullscreen && !FullscreenFix.startInFullscreen) {
			FullscreenFix.setFullscreen(false);
		}

		if(fullscreenfix$videoModeChanged) {
			fullscreenfix$videoModeChanged = false;
			VideoMode mode = null;
			if(fullscreenfix$newVideoMode != null) {
				GLFWVidMode vidMode = GLFWUtil.findMatchingVidMode(fullscreenfix$newVideoMode);
				if(vidMode != null) {
					mode = new VideoMode(glfwGetPrimaryMonitor(), vidMode);
				}
			}
			FullscreenFix.fullscreenVideoMode = mode;
			FullscreenFix.saveConfig();
		}

		fullscreenfix$wasFullscreen = fullscreen;
		FullscreenFix.windowNeedsUpdate = false;

		if(Global.OS_WINDOWS) {
			Win32Util.updateWindowState(window, fullscreenfix$x, fullscreenfix$y, fullscreenfix$width, fullscreenfix$height, fullscreenfix$maximized, firstUpdate);
			return;
		}

		glfwHideWindow(handle);

		VideoMode videoMode = FullscreenFix.fullscreenVideoMode;
		if(fullscreen && videoMode != null) {
			MonitorInfo monitor = new MonitorInfo(videoMode.monitor);
			glfwSetWindowMonitor(handle, videoMode.monitor, monitor.posX, monitor.posY,
					videoMode.vidMode.width(), videoMode.vidMode.height(), videoMode.vidMode.refreshRate());
		}else if(fullscreen && !FullscreenFix.borderlessFullscreen) {
			glfwSetWindowAttrib(handle, GLFW_AUTO_ICONIFY, FullscreenFix.autoMinimize ? 1 : 0);
			MonitorInfo monitor = MonitorInfo.getMonitor(window, firstUpdate);
			GLFWUtil.enableFullscreen(window, monitor);
			FullscreenFix.lastFullscreenMonitor = monitor;
		}else {
			if(GLFWUtil.isFullscreen(window)) {
				GLFWUtil.disableFullscreen(window, fullscreenfix$x, fullscreenfix$y, fullscreenfix$width, fullscreenfix$height);
			}
			if(fullscreen) {
				MonitorInfo monitor = MonitorInfo.getMonitor(window, firstUpdate);
				glfwSetWindowAttrib(handle, GLFW_DECORATED, 0);
				glfwSetWindowPos(handle, monitor.posX, monitor.posY);
				glfwSetWindowSize(handle, monitor.width, monitor.height);
				FullscreenFix.lastFullscreenMonitor = monitor;
			}else {
				glfwSetWindowAttrib(handle, GLFW_DECORATED, 1);
				glfwSetWindowPos(handle, fullscreenfix$x, fullscreenfix$y);
				glfwSetWindowSize(handle, fullscreenfix$width, fullscreenfix$height);
				if(fullscreenfix$maximized) {
					glfwMaximizeWindow(handle);
				}
			}
		}

		glfwShowWindow(handle);
	}

}
