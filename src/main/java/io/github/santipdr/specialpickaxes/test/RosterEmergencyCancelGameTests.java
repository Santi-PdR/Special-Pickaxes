package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import io.github.santipdr.specialpickaxes.network.RelicNetwork;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class RosterEmergencyCancelGameTests {
    private static void verify(GameTestHelper h,boolean paused){
        int profiles=0;
        for(var source:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(source)||paused&&source==ArtifactKind.INTERREGNUM)continue;
            for(boolean copy:new boolean[]{false,true}){
                if(copy&&source==ArtifactKind.WORLDBREAKER)continue;
                var held=copy?ArtifactKind.WORLDBREAKER:source;var p=SeismicReworkGameTests.player(h,held);
                var at=SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
                if(copy){tool.getOrCreateTag().putString("copiedSkill",source.id);tool.getOrCreateTag().putInt("copiedMode",0);}
                tool.getOrCreateTag().putBoolean("materialPouchEnabled",true);
                try{
                    h.assertTrue(RelicControl.execute(p,held,RelicControl.Action.ACTIVATE),"real public primary activates: "+source+" copy="+copy);
                    h.assertTrue(WorkQueue.busy(p)||DomainFields.active(p),"activation creates actual native work");
                    if(paused)h.assertTrue(WorkQueue.togglePause(p)&&WorkQueue.status(p).equals("paused"),"real work is paused before emergency input");
                    long inputTick=ArtifactState.of(p,held).getLong("inputTick");
                    h.assertTrue(RelicControl.execute(p,held,RelicControl.Action.CANCEL),"emergency cancellation bypasses same-tick throttle");
                    h.assertTrue(!WorkQueue.busy(p)&&!DomainFields.active(p)&&!IcarianFlight.active(p)&&!ExodiumJudgment.active(p)&&!DropRecall.active(p),"no persistent work remains immediately");
                    var before=tool.save(new CompoundTag());var rock=h.getLevel().getBlockState(at);
                    for(int tick=0;tick<3;tick++){WorkQueue.tick();DomainFields.tick();ExodiumJudgment.tick();}
                    h.assertTrue(tool.save(new CompoundTag()).equals(before)&&h.getLevel().getBlockState(at)==rock&&PickaxePouch.types(tool)==0,"cancelled job performs no later excavation, storage or wear");
                    h.assertTrue(RelicControl.execute(p,held,RelicControl.Action.CANCEL)&&ArtifactState.of(p,held).getLong("inputTick")==inputTick,"repeated idle cancellation is safe and does not alter throttle");
                    if(copy)h.assertTrue(tool.getTag().getString("copiedSkill").equals(source.id)&&tool.getTag().getInt("copiedMode")==0,"cancel never clears chosen copy or mode");
                    profiles++;
                }finally{WorkQueue.cancel(p);DomainFields.stop(p);IcarianFlight.forget(p);ExodiumJudgment.stop(p);DropRecall.stop(p);RelicNetwork.forget(p);MiningObservations.forget(p);}
            }
        }
        h.assertTrue(profiles==(paused?19:21),"all real native/copy profiles, excluding only non-queued Stasis for pause");
        com.mojang.logging.LogUtils.getLogger().info("ROSTER_EMERGENCY_CANCEL profiles={} paused={} subsequent_ticks=3 stale_work=0",profiles,paused);
        h.succeed();
    }
    @GameTest(template="empty",batch="roster_emergency_running")
    public static void everyNativeAndValidCopiedPrimaryCancelsInItsActivationTick(GameTestHelper h){verify(h,false);}
    @GameTest(template="empty",batch="roster_emergency_paused")
    public static void everyQueuedNativeAndValidCopyCancelsWhilePaused(GameTestHelper h){verify(h,true);}
}
