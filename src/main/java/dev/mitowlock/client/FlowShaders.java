package dev.mitowlock.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.mitowlock.MitowLock;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = MitowLock.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FlowShaders {
    private static ShaderInstance body;
    private static ShaderInstance glow;
    private static ShaderInstance singularityGlow;
    private static ShaderInstance composite;
    private static ShaderInstance skinMask;
    private static ShaderInstance outline;
    private static ShaderInstance bbsMask;

    static ShaderInstance bbsMask() { return bbsMask; }

    private FlowShaders() {
    }

    @SubscribeEvent
    public static void register(RegisterShadersEvent event) throws IOException {
        var provider = event.getResourceProvider();
        event.registerShader(new ShaderInstance(provider, ResourceLocation.tryBuild(MitowLock.MOD_ID, "flow_body"),
                DefaultVertexFormat.POSITION_COLOR_TEX), shader -> body = shader);
        event.registerShader(new ShaderInstance(provider, ResourceLocation.tryBuild(MitowLock.MOD_ID, "flow_glow"),
                DefaultVertexFormat.POSITION_COLOR_TEX), shader -> glow = shader);
        event.registerShader(new ShaderInstance(provider, ResourceLocation.tryBuild(MitowLock.MOD_ID, "singularity_glow"),
                DefaultVertexFormat.POSITION_COLOR_TEX), shader -> singularityGlow = shader);
        event.registerShader(new ShaderInstance(provider, ResourceLocation.tryBuild(MitowLock.MOD_ID, "flow_composite"),
                DefaultVertexFormat.POSITION), shader -> composite = shader);
        event.registerShader(new ShaderInstance(provider, ResourceLocation.tryBuild(MitowLock.MOD_ID, "skin_mask"),
                DefaultVertexFormat.NEW_ENTITY), shader -> skinMask = shader);
        event.registerShader(new ShaderInstance(provider, ResourceLocation.tryBuild(MitowLock.MOD_ID, "flow_outline"),
                DefaultVertexFormat.POSITION), shader -> outline = shader);
        event.registerShader(new ShaderInstance(provider, ResourceLocation.tryBuild(MitowLock.MOD_ID, "bbs_mask"),
                DefaultVertexFormat.POSITION), shader -> bbsMask = shader);
    }

    static ShaderInstance body() {
        return body;
    }

    static ShaderInstance glow() {
        return glow;
    }

    static ShaderInstance singularityGlow() {
        return singularityGlow;
    }

    static ShaderInstance skinMask() {
        return skinMask;
    }

    static ShaderInstance outline() {
        return outline;
    }

    static ShaderInstance composite() {
        return composite;
    }
}
