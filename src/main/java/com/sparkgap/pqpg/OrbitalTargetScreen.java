package com.sparkgap.pqpg;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class OrbitalTargetScreen extends AbstractContainerScreen<OrbitalTargetMenu> {
    public OrbitalTargetScreen(OrbitalTargetMenu menu,
                               Inventory inventory,
                               Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        int left = leftPos;
        int top = topPos;

        addRenderableWidget(createButton(left + 18, top + 38, 18, 18, "-", 0));
        addRenderableWidget(createButton(left + 66, top + 38, 18, 18, "+", 1));
        addRenderableWidget(createButton(left + 18, top + 58, 18, 18, "-", 2));
        addRenderableWidget(createButton(left + 66, top + 58, 18, 18, "+", 3));
        addRenderableWidget(createButton(left + 18, top + 78, 18, 18, "-", 4));
        addRenderableWidget(createButton(left + 66, top + 78, 18, 18, "+", 5));

        addRenderableWidget(Button.builder(
                        Component.translatable("button.pqpg.orbital.arm"),
                        button -> sendButton(6))
                .bounds(left + 96, top + 38, 62, 20)
                .build());
        addRenderableWidget(Button.builder(
                        Component.translatable("button.pqpg.orbital.cancel"),
                        button -> sendButton(7))
                .bounds(left + 96, top + 62, 62, 20)
                .build());
    }

    private Button createButton(int x, int y, int width, int height,
                                String text, int buttonId) {
        return Button.builder(Component.literal(text),
                        button -> sendButton(buttonId))
                .bounds(x, y, width, height)
                .build();
    }

    private void sendButton(int buttonId) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(
                    menu.containerId, buttonId);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick,
                            int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos,
                leftPos + imageWidth, topPos + imageHeight,
                0xFF20252A);
        graphics.fill(leftPos + 8, topPos + 8,
                leftPos + imageWidth - 8, topPos + 30,
                0xFF30373D);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 8, 0xFFFFFF, false);
        graphics.drawString(font,
                Component.literal("X " + menu.getTargetX()),
                42, 43, 0xFFFFFF, false);
        graphics.drawString(font,
                Component.literal("Y " + menu.getTargetY()),
                42, 63, 0xFFFFFF, false);
        graphics.drawString(font,
                Component.literal("Z " + menu.getTargetZ()),
                42, 83, 0xFFFFFF, false);

        Component status = menu.isArmed()
                ? Component.translatable(
                        "status.pqpg.orbital.countdown",
                        menu.getCountdown() / 20)
                : Component.translatable("status.pqpg.orbital.ready");
        graphics.drawString(font, status, 96, 86, menu.isArmed()
                ? 0xFF5555 : 0x55FF55, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY,
                       float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
