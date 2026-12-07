package dev.thanhkimpham.bss.sacrifle;
import com.mojang.serialization.Codec;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
public final class SacrifleData {
 private SacrifleData(){}
 public static final AttachmentType<Boolean> OWNED=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"time_stop_owned"),
  b->b.initializer(()->false).persistent(Codec.BOOL).copyOnDeath());
 public static final AttachmentType<Long> LAST_CAST=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"time_stop_last_cast"),
  b->b.initializer(()->-36000L).persistent(Codec.LONG).copyOnDeath());
}
