package dev.mitowlock.client.vfx;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import dev.mitowlock.MitowLock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL30;
import java.io.IOException;

@Mod.EventBusSubscriber(modid=MitowLock.MOD_ID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ImpactFlash {
    private static TextureTarget copy;
    private static ShaderInstance program;
    private static final BufferBuilder triangle=new BufferBuilder(64);
    @SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException{
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.tryBuild(MitowLock.MOD_ID,"impact"),DefaultVertexFormat.POSITION),s->program=s);
    }
    static void apply(float strength){
        if(program==null)return;
        var target=Minecraft.getInstance().getMainRenderTarget();
        int w=target.width,h=target.height;
        if(copy==null)copy=new TextureTarget(w,h,false,Minecraft.ON_OSX);
        if(copy.width!=w||copy.height!=h)copy.resize(w,h,Minecraft.ON_OSX);
        var previous=RenderSystem.getShader();
        int old=RenderSystem.getShaderTexture(0);
        try{
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,target.frameBufferId);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,copy.frameBufferId);
            GL30.glBlitFramebuffer(0,0,w,h,0,0,w,h,GL30.GL_COLOR_BUFFER_BIT,GL30.GL_NEAREST);
            target.bindWrite(false);
            RenderSystem.setShader(()->program);
            RenderSystem.setShaderTexture(0,copy.getColorTextureId());
            program.safeGetUniform("Strength").set(strength);
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            triangle.begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.POSITION);
            triangle.vertex(-1,-1,0).endVertex();triangle.vertex(3,-1,0).endVertex();triangle.vertex(-1,3,0).endVertex();
            BufferUploader.drawWithShader(triangle.end());
        }finally{
            target.bindWrite(false);
            RenderSystem.setShaderTexture(0,old);
            RenderSystem.setShader(()->previous);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    }
}
