package dev.thanhkimpham.bss.buff;

/** Order is the stable network index. Never reorder values after a release. */
public enum BuffType {
    MAX_HEALTH("max_health"),
    REGENERATION("regeneration"),
    HEALING_EFFICIENCY("healing_efficiency"),
    ARMOR_BREAK("armor_break"),
    IRON_BODY("iron_body"),
    STRENGTH("strength"),
    ATTACK_SPEED("attack_speed"),
    AGILITY("agility"),
    POISE("poise"),
    FEATHERFALL("featherfall"),
    PRECISION("precision"),
    LIFESTEAL("lifesteal"),
    RESISTANCE("resistance"),
    ENDURANCE("endurance");

    public static final int MAX_LEVEL = 5;
    private final String id;

    BuffType(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return "buff.buff_skill_spell." + id;
    }

    /** XP points, not experience levels. */
    public static int costForNextLevel(int currentLevel) {
        if (currentLevel < 0 || currentLevel >= MAX_LEVEL) return -1;
        return 50 * (currentLevel + 1);
    }
}

