package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class LiveModeControlGameTests {
    @GameTest(template="empty",batch="live_modes_catalog")
    public static void allElevenGuidesAdvertiseOnlyAuthoredFunctionalModes(GameTestHelper h){
        int checked=0;
        for(var kind:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(kind))continue;
            boolean authored=kind==ArtifactKind.ICARUS||kind==ArtifactKind.INTERREGNUM;
            h.assertTrue(ArtifactInteraction.hasLiveModes(kind)==authored&&ArtifactTooltips.actions(kind,0).contains(RelicControl.Action.MODE)==authored,"live mode control agrees with actual authored variant for "+kind);checked++;
        }
        h.assertTrue(checked==11,"all redesigned native picks covered");h.succeed();
    }
    @GameTest(template="empty",batch="live_modes_no_phantom_cancel")
    public static void retiredModesCannotCancelWorkOrConsumeInputThrottleForAnyRedesignedPick(GameTestHelper h){
        int checked=0;
        for(var kind:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(kind)||ArtifactInteraction.hasLiveModes(kind))continue;
            var p=SeismicReworkGameTests.player(h,kind);SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
            try{
                h.assertTrue(ArtifactActions.use(p,tool,kind,false)&&WorkQueue.busy(p),"real native primary starts before mode probe "+kind);
                int mode=ArtifactState.mode(p,kind);int damage=tool.getDamageValue();
                h.assertTrue(!RelicControl.execute(p,kind,RelicControl.Action.MODE)&&WorkQueue.busy(p)&&ArtifactState.mode(p,kind)==mode,"retired mode input leaves real running primary alone "+kind);
                h.assertTrue(!ArtifactState.of(p,kind).contains("inputTick")&&tool.getDamageValue()==damage,"ignored mode does not throttle the next real key or charge durability "+kind);
            }finally{WorkQueue.cancel(p);MiningObservations.forget(p);}checked++;
        }
        h.assertTrue(checked==9,"nine redesigned native picks have no live mode cycle");h.succeed();
    }
    @GameTest(template="empty",batch="live_modes_authored_cycle")
    public static void stasisAndIcarusExposeAndCycleTheirRealVariants(GameTestHelper h){
        for(var kind:new ArtifactKind[]{ArtifactKind.ICARUS,ArtifactKind.INTERREGNUM}){
            var p=SeismicReworkGameTests.player(h,kind);
            try{
                h.assertTrue(RelicControl.execute(p,kind,RelicControl.Action.MODE)&&ArtifactState.mode(p,kind)==1&&p.getMainHandItem().getTag().getInt("artifactMode")==1,"native input cycles authored mode and synchronizes displayed mode "+kind);
                h.assertTrue(ArtifactTooltips.actions(p.getMainHandItem(),kind,1).contains(RelicControl.Action.MODE),"manual exposes working mode key "+kind);
                h.assertTrue(!RelicControl.execute(p,kind,RelicControl.Action.MODE),"normal rapid repeat stays throttled "+kind);
            }finally{MiningObservations.forget(p);}
        }h.succeed();
    }
    @GameTest(template="empty",batch="live_modes_copied_labels")
    public static void copiesNameAuthoredVariantsWithoutExposingAnUnusableNativeCycle(GameTestHelper h){
        for(var source:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(source)||source==ArtifactKind.WORLDBREAKER)continue;
            var tool=new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.WORLDBREAKER).get());tool.getOrCreateTag().putString("copiedSkill",source.id);tool.getOrCreateTag().putInt("copiedMode",1);
            String expected=source==ArtifactKind.ICARUS?"wide":source==ArtifactKind.INTERREGNUM?"aura":"";
            h.assertTrue(ArtifactTooltips.copyModeKey(tool).equals(expected),"copy label shows only real variants "+source);
            h.assertTrue(!ArtifactTooltips.actions(tool,ArtifactKind.WORLDBREAKER,0).contains(RelicControl.Action.MODE),"copy is chosen in picker, not overwritten by a native mode cycle "+source);
        }h.succeed();
    }
}
