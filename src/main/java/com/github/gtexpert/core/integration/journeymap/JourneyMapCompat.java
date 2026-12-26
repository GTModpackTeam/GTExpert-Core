package com.github.gtexpert.core.integration.journeymap;

import net.minecraft.util.math.BlockPos;

import com.github.gtexpert.core.api.util.Mods;

/**
 * Guards access to JourneyMap's modern API so that no JourneyMap classes are loaded
 * when JourneyMap is absent or still uses the legacy 5.x API.
 */
public final class JourneyMapCompat {

    private static final String MODERN_API_CLASS = "journeymap.api.v2.common.waypoint.WaypointFactory";

    private static Boolean modernApiAvailable;

    private JourneyMapCompat() {}

    /**
     * @return {@code true} if JourneyMap is loaded and provides the 6.x waypoint API.
     */
    public static boolean isModernApiAvailable() {
        if (modernApiAvailable == null) {
            modernApiAvailable = Mods.JourneyMap.isModLoaded() && hasModernApi();
        }
        return modernApiAvailable;
    }

    private static boolean hasModernApi() {
        try {
            Class.forName(MODERN_API_CLASS, false, JourneyMapCompat.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    /**
     * Creates a waypoint through the JourneyMap 6.x API.
     *
     * @return whether the waypoint was added.
     */
    public static boolean addProspectorWaypoint(String name, BlockPos pos, int rgb) {
        return JourneyMapWaypointHelper.addProspectorWaypoint(name, pos, rgb);
    }
}
