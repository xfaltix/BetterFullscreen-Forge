package b100.fullscreenfix.util;

import static org.lwjgl.glfw.GLFW.*;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFWVidMode;

import b100.fullscreenfix.MonitorInfo;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

public class GLFWUtil {

	public static void enableFullscreen(Window window, MonitorInfo monitor) {
		glfwSetWindowMonitor(window.getWindow(), monitor.handle, monitor.posX, monitor.posY, monitor.width, monitor.height, monitor.refreshRate);
	}

	public static void disableFullscreen(Window window, int x, int y, int w, int h) {
		glfwSetWindowMonitor(window.getWindow(), 0L, x, y, w, h, 0);
	}

	public static boolean isFullscreen(Window window) {
		return glfwGetWindowMonitor(window.getWindow()) != 0L;
	}

	public static List<Long> getMonitors() {
		List<Long> list = new ArrayList<>();
		PointerBuffer buffer = glfwGetMonitors();
		while(buffer.position() < buffer.limit()) {
			list.add(buffer.get());
		}
		return list;
	}

	public static List<GLFWVidMode> getVideoModes(long monitor) {
		List<GLFWVidMode> list = new ArrayList<>();
		GLFWVidMode.Buffer buffer = glfwGetVideoModes(monitor);
		while(buffer.hasRemaining()) {
			list.add(buffer.get());
		}
		return list;
	}

	public static GLFWVidMode findMatchingVidMode(VideoMode videoMode) {
		return getMonitorVidMode(glfwGetPrimaryMonitor(), videoMode.getWidth(), videoMode.getHeight(), videoMode.getRefreshRate());
	}

	public static long findMonitor(int x, int y, int width, int height) {
		for(long monitor : getMonitors()) {
			MonitorInfo info = new MonitorInfo(monitor);
			if(info.posX == x && info.posY == y && info.width == width && info.height == height) {
				return monitor;
			}
		}
		return 0;
	}

	public static GLFWVidMode getMonitorVidMode(long monitor, int width, int height, int refreshRate) {
		for(GLFWVidMode vidMode : getVideoModes(monitor)) {
			if(vidMode.width() == width && vidMode.height() == height && vidMode.refreshRate() == refreshRate) {
				return vidMode;
			}
		}
		return null;
	}

	public static void updateCursorMode() {
		Minecraft minecraft = Minecraft.getInstance();
		if(minecraft == null || minecraft.getWindow() == null) {
			return;
		}
		long handle = minecraft.getWindow().getWindow();
		int mode = glfwGetInputMode(handle, GLFW_CURSOR);
		// Same behaviour as the original mod: never leave the cursor in any other mode after a window change
		if(mode != GLFW_CURSOR_NORMAL) {
			glfwSetInputMode(handle, GLFW_CURSOR, GLFW_CURSOR_NORMAL);
		}
	}

}
