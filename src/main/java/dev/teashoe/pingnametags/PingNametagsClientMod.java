package dev.teashoe.pingnametags;

import com.mojang.blaze3d.platform.InputConstants;
import dev.teashoe.pingnametags.config.PingNametagsConfigManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PingNametagsClientMod implements ClientModInitializer {
	public static final String MOD_ID = "pingnametags";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(MOD_ID, "general")
	);
	private static KeyMapping toggleKey;

	@Override
	public void onInitializeClient() {
		PingNametagsConfigManager.init();
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> PingNametagsConfigManager.shutdown());

		InputConstants.Key configuredKey = PingNametagsConfigManager.getConfig().getToggleKey();
		toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.pingnametags.toggle",
				configuredKey.getType(),
				configuredKey.getValue(),
				KEY_CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.consumeClick()) {
				PingNametagsConfigManager.getConfig().toggleEnabled();
				PingNametagsConfigManager.save();
			}
		});
	}

	public static void setToggleKey(InputConstants.Key key) {
		if (toggleKey == null) {
			return;
		}
		toggleKey.setKey(key);
		KeyMapping.resetMapping();
	}
}
