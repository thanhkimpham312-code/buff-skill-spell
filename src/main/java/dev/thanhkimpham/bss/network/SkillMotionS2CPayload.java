package dev.thanhkimpham.bss.network;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
public record SkillMotionS2CPayload(int entityId,int action,boolean active)
    implements CustomPacketPayload {
 public static final Type<SkillMotionS2CPayload> ID=new Type<>(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"skill_motion"));
 public static final StreamCodec<RegistryFriendlyByteBuf,SkillMotionS2CPayload> CODEC=
  StreamCodec.composite(ByteBufCodecs.INT,SkillMotionS2CPayload::entityId,
   ByteBufCodecs.INT,SkillMotionS2CPayload::action,
   ByteBufCodecs.BOOL,SkillMotionS2CPayload::active,SkillMotionS2CPayload::new);
 @Override public Type<? extends CustomPacketPayload> type(){return ID;}
}
