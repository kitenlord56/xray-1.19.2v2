package com.xrayforge.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xrayforge.XRayMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = XRayMod.MODID, value = Dist.CLIENT)
public final class XRayRenderer {
    private XRayRenderer() {}

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        if (!XRayScanner.isActive()) return;
        List<XRayScanner.Target> list = XRayScanner.targets();
        if (list.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        PoseStack ps = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(XRayRenderTypes.LINES);

        float fogStart = RenderSystem.getShaderFogStart();
        float fogEnd = RenderSystem.getShaderFogEnd();
        RenderSystem.setShaderFogStart(1.0E8F);
        RenderSystem.setShaderFogEnd(2.0E8F);

        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        final double e = 0.003D;
        for (XRayScanner.Target t : list) {
            double x = t.pos().getX(), y = t.pos().getY(), z = t.pos().getZ();
            LevelRenderer.renderLineBox(ps, vc, x - e, y - e, z - e, x + 1 + e, y + 1 + e, z + 1 + e,
                    t.r(), t.g(), t.b(), 1.0F);
        }
        ps.popPose();
        buffers.endBatch(XRayRenderTypes.LINES);

        RenderSystem.setShaderFogStart(fogStart);
        RenderSystem.setShaderFogEnd(fogEnd);
    }
}
