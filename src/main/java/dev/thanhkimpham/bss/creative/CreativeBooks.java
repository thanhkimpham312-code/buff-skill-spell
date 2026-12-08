package dev.thanhkimpham.bss.creative;

import dev.thanhkimpham.bss.spell.SpellBooks;
import dev.thanhkimpham.bss.sacrifle.SacrifleSigils;
import dev.thanhkimpham.bss.sacrifle.SacrifleType;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;

/** Show all learned-book item types in Creative > Ingredients and Search. */
public final class CreativeBooks {
    private CreativeBooks(){}
    public static void register(){
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries->{
            for(var item:SpellBooks.all())entries.accept(item);
            for(SacrifleType type:SacrifleType.values())
                entries.accept(SacrifleSigils.book(type));
        });
    }
}
