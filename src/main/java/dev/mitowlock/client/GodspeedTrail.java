package dev.mitowlock.client;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Previous world positions, stored once per tick regardless of display FPS. */
final class GodspeedTrail {
    private final Vec3[] path = new Vec3[10];
    private int lastTick, count;

    void draw(SnakeWrap.Sink out, FlowView view, int tick, Vec3 current, Vec3 previous,
              float height, float fade) {
        if (tick != lastTick || count == 0) {
            if (tick != lastTick+1 || count==0 || previous.distanceToSqr(path[0])>2.25)
                count=0;
            count=Math.min(path.length,count+1);
            System.arraycopy(path,0,path,1,count-1);
            path[0]=previous;
            lastTick=tick;
        }
        if(count<2 || previous.distanceToSqr(current)>2.25)return;
        Vec3 from=current;
        float distance=0;
        for(int j=0;j<count;j++){
            Vec3 to=path[j];
            float length=(float)from.distanceTo(to);
            float fade0=fade*(1-(float)j/count);
            float fade1=fade*(1-(j+1f)/count);
            if(length>.001f) {
                float dx=(float)(to.x-from.x)/length, dz=(float)(to.z-from.z)/length;
                float ux=-dz*view.towardCamera.y;
                float uy=dz*view.towardCamera.x-dx*view.towardCamera.z;
                float uz=dx*view.towardCamera.y;
                float k=.067f/Math.max(.18f,Mth.sqrt(ux*ux+uy*uy+uz*uz));
                for(int i=0;i<4;i++){
                    float y=height*(.273f+.121f*i+.018f*Mth.sin(4*i));
                    float x0=(float)(from.x-current.x), y0=(float)(from.y-current.y)+y, z0=(float)(from.z-current.z);
                    float x1=(float)(to.x-current.x), y1=(float)(to.y-current.y)+y, z1=(float)(to.z-current.z);
                    float cutoff=(i==1 || i==3) ? .22f:.03f;
                    float a0=Math.max(0,fade0-fade*cutoff)*Mth.clamp(distance*2.8f,0,1);
                    float a1=Math.max(0,fade1-fade*cutoff)*Mth.clamp((distance+length)*2.8f,0,1);
                    y0+=.025f*Mth.sin(distance*3+i)*distance;
                    y1+=.025f*Mth.sin((distance+length)*3+i)*(distance+length);
                    out.stripVertex(7,7,x0-ux*k,y0-uy*k,z0-uz*k,0,0,a0);
                    out.stripVertex(7,7,x0+ux*k,y0+uy*k,z0+uz*k,0,1,a0);
                    out.stripVertex(7,7,x1+ux*k,y1+uy*k,z1+uz*k,1,1,a1);
                    out.stripVertex(7,7,x1-ux*k,y1-uy*k,z1-uz*k,1,0,a1);
                }
                distance+=length;
            }
            from=to;
        }
    }
}
