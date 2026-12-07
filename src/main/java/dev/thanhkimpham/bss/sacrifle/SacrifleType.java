package dev.thanhkimpham.bss.sacrifle;
/** Stable ordinal IDs. Five approved Sacrifiles; append only. */
public enum SacrifleType {
 TIME_STOP("time_stop"),
 WORLD_SPLITTER("world_splitter"),
 MIRROR_WORLD("mirror_world"),
 FATE_REVERSAL("fate_reversal"),
 HOLLOW_CROWN("hollow_crown");
 private final String id;
 SacrifleType(String id){this.id=id;}
 public String key(){return id;}
 public String title(){return "sacrifle.buff_skill_spell."+id+".name";}
 public static SacrifleType fromIndex(int n){
  return n>=0&&n<values().length?values()[n]:null;
 }
}
