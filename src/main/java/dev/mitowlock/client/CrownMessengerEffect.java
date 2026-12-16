package dev.mitowlock.client;

import net.minecraft.util.Mth;

/** Two staggered waves of ink and fire. Each burst keeps its own body-space heading. */
final class CrownMessengerEffect {
    static final int COLUMNS = 10, LAST_COLOR_ROW = 7;

    private CrownMessengerEffect() {}

    static void draw(FlowSprites out, FlowView view, float ticks, int id, float yaw,
                     float height, float fade, boolean near) {
        float t = ticks*.05f+(id&127)*.139f;
        float scale = Math.min(1,height/1.8f);
        core(out,view,t,yaw,height,scale,fade,near);
        for(int i=0;i<6;i++) {
            float cycle=t*(1.41f+.128f*noise(29*i+14))+i*.382f;
            int generation=Mth.floor(cycle);
            float a=cycle-generation;
            if(a>.77f)continue;
            int k=generation*197+i*37;
            boolean orange=(i&1)==1;
            float u=a/.77f;
            float axis=yaw+i*2.39996f+.98f*(noise(k+13)-.5f);
            float dir=orange?1:-1;
            float start=.14f+.54f*noise(k+11);
            float y=height*(start+u*(.14f+.23f*noise(k+27)));
            float angle=(noise(k+1)-.5f)*2.95f+dir*(u*.98f-.49f);
            float radius=scale*(.232f+.61f*u);
            float x=radius*Mth.cos(axis),z=radius*Mth.sin(axis);
            float ignite=ease(u/.18f);
            float alpha=fade*ignite*ease((1-u)/.35f);
            float w=scale*(.40f+.235f*noise(k+8))*(.28f+.66f*ignite+.33f*u);
            int frame=Mth.floor(u*11.99f);
            int tile=(orange?24:0)+(noise(k+16)>.5f?12:0)+frame;
            float h=w*(.60f+.53f*noise(k+24)+.19f*u);
            sprite(out,tile,x,y,z,w,h,angle,alpha);
            float fire=alpha*ease((.78f-u)*2.1f);
            sprite(out,orange?57:56,x,y,z,w*1.23f,h*1.23f,angle,fire*.39f);
            if(near && u>.29f){
                // The two broken tips continue travelling after their parent flame fades.
                for(int side=-1;side<=1;side+=2) {
                    float travel=(u-.29f)*scale;
                    float dx=.44f*travel*side;
                    float sx=x-dx*Mth.sin(axis),sz=z+dx*Mth.cos(axis);
                    float sy=y+travel*(side*.52f+.15f);
                    float size=w*(.33f+.22f*noise(k+12+side));
                    float opacity=fade*ease((u-.29f)*5)*ease((1-u)*4);
                    int tip=(side==1?48:52)+(orange?1:0)+(u>.69f?2:0);
                    sprite(out,tip,sx,sy,sz,size,size*.97f,angle+side*u*1.96f,opacity);
                }
            }
        }
        // Short, curved gleams near the body persist between the much larger plumes.
        for(int i=0;i<(near?9:5);i++){
            float f=t*(2.23f+.74f*noise(i+13))+i*.618034f;
            int k=Mth.floor(f)*71+i*61;
            float u=f-Mth.floor(f),p=Mth.sin(Mth.PI*u);
            boolean orange=i%3!=0;
            float axis=yaw+Mth.TWO_PI*noise(k+4);
            float r=(.313f+.24f*u)*scale;
            float x=r*Mth.cos(axis),z=r*Mth.sin(axis);
            float y=height*(.087f+.68f*noise(k+9)+.24f*u);
            float size=scale*(.155f+.195f*noise(k+30));
            float angle=3.1f*noise(k+7)+.95f*u;
            sprite(out,orange?59:58,x,y,z,size*.34f,size,angle,fade*p*.89f);
            sprite(out,orange?63:62,x,y,z,size*.61f,size*.69f,angle,fade*p*p);
        }
        for(int i=0;i<(near?18:7);i++) {
            float f=t*(1.5f+noise(i+101)*1.35f)+i*.4142f;
            int k=Mth.floor(f)*197+31*i;
            float u=f-Mth.floor(f);
            float axis=yaw+Mth.TWO_PI*noise(k+20);
            float r=scale*(.27f+u*(.38f+.48f*noise(k+22)));
            float y=height*(.05f+.71f*noise(k+9)+.28f*u);
            float w=scale*(.029f+.065f*noise(k+17));
            float angle=axis+u*1.5f;
            int tile=i%3==0?52+(k&3):61;
            sprite(out,tile,r*Mth.cos(axis),y,r*Mth.sin(axis),w,w*.92f,angle,fade*Mth.sin(Mth.PI*u));
        }
    }

    // A pair of rising crests crosses the body during each surge of green fire.
    private static void core(FlowSprites out, FlowView view,
            float t,float yaw,float height,float scale,float fade,boolean near) {
        float cycle=t/1.6f;
        float phase=(cycle-Mth.floor(cycle))*1.6f;
        float intensity=.18f+.82f*ease((1.21f-phase)/.45f);
        intensity+=.82f*ease((phase-1.32f)/.28f);

        // Anchor the streaks on an elliptical shell, narrowing it above the shoulders.
        for(int i=0;i<8;i++){
            float a=yaw+i*Mth.TWO_PI/8;
            float dx=Mth.cos(a)*.65f,dz=Mth.sin(a)*.46f;
            float side=dx*view.right.x+dz*view.right.z;
            float strength=ease((Math.abs(side)-.08f)*2.55f);
            if(strength<.01f)continue;
            for(int strand=0;strand<(near?3:2);strand++){
                float f=t*(1.16f+.26f*noise(17*i+9))+i*.387f+(float)strand/(near?3:2);
                float u=f-Mth.floor(f);
                float pulse=ease(u*6)*ease((1-u)*5);
                float upper=ease((u-.66f)*3);
                float radius=scale*(.95f+.118f*Mth.sin(i+8*u)-.44f*upper);
                float x=dx*radius,z=dz*radius;
                float y=height*(-.065f+1.28f*u);
                float lean=side*(1.56f*upper-.21f+.18f*Mth.sin(i*3+u*6));
                float width=scale*(.152f+.105f*noise(i*79+strand*47));
                float length=scale*(.268f+.28f*noise(i+strand*71));
                float alpha=fade*intensity*strength*pulse;
                int tile=68+Math.floorMod(Mth.floor(t*20)+i*5+strand*7,12);
                float roll=side<0?Mth.PI:0;
                out.draw(tile/10,tile%10,x,y,z,width,length,lean+roll,alpha);
                if(near && strand!=2)
                    sprite(out,56,x,y,z,width*1.48f,length,lean,alpha*.62f);
            }
        }
        if(phase>=.315f && phase<.60f)
            crest(out,view,(phase-.315f)/.285f,yaw,height,scale,fade);
        if(phase>=.865f && phase<1.22f)
            crest(out,view,(phase-.865f)/.355f,yaw,height,scale,fade);
    }

    private static void crest(FlowSprites out, FlowView view,float u,float yaw,
                              float height,float scale,float fade) {
        int frame=Math.min(11,Mth.floor(u*12));
        float alpha=fade*ease(u*6)*ease((1-u)*4);
        float y=height*(.04f+.88f*ease(u*1.32f));
        float half=height*(.36f+.14f*Mth.sin(u*Mth.PI)-.13f*u);
        // Project the one central flash onto the near surface of the body.
        // Moving along the view axis keeps it centered at oblique camera angles.
        float front=Math.abs(Mth.cos(yaw)*view.right.x+Mth.sin(yaw)*view.right.z);
        float depth=scale*(.54f-.21f*front*front);
        float x=view.towardCamera.x*depth,z=view.towardCamera.z*depth;
        float mid=y+view.towardCamera.y*depth;
        float width=scale*(.57f+.18f*front)*(.80f+.20f*ease(u*3));
        float lean=.085f*Mth.sin(u*Mth.TWO_PI);
        int tile=56+frame;
        out.draw(tile/COLUMNS,tile%COLUMNS,x,mid,z,width,half,lean,alpha);
        tile=88+frame;
        out.draw(tile/COLUMNS,tile%COLUMNS,x,mid,z,width,half,lean,alpha*.9f);
    }

    private static float ease(float t) {
        t=Mth.clamp(t,0,1);
        return t*t*(3-2*t);
    }

    private static float noise(int k) {
        k=(k^(k>>>16))*0x7feb352d;
        k=(k^(k>>>15))*0x846ca68b;
        return (k>>>8)*0x1.0p-24f;
    }

    private static void sprite(FlowSprites out,int tile,float x,float y,float z,
                               float w,float h,float angle,float alpha) {
        if(tile>=56)tile+=24; // Original eight light sprites now occupy row 8.
        out.draw(tile/COLUMNS,tile%COLUMNS,x,y,z,w,h,angle,alpha);
    }
}
