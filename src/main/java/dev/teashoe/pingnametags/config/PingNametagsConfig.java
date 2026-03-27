package dev.teashoe.pingnametags.config;

import dev.teashoe.pingnametags.PingNametagsClientMod;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class PingNametagsConfig {
    private static final boolean DEFAULT_ENABLED = true;

    private static final PingTextPosition DEFAULT_PING_TEXT_POSITION = PingTextPosition.Right;

    private static final String DEFAULT_PING_TEXT_FORMAT_STRING = "(%dms)";

    @NotNull
    private boolean enabled = DEFAULT_ENABLED;

    @NotNull
    private PingTextPosition pingTextPosition = DEFAULT_PING_TEXT_POSITION;

    @NotNull
    private String pingTextFormatString = DEFAULT_PING_TEXT_FORMAT_STRING;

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
                        .startEnumSelector(Component.translatable(String.format("config.%s.pingTextPosition", PingNametagsClientMod.MOD_ID)), PingTextPosition.class, config.getPingTextPosition())
                        .setDefaultValue(DEFAULT_PING_TEXT_POSITION)
                        .setTooltip(Component.translatable(String.format("config.%s.pingTextPosition.description", PingNametagsClientMod.MOD_ID)))
                        .setSaveConsumer(p -> config.pingTextPosition = p)
                        .build())
                .addEntry(ConfigEntryBuilder.create()
                        .startStrField(Component.translatable(String.format("config.%s.pingTextFormatString", PingNametagsClientMod.MOD_ID)), config.getPingTextFormatString())
                        .setDefaultValue(DEFAULT_PING_TEXT_FORMAT_STRING)
                        .setTooltip(Component.translatable(String.format("config.%s.pingTextFormatString.description", PingNametagsClientMod.MOD_ID)))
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

    public void toggleEnabled() {
        enabled = !enabled;
    }
}
