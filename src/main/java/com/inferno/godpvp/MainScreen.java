package com.inferno.godpvp;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MainScreen extends Screen {
    MainScreen() { super(Component.literal("INFERNO GOD PvP")); }

    @Override protected void init() {
        int i = 0;
        for (Module m : Modules.ALL) {
            addRenderableWidget(Button.builder(label(m), b -> {
                m.enabled = !m.enabled;
                m.error = null;
                m.reset();
                b.setMessage(label(m));
                InfernoGodPvP.save();
            }).bounds(width / 2 - 154 + (i % 2) * 158, 40 + (i / 2) * 24, 150, 20).build());
            i++;
        }
    }

    private static Component label(Module m) {
        String state = m.error != null ? "ERROR: " + m.error : m.enabled ? "ON" : "OFF";
        return Component.literal(m.name + ": " + state);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(width / 2 - 162, 12, width / 2 + 162, 166, 0xE0101014);
        g.fill(width / 2 - 162, 12, width / 2 + 162, 14, 0xFFB0203A);
        g.centeredText(font, title, width / 2, 22, 0xFFC060FF);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override public boolean isPauseScreen() { return false; }
}
