package dev.mitowlock.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mitowlock.MitowLock;
import dev.mitowlock.goal.GoalBlock;
import dev.mitowlock.score.ScoreEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.io.DataInputStream;
import java.io.IOException;

@Mod.EventBusSubscriber(modid=MitowLock.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class ScoreRenderer implements BlockEntityRenderer<ScoreEntity> {
    private static ResourceLocation id(String path){return ResourceLocation.tryBuild(MitowLock.MOD_ID,path);}
    private static final ResourceLocation CASE=id("textures/block/scoreboard.png"),
            GLASS=id("textures/scenery/score_screen.png"), DIGITS=id("textures/scenery/score_digits.png");
    private GoalRenderer.Mesh model;

    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event){
        event.registerBlockEntityRenderer(MitowLock.SCORE_ENTITY.get(),ctx->new ScoreRenderer());
    }
    @Override public int getViewDistance(){return 160;}
    @Override public void render(ScoreEntity board,float partial,PoseStack stack,MultiBufferSource buffers,int light,int overlay){
        if(model==null){
            try(var in=new DataInputStream(Minecraft.getInstance().getResourceManager().open(id("models/block/scoreboard.mesh")))){
                model=new GoalRenderer.Mesh(in);
            }catch(IOException ex){throw new IllegalStateException("Could not load stadium scoreboard",ex);}
        }
        stack.pushPose();
        stack.translate(.5,0,.5);
        stack.mulPose(Axis.YP.rotationDegrees(-board.getBlockState().getValue(GoalBlock.DEPTH).toYRot()));
        stack.translate(-.5,0,0);
        model.emit(stack.last(),buffers,light,overlay,null,CASE,GLASS);
        var out=buffers.getBuffer(RenderType.entityTranslucentEmissive(DIGITS));
        // Fit the wider score once. Both sides share a baseline, height
        // and type width, including mixed scores such as 2 - 13.
        float width=Math.min(4.9f,4.02f/Math.max(span(board.left()),span(board.right())));
        number(stack.last(),out,board.left(),1,width);
        number(stack.last(),out,board.right(),-1,width);
        glyph(stack.last(),out,10,0,3.12f,2.28f,2.28f);
        stack.popPose();
    }

    private static final float GAP=.079f;
    private static float advance(int digit){
        return (digit==1?104:digit==0?156:150)/256f;
    }
    private static float span(int value){
        float total=-GAP;
        do{
            total+=advance(value%10)+GAP;
            value/=10;
        }while(value>0);
        return total;
    }
    // Local +X is the viewer's left. Draw from units to hundreds.
    private static void number(PoseStack.Pose p,VertexConsumer out,int value,int side,float width){
        float edge=side*3.245f-span(value)*width*.5f;
        do{
            int digit=value%10;
            float ink=advance(digit)*width;
            glyph(p,out,digit,edge+ink*.5f,3.375f,width,4.95f);
            edge+=ink+GAP*width;
            value/=10;
        }while(value>0);
    }
    private static void glyph(PoseStack.Pose p,VertexConsumer out,int digit,float x,float y,float w,float h){
        float u=digit%4*.25f,v=digit/4/3f,r=w*.5f,t=h*.5f;
        vertex(p,out,x+r,y+t,u,v);
        vertex(p,out,x-r,y+t,u+.25f,v);
        vertex(p,out,x-r,y-t,u+.25f,v+1/3f);
        vertex(p,out,x+r,y-t,u,v+1/3f);
    }
    private static void vertex(PoseStack.Pose p,VertexConsumer out,float x,float y,float u,float v){
        out.vertex(p.pose(),x,y,.009f).color(255,255,255,255).uv(u,v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(p.normal(),0,0,-1).endVertex();
    }
}
