package dev.thanhkimpham.bss.spell;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
public final class SpellBookItem extends Item {
 private final SpellType spell;
 public SpellBookItem(SpellType type,Properties properties){super(properties);spell=type;}
 @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
  if(level.isClientSide())return InteractionResult.SUCCESS;
  if(!(player instanceof ServerPlayer server))return InteractionResult.PASS;
  if(!ManaManager.unlock(server,spell)){
   server.displayClientMessage(Component.translatable("spell.buff_skill_spell.already_known",
    Component.translatable(spell.nameKey())),true);return InteractionResult.FAIL;
  }
  ItemStack held=player.getItemInHand(hand);
  if(!player.isCreative())held.shrink(1);
  server.displayClientMessage(Component.translatable("spell.buff_skill_spell.learned",
   Component.translatable(spell.nameKey())),false);
  return InteractionResult.SUCCESS;
 }
}
