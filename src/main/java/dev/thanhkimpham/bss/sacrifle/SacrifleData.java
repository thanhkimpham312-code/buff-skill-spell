package dev.thanhkimpham.bss.sacrifle;
import java.util.Map;
import com.mojang.serialization.Codec;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
/** Persist learned Sacrifles, equipment, and a universal shared cooldown. */
public final class SacrifleData {
 private SacrifleData(){}
 // The original Time Stop attachment ID is preserved for pre-0.6.0 saves.
 public static final AttachmentType<Boolean> OWNED=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"time_stop_owned"),
  b->b.initializer(()->false).persistent(Codec.BOOL).copyOnDeath());
 /** Last successful use of ANY Sacrifle; persistent across logout/death. */
 public static final AttachmentType<Long> GLOBAL_LAST=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"sacrifle_shared_last_cast"),
  b->b.initializer(()->-600L).persistent(Codec.LONG).copyOnDeath());
 public static final AttachmentType<Long> LAST_CAST=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"time_stop_last_cast"),
  b->b.initializer(()->-36000L).persistent(Codec.LONG).copyOnDeath());
 public static final AttachmentType<Map<String,Boolean>> NEW_OWNED=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"other_sacrifles"),
  b->b.persistent(Codec.unboundedMap(Codec.STRING,Codec.BOOL)).copyOnDeath());
 public static final AttachmentType<String> EQUIPPED=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"equipped_sacrifle"),
  b->b.initializer(()->"").persistent(Codec.STRING).copyOnDeath());
 public static final AttachmentType<Long> WORLD_LAST=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"world_splitter_last"),
  b->b.initializer(()->-30000L).persistent(Codec.LONG).copyOnDeath());
 public static final AttachmentType<String> MIRROR_RETURN=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"mirror_realm_return"),
  b->b.initializer(()->"").persistent(Codec.STRING).copyOnDeath());
 public static final AttachmentType<Long> MIRROR_LAST=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"mirror_world_last"),
  b->b.initializer(()->-24000L).persistent(Codec.LONG).copyOnDeath());
 public static final AttachmentType<Long> FATE_LAST=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"fate_reversal_last"),
  b->b.initializer(()->-24000L).persistent(Codec.LONG).copyOnDeath());
 public static final AttachmentType<Long> HOLLOW_LAST=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"hollow_crown_last"),
  b->b.initializer(()->-30000L).persistent(Codec.LONG).copyOnDeath());
 public static final AttachmentType<Long> FATE_HEAL_LOCK=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"fate_no_heal_until"),
  b->b.initializer(()->0L).persistent(Codec.LONG).copyOnDeath());
 public static final AttachmentType<Long> FATE_MANA_LOCK=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"fate_half_mana_until"),
  b->b.initializer(()->0L).persistent(Codec.LONG).copyOnDeath());
 public static final AttachmentType<Long> WORLD_HEAL_LOCK=AttachmentRegistry.create(
  Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID,"splitter_no_heal_until"),
  b->b.initializer(()->0L).persistent(Codec.LONG).copyOnDeath());
}
