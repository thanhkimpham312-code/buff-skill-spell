package dev.thanhkimpham.bss.skill;

/**
 * Stable action IDs for client-to-server packets.
 * Dash, Parry, Backstep, Roll are tapped; Block is held.
 */
public enum SkillAction {
    DASH,
    PARRY,
    BACKSTEP,
    ROLL,
    BLOCK;

    public static SkillAction fromId(int id) {
        SkillAction[] values = values();
        return id >= 0 && id < values.length ? values[id] : null;
    }
}
