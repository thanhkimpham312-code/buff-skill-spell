package dev.thanhkimpham.bss;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric entrypoint. Gameplay systems are not yet implemented.
 * See docs/approved-design.md for the approved design.
 */
public final class BuffSkillSpellMod implements ModInitializer {
    public static final String MOD_ID = "buff_skill_spell";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Buff, Skill and Spell: project initialized (no gameplay systems enabled yet).");
    }
}
