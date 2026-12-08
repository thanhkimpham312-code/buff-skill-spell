package dev.thanhkimpham.bss.network;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server-only equipment order, mana and per-spell remaining cooldowns. */
public record SpellStateS2CPayload(String unlocked,String equipped,float mana,float maxMana,
                                   int selected,String cooldowns) implements CustomPacketPayload{
 public static final Type<SpellStateS2CPayload> ID=
     new Type<>(Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"spell_state"));
 public static final StreamCodec<RegistryFriendlyByteBuf,SpellStateS2CPayload> CODEC=
     StreamCodec.composite(
       ByteBufCodecs.STRING_UTF8,SpellStateS2CPayload::unlocked,
       ByteBufCodecs.STRING_UTF8,SpellStateS2CPayload::equipped,
       ByteBufCodecs.FLOAT,SpellStateS2CPayload::mana,
       ByteBufCodecs.FLOAT,SpellStateS2CPayload::maxMana,
       ByteBufCodecs.INT,SpellStateS2CPayload::selected,
       ByteBufCodecs.STRING_UTF8,SpellStateS2CPayload::cooldowns,
       SpellStateS2CPayload::new);
 @Override public Type<? extends CustomPacketPayload> type(){return ID;}
}
