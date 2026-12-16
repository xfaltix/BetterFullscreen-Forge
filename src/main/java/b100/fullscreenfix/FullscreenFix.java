package b100.fullscreenfix;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.platform.Window;
import com.mojang.serialization.Codec;

import b100.fullscreenfix.mixin.WindowAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.Component;

public class FullscreenFix {

	private static Window window;

	public static boolean windowNeedsUpdate = true;
	public static boolean fullscreenModeWasChanged = false;
	/** Set when the resolution slider in the video settings was used */
	public static boolean resolutionWasChanged = false;

	// Config, change values through the setters so the window gets updated
	public static boolean enableNextLaunch = Global.MOD_ENABLED;
	public static boolean borderlessFullscreen = !Global.OS_LINUX;
	public static boolean fullscreenOptimizations = true;
	public static boolean autoMinimize = true;
	public static boolean startInFullscreen = true;
	public static boolean replaceVideoSettingsButton = true;
	public static boolean configScreenHotkeyEnabled = true;
	public static VideoMode fullscreenVideoMode = null;
	public static MonitorInfo lastFullscreenMonitor = null;

	static {
		loadConfig();
	}

	private static void loadConfig() {
		Map<String, String> map = Global.readConfig();
		borderlessFullscreen = bool(map, "borderlessFullscreen", borderlessFullscreen);
		fullscreenOptimizations = bool(map, "fullscreenOptimizations", fullscreenOptimizations);
		autoMinimize = bool(map, "autoMinimize", autoMinimize);
		startInFullscreen = bool(map, "startInFullscreen", startInFullscreen);
		replaceVideoSettingsButton = bool(map, "replaceVideoSettingsButton", replaceVideoSettingsButton);
		configScreenHotkeyEnabled = bool(map, "configScreenHotkeyEnabled", configScreenHotkeyEnabled);
		try {
			String mode = map.get("fullscreenVideoMode");
			fullscreenVideoMode = mode == null ? null : VideoMode.parse(mode);
		}catch (RuntimeException e) {
			Global.LOGGER.warn("Invalid fullscreenVideoMode in config", e);
		}
	}

	private static boolean bool(Map<String, String> map, String key, boolean defaultValue) {
		String value = map.get(key);
		return value == null ? defaultValue : value.equalsIgnoreCase("true");
	}

	public static void saveConfig() {
		Map<String, String> map = new LinkedHashMap<>();
		map.put("enableMod", String.valueOf(enableNextLaunch));
		map.put("borderlessFullscreen", String.valueOf(borderlessFullscreen));
		map.put("fullscreenOptimizations", String.valueOf(fullscreenOptimizations));
		map.put("autoMinimize", String.valueOf(autoMinimize));
		map.put("startInFullscreen", String.valueOf(startInFullscreen));
		map.put("replaceVideoSettingsButton", String.valueOf(replaceVideoSettingsButton));
		map.put("configScreenHotkeyEnabled", String.valueOf(configScreenHotkeyEnabled));
		map.put("fullscreenVideoMode", fullscreenVideoMode == null ? "" : fullscreenVideoMode.toConfigString());
		Global.writeConfig(map);
	}

	////////////////////////////////////

	public static void setWindow(Window window) {
		FullscreenFix.window = window;
	}

	public static void updateWindow() {
		windowNeedsUpdate = true;
	}

	public static boolean isFullscreenEnabled() {
		return window != null && window.isFullscreen();
	}

	public static void setFullscreen(boolean value) {
		if(window == null) {
			return;
		}
		((WindowAccess) (Object) window).fullscreenfix$setFullscreen(value);

		Minecraft minecraft = Minecraft.getInstance();
		if(minecraft != null && minecraft.options != null) {
			minecraft.options.fullscreen().set(value);
		}
	}

	public static void setBorderlessFullscreen(boolean value) {
		if(value != borderlessFullscreen) {
			borderlessFullscreen = value;
			updateWindow();
		}
	}

	public static FullscreenMode getCurrentFullscreenMode() {
		if(!isFullscreenEnabled()) {
			return FullscreenMode.OFF;
		}
		return borderlessFullscreen ? FullscreenMode.BORDERLESS : FullscreenMode.ON;
	}

	public static void setFullscreenMode(FullscreenMode mode) {
		if(mode != FullscreenMode.OFF) {
			setBorderlessFullscreen(mode == FullscreenMode.BORDERLESS);
		}
		setFullscreen(mode != FullscreenMode.OFF);
		updateWindow();
		fullscreenModeWasChanged = true;
	}

	////////////////////////////////////

	public static Component text(String key) {
		return Component.translatable(Global.MODID + "." + key);
	}

	/** Replacement for the vanilla on/off button in the video settings */
	public static OptionInstance<FullscreenMode> createFullscreenOption() {
		return new OptionInstance<>(
				Global.MODID + ".option.fullscreen",
				OptionInstance.noTooltip(),
				(caption, mode) -> text("option.fullscreen." + (mode == FullscreenMode.BORDERLESS ? "borderless" : mode == FullscreenMode.ON ? "on" : "off")),
				new OptionInstance.Enum<>(List.of(FullscreenMode.values()), Codec.INT.xmap(FullscreenMode::get, FullscreenMode::getId)),
				getCurrentFullscreenMode(),
				FullscreenFix::setFullscreenMode);
	}

}
