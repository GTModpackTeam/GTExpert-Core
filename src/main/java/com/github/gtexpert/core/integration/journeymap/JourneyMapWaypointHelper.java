package com.github.gtexpert.core.integration.journeymap;

import java.awt.Color;

import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;

import com.github.gtexpert.core.api.GTEValues;

import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.common.waypoint.Waypoint;
import journeymap.api.v2.common.waypoint.WaypointFactory;

/**
 * JourneyMap 6.x waypoint creation for the prospector scanner.
 * <p>
 * This class references JourneyMap classes directly and must only be loaded after
 * {@link JourneyMapCompat#isModernApiAvailable()} returned {@code true}.
 */
public final class JourneyMapWaypointHelper {

    private JourneyMapWaypointHelper() {}

    public static boolean addProspectorWaypoint(String name, BlockPos pos, int rgb) {
        IClientAPI api = GTExpertJourneyMapPlugin.getApi();
        if (api == null || Minecraft.getMinecraft().world == null) {
            return false;
        }
        int dimension = Minecraft.getMinecraft().world.provider.getDimension();
        Waypoint waypoint = WaypointFactory.createWaypoint(GTEValues.MODID, pos, name, dimension, true);
        waypoint.setColor(new Color(rgb).getRGB());
        api.addWaypoint(GTEValues.MODID, waypoint);
        return true;
    }
}
