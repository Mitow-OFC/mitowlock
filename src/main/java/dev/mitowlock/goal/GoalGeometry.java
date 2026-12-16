package dev.mitowlock.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Local coordinates in blocks. Origin at the mouth, positive Z into the net. */
public final class GoalGeometry {
    public static final double HALF = 7.55;
    public static final int REAR = 6;
    public record Panel(AABB bounds, int axis) {}
    private static final List<Panel> panels = new ArrayList<>();
    public static final List<Cell> CELLS = build();
    public static final List<Panel> PANELS = List.copyOf(panels);
    public static final List<Cell> BOARD = board();

    public record Cell(BlockPos offset, VoxelShape[] shapes) {
        public VoxelShape shape(Direction d) { return shapes[d.get2DDataValue()]; }
        public BlockPos at(BlockPos root, Direction d) {
            return root.relative(d, offset.getZ()).relative(d.getCounterClockWise(), offset.getX()).above(offset.getY());
        }
    }

    public static Vec3 local(BlockPos root, Direction d, Vec3 p) {
        double dx=p.x-root.getX()-.5, dz=p.z-root.getZ()-.5;
        return new Vec3(dx*d.getStepZ()-dz*d.getStepX(),p.y-root.getY(),
                dx*d.getStepX()+dz*d.getStepZ()+REAR);
    }

    // Parametric fit to the bowed cords of Gol_Estadio, shared by contact and collision.
    public static double height(double x, double z) {
        double u=Math.min(1,x*x/(HALF*HALF));
        double t=Math.min(1,Math.max(0,z/(5.71+.29*u)));
        return 5.895+(.44*u-.555)*t-(1.73+.13*u)*t*(1-t);
    }
    public static double back(double x,double y) {
        double u=Math.min(1,x*x/(HALF*HALF));
        double t=Math.min(1,Math.max(0,y/(5.34+.44*u)));
        return 6+.125*t-(.415-.29*u)*t*t;
    }

    private static List<Cell> build() {
        Map<BlockPos,List<AABB>> map=new LinkedHashMap<>();
        map.put(new BlockPos(0,0,REAR),new ArrayList<>());
        double r=1.725/16;
        add(map,-HALF-r,6-2*r,-r,HALF+r,6,r);
        for(int side:new int[]{-1,1}){
            double x=side*HALF;
            add(map,x-r,0,-r,x+r,6-2*r,r);
            add(map,x-.08625,0,.1025,x+.08625,.1725,3.85);
            x=side*8.55;
            add(map,x-.09,0,7.878,x+.09,6.4625,8.06);
            // Approximate each taut support in short, narrow steps.
            for(int k=0;k<12;k++){
                double t=k/12.0, b=(k+1)/12.0;
                double y=5.78+.53*t-1.08*t*(1-t), y1=5.78+.53*b-1.08*b*(1-b);
                add(map,side*(HALF+t)-side*.025,Math.min(y,y1)-.025,6+1.97*t,
                        side*(HALF+b)+side*.025,Math.max(y,y1)+.025,6+1.97*b);
            }
            // Net sides bow outward slightly, except along the fixed edge.
            for(int z=0;z<=6;z++){
                double l=Math.max(.05,z-.5), h=Math.min(6.04,z+.5);
                double sx=side*(HALF+.038*Math.sin(z*Math.PI/6));
                panel(map,0,sx-.047,0,l,sx+.047,height(HALF,z)+.048,h);
            }
        }
        for(int i=-8;i<=8;i++){
            double l=Math.max(-HALF,i-.5), h=Math.min(HALF,i+.5), x=(l+h)*.5;
            for(int j=0;j<6;j++){
                double z0=back(x,j), z1=back(x,j+1);
                panel(map,2,l,j,Math.min(z0,z1)-.044,h,Math.min(j+1,height(x,6)+.045),Math.max(z0,z1)+.044);
            }
            for(int z=0;z<=6;z++){
                double start=Math.max(z-.5,.05), end=Math.min(z+.5,back(x,6)+.035);
                double y0=height(x,start), y1=height(x,end);
                panel(map,1,l,Math.min(y0,y1)-.045,start,h,Math.max(y0,y1)+.045,end);
            }
        }
        return bake(map,REAR);
    }

    private static void panel(Map<BlockPos,List<AABB>> map,int axis,double x,double y,double z,double xx,double yy,double zz){
        panels.add(new Panel(new AABB(x,y,z,xx,yy,zz),axis));
        add(map,x,y,z,xx,yy,zz);
    }

    private static List<Cell> board(){
        Map<BlockPos,List<AABB>> map=new LinkedHashMap<>();
        map.put(BlockPos.ZERO,new ArrayList<>());
        // The even-width screen is centered on a block edge. The two struts
        // slope back from the top of the housing to the floor.
        add(map,-6.5,0,0,5.5,6.75,5.4/16);
        for(int side:new int[]{-1,1}){
            double x=side*94.0/16-.5;
            for(int i=0;i<32;i++){
                double a=i/32., b=(i+1)/32.;
                add(map,x-.045,Math.max(0,(103.4-102.9*b)/16-.04),(5.04+90.46*a)/16-.04,
                        x+.045,(103.4-102.9*a)/16+.04,(5.04+90.46*b)/16+.04);
            }
            add(map,x-.09,6.38,.32,x+.09,6.55,.46);
            add(map,x-.105,0,5.883,x+.105,.196,6.045);
        }
        return bake(map,0);
    }

    private static List<Cell> bake(Map<BlockPos,List<AABB>> map,int rear){
        List<Cell> cells=new ArrayList<>();
        for(var e:map.entrySet()){
            VoxelShape[] shapes=new VoxelShape[4];
            for(Direction d:Direction.Plane.HORIZONTAL){
                VoxelShape shape=Shapes.empty();
                for(AABB a:e.getValue()) {
                    shape=Shapes.or(shape,Shapes.create(new AABB(rotate(a.minX,a.minY,a.minZ,d),
                            rotate(a.maxX,a.maxY,a.maxZ,d))));
                }
                shapes[d.get2DDataValue()]=shape;
            }
            cells.add(new Cell(e.getKey().offset(0,0,-rear),shapes));
        }
        return List.copyOf(cells);
    }
    private static Vec3 rotate(double x,double y,double z,Direction d) {
        return new Vec3(.5+x*d.getStepZ()+z*d.getStepX(), y,.5-x*d.getStepX()+z*d.getStepZ());
    }
    private static void add(Map<BlockPos,List<AABB>> cells, double x,double y,double z,double xx,double yy,double zz) {
        AABB b=new AABB(x,y,z,xx,yy,zz);
        for(int i=(int)Math.floor(b.minX+.5);i<b.maxX+.5;i++)
            for(int j=(int)Math.floor(b.minY);j<b.maxY;j++)
                for(int k=(int)Math.floor(b.minZ+.5);k<b.maxZ+.5;k++){
                    AABB clip=b.move(-i,-j,-k).intersect(new AABB(-.5,0,-.5,.5,1,.5));
                    if(Math.min(clip.getXsize(),Math.min(clip.getYsize(),clip.getZsize()))<1e-6)continue;
                    cells.computeIfAbsent(new BlockPos(i,j,k),key->new ArrayList<>()).add(clip);
                }
    }
}
