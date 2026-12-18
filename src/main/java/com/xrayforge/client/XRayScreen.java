package com.xrayforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.xrayforge.OreType;
import com.xrayforge.XRayConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.Map;

public class XRayScreen extends Screen {
    private static final int W = 420, H = 214;
    private static final int[] PRESETS = {
            0x00E5FF, 0xFF2A2A, 0xFFD700, 0x00E64D, 0x2F5BFF, 0xFF8A00,
            0xC040FF, 0xFFFFFF, 0xFF4DA6, 0xA0522D, 0x9E9E9E, 0xD8AF93};

    private final Screen parent;
    private Button masterBtn;
    private final Map<OreType, Button> oreButtons = new EnumMap<>(OreType.class);
    private final Map<OreType, Button> swatchButtons = new EnumMap<>(OreType.class);
    private final Map<OreType, EditBox> hexBoxes = new EnumMap<>(OreType.class);

    public XRayScreen(Screen parent) {
        super(Component.literal("X-Ray Forge"));
        this.parent = parent;
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    private Component masterLabel() {
        boolean on = XRayConfig.ENABLED.get();
        return Component.literal("X-Ray: ").append(Component.literal(on ? "ВКЛЮЧЁН" : "ВЫКЛЮЧЕН")
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    private Component oreLabel(OreType t) {
        boolean on = XRayConfig.isOreEnabled(t);
        return Component.literal(t.title).withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    private static String hex(int rgb) {
        return String.format("%06X", rgb & 0xFFFFFF);
    }

    @Override
    protected void init() {
        int left = left(), top = top();

        masterBtn = addRenderableWidget(new Button(left + 12, top + 34, 192, 20, masterLabel(), b -> {
            XRayState.setEnabled(!XRayConfig.ENABLED.get());
            b.setMessage(masterLabel());
        }));
        addRenderableWidget(new RangeSlider(left + 12 + 192 + 12, top + 34, 192, 20));

        for (OreType t : OreType.VALUES) {
            int i = t.ordinal();
            int x0 = left + 12 + (i % 2) * 204;
            int y = top + 64 + (i / 2) * 26;

            Button toggle = addRenderableWidget(new Button(x0, y, 112, 20, oreLabel(t), b -> {
                XRayConfig.setOreEnabled(t, !XRayConfig.isOreEnabled(t));
                b.setMessage(oreLabel(t));
                XRayScanner.requestRescan();
            }));
            oreButtons.put(t, toggle);

            EditBox box = new EditBox(font, x0 + 136, y, 56, 20, Component.literal("hex"));
            box.setMaxLength(6);
            box.setFilter(s -> s.matches("[0-9a-fA-F]{0,6}"));
            box.setValue(hex(XRayConfig.color(t)));
            box.setResponder(s -> {
                if (s.length() == 6) {
                    try {
                        XRayConfig.setColor(t, Integer.parseInt(s, 16));
                        XRayScanner.requestRescan();
                    } catch (NumberFormatException ignored) {
                    }
                }
            });
            hexBoxes.put(t, addRenderableWidget(box));

            Button swatch = addRenderableWidget(new Button(x0 + 115, y, 18, 20, Component.empty(), b -> {
                int cur = XRayConfig.color(t);
                int idx = -1;
                for (int k = 0; k < PRESETS.length; k++) if (PRESETS[k] == cur) idx = k;
                hexBoxes.get(t).setValue(hex(PRESETS[(idx + 1) % PRESETS.length]));
            }));
            swatchButtons.put(t, swatch);
        }

        addRenderableWidget(new Button(left + W / 2 - 60, top + H - 30, 120, 20,
                Component.literal("Готово"), b -> onClose()));
    }

    @Override
    public void render(PoseStack ps, int mx, int my, float pt) {
        int left = left(), top = top();
        fill(ps, left - 1, top - 1, left + W + 1, top + H + 1, 0xFF3A3F5C);
        fill(ps, left, top, left + W, top + H, 0xF0121420);
        fill(ps, left, top, left + W, top + 26, 0xFF1B1F33);
        fill(ps, left, top + 26, left + W, top + 27, 0xFF5B8CFF);
        drawCenteredString(ps, font, Component.literal("X-Ray Forge").withStyle(ChatFormatting.BOLD),
                left + W / 2, top + 9, 0xFFFFFFFF);

        super.render(ps, mx, my, pt);

        for (OreType t : OreType.VALUES) {
            Button s = swatchButtons.get(t);
            fill(ps, s.x + 3, s.y + 3, s.x + s.getWidth() - 3, s.y + s.getHeight() - 3,
                    0xFF000000 | XRayConfig.color(t));
        }

        String keys = "Клавиши: " + Keys.TOGGLE.getTranslatedKeyMessage().getString() + " — вкл/выкл,  "
                + Keys.MENU.getTranslatedKeyMessage().getString() + " — меню.  Квадрат — смена цвета, справа — HEX";
        drawCenteredString(ps, font, keys, left + W / 2, top + 170, 0xFF8890B0);
        if (!XRayState.isSinglePlayer()) {
            drawCenteredString(ps, font, Component.literal("X-Ray работает только в одиночном мире")
                    .withStyle(ChatFormatting.RED), left + W / 2, top + 182, 0xFFFF5555);
        }
    }

    @Override
    public void removed() {
        XRayConfig.save();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static class RangeSlider extends AbstractSliderButton {
        RangeSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(),
                    (XRayConfig.RANGE.get() - XRayConfig.RANGE_MIN) / (double) (XRayConfig.RANGE_MAX - XRayConfig.RANGE_MIN));
            updateMessage();
        }

        private int range() {
            return XRayConfig.RANGE_MIN + (int) Math.round(value * (XRayConfig.RANGE_MAX - XRayConfig.RANGE_MIN));
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal("Дальность: " + range() + " бл."));
        }

        @Override
        protected void applyValue() {
            XRayConfig.RANGE.set(range());
        }

        @Override
        public void onRelease(double mx, double my) {
            super.onRelease(mx, my);
            XRayConfig.save();
            XRayScanner.requestRescan();
        }
    }
}
