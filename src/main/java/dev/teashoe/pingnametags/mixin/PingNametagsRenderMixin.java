package dev.teashoe.pingnametags.mixin;

import com.mojang.authlib.GameProfile;
import dev.teashoe.pingnametags.colors.PingColors;
import dev.teashoe.pingnametags.config.PingNametagsConfig;
import dev.teashoe.pingnametags.config.PingNametagsConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.entity.EntityRenderer;  // 이 import 필수!
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import oshi.util.tuples.Pair;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mixin(EntityRenderer.class)
public class PingNametagsRenderMixin {
    @ModifyArgs(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/EntityRenderer;renderLabelIfPresent(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/text/Text;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"))
    private void renderLabelIfPresent(Args args) {
        PingNametagsConfig config = PingNametagsConfigManager.getConfig();
        if (!config.getEnabled()) {
            return;
        }

        EntityRenderState renderState = args.get(0);
        if (!(renderState instanceof PlayerEntityRenderState playerRenderState)) {
            return;
        }

        int entityId = playerRenderState.id;
        MinecraftClient client = MinecraftClient.getInstance();
        // 수정: getEntityById(int)로 변경
        Entity entity = client.world.getEntityById(entityId);
        if (!(entity instanceof AbstractClientPlayerEntity abstractClientPlayerEntity)) {
            return;
        }

        GameProfile gameProfile = abstractClientPlayerEntity.getGameProfile();
        String playerName = gameProfile.getName();
        UUID id = gameProfile.getId();

        Collection<PlayerListEntry> playerList = client.getNetworkHandler().getPlayerList();

        Optional<PlayerListEntry> exactMatchEntry = playerList.stream()
                .filter(playerListEntry -> playerListEntry.getProfile().getId().equals(id))
                .findFirst();

        List<PlayerListEntry> fakeEntries = playerList.stream()
                .filter(playerListEntry -> {
                    Text displayName = playerListEntry.getDisplayName();
                    if (displayName == null) {
                        return false;
                    }

                    String displayNameString = collectText(displayName);
                    return displayNameString.equals(playerName);
                })
                .toList();

        PlayerListEntry selectedEntry;
        if (fakeEntries.size() == 1) {
            selectedEntry = fakeEntries.get(0);
        } else {
            if (exactMatchEntry.isEmpty()) {
                return;
            }

            selectedEntry = exactMatchEntry.get();
        }

        int latency = selectedEntry.getLatency();

        Text text = args.get(1);

        MutableText latencyText = Text.literal(String.format(config.getPingTextFormatString(), latency))
                .setStyle(Style.EMPTY.withColor(PingColors.getColor(latency)));

        Pair<Text, Text> textComponents = switch (config.getPingTextPosition()) {
            case Left -> new Pair<>(latencyText, text);
            case Right -> new Pair<>(text, latencyText);
        };

        Text newText = Text.literal("")
                .append(textComponents.getA())
                .append(" ")
                .append(textComponents.getB());

        args.set(1, newText);
    }

    private String collectText(Text text) {
        return text.getString().concat(String.join("", text.getSiblings().stream().map(this::collectText).toList()));
    }
}