package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Violet plumes with independent, tumbling glass fragments. */
final class MasterOfAllTradesEffect {
    static final int COLUMNS = 16;
    static final int LAST_COLOR_ROW = 15;
    private static final int PROFILE = 144, SHARD = 224, CURL = 240;

    private MasterOfAllTradesEffect() {}

    static <T extends FlowSprites & SnakeWrap.Sink> void draw(T out, FlowView view, float ticks,
            int id, float yaw, float height, float fade, boolean near) {
        float t = ticks * .05f + (id & 63) * .127f;
        int frame = Mth.floor(t * 30);
        float size = Math.min(1, height / 1.8f);
        float c = Mth.cos(yaw), s = Mth.sin(yaw);
        float width = Math.min(1, Math.abs(c * view.right.x + s * view.right.z));
        // The two recordings have different silhouettes. Blend only their rims;
        // the emitters around the arms and legs stay in body coordinates.
        float f = Mth.clamp((width - .07f) / .83f, 0, 1);
        float front = f*f*(3-2*f);
        if (front > .001f) {
            rim(out, view.right.x, view.right.z, frame, false, size*(.78f+.40f*width),
                    height, fade*front);
        }
        if (front < .999f) {
            rim(out, view.right.x, view.right.z, frame, true, size*(.97f+.49f*width),
                    height, fade*(1-front));
        }
        for (int side=-1;side<=1;side+=2) {
            // Independent collar, sleeve and knee light, with open space over the face.
            float pulse = fade*(.78f + .17f*Mth.sin(8*t+side*2));
            float x = side*size;
            glow(out,c*.382f*x,height*.777f,s*.382f*x,.48f*size,pulse);
            glow(out,c*.494f*x,height*.51f,s*.494f*x,.385f*size,pulse*.78f);
            glow(out,c*.265f*x,height*.241f,s*.265f*x,.407f*size,pulse*.66f);
        }
        curls(out,t,frame,c,s,size,height,fade,near);
        shards(out,t,c,s,size,height,fade,near);
    }

    private static void rim(SnakeWrap.Sink out, float rx, float rz, int frame, boolean profile,
                            float span, float h, float alpha) {
        int length = profile ? 40 : 72;
        float low = h*(profile ? .033f : -.042f);
        float high = h*(profile ? 1.184f : 1.143f);
        float split = (low+high)*.5f;
        for (int side = -1; side <= 1; side += 2) {
            int index = Math.floorMod(frame + (side > 0 ? 0 : 29),length);
            int tile = (profile ? PROFILE : 0) + index;
            float dx = span * side * rx, dz = span * side * rz;
            half(out,tile,dx,dz,split,high,alpha);
            half(out,tile+length,dx,dz,low,split,alpha);
        }
    }

    private static void half(SnakeWrap.Sink out, int tile, float x, float z,
                             float low, float high, float a) {
        int r = tile / COLUMNS, col = tile % COLUMNS;
        out.stripVertex(r,col,0,low,0,0,1,a);
        out.stripVertex(r,col,x,low,z,1,1,a);
        out.stripVertex(r,col,x,high,z,1,0,a);
        out.stripVertex(r,col,0,high,0,0,0,a);
    }

    private static void glow(FlowSprites out,float x,float y,float z,float w,float a) {
        sprite(out,248,x,y,z,w*1.19f,w,0,a*.65f);
        sprite(out,250,x,y,z,w*.64f,w*.71f,0,a*.88f);
    }

    private static void curls(FlowSprites out,float t,int frame,float c,float s,float size,
                              float height,float fade,boolean near) {
        for (int i=0;i<(near?18:10);i++) {
            float f=t*(.93f+rand(i)*.59f)+i*.618034f;
            int seed=Mth.floor(f)*97+i*71;
            float u=f-Mth.floor(f), wave=Mth.sin(Mth.PI*u);
            float y=.07f+.69f*rand(seed+3)+.27f*u;
            float side=(i&1)==0 ? -1 : 1;
            float x=side*(.28f+.191f*Mth.sin(y*Mth.PI)+.098f*wave-.096f*u);
            float z=(rand(seed+2)-.5f)*.57f;
            float px=(c*x-s*z)*size, pz=(s*x+c*z)*size;
            float radius=(.154f+.129f*rand(seed+6))*size*(.49f+.56f*wave);
            float angle=i+side*u*1.74f;
            int tile=CURL+((frame/3+i*3)&7);
            sprite(out,tile,px,y*height,pz,radius,radius*1.22f,angle,fade*wave*.7f);
            sprite(out,249,px,y*height,pz,radius*1.18f,radius*1.38f,angle,fade*wave*.58f);
        }
    }

    private static void shards(FlowSprites out,float t,float c,float s,float size,
                               float height,float fade,boolean near) {
        for (int i=0;i<(near?54:27);i++) {
            float f=t*(.91f+1.08f*rand(i+27))+i*.618034f;
            int birth=Mth.floor(f), key=birth*89+i*331;
            float age=f-birth, wave=Mth.sin(age*Mth.PI);
            boolean outer=i%3==0;
            float axis=rand(key+5)*Mth.TWO_PI;
            float spread=outer?.48f+.58f*age:.165f+.27f*age;
            float x=spread*Mth.cos(axis)+.062f*Mth.sin(i+age*4);
            float z=(outer?spread*.61f:.25f+.16f*age)*Mth.sin(axis);
            float y=.062f+.785f*rand(key+1)+age*(.075f+.28f*rand(key+9));
            float px=(c*x-s*z)*size, pz=(s*x+c*z)*size;
            float angle=axis+age*(rand(key+12)-.5f)*6.1f;
            boolean bright=(key&1)==0;
            float w=(.052f+.074f*rand(key+6))*(outer?1.28f:.84f)*size;
            float flip=.153f+.847f*Math.abs(Mth.sin(i+age*4.73f));
            float a=fade*Math.min(1,wave*2.14f);
            float h=w*(.23f+.48f*rand(key+8))*flip;
            int tile=SHARD+(bright?8:0)+((key>>>3)&7);
            sprite(out,tile,px,y*height,pz,w,h,angle,a);
            if(bright || near) {
                sprite(out,bright?250:249,px,y*height,pz,w*1.63f,w*1.24f,angle,a*(bright?.68f:.34f));
                if(bright) sprite(out,251,px,y*height,pz,w*2.15f,w*1.91f,angle,a*.48f);
            }
        }
    }

    private static float rand(int seed) {
        int x=seed*0x45d9f3b;
        x=(x^(x>>>16))*0x45d9f3b;
        return (x>>>8)*0x1.0p-24f;
    }

    private static void sprite(FlowSprites out,int tile,float x,float y,float z,
                               float w,float h,float angle,float alpha) {
        out.draw(tile/COLUMNS,tile%COLUMNS,x,y,z,w,h,angle,alpha);
    }
}
