package dev.thanhkimpham.bss.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import dev.thanhkimpham.bss.buff.BuffType;
import dev.thanhkimpham.bss.network.BuffStateS2CPayload;
import dev.thanhkimpham.bss.network.UpgradeBuffC2SPayload;

public final class BuffScreen extends Screen {
    private static final int PAGE_SIZE = 5;
    private static final int[] LEVELS = new int[BuffType.values().length];
    private static int availableXp;
    private int page;

    public BuffScreen() {
        super(Component.translatable("gui.buff_skill_spell.title"));
    }

    public static void acceptState(BuffStateS2CPayload data) {
        String[] parts = data.levels().split(",");
        if (parts.length != LEVELS.length) return;
        try {
            for (int i = 0; i < parts.length; i++) {
                LEVELS[i] = Math.clamp(Integer.parseInt(parts[i]), 0, BuffType.MAX_LEVEL);
            }
            availableXp = Math.max(0, data.xp());
        } catch (NumberFormatException ignored) {
            // Ignore invalid sync; retain last known displayed state.
        }
    }

    public void refresh() {
        clearWidgets();
        init();
    }

    @Override
    protected void init() {
        int left = width / 2 - 158;
        int top = height / 2 - 106;
        BuffType[] values = BuffType.values();
        int start = page * PAGE_SIZE;

        for (int i = 0; i < PAGE_SIZE && start + i < values.length; i++) {
            int index = start + i;
            BuffType type = values[index];
            int level = LEVELS[index];
            int cost = BuffType.costForNextLevel(level);
            String caption = cost < 0 ? "MAX" : cost + " XP";
            Button button = Button.builder(Component.literal(caption), b -> {
                        ClientPlayNetworking.send(new UpgradeBuffC2SPayload(index));
                    })
                    .bounds(left + 218, top + 42 + i * 27, 96, 20)
                    .build();
            button.active = cost > 0 && availableXp >= cost;
            addRenderableWidget(button);
        }

        int pages = (values.length + PAGE_SIZE - 1) / PAGE_SIZE;
        Button previous = Button.builder(Component.literal("<"), b -> {
            page--;
            refresh();
        }).bounds(left + 98, top + 183, 32, 20).build();
        previous.active = page > 0;
        addRenderableWidget(previous);

        Button next = Button.builder(Component.literal(">"), b -> {
            page++;
            refresh();
        }).bounds(left + 184, top + 183, 32, 20).build();
        next.active = page < pages - 1;
        addRenderableWidget(next);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        int left = width / 2 - 158;
        int top = height / 2 - 106;
        graphics.drawCenteredString(font, title, width / 2, top + 6, 0xFFFFFF);
        graphics.drawString(font, Component.translatable("gui.buff_skill_spell.xp", availableXp),
                left + 7, top + 25, 0xFFFF55);
        BuffType[] values = BuffType.values();
        for (int i = 0; i < PAGE_SIZE && page * PAGE_SIZE + i < values.length; i++) {
            int index = page * PAGE_SIZE + i;
            graphics.drawString(font, Component.translatable(values[index].translationKey()),
                    left + 7, top + 48 + i * 27, 0xFFFFFF);
            graphics.drawString(font, (LEVELS[index] + "/" + BuffType.MAX_LEVEL),
                    left + 170, top + 48 + i * 27, 0xAAAAAA);
        }
        graphics.drawCenteredString(font, (page + 1) + "/" + ((values.length + PAGE_SIZE - 1) / PAGE_SIZE),
                width / 2, top + 189, 0xFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

