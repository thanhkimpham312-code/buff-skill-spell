package dev.thanhkimpham.bss.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import dev.thanhkimpham.bss.BuffSkillSpellMod;

/** Server-supplied levels and current XP, for display only. */
public record BuffStateS2CPayload(String levels, int xp) implements CustomPacketPayload {
    public static final Type<BuffStateS2CPayload> ID = new Type<>(
            Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID, "buff_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BuffStateS2CPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8, BuffStateS2CPayload::levels,
                    ByteBufCodecs.INT, BuffStateS2CPayload::xp, BuffStateS2CPayload::new);
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}

