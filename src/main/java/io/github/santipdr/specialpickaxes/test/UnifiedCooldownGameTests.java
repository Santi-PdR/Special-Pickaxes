package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraftforge.gametest.*;
import static io.github.santipdr.specialpickaxes.test.SeismicReworkGameTests.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class UnifiedCooldownGameTests {
    @GameTest(template="empty",batch="unified_cooldown_guide")
    public static void allElevenGuidesAndCopiedGearShowTheSameTimingAsExecution(GameTestHelper h){
        int checked=0;int interval=AbilityCooldowns.alternateTicks();
        for(var kind:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(kind))continue;
            var p=player(h,kind);var tool=p.getMainHandItem();
            tool.getOrCreateTag().putInt("artifactCooldown",ArtifactConfig.COOLDOWN.get());
            var args=((TranslatableContents)ArtifactTooltips.costDetail(tool).getContents()).getArgs();
            h.assertTrue(Double.parseDouble(args[5].toString())==interval/20D,"guide uses actual secondary interval "+kind);
            if(kind==ArtifactKind.WORLDBREAKER)for(var source:ArtifactKind.playableValues()){
                if(source==ArtifactKind.WORLDBREAKER)continue;
                tool.getOrCreateTag().putString("copiedSkill",source.id);
                args=((TranslatableContents)ArtifactTooltips.costDetail(tool).getContents()).getArgs();
                h.assertTrue(Double.parseDouble(args[5].toString())==interval/20D,"copy uses the owning gear's secondary timing "+source);
            }
            MiningObservations.forget(p);checked++;
        }
        h.assertTrue(checked==11,"all redesigned native guides covered");h.succeed();
    }
    @GameTest(template="empty",batch="unified_cooldown_restore")
    public static void relogRestoresOnlyARealRemainingIntervalForEveryRedesignedPick(GameTestHelper h){
        int checked=0;int interval=AbilityCooldowns.alternateTicks();
        for(var kind:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(kind))continue;
            var p=player(h,kind);var item=p.getMainHandItem().getItem();long now=ArtifactState.now(p);var state=ArtifactState.of(p,kind);
            state.putLong("alternateReady",now+interval+1);
            SpecialPickaxes.restoreCooldowns(p);
            h.assertTrue(!p.getCooldowns().isOnCooldown(item),"impossible rolled-back interval is not rendered as a real cooldown "+kind);
            state.putLong("alternateReady",now+interval);
            SpecialPickaxes.restoreCooldowns(p);
            for(int i=1;i<interval;i++)p.getCooldowns().tick();
            h.assertTrue(p.getCooldowns().isOnCooldown(item),"final real secondary tick preserved "+kind);
            p.getCooldowns().tick();h.assertTrue(!p.getCooldowns().isOnCooldown(item),"secondary icon expires exactly with execution "+kind);
            MiningObservations.forget(p);checked++;
        }
        h.assertTrue(checked==11,"all redesigned relog overlays covered");h.succeed();
    }
}
