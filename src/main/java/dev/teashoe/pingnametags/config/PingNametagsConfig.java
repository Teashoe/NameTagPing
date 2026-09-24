package dev.teashoe.pingnametags.config;

import com.mojang.blaze3d.platform.InputConstants;
import dev.teashoe.pingnametags.PingNametagsClientMod;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import java.util.Optional;

public class PingNametagsConfig {
    private static final boolean DEFAULT_ENABLED = true;

    private static final PingTextPosition DEFAULT_PING_TEXT_POSITION = PingTextPosition.Right;

    private static final String DEFAULT_PING_TEXT_FORMAT_STRING = "(%dms)";

    private static final String DEFAULT_TOGGLE_KEY_NAME = "key.keyboard.g";

    @NotNull
    private boolean enabled = DEFAULT_ENABLED;

    @NotNull
    private PingTextPosition pingTextPosition = DEFAULT_PING_TEXT_POSITION;

    @NotNull
    private String pingTextFormatString = DEFAULT_PING_TEXT_FORMAT_STRING;

    private String toggleKey = DEFAULT_TOGGLE_KEY_NAME;

    static Screen createConfigScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable(String.format("config.%s.title", PingNametagsClientMod.MOD_ID)));

        PingNametagsConfig config = PingNametagsConfigManager.getConfig();

        builder.getOrCreateCategory(Component.literal("general"))
                .addEntry(ConfigEntryBuilder.create()
                        .startBooleanToggle(Component.translatable(String.format("config.%s.enabled", PingNametagsClientMod.MOD_ID)), config.getEnabled())
                        .setDefaultValue(DEFAULT_ENABLED)
                        .setTooltip(Component.translatable(String.format("config.%s.enabled.description", PingNametagsClientMod.MOD_ID)))
                        .setSaveConsumer(b -> config.enabled = b)
                        .build())
                .addEntry(ConfigEntryBuilder.create()
                        .startKeyCodeField(Component.translatable(String.format("config.%s.toggleEnabledKey", PingNametagsClientMod.MOD_ID)), config.getToggleKey())
                        .setDefaultValue(InputConstants.getKey(DEFAULT_TOGGLE_KEY_NAME))
                        .setTooltip(Component.translatable(String.format("config.%s.toggleEnabledKey.description", PingNametagsClientMod.MOD_ID)))
                        .setKeySaveConsumer(key -> {
                            config.toggleKey = key.getName();
                            PingNametagsClientMod.setToggleKey(key);
                        })
                        .build())
                .addEntry(ConfigEntryBuilder.create()
                        .startEnumSelector(Component.translatable(String.format("config.%s.pingTextPosition", PingNametagsClientMod.MOD_ID)), PingTextPosition.class, config.getPingTextPosition())
                        .setDefaultValue(DEFAULT_PING_TEXT_POSITION)
                        .setTooltip(Component.translatable(String.format("config.%s.pingTextPosition.description", PingNametagsClientMod.MOD_ID)))
                        .setSaveConsumer(p -> config.pingTextPosition = p)
                        .build())
                .addEntry(ConfigEntryBuilder.create()
                        .startStrField(Component.translatable(String.format("config.%s.pingTextFormatString", PingNametagsClientMod.MOD_ID)), config.getPingTextFormatString())
                        .setDefaultValue(DEFAULT_PING_TEXT_FORMAT_STRING)
                        .setTooltip(Component.literal("The format string for ping text. Must include a %d, which will be replaced dynamically by the actual ping value."))
                        .setErrorSupplier(s -> s.contains("%d")
                                ? Optional.empty()
                                : Optional.of(Component.literal("Format string must contain %d.")))
                        .setSaveConsumer(s -> config.pingTextFormatString = s)
                        .build());

        builder.setSavingRunnable(PingNametagsConfigManager::save);

        return builder.build();
    }

    public boolean getEnabled() {
        return enabled;
    }

    public PingTextPosition getPingTextPosition() {
        return pingTextPosition;
    }

    public String getPingTextFormatString() {
        return pingTextFormatString;
    }

    public InputConstants.Key getToggleKey() {
        if (toggleKey == null) toggleKey = DEFAULT_TOGGLE_KEY_NAME;
        return InputConstants.getKey(toggleKey);
    }

    public void toggleEnabled() {
        enabled = !enabled;
    }
}
