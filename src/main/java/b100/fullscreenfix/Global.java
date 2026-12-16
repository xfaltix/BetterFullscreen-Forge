package b100.fullscreenfix;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Used by the mixin plugin, must not load any Minecraft classes
 */
public class Global {

	public static final String MODID = "fullscreenfix";
	public static final Logger LOGGER = LoggerFactory.getLogger(MODID);
	public static final File CONFIG_FILE = Paths.get("config", MODID + ".properties").toFile();
	public static final boolean OS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("windows");
	public static final boolean OS_LINUX = System.getProperty("os.name").toLowerCase().contains("linux");
	public static final boolean MOD_ENABLED = !"false".equalsIgnoreCase(readConfig().get("enableMod"));

	/** Format "key:value", compatible with the Fabric version of the mod */
	public static Map<String, String> readConfig() {
		Map<String, String> map = new LinkedHashMap<>();
		if(!CONFIG_FILE.isFile()) {
			return map;
		}
		try {
			for(String line : Files.readAllLines(CONFIG_FILE.toPath(), StandardCharsets.UTF_8)) {
				int i = line.indexOf(':');
				if(i > 0) {
					map.put(line.substring(0, i).trim(), line.substring(i + 1).trim());
				}
			}
		}catch (IOException e) {
			LOGGER.error("Could not read config", e);
		}
		return map;
	}

	public static void writeConfig(Map<String, String> map) {
		StringBuilder str = new StringBuilder();
		map.forEach((key, value) -> str.append(key).append(':').append(value).append('\n'));
		try {
			Files.createDirectories(CONFIG_FILE.toPath().getParent());
			Files.writeString(CONFIG_FILE.toPath(), str.toString(), StandardCharsets.UTF_8);
		}catch (IOException e) {
			LOGGER.error("Could not save config", e);
		}
	}

}
