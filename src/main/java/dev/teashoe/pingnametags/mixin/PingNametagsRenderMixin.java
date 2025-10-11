package dev.teashoe.pingnametags.mixin;

import com.mojang.authlib.GameProfile;
import dev.teashoe.pingnametags.colors.PingColors;
import dev.teashoe.pingnametags.config.PingNametagsConfig;
import dev.teashoe.pingnametags.config.PingNametagsConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.entity.EntityRenderer;  // 유지: EntityRenderer import
import net.minecraft.entity.Entity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;  // 추가: CallbackInfoReturnable import (대체 핵심)
import oshi.util.tuples.Pair;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mixin(EntityRenderer.class)
public class PingNametagsRenderMixin {
    @Inject(  // 변경: @ModifyReturnValue -> @Inject (반환값 수정 표준 방식)
            method = "getDisplayName(Lnet/minecraft/entity/Entity;)Lnet/minecraft/text/Text;",  // 1.21.9 descriptor
            at = @At("RETURN"),
            cancellable = true  // 변경: cancellable = true (setReturnValue 사용)
    )
    private void modifyDisplayName(Entity entity, CallbackInfoReturnable<Text> cir) {  // 변경: void 메서드, Entity entity (파라미터), CallbackInfoReturnable<Text> cir
        PingNametagsConfig config = PingNametagsConfigManager.getConfig();
        Text original = cir.getReturnValue();  // 변경: cir.getReturnValue()로 원본 Text 추출
        if (!config.getEnabled() || original == null || !(entity instanceof AbstractClientPlayerEntity abstractClientPlayerEntity)) {
            return;  // 변경: 조건 불만족 시 조기 반환 (cancellable false 유지)
        }

        GameProfile gameProfile = abstractClientPlayerEntity.getGameProfile();
        String playerName = gameProfile.name();
        UUID id = gameProfile.id();

        MinecraftClient client = MinecraftClient.getInstance();
        Collection<PlayerListEntry> playerList = client.getNetworkHandler().getPlayerList();

        Optional<PlayerListEntry> exactMatchEntry = playerList.stream()
                .filter(playerListEntry -> playerListEntry.getProfile().id().equals(id))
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
                return;  // 변경: 조건 불만족 시 조기 반환
            }
            selectedEntry = exactMatchEntry.get();
        }

        int latency = selectedEntry.getLatency();

        MutableText latencyText = Text.literal(String.format(config.getPingTextFormatString(), latency))
                .setStyle(Style.EMPTY.withColor(PingColors.getColor(latency)));

        Pair<Text, Text> textComponents = switch (config.getPingTextPosition()) {
            case Left -> new Pair<>(latencyText, original);
            case Right -> new Pair<>(original, latencyText);
        };

        Text newText = Text.literal("")
                .append(textComponents.getA())
                .append(" ")
                .append(textComponents.getB());

        cir.setReturnValue(newText);  // 변경: cir.setReturnValue()로 수정된 Text 설정
    }

    private String collectText(Text text) {
        return text.getString().concat(String.join("", text.getSiblings().stream().map(this::collectText).toList()));
    }
}