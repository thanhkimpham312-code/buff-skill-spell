package dev.thanhkimpham.bss.spell;
public enum SpellType {
 GRAVITY_SHIFT(28,140), STILL_FRAME(24,180), ECHO(18,90),
 SOUL_LINK(32,240), ZERO_FRICTION(20,160), FALSE_REALITY(25,200),
 IMPOSSIBLE_RAIN(30,240), REWIND(30,200), THE_WAY(0,60),
 DOUBLE_JUMP(12,0), SPACE_STITCH(36,300), TIME_DEBT(24,240),
 MOMENTUM_BANK(24,200), POSITION_SWAP(30,160), DELAYED_IMPACT(25,220),
 FORBIDDEN_LINE(28,220), BERSERKER(0,0), UNDYING_WILL(0,0),
 NO_OUTSIDE(50,360), SHADOW_DEBT(24,180);
 public final int manaCost, cooldownTicks;
 SpellType(int cost,int cooldown){manaCost=cost;cooldownTicks=cooldown;}
 public boolean passive(){return this==BERSERKER||this==UNDYING_WILL;}
 public String key(){return name().toLowerCase(java.util.Locale.ROOT);}
 public String nameKey(){return "spell.buff_skill_spell."+key();}
 public static SpellType fromIndex(int i){return i>=0&&i<values().length?values()[i]:null;}
}
