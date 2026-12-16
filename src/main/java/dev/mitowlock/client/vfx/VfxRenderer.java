package dev.mitowlock.client.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.film.FilmMatrices;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.renderers.*;
import mchorse.bbs_mod.ui.framework.UIContext;
import org.joml.Matrix4f;
import java.lang.reflect.Field;
import java.util.WeakHashMap;

public final class VfxRenderer extends FormRenderer<VfxForm> {
    // Connector remaps the two Minecraft descriptors. Keep the optional bridge
    // independent of Fabric's intermediary names.
    private static Field field(String name){
        try{return FormRenderingContext.class.getField(name);}
        catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    private static final Field WORLD=field("world"),STACK=field("stack");
    private static Matrix4f matrix(Field field,FormRenderingContext context){
        try{
            PoseStack stack=(PoseStack)field.get(context);
            return stack==null?null:new Matrix4f(stack.last().pose());
        }
        catch(IllegalAccessException e){throw new IllegalStateException(e);}
    }
    private static final class Instance {
        final int born;
        final Matrix4f fixed;
        Instance(int age,Matrix4f pose){born=age;fixed=new Matrix4f(pose);}
    }
    private final WeakHashMap<IEntity,Instance> instances=new WeakHashMap<>();
    public VfxRenderer(VfxForm form){super(form);}

    @Override protected void renderInUI(UIContext context,int x1,int y1,int x2,int y2){
        int x=(x1+x2)/2,y=(y1+y2)/2+2,r=Math.max(4,Math.min(x2-x1,y2-y1)/3);
        for(int i=-r;i<=r;i++){
            int a=Math.abs(i);
            int w=Math.max(1,(r-a)*(r-a)/r);
            context.batcher.box(x-w,y+i,x+w,y+i+1,0xff077bfd);
            int k=Math.max(1,w*2/3);
            context.batcher.box(x-k,y+i,x+k,y+i+1,0xff38ffff);
            if(a<r/2)context.batcher.box(x-w/3,y+i,x+1+w/3,y+i+1,0xffffffff);
        }
    }

    @Override protected void render3D(FormRenderingContext ctx){
        if(ctx.isPicking()||BBSRendering.isIrisShadowPass()||!form.active.get())return;
        float alpha=(1-form.transparency.get())*((ctx.color>>>24)/255f);
        if(alpha<=0 || form.power.get()<=0)return;
        boolean preview=ctx.ui||ctx.type==FormRenderType.PREVIEW;
        var take=preview?null:VfxClock.find(ctx.entity,form,ctx.transition);
        float phase;
        Matrix4f pose;
        if(preview){
            double seconds=System.nanoTime()*1e-9;
            phase=(float)((seconds*20/form.duration.get())%1);
            pose=matrix(STACK,ctx);
            // Frame a standalone effect side-on. A body part keeps its parent camera.
            if(form.getParentForm()==null)pose.rotateY(-1.1f).scale(.30f);
        }else{
            if(ctx.entity==null)return;
            pose=matrix(WORLD,ctx);
            if(pose==null)return;
            if(take!=null){
                phase=Effects.phase(take.time(),take.start(),form.duration.get(),form.repeat.get());
                if(phase<0)return;
                if(form.mode.get()==2){
                    var k=take.replay().keyframes;
                    float t=take.start();
                    pose.translation(k.x.interpolate(t,0d).floatValue(),k.y.interpolate(t,0d).floatValue(),k.z.interpolate(t,0d).floatValue())
                        .rotateY((float)Math.toRadians(-k.bodyYaw.interpolate(t,0d)));
                    applyTransforms(pose,ctx.transition);
                }else if(form.mode.get()==1){
                    var link=FormUtils.getRoot(form).anchor.get();
                    var target=take.film().getEntities().getOrDefault(link.replay,ctx.entity);
                    pose=FilmMatrices.getMatrixForRenderWithRotation(target,0,0,0,ctx.transition);
                    applyTransforms(pose,ctx.transition);
                }
            }else{
                int age=ctx.entity.getAge();
                Instance instance=instances.get(ctx.entity);
                if(instance==null||age<instance.born){
                    instance=new Instance(age,FilmMatrices.getMatrixForRenderWithRotation(ctx.entity,0,0,0,ctx.transition));
                    instances.put(ctx.entity,instance);
                }
                phase=Effects.phase(age-instance.born+ctx.transition,0,form.duration.get(),form.repeat.get());
                if(form.mode.get()!=0){
                    pose=form.mode.get()==2?new Matrix4f(instance.fixed):FilmMatrices.getMatrixForRenderWithRotation(ctx.entity,0,0,0,ctx.transition);
                    applyTransforms(pose,ctx.transition);
                }
            }
        }
        if(phase<0)return;
        pose.scale(form.size.get());
        var effect=Effects.get(form.style.get(),form.effect.get());
        var frame=new Effects.Frame(phase,form.variant.get(),form.power.get(),alpha,form.tint.get().getARGBColor(),!preview&&form.flash.get());
        if(preview)VfxBatch.preview(pose,effect,frame);
        else VfxBatch.enqueue(pose,effect,frame);
    }
}
