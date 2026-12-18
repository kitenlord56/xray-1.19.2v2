package com.xrayforge;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Поддерживаемые руды. Определяются по тегам Forge + явному списку ванильных блоков. */
public enum OreType {
    DIAMOND("Алмазы", Tags.Blocks.ORES_DIAMOND, 0x00E5FF,
            Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE),
    IRON("Железо", Tags.Blocks.ORES_IRON, 0xD8AF93,
            Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE),
    GOLD("Золото", Tags.Blocks.ORES_GOLD, 0xFFD700,
            Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.NETHER_GOLD_ORE),
    COAL("Уголь", Tags.Blocks.ORES_COAL, 0x9E9E9E,
            Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE),
    REDSTONE("Редстоун", Tags.Blocks.ORES_REDSTONE, 0xFF2A2A,
            Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE),
    LAPIS("Лазурит", Tags.Blocks.ORES_LAPIS, 0x2F5BFF,
            Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE),
    EMERALD("Изумруды", Tags.Blocks.ORES_EMERALD, 0x00E64D,
            Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE),
    ANCIENT_DEBRIS("Древние обломки", Tags.Blocks.ORES_NETHERITE_SCRAP, 0xFF8A00,
            Blocks.ANCIENT_DEBRIS);

    public static final OreType[] VALUES = values();

    private static final Map<Block, OreType> CACHE = new HashMap<>();
    private static final Set<Block> NOT_ORE = new HashSet<>();

    public final String title;
    public final int defaultColor;
    private final TagKey<Block> tag;
    private final Block[] extra;

    OreType(String title, TagKey<Block> tag, int defaultColor, Block... extra) {
        this.title = title;
        this.tag = tag;
        this.defaultColor = defaultColor;
        this.extra = extra;
    }

    public String id() {
        return name().toLowerCase();
    }

    /** Возвращает тип руды для состояния блока или null. Результат кешируется по блоку. */
    public static OreType of(BlockState state) {
        Block block = state.getBlock();
        OreType cached = CACHE.get(block);
        if (cached != null) return cached;
        if (NOT_ORE.contains(block)) return null;
        OreType found = compute(state);
        if (found == null) NOT_ORE.add(block); else CACHE.put(block, found);
        return found;
    }

    private static OreType compute(BlockState state) {
        for (OreType t : VALUES) {
            if (state.is(t.tag)) return t;
            for (Block b : t.extra) {
                if (state.is(b)) return t;
            }
        }
        return null;
    }

    /** Теги могут измениться при перезагрузке датапаков / смене мира. */
    public static void clearCache() {
        CACHE.clear();
        NOT_ORE.clear();
    }
}
