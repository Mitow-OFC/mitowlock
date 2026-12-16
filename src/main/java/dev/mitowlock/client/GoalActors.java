package dev.mitowlock.client;

import com.mojang.logging.LogUtils;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;
import java.util.List;
import java.util.Map;

/** Sample the recorded track, not the client's wall clock. A seek reconstructs
 * the last 1.6 seconds even if no intermediate frames were displayed. */
public final class GoalActors {
    public static Iterable<?> films(){return controllers.keySet();}
    private static final Map<Object,Boolean> controllers=new WeakHashMap<>();
    private static final Map<Object,Track> tracks=new WeakHashMap<>();
    private static Channels channels;
    private static Api api;
    private static boolean unavailable;

    static void setup(){
        try{
            api=new Api();
            BbsFlows.listen("FilmEvents","CREATED","Created",a->created(a[0]));
            BbsFlows.listen("FilmEvents","SHUTDOWN","Shutdown",a->controllers.remove(a[0]));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){
            unavailable=true;
            LogUtils.getLogger().warn("[Mitow Lock] BBS replay API unavailable",e);
        }
    }

    static void created(Object film){
        if(!unavailable)controllers.put(film,Boolean.TRUE);
    }

    private static Class<?> type(String name)throws ClassNotFoundException {
        return Class.forName("mchorse.bbs_mod."+name,false,GoalActors.class.getClassLoader());
    }

    // The editor and world have separate controller lists. Observe their
    // lifecycle, then read the actual cursor before drawing the block entity.
    private static final class Api {
        final Class<?> base=type("film.BaseFilmController"), replay=type("film.replays.Replay"),
                entity=type("forms.entities.IEntity"), mode=type("film.BaseFilmController$UpdateMode");
        final Field film=base.getField("film"),replays=film.getType().getField("replays");
        final Method list=replays.getType().getMethod("getList"), actors=base.getMethod("getEntities"),
                id=replay.getMethod("getId"), tick=base.getMethod("getTick"), local=replay.getMethod("getTick",int.class),
                crouch=entity.getMethod("isSneaking"),delta=base.getDeclaredMethod("getTransition",entity,float.class),
                visible=base.getDeclaredMethod("canUpdate",int.class,replay,entity,mode);
        final Object render=mode.getField("RENDER").get(null);
        Api()throws ReflectiveOperationException{
            delta.setAccessible(true);
            visible.setAccessible(true);
        }
    }

    private static final class Channels {
        final Field keys,x,y,z;
        final Method sample;
        Channels(Object replay) throws ReflectiveOperationException {
            keys=replay.getClass().getField("keyframes");
            Class<?> type=keys.getType();
            x=type.getField("x"); y=type.getField("y"); z=type.getField("z");
            sample=x.getType().getMethod("interpolate",float.class);
        }
        double coordinate(Object channel,int tick) throws ReflectiveOperationException {
            Object n=sample.invoke(channel,(float)tick);
            return n instanceof Number number ? number.doubleValue() : 0;
        }
    }

    private static final class Track {
        Object replay;
        int tick, cached=Integer.MIN_VALUE;
        final Vec3[] path=new Vec3[GoalNet.LIFE+2];

        void read() throws ReflectiveOperationException {
            if(cached==tick)return;
            if(channels==null)channels=new Channels(replay);
            Object keys=channels.keys.get(replay);
            Object x=channels.x.get(keys),y=channels.y.get(keys),z=channels.z.get(keys);
            boolean advance=tick==cached+1;
            if(advance)System.arraycopy(path,0,path,1,path.length-1);
            for(int i=0;i<(advance?1:path.length);i++){
                int t=Math.max(0,tick-i);
                path[i]=new Vec3(channels.coordinate(x,t),channels.coordinate(y,t),channels.coordinate(z,t));
            }
            cached=tick;
        }
    }

    static void contribute(GoalNet net,float partial) {
        if(unavailable||api==null||controllers.isEmpty())return;
        try {
            for(Object controller:controllers.keySet()){
                Object film=api.film.get(controller);
                if(film==null)continue;
                var actors=(Map<?,?>)api.actors.invoke(controller);
                if(actors.isEmpty())continue;
                var replays=(List<?>)api.list.invoke(api.replays.get(film));
                int cursor=(int)api.tick.invoke(controller);
                for(int i=0;i<replays.size();i++){
                    Object replay=replays.get(i);
                    Object actor=actors.get(api.id.invoke(replay));
                    if(actor==null||!(boolean)api.visible.invoke(controller,i,replay,actor,api.render))continue;
                    Track t=tracks.computeIfAbsent(actor,k->new Track());
                    if(t.replay!=replay)t.cached=Integer.MIN_VALUE;
                    t.replay=replay;
                    t.tick=(int)api.local.invoke(replay,cursor);
                    if(t.tick<1)continue;
                    t.read();
                    if(!net.root.closerToCenterThan(t.path[0],48))continue;
                    float delta=(float)api.delta.invoke(controller,actor,partial);
                    boolean crouch=(boolean)api.crouch.invoke(actor);
                    int previous=-100;
                    for(int age=Math.min(t.tick-1,GoalNet.LIFE-1);age>=0;age--){
                        Vec3 b=t.path[age], a=t.path[age+1];
                        double speed=b.distanceTo(a);
                        if(speed<.001||speed>10)continue;
                        GoalNet.Hit hit=GoalNet.contact(net.local(a),net.local(b),.30,crouch?1.5:1.8,
                                Math.max(speed,a.distanceTo(t.path[age+2])),t.tick-age);
                        if(hit!=null && Math.abs(previous-age)>2){
                            previous=age;
                            net.append(hit,age+delta);
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            unavailable=true;
            tracks.clear();
            LogUtils.getLogger().warn("[Mitow Lock] BBS goal contact unavailable",error);
        }
    }
}
