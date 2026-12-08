package dev.firefx;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Settings, saved to config/firefx.json. */
public class FireFxConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static FireFxConfig instance = new FireFxConfig();

	public boolean enabled = true;

	// fire on YOU (third person / when others see you)
	public float selfWidth = 1.0f;
	public float selfHeight = 1.0f;
	public float selfOffsetY = 0.0f;
	public boolean hideSelf = false;

	// fire on everyone / everything else
	public float othersWidth = 1.0f;
	public float othersHeight = 1.0f;
	public float othersOffsetY = 0.0f;
	public boolean hideOthers = false;

	public static FireFxConfig get() {
		return instance;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("firefx.json");
	}

	public static void load() {
		try {
			Path p = path();
			if (Files.exists(p)) {
				FireFxConfig loaded = GSON.fromJson(Files.readString(p), FireFxConfig.class);
				if (loaded != null) instance = loaded;
			}
		} catch (Exception e) {
			System.err.println("[firefx] could not read config, using defaults: " + e);
		}
		instance.clamp();
	}

	public static void save() {
		try {
			instance.clamp();
			Files.writeString(path(), GSON.toJson(instance));
		} catch (IOException e) {
			System.err.println("[firefx] could not save config: " + e);
		}
	}

	public static void reset() {
		instance = new FireFxConfig();
	}

	private void clamp() {
		selfWidth = c(selfWidth, 0.1f, 5f);
		selfHeight = c(selfHeight, 0.1f, 5f);
		selfOffsetY = c(selfOffsetY, -1.5f, 1.5f);
		othersWidth = c(othersWidth, 0.1f, 5f);
		othersHeight = c(othersHeight, 0.1f, 5f);
		othersOffsetY = c(othersOffsetY, -1.5f, 1.5f);
	}

	private static float c(float v, float lo, float hi) {
		return Math.max(lo, Math.min(hi, v));
	}
}
