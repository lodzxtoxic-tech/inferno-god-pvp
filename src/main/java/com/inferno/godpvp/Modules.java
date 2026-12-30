package com.inferno.godpvp;

import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

final class Modules {
    static final Cps CPS = new Cps();
    static final Training.Combat COMBAT = new Training.Combat();
    static final List<Module> ALL = List.of(new Info(), CPS, new Cooldown(), new Armor(), new Mlg(),
        new Training.Movement(), COMBAT, new Training.SwitchDrill(), new Training.Crosshair());

    static final class Info extends Module {
        Info() { super("info", "FPS / XYZ / Direction"); }
        @Override public int render(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
            var p = mc.player;
            line(g, mc, "FPS " + mc.getFps(), x, y);
            line(g, mc, String.format("XYZ %.1f %.1f %.1f", p.getX(), p.getY(), p.getZ()), x, y + 10);
            line(g, mc, "Facing " + p.getDirection().getName(), x, y + 20);
            return 30;
        }
    }

    static final class Cps extends Module {
        private final ArrayDeque<Long> clicks = new ArrayDeque<>();
        Cps() { super("cps", "CPS counter"); }
        void add(int n) {
            long now = System.currentTimeMillis();
            for (int i = 0; i < n; i++) clicks.add(now);
            trim();
        }
        private void trim() {
            long cut = System.currentTimeMillis() - 1000;
            while (!clicks.isEmpty() && clicks.peek() < cut) clicks.poll();
        }
        @Override public int render(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
            trim();
            return line(g, mc, "CPS " + clicks.size(), x, y);
        }
    }

    static final class Cooldown extends Module {
        Cooldown() { super("cooldown", "Attack cooldown bar"); }
        @Override public int render(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
            float s = mc.player.getAttackStrengthScale(0f);
            g.fill(x, y + 1, x + 60, y + 5, 0xAA222222);
            g.fill(x, y + 1, x + (int) (60 * s), y + 5, s >= 1f ? 0xFFFF3040 : 0xFF9040FF);
            return 8;
        }
    }

    static final class Armor extends Module {
        private static final EquipmentSlot[] SLOTS =
            {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        Armor() { super("armor", "Armor durability"); }
        @Override public int render(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
            int h = 0;
            for (EquipmentSlot slot : SLOTS) {
                ItemStack s = mc.player.getItemBySlot(slot);
                if (s.isEmpty() || !s.isDamageableItem()) continue;
                h += line(g, mc, slot.getName() + " " + (s.getMaxDamage() - s.getDamageValue())
                        + "/" + s.getMaxDamage(), x, y + h);
            }
            return h;
        }
    }

    /** Observes falls only. Never places blocks or presses keys. */
    static final class Mlg extends Module {
        private LocalPlayer owner;
        private double lastY, startY, best, current;
        private float startHealth;
        private boolean falling;
        private int wait, wins, fails;
        Mlg() { super("mlg", "MLG fall trainer"); }

        @Override public void reset() { owner = null; falling = false; wait = 0; }

        @Override public void tick(Minecraft mc) {
            LocalPlayer p = mc.player;
            if (p != owner) { // respawn, rejoin or dimension change
                if (owner != null && (falling || wait > 0) && !owner.isAlive()) fails++;
                owner = p; falling = false; wait = 0; lastY = p.getY();
                return;
            }
            double y = p.getY();
            if (p.getAbilities().flying || p.isFallFlying()) {
                falling = false; wait = 0;
            } else if (y < lastY - 0.1) {
                if (!falling) { falling = true; wait = 0; startY = lastY; startHealth = p.getHealth(); }
                current = startY - y;
            } else if (falling) {
                falling = false;
                if (current > 4) wait = 10; // damage arrives a few ticks after landing
            } else if (wait > 0 && --wait == 0) {
                if (p.isAlive() && p.getHealth() >= startHealth) { wins++; best = Math.max(best, current); }
                else fails++;
            }
            lastY = y;
        }

        @Override public int render(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
            line(g, mc, String.format("Fall %.1f  Best clutch %.1f", falling ? current : 0, best), x, y);
            line(g, mc, "Clutches " + wins + "  Failed " + fails, x, y + 10);
            return 20;
        }
    }
}
