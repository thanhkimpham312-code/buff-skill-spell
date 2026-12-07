package dev.thanhkimpham.bss.network;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
/** Choose one learned Sacrifle, or unequip it; -1 asks for state. */
public record SacrifleEquipC2SPayload(int index) implements CustomPacketPayload {
 public static final Type<SacrifleEquipC2SPayload> ID=new Type<>(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"equip_sacrifle"));
 public static final StreamCodec<RegistryFriendlyByteBuf,SacrifleEquipC2SPayload> CODEC=
  StreamCodec.composite(ByteBufCodecs.INT,SacrifleEquipC2SPayload::index,SacrifleEquipC2SPayload::new);
 @Override public Type<? extends CustomPacketPayload> type(){return ID;}
}
