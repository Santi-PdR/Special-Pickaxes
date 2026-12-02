package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import java.util.*;

/** Ordered equivalence against the pre-template algorithm, not a set comparison. */
@GameTestHolder(SpecialPickaxes.ID)
@PrefixGameTestTemplate(false)
public final class SignatureTemplateGameTests {
    @GameTest(template="empty",batch="signature_template_equivalence")
    public static void relativeTemplatesPreserveEveryOrderedFootprint(GameTestHelper h){
        int checked=0;
        var seeds=List.of(BlockPos.ZERO,new BlockPos(-137,-60,219),new BlockPos(29999000,300,-29999000));
        for(var kind:ArtifactKind.values())for(var facing:Direction.values())for(boolean alternate:new boolean[]{false,true}){
            for(var seed:seeds){
                var expected=previousFootprint(seed,facing,kind,alternate);
                var actual=SignatureExcavation.footprint(seed,facing,kind,alternate);
                h.assertTrue(actual.equals(expected),"ordered template differs: "+kind+" "+facing+" alt="+alternate+" seed="+seed);
                h.assertTrue(actual.get(0).equals(seed),"seed remains first");
                var cursor=new BlockPos.MutableBlockPos(seed.getX(),seed.getY(),seed.getZ());
                var snapshot=SignatureExcavation.footprint(cursor,facing,kind,alternate);cursor.set(9,9,9);
                h.assertTrue(snapshot.equals(expected),"mutable input cannot alias output");
                boolean immutable=false;
                try{actual.add(BlockPos.ZERO);}catch(UnsupportedOperationException expectedException){immutable=true;}
                h.assertTrue(immutable,"footprints stay immutable");
                h.assertTrue(SignatureExcavation.footprint(seed,facing,kind,alternate).equals(expected),"other calls never mutate template");
                checked++;
            }
        }
        com.mojang.logging.LogUtils.getLogger().info("SIGNATURE_TEMPLATES ordered_cases={} seeds=3 directions=6 variants=2 compatibility_sources=included",checked);
        h.succeed();
    }

    // Frozen algorithm from 0557bb2; deliberately independent of production templates.
    private static List<BlockPos> previousFootprint(BlockPos seed,Direction facing,ArtifactKind kind,boolean alternate){
        var normal=facing;var side=normal.getAxis()==Direction.Axis.Y?Direction.EAST:normal.getClockWise();
        var up=normal.getAxis()==Direction.Axis.Y?Direction.SOUTH:Direction.UP;
        int width=switch(kind){case PALIMPSEST->4;case EVENTIDE,WORLDLOOM->5;case CHOIR->3;default->2;};
        int height=switch(kind){case HELLSPEC->4;case EXODIUM->5;case PALIMPSEST->3;default->2;};
        int depth=switch(kind){case AXIOM->8;case INTERREGNUM->12;case CRUCIBLE->4;case HELLSPEC->3;case WORLDBREAKER->4;default->2;};
        if(alternate){width++;depth++;}
        var result=new ArrayList<BlockPos>();result.add(seed.immutable());
        for(int d=0;d<depth;d++)for(int y=-height;y<=height;y++)for(int x=-width;x<=width;x++){
            boolean include=switch(kind){
                case PALIMPSEST->d==0; // Broad single surface.
                case CHOIR->(x==0||y==0)&&d<2; // Orthogonal fracture, never a remote ring.
                case EVENTIDE->Math.abs(x)+Math.abs(y)<=width-d; // Tapered fan.
                case CRUCIBLE->Math.abs(x)<=d+1&&Math.abs(y)<=d+1; // Expanding causal wedge.
                case INTERREGNUM->x==0&&y==0; // Surgical single line, no invisible field.
                case ICARUS->y==0&&(d==0||Math.abs(x)>=1); // Horizontal wing clearance.
                case WORLDLOOM->y<=0&&d<2; // Downward terrace.
                case AXIOM->Math.abs(x)+Math.abs(y)<=1; // Narrow deep core.
                case EXODIUM->y>=0&&Math.abs(x)<=2; // Roof dismantling.
                case HELLSPEC->Math.abs(x)<=1; // Tall compact hard-rock cut.
                case WORLDBREAKER->x*x+y*y+d*d<=16; // Compact breaching mass.
                default->false;
            };
            if(include&&(d!=0||x!=0||y!=0))result.add(seed.relative(normal,d).relative(side,x).relative(up,y));
        }
        Comparator<BlockPos> order=switch(kind){
            case EXODIUM->Comparator.comparingInt((BlockPos p)->p.getY()).reversed().thenComparingDouble(p->p.distSqr(seed));
            case WORLDLOOM->Comparator.comparingInt((BlockPos p)->p.getY()).thenComparingDouble(p->p.distSqr(seed));
            default->Comparator.comparingDouble(p->p.distSqr(seed));
        };
        result.subList(1,result.size()).sort(order);
        return List.copyOf(result.subList(0,Math.min(alternate?384:256,result.size())));
    }
}
