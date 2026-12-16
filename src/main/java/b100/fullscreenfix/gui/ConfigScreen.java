package b100.fullscreenfix.gui;

import static b100.fullscreenfix.FullscreenFix.text;

import java.util.function.Consumer;

import b100.fullscreenfix.FullscreenFix;
import b100.fullscreenfix.Global;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {

	private final Screen parent;

	// Pending values, applied on save
	private boolean enableMod = FullscreenFix.enableNextLaunch;
	private boolean fullscreen = FullscreenFix.isFullscreenEnabled();
	private boolean borderless = FullscreenFix.borderlessFullscreen;
	private boolean optimizations = FullscreenFix.fullscreenOptimizations;
	private boolean autoMinimize = FullscreenFix.autoMinimize;
	private boolean startInFullscreen = FullscreenFix.startInFullscreen;
	private boolean replaceButton = FullscreenFix.replaceVideoSettingsButton;
	private boolean hotkey = FullscreenFix.configScreenHotkeyEnabled;

	private int index;

	public ConfigScreen(Screen parent) {
		super(text("screen.fullscreenSettings.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		index = 0;
		toggle("option.enableMod", enableMod, v -> enableMod = v, false);
		if(Global.MOD_ENABLED) {
			toggle("option.fullscreen", fullscreen, v -> fullscreen = v, false);
			toggle("option.borderlessFullscreen", borderless, v -> borderless = v, false);
			if(Global.OS_WINDOWS) {
				toggle("option.windowsFullscreenOptimizations", optimizations, v -> optimizations = v, true);
			}
			toggle("option.autoMinimize", autoMinimize, v -> autoMinimize = v, true);
			toggle("option.startInFullscreen", startInFullscreen, v -> startInFullscreen = v, true);
			toggle("option.replaceVideoSettings", replaceButton, v -> replaceButton = v, true);
			toggle("option.configScreenHotkeyEnabled", hotkey, v -> hotkey = v, true);

			Component mode = FullscreenFix.fullscreenVideoMode == null
					? text("value.fullscreenResolution.default")
					: Component.literal(FullscreenFix.fullscreenVideoMode.toString());
			add(Button.builder(Component.empty().append(text("option.fullscreenResolution")).append(": ").append(mode),
					b -> minecraft.setScreen(new ResolutionScreen(this)))
					.tooltip(Tooltip.create(text("option.fullscreenResolution.tooltip"))).bounds(0, 0, 150, 20).build());
		}

		addRenderableWidget(Button.builder(text("button.saveAndQuit"), b -> save())
				.bounds(width / 2 - 155, height - 28, 150, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose())
				.bounds(width / 2 + 5, height - 28, 150, 20).build());
	}

	private void toggle(String key, boolean value, Consumer<Boolean> setter, boolean tooltip) {
		CycleButton<Boolean> button = CycleButton.onOffBuilder(value)
				.create(0, 0, 150, 20, text(key), (b, v) -> setter.accept(v));
		if(tooltip) {
			button.setTooltip(Tooltip.create(text(key + ".tooltip")));
		}
		add(button);
	}

	/** Two column layout */
	private void add(AbstractWidget widget) {
		widget.setX(width / 2 - 155 + (index % 2) * 160);
		widget.setY(36 + (index / 2) * 24);
		index++;
		addRenderableWidget(widget);
	}

	private void save() {
		FullscreenFix.enableNextLaunch = enableMod;
		if(Global.MOD_ENABLED) {
			FullscreenFix.borderlessFullscreen = borderless;
			FullscreenFix.fullscreenOptimizations = optimizations;
			FullscreenFix.autoMinimize = autoMinimize;
			FullscreenFix.startInFullscreen = startInFullscreen;
			FullscreenFix.replaceVideoSettingsButton = replaceButton;
			FullscreenFix.configScreenHotkeyEnabled = hotkey;
			FullscreenFix.setFullscreen(fullscreen);
			FullscreenFix.updateWindow();
		}
		FullscreenFix.saveConfig();
		onClose();
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		graphics.drawCenteredString(font, title, width / 2, 14, 0xFFFFFF);
		super.render(graphics, mouseX, mouseY, partialTick);
	}

}
