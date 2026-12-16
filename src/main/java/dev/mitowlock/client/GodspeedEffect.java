package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Electric discharges anchored to the body, with independent ignition and decay. */
final class GodspeedEffect {
    static final int COLUMNS = 8, LAST_COLOR_ROW = 3;

    private GodspeedEffect() {}

    static void draw(FlowSprites out, FlowView view, float ticks, int id, float yaw,
                     float height, float fade, boolean near) {
        float t = ticks * .05f + (id & 63) * .217f;
        float s = Mth.sin(yaw), c = Mth.cos(yaw);
        float scale = Math.min(1, height / 1.8f);
        // Local electrodes along the upper arm, waist and boot. The base corona stays
        // close to the skin even during a large side discharge.
        for (int i=0; i<12; i++) {
            int side = (i&1)==0 ? -1 : 1;
            int band = (i/2)%3;
            float z = (i<6 ? -.172f : .172f)*scale;
            float cycle = t*(3.75f+rand(47+i)*.85f)+i*.619f;
            float wave = Mth.sin(Mth.PI*frac(cycle));
            int seed = Mth.floor(cycle)*71+i*37;
            float x = side*scale*(band==0?.475f:band==1?.504f:.245f);
            float y = height*((band==0?.707f:band==1?.478f:.174f)+.062f*(rand(seed)-.5f));
            float px = c*x-s*z, pz = s*x+c*z;
            float w = scale*(.19f+.072f*wave);
            boolean hot = rand(seed+27) > (band==2?.15f:.36f);
            float a = fade*(.37f+.52f*wave);
            int tile = (hot?16:24) + ((Mth.floor(t*16)+i*3+seed)&7);
            float tilt = side*(band==0?.7f:band==1?-.11f:-.38f);
            sprite(out,tile,px,y,pz,w,w*1.48f,tilt,a);
            sprite(out,hot?55:54,px,y,pz,w*1.4f,w*1.77f,tilt,a*.5f);
            if (near && i%3!=0)
                sprite(out,32+(seed&7),px,y,pz,w,w*1.32f,tilt+.37f,a*.75f);
        }

        // Large bowed forks alternate across the silhouette. Only the orientation
        // of each flat sprite is camera-facing. Its source stays on the same limb.
        for(int i=0;i<6;i++) {
            float f = t*(2.3f+rand(i+11)*.9f)+i*.39f;
            float u = frac(f);
            if (u>.78f) continue;
            int key = Mth.floor(f)*127+i*83;
            float pulse = Mth.sin(u*(Mth.PI/.78f));
            int side = (i&1)==0?-1:1;
            float dx = side*(i<4?.513f:.18f), dz = i<4?(i<2?.175f:-.175f):side*.324f;
            float x = (c*dx-s*dz)*scale, z = (s*dx+c*dz)*scale;
            float y = height*(.281f+.539f*rand(key+22)+u*.127f);
            float w = scale*(.338f+.164f*rand(key+83)+.148f*pulse);
            float a = fade*Math.min(1,pulse*1.52f);
            float screen = (x*view.right.x+z*view.right.z)*3.5f;
            float angle = (rand(key+49)-.5f)*1.73f+.48f*(u-.38f);
            // Two mirrored arcs share their root. Cross-fade the tips across edge-on
            // views instead of abruptly inverting a lightning bolt.
            float right = Mth.clamp(.5f+screen,0,1);
            int tile = (key+Mth.floor(u*6))&15;
            if(right>.01f) sprite(out,tile,x,y,z,w,w*1.23f,angle,a*right);
            if(right<.99f) sprite(out,tile,x,y,z,w,w*1.23f,angle+Mth.PI,a*(1-right));
            sprite(out,60,x,y,z,w*.75f,w*.88f,angle,a*.73f);
            sprite(out,40+(key&7),x,y,z,w*.61f,w*1.22f,angle+1.26f,a*.86f);
        }

        // Two thinner branches crawl inward across the jacket and out over the sleeves.
        for(int i=0;i<4;i++){
            int side=(i&1)==0?1:-1;
            float u=frac(t*3.6f+i*.63f);
            float x=side*scale*(.49f-.33f*u);
            float z=(i<2?.265f:-.265f)*scale;
            float y=height*(.43f+.25f*u+.082f*Mth.sin(t*6+i));
            float a=fade*Mth.sin(u*Mth.PI);
            int k=Mth.floor(t*17)+i*5;
            sprite(out,40+(k&7),c*x-s*z,y,s*x+c*z,.23f*scale,.34f*scale,side*1.21f,a);
            sprite(out,54,c*x-s*z,y,s*x+c*z,.23f*scale,.17f*scale,0,a*.4f);
        }
        // Brief speed echoes break up the current around the torso.
        for(int i=0;i<3;i++) {
            float f = t*2.1f+i*.32f, u = frac(f);
            if(u>.32f) continue;
            int k = Mth.floor(f)*53+i*17;
            float x = scale*((k&1)==0?-1:1)*(.31f+.76f*u);
            float z = scale*((k&2)==0?-.23f:.23f);
            float a = fade*Mth.sin(u*(Mth.PI/.32f));
            sprite(out,48+(k&3),c*x-s*z,height*(.38f+.43f*rand(k+5)),s*x+c*z,
                   (.25f+.59f*u)*scale,.225f*scale,0,a*.96f);
        }
        for(int i=0;i<(near?34:15);i++) {
            float f=t*(1.5f+2.55f*rand(81+i))+i*.618034f, u=frac(f);
            int key=Mth.floor(f)*991+i*17;
            float axis=yaw+Mth.TWO_PI*rand(key+3);
            float r=scale*(.32f+u*(.29f+.55f*rand(key+47)));
            float y=height*(.065f+rand(key+18)*.74f+u*.212f);
            float w=scale*(.021f+.047f*rand(key+2));
            float x=Mth.cos(axis)*r, z=Mth.sin(axis)*r;
            float angle=-1.08f*(x*view.right.x+z*view.right.z);
            float a=fade*Math.min(1,1.52f*Mth.sin(u*Mth.PI));
            if(i%9==0) {
                float radius = w*(.86f+u);
                sprite(out,(key&1)==0?52:53,x,y,z,radius,radius,axis+u*3,a*.8f);
            } else {
                boolean cyan = i%3==0;
                float len = i%7==1 ? w*2.26f:w;
                sprite(out,cyan?57:58,x,y,z,len*.49f,len,angle,a);
                if(i%7==1) sprite(out,cyan?54:55,x,y,z,len*.94f,len*1.5f,angle,a*.72f);
            }
        }
    }

    private static void sprite(FlowSprites out,int tile,float x,float y,float z,
                               float w,float h,float angle,float alpha) {
        out.draw(tile/COLUMNS,tile%COLUMNS,x,y,z,w,h,angle,alpha);
    }

    private static float frac(float f) {
        return f-Mth.floor(f);
    }

    private static float rand(int k) {
        k=(k^(k>>>16))*0x7feb352d;
        k=(k^(k>>>15))*0x846ca68b;
        return (k>>>8)*0x1.0p-24f;
    }
}
