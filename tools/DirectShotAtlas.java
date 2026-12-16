import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import static java.lang.Math.*;

/** Analytic masks, packed once. No capture frames or Minecraft particles. */
class DirectShotAtlas {
    static double gauss(double d){return exp(-d*d);}
    static double hash(int x,int y){double n=sin(x*19.761+y*72.391)*43758.547;return n-floor(n);}
    static double noise(double x,double y){
        int i=(int)floor(x),j=(int)floor(y);double u=x-i,v=y-j;
        u=u*u*(3-2*u);v=v*v*(3-2*v);
        return (hash(i,j)*(1-u)+hash(i+1,j)*u)*(1-v)+(hash(i,j+1)*(1-u)+hash(i+1,j+1)*u)*v;
    }
    static double mask(int tile,double x,double y){
        double r=hypot(x,y),theta=atan2(y,x),u=abs(x),v=abs(y),p=(x+1)*.5;
        double edge=min(1,16*(1-max(u,v)));
        double n=noise(x*4+tile,y*5)*.57+noise(x*13,y*11)*.29+noise(x*26,y*28)*.14;
        double a=switch(tile){
            case 0 -> gauss(2.4*r)*.92+gauss(6*r)*.45;
            case 1 -> gauss(10*r)+gauss(5*r)*.37+gauss(35*x*y)*pow(1-min(1,r),1.28)*1.7;
            case 2 -> gauss((y+.12*sin(x*3))*6)*pow(1-u,.36)*1.5;
            case 3 -> gauss((r-.75)*32)*(.51+.48*sin(theta*3))+.26*gauss((r-.75)*10);
            case 4 -> max(0,(n-.21)*1.9)*gauss(r*1.9);
            case 5 -> gauss((r-.72-.085*sin(3*theta)-.04*sin(theta*8))*38)*(.8+.5*sin(4*theta));
            case 6,7 -> {
                double j=.55*(noise(x*5,tile)+.48*noise(x*13,tile)+.19*noise(x*37,tile)-.76);
                yield gauss((y-j)*33)*1.32+.5*gauss((y-j)*9);
            }
            case 8,9,10,11 -> {
                double w=(.06+pow(1-p,.74)*.75)*min(1,5*p);
                double f=x*4.6+tile*17;
                double wiggle=.20*sin(f)+.075*sin(2.8*f)+.12*(n-.5);
                double d=abs(y-wiggle)/w;
                double tear=noise(5*p,13*y+sin(f)*1.9+tile)*.5+n*.5;
                yield (min(1,max(0,(tear+.24-d)*10))+.35*gauss(d*1.7))*min(1,p*5);
            }
            case 12 -> gauss(3*y);
            default -> 0;
        };
        return min(1,max(0,a*edge));
    }
    public static void main(String[] args)throws Exception{
        var image=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);
        for(int tile=0;tile<13;tile++)for(int y=0;y<256;y++)for(int x=0;x<256;x++){
            int a=(int)round(255*mask(tile,(x-127.5)/128,(y-127.5)/128));
            image.setRGB(tile%4*256+x,tile/4*256+y,(a<<24)|0xffffff);
        }
        ImageIO.write(image,"png",new File(args[0]));
    }
}
