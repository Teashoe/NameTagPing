package dev.teashoe.pingnametags;

import dev.teashoe.pingnametags.config.PingNametagsConfigManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;  // 새로 추가: Category 생성용
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import org.lwjgl.glfw.GLFW;

public class PingNametagsClientMod implements ClientModInitializer {
	public static final String MOD_ID = "pingnametags";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	// 새로 추가: Category 객체 생성 (1.21.9 호환)
	public static final KeyBinding.Category PING_CATEGORY = KeyBinding.Category.create(
			Identifier.of("pingnametags", "keycategory")  // Identifier: namespace와 path
	);

	// 수정: 생성자 마지막 인자 String -> Category 객체
	public static KeyBinding TOGGLE_ENABLED_KEYBINDING = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			String.format("config.%s.toggleEnabledKey", MOD_ID),
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_G,
			PING_CATEGORY  // Category 객체 사용
	));

	@Override
	public void onInitializeClient() {
		PingNametagsConfigManager.init();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (TOGGLE_ENABLED_KEYBINDING.wasPressed()) {
				PingNametagsConfigManager.getConfig().toggleEnabled();
				PingNametagsConfigManager.save();
			}
		});
	}
}