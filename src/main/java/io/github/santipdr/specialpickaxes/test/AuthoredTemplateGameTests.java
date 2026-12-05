package io.github.santipdr.specialpickaxes.test;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import java.util.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class AuthoredTemplateGameTests {
    @GameTest(template="empty",batch="authored_template_equivalence")
    public static void largeAuthoredTemplatesKeepOrderedGeometryAndDetachedSeeds(GameTestHelper h){
        int cases=0;
        for(var seed:List.of(BlockPos.ZERO,new BlockPos(-137,-60,219),new BlockPos(29999000,300,-29999000)))
            for(var forward:Direction.values())if(forward.getAxis().isHorizontal()){
                for(boolean wide:new boolean[]{false,true}){
                    var expected=previousWing(seed,forward,wide);var actual=IcarianWingcut.geometry(seed,forward,wide);
                    h.assertTrue(actual.equals(expected),"ordered wing geometry stays identical");
                    boolean immutable=false;try{actual.add(BlockPos.ZERO);}catch(UnsupportedOperationException expectedException){immutable=true;}
                    h.assertTrue(immutable,"wing list remains immutable");
                    var mutable=new BlockPos.MutableBlockPos(seed.getX(),seed.getY(),seed.getZ());
                    var snapshot=IcarianWingcut.geometry(mutable,forward,wide);mutable.set(5,5,5);
                    h.assertTrue(snapshot.equals(expected),"wing cells detach mutable seed");cases++;
                }
                for(var form:ResonantFault.Form.values()){
                    var expected=previousFault(seed,forward,form);var actual=ResonantFault.geometry(seed,forward,form);
                    h.assertTrue(actual.equals(expected),"ordered fault geometry stays identical, including legacy forms");
                    boolean immutable=false;try{actual.add(BlockPos.ZERO);}catch(UnsupportedOperationException expectedException){immutable=true;}
                    h.assertTrue(immutable,"fault list remains immutable");
                    var mutable=new BlockPos.MutableBlockPos(seed.getX(),seed.getY(),seed.getZ());
                    var snapshot=ResonantFault.geometry(mutable,forward,form);mutable.set(5,5,5);
                    h.assertTrue(snapshot.equals(expected),"fault cells detach mutable seed");cases++;
                }
            }
        h.assertTrue(cases==60,"three seeds, four directions, two wing and three fault shapes");
        com.mojang.logging.LogUtils.getLogger().info("AUTHORED_TEMPLATES ordered_cases={} live_wings=8 live_fans=4 legacy_forms=preserved",cases);h.succeed();
    }
    @GameTest(template="empty",batch="authored_no_drop_preflight")
    public static void liveAuthoredCutsNeverReadWorldForRetiredDropPause(GameTestHelper h){
        int checked=0;
        for(var forward:Direction.values())if(forward.getAxis().isHorizontal()){
            for(boolean wide:new boolean[]{false,true}){
                var program=new IcarianWingcut(BlockPos.ZERO,forward,wide);int remaining=program.remaining();
                // null is deliberate: this query must not inspect player/world at all.
                for(int n=0;n<100;n++)h.assertTrue(!program.backpressured(null),"wing drop pause is pure false");
                h.assertTrue(program.remaining()==remaining&&!program.done(),"query consumes no wing cells");checked++;
            }
            var program=new ResonantFault(BlockPos.ZERO,forward,ResonantFault.Form.FAN);int remaining=program.remaining();
            for(int n=0;n<100;n++)h.assertTrue(!program.backpressured(null),"held fan drop pause is pure false");
            h.assertTrue(program.remaining()==remaining&&!program.done(),"query consumes no fan cells");checked++;
        }
        h.assertTrue(checked==12,"all live authored templates checked");h.succeed();
    }
    private static final int LENGTH=32;
    private static List<BlockPos> previousWing(BlockPos origin,Direction forward,boolean wide){
        if(forward.getAxis().isVertical())throw new IllegalArgumentException("horizontal wing orientation");
        var result=new ArrayList<BlockPos>();var right=forward.getClockWise();
        for(int depth=0;depth<LENGTH;depth++){
            int span=Math.min(wide?24:18,4+depth/(wide?1:2));
            for(int side=-span;side<=span;side++)for(int thickness=-2;thickness<=2;thickness++)
                result.add(origin.relative(forward,depth).relative(right,side).above(Math.abs(side)/2+thickness));
        }
        return List.copyOf(result);
    }
    private static List<BlockPos> previousFault(BlockPos origin,Direction forward,ResonantFault.Form form){
        if(forward.getAxis().isVertical())throw new IllegalArgumentException("horizontal fault orientation");
        var offsets=new ArrayList<BlockPos>();
        if(form==ResonantFault.Form.FAN){
            for(int depth=0;depth<32;depth++)for(int side=-Math.min(24,2+depth);side<=Math.min(24,2+depth);side++)
                for(int y=-2;y<=2;y++)offsets.add(new BlockPos(side,y,depth));
        }else if(form==ResonantFault.Form.CASCADE){
            for(int depth=0;depth<=18;depth+=6)for(int side=-20;side<=20;side++)for(int y=-12;y<=12;y++)offsets.add(new BlockPos(side,y,depth));
        }else{
            for(int n=-8;n<=8;n++)for(int y=-1;y<=1;y++){
                offsets.add(new BlockPos(n,y,0));if(n!=0)offsets.add(new BlockPos(0,y,n));
            }
        }
        // Advance one wave/plane at a time. Each starts at its center, not at the far edge.
        offsets.sort(Comparator.comparingInt((BlockPos p)->form==ResonantFault.Form.REPLICA?0:p.getZ())
                .thenComparingDouble(p->p.distSqr(BlockPos.ZERO)).thenComparingLong(BlockPos::asLong));
        var right=forward.getClockWise();var result=new ArrayList<BlockPos>(offsets.size());
        for(var p:offsets)result.add(origin.relative(right,p.getX()).relative(forward,p.getZ()).above(p.getY()));
        return List.copyOf(result);
    }
}
