package dev.teashoe.pingnametags;

import dev.teashoe.pingnametags.config.PingNametagsConfigManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import org.lwjgl.glfw.GLFW;

public class PingNametagsClientMod implements ClientModInitializer {
	public static final String MOD_ID = "pingnametags";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	public static final KeyMapping.Category PING_CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath("pingnametags", "keycategory")
	);

	public static KeyMapping TOGGLE_ENABLED_KEYBINDING = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			String.format("config.%s.toggleEnabledKey", MOD_ID),
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_G,
			PING_CATEGORY
	));

	@Override
	public void onInitializeClient() {
		PingNametagsConfigManager.init();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (TOGGLE_ENABLED_KEYBINDING.consumeClick()) {
				PingNametagsConfigManager.getConfig().toggleEnabled();
				PingNametagsConfigManager.save();
			}
		});
	}
}
