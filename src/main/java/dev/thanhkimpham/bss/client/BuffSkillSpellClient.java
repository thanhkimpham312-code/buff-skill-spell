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
import dev.thanhkimpham.bss.network.SkillActionC2SPayload;
import dev.thanhkimpham.bss.skill.SkillAction;

public final class BuffSkillSpellClient implements ClientModInitializer {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(BuffSkillSpellMod.MOD_ID, "general"));
    private static final KeyMapping OPEN_BUFF = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.buff_skill_spell.open_buff", InputConstants.Type.KEYSYM,
                    InputConstants.KEY_B, CATEGORY));

    private static final KeyMapping DASH = key("dash", InputConstants.KEY_1);
    private static final KeyMapping PARRY = key("parry", InputConstants.KEY_2);
    private static final KeyMapping BACKSTEP = key("backstep", InputConstants.KEY_3);
    private static final KeyMapping ROLL = key("roll", InputConstants.KEY_4);
    private static final KeyMapping BLOCK = key("block", InputConstants.KEY_5);
    private boolean sentBlockHold = false;
    private int blockHeartbeat = 0;

    private static KeyMapping key(String id, int defaultKey) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.buff_skill_spell." + id, InputConstants.Type.KEYSYM, defaultKey, CATEGORY));
    }

    private static void press(KeyMapping key, SkillAction action) {
        while (key.consumeClick()) {
            ClientPlayNetworking.send(new SkillActionC2SPayload(action.ordinal(), true));
        }
    }

    @Override
    public void onInitializeClient() {
        SpellHudClient.register();
        SacrifleClient.register();
        ClientPlayNetworking.registerGlobalReceiver(BuffStateS2CPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                BuffScreen.acceptState(payload);
                if (context.client().screen instanceof BuffScreen screen) screen.refresh();
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean canUseSkills = client.player != null && client.screen == null
                    && ClientPlayNetworking.canSend(SkillActionC2SPayload.ID);
            if (canUseSkills) {
                press(DASH, SkillAction.DASH);
                press(PARRY, SkillAction.PARRY);
                press(BACKSTEP, SkillAction.BACKSTEP);
                press(ROLL, SkillAction.ROLL);
            }

            boolean isBlocking = canUseSkills && BLOCK.isDown();
            if (isBlocking) blockHeartbeat++;
            else blockHeartbeat = 0;
            if (ClientPlayNetworking.canSend(SkillActionC2SPayload.ID)
                    && (isBlocking != sentBlockHold || (isBlocking && blockHeartbeat >= 6))) {
                ClientPlayNetworking.send(new SkillActionC2SPayload(SkillAction.BLOCK.ordinal(), isBlocking));
                blockHeartbeat = 0;
            }
            sentBlockHold = isBlocking;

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
