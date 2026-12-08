package dev.thanhkimpham.bss.mixin;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.item.component.ResolvableProfile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
/** Use vanilla 1.21.11 Mannequin with the caster's actual player skin. */
@Mixin(Mannequin.class)
public interface MannequinProfileInvoker {
 @Invoker("setProfile")
 void bss$setProfile(ResolvableProfile profile);
 @Invoker("setHideDescription")
 void bss$hideDescription(boolean hidden);
}
