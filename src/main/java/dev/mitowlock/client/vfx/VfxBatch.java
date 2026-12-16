package dev.mitowlock.client.vfx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import dev.mitowlock.MitowLock;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.List;

/** One atlas and a single draw for all visible instances. World depth is read-only. */
public final class VfxBatch {
    private static final ResourceLocation ATLAS=ResourceLocation.tryBuild(MitowLock.MOD_ID,"textures/vfx/direct_shot.png");
    private record Draw(Matrix4f pose, Effects.Effect effect,Effects.Frame frame){}
    private static final List<Draw> queue=new ArrayList<>();
    private static final VfxBatch batch=new VfxBatch();
    private final BufferBuilder out=new BufferBuilder(65536);
    private final Matrix4f mv=new Matrix4f();
    private final Vector3f a=new Vector3f(), b=new Vector3f();
    private float scale,opacity,gain,brightness;
    private int tint;
    private boolean emitted;
    private float flash;
    static void enqueue(Matrix4f pose,Effects.Effect effect,Effects.Frame frame){
        queue.add(new Draw(pose,effect,frame));
    }
    public static void clear(){queue.clear();}
    public static void world(Matrix4f view, Vec3 camera){
        if(queue.isEmpty())return;
        batch.flash=0;
        try{
            for(var draw:queue){
                var m=draw.pose;
                batch.mv.set(m).setTranslation((float)(m.m30()-camera.x),(float)(m.m31()-camera.y),(float)(m.m32()-camera.z));
                view.mul(batch.mv,batch.mv);
                batch.draw(draw.effect,draw.frame);
            }
            batch.flush();
            if(batch.flash!=0)ImpactFlash.apply(batch.flash);
        }finally{queue.clear();}
    }
    static void preview(Matrix4f pose,Effects.Effect effect,Effects.Frame frame){
        batch.mv.set(pose);
        batch.draw(effect,frame);
        batch.flush();
    }
    void flash(float sign){
        if(mv.m32()<0 && Math.abs(mv.m30())<-mv.m32()*1.35f && Math.abs(mv.m31())<-mv.m32()*.95f)
            flash=sign*Math.min(1f,opacity*gain);
    }
    private void draw(Effects.Effect effect, Effects.Frame frame){
        opacity=frame.alpha()*((frame.color()>>>24)/255f);
        gain=frame.strength();
        brightness=Mth.sqrt(gain);
        tint=frame.color();
        scale=mv.getScale(a).length()*.5773503f;
        effect.draw(this,frame);
    }
    private void flush(){
        if(!emitted)return;
        emitted=false;
        var shader=RenderSystem.getShader();
        int old=RenderSystem.getShaderTexture(0);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.enableDepthTest();
        try{
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0,ATLAS);
            BufferUploader.drawWithShader(out.end());
        }finally{
            RenderSystem.setShaderTexture(0,old);
            RenderSystem.setShader(()->shader);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }
    void sprite(int tile,float x,float y,float z,float w,float h,float angle,int rgb,float alpha){
        mv.transformPosition(x,y,z,a);
        float co=Mth.cos(angle)*scale*.5f,si=Mth.sin(angle)*scale*.5f;
        quad(tile,a.x,a.y,a.z,w*co,w*si,0,-h*si,h*co,0,rgb,alpha);
    }
    void beam(int tile,float x,float y,float z,float xx,float yy,float zz,float thickness,int rgb,float alpha){
        mv.transformPosition(x,y,z,a);
        mv.transformPosition(xx,yy,zz,b);
        float dx=(b.x-a.x)*.5f,dy=(b.y-a.y)*.5f,dz=(b.z-a.z)*.5f;
        float inv=.5f*thickness*scale/Mth.sqrt(dx*dx+dy*dy+1e-8f);
        quad(tile,a.x+dx,a.y+dy,a.z+dz,dx,dy,dz,-dy*inv,dx*inv,0,rgb,alpha);
    }
    private int red,green,blue,alpha;
    private void quad(int tile,float x,float y,float z,float dx,float dy,float dz,float ux,float uy,float uz,int rgb,float strength){
        alpha=Mth.clamp((int)(255*opacity*strength*Math.min(1,gain)),0,255);
        if(alpha<=0)return;
        if(!emitted){out.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);emitted=true;}
        red=channel(rgb,16);green=channel(rgb,8);blue=channel(rgb,0);
        float u=(tile%4)*.25f+.001f,v=(tile/4)*.25f+.001f;
        point(x-dx-ux,y-dy-uy,z-dz-uz,u,v+.248f);
        point(x+dx-ux,y+dy-uy,z+dz-uz,u+.248f,v+.248f);
        point(x+dx+ux,y+dy+uy,z+dz+uz,u+.248f,v);
        point(x-dx+ux,y-dy+uy,z-dz+uz,u,v);
    }
    private int channel(int rgb,int shift){
        int channel=rgb>>shift&255;
        if((tint&0xffffff)!=0xffffff){
            // Recolour the energy ramp while retaining the white-hot highlights.
            float electric=(rgb>>8&255)/255f, hot=(rgb>>16&255)/255f;
            float light=.32f+.68f*electric, hue=tint>>shift&255;
            channel=(int)(light* ((1-.91f*hot)*hue+.91f*hot*255));
        }
        return Mth.clamp((int)(channel*brightness),0,255);
    }
    private void point(float x,float y,float z,float u,float v){
        out.vertex(x,y,z).uv(u,v).color(red,green,blue,alpha).endVertex();
    }
}
