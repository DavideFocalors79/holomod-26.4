package com.example.examplemod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class KfpGeneratorScreen extends AbstractContainerScreen<KfpGeneratorMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(HoloMod.MODID, "textures/gui/container/kfp_generator.png");

    public KfpGeneratorScreen(KfpGeneratorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
        titleLabelX = 8;
        titleLabelY = 6;
        inventoryLabelY = 72;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, leftPos, topPos, 0.0F, 0.0F,
                imageWidth, imageHeight, 256, 256);

        int meterHeight = Mth.ceil(menu.getEnergy() / (float) KfpGeneratorBlockEntity.CAPACITY * 50);
        if (meterHeight > 0) {
            graphics.fillGradient(leftPos + 15, topPos + 65 - meterHeight, leftPos + 27, topPos + 65,
                    0xFFFFB13B, 0xFFB61E2E);
        }
        if (menu.isActive()) {
            graphics.fill(leftPos + 79, topPos + 19, leftPos + 97, topPos + 23, 0xFFFFC04A);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        super.extractLabels(graphics);
        graphics.text(font, Component.literal(menu.getEnergy() + " FE"),
                34, 58, 0xFFFFFFFF, false);
    }
}
