package com.github.gtexpert.core.mixins.gregtech;

import java.util.List;

import net.minecraft.util.math.BlockPos;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import gregtech.common.terminal.app.prospector.widget.WidgetProspectingMap;

import com.github.gtexpert.core.integration.journeymap.JourneyMapCompat;

/**
 * Client-only mixin to fix the prospector scanner's JourneyMap waypoint support.
 * <p>
 * GregTech 2.8.10 uses the JourneyMap 5.x API ({@code journeymap.client.model.Waypoint} and
 * {@code journeymap.client.waypoint.WaypointStore}), which was removed in JourneyMap 6.x and
 * causes a crash when a waypoint is created. This mixin replaces that code path with the
 * JourneyMap 6.x API when it is available, and leaves the original code untouched otherwise.
 */
@Mixin(value = WidgetProspectingMap.class, remap = false)
public class WidgetProspectingMapMixin {

    @Shadow
    @Final
    private List<String> hoveredNames;

    @Shadow
    private int color;

    @Inject(method = "addJourneymapWaypoint", at = @At("HEAD"), cancellable = true)
    private void gtexpert$addJourneymapWaypoint(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!JourneyMapCompat.isModernApiAvailable()) {
            return;
        }
        // Same as WidgetProspectingMap#createVeinName: strip the [] around the list
        String names = hoveredNames.toString();
        String name = names.substring(1, names.length() - 1);
        cir.setReturnValue(JourneyMapCompat.addProspectorWaypoint(name, pos, color));
        cir.cancel();
    }
}
