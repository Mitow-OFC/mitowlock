package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Lemon-white edge light, chartreuse bursts and drifting scalloped motes. */
final class ButterflyDancerEffect {
    static final int COLUMNS = 14;
    static final int LAST_COLOR_ROW = 12;
    private static final int PROFILE = 128, FLECK = 168, SHINE = 182;

    private ButterflyDancerEffect() {}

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
            rim(out, view.right.x, view.right.z, frame, false, size*(.62f+.30f*width),
                    height, fade*front);
        }
        if (front < .999f) {
            rim(out, view.right.x, view.right.z, frame, true, size*(.74f+.47f*width),
                    height, fade*(1-front));
        }
        for (int side = -1; side <= 1; side += 2) {
            float pulse = .90f + .09f*Mth.sin(t*11+side);
            float x = size * side;
            // When a shoulder is seen end-on, keep the soft halo at its edges.
            float spill = .085f + .915f*front*front;
            float sideLight = fade * spill;
            if (front < 1) {
                light(out,c,s,0,height*.50f,.17f*x,.27f*size,.82f*size,fade*(1-front)*.65f);
            }
            light(out,c,s, .34f*x, height*.798f, 0, .46f*size, .35f*size, sideLight*pulse);
            light(out,c,s, .48f*x, height*.495f, 0, .349f*size, .594f*size, sideLight*.8f);
            light(out,c,s, .242f*x, height*.241f, 0, .353f*size, .47f*size, sideLight*pulse);
            for (int face = -1; face <= 1; face += 2) {
                float z = .17f * face * size;
                sprite(out,195,c*.38f*x-s*z,height*.782f,s*.38f*x+c*z,
                        .239f*size,.153f*size,0,fade*.53f);
                sprite(out,195,c*.414f*x-s*z,height*.421f,s*.414f*x+c*z,
                        .177f*size,.117f*size,0,fade*.45f);
                sprite(out,194,c*.238f*x-s*z,height*.18f,s*.238f*x+c*z,
                        .125f*size,.24f*size,0,fade*.33f);
            }
        }
        sprite(out,191,0,height*.39f,0,.335f*size,.604f*size,0,fade*.89f);
        motes(out,view,t,frame,c,s,size,height,fade,near);
    }

    private static void rim(SnakeWrap.Sink out, float rx, float rz, int frame, boolean profile,
                            float span, float h, float alpha) {
        int length = profile ? 20 : 64;
        float low = h*(profile ? .042f : -.048f);
        float high = h*(profile ? 1.104f : 1.134f);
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

    private static void light(FlowSprites out,float c,float s,float x,float y,float z,
                              float w,float h,float alpha) {
        float px=c*x-s*z, pz=s*x+c*z;
        sprite(out,189,px,y,pz,w*1.29f,h*1.24f,0,alpha*.72f);
        sprite(out,192,px,y,pz,w,h,0,alpha*.93f);
    }

    private static void motes(FlowSprites out,FlowView view,float t,int frame,float c,float s,float size,
                              float h,float fade,boolean near) {
        for (int i=0;i<(near?58:29);i++) {
            float f=t*(1.42f+rand(i+11)*1.71f)+i*.618034f;
            int cycle=Mth.floor(f), seed=cycle*197+i*89;
            float u=f-cycle, wave=Mth.sin(Mth.PI*u);
            float side=(i&1)==0 ? -1 : 1;
            float y=.07f+rand(seed+2)*.795f+u*.176f;
            float shoulder=Mth.clamp(Math.min((y-.245f)*6,(.962f-y)*6),0,1);
            float reach=.27f+.247f*shoulder-.125f*Mth.clamp((y-.877f)*7,0,1);
            float bearing=(rand(seed+9)-.5f)*2.58f;
            float drift=u*(.085f+.109f*rand(seed+5));
            float x=side*(reach+drift)*Mth.cos(bearing);
            float z=(.178f+drift)*Mth.sin(bearing);
            float px=(c*x-s*z)*size,pz=(s*x+c*z)*size;
            float w=size*(.034f+.092f*rand(seed+8))*(1-.67f*u);
            int shape=(frame/2+i*3)%7;
            boolean green=rand(seed+6)<.36f;
            float a=fade*Math.min(1,2.2f*wave);
            float edge = Math.abs(view.right.x*px+view.right.z*pz);
            float radius = .12f+(reach-.12f)*Math.abs(view.right.x*c+view.right.z*s);
            a *= Mth.clamp((edge/size-radius+.083f)*12f,0,1);
            float tilt=i+side*2.47f*u;
            sprite(out,FLECK+shape+(green?7:0),px,y*h,pz,w,w*1.21f,tilt,a);
            if (near || i%2==0) {
                sprite(out,green?193:SHINE+shape,px,y*h,pz,1.27f*w,1.47f*w,tilt,a*.8f);
                if (i%3==0) sprite(out,green?193:190,px,y*h,pz,w*2.67f,w*2.67f,0,a*.54f);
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
