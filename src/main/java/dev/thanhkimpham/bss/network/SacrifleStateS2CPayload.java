package dev.thanhkimpham.bss.network;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
public record SacrifleStateS2CPayload(String owned,int equipped) implements CustomPacketPayload {
 public static final Type<SacrifleStateS2CPayload> ID=new Type<>(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"sacrifle_state"));
 public static final StreamCodec<RegistryFriendlyByteBuf,SacrifleStateS2CPayload> CODEC=
  StreamCodec.composite(ByteBufCodecs.STRING_UTF8,SacrifleStateS2CPayload::owned,
   ByteBufCodecs.INT,SacrifleStateS2CPayload::equipped,SacrifleStateS2CPayload::new);
 @Override public Type<? extends CustomPacketPayload> type(){return ID;}
}
