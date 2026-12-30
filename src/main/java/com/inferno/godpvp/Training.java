package com.inferno.godpvp;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

/** Information and drills only: nothing here attacks, aims or switches slots. */
final class Training {
    static final class Movement extends Module {
        private double lastX, lastZ, speed;
        Movement() { super("movement", "Speed / Ground / Elytra"); }
        @Override public void tick(Minecraft mc) {
            var p = mc.player;
            double d = Math.hypot(p.getX() - lastX, p.getZ() - lastZ) * 20;
            speed = d > 200 ? 0 : d; // ignore teleports
            lastX = p.getX(); lastZ = p.getZ();
        }
        @Override public int render(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
            var p = mc.player;
            int h = line(g, mc, String.format("Speed %.1f b/s%s", speed, p.isSprinting() ? " SPRINT" : ""), x, y);
            String ground = "none within 64";
            var pos = p.blockPosition();
            for (int i = 0; i <= 64; i++) {
                var state = p.level().getBlockState(pos.below(i));
                if (!state.isAir()) { ground = state.getBlock().getName().getString() + " (" + i + " below)"; break; }
            }
            h += line(g, mc, "Ground " + ground, x, y + h);
            if (p.isFallFlying())
                h += line(g, mc, String.format("Elytra pitch %.0f  vertical %.1f b/s",
                        p.getXRot(), p.getDeltaMovement().y * 20), x, y + h);
            if (p.getMainHandItem().is(Items.MACE))
                h += line(g, mc, String.format("Mace fall %.1f", p.fallDistance), x, y + h);
            return h;
        }
    }

    static final class Combat extends Module {
        private int swings, onTarget, charged, combo, best;
        private long last;
        Combat() { super("combat", "Attack statistics"); }
        void attack(Minecraft mc, int clicks) {
            if (clicks < 1) return; // holding the button is not a new swing
            swings += clicks;
            boolean full = mc.player.getAttackStrengthScale(0f) >= 0.9f;
            if (mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity) {
                onTarget++;
                if (full) {
                    charged++;
                    long now = System.currentTimeMillis();
                    combo = now - last < 3000 ? combo + 1 : 1;
                    best = Math.max(best, combo);
                    last = now;
                } else combo = 0;
            } else combo = 0;
        }
        @Override public int render(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
            if (System.currentTimeMillis() - last >= 3000) combo = 0;
            line(g, mc, "On target " + onTarget + "/" + swings + "  charged " + charged, x, y);
            line(g, mc, "Combo " + combo + "  best " + best, x, y + 10);
            return 20;
        }
    }

    static final class SwitchDrill extends Module {
        private int target = -1, score;
        private long start, lastMs, bestMs;
        SwitchDrill() { super("drill", "Weapon switch drill"); enabled = false; }
        @Override public void reset() { target = -1; }
        private void next(int current) {
            target = (current + 1 + ThreadLocalRandom.current().nextInt(8)) % 9;
            start = System.currentTimeMillis();
        }
        @Override public void tick(Minecraft mc) {
            int slot = mc.player.getInventory().getSelectedSlot();
            if (target < 0) next(slot);
            else if (slot == target) {
                lastMs = System.currentTimeMillis() - start;
                bestMs = bestMs == 0 ? lastMs : Math.min(bestMs, lastMs);
                score++;
                next(slot);
            }
        }
        @Override public int render(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
            if (target < 0) return 0;
            line(g, mc, "SWITCH TO SLOT " + (target + 1), x, y);
            line(g, mc, "Score " + score + "  last " + lastMs + " ms  best " + bestMs + " ms", x, y + 10);
            return 20;
        }
    }

    static final class Crosshair extends Module {
        Crosshair() { super("crosshair", "Centre dot"); enabled = false; }
        @Override public int render(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
            int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
            g.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFF3040);
            return 0;
        }
    }
}
