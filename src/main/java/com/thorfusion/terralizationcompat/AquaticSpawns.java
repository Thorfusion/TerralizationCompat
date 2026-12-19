package com.thorfusion.terralizationcompat;

import com.thorfusion.terralizationcompat.core.CompatSettings;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;

/** One natural spawn pass in one dimension. No player or world references survive the pass. */
public final class AquaticSpawns {
    private static final String GROUP_TAG = "TerralizationCompatAquaticGroup";
    private static final boolean SHORT_RANGE = readArchaicFixSetting();

    private final WorldServer world;
    private final double rangeSq;
    private final int maxGroups = CompatSettings.get().aquaticMaxGroups;
    private final int groupSize = CompatSettings.get().aquaticGroupSize;
    private Area[] areas;
    private String group;
    private int members;

    public AquaticSpawns(WorldServer world) {
        this.world = world;
        boolean reduced = SHORT_RANGE && world.func_73046_m().getConfigurationManager().getViewDistance() < 10;
        double range = reduced ? 96.0D : 128.0D;
        rangeSq = range * range;
    }

    public static boolean targets(SpawnListEntry entry) {
        return entry != null && entry.entityClass != null && targets(entry.entityClass);
    }

    private static boolean targets(Class<?> type) {
        // Other water mobs may be persistent or use a custom despawn rule.
        return type == EntitySquid.class || type.getName().equals("am2.entities.EntityWaterElemental");
    }

    public boolean allow(int x, int y, int z, boolean first) {
        if (first) {
            group = null;
            members = 0;
        }
        if (maxGroups > 0 && members >= groupSize) return false;

        // Match setLocationAndAngles and the strict > comparison in despawnEntity.
        double sx = x + 0.5F;
        double sz = z + 0.5F;
        EntityPlayer nearest = world.getClosestPlayer(sx, y, sz, -1.0D);
        if (nearest == null) return true;
        if (nearest.getDistanceSq(sx, y, sz) > rangeSq) return false;
        if (maxGroups == 0) return true;

        // At altitude no candidate reaches this point. Otherwise scan loaded entities only
        // once per pass, even when the spawner makes thousands of attempts over an ocean.
        if (areas == null) countExisting();
        for (Area area : areas) {
            if (area.player.getDistanceSq(sx, y, sz) <= rangeSq && !area.hasRoom(group)) return false;
        }
        return true;
    }

    public void recordSpawn(EntityLiving mob) {
        if (areas == null || !targets(mob.getClass())) return;
        // Reuse the first successful member's UUID so a partial group remains one group
        // across ticks and chunk reloads. Never mark pre-existing or manually spawned mobs.
        if (group == null) group = mob.getUniqueID().toString();
        mob.getEntityData().setString(GROUP_TAG, group);
        members++;
        count(mob, group);
    }

    private void countExisting() {
        areas = new Area[world.playerEntities.size()];
        for (int i = 0; i < areas.length; i++) {
            areas[i] = new Area((EntityPlayer) world.playerEntities.get(i));
        }
        for (Object obj : world.loadedEntityList) {
            if (!targets(obj.getClass())) continue;
            Entity mob = (Entity) obj;
            if (!mob.isDead) count(mob, mob.getEntityData().getString(GROUP_TAG));
        }
    }

    private void count(Entity mob, String id) {
        for (Area area : areas) {
            if (area.player.getDistanceSq(mob.posX, mob.posY, mob.posZ) <= rangeSq) {
                if (id.isEmpty()) area.untagged++;
                else area.groups.add(id);
                area.total++;
            }
        }
    }

    private final class Area {
        final EntityPlayer player;
        final Set<String> groups = new HashSet<>();
        int untagged;
        int total;

        Area(EntityPlayer player) {
            this.player = player;
        }

        boolean hasRoom(String id) {
            // Pool mobs without a known group into full groups and a partial remainder.
            if (total >= (long) maxGroups * groupSize) return false;
            return groups.contains(id) || groups.size() + untagged / groupSize < maxGroups;
        }
    }

    // Read once on first natural spawn, after optional mods have loaded their configs.
    private static boolean readArchaicFixSetting() {
        try {
            return Class.forName("org.embeddedt.archaicfix.config.ArchaicConfig")
                    .getField("fixMobSpawnsAtLowRenderDist").getBoolean(null);
        } catch (ReflectiveOperationException | LinkageError | SecurityException e) {
            return false;
        }
    }
}
