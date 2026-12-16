import java.awt.*;
import java.awt.font.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.File;
import javax.imageio.ImageIO;

/** Offline atlas. Leave room around each outline for the two glow radii. */
class ScoreGlyphs {
    static BufferedImage blur(BufferedImage src,int radius) {
        float[] weights=new float[2*radius+1];
        float total=0;
        for(int i=-radius;i<=radius;i++)total+=weights[i+radius]=(float)Math.exp(-3.0*i*i/(radius*radius));
        for(int i=0;i<weights.length;i++)weights[i]/=total;
        BufferedImage tmp=new ConvolveOp(new Kernel(weights.length,1,weights)).filter(src,null);
        return new ConvolveOp(new Kernel(1,weights.length,weights)).filter(tmp,null);
    }
    public static void main(String[] args)throws Exception{
        var atlas=new BufferedImage(1024,768,BufferedImage.TYPE_INT_ARGB);
        var font=new Font("Arial Black",Font.PLAIN,180);
        var ctx=new FontRenderContext(null,true,true);
        for(int i=0;i<11;i++){
            var src=new BufferedImage(352,352,BufferedImage.TYPE_INT_ARGB);
            var g=src.createGraphics();
            g.translate(48,48);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.WHITE);
            if(i==0){
                var shape=new Area(new Ellipse2D.Double(50,40,156,176));
                shape.subtract(new Area(new Ellipse2D.Double(104,84,48,88)));
                g.fill(shape);
            }else if(i==10)g.fillRoundRect(50,91,156,74,6,6);
            else{
                var shape=font.createGlyphVector(ctx,""+i).getOutline();
                var r=shape.getBounds2D();
                g.translate(128,128);g.scale((i==1?104:150)/r.getWidth(),176/r.getHeight());
                g.translate(-r.getCenterX(),-r.getCenterY());g.fill(shape);
            }
            g.dispose();
            var core=blur(src,5);var near=blur(src,15);var far=blur(src,39);
            for(int y=0;y<256;y++)for(int x=0;x<256;x++){
                int a=Math.min(255,(int)((core.getRGB(x+48,y+48)>>>24)*.70+(near.getRGB(x+48,y+48)>>>24)*.52+(far.getRGB(x+48,y+48)>>>24)*.72));
                a=(int)(a*Math.min(1,Math.min(Math.min(x,255-x),Math.min(y,255-y))/18.0));
                atlas.setRGB(i%4*256+x,i/4*256+y,(a<<24)|0xffffff);
            }
        }
        ImageIO.write(atlas,"png",new File(args[0],"textures/scenery/score_digits.png"));
        var item=new BufferedImage(128,128,BufferedImage.TYPE_INT_ARGB);
        var g=item.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setColor(new Color(0x303443));g.fillRect(6,32,122,68);
        g.setColor(new Color(0xD3D6DC));g.fillRect(1,27,122,68);
        g.setColor(new Color(0x15161C));g.fillRect(5,31,114,60);
        for(int i=0;i<2;i++){
            int x=27+i*70;g.drawImage(atlas,x-26,33,x+26,89,0,0,256,256,null);
        }
        g.drawImage(atlas,50,50,74,76,512,512,768,768,null);
        g.dispose();
        ImageIO.write(item,"png",new File(args[0],"textures/item/scoreboard.png"));
    }
}
