package dev.thanhkimpham.bss.network;

import dev.thanhkimpham.bss.BuffSkillSpellMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** A request, never an authoritative skill result. Validated server-side. */
public record SkillActionC2SPayload(int action, boolean pressed) implements CustomPacketPayload {
    public static final Type<SkillActionC2SPayload> ID = new Type<>(
            Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID, "skill_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SkillActionC2SPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.INT, SkillActionC2SPayload::action,
                    ByteBufCodecs.BOOL, SkillActionC2SPayload::pressed,
                    SkillActionC2SPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
