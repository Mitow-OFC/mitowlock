import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

// Run with Java 17 and a destination PNG. No source images or frame data.
public final class DrawGodspeed {
    static final int N=256;
    static final Random rnd=new Random(160591);
    static final double[] ink=new double[N*N];
    static double sat(double v){return max(0,min(1,v));}
    static double mix(double a,double b,double t){return a+t*(b-a);}
    static double jitter(double r){return r*(2*rnd.nextDouble()-1);}
    static int rgba(double r,double g,double b,double a) {
        return ((int)(255*sat(a))<<24)|((int)(255*sat(r))<<16)|((int)(255*sat(g))<<8)|(int)(255*sat(b));
    }

    // Subdivide a stroke in its local normal direction. Thickness drops off on the forks.
    static void stroke(double x,double y,double X,double Y,double w,double W,double rough,int depth){
        double dx=X-x,dy=Y-y,len=hypot(dx,dy);
        if(depth>0 && len>4){
            double u=.51+jitter(.17), d=jitter(rough);
            double a=mix(x,X,u)-dy*d,b=mix(y,Y,u)+dx*d;
            double m=mix(w,W,u)*(.99+jitter(.35));
            stroke(x,y,a,b,w,m,rough*.83,depth-1);
            stroke(a,b,X,Y,m,W,rough*.83,depth-1);
            return;
        }
        double pad=max(w,W)+2;
        for(int j=max(0,(int)(min(y,Y)-pad));j<min(N,max(y,Y)+pad);j++)
            for(int i=max(0,(int)(min(x,X)-pad));i<min(N,max(x,X)+pad);i++){
                double t=sat(((i-x)*dx+(j-y)*dy)/max(.001,len*len));
                double d=hypot(x+t*dx-i,y+t*dy-j);
                ink[j*N+i]=max(ink[j*N+i],sat(.5+(mix(w,W,t)-d)*.86));
            }
    }

    static void discharge(int tile){
        boolean outer=tile<16, plasma=tile>=16 && tile<32;
        int steps=outer?10:plasma?17:8;
        int strands=outer?1:plasma?5:1;
        for(int s=0;s<strands;s++){
            double x=outer?49:128+jitter(44), y=226+jitter(9);
            double lean=jitter(45), bulge=110+jitter(39), w=0;
            double phase=jitter(PI);
            for(int i=1;i<=steps;i++){
                double u=(double)i/steps, f=sin(u*PI);
                double X=outer?49+lean*u+bulge*f+f*(jitter(29)+21*sin(u*10+phase)):
                        128+lean*(u-.5)+sin(u*8+phase)*(plasma?43:32)+jitter(plasma?27:34);
                double Y=227-204*u+jitter(13);
                double W=(outer?3.8:plasma?2.35:1.6)*sqrt(f)*(.95+jitter(.68));
                stroke(x,y,X,Y,w,W,plasma?.37:.24,4);
                if(rnd.nextDouble()<.42){
                    double a=X+jitter(62), b=Y-16+jitter(33);
                    stroke(X,Y,a,b,W*.49,.05,.31,4);
                    stroke(a,b,a+jitter(22),b+jitter(18),.45,.03,.33,2);
                }
                if(outer && i>1 && i<steps)
                    stroke(x,y,X,Y,w*.33,W*.25,.53,3);
                x=X;y=Y;w=W;
            }
        }
        if(plasma)for(int i=0;i<83;i++){
            double x=128+jitter(95), y=126+jitter(95);
            stroke(x,y,x+jitter(4),y-rnd.nextDouble()*8,.25+rnd.nextDouble()*1.25,0,0,0);
        }
    }

    static double[] blur(double[] in,int radius){
        double[] out=new double[in.length];
        for(int pass=0;pass<4;pass++){
            for(int y=0;y<N;y++){
                double sum=0;
                for(int x=-radius;x<N;x++){
                    if(x+radius<N)sum+=in[y*N+x+radius];
                    if(x>radius)sum-=in[y*N+x-radius-1];
                    if(x>=0)out[x*N+y]=sum/(2*radius+1);
                }
            }
            in=out;
            if(pass<3)out=new double[in.length];
        }
        return in;
    }

    static int pixel(int n,int i,int j,double[] tight,double[] wide){
        double x=(i-127.5)/123,y=(j-127.5)/123;
        double d=x*x+y*y, r=sqrt(d),theta=atan2(y,x);
        double edge=sat((1-abs(x))*7)*sat((1-abs(y))*7);
        if(n<48){
            int k=j*N+i;
            double c=ink[k], h=tight[k], g=wide[k];
            double a=edge*(c+.84*h+1.47*g);
            double white=sat(.94*c+.44*h);
            if(n<16 || n>=24 && n<32 || n>=40)
                return rgba(.035+white,.68+.39*h+.34*c,1,a);
            if(n<24 || n<36)
                return rgba(1,.13+.53*h+.77*c,.015+.89*white,a);
            return rgba(.68+.35*white,.12+.82*white,1,a);
        }
        if(n<52){
            double cap=sat((.8-abs(y)+.06*sin(j*.49+n))*8);
            double line=pow(.5+.5*cos(j*1.23+n),6);
            return rgba(.27+.64*line,.93,1,edge*cap*exp(-2.7*x*x)*(.19+.71*line)*(.74+.26*sin(j*1.7)));
        }
        if(n<=53){
            double ring=n==52?.68:.67+.076*max(-1,min(1,4*cos(10*theta)));
            double dist=abs(r-ring);
            double a=exp(-dist*dist*640)+.57*exp(-dist*13);
            if(n==53)a+=.78*exp(-pow((r-.43)*33,2));
            return rgba(.12+.65*a,1,1,edge*a);
        }
        if(n==63) return rgba(.32+.58*exp(-y*y*130),1,1,exp(-y*y*135)+.49*exp(-y*y*9));
        double g=exp(-d*5.5);
        if(n>=57&&n<60)g=exp(-x*x*11-y*y*3)*(.47+.7*sat((.7-r)*5));
        if(n>=60)g+=exp(-abs(x)*63-abs(y)*3)+exp(-abs(y)*74-abs(x)*4);
        return switch(n%3){
            case 0 -> rgba(.06+g,1,1,g*edge);
            case 1 -> rgba(1,.32+.75*g,.015+g,g*edge);
            default -> rgba(.66+.45*g,.14+.85*g,1,g*edge);
        };
    }
    public static void main(String[] args)throws Exception{
        BufferedImage atlas=new BufferedImage(N*8,N*8,BufferedImage.TYPE_INT_ARGB);
        for(int n=0;n<64;n++){
            Arrays.fill(ink,0);
            if(n<48)discharge(n);
            double[] a=blur(ink,4), b=blur(ink,16);
            for(int y=0;y<N;y++)for(int x=0;x<N;x++)
                atlas.setRGB(n%8*N+x,n/8*N+y,pixel(n,x,y,a,b));
        }
        ImageIO.write(atlas,"png",new File(args[0]));
    }
}
