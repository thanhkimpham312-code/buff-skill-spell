package dev.thanhkimpham.bss.network;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
/** Toggle one of 18 Spell slots; -1 requests a fresh server sync. */
public record SpellEquipC2SPayload(int index) implements CustomPacketPayload {
 public static final Type<SpellEquipC2SPayload> ID=new Type<>(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"equip_spell"));
 public static final StreamCodec<RegistryFriendlyByteBuf,SpellEquipC2SPayload> CODEC=
  StreamCodec.composite(ByteBufCodecs.INT,SpellEquipC2SPayload::index,SpellEquipC2SPayload::new);
 @Override public Type<? extends CustomPacketPayload> type(){return ID;}
}
