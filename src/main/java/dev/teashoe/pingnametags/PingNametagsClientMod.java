package dev.teashoe.pingnametags;

import com.mojang.blaze3d.platform.InputConstants;
import dev.teashoe.pingnametags.config.PingNametagsConfigManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PingNametagsClientMod implements ClientModInitializer {
	public static final String MOD_ID = "pingnametags";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	private boolean wasKeyDown = false;

	@Override
	public void onInitializeClient() {
		PingNametagsConfigManager.init();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.getWindow() == null) return;
			InputConstants.Key key = PingNametagsConfigManager.getConfig().getToggleKey();
			boolean isKeyDown = key.getType() == InputConstants.Type.KEYSYM
					&& InputConstants.isKeyDown(client.getWindow(), key.getValue());
			if (isKeyDown && !wasKeyDown) {
				PingNametagsConfigManager.getConfig().toggleEnabled();
				PingNametagsConfigManager.save();
			}
			wasKeyDown = isKeyDown;
		});
	}
}
