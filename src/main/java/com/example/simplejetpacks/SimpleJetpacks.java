package com.example.simplejetpacks;

import com.example.simplejetpacks.config.JetpackConfig;
import com.example.simplejetpacks.init.ModItems;
import com.example.simplejetpacks.item.JetpackItem;
import com.example.simplejetpacks.mixin.LivingEntityAccessor;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class SimpleJetpacks implements ModInitializer {
    public static final String MOD_ID = "simplejetpacks";

    private static ConfigHolder<JetpackConfig> configHolder;

    /** Returns the live config, picking up any in-game reloads automatically. */
    public static JetpackConfig getConfig() {
        return configHolder.getConfig();
    }

    @Override
    public void onInitialize() {
        configHolder = AutoConfig.register(JetpackConfig.class, GsonConfigSerializer::new);
        ModItems.initialize();

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            // Fetch config once per world tick, not once per player.
            JetpackConfig cfg = getConfig();
            for (ServerPlayerEntity player : world.getPlayers()) {
                tickJetpack(world, player, cfg);
            }
        });
    }

    private static void tickJetpack(ServerWorld world, ServerPlayerEntity player, JetpackConfig cfg) {
        ItemStack chestStack = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!(chestStack.getItem() instanceof JetpackItem)) return;
        if (chestStack.getDamage() >= chestStack.getMaxDamage()) return;
        // Sneak cancels all jetpack thrust so the player can descend quickly
        if (player.isSneaking()) return;

        // Compute position once; reused for sound and particles below.
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();

        boolean jumping = ((LivingEntityAccessor) player).isJumping();
        boolean inAir = !player.isOnGround();

        if (jumping) {
            // Active thrust: push upward, capped at a comfortable ceiling speed
            Vec3d vel = player.getVelocity();
            player.setVelocity(vel.x, Math.min(vel.y + cfg.thrustAccel, cfg.thrustMaxSpeed), vel.z);
            player.velocityModified = true;
            player.fallDistance = 0;

            // Drain durability every 8 ticks (~0.4 s per point, ~13 min total)
            if (player.age % 8 == 0) {
                chestStack.damage(1, player, EquipmentSlot.CHEST);
            }
            // Particles every other tick for a dense flame trail
            if (player.age % 2 == 0) {
                spawnThrustParticles(world, x, y, z);
            }
            // Looping flight sound
            if (player.age % 15 == 0) {
                world.playSound(null, x, y, z,
                        SoundEvents.ITEM_ELYTRA_FLYING, SoundCategory.PLAYERS, 0.5f, 1.2f);
            }
        } else if (inAir) {
            // Hover / slow descent: counteract gravity so the player drifts down gently
            Vec3d vel = player.getVelocity();
            if (vel.y < cfg.hoverThreshold) {
                player.setVelocity(vel.x, Math.max(vel.y + cfg.hoverAccel, cfg.hoverMaxFall), vel.z);
                player.velocityModified = true;
            }
            player.fallDistance = 0;

            // Very light durability cost while hovering (every 40 ticks, ~2 s per point)
            if (player.age % 40 == 0) {
                chestStack.damage(1, player, EquipmentSlot.CHEST);
            }
        }
    }

    private static void spawnThrustParticles(ServerWorld world, double x, double y, double z) {
        // Emit from the lower back area of the player
        world.spawnParticles(ParticleTypes.FLAME,       x, y + 0.4, z, 3, 0.20, 0.08, 0.20, 0.04);
        world.spawnParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.4, z, 2, 0.25, 0.10, 0.25, 0.02);
    }
}
