package dev.pebble;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.Random;

/**
 * Draws glowing orbs that circle the player using vanilla particles.
 * Particles are used on purpose: they need no custom shaders or render code,
 * so they behave the same on desktop and on Zalith's mobile renderers.
 */
public final class OrbSpawner {
    private static final Random RNG = new Random();

    private OrbSpawner() {}

    public static void tick(MinecraftClient client) {
        PebbleConfig cfg = PebbleConfig.get();
        ClientWorld world = client.world;
        ClientPlayerEntity player = client.player;
        if (!cfg.orbsEnabled || world == null || player == null || client.isPaused()) return;

        long t = world.getTime();
        int n = cfg.orbCount;
        double base = t * 0.06 * cfg.speed;

        for (int i = 0; i < n; i++) {
            double a = base + i * (Math.PI * 2.0 / n);
            double x = player.getX() + Math.cos(a) * cfg.radius;
            double z = player.getZ() + Math.sin(a) * cfg.radius;
            double y = player.getY() + player.getHeight() * 0.62
                    + Math.sin(t * 0.08 + i * 1.7) * 0.15
                    + Math.sin(a * 2.0) * 0.2;

            int rgb = pickColor(cfg, t, i, n);

            if (cfg.styleIndex == 0) {
                // "Ball": a tight cluster of soft dust particles that reads as one glowing orb
                ParticleEffect ball = new DustParticleEffect(rgb, 1.8f);
                for (int k = 0; k < 3; k++) {
                    world.addParticleClient(ball,
                            x + jitter(0.04), y + jitter(0.04), z + jitter(0.04),
                            0.0, 0.0, 0.0);
                }
            } else {
                // "Sparkle": little stars that trail behind each orb
                world.addParticleClient(ParticleTypes.END_ROD, x, y, z, 0.0, 0.0, 0.0);
            }
        }
    }

    private static int pickColor(PebbleConfig cfg, long t, int i, int n) {
        if (cfg.colorIndex == PebbleConfig.COLORS.length - 1) {
            // Rainbow: each orb gets its own hue and they all slowly cycle
            float hue = (float) (((t * 0.01) + (double) i / n) % 1.0);
            return hsvToRgb(hue, 0.65f, 1.0f);
        }
        return PebbleConfig.COLORS[cfg.colorIndex];
    }

    // Plain HSV -> RGB so we don't depend on java.awt (missing on some Android Java runtimes)
    private static int hsvToRgb(float h, float s, float v) {
        float r = 0, g = 0, b = 0;
        int sector = (int) (h * 6.0f);
        float f = h * 6.0f - sector;
        float p = v * (1 - s), q = v * (1 - f * s), u = v * (1 - (1 - f) * s);
        switch (sector % 6) {
            case 0 -> { r = v; g = u; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = u; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = u; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    private static double jitter(double amount) {
        return (RNG.nextDouble() - 0.5) * 2.0 * amount;
    }
}
