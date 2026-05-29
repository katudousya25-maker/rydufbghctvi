package com.example.macircle;

import com.mojang.brigadier.Command;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.List;

@Mod(MaCircleMod.MODID)
public class MaCircleMod {
    public static final String MODID = "macircle";
    private static final double RADIUS = 8.0D;
    private static final double RADIUS_SQ = RADIUS * RADIUS;
    private static final float DAMAGE = 1.0F;

    public MaCircleMod() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        for (ServerLevel level : event.getServer().getAllLevels()) {
            List<ServerPlayer> players = level.players();
            if (players.isEmpty()) continue;

            for (ServerPlayer source : players) {
                if (!source.getTags().contains("ma")) continue;

                Vec3 pos = source.position();

                // Red circle particles
                for (int i = 0; i < 16; i++) {
                    double angle = Math.toRadians(i * 22.5D);
                    double x = pos.x + Math.cos(angle) * RADIUS;
                    double z = pos.z + Math.sin(angle) * RADIUS;
                    level.sendParticles(
                            new DustParticleOptions(new Vector3f(1.0F, 0.0F, 0.0F), 1.0F),
                            x, pos.y + 0.1D, z,
                            1,
                            0.0D, 0.0D, 0.0D,
                            0.0D
                    );
                }

                // Damage players outside the circle
                for (ServerPlayer target : players) {
                    if (target == source) continue;
                    if (target.getTags().contains("ma")) continue;

                    if (target.distanceToSqr(pos) > RADIUS_SQ) {
                        target.hurt(level.damageSources().magic(), DAMAGE);
                    }
                }
            }
        }
    }
}
