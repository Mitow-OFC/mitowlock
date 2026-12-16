package dev.mitowlock.client.vfx;

import net.minecraft.util.Mth;
import java.util.List;

/** Analytical animation in local coordinates (+Z forward). Every frame can
 * be sampled independently, including between ticks during film export. */
final class DirectShot implements Effects.Effect {
    private static final int BLUE=0x005BFF,CYAN=0x00EFFF,ICE=0xAFFFFF,WHITE=0xFFFFFF;
    private static final List<String> VARIANTS=List.of("Original","Espiral");
    public String name(){return "Direct Shot";}
    public List<String> variants(){return VARIANTS;}
    static float noise(int i){
        int x=i*0x9E3779B9+0x51AC213;
        x^=x>>>16;x*=0x85EBCA6B;x^=x>>>13;
        return (x&65535)/65535f;
    }
    private static float ramp(float v){return Mth.clamp(v,0,1);}
    @Override public void draw(VfxBatch b,Effects.Frame frame){
        float t=frame.phase()*30;
        boolean helix=frame.variant()==1;
        if(t<9){
            float fade=ramp(t/1.4f)*ramp((9-t)/2.7f);
            float y=1.55f-.88f*ramp((t-5)/4);
            float z=.52f+.17f*Mth.sin(t*.4f);
            float r=.54f+.14f*Mth.sin(t*1.5f);
            b.sprite(0,0,y,z,1.95f,1.95f,0,CYAN,.93f*fade);
            for(int i=0;i<4;i++){
                float a=t*.51f+i*1.57f;
                float xx=r*Mth.cos(a),yy=r*Mth.sin(a);
                b.beam(6+i%2,xx,y+yy,z-.1f,-yy*.65f,y+xx*.7f,z+.2f,.4f,i%2==0?ICE:CYAN,fade);
                b.sprite(1,xx*.7f,y+yy*.7f,z,.26f,.33f,a*.1f,ICE,fade);
            }
            b.sprite(5,0,y,z,r*1.71f,r*1.71f,t*.44f,WHITE,fade);
        }
        if(frame.flash()&&t>=9 && t<10.55f)b.flash(t<9.8f?-1:1);
        float age=t-10.5f;
        if(age<0)return;
        float burst=ramp(age/1.7f)*ramp((9-age)/5.8f);
        float energy=ramp(age/.65f)*ramp((6-age)/3.2f);
        float advance=1-(float)Math.exp(-.25f*age);
        float z=.44f+advance*1.32f;
        b.sprite(0,0,.68f,z,4.2f,3.6f,0,CYAN,.92f*burst);
        b.sprite(0,0,.67f,z,2.8f,2.1f,0,WHITE,burst);
        for(int i=0;i<14;i++){
            float a=i*2.39996f,d=advance*(.64f+noise(i)*2.3f);
            float size=.38f+advance*(.76f+noise(i+7)*.72f);
            b.sprite(4,d*Mth.cos(a)*.62f,.16f+advance*.31f,d*(.58f+Mth.sin(a)*.4f),
                     size*1.45f,size*.92f,a*.21f,0xFFF3DF,.62f*ramp(age/4)*ramp((17-age)/10));
        }
        // Lens-like slashes at the contact, and a widening cone of torn energy.
        b.sprite(1,0,.8f,.12f,1.55f,4.1f,.08f,WHITE,energy);
        b.sprite(1,0,.81f,.23f,.68f,4.9f,-.13f,ICE,energy);
        b.sprite(3,0,.78f,.22f,.97f,2.85f,-.12f,CYAN,.44f*energy);
        int count=helix?20:49;
        for(int i=0;i<count;i++){
            float s=age-1.25f*noise(i+52);
            if(s<=0)continue;
            float life=5+noise(i+97)*4.5f;
            float f=ramp(s/life);
            if(f>=1)continue;
            float k=1-(1-f)*(1-f),a=i*2.39996f+(helix?k*5:0);
            float distance=(1.05f+noise(i+10)*2.43f)*k;
            float r=(.26f+noise(i+9)*1.72f)*k;
            float x=Mth.cos(a)*r,y=.54f+Mth.sin(a)*r*.78f+distance*.31f;
            float width=(.58f+noise(i+2)*1.05f)*(1-f*f);
            float len=.14f+noise(i+34)*.61f;
            float tip=.39f+distance;
            float visible=ramp(s/.75f)*ramp((1-f)*1.8f);
            b.beam(8+i%4,x*len,.49f+(y-.49f)*len,.26f+distance*len,x,y,tip,width*1.24f,BLUE,visible*.70f);
            b.beam(8+i%4,x*len,.49f+(y-.49f)*len,.3f+distance*len,x*.93f,y,tip-.09f,width,i%3==0?ICE:CYAN,visible);
            b.beam(2,x*len,.49f+(y-.49f)*len,.31f+distance*len,x*.8f,y,tip-.15f,width*.77f,WHITE,visible*.95f);
            b.sprite(0,x,y,tip,width*1.55f,width*1.55f,0,CYAN,visible*.54f);
        }
        // A soft white-hot core lies across the fractured outer fan.
        for(int i=0;i<15;i++){
            float k=noise(82+i),d=advance*(.7f+k*1.94f);
            float x=(noise(i+37)-.5f)*advance*1.45f;
            float y=.48f+d*(.17f+noise(i)*.54f);
            float w=.95f+.67f*noise(i+5);
            b.sprite(0,x,y,d,w*2.1f,w*1.55f,0,CYAN,burst*.42f);
            b.beam(8+i%4,x*.34f,.52f,.11f,x,y,d+.23f,w*.7f,ICE,burst*.71f);
            b.beam(2,x*.34f,.52f,.11f,x,y,d+.21f,w*.45f,WHITE,burst*.82f);
        }
        if(helix){
            for(int strand=0;strand<3;strand++){
                float x=0,y=.58f,prev=.22f;
                for(int j=1;j<=30;j++){
                    float k=j/30f,d=advance*4.8f*k,a=11*k+strand*2.0944f-age*.46f;
                    float r=advance*(.18f+1.05f*k);
                    float xx=Mth.sin(a)*r,yy=.58f+d*.16f+Mth.cos(a)*r;
                    float alpha=burst*ramp((1-k)*4);
                    b.beam(12,x,y,prev,xx,yy,.22f+d,.64f,CYAN,alpha);
                    b.beam(12,x,y,prev,xx,yy,.22f+d,.13f,WHITE,alpha);
                    x=xx;y=yy;prev=.22f+d;
                }
            }
        }
        for(int i=0;i<53;i++){
            float f=ramp((age-noise(i)*2.4f)/(6+noise(17+i)*11));
            if(f==0||f==1)continue;
            float a=i*2.39996f,r=(.62f+noise(i+58)*2.7f)*(float)Math.sqrt(f);
            float x=r*Mth.cos(a),y=.75f+f*(.36f+noise(i+80)*2.05f);
            float zz=.43f+r*Mth.sin(a)*1.22f;
            float size=(.15f+.78f*noise(i+99))*(1-f)*(.74f+.26f*Mth.sin(age*1.4f+i));
            float alpha=ramp(f*7)*ramp((1-f)*3);
            b.sprite(0,x,y,zz,size*1.5f,size*1.5f,0,CYAN,alpha*.65f);
            b.sprite(1,x,y,zz,size*1.15f,size,.04f,ICE,alpha);
        }
    }
}
