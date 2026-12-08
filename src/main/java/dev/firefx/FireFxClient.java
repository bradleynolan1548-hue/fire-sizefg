package dev.firefx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import org.lwjgl.glfw.GLFW;

public class FireFxClient implements ClientModInitializer {
	public static final String MOD_ID = "firefx";

	private static KeyMapping openKey;

	@Override
	public void onInitializeClient() {
		FireFxConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.firefx.open",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_K,
				category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openKey.consumeClick()) {
				if (client.screen == null) {
					client.setScreen(new FireFxScreen(null));
				}
			}
		});
	}

	/** True when the entity being drawn is the local player. */
	public static boolean isSelf(EntityRenderState state) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer me = mc.player;
		if (me == null || state.entityType != EntityType.PLAYER) return false;
		double dx = state.x - me.getX();
		double dy = state.y - me.getY();
		double dz = state.z - me.getZ();
		return dx * dx + dz * dz < 0.64 && Math.abs(dy) < 1.2;
	}
}
