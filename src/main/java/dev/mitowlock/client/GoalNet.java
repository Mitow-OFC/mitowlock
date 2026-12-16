package dev.mitowlock.client;

import dev.mitowlock.MitowLock;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import dev.mitowlock.goal.GoalBlock;
import dev.mitowlock.goal.GoalEntity;
import dev.mitowlock.goal.GoalGeometry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Impulses in goal space. No world changes and no feedback into a filmed actor's motion. */
@Mod.EventBusSubscriber(modid=MitowLock.MOD_ID,value=Dist.CLIENT)
public final class GoalNet {
    // Sampling only at render time misses the last step before a player is
    // stopped by the collision shape when two client ticks share a frame.
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || GoalRenderer.nets.isEmpty())return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.level==null||mc.isPaused())return;
        Vec3 camera=mc.gameRenderer.getMainCamera().getPosition();
        GoalRenderer.nets.forEach((goal,net)->{
            if(!goal.isRemoved() && goal.getLevel()==mc.level && net.root.closerToCenterThan(camera,138))
                net.sample(goal,mc.level,mc.level.getGameTime());
        });
    }
    static final int LIFE = 32;
    record Hit(double time, float x, float y, float z, int axis, float amplitude) {}
    record Sample(Vec3 point, double speed, long tick,long lastHit) {}
    final BlockPos root;
    final Direction depth;
    private final Map<Integer,Sample> samples=new HashMap<>();
    private final List<Hit> world=new ArrayList<>();
    final List<Hit> active=new ArrayList<>();
    private long last=Long.MIN_VALUE;

    GoalNet(GoalEntity goal) {
        root=goal.getBlockPos();
        depth=goal.getBlockState().getValue(GoalBlock.DEPTH);
    }

    Vec3 local(Vec3 p) { return GoalGeometry.local(root,depth,p); }

    private void sample(GoalEntity goal,Level level,long tick) {
        if(tick!=last) {
            last=tick;
            world.removeIf(h->tick-h.time>=LIFE || tick<h.time);
            samples.values().removeIf(s->tick-s.tick>1);
            for(Entity e:level.getEntities((Entity)null,goal.getRenderBoundingBox().inflate(3),
                    entity->entity.isAlive()&&!entity.isSpectator())) {
                Vec3 p=local(e.position());
                Sample old=samples.get(e.getId());
                Vec3 prev=old==null ? local(new Vec3(e.xo,e.yo,e.zo)) : old.point;
                double speed=p.distanceTo(prev);
                long previous=old==null?tick-4:old.lastHit;
                samples.put(e.getId(),new Sample(p,speed,tick,previous));
                if(speed<.001 || speed>10 || tick-previous<=2)continue;
                Hit h=contact(prev,p,e.getBbWidth()*.5,e.getBbHeight(),
                        old==null?speed:Math.max(speed,old.speed),tick);
                if(h!=null && world.size()<24){
                    world.add(h);
                    samples.put(e.getId(),new Sample(p,speed,tick,tick));
                }
            }
        }
    }

    void update(GoalEntity goal, float partial) {
        Level level=goal.getLevel();
        long tick=level.getGameTime();
        sample(goal,level,tick);
        active.clear();
        for(Hit h:world)append(h,tick+partial-h.time);
        GoalActors.contribute(this,partial);
    }

    void append(Hit hit,double age) {
        if(age>=0 && age<LIFE && active.size()<32)
            active.add(new Hit(age,hit.x,hit.y,hit.z,hit.axis,hit.amplitude));
    }

    // Swept volume tests, so a fast actor cannot skip a whole panel between ticks.
    static Hit contact(Vec3 a, Vec3 b, double radius,double tall,double speed,double time) {
        double dx=b.x-a.x,dy=b.y-a.y,dz=b.z-a.z;
        double length=Math.sqrt(dx*dx+dy*dy+dz*dz);
        if(length<.001||length>10)return null;
        // Use the same stepped surfaces that stop movement. A centre ray to
        // the ideal curve misses shoulders, the sloping roof and corner cells.
        Hit best=null;
        double first=2;
        for(var panel:GoalGeometry.PANELS) {
            var box=panel.bounds();
            int axis=panel.axis();
            double v=axis==2?dz:axis==1?dy:dx;
            if(Math.abs(v)<.001)continue;
            double direction=Math.signum(v);
            double near=axis==2?box.minZ:axis==1?box.minY:box.minX;
            double far=axis==2?box.maxZ:axis==1?box.maxY:box.maxX;
            double origin=axis==2?a.z:axis==1?a.y:a.x;
            double reach=axis==1?(v>0?tall:0):radius;
            double edge=direction*((v>0?near:far)-origin)-reach;
            if(edge<-.045 || edge>Math.abs(v)+.012)continue;
            double t=Mth.clamp(edge/Math.abs(v),0,1);
            if(t>=first)continue;
            double x=a.x+dx*t,y=a.y+dy*t,z=a.z+dz*t;
            if(axis!=0 && (x+radius<box.minX || x-radius>box.maxX))continue;
            if(axis!=1 && (y+tall<box.minY || y>box.maxY))continue;
            if(axis!=2 && (z+radius<box.minZ || z-radius>box.maxZ))continue;
            if(axis==0)x=(near+far)*.5;
            if(axis==2)z=(near+far)*.5;
            x=Mth.clamp(x,-GoalGeometry.HALF,GoalGeometry.HALF);
            z=Mth.clamp(z,.05,6.01);
            double roof=GoalGeometry.height(x,z);
            y=axis==1?roof:Mth.clamp(y+tall*.53,.1,roof-.04);
            double normalSpeed=Math.abs(v)/length*Math.max(speed,length);
            double amplitude=.055+1.33*(1-Math.exp(-normalSpeed*2.65));
            first=t;
            best=new Hit(time,(float)x,(float)y,(float)z,axis,(float)(direction*amplitude));
        }
        return best;
    }
}
