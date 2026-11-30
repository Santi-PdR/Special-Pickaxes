package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

/** Old saved display fields cannot throttle live gear or require a tick/effect/re-activation to recover. */
@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class StaleSelectionSpeedGameTests {
    private static void check(GameTestHelper h,ItemStack tool,String label){
        var states=java.util.List.of(Blocks.STONE.defaultBlockState(),Blocks.DEEPSLATE.defaultBlockState(),Blocks.OBSIDIAN.defaultBlockState(),Blocks.TERRACOTTA.defaultBlockState());
        var baseline=new java.util.ArrayList<Float>();for(var state:states)baseline.add(tool.getDestroySpeed(state));
        for(int mode=0;mode<12;mode++)for(String status:new String[]{"selecting","preparing","ready"}){
            var saved=tool.copy();saved.getOrCreateTag().putInt("artifactMode",mode);saved.getOrCreateTag().putString("artifactStatus",status);var before=saved.serializeNBT();
            for(int i=0;i<states.size();i++)h.assertTrue(saved.getDestroySpeed(states.get(i))==baseline.get(i),"stale saved status cannot change native speed "+label+" mode="+mode+" status="+status);
            h.assertTrue(saved.serializeNBT().equals(before),"speed query is read-only, not a destructive NBT migration "+label);
        }
    }
    @GameTest(template="empty",batch="stale_selection_speed_native")
    public static void allThirteenNativePicksIgnoreObsoleteDisplaySelectionWithoutChangingTheirSpeeds(GameTestHelper h){
        int count=0;for(var kind:ArtifactKind.playableValues()){check(h,new ItemStack(SpecialPickaxes.PICKS.get(kind).get()),kind.id);count++;}
        h.assertTrue(count==13,"all thirteen native picks, including protected original speed baselines");h.succeed();
    }
    @GameTest(template="empty",batch="stale_selection_speed_copy")
    public static void everyWorldbreakerCopyIgnoresObsoleteMaterialSelectorDisplay(GameTestHelper h){
        int count=0;for(var kind:ArtifactKind.playableValues()){
            if(kind==ArtifactKind.WORLDBREAKER)continue;
            var tool=new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.WORLDBREAKER).get());tool.getOrCreateTag().putString("copiedSkill",kind.id);tool.getOrCreateTag().putInt("copiedMode",5);check(h,tool,"copy="+kind.id);count++;
        }
        h.assertTrue(count==12,"all copy sources covered without redefining their original speed profiles");h.succeed();
    }
}
