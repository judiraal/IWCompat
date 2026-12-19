package com.judiraal.iwcompat.compat;

import static net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE;

import com.github.alexthe666.alexsmobs.entity.AMEntityRegistry;
import com.github.alexthe666.alexsmobs.entity.EntityBlueJay;
import com.github.alexthe666.alexsmobs.entity.EntityCapuchinMonkey;
import com.github.alexthe666.alexsmobs.entity.EntityPotoo;
import com.github.alexthe666.alexsmobs.entity.EntitySpectre;
import com.github.alexthe666.alexsmobs.entity.EntitySugarGlider;
import com.github.alexthe666.alexsmobs.entity.EntityToucan;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

/** Fill the seven gaps in 1.22.17. Alex's Mobs still owns biome selection, group sizes and spawn rolls. */
@EventBusSubscriber(modid = "iwcompat")
public final class AlexsMobsSpawnPlacements {
    private AlexsMobsSpawnPlacements() {
    }

    @SubscribeEvent
    public static void register(RegisterSpawnPlacementsEvent event) {
        var mod = ModList.get().getModContainerById("alexsmobs");
        if (mod.isEmpty() || !"1.22.17".equals(mod.get().getModInfo().getVersion().toString())) return;

        // The native helper also checks footing and headroom. Include leaves in the worldgen heightmap.
        SpawnPlacementType canopy = AMEntityRegistry::createLeavesSpawnPlacement;
        var surface = Heightmap.Types.MOTION_BLOCKING;
        event.register(AMEntityRegistry.CAPUCHIN_MONKEY.get(), canopy, surface, EntityCapuchinMonkey::canCapuchinSpawn, REPLACE);
        event.register(AMEntityRegistry.BLUE_JAY.get(), canopy, surface, EntityBlueJay::checkBlueJaySpawnRules, REPLACE);
        event.register(AMEntityRegistry.POTOO.get(), canopy, surface, EntityPotoo::canPotooSpawn, REPLACE);
        event.register(AMEntityRegistry.SUGAR_GLIDER.get(), canopy, surface, EntitySugarGlider::canSugarGliderSpawn, REPLACE);
        event.register(AMEntityRegistry.TOUCAN.get(), canopy, surface, EntityToucan::canToucanSpawn, REPLACE);

        // Both End mobs fly. Preserve the unregistered defaults, including Cosmic Cod's own initial positioning.
        event.register(AMEntityRegistry.SPECTRE.get(), SpawnPlacementTypes.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EntitySpectre::canSpectreSpawn, REPLACE);
        event.register(AMEntityRegistry.COSMIC_COD.get(), SpawnPlacementTypes.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) -> true, REPLACE);
    }
}
