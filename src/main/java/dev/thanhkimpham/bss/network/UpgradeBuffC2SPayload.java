package dev.thanhkimpham.bss.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import dev.thanhkimpham.bss.BuffSkillSpellMod;

public record UpgradeBuffC2SPayload(int index) implements CustomPacketPayload {
    public static final Type<UpgradeBuffC2SPayload> ID = new Type<>(
            Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID, "upgrade_buff"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpgradeBuffC2SPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.INT, UpgradeBuffC2SPayload::index, UpgradeBuffC2SPayload::new);
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}

