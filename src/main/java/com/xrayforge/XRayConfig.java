package com.xrayforge;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.EnumMap;
import java.util.Map;

/** Настройки, сохраняемые в config/xrayforge-client.toml. */
public final class XRayConfig {
    public static final int RANGE_MIN = 8;
    public static final int RANGE_MAX = 96;

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.IntValue RANGE;
    private static final Map<OreType, ForgeConfigSpec.BooleanValue> ORE_ENABLED = new EnumMap<>(OreType.class);
    private static final Map<OreType, ForgeConfigSpec.IntValue> ORE_COLOR = new EnumMap<>(OreType.class);

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("general");
        ENABLED = b.comment("X-Ray включён (работает только в одиночном мире)").define("enabled", false);
        RANGE = b.comment("Дальность отображения в блоках").defineInRange("range", 32, RANGE_MIN, RANGE_MAX);
        b.pop();
        for (OreType t : OreType.VALUES) {
            b.push(t.id());
            ORE_ENABLED.put(t, b.define("enabled", true));
            ORE_COLOR.put(t, b.comment("Цвет подсветки RGB (0..16777215)").defineInRange("color", t.defaultColor, 0, 0xFFFFFF));
            b.pop();
        }
        SPEC = b.build();
    }

    private XRayConfig() {}

    public static boolean isOreEnabled(OreType t) {
        return ORE_ENABLED.get(t).get();
    }

    public static void setOreEnabled(OreType t, boolean v) {
        ORE_ENABLED.get(t).set(v);
    }

    public static int color(OreType t) {
        return ORE_COLOR.get(t).get();
    }

    public static void setColor(OreType t, int rgb) {
        ORE_COLOR.get(t).set(rgb & 0xFFFFFF);
    }

    public static void save() {
        ENABLED.save();
    }
}
