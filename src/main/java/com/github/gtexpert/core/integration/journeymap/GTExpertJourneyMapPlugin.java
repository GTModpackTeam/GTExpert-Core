package com.github.gtexpert.core.integration.journeymap;

import com.github.gtexpert.core.api.GTEValues;

import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.client.IClientPlugin;
import journeymap.api.v2.common.JourneyMapPlugin;

/**
 * JourneyMap client plugin, used to obtain the {@link IClientAPI} instance.
 */
@JourneyMapPlugin(apiVersion = "2.0.0")
public class GTExpertJourneyMapPlugin implements IClientPlugin {

    private static IClientAPI api;

    @Override
    public void initialize(IClientAPI jmClientApi) {
        api = jmClientApi;
    }

    @Override
    public String getModId() {
        return GTEValues.MODID;
    }

    static IClientAPI getApi() {
        return api;
    }
}
