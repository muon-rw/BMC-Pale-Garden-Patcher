package dev.muon.bmcpalegardenpatcher;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Mod(BMCPaleGardenPatcher.MODID)
public class BMCPaleGardenPatcher {
    public static final String MODID = "bmcpalegardenpatcher";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    private static final Map<String, Map<String, String>> NAMESPACE_REMAPS = new HashMap<>();
    public static final Set<String> ACTIVE_NAMESPACES;

    static {
        LoadingModList modList = LoadingModList.get();

        // BIOMES WE'VE GONE (typo fix - skyrise_vale→skyris_vale applied in 2.5.0)
        if (isModLoadedWithMinVersion(modList, "biomeswevegone", "2.5.0")) {
            Map<String, String> bwgRemap = new HashMap<>();
            bwgRemap.put("biomeswevegone:skyrise_vale", "biomeswevegone:skyris_vale");

            NAMESPACE_REMAPS.put("biomeswevegone", bwgRemap);
            String bwgVersion = modList.getModFileById("biomeswevegone").getMods().get(0).getVersion().toString();
            LOGGER.info("Loaded biomeswevegone remapping (fixing skyrise_vale typo), detected version {}", bwgVersion);
        }

        // WETLAND WHIMSY 1.x → 2.0 (only if wetland_whimsy >= 2.0.0 is loaded)
        // Migrates old world/datapack refs to new names per 2.0 changelog
        if (isModLoadedWithMinVersion(modList, "wetland_whimsy", "2.0.0")) {
            Map<String, String> wwRemap = new HashMap<>();

            // Limestone → Lemonstone
            wwRemap.put("wetland_whimsy:limestone", "wetland_whimsy:lemonstone");
            wwRemap.put("wetland_whimsy:polished_limestone", "wetland_whimsy:polished_lemonstone");
            wwRemap.put("wetland_whimsy:limestone_bricks", "wetland_whimsy:lemonstone_bricks");
            wwRemap.put("wetland_whimsy:limestone_stairs", "wetland_whimsy:lemonstone_stairs");
            wwRemap.put("wetland_whimsy:polished_limestone_stairs", "wetland_whimsy:polished_lemonstone_stairs");
            wwRemap.put("wetland_whimsy:limestone_brick_stairs", "wetland_whimsy:lemonstone_brick_stairs");
            wwRemap.put("wetland_whimsy:limestone_slab", "wetland_whimsy:lemonstone_slab");
            wwRemap.put("wetland_whimsy:polished_limestone_slab", "wetland_whimsy:polished_lemonstone_slab");
            wwRemap.put("wetland_whimsy:limestone_brick_slab", "wetland_whimsy:lemonstone_brick_slab");
            wwRemap.put("wetland_whimsy:limestone_wall", "wetland_whimsy:lemonstone_wall");
            wwRemap.put("wetland_whimsy:polished_limestone_wall", "wetland_whimsy:polished_lemonstone_wall");
            wwRemap.put("wetland_whimsy:limestone_brick_wall", "wetland_whimsy:lemonstone_brick_wall");
            wwRemap.put("wetland_whimsy:limestone_pillar", "wetland_whimsy:lemonstone_pillar");
            wwRemap.put("wetland_whimsy:limestone_brazier", "wetland_whimsy:lemonstone_brazier");
            wwRemap.put("wetland_whimsy:limestone_blob_swamp", "wetland_whimsy:lemonstone_blob_swamp");
            wwRemap.put("wetland_whimsy:limestone_blob_marsh", "wetland_whimsy:lemonstone_blob_marsh");

            // Blemish → Filth
            wwRemap.put("wetland_whimsy:blemish", "wetland_whimsy:filth");
            wwRemap.put("wetland_whimsy:blemish_spawn_egg", "wetland_whimsy:filth_spawn_egg");
            wwRemap.put("wetland_whimsy:blemish_rod", "wetland_whimsy:filth_rod");

            // Bloodcap Mushrooms → Fellcap Mushrooms
            wwRemap.put("wetland_whimsy:bloodcap_mushroom", "wetland_whimsy:fellcap_mushroom");
            wwRemap.put("wetland_whimsy:bloodcap_mushroom_block", "wetland_whimsy:fellcap_mushroom_block");
            wwRemap.put("wetland_whimsy:potted_bloodcap_mushroom", "wetland_whimsy:potted_fellcap_mushroom");
            wwRemap.put("wetland_whimsy:bloodcap_spores", "wetland_whimsy:fellcap_spores");
            wwRemap.put("wetland_whimsy:bloodcap_surface", "wetland_whimsy:fellcap_surface");
            wwRemap.put("wetland_whimsy:bloodcap_immune", "wetland_whimsy:fellcap_immune");
            wwRemap.put("wetland_whimsy:bloodcap_patch", "wetland_whimsy:fellcap_patch");
            wwRemap.put("wetland_whimsy:bloodcap_patch_surface", "wetland_whimsy:fellcap_patch_surface");
            wwRemap.put("wetland_whimsy:huge_bloodcap_mushroom", "wetland_whimsy:huge_fellcap_mushroom");

            // Music Disc (consistent with vanilla music_disc_<name> format)
            wwRemap.put("wetland_whimsy:disc", "wetland_whimsy:music_disc_nuke_the_swamps");

            // Swamp Spider → Infected Spider
            wwRemap.put("wetland_whimsy:swamp_spider", "wetland_whimsy:infected_spider");
            wwRemap.put("wetland_whimsy:swamp_spider_spawn_egg", "wetland_whimsy:infected_spider_spawn_egg");
            wwRemap.put("wetland_whimsy:swamp_spider_sheared", "wetland_whimsy:infected_spider_sheared");
            wwRemap.put("wetland_whimsy:swamp_spider_shearing", "wetland_whimsy:infected_spider_shearing");

            NAMESPACE_REMAPS.put("wetland_whimsy", wwRemap);
            String wwVersion = modList.getModFileById("wetland_whimsy").getMods().get(0).getVersion().toString();
            LOGGER.info("Loaded wetland_whimsy remapping (1.x → 2.0 migration), detected version {}", wwVersion);
        }

        // Store active namespaces as unmodifiable set for fast lookup
        ACTIVE_NAMESPACES = Set.copyOf(NAMESPACE_REMAPS.keySet());
    }

    public BMCPaleGardenPatcher() {
        LOGGER.info("BMC Pale Garden Patcher initialized with {} active namespace(s)", ACTIVE_NAMESPACES.size());
    }

    /**
     * Returns true if the mod is loaded and its version is >= minVersion.
     * Uses LoadingModList (available at static init) for early mod-load phase.
     */
    private static boolean isModLoadedWithMinVersion(LoadingModList modList, String modId, String minVersion) {
        IModFileInfo fileInfo = modList.getModFileById(modId);
        if (fileInfo == null || fileInfo.getMods().isEmpty()) return false;
        IModInfo modInfo = fileInfo.getMods().get(0);
        ArtifactVersion version = modInfo.getVersion();
        ArtifactVersion min = new DefaultArtifactVersion(minVersion);
        return version.compareTo(min) >= 0;
    }

    public static String remapIdentifier(String id) {
        int colonIndex = id.indexOf(':');
        if (colonIndex == -1) return id;

        String namespace = id.substring(0, colonIndex);

        // Fast set lookup - O(1) vs multiple equals() checks
        if (!ACTIVE_NAMESPACES.contains(namespace)) {
            return id;
        }

        // Get the appropriate map and return remapped value or original
        Map<String, String> remapTable = NAMESPACE_REMAPS.get(namespace);
        return remapTable.getOrDefault(id, id);
    }
}
