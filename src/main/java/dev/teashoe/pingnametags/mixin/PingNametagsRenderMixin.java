package dev.teashoe.pingnametags.mixin;

import com.mojang.authlib.GameProfile;
import dev.teashoe.pingnametags.colors.PingColors;
import dev.teashoe.pingnametags.config.PingNametagsConfig;
import dev.teashoe.pingnametags.config.PingNametagsConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import oshi.util.tuples.Pair;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mixin(EntityRenderer.class)
public class PingNametagsRenderMixin {
    @Inject(
            method = "getNameTag(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/network/chat/Component;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void modifyNameTag(Entity entity, CallbackInfoReturnable<Component> cir) {
        PingNametagsConfig config = PingNametagsConfigManager.getConfig();
        Component original = cir.getReturnValue();
        if (!config.getEnabled() || original == null || !(entity instanceof AbstractClientPlayer abstractClientPlayer)) {
            return;
        }

        GameProfile gameProfile = abstractClientPlayer.getGameProfile();
        String playerName = gameProfile.name();
        UUID id = gameProfile.id();

        Minecraft client = Minecraft.getInstance();
        Collection<PlayerInfo> playerList = client.getConnection().getOnlinePlayers();

        Optional<PlayerInfo> exactMatchEntry = playerList.stream()
                .filter(playerInfo -> playerInfo.getProfile().id().equals(id))
                .findFirst();

        List<PlayerInfo> fakeEntries = playerList.stream()
                .filter(playerInfo -> {
                    Component displayName = playerInfo.getTabListDisplayName();
                    if (displayName == null) {
                        return false;
                    }
                    String displayNameString = collectText(displayName);
                    return displayNameString.equals(playerName);
                })
                .toList();

        PlayerInfo selectedEntry;
        if (fakeEntries.size() == 1) {
            selectedEntry = fakeEntries.get(0);
        } else {
            if (exactMatchEntry.isEmpty()) {
                return;
            }
            selectedEntry = exactMatchEntry.get();
        }

        int latency = selectedEntry.getLatency();

        MutableComponent latencyText = Component.literal(String.format(config.getPingTextFormatString(), latency))
                .setStyle(Style.EMPTY.withColor(PingColors.getColor(latency)));

        Pair<Component, Component> textComponents = switch (config.getPingTextPosition()) {
            case Left -> new Pair<>(latencyText, original);
            case Right -> new Pair<>(original, latencyText);
        };

        Component newText = Component.literal("")
                .append(textComponents.getA())
                .append(" ")
                .append(textComponents.getB());

        cir.setReturnValue(newText);
    }

    private String collectText(Component text) {
        return text.getString().concat(String.join("", text.getSiblings().stream().map(this::collectText).toList()));
    }
}
