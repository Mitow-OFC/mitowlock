package dev.mitowlock.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.ArrayList;
import static org.lwjgl.opengl.GL33C.*;

/** Capture only the depth changed by BBS's own model renderer, including skinned OBJ meshes.
 * Both copies stay on the GPU. The same one-pixel outline pass handles players and models. */
final class BbsMask {
    private static final ArrayList<BbsMask> pool = new ArrayList<>();
    private static final BufferBuilder quad=new BufferBuilder(256);
    private static int count;
    private static BbsMask writing;
    private int before, after, capacityX,capacityY, x,y,w,h,buffer;
    private BbsFlows.Actor actor;

    static void reset(){
        writing=null;
        int used=count;
        count=0;
        for(int i=0;i<used;i++)pool.get(i).actor=null;
        if(pool.size()>used){
            BbsMask m=pool.remove(pool.size()-1);
            glDeleteTextures(m.before);
            glDeleteTextures(m.after);
        }
    }

    static boolean pending(){return count!=0;}

    static void begin(BbsFlows.Actor actor, PoseStack stack){
        writing=null;
        var scene=Minecraft.getInstance().getMainRenderTarget();
        if(glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING)==0||glGetInteger(GL_SAMPLES)>1)return;
        Matrix4f m=new Matrix4f(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix()).mul(stack.last().pose());
        float l=1,r=-1,b=1,t=-1;
        for(int i=0;i<8;i++){
            Vector4f p=m.transform(new Vector4f((i&1)==0?-1.3f:1.3f,(i&2)==0?-.45f:2.7f,(i&4)==0?-1.3f:1.3f,1));
            if (p.w<=.01f){l=b=-1;r=t=1;break;}
            l=Math.min(l,p.x/p.w); r=Math.max(r,p.x/p.w);
            b=Math.min(b,p.y/p.w); t=Math.max(t,p.y/p.w);
        }
        int x=Mth.clamp((int)((l+1)*scene.width*.5)-2,0,scene.width);
        int y=Mth.clamp((int)((b+1)*scene.height*.5)-2,0,scene.height);
        int w=Mth.clamp((int)((r+1)*scene.width*.5)+3,0,scene.width)-x;
        int h=Mth.clamp((int)((t+1)*scene.height*.5)+3,0,scene.height)-y;
        if(w<=0||h<=0)return;
        if(count==pool.size())pool.add(new BbsMask());
        BbsMask mask=pool.get(count);
        mask.x=x; mask.y=y; mask.w=w; mask.h=h;
        mask.buffer=glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING);
        mask.copy(true);
        writing=mask;
    }

    static void end(BbsFlows.Actor actor){
        BbsMask mask=writing;
        writing=null;
        if(mask==null||glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING)!=mask.buffer)return;
        mask.copy(false);
        mask.actor=actor;
        count++;
    }

    private void copy(boolean first) {
        int prev=glGetInteger(GL_TEXTURE_BINDING_2D);
        int read=glGetInteger(GL_READ_FRAMEBUFFER_BINDING);
        glBindFramebuffer(GL_READ_FRAMEBUFFER,buffer);
        try {
            if(w>capacityX || h>capacityY){
                capacityX=(w+63)&~63;
                capacityY=(h+63)&~63;
                if(before==0){before=glGenTextures();after=glGenTextures();}
                allocate(before);
                allocate(after);
            }
            glBindTexture(GL_TEXTURE_2D,first?before:after);
            glCopyTexSubImage2D(GL_TEXTURE_2D,0,0,0,x,y,w,h);
        } finally {
            glBindTexture(GL_TEXTURE_2D,prev);
            glBindFramebuffer(GL_READ_FRAMEBUFFER,read);
        }
    }

    private void allocate(int id){
        glBindTexture(GL_TEXTURE_2D,id);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);
        glTexImage2D(GL_TEXTURE_2D,0,GL_DEPTH_COMPONENT32F,capacityX,capacityY,0,GL_DEPTH_COMPONENT,GL_FLOAT,0L);
    }

    static void draw(){
        if(count==0)return;
        var scene=Minecraft.getInstance().getMainRenderTarget();
        int previous=RenderSystem.getShaderTexture(1);
        try {
            ShaderInstance shader=FlowShaders.bbsMask();
            RenderSystem.setShader(FlowShaders::bbsMask);
            for(int i=0;i<count;i++){
                BbsMask m=pool.get(i);
                int color=m.actor.flow.outlineColor();
                float alpha=FlowAuraRenderer.distanceFade(m.actor.pos.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()));
                shader.safeGetUniform("Corner").set((float)m.x,(float)m.y);
                shader.safeGetUniform("Ink").set((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,alpha*m.actor.opacity);
                RenderSystem.setShaderTexture(0,m.before);
                RenderSystem.setShaderTexture(1,m.after);
                float l=2f*m.x/scene.width-1,r=2f*(m.x+m.w)/scene.width-1;
                float b=2f*m.y/scene.height-1,t=2f*(m.y+m.h)/scene.height-1;
                quad.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION);
                quad.vertex(l,b,0).endVertex();quad.vertex(r,b,0).endVertex();
                quad.vertex(r,t,0).endVertex();quad.vertex(l,t,0).endVertex();
                BufferUploader.drawWithShader(quad.end());
            }
        } finally {RenderSystem.setShaderTexture(1,previous);}
    }
}
