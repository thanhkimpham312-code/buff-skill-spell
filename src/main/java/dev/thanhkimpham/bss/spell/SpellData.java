package dev.thanhkimpham.bss.spell;
import java.util.List;
import java.util.Map;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
public final class SpellData {
 private SpellData(){}
 public static final AttachmentType<Map<String,Boolean>> UNLOCKED=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"learned_spells"),
  b->b.persistent(Codec.unboundedMap(Codec.STRING,Codec.BOOL)).copyOnDeath());
 public static final AttachmentType<List<String>> EQUIPPED=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"equipped_spells"),
  b->b.initializer(List::of).persistent(Codec.STRING.listOf()).copyOnDeath());
 public static final AttachmentType<Float> MANA=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"mana"),
  b->b.initializer(()->100f).persistent(Codec.FLOAT).copyOnDeath());
 public static final AttachmentType<Long> UNDYING_LAST=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"undying_last"),
  b->b.initializer(()->-18000L).persistent(Codec.LONG).copyOnDeath());
}
