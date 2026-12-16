import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

// Original cel-animation shapes. Run with Java 17 and the destination PNG as the sole argument.
public final class DrawCrown {
    static final int N=256;
    static double sat(double x) {return max(0,min(1,x));}
    static double smooth(double x){x=sat(x);return x*x*(3-2*x);}
    static double sq(double x){return x*x;}
    static int rgba(double r,double g,double b,double a) {
        return (int)(255*sat(a))<<24|(int)(255*sat(r))<<16|(int)(255*sat(g))<<8|(int)(255*sat(b));
    }
    static Path2D path(double x,double y,double... points) {
        Path2D p=new Path2D.Double();
        p.moveTo(x,y);
        for(int i=0;i<points.length;i+=6)
            p.curveTo(points[i],points[i+1],points[i+2],points[i+3],points[i+4],points[i+5]);
        p.closePath();
        return p;
    }
    // Two sets of split tongues, plus thin crescents shed from their edges.
    static Path2D shape(int id) {
        return switch(id){
            case 0 -> path(42,215,
                69,180,2,148,60,104, 45,132,53,151,81,147,
                111,141,28,82,110,32, 81,85,163,97,150,13,
                200,56,130,111,191,96, 202,92,222,74,203,52,
                257,80,212,117,185,137, 168,159,175,184,225,154,
                202,195,170,167,146,221, 146,172,80,200,97,236,
                76,208,90,186,42,215);
            case 1 -> path(16,164,
                39,90,100,144,74,65, 127,105,142,69,104,32,
                198,80,80,144,186,108, 208,100,188,54,229,44,
                208,67,254,113,191,141, 147,157,156,176,196,168,
                166,232,125,156,89,226, 95,188,49,209,27,187,
                115,202,75,95,16,164);
            case 2 -> path(42,210,
                92,182,30,129,129,87, 110,131,184,112,187,37,
                222,172,65,122,107,217, 80,185,58,208,42,210);
            default -> path(22,175,
                79,144,64,31,231,78, 112,70,127,165,22,175);
        };
    }

    // Unsigned distance from the nearest moving flame boundary.
    static void distance(float[] d){
        for(int order=1;order>=-1;order-=2){
            for(int y=0;y<N;y++)for(int x=0;x<N;x++){
                int p=order==1?y*N+x:N*N-1-y*N-x;
                if(x>0)d[p]=min(d[p],d[p-order]+1);
                if(y>0){
                    d[p]=min(d[p],d[p-order*N]+1);
                    if(x>0)d[p]=min(d[p],d[p-order*(N+1)]+1.414f);
                    if(x<N-1)d[p]=min(d[p],d[p-order*(N-1)]+1.414f);
                }
            }
        }
    }
    static void flame(BufferedImage out,int tile) {
        boolean small=tile>=48, hot=small?tile%2==1:tile>=24;
        int kind=small?2+(tile-48)/4:(tile/12)%2;
        double age=small?.27+.20*((tile/2)%2):(tile%12)/11.;
        double decay=smooth((age-.36)/.72);
        BufferedImage stencil=new BufferedImage(N*2,N*2,BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g=stencil.createGraphics();
        g.scale(2,2);
        g.setColor(Color.WHITE);
        g.fill(shape(kind));
        if(kind==0) {
            g.fill(path(120,196, 164,147,219,130,231,177,
                    246,221,191,222,194,197, 211,213,222,184,206,178,
                    174,160,167,225,120,196));
            g.setColor(Color.BLACK);
            g.fill(path(45,131, 57,152,110,161,131,120,
                    139,162,86,189,45,131));
        } else if(kind==1) {
            g.fill(path(148,89, 153,41,221,18,193,77,
                    187,53,158,69,142,133, 140,117,144,109,148,89));
            g.setColor(Color.BLACK);
            g.fill(path(210,160, 206,124,158,124,123,157,
                    136,135,182,101,223,136, 228,156,225,166,210,160));
        }
        g.dispose();
        boolean[] inside=new boolean[N*N];
        float[] d=new float[N*N];
        double time=age*5.2+kind*1.5;
        for(int j=0;j<N;j++)for(int i=0;i<N;i++){
            double x=i-128,y=j-128;
            double f=exp(-(x*x+y*y)/9800);
            double bend=(age-.32)*2.74*f;
            if(!small) {
                double swirl=3.95*exp(-(sq(x-61)+sq(y-39))/1230)*(1-age*.5);
                double xx=x-61,yy=y-39;
                x=61+cos(swirl)*xx-sin(swirl)*yy;
                y=39+sin(swirl)*xx+cos(swirl)*yy;
            }
            double u=x*cos(bend)-y*sin(bend),v=x*sin(bend)+y*cos(bend);
            double a=128+u+9*sin(.064*v+time)+3.3*sin(.122*u+.092*v-time);
            double b=128+v+7*cos(.068*u+time*.83)+4*sin(.13*v+.061*u+time);
            boolean full=a>0 && b>0 && a<256 && b<256 && stencil.getRaster().getSample((int)(a*2),(int)(b*2),0)>0;
            if(full && !small) {
                // Growing holes split the tips off and leave isolated curling embers.
                for(int k=0;k<16;k++){
                    double r=decay*(34+10*cos(k*17.1));
                    double cx=128+(36+23*(k%4))*cos(k*2.4+age*.73);
                    double cy=128+(35+21*(k%4))*sin(k*2.4+age*.73);
                    if(sq(a-cx)+sq(b-cy)<r*r){full=false;break;}
                }
            }
            int p=j*N+i;
            inside[p]=full;
            d[p]=1024;
            if(i>0 && inside[p-1]!=full)d[p-1]=d[p]=0;
            if(j>0 && inside[p-N]!=full)d[p-N]=d[p]=0;
        }
        distance(d);
        for(int j=0;j<N;j++)for(int i=0;i<N;i++) {
            int p=j*N+i;
            double dist=(inside[p]?1:-1)*(d[p]+.5);
            double weight=(kind>=2?.43:1)*(.87+.26*sin(.056*j+time)+.28*cos(.068*i+time));
            double core=smooth((dist-(10+13*decay)*weight+1)/2.2);
            double white=smooth((dist-12*weight)/12);
            double black=hot?0:1-smooth((dist-(2.7+9*decay)*weight+.75)/2);
            double a=smooth((dist+1.3)/2.6);
            double bloom=.68*exp(min(0,dist)/11.)*(1-decay*.92);
            double r=hot?1:core*(.11+.50*white);
            double green=hot?.22+.49*core+.19*white:1-.99*black;
            double blue=hot?.022+.08*core+.28*white:.026+.48*core+.30*white;
            double alpha=a+bloom*(1-a);
            double edge=smooth(min(min(i,255-i),min(j,255-j))/12.);
            if(!hot && dist<0)green=1;
            if(hot && dist<0)green=.087;
            out.setRGB(tile%10*N+i,tile/10*N+j,rgba(r,green,blue,alpha*edge));
        }
    }
    static int light(int tile,double x,double y) {
        double r=x*x+y*y, falloff=exp(-5.6*r), a=falloff;
        double edge=smooth(7*(1-max(abs(x),abs(y))));
        boolean hot=tile%2==1;
        if(tile>=58 && tile<60) a=exp(-6*sq(x+.6*y*y)-3*y*y);
        if(tile>=60) a=exp(-18*r)+.54*falloff;
        if(tile>=62) a+=exp(-65*abs(x)-3*abs(y))+.6*exp(-61*abs(y)-4*abs(x));
        return hot?rgba(1,.07+.63*a,.04+.26*a,a*edge):rgba(.02+.22*a,1,.07+.31*a,a*edge);
    }
    // At ignition the orange crest is closed. The inner arch overtakes the
    // center as the two trailing points separate, leaving a hollow flame.
    static void crest(BufferedImage out,int frame) {
        double t=frame/11.;
        double open=smooth((t-.19)/.73);
        double top=136-73*open;
        double left=97-51*open;
        Path2D p=new Path2D.Double();
        p.moveTo(128,14);
        p.curveTo(113,103,87,83,73,53);
        p.curveTo(81,98,80,132,17,81+23*t);
        p.curveTo(44,135,57,152,left,238);
        p.curveTo(99-50*open,188-66*open,104-12*open,top-1,128,top);
        p.curveTo(152+12*open,top-1,157+50*open,188-66*open,256-left,238);
        p.curveTo(199,152,212,135,239,81+23*t);
        p.curveTo(176,132,175,98,183,53);
        p.curveTo(169,83,143,103,128,14);
        p.closePath();

        BufferedImage mask=new BufferedImage(N*2,N*2,BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D brush=mask.createGraphics();
        brush.scale(2,2);
        brush.setColor(Color.WHITE);
        brush.fill(p);
        brush.dispose();
        boolean[] inside=new boolean[N*N];
        float[] d=new float[N*N];
        for(int y=0;y<N;y++)for(int x=0;x<N;x++){
            double u=x+5*sin(y*.082+8*t)+2*cos(.09*(x+y)-15*t)+4*sin(y*.031+5*t);
            double v=y+7*sin(.078*x-12*t)+3*cos(.16*x+5*t)+4*sin(.04*(x-y)+3*t);
            boolean full=u>=0&&v>=0&&u<N&&v<N&&mask.getRaster().getSample((int)(2*u),(int)(2*v),0)>0;
            int k=y*N+x;
            inside[k]=full;
            d[k]=1000;
            if(x>0&&inside[k-1]!=full)d[k-1]=d[k]=0;
            if(y>0&&inside[k-N]!=full)d[k-N]=d[k]=0;
        }
        distance(d);
        for(int y=0;y<N;y++)for(int x=0;x<N;x++){
            int k=y*N+x;
            double z=(inside[k]?1:-1)*(d[k]+.5);
            double edge=smooth(min(min(x,y),min(255-x,255-y))/16.);
            double line=exp(-sq(z/1.37));
            double heat=smooth((z+2)/16);
            double spark=0;
            for(int j=0;j<5;j++){
                double dx=abs(x-128-(j-2)*42-5*sin(t*12+j));
                double dy=abs(y-118+42*cos((j-2)*1.7)-12*sin(j+7*t));
                double star=sqrt(dx/14)+sqrt(dy/31);
                spark=max(spark,smooth((1.26-star)*4));
            }
            double rim=sat(line+.87*spark);
            double a=smooth((z+2)*.7)*(.54+.23*heat)+rim;
            double glow=.74*exp(-abs(z)/12.)+.27*exp(-abs(z)/24.);
            int n=56+frame;
            out.setRGB(n%10*N+x,n/10*N+y,rgba(1,.10+.38*heat+.87*rim,.012+.45*rim,a*edge));
            n=88+frame;
            out.setRGB(n%10*N+x,n/10*N+y,rgba(1,.08+.23*line+.49*spark,.01+.19*rim,(glow+spark)*edge));
        }
    }

    // A green jet has a curved, nearly white filament with a split neon fringe.
    static void jet(BufferedImage out,int frame){
        double phase=2*PI*frame/12;
        int n=68+frame;
        for(int j=0;j<N;j++)for(int i=0;i<N;i++){
            double x=(i-127.5)/123, y=(j-127.5)/123;
            double tip=sat(1-y*y);
            double bend=.34*tip+.065*sin(6*y+phase)+.032*cos(11*y+phase);
            double w=.085+.145*tip+.036*sin(10*y+phase*2);
            double dist=abs(x-bend);
            double core=exp(-sq(dist/(.016+.048*tip)));
            double beam=exp(-sq(dist/w));
            double halo=exp(-sq(dist/(w*2.8)));
            double shard=exp(-sq((x-bend+.26+.16*y)/.055)-sq((y-.32*sin(phase))/.46));
            double a=(.48*halo+.88*beam+.64*shard)*smooth(tip*1.7);
            double edge=smooth((1-abs(x))*5);
            out.setRGB(n%10*N+i,n/10*N+j,rgba(.025+.22*beam+.74*core,1,.025+.15*beam+.66*core,a*edge));
        }
    }
    public static void main(String[] args)throws Exception {
        BufferedImage out=new BufferedImage(10*N,10*N,BufferedImage.TYPE_INT_ARGB);
        for(int n=0;n<56;n++)flame(out,n);
        for(int n=56;n<64;n++)for(int j=0;j<N;j++)for(int i=0;i<N;i++)
            out.setRGB((n-56)*N+i,8*N+j,light(n,(i-127.5)/124,(j-127.5)/124));
        for(int f=0;f<12;f++) {crest(out,f);jet(out,f);}
        ImageIO.write(out,"png",new File(args[0]));
    }
}
