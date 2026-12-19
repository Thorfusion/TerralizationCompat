package com.thorfusion.terralizationcompat.mixin.world;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.thorfusion.terralizationcompat.AquaticSpawns;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Hodgepodge replaces the natural spawner at priority 900. Both implementations
// select a species once per group and test the location of each subsequent member.
@Mixin(value = SpawnerAnimals.class, remap = false, priority = 1000)
public abstract class AquaticSpawnMixin {
    @WrapOperation(method = {"findChunksForSpawning", "func_77192_a"}, at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;spawnRandomCreature(Lnet/minecraft/entity/EnumCreatureType;III)Lnet/minecraft/world/biome/BiomeGenBase$SpawnListEntry;"),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;func_73057_a(Lnet/minecraft/entity/EnumCreatureType;III)Lnet/minecraft/world/biome/BiomeGenBase$SpawnListEntry;")
    }, remap = false, require = 1, allow = 1)
    private SpawnListEntry terralizationcompat$selectSpawn(WorldServer world, EnumCreatureType type,
            int x, int y, int z, Operation<SpawnListEntry> select,
            @Share("aquatic") LocalRef<AquaticSpawns> pass) {
        SpawnListEntry entry = select.call(world, type, x, y, z);
        if (!AquaticSpawns.targets(entry)) return entry;
        if (pass.get() == null) pass.set(new AquaticSpawns(world));
        // The spawner already handles a missing selection before invoking the constructor.
        return pass.get().allow(x, y, z, true) ? entry : null;
    }

    @WrapOperation(method = {"findChunksForSpawning", "func_77192_a"}, at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/SpawnerAnimals;canCreatureTypeSpawnAtLocation(Lnet/minecraft/entity/EnumCreatureType;Lnet/minecraft/world/World;III)Z"),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/SpawnerAnimals;func_77190_a(Lnet/minecraft/entity/EnumCreatureType;Lnet/minecraft/world/World;III)Z")
    }, remap = false, require = 1, allow = 1)
    private boolean terralizationcompat$checkGroupMember(EnumCreatureType type, World world,
            int x, int y, int z, Operation<Boolean> check, @Local SpawnListEntry cached,
            @Share("aquatic") LocalRef<AquaticSpawns> pass) {
        // Before the first selection cached is null. Later attempts can cross the range boundary.
        return check.call(type, world, x, y, z)
                && (!AquaticSpawns.targets(cached) || pass.get().allow(x, y, z, false));
    }

    // Both Forge and Crucible return false if another mod or plugin rejects the spawn.
    @ModifyExpressionValue(method = {"findChunksForSpawning", "func_77192_a"}, at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;func_72838_d(Lnet/minecraft/entity/Entity;)Z"),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;addEntity(Lnet/minecraft/entity/Entity;Lorg/bukkit/event/entity/CreatureSpawnEvent$SpawnReason;)Z")
    }, remap = false, require = 1, allow = 1)
    private boolean terralizationcompat$countSpawn(boolean added, @Local EntityLiving mob,
            @Share("aquatic") LocalRef<AquaticSpawns> pass) {
        if (added && pass.get() != null) pass.get().recordSpawn(mob);
        return added;
    }
}
