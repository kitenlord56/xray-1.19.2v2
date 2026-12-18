package com.xrayforge.client;

import com.xrayforge.XRayConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

/** Общая логика включения X-Ray и проверка «только одиночный мир». */
public final class XRayState {
    private XRayState() {}

    public static boolean isSinglePlayer() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.player != null && mc.getSingleplayerServer() != null;
    }

    public static boolean isActive() {
        return XRayConfig.ENABLED.get() && isSinglePlayer();
    }

    public static void toggle() {
        setEnabled(!XRayConfig.ENABLED.get());
    }

    public static void setEnabled(boolean value) {
        Minecraft mc = Minecraft.getInstance();
        if (value && !isSinglePlayer()) {
            if (mc.player != null) {
                mc.player.displayClientMessage(
                        Component.literal("X-Ray работает только в одиночном мире").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        XRayConfig.ENABLED.set(value);
        XRayConfig.save();
        XRayScanner.requestRescan();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("X-Ray: ")
                    .append(Component.literal(value ? "ВКЛ" : "ВЫКЛ")
                            .withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED)), true);
        }
    }
}
