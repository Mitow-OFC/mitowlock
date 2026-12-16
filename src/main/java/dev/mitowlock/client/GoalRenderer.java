package dev.mitowlock.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.mitowlock.MitowLock;
import dev.mitowlock.goal.GoalBlock;
import dev.mitowlock.goal.GoalEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid=MitowLock.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class GoalRenderer implements BlockEntityRenderer<GoalEntity> {
    private static final ResourceLocation TEXTURE=ResourceLocation.tryBuild(MitowLock.MOD_ID,"textures/block/stadium_goal.png");
    private static final ResourceLocation NET=ResourceLocation.tryBuild(MitowLock.MOD_ID,"textures/block/goal_net.png");
    private static final ResourceLocation MODEL=ResourceLocation.tryBuild(MitowLock.MOD_ID,"models/block/stadium_goal.mesh");
    static final WeakHashMap<GoalEntity,GoalNet> nets=new WeakHashMap<>();
    private static Mesh mesh;

    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MitowLock.GOAL_ENTITY.get(),ctx->{
            mesh=null;
            return new GoalRenderer();
        });
    }

    @Override public int getViewDistance() { return 128; }
    @Override public boolean shouldRender(GoalEntity entity, Vec3 camera) {
        return entity.getBlockPos().closerToCenterThan(camera,getViewDistance()+10);
    }
    @Override public void render(GoalEntity goal,float partial,PoseStack stack,MultiBufferSource buffers,int light,int overlay){
        var depth=goal.getBlockState().getValue(GoalBlock.DEPTH);
        GoalNet net=nets.computeIfAbsent(goal,GoalNet::new);
        net.update(goal,partial);
        stack.pushPose();
        stack.translate(.5,0,.5);
        stack.mulPose(Axis.YP.rotationDegrees(-depth.toYRot()));
        stack.translate(0,0,-6);
        draw(stack,buffers,light,overlay,net);
        stack.popPose();
    }

    private static void draw(PoseStack stack,MultiBufferSource source,int light,int overlay,GoalNet net) {
        if(mesh==null){
            try(var in=new DataInputStream(Minecraft.getInstance().getResourceManager().open(MODEL))) {
                mesh=new Mesh(in);
            } catch(IOException e){throw new IllegalStateException("Could not load Gol_Estadio",e);}
        }
        mesh.emit(stack.last(),source,light,overlay,net,TEXTURE,NET);
    }

    static final class Mesh {
        final float[] rest, moved, mobility, uv, normals;
        final int[] index;
        final int panelStart;
        final Vector3f vertex=new Vector3f();
        final Vector3f normal=new Vector3f(), edge=new Vector3f();

        Mesh(DataInputStream input) throws IOException {
            int vertices=input.readInt(), faces=input.readInt();
            int frameFaces=input.readInt();
            panelStart=frameFaces*4;
            if(frameFaces<1||frameFaces>=faces||vertices<1||vertices>65536||faces<1||faces>100000)throw new IOException("Invalid goal geometry");
            rest=new float[vertices*3];moved=new float[rest.length];mobility=new float[vertices];
            index=new int[faces*4];uv=new float[faces*8];normals=new float[faces*3];
            for(int i=0;i<vertices;i++){
                boolean cord=input.readBoolean();
                float x=rest[i*3]=input.readFloat(), y=rest[i*3+1]=input.readFloat(), z=rest[i*3+2]=input.readFloat();
                // The bottom hem and front posts are fixed. Rear corners are held by cables.
                float anchor=Math.max(Math.abs(Math.abs(x)-7.55f),Math.max(Math.abs(z-6),Math.abs(y-5.78f)));
                mobility[i]=cord?ease(y/.65f)*ease(z/.9f)*ease(anchor/1.05f):0;
            }
            for(int f=0;f<faces;f++) {
                for(int j=0;j<4;j++)index[4*f+j]=input.readUnsignedShort();
                for(int j=0;j<8;j++)uv[8*f+j]=input.readUnsignedShort()/65536f;
                computeNormal(rest,f*4);
                normals[3*f]=normal.x;normals[3*f+1]=normal.y;normals[3*f+2]=normal.z;
            }
        }
        static float ease(float f){ f=Mth.clamp(f,0,1);return f*f*(3-2*f); }

        private void computeNormal(float[] pos,int f){
            int a=index[f]*3,b=index[f+1]*3,d=index[f+3]*3;
            normal.set(pos[b]-pos[a],pos[b+1]-pos[a+1],pos[b+2]-pos[a+2]);
            edge.set(pos[d]-pos[a],pos[d+1]-pos[a+1],pos[d+2]-pos[a+2]);
            normal.cross(edge);
            if(normal.lengthSquared()>1e-14f)normal.normalize();else normal.set(0,1,0);
        }
        private void deform(GoalNet net) {
            System.arraycopy(rest,0,moved,0,rest.length);
            for(GoalNet.Hit hit:net.active) {
                float age=(float)hit.time();
                float gain=hit.amplitude()*Mth.clamp((GoalNet.LIFE-age)/5,0,1);
                for(int i=0;i<mobility.length;i++) {
                    if(mobility[i]==0)continue;
                    int j=i*3;
                    float x=rest[j]-hit.x(), y=rest[j+1]-hit.y(), z=rest[j+2]-hit.z();
                    float r2=x*x+y*y+z*z;
                    if(r2>25)continue;
                    float r=Mth.sqrt(r2);
                    float t=age-r*1.42f;
                    if(t<=0)continue;
                    // A travelling front followed by a damped spring return.
                    float motion=gain*mobility[i]*Mth.sin(t*.545f)*(float)Math.exp(-.142f*t-.28f*r2);
                    int axis=j+hit.axis();
                    moved[axis]=rest[axis]+Mth.clamp(moved[axis]-rest[axis]+motion,-1.45f,1.45f);
                }
            }
        }

        void emit(PoseStack.Pose pose,MultiBufferSource source,int light,int overlay,GoalNet net,ResourceLocation base,ResourceLocation surface){
            VertexConsumer out=source.getBuffer(RenderType.entityCutoutNoCull(base));
            boolean moving=net!=null&&!net.active.isEmpty();
            if(moving)deform(net);
            float[] p=moving?moved:rest;
            for(int f=0;f<index.length;f+=4){
                if(f==panelStart)out=source.getBuffer(RenderType.entityCutoutNoCull(surface));
                if(moving && mobility[index[f]]>0)computeNormal(p,f);
                else {int n=f/4*3;normal.set(normals[n],normals[n+1],normals[n+2]);}
                pose.normal().transform(normal);
                for(int j=f;j<f+4;j++){
                    int v=index[j]*3;
                    pose.pose().transformPosition(vertex.set(p[v],p[v+1],p[v+2]));
                    out.vertex(vertex.x,vertex.y,vertex.z,1,1,1,1,uv[2*j],uv[2*j+1],
                            overlay,light,normal.x,normal.y,normal.z);
                }
            }
        }
    }
}
