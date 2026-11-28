package pl.visualsy.plus.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import pl.visualsy.plus.core.FloatingText;
import pl.visualsy.plus.core.Module;
import pl.visualsy.plus.core.Setting;
import pl.visualsy.plus.core.Sfx;
import pl.visualsy.plus.core.Tasks;

import java.util.concurrent.ThreadLocalRandom;

public class KillEffect extends Module {
    private final Setting mode = mode("mode", "Effect", 0,
            "Explosion", "Lightning", "Souls", "Fireworks", "Hearts", "Tung Tung Sahur");
    private final Setting players = bool("players", "Players only", false);
    private final Setting sound = bool("sound", "Sound", true);
    private final Setting text = bool("text", "Floating text", true);
    private final Setting size = num("size", "Text size", 1.6, 0.6, 3.0, 0.1);
    private final Setting amount = num("amount", "Particle amount", 30, 5, 100, 5);

    public KillEffect() {
        super("killeffect", "Kill Effect", "Effect when you kill a mob or player.", Category.COMBAT);
        enabled = true;
    }

    private void burst(ParticleEffect fx, Vec3d p, int n, double spread, double up) {
        ClientWorld w = MinecraftClient.getInstance().world;
        if (w == null) return;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        for (int i = 0; i < n; i++) {
            w.addParticle(fx, p.x, p.y, p.z,
                    (r.nextDouble() - 0.5) * spread, r.nextDouble() * up, (r.nextDouble() - 0.5) * spread);
        }
    }

    @Override
    public void onKill(LivingEntity e) {
        if (players.b && !(e instanceof PlayerEntity)) return;
        if (MinecraftClient.getInstance().world == null) return;
        Vec3d p = e.getPos().add(0, e.getHeight() * 0.5, 0);
        int n = (int) amount.n;
        switch (mode.mode) {
            case 0 -> {
                burst(ParticleTypes.EXPLOSION_EMITTER, p, 1, 0, 0);
                burst(ParticleTypes.CLOUD, p, n, 0.8, 0.4);
                if (sound.b) Sfx.play("entity.generic.explode", 1.2f, 0.8f);
                label(p, e, "BOOM", 0xFF7A30);
            }
            case 1 -> {
                burst(ParticleTypes.FLASH, p, 1, 0, 0);
                for (int i = 0; i < 12; i++) burst(ParticleTypes.ELECTRIC_SPARK, p.add(0, i * 0.35, 0), n / 6 + 1, 0.5, 0.2);
                if (sound.b) Sfx.play("entity.lightning_bolt.thunder", 1.0f, 0.7f);
                label(p, e, "ZAP", 0x9ED8FF);
            }
            case 2 -> {
                burst(ParticleTypes.SOUL, p, n, 0.5, 0.4);
                burst(ParticleTypes.SOUL_FIRE_FLAME, p, n / 2, 0.4, 0.3);
                if (sound.b) Sfx.play("entity.allay.death", 1.0f, 0.6f);
                label(p, e, "SOUL", 0x6FE6FF);
            }
            case 3 -> {
                burst(ParticleTypes.FIREWORK, p, n, 0.7, 0.5);
                if (sound.b) Sfx.play("entity.firework_rocket.blast", 1.0f, 1.0f);
                label(p, e, "KILL", 0xFFD54A);
            }
            case 4 -> {
                burst(ParticleTypes.HEART, p, n / 2, 0.8, 0.4);
                if (sound.b) Sfx.play("entity.player.levelup", 1.0f, 1.2f);
                label(p, e, "<3", 0xFF6FA8);
            }
            default -> sahur(p, e.getHeight());
        }
    }

    private void label(Vec3d p, LivingEntity e, String s, int rgb) {
        if (text.b) FloatingText.add(p.add(0, e.getHeight() * 0.5 + 0.3, 0), s, rgb, 1500, (float) size.n, 0.8f, true);
    }

    /** Four beats: TUNG TUNG TUNG SAHUR (drum hits + note particles). */
    private void sahur(Vec3d p, float h) {
        final Vec3d top = p.add(0, h * 0.5 + 0.3, 0);
        final String[] words = {"TUNG", "TUNG", "TUNG", "SAHUR!"};
        for (int i = 0; i < words.length; i++) {
            final int k = i;
            Tasks.later(i * 5, () -> {
                if (text.b) {
                    FloatingText.add(top.add(0, k * 0.4, 0), words[k], k == 3 ? 0xFFD54A : 0xFFFFFF, 1500,
                            (float) size.n * (k == 3 ? 1.5f : 1.0f), 0.5f, true);
                }
                if (sound.b) {
                    Sfx.play(k == 3 ? "block.note_block.bass" : "block.note_block.basedrum", k == 3 ? 0.7f : 1.0f, 1.5f);
                    Sfx.play(k == 3 ? "block.note_block.snare" : "block.wooden_door.close", 1.0f, 1.0f);
                }
                burst(ParticleTypes.NOTE, p, 5, 1.0, 0.3);
            });
        }
    }
}
