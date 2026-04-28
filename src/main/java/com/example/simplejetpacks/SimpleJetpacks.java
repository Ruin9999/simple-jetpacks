package com.example.simplejetpacks;

import com.example.simplejetpacks.init.ModItems;
import com.example.simplejetpacks.item.JetpackItem;
import com.example.simplejetpacks.mixin.LivingEntityAccessor;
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

    // Thrust physics
    private static final double THRUST_ACCEL      = 0.10; // upward acceleration per tick while holding jump
    private static final double THRUST_MAX_SPEED   = 0.60; // terminal upward velocity
    private static final double HOVER_ACCEL        = 0.06; // upward nudge per tick to slow descent
    private static final double HOVER_MAX_FALL     = -0.15; // slowest the hover mode lets you fall
    private static final double HOVER_THRESHOLD    = -0.10; // start counteracting gravity below this Y velocity

    @Override
    public void onInitialize() {
        ModItems.initialize();

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (ServerPlayerEntity player : world.getPlayers()) {
                tickJetpack(world, player);
            }
        });
    }

    private static void tickJetpack(ServerWorld world, ServerPlayerEntity player) {
        ItemStack chestStack = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!(chestStack.getItem() instanceof JetpackItem)) return;
        if (chestStack.getDamage() >= chestStack.getMaxDamage()) return;
        // Sneak cancels all jetpack thrust so the player can descend quickly
        if (player.isSneaking()) return;

        boolean jumping = ((LivingEntityAccessor) player).isJumping();
        boolean inAir = !player.isOnGround();

        if (jumping) {
            // Active thrust: push upward, capped at a comfortable ceiling speed
            Vec3d vel = player.getVelocity();
            player.setVelocity(vel.x, Math.min(vel.y + THRUST_ACCEL, THRUST_MAX_SPEED), vel.z);
            player.velocityModified = true;
            player.fallDistance = 0;

            // Drain durability every 8 ticks (~0.4 s per point, ~13 min total)
            if (player.age % 8 == 0) {
                chestStack.damage(1, player, EquipmentSlot.CHEST);
            }
            // Particles every other tick for a dense flame trail
            if (player.age % 2 == 0) {
                spawnThrustParticles(world, player);
            }
            // Looping flight sound
            if (player.age % 15 == 0) {
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ITEM_ELYTRA_FLYING, SoundCategory.PLAYERS, 0.5f, 1.2f);
            }
        } else if (inAir) {
            // Hover / slow descent: counteract gravity so the player drifts down gently
            Vec3d vel = player.getVelocity();
            if (vel.y < HOVER_THRESHOLD) {
                player.setVelocity(vel.x, Math.max(vel.y + HOVER_ACCEL, HOVER_MAX_FALL), vel.z);
                player.velocityModified = true;
            }
            player.fallDistance = 0;

            // Very light durability cost while hovering (every 40 ticks, ~2 s per point)
            if (player.age % 40 == 0) {
                chestStack.damage(1, player, EquipmentSlot.CHEST);
            }
        }
    }

    private static void spawnThrustParticles(ServerWorld world, ServerPlayerEntity player) {
        double x = player.getX();
        // Emit from the lower back area of the player
        double y = player.getY() + 0.4;
        double z = player.getZ();

        // Flame particles — spread slightly around the exhaust area
        world.spawnParticles(ParticleTypes.FLAME, x, y, z, 3, 0.20, 0.08, 0.20, 0.04);
        // Smoke for volume and visual weight
        world.spawnParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 2, 0.25, 0.10, 0.25, 0.02);
    }
}
