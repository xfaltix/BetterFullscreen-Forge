package b100.fullscreenfix.gui;

import static b100.fullscreenfix.FullscreenFix.text;

import java.util.List;

import org.lwjgl.glfw.GLFWVidMode;

import b100.fullscreenfix.FullscreenFix;
import b100.fullscreenfix.VideoMode;
import b100.fullscreenfix.util.GLFWUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ResolutionScreen extends Screen {

	private final Screen parent;
	private ModeList modeList;

	public ResolutionScreen(Screen parent) {
		super(text("screen.fullscreenResolution.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		modeList = new ModeList(minecraft);

		ModeEntry selected = new ModeEntry(text("value.fullscreenResolution.default"), null);
		modeList.add(selected);

		List<Long> monitors = GLFWUtil.getMonitors();
		for(int i = 0; i < monitors.size(); i++) {
			long monitor = monitors.get(i);
			List<GLFWVidMode> modes = GLFWUtil.getVideoModes(monitor);
			// Highest resolution first
			for(int j = modes.size() - 1; j >= 0; j--) {
				VideoMode mode = new VideoMode(monitor, modes.get(j));
				ModeEntry entry = new ModeEntry(Component.literal("Monitor " + (i + 1) + ":  " + mode), mode);
				modeList.add(entry);
				if(VideoMode.compare(mode, FullscreenFix.fullscreenVideoMode)
						|| (FullscreenFix.fullscreenVideoMode != null && mode.toConfigString().equals(FullscreenFix.fullscreenVideoMode.toConfigString()))) {
					selected = entry;
				}
			}
		}
		modeList.setSelected(selected);
		addWidget(modeList);

		addRenderableWidget(Button.builder(text("button.apply"), b -> apply())
				.bounds(width / 2 - 155, height - 28, 150, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose())
				.bounds(width / 2 + 5, height - 28, 150, 20).build());
	}

	private void apply() {
		ModeEntry entry = modeList.getSelected();
		if(entry != null) {
			FullscreenFix.fullscreenVideoMode = entry.mode;
			FullscreenFix.setFullscreen(true);
			FullscreenFix.updateWindow();
			FullscreenFix.saveConfig();
		}
		onClose();
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		modeList.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
		super.render(graphics, mouseX, mouseY, partialTick);
	}

	private class ModeList extends ObjectSelectionList<ModeEntry> {

		ModeList(Minecraft minecraft) {
			super(minecraft, ResolutionScreen.this.width, ResolutionScreen.this.height, 32, ResolutionScreen.this.height - 36, 18);
		}

		void add(ModeEntry entry) {
			addEntry(entry);
		}

	}

	private class ModeEntry extends ObjectSelectionList.Entry<ModeEntry> {

		private final Component name;
		private final VideoMode mode;

		ModeEntry(Component name, VideoMode mode) {
			this.name = name;
			this.mode = mode;
		}

		@Override
		public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
			graphics.drawCenteredString(font, name, ResolutionScreen.this.width / 2, top + 3, 0xFFFFFF);
		}

		@Override
		public boolean mouseClicked(double mouseX, double mouseY, int button) {
			modeList.setSelected(this);
			return true;
		}

		@Override
		public Component getNarration() {
			return name;
		}

	}

}
