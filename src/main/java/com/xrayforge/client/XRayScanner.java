package com.xrayforge.client;

import com.xrayforge.OreType;
import com.xrayforge.XRayConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Читает (только читает) уже загруженные клиентом чанки и собирает список руд для подсветки.
 * Мир и блоки не изменяются.
 */
public final class XRayScanner {
    public record Target(BlockPos pos, float r, float g, float b) {}

    private static final int INTERVAL_TICKS = 20;
    private static final int MAX_TARGETS = 6000;

    private static volatile List<Target> targets = List.of();
    private static volatile boolean active = false;
    private static int cooldown = 0;

    private XRayScanner() {}

    public static List<Target> targets() {
        return targets;
    }

    public static boolean isActive() {
        return active;
    }

    public static void requestRescan() {
        cooldown = 0;
    }

    public static void clear() {
        targets = List.of();
        active = false;
        cooldown = 0;
    }

    public static void tick(Minecraft mc) {
        boolean now = mc.level != null && mc.player != null && XRayState.isActive();
        if (!now) {
            if (active) {
                targets = List.of();
            }
            active = false;
            return;
        }
        if (!active) {
            active = true;
            cooldown = 0;
        }
        if (cooldown-- > 0) return;
        cooldown = INTERVAL_TICKS;
        scan(mc.level, mc.player);
    }

    private static void scan(ClientLevel level, LocalPlayer player) {
        boolean[] on = new boolean[OreType.VALUES.length];
        boolean any = false;
        for (OreType t : OreType.VALUES) {
            on[t.ordinal()] = XRayConfig.isOreEnabled(t);
            any |= on[t.ordinal()];
        }
        if (!any) {
            targets = List.of();
            return;
        }

        int range = XRayConfig.RANGE.get();
        double px = player.getX(), py = player.getY(), pz = player.getZ();
        BlockPos center = player.blockPosition();
        double rangeSq = (double) range * range;

        int minCX = (center.getX() - range) >> 4, maxCX = (center.getX() + range) >> 4;
        int minCZ = (center.getZ() - range) >> 4, maxCZ = (center.getZ() + range) >> 4;
        int minY = Math.max(level.getMinBuildHeight(), center.getY() - range);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, center.getY() + range);

        List<Target> out = new ArrayList<>();
        for (int cx = minCX; cx <= maxCX; cx++) {
            for (int cz = minCZ; cz <= maxCZ; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false);
                if (chunk == null) continue;
                LevelChunkSection[] sections = chunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection sec = sections[i];
                    if (sec == null || sec.hasOnlyAir()) continue;
                    int baseY = level.getSectionYFromSectionIndex(i) << 4;
                    if (baseY + 15 < minY || baseY > maxY) continue;
                    if (!sec.maybeHas(s -> {
                        OreType t = OreType.of(s);
                        return t != null && on[t.ordinal()];
                    })) continue;

                    for (int y = 0; y < 16; y++) {
                        int wy = baseY + y;
                        if (wy < minY || wy > maxY) continue;
                        for (int z = 0; z < 16; z++) {
                            for (int x = 0; x < 16; x++) {
                                OreType t = OreType.of(sec.getBlockState(x, y, z));
                                if (t == null || !on[t.ordinal()]) continue;
                                int wx = (cx << 4) + x, wz = (cz << 4) + z;
                                double dx = wx + 0.5 - px, dy = wy + 0.5 - py, dz = wz + 0.5 - pz;
                                if (dx * dx + dy * dy + dz * dz > rangeSq) continue;
                                int rgb = XRayConfig.color(t);
                                out.add(new Target(new BlockPos(wx, wy, wz),
                                        ((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f));
                            }
                        }
                    }
                }
            }
        }
        if (out.size() > MAX_TARGETS) {
            out.sort(Comparator.comparingDouble(t -> t.pos().distSqr(center)));
            out = new ArrayList<>(out.subList(0, MAX_TARGETS));
        }
        targets = out;
    }
}
