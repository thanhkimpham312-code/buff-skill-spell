package dev.thanhkimpham.bss.buff;

import java.util.Map;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import dev.thanhkimpham.bss.BuffSkillSpellMod;

/** Persistent per-player Buff levels; retained on death. */
public final class BuffData {
    private BuffData() {}

    public static final AttachmentType<Map<String, Integer>> LEVELS = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID, "levels"),
            builder -> builder
                    .persistent(Codec.unboundedMap(Codec.STRING, Codec.INT))
                    .copyOnDeath()
    );
}

