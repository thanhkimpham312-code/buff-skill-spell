package dev.thanhkimpham.bss.network;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
// 0/1 legacy next/cast, 2 second airborne jump, 3/4/5 direct spell slots 6/7/8.
public record SpellActionC2SPayload(int action) implements CustomPacketPayload{
 public static final Type<SpellActionC2SPayload> ID=new Type<>(Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"spell_action"));
 public static final StreamCodec<RegistryFriendlyByteBuf,SpellActionC2SPayload> CODEC=StreamCodec.composite(
  ByteBufCodecs.INT,SpellActionC2SPayload::action,SpellActionC2SPayload::new);
 @Override public Type<? extends CustomPacketPayload> type(){return ID;}
}
