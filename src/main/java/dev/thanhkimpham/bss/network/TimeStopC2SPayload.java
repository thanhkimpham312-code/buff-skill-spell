package dev.thanhkimpham.bss.network;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
public record TimeStopC2SPayload() implements CustomPacketPayload {
 public static final Type<TimeStopC2SPayload> ID=new Type<>(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"time_stop"));
 public static final StreamCodec<RegistryFriendlyByteBuf,TimeStopC2SPayload> CODEC=
  StreamCodec.unit(new TimeStopC2SPayload());
 @Override public Type<? extends CustomPacketPayload> type(){return ID;}
}
