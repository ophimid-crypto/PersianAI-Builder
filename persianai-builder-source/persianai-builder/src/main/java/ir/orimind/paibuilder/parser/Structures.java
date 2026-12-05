package ir.orimind.paibuilder.parser;

import ir.orimind.paibuilder.engine.BuildJob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class Structures {
    public static BuildJob cube(BlockPos o, int w, int h, int d, BlockState b, boolean hollow) {
        BuildJob j = new BuildJob("مکعب " + w + "x" + h + "x" + d);
        for (int x=0;x<w;x++) for (int y=0;y<h;y++) for (int z=0;z<d;z++) {
            boolean inside = hollow && x>0 && x<w-1 && y>0 && y<h-1 && z>0 && z<d-1;
            if (!inside) j.put(o.offset(x,y,z), b);
        }
        return j;
    }

    public static BuildJob platform(BlockPos o, int w, int d, BlockState b) {
        BuildJob j = new BuildJob("سکو");
        for (int x=0;x<w;x++) for (int z=0;z<d;z++) j.put(o.offset(x,-1,z), b);
        return j;
    }

    public static BuildJob wall(BlockPos o, int len, int h, BlockState b) {
        BuildJob j = new BuildJob("دیوار");
        for (int x=0;x<len;x++) for (int y=0;y<h;y++) j.put(o.offset(x,y,0), b);
        return j;
    }

    public static BuildJob tower(BlockPos o, int size, int h, BlockState b) {
        BuildJob j = new BuildJob("برج");
        for (int y=0;y<h;y++) for (int x=0;x<size;x++) for (int z=0;z<size;z++)
            if (x==0||x==size-1||z==0||z==size-1) j.put(o.offset(x,y,z), b);
        for (int x=0;x<size;x++) for (int z=0;z<size;z++) j.put(o.offset(x,h,z), b);
        for (int x=0;x<size;x+=2) { j.put(o.offset(x,h+1,0), b); j.put(o.offset(x,h+1,size-1), b); }
        for (int z=0;z<size;z+=2) { j.put(o.offset(0,h+1,z), b); j.put(o.offset(size-1,h+1,z), b); }
        return j;
    }

    public static BuildJob bridge(BlockPos o, int len, int width, BlockState b) {
        BuildJob j = new BuildJob("پل");
        for (int x=0;x<len;x++) for (int z=0;z<width;z++) j.put(o.offset(x,0,z), b);
        for (int x=0;x<len;x++) { j.put(o.offset(x,1,-1), b); j.put(o.offset(x,1,width), b); }
        return j;
    }

    public static BuildJob tunnel(BlockPos o, int len, BlockState b) {
        BuildJob j = new BuildJob("تونل");
        for (int x=0;x<len;x++) for (int y=0;y<5;y++) for (int z=-2;z<=2;z++) {
            if (y==0||y==4||z==-2||z==2) j.put(o.offset(x,y,z), b);
            else j.put(o.offset(x,y,z), Blocks.AIR.defaultBlockState());
        }
        return j;
    }

    public static BuildJob sphere(BlockPos o, int r, BlockState b, boolean dome) {
        BuildJob j = new BuildJob(dome ? "گنبد" : "کره");
        for (int x=-r;x<=r;x++) for (int y=-r;y<=r;y++) for (int z=-r;z<=r;z++) {
            if (dome && y < 0) continue;
            double dist = Math.sqrt(x*x+y*y+z*z);
            if (dist <= r && dist >= r-1.2) j.put(o.offset(x, dome ? y : y+r, z), b);
        }
        return j;
    }

    public static BuildJob pyramid(BlockPos o, int base, BlockState b) {
        BuildJob j = new BuildJob("هرم");
        for (int y=0;y<(base+1)/2;y++) {
            int s = base - y*2;
            for (int x=0;x<s;x++) for (int z=0;z<s;z++) j.put(o.offset(x+y,y,z+y), b);
        }
        return j;
    }

    public static BuildJob fountain(BlockPos o, int size, BlockState b) {
        BuildJob j = new BuildJob("فواره");
        int r = size/2;
        for (int x=-r;x<=r;x++) for (int z=-r;z<=r;z++) {
            double d = Math.sqrt(x*x+z*z);
            if (d <= r) j.put(o.offset(x,0,z), b);
            if (d >= r-1 && d <= r) j.put(o.offset(x,1,z), b);
        }
        j.put(o.offset(0,1,0), b);
        j.put(o.offset(0,2,0), b);
        j.put(o.offset(0,3,0), Blocks.WATER.defaultBlockState());
        return j;
    }

    public static BuildJob well(BlockPos o, BlockState b) {
        BuildJob j = new BuildJob("چاه");
        for (int x=-1;x<=1;x++) for (int z=-1;z<=1;z++) if (x!=0||z!=0) {
            j.put(o.offset(x,0,z), b); j.put(o.offset(x,1,z), b);
        }
        j.put(o.offset(0,0,0), Blocks.WATER.defaultBlockState());
        for (int y=2;y<=3;y++) { j.put(o.offset(-1,y,0), Blocks.OAK_LOG.defaultBlockState()); j.put(o.offset(1,y,0), Blocks.OAK_LOG.defaultBlockState()); }
        for (int x=-1;x<=1;x++) j.put(o.offset(x,4,0), Blocks.OAK_PLANKS.defaultBlockState());
        return j;
    }

    public static BuildJob house(BlockPos o, int w, int d, int h, BlockState b) {
        BuildJob j = new BuildJob("خانه " + w + "x" + d);
        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        BlockState roof = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        for (int x=0;x<w;x++) for (int z=0;z<d;z++) j.put(o.offset(x,0,z), Blocks.SPRUCE_PLANKS.defaultBlockState());
        for (int y=1;y<h;y++) for (int x=0;x<w;x++) for (int z=0;z<d;z++) {
            if (x==0||x==w-1||z==0||z==d-1) j.put(o.offset(x,y,z), b);
            else j.put(o.offset(x,y,z), Blocks.AIR.defaultBlockState());
        }
        for (int y=1;y<h;y++) {
            j.put(o.offset(0,y,0), log); j.put(o.offset(w-1,y,0), log);
            j.put(o.offset(0,y,d-1), log); j.put(o.offset(w-1,y,d-1), log);
        }
        j.put(o.offset(w/2,1,0), Blocks.AIR.defaultBlockState());
        j.put(o.offset(w/2,2,0), Blocks.AIR.defaultBlockState());
        for (int x=2;x<w-2;x+=3) {
            if (x == w/2) continue;
            j.put(o.offset(x,2,0), Blocks.GLASS.defaultBlockState());
            j.put(o.offset(x,2,d-1), Blocks.GLASS.defaultBlockState());
        }
        int layers = Math.max(2, Math.min(w,d)/2);
        for (int y=0;y<layers;y++) {
            int x0 = -1+y, x1 = w-y, z0 = -1+y, z1 = d-y;
            if (x0 > x1 || z0 > z1) break;
            for (int x=x0;x<=x1;x++) for (int z=z0;z<=z1;z++)
                if (x==x0||x==x1||z==z0||z==z1) j.put(o.offset(x,h+y,z), roof);
        }
        int cx0 = -1+layers, cx1 = w-layers, cz0 = -1+layers, cz1 = d-layers;
        for (int x=cx0;x<=cx1;x++) for (int z=cz0;z<=cz1;z++) j.put(o.offset(x,h+layers,z), roof);
        j.put(o.offset(1,1,1), Blocks.TORCH.defaultBlockState());
        return j;
    }

    public static BuildJob castle(BlockPos o, int w, int d, BlockState b) {
        BuildJob j = new BuildJob("قلعه");
        int h = 8;
        for (int y=0;y<h;y++) for (int x=0;x<w;x++) for (int z=0;z<d;z++)
            if (x==0||x==w-1||z==0||z==d-1) j.put(o.offset(x,y,z), b);
        for (int x=0;x<w;x+=2) { j.put(o.offset(x,h,0), b); j.put(o.offset(x,h,d-1), b); }
        for (int z=0;z<d;z+=2) { j.put(o.offset(0,h,z), b); j.put(o.offset(w-1,h,z), b); }
        int[][] c = {{0,0},{w-5,0},{0,d-5},{w-5,d-5}};
        for (int[] p : c) j.blocks.addAll(tower(o.offset(p[0],0,p[1]),5,12,b).blocks);
        for (int y=1;y<5;y++) for (int x=w/2-1;x<=w/2+1;x++) j.put(o.offset(x,y,0), Blocks.AIR.defaultBlockState());
        return j;
    }

    public static BuildJob rail(BlockPos o, int len, boolean powered) {
        BuildJob j = new BuildJob(powered ? "ریل برقی" : "ریل");
        for (int x=0;x<len;x++) {
            boolean red = powered && x % 8 == 0;
            j.put(o.offset(x,0,0), red ? Blocks.REDSTONE_BLOCK.defaultBlockState() : Blocks.GRAVEL.defaultBlockState());
            j.put(o.offset(x,1,0), powered ? Blocks.POWERED_RAIL.defaultBlockState() : Blocks.RAIL.defaultBlockState());
        }
        return j;
    }
}
