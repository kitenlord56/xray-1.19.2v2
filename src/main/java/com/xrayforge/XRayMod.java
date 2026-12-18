package com.xrayforge;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(XRayMod.MODID)
public class XRayMod {
    public static final String MODID = "xrayforge";

    public XRayMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, XRayConfig.SPEC, "xrayforge-client.toml");
    }
}
