package dev.thanhkimpham.bss.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import dev.thanhkimpham.bss.BuffSkillSpellMod;
import dev.thanhkimpham.bss.network.BuffStateS2CPayload;
import dev.thanhkimpham.bss.network.UpgradeBuffC2SPayload;

public final class BuffSkillSpellClient implements ClientModInitializer {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID, "general"));
    private static final KeyMapping OPEN_BUFF = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.buff_skill_spell.open_buff", InputConstants.Type.KEYSYM,
                    InputConstants.KEY_B, CATEGORY));

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(BuffStateS2CPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                BuffScreen.acceptState(payload);
                if (context.client().screen instanceof BuffScreen screen) screen.refresh();
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_BUFF.consumeClick()) {
                if (client.player != null && client.screen == null
                        && ClientPlayNetworking.canSend(UpgradeBuffC2SPayload.ID)) {
                    client.setScreen(new BuffScreen());
                    ClientPlayNetworking.send(new UpgradeBuffC2SPayload(-1));
                }
            }
        });
    }
}

