package com.inferno.godpvp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public abstract class Module {
    public final String id, name;
    public boolean enabled = true;
    public String error;

    protected Module(String id, String name) { this.id = id; this.name = name; }

    public void tick(Minecraft mc) {}
    /** Clears half-finished state when toggled. */
    public void reset() {}
    /** Draws at (x, y) and returns the height used. */
    public int render(GuiGraphicsExtractor g, Minecraft mc, int x, int y) { return 0; }

    protected int line(GuiGraphicsExtractor g, Minecraft mc, String s, int x, int y) {
        g.text(mc.font, s, x, y, 0xFFE0B0FF, true);
        return 10;
    }
}
